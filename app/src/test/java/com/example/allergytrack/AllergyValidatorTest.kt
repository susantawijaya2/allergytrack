package com.example.allergytrack

import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.util.AllergyValidator
import com.example.allergytrack.util.latestExposureDateUtc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class AllergyValidatorTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val jakarta = TimeZone.getTimeZone("Asia/Jakarta")

    private fun millis(value: String): Long = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
        .apply { timeZone = utc }.parse(value)!!.time

    private fun form(date: String) = AllergyFormState(
        tanggalPaparan = date,
        jamMakan = "08:00",
        namaMakanan = "Roti telur",
        kategoriKeluhan = "Kulit",
        jamKeluhan = "08:30"
    )

    @Test fun todayAndPastAreValidButTomorrowIsRejected() {
        val today = millis("2026-12-13 12:00")
        assertTrue(AllergyValidator.validate(form("13 Des 2026"), today, jakarta).second)
        assertTrue(AllergyValidator.validate(form("06 Des 2026"), today, jakarta).second)
        val (future, accepted) = AllergyValidator.validate(form("14 Des 2026"), today, jakarta)
        assertFalse(accepted)
        assertEquals("Tanggal paparan tidak boleh di masa depan", future.tanggalError)
    }

    @Test fun blankAndMalformedDateHaveDifferentErrors() {
        val now = millis("2026-12-13 12:00")
        val (blank, blankAccepted) = AllergyValidator.validate(form("  "), now, utc)
        assertFalse(blankAccepted)
        assertEquals("Tanggal paparan wajib diisi", blank.tanggalError)
        for (date in listOf("31 Feb 2026", "14 Des 2026 ekstra", "tanggal lama")) {
            val (malformed, accepted) = AllergyValidator.validate(form(date), now, utc)
            assertFalse(accepted)
            assertEquals("Tanggal paparan tidak valid", malformed.tanggalError)
        }
    }

    @Test fun timezoneBoundaryUsesTheDevicesCivilDay() {
        val now = millis("2026-12-12 18:00") // Jakarta: 13 Dec, UTC: 12 Dec.
        assertTrue(AllergyValidator.validate(form("13 Des 2026"), now, jakarta).second)
        val (utcResult, utcAccepted) = AllergyValidator.validate(form("13 Des 2026"), now, utc)
        assertFalse(utcAccepted)
        assertEquals("Tanggal paparan tidak boleh di masa depan", utcResult.tanggalError)
        assertEquals(millis("2026-12-13 00:00"), latestExposureDateUtc(now, jakarta))
        assertEquals(millis("2026-12-12 00:00"), latestExposureDateUtc(now, utc))
    }

    @Test fun leapDayIsValidAndAStaleDateErrorClearsOnCorrection() {
        val leapDay = millis("2024-02-29 18:00")
        val (fixed, accepted) = AllergyValidator.validate(
            form("29 Feb 2024").copy(tanggalError = "Tanggal paparan tidak valid"), leapDay, utc
        )
        assertTrue(accepted)
        assertNull(fixed.tanggalError)
        val (invalid, invalidAccepted) = AllergyValidator.validate(form("29 Feb 2023"), leapDay, utc)
        assertFalse(invalidAccepted)
        assertEquals("Tanggal paparan tidak valid", invalid.tanggalError)
    }

    @Test fun malformedClockTimesAreRejectedAndCorrectedValuesClearErrors() {
        val now = millis("2026-12-13 12:00")
        for (time in listOf("24:00", "09:60", "9:05", "pagi")) {
            val (meal, mealAccepted) = AllergyValidator.validate(form("13 Des 2026").copy(jamMakan = time), now, jakarta)
            assertFalse(mealAccepted)
            assertEquals("Jam makan tidak valid", meal.jamMakanError)

            val (symptom, symptomAccepted) = AllergyValidator.validate(form("13 Des 2026").copy(jamKeluhan = time), now, jakarta)
            assertFalse(symptomAccepted)
            assertEquals("Jam keluhan tidak valid", symptom.jamKeluhanError)
        }
        val (corrected, accepted) = AllergyValidator.validate(
            form("13 Des 2026").copy(jamMakanError = "Jam makan tidak valid", jamKeluhanError = "Jam keluhan tidak valid"),
            now, jakarta
        )
        assertTrue(accepted)
        assertNull(corrected.jamMakanError)
        assertNull(corrected.jamKeluhanError)
    }
}
