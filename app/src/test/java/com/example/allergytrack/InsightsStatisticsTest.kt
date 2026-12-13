package com.example.allergytrack

import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.util.calculateInsights
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class InsightsStatisticsTest {
    private val zone = TimeZone.getTimeZone("Asia/Jakarta")
    private fun now(value: String) = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
        .apply { timeZone = zone }.parse(value)!!.time
    private fun record(id: Long, date: String, food: String, category: String) =
        AllergyRecord(id, date, "08:00", food, category, "08:30")

    @Test fun emptyRecordsHaveZeroCountsAndNoInventedFood() {
        val result = calculateInsights(emptyList(), now("2026-12-13 12:00"), zone)
        assertEquals(0, result.total)
        assertEquals(0, result.lastSevenDays)
        assertEquals(7, result.days.size)
        assertEquals(0, result.categories.sumOf { it.count })
        assertNull(result.frequentFood)
    }

    @Test fun sevenDaysIncludesTodayAndSixEarlierDaysAcrossYearOnly() {
        val records = listOf(
            record(1, "27 Des 2026", "Roti", "Kulit"),
            record(2, "28 Des 2026", "Roti", "Kulit"),
            record(3, "03 Jan 2027", "Mi", "Pencernaan"),
            record(4, "04 Jan 2027", "Mi", "Pencernaan"),
            record(5, "31 Feb 2026", "Mi", "Pencernaan")
        )
        val result = calculateInsights(records, now("2027-01-03 12:00"), zone)
        assertEquals(5, result.total)
        assertEquals(2, result.lastSevenDays)
        assertEquals(1, result.days.first().count)
        assertEquals(1, result.days.last().count)
        assertEquals(2, result.days.sumOf { it.count })
    }

    @Test fun categoriesUseExactBaseNameAndFoodNamesNormalizeCaseAndWhitespace() {
        val records = listOf(
            record(1, "13 Des 2026", " Roti   telur ", "Kulit"),
            record(2, "13 Des 2026", "roti telur", "kulit"),
            record(3, "12 Des 2026", "Mi udang", "Lainnya (Pusing)"),
            record(4, "12 Des 2026", "Sup", "Kulit lain")
        )
        val result = calculateInsights(records, now("2026-12-13 12:00"), zone)
        assertEquals(listOf(2, 0, 0, 1), result.categories.map { it.count })
        assertEquals("Roti telur", result.frequentFood)
        assertEquals(2, result.frequentFoodCount)
    }

    @Test fun deviceDayBoundaryCountsLocalToday() {
        val instant = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }.parse("2026-12-12 18:00")!!.time
        val result = calculateInsights(listOf(record(1, "13 Des 2026", "Roti", "Kulit")), instant, zone)
        assertEquals(1, result.days.last().count)
        assertEquals(1, result.lastSevenDays)
    }
}
