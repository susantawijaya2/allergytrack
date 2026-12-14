package com.example.allergytrack.util

import com.example.allergytrack.model.AllergyFormState
import java.util.TimeZone

object AllergyValidator {
    private val validTime = Regex("^(?:[01][0-9]|2[0-3]):[0-5][0-9]$")

    fun validate(
        state: AllergyFormState,
        nowMillis: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault()
    ): Pair<AllergyFormState, Boolean> {
        val dateKey = journalRecordDayKey(state.tanggalPaparan, zone)
        val tanggalErr = when {
            state.tanggalPaparan.isBlank() -> "Tanggal paparan wajib diisi"
            dateKey == null -> "Tanggal paparan tidak valid"
            dateKey > calendarDayKey(nowMillis, zone) -> "Tanggal paparan tidak boleh di masa depan"
            else -> null
        }
        val jamMakanErr = when {
            state.jamMakan.isBlank() -> "Jam makan wajib diisi"
            !validTime.matches(state.jamMakan.trim()) -> "Jam makan tidak valid"
            else -> null
        }
        val namaMakananErr = when {
            state.namaMakanan.isBlank() -> "Nama makanan wajib diisi"
            state.namaMakanan.trim().length < 2 -> "Nama makanan minimal 2 karakter"
            else -> null
        }
        val kategoriErr = if (state.kategoriKeluhan.isBlank()) "Kategori keluhan wajib dipilih" else null
        val jamKeluhanErr = when {
            state.jamKeluhan.isBlank() -> "Jam keluhan wajib diisi"
            !validTime.matches(state.jamKeluhan.trim()) -> "Jam keluhan tidak valid"
            else -> null
        }

        val isValid = (tanggalErr == null) &&
                (jamMakanErr == null) &&
                (namaMakananErr == null) &&
                (kategoriErr == null) &&
                (jamKeluhanErr == null)

        val updatedState = state.copy(
            tanggalError = tanggalErr,
            jamMakanError = jamMakanErr,
            namaMakananError = namaMakananErr,
            kategoriError = kategoriErr,
            jamKeluhanError = jamKeluhanErr
        )

        return Pair(updatedState, isValid)
    }
}
