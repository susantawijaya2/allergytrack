package com.example.allergytrack

import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.util.buildJournalCalendarMonth
import com.example.allergytrack.util.calendarDayKey
import com.example.allergytrack.util.calendarMonthIndex
import com.example.allergytrack.util.formatJournalCalendarDate
import com.example.allergytrack.util.journalRecordDayKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class JournalCalendarTest {
    private val utc = TimeZone.getTimeZone("UTC")

    private fun millis(value: String) = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
        .apply { timeZone = utc }.parse(value)!!.time

    private fun record(id: Long, date: String) = AllergyRecord(id, date, "08:00", "Makanan $id", "Kulit", "09:00")

    @Test fun december2026StartsOnTuesdayAndDisablesDatesAfterTheThirteenth() {
        val today = millis("2026-12-13 19:52")
        val month = buildJournalCalendarMonth(
            calendarMonthIndex(today, utc),
            listOf(record(1, "06 Des 2026"), record(2, "06 Des 2026"), record(3, "14 Des 2026")),
            today,
            utc
        )
        assertEquals("Desember 2026", month.title)
        assertNull(month.weeks.first().first().dateKey)
        assertEquals("2026-12-01", month.weeks.first()[1].dateKey)
        assertEquals(35, month.weeks.sumOf { it.size })
        assertEquals(2, month.weeks.flatten().first { it.dayOfMonth == 6 }.recordCount)
        assertTrue(month.weeks.flatten().first { it.dayOfMonth == 13 }.isToday)
        assertFalse(month.weeks.flatten().first { it.dayOfMonth == 13 }.isFuture)
        assertTrue(month.weeks.flatten().first { it.dayOfMonth == 14 }.isFuture)
        assertEquals(1, month.weeks.flatten().first { it.dayOfMonth == 14 }.recordCount)
        assertFalse(month.canGoNext)
    }

    @Test fun monthNavigationAndFutureBoundaryCrossTheYear() {
        val today = millis("2027-01-02 12:00")
        val january = buildJournalCalendarMonth(calendarMonthIndex(today, utc), emptyList(), today, utc)
        val december = buildJournalCalendarMonth(calendarMonthIndex(today, utc) - 1, emptyList(), today, utc)
        assertEquals("Januari 2027", january.title)
        assertTrue(january.weeks.flatten().first { it.dayOfMonth == 3 }.isFuture)
        assertFalse(january.weeks.flatten().first { it.dayOfMonth == 2 }.isFuture)
        assertTrue(december.canGoNext)
        assertFalse(december.weeks.flatten().first { it.dayOfMonth == 31 }.isFuture)
    }

    @Test fun leapDayExistsAndInvalidRecordDatesCannotCreateMarkers() {
        val today = millis("2024-03-01 12:00")
        val february = buildJournalCalendarMonth(
            calendarMonthIndex(today, utc) - 1,
            listOf(record(1, "29 Feb 2024"), record(2, "31 Feb 2024"), record(3, "29 Feb 2024 ekstra")),
            today,
            utc
        )
        assertEquals("2024-02-29", february.weeks.flatten().first { it.dayOfMonth == 29 }.dateKey)
        assertEquals(1, february.weeks.flatten().first { it.dayOfMonth == 29 }.recordCount)
        assertEquals(29, february.weeks.flatten().count { it.dayOfMonth != null })
        assertNull(journalRecordDayKey("31 Feb 2024", utc))
        assertNull(journalRecordDayKey("29 Feb 2024 ekstra", utc))
    }

    @Test fun localDayUsesDeviceZoneInsteadOfUtcDay() {
        val jakarta = TimeZone.getTimeZone("Asia/Jakarta")
        val instant = millis("2026-12-12 18:00")
        assertEquals("2026-12-12", calendarDayKey(instant, utc))
        assertEquals("2026-12-13", calendarDayKey(instant, jakarta))
        assertEquals("2026-12-13", journalRecordDayKey("13 Des 2026", jakarta))
        val month = buildJournalCalendarMonth(calendarMonthIndex(instant, jakarta), emptyList(), instant, jakarta)
        assertTrue(month.weeks.flatten().first { it.dayOfMonth == 13 }.isToday)
        assertTrue(month.weeks.flatten().first { it.dayOfMonth == 14 }.isFuture)
    }

    @Test fun selectedDayHeadingIncludesWeekdayWithoutTheYear() {
        assertEquals("Minggu, 6 Desember", formatJournalCalendarDate("2026-12-06"))
        assertNull(formatJournalCalendarDate("2026-02-31"))
    }
}
