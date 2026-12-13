package com.example.allergytrack

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.allergytrack.data.AllergyDatabase
import com.example.allergytrack.data.AllergyRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class AllergyDatabaseTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val name = "allergytrack-test-${UUID.randomUUID()}.db"
    private lateinit var database: AllergyDatabase

    @Before fun openDatabase() { database = open() }
    @After fun closeDatabase() { database.close(); context.deleteDatabase(name) }
    private fun open() = Room.databaseBuilder(context, AllergyDatabase::class.java, name)
        .addMigrations(AllergyDatabase.MIGRATION_1_2).build()
    private fun record() = AllergyRecordEntity(
        tanggalPaparan = "09 Des 2026", jamMakan = "08:00", namaMakanan = "Roti telur",
        kategoriKeluhan = "Kulit", jamKeluhan = "08:30", tindakan = "Istirahat", catatanTambahan = "Simulasi"
    )

    @Test fun recordsSurviveClosingAndReopeningTheDatabaseFile() = runBlocking {
        val input = record()
        val id = database.allergyRecordDao().insert(input)
        database.close()
        database = open()
        val stored = database.allergyRecordDao().observeAll().first().single()
        assertEquals(input.copy(id = id), stored)
    }

    @Test fun generatedIdsAndObservedRowsReflectEachSuccessfulInsert() = runBlocking {
        val dao = database.allergyRecordDao()
        assertTrue(dao.observeAll().first().isEmpty())
        val first = dao.insert(record())
        val second = dao.insert(record().copy(namaMakanan = "Mi udang"))
        assertTrue(first > 0L)
        assertNotEquals(first, second)
        val stored = withTimeout(5_000) { dao.observeAll().first { it.size == 2 } }
        assertEquals(listOf(second, first), stored.map { it.id })
        assertEquals(listOf("Mi udang", "Roti telur"), stored.map { it.namaMakanan })
    }

    @Test fun existingVersionOneTableCanBeOpenedWithoutLosingRecords() = runBlocking {
        database.close()
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { legacy ->
            legacy.execSQL("""CREATE TABLE IF NOT EXISTS allergy_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                tanggalPaparan TEXT NOT NULL, jamMakan TEXT NOT NULL, namaMakanan TEXT NOT NULL,
                kategoriKeluhan TEXT NOT NULL, jamKeluhan TEXT NOT NULL,
                tindakan TEXT NOT NULL, catatanTambahan TEXT NOT NULL)""")
            legacy.execSQL("INSERT INTO allergy_records VALUES (7, '09 Des 2026', '08:00', 'Roti telur', 'Kulit', '08:30', 'Istirahat', 'Draf lama')")
            legacy.version = 1
        }
        database = open()
        val stored = database.allergyRecordDao().observeAll().first().single()
        assertEquals(7L, stored.id)
        assertEquals("Draf lama", stored.catatanTambahan)
        assertTrue(stored.cloudId.isNotBlank())
        assertTrue(stored.mutationId.isNotBlank())
        assertTrue(stored.dirty)
        assertFalse(stored.deleted)
    }

    @Test fun updateAndDeleteKeepTheSameIdAndReportMissingRows() = runBlocking {
        val dao = database.allergyRecordDao()
        val id = dao.insert(record())
        assertEquals(1, dao.update(record().copy(id = id, namaMakanan = "Roti tanpa telur")))
        assertEquals("Roti tanpa telur", dao.observeAll().first().single().namaMakanan)
        assertEquals(id, dao.observeAll().first().single().id)
        assertEquals(0, dao.update(record().copy(id = id + 999)))
        assertEquals(1, dao.deleteById(id))
        assertTrue(dao.observeAll().first().isEmpty())
        val deleted = dao.pending().single()
        assertTrue(deleted.deleted)
        assertEquals("", deleted.namaMakanan)
        assertEquals("", deleted.catatanTambahan)
        assertEquals(0, dao.deleteById(id))
    }
}
