package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        LessonProgressEntity::class,
        VocabMasteryEntity::class,
        QuizAttemptEntity::class,
        AchievementEntity::class,
        UnlockedLocationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RihlaDatabase : RoomDatabase() {
    abstract fun rihlaDao(): RihlaDao

    companion object {
        @Volatile
        private var INSTANCE: RihlaDatabase? = null

        fun getInstance(context: Context): RihlaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RihlaDatabase::class.java,
                    "rihla_arabic_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
