package com.example.allergytrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AllergyRecordDao {
    @Query("SELECT * FROM allergy_records ORDER BY id DESC")
    fun observeAll(): Flow<List<AllergyRecordEntity>>

    @Insert
    suspend fun insert(record: AllergyRecordEntity): Long

    @Update
    suspend fun update(record: AllergyRecordEntity): Int

    @Query("DELETE FROM allergy_records WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
