package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests ORDER BY sortOrder ASC, id ASC")
    fun observeAllQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE isActive = 1 ORDER BY sortOrder ASC, id ASC")
    fun observeActiveQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllQuestsOnce(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE isActive = 1 ORDER BY sortOrder ASC, id ASC")
    suspend fun getActiveQuestsOnce(): List<QuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<QuestEntity>)

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :id")
    suspend fun deleteQuestById(id: Long)

    @Query("DELETE FROM quests")
    suspend fun clearAll()
}

@Dao
interface ChallengeLogDao {
    @Query("SELECT * FROM daily_completions WHERE dateIso = :dateIso ORDER BY completedAt DESC")
    fun observeCompletionsForDate(dateIso: String): Flow<List<DailyCompletionEntity>>

    @Query("SELECT * FROM daily_completions WHERE dateIso = :dateIso")
    suspend fun getCompletionsForDateOnce(dateIso: String): List<DailyCompletionEntity>

    @Query("SELECT * FROM daily_completions ORDER BY dateIso DESC, completedAt DESC")
    fun observeAllCompletions(): Flow<List<DailyCompletionEntity>>

    @Query("SELECT * FROM daily_completions")
    suspend fun getAllCompletionsOnce(): List<DailyCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletion(completion: DailyCompletionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletions(completions: List<DailyCompletionEntity>)

    @Query("DELETE FROM daily_completions WHERE dateIso = :dateIso AND questId = :questId")
    suspend fun deleteCompletion(dateIso: String, questId: Long)

    @Query("DELETE FROM daily_completions")
    suspend fun clearAllCompletions()

    @Query("SELECT * FROM day_summaries ORDER BY dayNumber ASC, dateIso ASC")
    fun observeAllDaySummaries(): Flow<List<DaySummaryEntity>>

    @Query("SELECT * FROM day_summaries ORDER BY dayNumber ASC, dateIso ASC")
    suspend fun getAllDaySummariesOnce(): List<DaySummaryEntity>

    @Query("SELECT * FROM day_summaries WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getDaySummaryOnce(dateIso: String): DaySummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDaySummary(summary: DaySummaryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDaySummaries(summaries: List<DaySummaryEntity>)

    @Query("DELETE FROM day_summaries")
    suspend fun clearAllSummaries()

    @Query("SELECT * FROM badges ORDER BY unlockedAt DESC, targetValue ASC")
    fun observeBadges(): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges")
    suspend fun getBadgesOnce(): List<BadgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBadges(badges: List<BadgeEntity>)

    @Query("UPDATE badges SET unlockedAt = :unlockedAt WHERE id = :id")
    suspend fun markBadgeUnlocked(id: String, unlockedAt: Long)

    @Query("UPDATE badges SET unlockedAt = NULL")
    suspend fun resetAllBadges()
}

@Dao
interface ToolsDao {
    // Focus
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions")
    suspend fun getFocusSessionsOnce(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSessions(sessions: List<FocusSessionEntity>)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearFocusSessions()

    // Meditation
    @Query("SELECT * FROM meditation_sessions ORDER BY completedAt DESC")
    fun observeMeditationSessions(): Flow<List<MeditationSessionEntity>>

    @Query("SELECT * FROM meditation_sessions")
    suspend fun getMeditationSessionsOnce(): List<MeditationSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeditationSession(session: MeditationSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeditationSessions(sessions: List<MeditationSessionEntity>)

    @Query("DELETE FROM meditation_sessions")
    suspend fun clearMeditationSessions()

    // Calories
    @Query("SELECT * FROM calorie_entries WHERE dateIso = :dateIso ORDER BY createdAt DESC")
    fun observeCaloriesForDate(dateIso: String): Flow<List<CalorieEntryEntity>>

    @Query("SELECT * FROM calorie_entries")
    suspend fun getAllCaloriesOnce(): List<CalorieEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalorieEntry(entry: CalorieEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalorieEntries(entries: List<CalorieEntryEntity>)

    @Query("DELETE FROM calorie_entries WHERE id = :id")
    suspend fun deleteCalorieEntry(id: Long)

    @Query("DELETE FROM calorie_entries")
    suspend fun clearCalorieEntries()

    // Hydration
    @Query("SELECT * FROM hydration_entries WHERE dateIso = :dateIso ORDER BY createdAt DESC")
    fun observeHydrationForDate(dateIso: String): Flow<List<HydrationEntryEntity>>

    @Query("SELECT * FROM hydration_entries")
    suspend fun getAllHydrationOnce(): List<HydrationEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHydrationEntry(entry: HydrationEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHydrationEntries(entries: List<HydrationEntryEntity>)

    @Query("DELETE FROM hydration_entries WHERE id = :id")
    suspend fun deleteHydrationEntry(id: Long)

    @Query("DELETE FROM hydration_entries")
    suspend fun clearHydrationEntries()

    // Sleep
    @Query("SELECT * FROM sleep_logs ORDER BY dateIso DESC")
    fun observeSleepLogs(): Flow<List<SleepLogEntity>>

    @Query("SELECT * FROM sleep_logs")
    suspend fun getSleepLogsOnce(): List<SleepLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSleepLog(log: SleepLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLogs(logs: List<SleepLogEntity>)

    @Query("DELETE FROM sleep_logs")
    suspend fun clearSleepLogs()

    // Journal
    @Query("SELECT * FROM journal_entries ORDER BY dateIso DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries")
    suspend fun getJournalEntriesOnce(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntries(entries: List<JournalEntryEntity>)

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournalEntries()

    // Dopamine Detox
    @Query("SELECT * FROM dopamine_triggers ORDER BY createdAt DESC")
    fun observeDopamineTriggers(): Flow<List<DopamineTriggerEntity>>

    @Query("SELECT * FROM dopamine_triggers")
    suspend fun getDopamineTriggersOnce(): List<DopamineTriggerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDopamineTrigger(trigger: DopamineTriggerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDopamineTriggers(triggers: List<DopamineTriggerEntity>)

    @Query("DELETE FROM dopamine_triggers WHERE id = :id")
    suspend fun deleteDopamineTrigger(id: Long)

    @Query("DELETE FROM dopamine_triggers")
    suspend fun clearDopamineTriggers()

    // Manual Screen Time
    @Query("SELECT * FROM manual_screen_time ORDER BY dateIso DESC")
    fun observeManualScreenTimes(): Flow<List<ManualScreenTimeEntity>>

    @Query("SELECT * FROM manual_screen_time")
    suspend fun getManualScreenTimesOnce(): List<ManualScreenTimeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManualScreenTime(entry: ManualScreenTimeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManualScreenTimes(entries: List<ManualScreenTimeEntity>)

    @Query("DELETE FROM manual_screen_time")
    suspend fun clearManualScreenTimes()
}

@Dao
interface ContentDao {
    @Query("SELECT * FROM motivation_cards ORDER BY id ASC")
    fun observeMotivationCards(): Flow<List<MotivationCardEntity>>

    @Query("SELECT * FROM motivation_cards")
    suspend fun getMotivationCardsOnce(): List<MotivationCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMotivationCards(cards: List<MotivationCardEntity>)

    @Query("UPDATE motivation_cards SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setCardFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT * FROM book_summaries ORDER BY id ASC")
    fun observeBookSummaries(): Flow<List<BookSummaryEntity>>

    @Query("SELECT * FROM book_summaries")
    suspend fun getBookSummariesOnce(): List<BookSummaryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookSummaries(books: List<BookSummaryEntity>)

    @Query("UPDATE book_summaries SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE book_summaries SET isCompleted = :completed WHERE id = :id")
    suspend fun setBookCompleted(id: String, completed: Boolean)
}
