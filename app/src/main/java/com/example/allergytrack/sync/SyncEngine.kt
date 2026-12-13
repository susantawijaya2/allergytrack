package com.example.allergytrack.sync

import com.example.allergytrack.data.AllergyRecordDao
import com.example.allergytrack.data.AllergyRecordEntity

data class UploadResult(val remote: AllergyRecordEntity, val conflict: Boolean = false)

enum class UploadAction { WRITE, ALREADY_APPLIED, REMOTE_DELETED, CONFLICT, REMOTE_MISSING }

fun decideUpload(local: AllergyRecordEntity, remote: AllergyRecordEntity?): UploadAction = when {
    remote?.deleted == true -> UploadAction.REMOTE_DELETED
    remote?.mutationId == local.mutationId -> UploadAction.ALREADY_APPLIED
    remote == null && local.remoteRevision > 0 -> UploadAction.REMOTE_MISSING
    local.deleted -> UploadAction.WRITE
    (remote?.remoteRevision ?: 0L) == local.remoteRevision -> UploadAction.WRITE
    else -> UploadAction.CONFLICT
}

interface LocalSyncStore {
    suspend fun pending(): List<AllergyRecordEntity>
    suspend fun finishUpload(sent: AllergyRecordEntity, result: UploadResult): Boolean
    suspend fun mergeRemote(records: List<AllergyRecordEntity>)
}

class RoomSyncStore(private val dao: AllergyRecordDao) : LocalSyncStore {
    override suspend fun pending() = dao.pending()
    override suspend fun finishUpload(sent: AllergyRecordEntity, result: UploadResult) =
        dao.finishUpload(sent, result.remote, result.conflict)
    override suspend fun mergeRemote(records: List<AllergyRecordEntity>) = dao.mergeRemote(records)
}

interface CloudSyncStore {
    suspend fun push(record: AllergyRecordEntity): UploadResult
    suspend fun pull(): List<AllergyRecordEntity>
}

class SyncAccountChangedException : Exception()
class SyncPendingException : Exception()

class SyncEngine(
    private val local: LocalSyncStore,
    private val cloud: CloudSyncStore,
    private val isCurrentAccount: () -> Boolean
) {
    private fun requireAccount() { if (!isCurrentAccount()) throw SyncAccountChangedException() }

    suspend fun sync(): Int {
        var conflictCopies = 0
        // Bound each run; WorkManager retries if large/new queues remain.
        repeat(4) {
            requireAccount()
            for (sent in local.pending().take(100)) {
                requireAccount()
                val result = cloud.push(sent)
                requireAccount()
                if (local.finishUpload(sent, result)) conflictCopies++
            }
            requireAccount()
            val remote = cloud.pull()
            requireAccount()
            local.mergeRemote(remote)
            if (local.pending().isEmpty()) return conflictCopies
        }
        throw SyncPendingException()
    }
}
