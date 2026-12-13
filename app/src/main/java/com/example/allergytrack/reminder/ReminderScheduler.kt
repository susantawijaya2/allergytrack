package com.example.allergytrack.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.content.edit

class ReminderStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("diary_reminders", Context.MODE_PRIVATE)

    fun read(uid: String) = ReminderSettings(
        enabled = preferences.getBoolean("$uid.enabled", false),
        hour = preferences.getInt("$uid.hour", 20),
        minute = preferences.getInt("$uid.minute", 0),
        daysMask = preferences.getInt("$uid.days", 0b11111110)
    )

    fun write(uid: String, settings: ReminderSettings) {
        preferences.edit {
            putBoolean("$uid.enabled", settings.enabled)
            putInt("$uid.hour", settings.hour)
            putInt("$uid.minute", settings.minute)
            putInt("$uid.days", settings.daysMask)
        }
    }

    fun activeUid(): String? = preferences.getString("active_uid", null)

    fun setActiveUid(uid: String?) {
        preferences.edit { putString("active_uid", uid) }
    }
}

object ReminderScheduler {
    private const val ACTION_REMIND = "com.example.allergytrack.REMIND_DIARY"
    const val EXTRA_UID = "uid"

    fun activate(context: Context, uid: String) {
        val store = ReminderStore(context)
        cancel(context)
        store.setActiveUid(uid)
        schedule(context, uid, store.read(uid))
    }

    fun deactivate(context: Context) {
        cancel(context)
        ReminderStore(context).setActiveUid(null)
    }

    fun rescheduleActive(context: Context) {
        val store = ReminderStore(context)
        cancel(context)
        store.activeUid()?.let { schedule(context, it, store.read(it)) }
    }

    internal fun onAlarm(context: Context, uid: String) {
        val store = ReminderStore(context)
        if (store.activeUid() != uid) return
        schedule(context, uid, store.read(uid))
    }

    private fun schedule(context: Context, uid: String, settings: ReminderSettings) {
        val next = nextReminderAt(System.currentTimeMillis(), settings) ?: return
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pendingIntent(context, uid))
    }

    private fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmManager.cancel(pendingIntent(context, ""))
    }

    private fun pendingIntent(context: Context, uid: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND).putExtra(EXTRA_UID, uid)
        return PendingIntent.getBroadcast(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
