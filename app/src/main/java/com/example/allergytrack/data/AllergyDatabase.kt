package com.example.allergytrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [AllergyRecordEntity::class], version = 2, exportSchema = true)
abstract class AllergyDatabase : RoomDatabase() {
    abstract fun allergyRecordDao(): AllergyRecordDao

    companion object {
        private val instances = mutableMapOf<String, AllergyDatabase>()
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) { MIGRATION_1_2_SQL.forEach(db::execSQL) }
        }

        fun getInstance(context: Context, name: String = "allergytrack.db"): AllergyDatabase = synchronized(this) {
            instances.getOrPut(name) {
                Room.databaseBuilder(context.applicationContext, AllergyDatabase::class.java, name)
                    .addMigrations(MIGRATION_1_2).build()
            }
        }
    }
}
