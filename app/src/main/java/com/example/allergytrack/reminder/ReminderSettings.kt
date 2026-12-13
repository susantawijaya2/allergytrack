package com.example.allergytrack.reminder

import java.util.Calendar
import java.util.TimeZone

private const val ALL_DAYS = 0b11111110

data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0,
    val daysMask: Int = ALL_DAYS
) {
    fun includes(dayOfWeek: Int): Boolean = daysMask and (1 shl dayOfWeek) != 0
}

/** Returns the next selected local day and time, or null when no day is selected. */
fun nextReminderAt(
    nowMillis: Long,
    settings: ReminderSettings,
    timeZone: TimeZone = TimeZone.getDefault()
): Long? {
    if (!settings.enabled || settings.daysMask and ALL_DAYS == 0) return null
    require(settings.hour in 0..23 && settings.minute in 0..59)
    for (offset in 0..7) {
        val candidate = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, offset)
            set(Calendar.HOUR_OF_DAY, settings.hour)
            set(Calendar.MINUTE, settings.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (settings.includes(candidate.get(Calendar.DAY_OF_WEEK)) && candidate.timeInMillis > nowMillis) {
            return candidate.timeInMillis
        }
    }
    return null
}
