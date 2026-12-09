package com.example.allergytrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AllergyRecordDao {
    @Query("SELECT * FROM allergy_records ORDER BY id DESC")
    fun observeAll(): Flow<List<AllergyRecordEntity>>

    @Insert
    suspend fun insert(record: AllergyRecordEntity): Long
}
