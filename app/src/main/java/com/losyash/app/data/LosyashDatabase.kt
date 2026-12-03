package com.losyash.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WalletEntity::class, GoalEntity::class, MoneyOperationEntity::class],
    version = 2,
    exportSchema = true
)
abstract class LosyashDatabase : RoomDatabase() {
    abstract fun dao(): LosyashDao

    companion object {
        @Volatile private var INSTANCE: LosyashDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE goals ADD COLUMN photoBase64 TEXT")
            }
        }

        fun get(context: Context): LosyashDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                LosyashDatabase::class.java,
                "losyash.db"
            ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
        }
    }
}
