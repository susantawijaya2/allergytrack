package com.example.allergytrack.sync

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.allergytrack.AllergyTrackApp
import com.example.allergytrack.R
import com.example.allergytrack.auth.AuthUser
import com.example.allergytrack.data.AllergyRecordDao
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SyncedDiary(dao: AllergyRecordDao, user: AuthUser, onSignOut: () -> Unit, isSigningOut: Boolean) {
    val context = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    val queue: () -> Unit = remember(context, user.uid) { { SyncScheduler.enqueue(context, user.uid) } }
    DisposableEffect(owner, queue) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_START) queue() }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val pendingFlow = remember(dao) { dao.observePendingCount() }
    val pending by pendingFlow.collectAsState(initial = 0)
    val workFlow = remember(context, user.uid) {
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(SyncScheduler.workName(user.uid))
    }
    val work by workFlow.collectAsState(initial = emptyList())
    val running = work.any { it.state == WorkInfo.State.RUNNING }
    val queued = work.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }
    val last = work.maxByOrNull { it.outputData.getLong("finishedAt", 0) }
    val lastStatus = last?.outputData?.getString("status")
    val summary = when {
        running -> stringResource(R.string.sync_running)
        queued -> pluralStringResource(R.plurals.sync_waiting, pending, pending)
        lastStatus == "PERMISSION" || lastStatus == "CONFIG" -> stringResource(R.string.sync_setup_error)
        lastStatus == "AUTH" -> stringResource(R.string.sync_auth_error)
        lastStatus == "DATA" -> stringResource(R.string.sync_data_error)
        pending > 0 -> pluralStringResource(R.plurals.sync_pending, pending, pending)
        lastStatus == "OK" -> {
            val time = SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID"))
                .format(Date(last!!.outputData.getLong("finishedAt", 0)))
            val copies = last.outputData.getInt("conflictCopies", 0)
            stringResource(R.string.sync_done, time) + if (copies > 0) "\n" + pluralStringResource(R.plurals.sync_conflict_copies, copies, copies) else ""
        }
        else -> stringResource(R.string.sync_initial)
    }
    AllergyTrackApp(dao, user, onSignOut, isSigningOut = isSigningOut,
        onLocalCommit = queue, onSync = queue, syncStatus = summary, isSyncing = running || queued)
}
