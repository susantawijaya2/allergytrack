package com.example.allergytrack.sync

import android.content.Context
import androidx.work.*
import com.example.allergytrack.auth.FirebaseSession
import com.example.allergytrack.data.AccountLocalStorage
import com.example.allergytrack.data.AllergyDatabase
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

class DiarySyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val uid = inputData.getString("uid") ?: return failure("CONFIG")
        val session = FirebaseSession.getInstance(applicationContext)
        if (!session.isConfigured) return failure("CONFIG")
        fun isCurrent() = session.user.value?.uid == uid
        if (!isCurrent()) return Result.success()
        return try {
            val storage = AccountLocalStorage(applicationContext)
            if (storage.needsLegacyChoice(uid)) return failure("CHOICE")
            if (!isCurrent()) return Result.success()
            val dao = AllergyDatabase.getInstance(applicationContext, storage.databaseName(uid)).allergyRecordDao()
            val copies = SyncEngine(RoomSyncStore(dao), FirestoreCloudStore(uid), ::isCurrent).sync()
            Result.success(workDataOf("status" to "OK", "finishedAt" to System.currentTimeMillis(), "conflictCopies" to copies))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: SyncAccountChangedException) {
            Result.success()
        } catch (_: SyncPendingException) {
            Result.retry()
        } catch (error: FirebaseFirestoreException) {
            when (error.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> failure("PERMISSION")
                FirebaseFirestoreException.Code.UNAUTHENTICATED -> failure("AUTH")
                FirebaseFirestoreException.Code.FAILED_PRECONDITION,
                FirebaseFirestoreException.Code.NOT_FOUND,
                FirebaseFirestoreException.Code.INVALID_ARGUMENT -> failure("CONFIG")
                else -> Result.retry()
            }
        } catch (_: CloudDataException) {
            failure("DATA")
        } catch (_: Exception) {
            // Room remains the durable queue if local storage/network is temporarily unavailable.
            Result.retry()
        }
    }

    private fun failure(reason: String) = Result.failure(workDataOf("status" to reason, "finishedAt" to System.currentTimeMillis()))
}

object SyncScheduler {
    fun workName(uid: String): String {
        require(uid.isNotBlank())
        val hash = java.security.MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
            .joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }
        return "diary-sync-$hash"
    }

    fun enqueue(context: Context, uid: String) {
        val request = OneTimeWorkRequestBuilder<DiarySyncWorker>()
            .setInputData(workDataOf("uid" to uid))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName(uid), ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
}
