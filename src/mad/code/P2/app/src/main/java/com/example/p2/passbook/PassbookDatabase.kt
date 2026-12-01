package com.example.p2.passbook

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TransactionEntity::class], version = 1, exportSchema = false)
abstract class PassbookDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: PassbookDatabase? = null

        fun getDatabase(context: Context): PassbookDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PassbookDatabase::class.java,
                    "passbook_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}