package com.example.allergytrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AllergyRecordEntity::class], version = 1, exportSchema = true)
abstract class AllergyDatabase : RoomDatabase() {
    abstract fun allergyRecordDao(): AllergyRecordDao

    companion object {
        private val instances = mutableMapOf<String, AllergyDatabase>()

        fun getInstance(context: Context, name: String = "allergytrack.db"): AllergyDatabase = synchronized(this) {
            instances.getOrPut(name) {
                Room.databaseBuilder(context.applicationContext, AllergyDatabase::class.java, name).build()
            }
        }
    }
}
