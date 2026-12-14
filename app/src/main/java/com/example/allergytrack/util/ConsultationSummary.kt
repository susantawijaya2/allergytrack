package com.example.allergytrack.util

import com.example.allergytrack.model.AllergyRecord

fun selectConsultationRecords(
    records: List<AllergyRecord>,
    startKey: String,
    endKey: String,
    category: String?
): List<AllergyRecord> = records.filter { record ->
    val date = journalRecordDayKey(record.tanggalPaparan)
    date != null && date >= startKey && date <= endKey &&
        (category == null || record.kategoriKeluhan == category ||
            (category == "Lainnya" && record.kategoriKeluhan.startsWith("Lainnya (")))
}.sortedWith(compareByDescending<AllergyRecord> { journalRecordDayKey(it.tanggalPaparan) }
    .thenByDescending { it.jamMakan })
