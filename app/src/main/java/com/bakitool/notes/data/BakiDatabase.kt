package com.bakitool.notes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Customer::class, Transaction::class], version = 1, exportSchema = false)
abstract class BakiDatabase : RoomDatabase() {
    abstract fun bakiDao(): BakiDao

    companion object {
        @Volatile
        private var Instance: BakiDatabase? = null

        fun getDatabase(context: Context): BakiDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    BakiDatabase::class.java,
                    "baki_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { Instance = it }
            }
        }
    }
}
