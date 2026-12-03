package com.losyash.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WalletEntity::class, GoalEntity::class, MoneyOperationEntity::class],
    version = 1,
    exportSchema = true
)
abstract class LosyashDatabase : RoomDatabase() {
    abstract fun dao(): LosyashDao

    companion object {
        @Volatile private var INSTANCE: LosyashDatabase? = null

        fun get(context: Context): LosyashDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                LosyashDatabase::class.java,
                "losyash.db"
            ).build().also { INSTANCE = it }
        }
    }
}
