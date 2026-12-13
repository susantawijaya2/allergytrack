package com.example.allergytrack

import com.example.allergytrack.data.AllergyRecordEntity
import com.example.allergytrack.sync.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SyncEngineTest {
    private fun record() = AllergyRecordEntity(1, "13 Des 2026", "08:00", "Roti", "Kulit", "09:00", "", "")

    @Test fun policyIsIdempotentAndRejectsAStaleRevision() {
        val sent = record()
        assertEquals(UploadAction.WRITE, decideUpload(sent, null))
        val remote = sent.copy(remoteRevision = 1, dirty = false)
        assertEquals(UploadAction.ALREADY_APPLIED, decideUpload(sent, remote))
        val changed = remote.copy(mutationId = "another-mutation")
        assertEquals(UploadAction.CONFLICT, decideUpload(sent, changed))
        assertEquals(UploadAction.WRITE, decideUpload(sent.copy(deleted = true), changed))
        assertEquals(UploadAction.REMOTE_DELETED, decideUpload(sent, changed.copy(deleted = true)))
    }

    @Test fun missingPreviouslySyncedDocumentIsNotResurrected() {
        assertEquals(UploadAction.REMOTE_MISSING, decideUpload(record().copy(remoteRevision = 3), null))
    }

    @Test fun restoresRemoteRecordsEvenWhenThereAreNoLocalChanges() = runTest {
        val local = FakeLocal()
        val cloud = FakeCloud(record())
        SyncEngine(local, cloud) { true }.sync()
        assertEquals(listOf(cloud.record), local.merged)
        assertEquals(0, cloud.uploads)
    }

    @Test fun networkFailureLeavesPendingChangesForRetry() = runTest {
        val sent = record()
        val local = FakeLocal(sent)
        val cloud = FakeCloud(sent).apply { failUpload = true }
        try { SyncEngine(local, cloud) { true }.sync(); fail("Expected failure") } catch (_: java.io.IOException) { }
        assertEquals(listOf(sent), local.rows)
        assertNull(local.merged)
    }

    @Test fun accountSwitchAfterNetworkReplyCannotApplyOrPullOldAccountData() = runTest {
        val sent = record()
        val local = FakeLocal(sent)
        var active = true
        val cloud = FakeCloud(sent).apply { afterUpload = { active = false } }
        try { SyncEngine(local, cloud) { active }.sync(); fail("Expected account change") } catch (_: SyncAccountChangedException) { }
        assertEquals(listOf(sent), local.rows)
        assertNull(local.merged)
    }

    @Test fun wrongAccountNeverStartsANetworkOperation() = runTest {
        val sent = record()
        val local = FakeLocal(sent)
        val cloud = FakeCloud(sent)
        try { SyncEngine(local, cloud) { false }.sync(); fail("Expected account change") } catch (_: SyncAccountChangedException) { }
        assertEquals(0, cloud.uploads)
        assertEquals(listOf(sent), local.rows)
        assertNull(local.merged)
    }

    @Test fun accountSwitchDuringPullDoesNotMergeTheReply() = runTest {
        val local = FakeLocal()
        var active = true
        val cloud = FakeCloud(record()).apply { afterPull = { active = false } }
        try { SyncEngine(local, cloud) { active }.sync(); fail("Expected account change") } catch (_: SyncAccountChangedException) { }
        assertNull(local.merged)
    }

    @Test fun successfulUploadIsAcknowledgedThenMerged() = runTest {
        val sent = record()
        val local = FakeLocal(sent)
        val cloud = FakeCloud(sent)
        assertEquals(0, SyncEngine(local, cloud) { true }.sync())
        assertTrue(local.rows.isEmpty())
        assertEquals(1, cloud.uploads)
        assertEquals(listOf(sent), local.merged)
    }

    private class FakeLocal(vararg records: AllergyRecordEntity) : LocalSyncStore {
        val rows = records.toMutableList()
        var merged: List<AllergyRecordEntity>? = null
        override suspend fun pending() = rows.toList()
        override suspend fun finishUpload(sent: AllergyRecordEntity, result: UploadResult): Boolean {
            rows.remove(sent)
            return false
        }
        override suspend fun mergeRemote(records: List<AllergyRecordEntity>) { merged = records }
    }

    private class FakeCloud(val record: AllergyRecordEntity) : CloudSyncStore {
        var uploads = 0
        var failUpload = false
        var afterUpload: () -> Unit = {}
        var afterPull: () -> Unit = {}
        override suspend fun push(record: AllergyRecordEntity): UploadResult {
            uploads++
            if (failUpload) throw java.io.IOException("offline")
            afterUpload()
            return UploadResult(record.copy(remoteRevision = record.remoteRevision + 1, dirty = false))
        }
        override suspend fun pull(): List<AllergyRecordEntity> { afterPull(); return listOf(record) }
    }
}
