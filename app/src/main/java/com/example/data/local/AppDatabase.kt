package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuestEntity::class,
        DailyCompletionEntity::class,
        DaySummaryEntity::class,
        BadgeEntity::class,
        FocusSessionEntity::class,
        MeditationSessionEntity::class,
        CalorieEntryEntity::class,
        HydrationEntryEntity::class,
        SleepLogEntity::class,
        JournalEntryEntity::class,
        DopamineTriggerEntity::class,
        ManualScreenTimeEntity::class,
        MotivationCardEntity::class,
        BookSummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questDao(): QuestDao
    abstract fun challengeLogDao(): ChallengeLogDao
    abstract fun toolsDao(): ToolsDao
    abstract fun contentDao(): ContentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mayans_track.db"
                ).build().also { INSTANCE = it }
            }
        }

        fun createInMemory(context: Context): AppDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                AppDatabase::class.java
            ).allowMainThreadQueries().build()
        }
    }
}
