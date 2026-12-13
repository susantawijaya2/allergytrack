package com.example.allergytrack.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** DatePicker stores a selected civil date as UTC midnight, even when the device is elsewhere. */
fun latestExposureDateUtc(
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = TimeZone.getDefault()
): Long {
    val localToday = Calendar.getInstance(zone, Locale.ROOT).apply { timeInMillis = nowMillis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC"), Locale.ROOT).apply {
        clear()
        set(
            localToday.get(Calendar.YEAR),
            localToday.get(Calendar.MONTH),
            localToday.get(Calendar.DAY_OF_MONTH)
        )
    }.timeInMillis
}
