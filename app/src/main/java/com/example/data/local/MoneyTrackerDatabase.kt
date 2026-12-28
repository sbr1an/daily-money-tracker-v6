package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TransferRecord::class], version = 1, exportSchema = false)
abstract class MoneyTrackerDatabase : RoomDatabase() {
  abstract fun transferDao(): TransferDao

  companion object {
    private const val DATABASE_NAME = "money_tracker.db"

    @Volatile private var instance: MoneyTrackerDatabase? = null

    fun getInstance(context: Context): MoneyTrackerDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                MoneyTrackerDatabase::class.java,
                DATABASE_NAME,
              )
              .build()
              .also { instance = it }
        }
    }
  }
}
