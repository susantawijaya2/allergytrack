package com.example.allergytrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AllergyRecordEntity::class], version = 1, exportSchema = true)
abstract class AllergyDatabase : RoomDatabase() {
    abstract fun allergyRecordDao(): AllergyRecordDao

    companion object {
        @Volatile private var instance: AllergyDatabase? = null

        fun getInstance(context: Context): AllergyDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AllergyDatabase::class.java, "allergytrack.db"
            ).build().also { instance = it }
        }
    }
}
