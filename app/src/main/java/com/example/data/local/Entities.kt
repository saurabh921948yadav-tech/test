package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

enum class QuestCategory(val label: String) {
    MIND("Mind"),
    BODY("Body"),
    DISCIPLINE("Discipline"),
    SLEEP("Sleep"),
    PRODUCTIVITY("Productivity")
}

enum class DayStatus {
    COMPLETED,
    PARTIAL,
    MISSED,
    RESET,
    UPCOMING
}

enum class MotivationCategory(val label: String) {
    CONFIDENCE("Confidence"),
    DISCIPLINE("Discipline"),
    STRENGTH("Strength"),
    WISDOM("Wisdom"),
    FOCUS("Focus")
}

@Serializable
@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val xpReward: Int,
    val isActive: Boolean = true,
    val isCustom: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "daily_completions")
data class DailyCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val dayNumber: Int,
    val questId: Long,
    val questTitle: String,
    val xpAwarded: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "day_summaries")
data class DaySummaryEntity(
    @PrimaryKey val dateIso: String,
    val dayNumber: Int,
    val completedCount: Int,
    val totalActiveCount: Int,
    val xpEarned: Int,
    val xpPenalty: Int = 0,
    val status: String,
    val note: String = ""
)

@Serializable
@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val xpBonus: Int,
    val requirementType: String,
    val targetValue: Int,
    val unlockedAt: Long? = null
)

@Serializable
@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val mode: String,
    val durationMinutes: Int,
    val xpEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "meditation_sessions")
data class MeditationSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val technique: String,
    val durationSeconds: Int,
    val xpEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "calorie_entries")
data class CalorieEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val mealName: String,
    val mealType: String,
    val calories: Int,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "hydration_entries")
data class HydrationEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val amountMl: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey val dateIso: String,
    val bedtimeLabel: String,
    val wakeTimeLabel: String,
    val durationHours: Float,
    val qualityRating: Int,
    val energyRating: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val dateIso: String,
    val dayNumber: Int,
    val winText: String,
    val lessonText: String,
    val gratitudeText: String,
    val mood: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "dopamine_triggers")
data class DopamineTriggerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val triggerName: String,
    val urgeLevel: Int,
    val resisted: Boolean,
    val replacementAction: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "manual_screen_time")
data class ManualScreenTimeEntity(
    @PrimaryKey val dateIso: String,
    val minutesLogged: Int,
    val topDistractionNote: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "motivation_cards")
data class MotivationCardEntity(
    @PrimaryKey val id: String,
    val category: String,
    val quote: String,
    val author: String,
    val reflectionPrompt: String,
    val isFavorite: Boolean = false
)

@Serializable
@Entity(tableName = "book_summaries")
data class BookSummaryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val category: String,
    val readMinutes: Int,
    val coreThesis: String,
    val keyTakeaways: String,
    val actionRule: String,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false
)
