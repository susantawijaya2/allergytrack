package com.example.allergytrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface AllergyRecordDao {
    @Query("SELECT * FROM allergy_records WHERE deleted = 0 ORDER BY id DESC")
    fun observeAll(): Flow<List<AllergyRecordEntity>>

    @Insert
    suspend fun insert(record: AllergyRecordEntity): Long

    @Query("SELECT * FROM allergy_records WHERE dirty = 1 ORDER BY id")
    suspend fun pending(): List<AllergyRecordEntity>

    @Query("SELECT COUNT(*) FROM allergy_records WHERE dirty = 1")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM allergy_records WHERE id = :id")
    suspend fun findById(id: Long): AllergyRecordEntity?

    @Query("SELECT * FROM allergy_records WHERE cloudId = :cloudId")
    suspend fun findByCloudId(cloudId: String): AllergyRecordEntity?

    @Update
    suspend fun writeEntity(record: AllergyRecordEntity): Int

    @Transaction
    suspend fun update(record: AllergyRecordEntity): Int {
        val stored = findById(record.id)?.takeUnless { it.deleted } ?: return 0
        return writeEntity(stored.copy(
            tanggalPaparan = record.tanggalPaparan, jamMakan = record.jamMakan, namaMakanan = record.namaMakanan,
            kategoriKeluhan = record.kategoriKeluhan, jamKeluhan = record.jamKeluhan,
            tindakan = record.tindakan, catatanTambahan = record.catatanTambahan,
            mutationId = UUID.randomUUID().toString(), dirty = true
        ))
    }

    @Transaction
    suspend fun updateFromDraft(record: AllergyRecordEntity, expectedMutationId: String): Int {
        val stored = findById(record.id)?.takeUnless { it.deleted } ?: return 0
        if (stored.mutationId != expectedMutationId) {
            insert(record.copy(id = 0, cloudId = UUID.randomUUID().toString(), mutationId = UUID.randomUUID().toString(),
                remoteRevision = 0, dirty = true, deleted = false, namaMakanan = "${record.namaMakanan} (salinan konflik)"))
            return 2
        }
        return update(record)
    }

    @Transaction
    suspend fun deleteById(id: Long): Int {
        val stored = findById(id)?.takeUnless { it.deleted } ?: return 0
        return writeEntity(stored.withoutContent().copy(mutationId = UUID.randomUUID().toString(), dirty = true))
    }

    @Transaction
    suspend fun finishUpload(sent: AllergyRecordEntity, remote: AllergyRecordEntity, conflict: Boolean): Boolean {
        require(sent.cloudId == remote.cloudId)
        val current = findByCloudId(sent.cloudId) ?: return false
        if (remote.deleted) {
            val preserveLocalEdit = current.dirty && !current.deleted && current.mutationId != remote.mutationId
            if (preserveLocalEdit) {
                insert(current.copy(id = 0, cloudId = UUID.randomUUID().toString(),
                    mutationId = UUID.randomUUID().toString(), remoteRevision = 0, dirty = true,
                    namaMakanan = "${current.namaMakanan} (salinan konflik)"))
            }
            writeEntity(remote.withoutContent().copy(id = current.id, dirty = false,
                remoteRevision = maxOf(current.remoteRevision, remote.remoteRevision)))
            return preserveLocalEdit
        }
        if (current.deleted || current.mutationId != sent.mutationId) {
            if (!conflict && remote.remoteRevision > current.remoteRevision) {
                writeEntity(current.copy(remoteRevision = remote.remoteRevision))
            }
            return false
        }
        if (remote.remoteRevision < current.remoteRevision) return false
        val preserveConflict = conflict && current.dirty
        if (preserveConflict) {
            insert(current.copy(id = 0, cloudId = UUID.randomUUID().toString(), mutationId = UUID.randomUUID().toString(),
                remoteRevision = 0, dirty = true, namaMakanan = "${current.namaMakanan} (salinan konflik)"))
        }
        writeEntity(remote.copy(id = current.id, dirty = false))
        return preserveConflict
    }

    @Transaction
    suspend fun mergeRemote(records: List<AllergyRecordEntity>) {
        for (remote in records) {
            require(remote.cloudId.isNotBlank())
            val current = findByCloudId(remote.cloudId)
            val clean = (if (remote.deleted) remote.withoutContent() else remote).copy(dirty = false)
            when {
                current == null -> insert(clean.copy(id = 0))
                remote.deleted -> {
                    if (current.dirty && !current.deleted && current.mutationId != remote.mutationId) {
                        insert(current.copy(id = 0, cloudId = UUID.randomUUID().toString(),
                            mutationId = UUID.randomUUID().toString(), remoteRevision = 0, dirty = true,
                            namaMakanan = "${current.namaMakanan} (salinan konflik)"))
                    }
                    writeEntity(clean.copy(id = current.id,
                        remoteRevision = maxOf(current.remoteRevision, remote.remoteRevision)))
                }
                current.deleted || current.dirty -> Unit
                remote.remoteRevision > current.remoteRevision -> writeEntity(clean.copy(id = current.id))
            }
        }
    }
}
