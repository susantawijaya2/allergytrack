package com.example.allergytrack

import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.util.JournalCriteria
import com.example.allergytrack.util.JournalPeriod
import com.example.allergytrack.util.JournalSort
import com.example.allergytrack.util.queryJournalRecords
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class JournalQueryTest {
    private val zone = TimeZone.getTimeZone("UTC")

    private fun record(
        id: Long,
        food: String = "Roti telur",
        category: String = "Kulit",
        date: String = "06 Des 2026",
        time: String = "08:00"
    ) = AllergyRecord(id, date, time, food, category, "09:00")

    @Test fun searchNormalizesCaseAndSpacesAndCombinesWithCategory() {
        val records = listOf(
            record(1, "Roti   Telur", "Kulit"),
            record(2, "Mi udang", "Lainnya (Pusing)"),
            record(3, "roti telur", "Pencernaan")
        )
        assertEquals(
            listOf(1L),
            queryJournalRecords(records, JournalCriteria(search = "  ROTI  telur ", category = "kulit"), zone = zone).map { it.id }
        )
        assertEquals(
            listOf(2L),
            queryJournalRecords(records, JournalCriteria(category = "Lainnya"), zone = zone).map { it.id }
        )
    }

    @Test fun sevenDaysIncludesTodayAndSixPreviousDatesAcrossYearButNotFuture() {
        val records = listOf(
            record(1, date = "26 Des 2026"),
            record(2, date = "27 Des 2026"),
            record(3, date = "02 Jan 2027"),
            record(4, date = "03 Jan 2027"),
            record(5, date = "31 Feb 2026")
        )
        assertEquals(
            listOf(3L, 2L),
            queryJournalRecords(records, JournalCriteria(period = JournalPeriod.LAST_SEVEN_DAYS), now = millis("02 Jan 2027 12:00"), zone = zone).map { it.id }
        )
    }

    @Test fun thisMonthUsesCalendarMonthAndRejectsMalformedDates() {
        val records = listOf(
            record(1, date = "30 Nov 2026"),
            record(2, date = "01 Des 2026"),
            record(3, date = "31 Des 2026"),
            record(4, date = "01 Jan 2027"),
            record(5, date = "03 Des 2026 ekstra")
        )
        assertEquals(
            listOf(3L, 2L),
            queryJournalRecords(records, JournalCriteria(period = JournalPeriod.THIS_MONTH), now = millis("09 Des 2026 12:00"), zone = zone).map { it.id }
        )
    }

    @Test fun newestAndOldestUseExposureDateAndTimeNotRoomIdAndKeepUnknownDatesLast() {
        val records = listOf(
            record(900, date = "05 Des 2026", time = "10:00"),
            record(2, date = "06 Des 2026", time = "08:00"),
            record(10, date = "06 Des 2026", time = "18:00"),
            record(1000, date = "tanggal lama", time = "00:00")
        )
        assertEquals(listOf(10L, 2L, 900L, 1000L), queryJournalRecords(records, zone = zone).map { it.id })
        assertEquals(
            listOf(900L, 2L, 10L, 1000L),
            queryJournalRecords(records, JournalCriteria(sort = JournalSort.OLDEST), zone = zone).map { it.id }
        )
    }

    private fun millis(dateTime: String) = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"))
        .apply { timeZone = zone }.parse(dateTime)!!.time
}
