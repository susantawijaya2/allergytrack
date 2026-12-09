package com.example.allergytrack

import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.util.calculateHomeStatistics
import com.example.allergytrack.util.homeWeekDays
import org.junit.Assert.*
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class HomeStatisticsTest {
    private val zone = TimeZone.getTimeZone("UTC")
    private fun record(id: Long, food: String = "Roti telur", category: String = "Kulit", date: String = "06 Des 2026", time: String = "08:00") =
        AllergyRecord(id, date, time, food, category, "08:35")

    @Test fun emptyRecordsHaveNoInventedStatistics() {
        val result = calculateHomeStatistics(emptyList(), zone)
        assertEquals(0, result.total)
        assertEquals(0, result.categoryCount)
        assertEquals(0, result.frequentFoodCount)
        assertNull(result.frequentFood)
        assertNull(result.latest)
    }

    @Test fun foodNamesIgnoreCaseAndRepeatedSpacesAndOtherCategoriesGroupTogether() {
        val result = calculateHomeStatistics(listOf(
            record(1, " Roti   telur ", "Kulit"),
            record(2, "roti telur", "kulit"),
            record(3, "Mi udang", "Lainnya (Pusing)"),
            record(4, "Mi", "Lainnya (Lelah)")
        ), zone)
        assertEquals(4, result.total)
        assertEquals(2, result.categoryCount)
        assertEquals("Roti telur", result.frequentFood)
        assertEquals(2, result.frequentFoodCount)
    }

    @Test fun latestUsesExposureDateAndTimeRatherThanInputOrderOrId() {
        val newest = record(1, date = "06 Des 2026", time = "18:00")
        val result = calculateHomeStatistics(listOf(record(999, date = "tanggal tidak valid"), record(9), newest, record(100, date = "05 Des 2026")), zone)
        assertEquals(newest, result.latest)
    }

    @Test fun invalidDatesNeverCrashAndBlankFoodDoesNotBecomeTopFood() {
        val first = record(2, food = " ", date = "31 Feb 2026")
        val result = calculateHomeStatistics(listOf(first, record(1, food = "", date = "06 Des 2026 trailing")), zone)
        assertEquals(2, result.total)
        assertNull(result.frequentFood)
        assertEquals(first, result.latest)
    }

    @Test fun weekStartsOnMondayAcrossMonthBoundaryAndNormalizesDatePadding() {
        val days = homeWeekDays(millis("06 Des 2026"), listOf(record(1, date = "6 Des 2026")), zone)
        assertEquals("30 Nov 2026", days.first().date)
        assertEquals("06 Des 2026", days.last().date)
        assertEquals(7, days.size)
        assertEquals(1, days.count { it.isToday })
        assertTrue(days.last().hasRecords)
        assertFalse(days.first().hasRecords)
    }

    @Test fun weekKeepsCorrectYearAtNewYear() {
        val days = homeWeekDays(millis("01 Jan 2027"), emptyList(), zone)
        assertEquals("28 Des 2026", days.first().date)
        assertEquals("03 Jan 2027", days.last().date)
    }

    @Test fun daylightSavingWeekStillContainsSevenConsecutiveDates() {
        val days = homeWeekDays(millis("08 Mar 2026") + 12 * 60 * 60 * 1000L, emptyList(), TimeZone.getTimeZone("America/New_York"))
        assertEquals("02 Mar 2026", days.first().date)
        assertEquals("08 Mar 2026", days.last().date)
        assertEquals(7, days.map { it.date }.distinct().size)
    }

    private fun millis(date: String) = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).apply { timeZone = zone }.parse(date)!!.time
}
