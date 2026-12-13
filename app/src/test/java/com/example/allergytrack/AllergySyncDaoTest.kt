package com.example.allergytrack

import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.AllergyRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AllergySyncDaoTest {
    private fun record() = AllergyRecordEntity(
        tanggalPaparan = "13 Des 2026", jamMakan = "08:00", namaMakanan = "Roti telur",
        kategoriKeluhan = "Kulit", jamKeluhan = "08:30", tindakan = "Istirahat", catatanTambahan = "Catatan lokal"
    )

    @Test fun localEditRetainsCloudIdentityAndRevisionWhileRotatingMutation() = runTest {
        val dao = MemoryDao()
        val source = record().copy(remoteRevision = 4, dirty = false)
        val id = dao.insert(source)
        assertEquals(1, dao.update(record().copy(id = id, namaMakanan = "Roti gandum")))
        val edited = dao.findById(id)!!
        assertEquals(source.cloudId, edited.cloudId)
        assertEquals(4L, edited.remoteRevision)
        assertNotEquals(source.mutationId, edited.mutationId)
        assertTrue(edited.dirty)
        assertEquals("Roti gandum", edited.namaMakanan)
    }

    @Test fun localDeleteQueuesATombstoneAndWipesContent() = runTest {
        val dao = MemoryDao()
        val source = record().copy(remoteRevision = 2, dirty = false)
        val id = dao.insert(source)
        assertEquals(1, dao.deleteById(id))
        assertTrue(dao.observeAll().first().isEmpty())
        val tombstone = dao.pending().single()
        assertTrue(tombstone.deleted)
        assertEquals(source.cloudId, tombstone.cloudId)
        assertEquals(2L, tombstone.remoteRevision)
        assertNotEquals(source.mutationId, tombstone.mutationId)
        assertEquals(listOf("", "", "", "", "", "", ""), listOf(
            tombstone.tanggalPaparan, tombstone.jamMakan, tombstone.namaMakanan, tombstone.kategoriKeluhan,
            tombstone.jamKeluhan, tombstone.tindakan, tombstone.catatanTambahan))
        assertEquals(0, dao.deleteById(id))
    }

    @Test fun staleOpenDraftCreatesACopyWithoutOverwritingThePulledVersion() = runTest {
        val dao = MemoryDao()
        val source = record().copy(remoteRevision = 1, dirty = false)
        val id = dao.insert(source)
        val opened = dao.findById(id)!!
        val incoming = source.copy(namaMakanan = "Versi dari HP lain", mutationId = "remote-edit", remoteRevision = 2)
        dao.mergeRemote(listOf(incoming))
        val draft = record().copy(id = id, namaMakanan = "Isian dari form lama")
        assertEquals(2, dao.updateFromDraft(draft, opened.mutationId))
        val original = dao.findById(id)!!
        assertEquals("Versi dari HP lain", original.namaMakanan)
        assertEquals("remote-edit", original.mutationId)
        assertEquals(2L, original.remoteRevision)
        assertFalse(original.dirty)
        val copy = dao.pending().single()
        assertEquals("Isian dari form lama (salinan konflik)", copy.namaMakanan)
        assertNotEquals(opened.cloudId, copy.cloudId)
        assertNotEquals(draft.mutationId, copy.mutationId)
        assertEquals(0L, copy.remoteRevision)
        assertFalse(copy.deleted)
    }

    @Test fun currentDraftUpdatesSameIdentityButMissingOrDeletedDraftCannotSave() = runTest {
        val dao = MemoryDao()
        val id = dao.insert(record().copy(remoteRevision = 2, dirty = false))
        val opened = dao.findById(id)!!
        assertEquals(1, dao.updateFromDraft(record().copy(id = id, namaMakanan = "Ubah lokal"), opened.mutationId))
        val changed = dao.findById(id)!!
        assertEquals(opened.cloudId, changed.cloudId)
        assertEquals(2L, changed.remoteRevision)
        assertEquals("Ubah lokal", changed.namaMakanan)
        assertTrue(changed.dirty)
        dao.deleteById(id)
        assertEquals(0, dao.updateFromDraft(record().copy(id = id), changed.mutationId))
        assertEquals(0, dao.updateFromDraft(record().copy(id = 999), changed.mutationId))
        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test fun acknowledgementCannotClearANewerLocalEditButAdvancesItsBaseRevision() = runTest {
        val dao = MemoryDao()
        val id = dao.insert(record())
        val sent = dao.findById(id)!!
        dao.update(sent.copy(namaMakanan = "Perubahan kedua"))
        val nextMutation = dao.findById(id)!!.mutationId
        dao.finishUpload(sent, sent.copy(remoteRevision = 1, dirty = false), conflict = false)
        val current = dao.findById(id)!!
        assertEquals("Perubahan kedua", current.namaMakanan)
        assertEquals(nextMutation, current.mutationId)
        assertEquals(1L, current.remoteRevision)
        assertTrue(current.dirty)
    }

    @Test fun conflictingUploadPreservesALocalCopyAndDoesNotCopyAgainOnRetry() = runTest {
        val dao = MemoryDao()
        val id = dao.insert(record().copy(remoteRevision = 3))
        val sent = dao.findById(id)!!
        val remote = sent.copy(namaMakanan = "Versi cloud", mutationId = "remote-change", remoteRevision = 4, dirty = false)
        assertTrue(dao.finishUpload(sent, remote, conflict = true))
        assertEquals("Versi cloud", dao.findById(id)!!.namaMakanan)
        assertFalse(dao.findById(id)!!.dirty)
        val preserved = dao.pending().single()
        assertEquals("Roti telur (salinan konflik)", preserved.namaMakanan)
        assertEquals(sent.catatanTambahan, preserved.catatanTambahan)
        assertNotEquals(sent.cloudId, preserved.cloudId)
        assertEquals(0L, preserved.remoteRevision)
        assertFalse(dao.finishUpload(sent, remote, conflict = true))
        assertEquals(2, dao.observeAll().first().size)
        assertEquals(1, dao.pending().size)
    }

    @Test fun remoteTombstoneWinsOverDirtyEditAndCannotBeResurrected() = runTest {
        val dao = MemoryDao()
        val id = dao.insert(record().copy(namaMakanan = "Edit belum terkirim"))
        val current = dao.findById(id)!!
        val tombstone = current.copy(deleted = true, remoteRevision = 7, mutationId = "remote-delete")
        dao.mergeRemote(listOf(tombstone))
        assertTrue(dao.findById(id)!!.deleted)
        assertFalse(dao.findById(id)!!.dirty)
        assertEquals("", dao.findById(id)!!.namaMakanan)
        val copy = dao.pending().single()
        assertEquals("Edit belum terkirim (salinan konflik)", copy.namaMakanan)
        assertNotEquals(current.cloudId, copy.cloudId)
        dao.mergeRemote(listOf(current.copy(remoteRevision = 8, dirty = false)))
        assertEquals(listOf(copy), dao.observeAll().first())
        assertEquals(0, dao.update(current.copy(namaMakanan = "Tidak boleh hidup kembali")))
        dao.mergeRemote(listOf(tombstone))
        assertEquals(1, dao.pending().size)
    }

    @Test fun remoteDeleteDuringUploadPreservesLatestLocalEditOnlyOnce() = runTest {
        val dao = MemoryDao()
        val id = dao.insert(record().copy(remoteRevision = 3, dirty = false))
        dao.update(record().copy(id = id, namaMakanan = "Edit lokal"))
        val sent = dao.findById(id)!!
        val tombstone = sent.copy(deleted = true, mutationId = "remote-delete", remoteRevision = 4, dirty = false)
        assertTrue(dao.finishUpload(sent, tombstone, conflict = false))
        assertTrue(dao.findById(id)!!.deleted)
        val preserved = dao.pending().single()
        assertEquals("Edit lokal (salinan konflik)", preserved.namaMakanan)
        assertEquals(0L, preserved.remoteRevision)
        assertFalse(preserved.deleted)
        assertFalse(dao.finishUpload(sent, tombstone, conflict = false))
        assertEquals(listOf(preserved), dao.pending())
    }

    @Test fun remoteRestoreUsesLocalIdsAndDoesNotReplaceDirtyOrNewerRows() = runTest {
        val dao = MemoryDao()
        val remote = record().copy(id = 984, remoteRevision = 3, dirty = false)
        dao.mergeRemote(listOf(remote))
        val id = dao.observeAll().first().single().id
        assertNotEquals(984L, id)
        dao.mergeRemote(listOf(remote.copy(namaMakanan = "Versi lama", remoteRevision = 2)))
        assertEquals(remote.namaMakanan, dao.findById(id)!!.namaMakanan)
        dao.mergeRemote(listOf(remote.copy(namaMakanan = "Versi baru", remoteRevision = 4)))
        assertEquals("Versi baru", dao.findById(id)!!.namaMakanan)
        dao.update(dao.findById(id)!!.copy(namaMakanan = "Belum diunggah"))
        dao.mergeRemote(listOf(remote.copy(namaMakanan = "Cloud lain", remoteRevision = 5)))
        assertEquals("Belum diunggah", dao.findById(id)!!.namaMakanan)
        assertEquals(1, dao.observePendingCount().first())
    }

    private class MemoryDao : AllergyRecordDao {
        private val rows = linkedMapOf<Long, AllergyRecordEntity>()
        private var nextId = 1L
        override fun observeAll() = flowOf(rows.values.filterNot { it.deleted }.sortedByDescending { it.id })
        override suspend fun pending() = rows.values.filter { it.dirty }.sortedBy { it.id }
        override fun observePendingCount() = flowOf(rows.values.count { it.dirty })
        override suspend fun findById(id: Long) = rows[id]
        override suspend fun findByCloudId(cloudId: String) = rows.values.firstOrNull { it.cloudId == cloudId }
        override suspend fun insert(record: AllergyRecordEntity): Long {
            check(rows.values.none { it.cloudId == record.cloudId })
            val id = if (record.id == 0L) nextId++ else record.id
            rows[id] = record.copy(id = id)
            return id
        }
        override suspend fun writeEntity(record: AllergyRecordEntity): Int {
            if (record.id !in rows) return 0
            rows[record.id] = record
            return 1
        }
    }
}
