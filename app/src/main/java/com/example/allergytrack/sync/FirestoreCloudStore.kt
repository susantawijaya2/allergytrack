package com.example.allergytrack.sync

import com.example.allergytrack.data.AllergyRecordEntity
import com.example.allergytrack.data.withoutContent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

class CloudDataException : Exception("Format catatan cloud tidak didukung")

class FirestoreCloudStore(private val uid: String) : CloudSyncStore {
    private val collection = FirestoreConnection.database.collection("users").document(uid).collection("records")
    private fun requireAccount() {
        if (FirebaseAuth.getInstance().currentUser?.uid != uid) throw SyncAccountChangedException()
    }

    override suspend fun push(record: AllergyRecordEntity): UploadResult {
        requireAccount()
        val reference = collection.document(record.cloudId)
        val result = FirestoreConnection.database.runTransaction { transaction ->
            requireAccount()
            val document = transaction.get(reference)
            val remote = if (document.exists()) document.toLocalRecord() else null
            when (decideUpload(record, remote)) {
                UploadAction.ALREADY_APPLIED, UploadAction.REMOTE_DELETED -> UploadResult(checkNotNull(remote))
                UploadAction.CONFLICT -> UploadResult(checkNotNull(remote), conflict = true)
                UploadAction.REMOTE_MISSING -> {
                    // A previously acknowledged document missing on the server must not be resurrected.
                    val tombstone = record.withoutContent().copy(remoteRevision = 1, dirty = false)
                    transaction.set(reference, tombstone.toCloudFields())
                    UploadResult(tombstone)
                }
                UploadAction.WRITE -> {
                    val next = (if (record.deleted) record.withoutContent() else record)
                        .copy(remoteRevision = (remote?.remoteRevision ?: 0) + 1, dirty = false)
                    transaction.set(reference, next.toCloudFields())
                    UploadResult(next)
                }
            }
        }.await()
        requireAccount()
        return result
    }

    override suspend fun pull(): List<AllergyRecordEntity> {
        requireAccount()
        val snapshot = collection.get(Source.SERVER).await()
        requireAccount()
        return snapshot.documents.map { it.toLocalRecord() }
    }
}

internal fun AllergyRecordEntity.toCloudFields(): Map<String, Any> = mapOf(
    "tanggalPaparan" to tanggalPaparan, "jamMakan" to jamMakan, "namaMakanan" to namaMakanan,
    "kategoriKeluhan" to kategoriKeluhan, "jamKeluhan" to jamKeluhan, "tindakan" to tindakan,
    "catatanTambahan" to catatanTambahan, "mutationId" to mutationId,
    "remoteRevision" to remoteRevision, "deleted" to deleted, "updatedAt" to FieldValue.serverTimestamp()
)

private fun DocumentSnapshot.toLocalRecord(): AllergyRecordEntity {
    fun text(field: String) = get(field) as? String ?: throw CloudDataException()
    val revision = get("remoteRevision") as? Long ?: throw CloudDataException()
    val isDeleted = get("deleted") as? Boolean ?: throw CloudDataException()
    if (revision < 1 || id.isBlank()) throw CloudDataException()
    return AllergyRecordEntity(
        tanggalPaparan = text("tanggalPaparan"), jamMakan = text("jamMakan"), namaMakanan = text("namaMakanan"),
        kategoriKeluhan = text("kategoriKeluhan"), jamKeluhan = text("jamKeluhan"), tindakan = text("tindakan"),
        catatanTambahan = text("catatanTambahan"), cloudId = id, mutationId = text("mutationId"),
        remoteRevision = revision, dirty = false, deleted = isDeleted
    )
}

private object FirestoreConnection {
    val database: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply {
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
        }
    }
}
