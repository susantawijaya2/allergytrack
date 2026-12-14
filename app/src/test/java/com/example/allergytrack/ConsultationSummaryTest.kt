package com.example.allergytrack

import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.util.selectConsultationRecords
import org.junit.Assert.assertEquals
import org.junit.Test

class ConsultationSummaryTest {
    private fun record(id: Long, date: String, category: String) =
        AllergyRecord(id, date, "08:00", "Makanan $id", category, "08:30")

    @Test fun selectsInclusiveDatesAndCategoryInNewestOrder() {
        val records = listOf(
            record(1, "01 Des 2026", "Kulit"),
            record(2, "03 Des 2026", "Pencernaan"),
            record(3, "06 Des 2026", "Kulit"),
            record(4, "07 Des 2026", "Kulit")
        )
        assertEquals(listOf(3L, 1L),
            selectConsultationRecords(records, "2026-12-01", "2026-12-06", "Kulit").map { it.id })
    }

    @Test fun excludesInvalidDatesAndIncludesOtherDetails() {
        val records = listOf(
            record(1, "31 Feb 2026", "Lainnya"),
            record(2, "04 Des 2026", "Lainnya (pusing)")
        )
        assertEquals(listOf(2L),
            selectConsultationRecords(records, "2026-12-01", "2026-12-06", "Lainnya").map { it.id })
    }
}
