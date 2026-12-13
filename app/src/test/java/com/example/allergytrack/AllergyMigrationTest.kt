package com.example.allergytrack

import com.example.allergytrack.data.MIGRATION_1_2_SQL
import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files
import java.sql.DriverManager
import java.sql.SQLException

class AllergyMigrationTest {
    @Test fun versionOneRecordsKeepTheirFieldsAndReceiveStableDistinctCloudIds() {
        val file = Files.createTempFile("allergytrack-v1-migration-", ".db")
        try {
            val url = "jdbc:sqlite:$file"
            val assignedIds = DriverManager.getConnection(url).use { connection ->
                connection.createStatement().use { statement ->
                    statement.executeUpdate("""CREATE TABLE allergy_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tanggalPaparan TEXT NOT NULL, jamMakan TEXT NOT NULL, namaMakanan TEXT NOT NULL,
                        kategoriKeluhan TEXT NOT NULL, jamKeluhan TEXT NOT NULL,
                        tindakan TEXT NOT NULL, catatanTambahan TEXT NOT NULL)""")
                    statement.executeUpdate("INSERT INTO allergy_records VALUES (7, '09 Des 2026', '08:00', 'Roti telur', 'Kulit', '08:30', 'Istirahat', 'Draf lama')")
                    statement.executeUpdate("INSERT INTO allergy_records VALUES (9, '10 Des 2026', '12:00', 'Mi udang', 'Pencernaan', '13:00', '', '')")
                    connection.autoCommit = false
                    MIGRATION_1_2_SQL.forEach(statement::executeUpdate)
                    connection.commit()
                    statement.executeQuery("SELECT * FROM allergy_records ORDER BY id").use { result ->
                        val ids = mutableListOf<String>()
                        assertTrue(result.next())
                        assertEquals(7L, result.getLong("id"))
                        assertEquals("09 Des 2026", result.getString("tanggalPaparan"))
                        assertEquals("08:00", result.getString("jamMakan"))
                        assertEquals("Roti telur", result.getString("namaMakanan"))
                        assertEquals("Kulit", result.getString("kategoriKeluhan"))
                        assertEquals("08:30", result.getString("jamKeluhan"))
                        assertEquals("Istirahat", result.getString("tindakan"))
                        assertEquals("Draf lama", result.getString("catatanTambahan"))
                        do {
                            ids += result.getString("cloudId")
                            assertTrue(result.getString("mutationId").matches(Regex("[a-f0-9]{32}")))
                            assertEquals(0L, result.getLong("remoteRevision"))
                            assertEquals(1, result.getInt("dirty"))
                            assertEquals(0, result.getInt("deleted"))
                        } while (result.next())
                        assertEquals(2, ids.distinct().size)
                        assertTrue(ids.all { it.matches(Regex("[a-f0-9]{32}")) })
                        ids
                    }
                }
            }
            DriverManager.getConnection(url).use { connection ->
                connection.createStatement().use { statement ->
                    statement.executeQuery("SELECT cloudId FROM allergy_records ORDER BY id").use { result ->
                        val reopenedIds = mutableListOf<String>()
                        while (result.next()) reopenedIds += result.getString(1)
                        assertEquals(assignedIds, reopenedIds)
                    }
                    assertThrows(SQLException::class.java) {
                        statement.executeUpdate("UPDATE allergy_records SET cloudId = '${assignedIds.first()}' WHERE id = 9")
                    }
                }
            }
        } finally {
            Files.deleteIfExists(file)
        }
    }
}
