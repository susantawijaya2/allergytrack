package com.example.allergytrack.util

import com.example.allergytrack.model.AllergyRecord
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class JournalCalendarCell(
    val dayOfMonth: Int?,
    val dateKey: String?,
    val isFuture: Boolean = false,
    val isToday: Boolean = false,
    val recordCount: Int = 0
)

data class JournalCalendarMonth(
    val title: String,
    val weeks: List<List<JournalCalendarCell>>,
    val canGoNext: Boolean
)

private val IndonesianCalendarLocale = Locale.forLanguageTag("id-ID")

/** A month number that remains continuous across December/January. */
fun calendarMonthIndex(
    millis: Long = System.currentTimeMillis(),
    zone: TimeZone = TimeZone.getDefault()
): Int = Calendar.getInstance(zone).apply { timeInMillis = millis }
    .let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }

fun calendarDayKey(
    millis: Long,
    zone: TimeZone = TimeZone.getDefault()
): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = zone }
    .format(Date(millis))

/** Invalid dates and legacy free-text values stay in the list, but have no calendar cell. */
fun journalRecordDayKey(
    value: String,
    zone: TimeZone = TimeZone.getDefault()
): String? {
    val trimmed = value.trim()
    val format = SimpleDateFormat("dd MMM yyyy", IndonesianCalendarLocale).apply {
        isLenient = false
        timeZone = zone
    }
    val position = ParsePosition(0)
    val parsed = format.parse(trimmed, position) ?: return null
    if (position.index != trimmed.length) return null
    return calendarDayKey(parsed.time, zone)
}

/** Localized heading for a selected calendar day without a redundant year. */
fun formatJournalCalendarDate(dateKey: String): String? {
    val utc = TimeZone.getTimeZone("UTC")
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
        isLenient = false
        timeZone = utc
    }
    val position = ParsePosition(0)
    val date = parser.parse(dateKey, position) ?: return null
    if (position.index != dateKey.length) return null
    return SimpleDateFormat("EEEE, d MMMM", IndonesianCalendarLocale).apply { timeZone = utc }
        .format(date).replaceFirstChar { it.titlecase(IndonesianCalendarLocale) }
}

/** Monday-first month grid. Blank slots are null; future dates remain present but unselectable. */
fun buildJournalCalendarMonth(
    monthIndex: Int,
    records: List<AllergyRecord>,
    todayMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = TimeZone.getDefault()
): JournalCalendarMonth {
    val year = Math.floorDiv(monthIndex, 12)
    val month = Math.floorMod(monthIndex, 12)
    val first = Calendar.getInstance(zone, IndonesianCalendarLocale).apply {
        clear()
        set(year, month, 1)
    }
    val today = Calendar.getInstance(zone, IndonesianCalendarLocale).apply { timeInMillis = todayMillis }
    val todayKey = calendarDayKey(todayMillis, zone)
    val todayMonthIndex = calendarMonthIndex(todayMillis, zone)
    val title = SimpleDateFormat("MMMM yyyy", IndonesianCalendarLocale).apply { timeZone = zone }
        .format(first.time).replaceFirstChar { it.titlecase(IndonesianCalendarLocale) }
    val recordCounts = records.mapNotNull { journalRecordDayKey(it.tanggalPaparan, zone) }
        .groupingBy { it }.eachCount()
    val leadingBlanks = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalSlots = ((leadingBlanks + daysInMonth + 6) / 7) * 7
    val cells = (0 until totalSlots).map { slot ->
        val day = slot - leadingBlanks + 1
        if (day !in 1..daysInMonth) {
            JournalCalendarCell(null, null)
        } else {
            val key = String.format(Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day)
            JournalCalendarCell(
                dayOfMonth = day,
                dateKey = key,
                isFuture = monthIndex > todayMonthIndex ||
                    (monthIndex == todayMonthIndex && day > today.get(Calendar.DAY_OF_MONTH)),
                isToday = key == todayKey,
                recordCount = recordCounts[key] ?: 0
            )
        }
    }
    return JournalCalendarMonth(title, cells.chunked(7), monthIndex < todayMonthIndex)
}
