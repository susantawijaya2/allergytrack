package com.example.allergytrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.model.AllergyRecord

@Entity(tableName = "allergy_records")
data class AllergyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggalPaparan: String,
    val jamMakan: String,
    val namaMakanan: String,
    val kategoriKeluhan: String,
    val jamKeluhan: String,
    val tindakan: String,
    val catatanTambahan: String
)

fun AllergyRecordEntity.toRecord() = AllergyRecord(
    id, tanggalPaparan, jamMakan, namaMakanan, kategoriKeluhan, jamKeluhan, tindakan, catatanTambahan
)

fun AllergyFormState.toEntity() = AllergyRecordEntity(
    tanggalPaparan = tanggalPaparan.trim(),
    jamMakan = jamMakan.trim(),
    namaMakanan = namaMakanan.trim(),
    kategoriKeluhan = if (kategoriKeluhan == "Lainnya" && keluhanLainnya.isNotBlank())
        "Lainnya (${keluhanLainnya.trim()})" else kategoriKeluhan.trim(),
    jamKeluhan = jamKeluhan.trim(),
    tindakan = tindakan.trim(),
    catatanTambahan = catatanTambahan.trim()
)
