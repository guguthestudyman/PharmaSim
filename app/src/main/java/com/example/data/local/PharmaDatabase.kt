package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DrugEntity

@Database(entities = [DrugEntity::class], version = 2, exportSchema = false)
abstract class PharmaDatabase : RoomDatabase() {
    abstract fun drugDao(): DrugDao

    companion object {
        @Volatile
        private var INSTANCE: PharmaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE drugs ADD COLUMN molecularFormula TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drugs ADD COLUMN cellBiochemSteps TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drugs ADD COLUMN drugBankSourceNote TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): PharmaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PharmaDatabase::class.java,
                    "pharmasim_catalog.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
