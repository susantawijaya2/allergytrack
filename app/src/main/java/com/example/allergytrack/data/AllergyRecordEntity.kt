package com.example.allergytrack.data

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.model.AllergyRecord
import java.util.UUID

@Entity(tableName = "allergy_records", indices = [Index(value = ["cloudId"], unique = true)])
data class AllergyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggalPaparan: String,
    val jamMakan: String,
    val namaMakanan: String,
    val kategoriKeluhan: String,
    val jamKeluhan: String,
    val tindakan: String,
    val catatanTambahan: String,
    @ColumnInfo(defaultValue = "''") val cloudId: String = UUID.randomUUID().toString(),
    @ColumnInfo(defaultValue = "''") val mutationId: String = UUID.randomUUID().toString(),
    @ColumnInfo(defaultValue = "0") val remoteRevision: Long = 0,
    @ColumnInfo(defaultValue = "1") val dirty: Boolean = true,
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false
)

internal fun AllergyRecordEntity.withoutContent() = copy(
    tanggalPaparan = "", jamMakan = "", namaMakanan = "", kategoriKeluhan = "", jamKeluhan = "",
    tindakan = "", catatanTambahan = "", deleted = true
)

fun AllergyRecordEntity.toRecord() = AllergyRecord(
    id, tanggalPaparan, jamMakan, namaMakanan, kategoriKeluhan, jamKeluhan, tindakan, catatanTambahan, mutationId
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
