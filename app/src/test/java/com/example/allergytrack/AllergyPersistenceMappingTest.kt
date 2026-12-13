package com.example.allergytrack

import com.example.allergytrack.data.toEntity
import com.example.allergytrack.data.toRecord
import com.example.allergytrack.model.AllergyFormState
import com.example.allergytrack.model.AllergyRecord
import com.example.allergytrack.model.toFormState
import org.junit.Assert.assertEquals
import org.junit.Test

class AllergyPersistenceMappingTest {
    @Test fun otherComplaintAndAllDiaryFieldsReachTheStoredRecord() {
        val entity = AllergyFormState(
            tanggalPaparan = " 09 Des 2026 ", jamMakan = " 08:00 ",
            namaMakanan = " Roti telur ", kategoriKeluhan = "Lainnya",
            keluhanLainnya = " Pusing ", jamKeluhan = " 08:30 ",
            tindakan = " Istirahat ", catatanTambahan = " Catatan pertama\nCatatan kedua "
        ).toEntity()
        assertEquals(0L, entity.id)
        val record = entity.copy(id = 42L).toRecord()
        assertEquals(42L, record.id)
        assertEquals("09 Des 2026", record.tanggalPaparan)
        assertEquals("08:00", record.jamMakan)
        assertEquals("Roti telur", record.namaMakanan)
        assertEquals("Lainnya (Pusing)", record.kategoriKeluhan)
        assertEquals("08:30", record.jamKeluhan)
        assertEquals("Istirahat", record.tindakan)
        assertEquals("Catatan pertama\nCatatan kedua", record.catatanTambahan)
        assertEquals(entity.mutationId, record.mutationId)
    }

    @Test fun changingCategoryDoesNotSaveTheHiddenOtherComplaint() {
        val record = AllergyFormState(kategoriKeluhan = "Kulit", keluhanLainnya = "Pusing").toEntity().toRecord()
        assertEquals("Kulit", record.kategoriKeluhan)
    }

    @Test fun existingOtherCategoryCanBeEditedAndSavedToTheSameId() {
        val original = AllergyRecord(42, "09 Des 2026", "08:00", "Mi udang", "Lainnya (Pusing)", "08:30", "Istirahat", "Simulasi")
        val form = original.toFormState()
        assertEquals("Lainnya", form.kategoriKeluhan)
        assertEquals("Pusing", form.keluhanLainnya)
        assertEquals("Mi udang", form.namaMakanan)
        val saved = form.toEntity().copy(id = original.id).toRecord()
        assertEquals(original, saved.copy(mutationId = original.mutationId))
    }
}
