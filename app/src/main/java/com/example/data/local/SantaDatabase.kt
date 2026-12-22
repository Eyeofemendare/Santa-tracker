package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatMessageEntity::class,
        SantaLetterEntity::class,
        AdventDayEntity::class,
        GameScoreEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SantaDatabase : RoomDatabase() {
    abstract fun santaDao(): SantaDao

    companion object {
        @Volatile
        private var INSTANCE: SantaDatabase? = null

        fun getInstance(context: Context): SantaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SantaDatabase::class.java,
                    "santa_tracker.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
