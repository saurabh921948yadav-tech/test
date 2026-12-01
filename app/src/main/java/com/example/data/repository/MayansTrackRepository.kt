package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.BadgeEntity
import com.example.data.local.CalorieEntryEntity
import com.example.data.local.DailyCompletionEntity
import com.example.data.local.DayStatus
import com.example.data.local.DaySummaryEntity
import com.example.data.local.DopamineTriggerEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HydrationEntryEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.ManualScreenTimeEntity
import com.example.data.local.MeditationSessionEntity
import com.example.data.local.QuestEntity
import com.example.data.local.SleepLogEntity
import com.example.data.preferences.HardModePenaltyType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserPreferencesState
import com.example.data.seed.AssessmentAnswers
import com.example.data.seed.SeedCatalog
import com.example.domain.ChallengeEngine
import com.example.ui.theme.ThemeMode
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuestToggleResult(
    val xpDelta: Int,
    val newLevel: Int,
    val leveledUp: Boolean,
    val unlockedBadges: List<BadgeEntity>
)

class MayansTrackRepository(
    private val db: AppDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    private val questDao = db.questDao()
    private val logDao = db.challengeLogDao()
    private val toolsDao = db.toolsDao()
    private val contentDao = db.contentDao()

    private val _hardModeAlert = MutableStateFlow<String?>(null)
    val hardModeAlert: StateFlow<String?> = _hardModeAlert.asStateFlow()

    val preferencesFlow: Flow<UserPreferencesState> = prefsRepo.preferencesFlow
    val allQuestsFlow = questDao.observeAllQuests()
    val activeQuestsFlow = questDao.observeActiveQuests()
    val allDaySummariesFlow = logDao.observeAllDaySummaries()
    val allCompletionsFlow = logDao.observeAllCompletions()
    val badgesFlow = logDao.observeBadges()
    val motivationCardsFlow = contentDao.observeMotivationCards()
    val bookSummariesFlow = contentDao.observeBookSummaries()

    val focusSessionsFlow = toolsDao.observeFocusSessions()
    val meditationSessionsFlow = toolsDao.observeMeditationSessions()
    val sleepLogsFlow = toolsDao.observeSleepLogs()
    val journalEntriesFlow = toolsDao.observeJournalEntries()
    val dopamineTriggersFlow = toolsDao.observeDopamineTriggers()
    val manualScreenTimesFlow = toolsDao.observeManualScreenTimes()

    fun observeTodayCompletions(dateIso: String = DateUtils.todayIso()) =
        logDao.observeCompletionsForDate(dateIso)

    fun observeTodayCalories(dateIso: String = DateUtils.todayIso()) =
        toolsDao.observeCaloriesForDate(dateIso)

    fun observeTodayHydration(dateIso: String = DateUtils.todayIso()) =
        toolsDao.observeHydrationForDate(dateIso)

    fun dismissHardModeAlert() {
        _hardModeAlert.value = null
    }

    suspend fun ensureSeededAndEvaluateRollover() {
        if (logDao.getBadgesOnce().isEmpty()) {
            logDao.insertBadges(SeedCatalog.initialBadges())
        }
        if (contentDao.getMotivationCardsOnce().isEmpty()) {
            contentDao.insertMotivationCards(SeedCatalog.initialMotivationCards())
        }
        if (contentDao.getBookSummariesOnce().isEmpty()) {
            contentDao.insertBookSummaries(SeedCatalog.initialBookSummaries())
        }

        val prefs = prefsRepo.getSnapshot()
        if (!prefs.onboardingCompleted) return

        val summaries = logDao.getAllDaySummariesOnce().associateBy { it.dateIso }
        val activeCount = questDao.getActiveQuestsOnce().size
        val rollover = ChallengeEngine.evaluateRollover(
            prefs = prefs,
            existingSummaries = summaries,
            activeQuestCount = activeCount
        )

        if (rollover.didFullReset) {
            db.withTransaction {
                logDao.clearAllCompletions()
                logDao.clearAllSummaries()
            }
        } else if (rollover.missedSummaries.isNotEmpty()) {
            logDao.insertDaySummaries(rollover.missedSummaries)
        }

        if (rollover.updatedPrefs != prefs) {
            prefsRepo.writeSnapshot(rollover.updatedPrefs)
        }
        if (rollover.hardModeMessage != null) {
            _hardModeAlert.value = rollover.hardModeMessage
        }
    }

    suspend fun completeOnboarding(
        answers: AssessmentAnswers,
        customizedQuests: List<QuestEntity>,
        hardModeEnabled: Boolean,
        penaltyType: HardModePenaltyType,
        xpPenalty: Int
    ) {
        val generated = SeedCatalog.generatePersonalizedProgram(answers)
        val today = DateUtils.todayIso()
        val finalQuests = if (customizedQuests.isNotEmpty()) {
            customizedQuests.mapIndexed { idx, q -> q.copy(id = 0, sortOrder = idx) }
        } else {
            generated.quests
        }

        db.withTransaction {
            questDao.clearAll()
            questDao.insertQuests(finalQuests)
            logDao.clearAllCompletions()
            logDao.clearAllSummaries()
        }

        prefsRepo.updateState { current ->
            current.copy(
                onboardingCompleted = true,
                userName = answers.userName.ifBlank { "Challenger" },
                primaryGoal = answers.primaryGoal,
                lifestyleRhythm = answers.lifestyleRhythm,
                fitnessLevel = answers.fitnessLevel,
                disciplineChallenge = answers.disciplineChallenge,
                productivityFocus = answers.productivityFocus,
                challengeStartDateIso = today,
                lastEvaluatedDateIso = today,
                totalXp = 0,
                currentStreak = 0,
                longestStreak = 0,
                hardModeEnabled = hardModeEnabled,
                hardModePenaltyType = penaltyType.name,
                hardModeXpPenalty = xpPenalty,
                dailyCalorieGoal = generated.recommendedCalorieGoal,
                dailyHydrationGoalMl = generated.recommendedHydrationMl,
                dailySleepGoalHours = generated.recommendedSleepHours,
                dailyScreenTimeLimitMin = generated.recommendedScreenTimeMin,
                dailyFocusGoalMin = generated.recommendedFocusMin,
                detoxStartTimestamp = System.currentTimeMillis()
            )
        }
    }

    suspend fun toggleQuestCompletion(quest: QuestEntity): QuestToggleResult {
        val prefs = prefsRepo.getSnapshot()
        val todayIso = DateUtils.todayIso()
        val dayNumber = ChallengeEngine.currentChallengeDay(prefs.challengeStartDateIso, todayIso)
        val oldLevel = ChallengeEngine.levelProgress(prefs.totalXp).level

        val existingForDate = logDao.getCompletionsForDateOnce(todayIso)
        val existingMatch = existingForDate.firstOrNull { it.questId == quest.id }

        val xpDelta = if (existingMatch != null) {
            logDao.deleteCompletion(todayIso, quest.id)
            -existingMatch.xpAwarded
        } else {
            logDao.insertCompletion(
                DailyCompletionEntity(
                    dateIso = todayIso,
                    dayNumber = dayNumber,
                    questId = quest.id,
                    questTitle = quest.title,
                    xpAwarded = quest.xpReward
                )
            )
            quest.xpReward
        }

        val updatedCompletions = logDao.getCompletionsForDateOnce(todayIso)
        val activeQuests = questDao.getActiveQuestsOnce()
        val completedCount = updatedCompletions.size
        val totalActive = activeQuests.size.coerceAtLeast(completedCount).coerceAtLeast(1)
        val dayXp = updatedCompletions.sumOf { it.xpAwarded }
        val existingSummary = logDao.getDaySummaryOnce(todayIso)

        val status = when {
            completedCount >= totalActive -> DayStatus.COMPLETED.name
            completedCount > 0 -> DayStatus.PARTIAL.name
            else -> DayStatus.PARTIAL.name
        }

        logDao.upsertDaySummary(
            DaySummaryEntity(
                dateIso = todayIso,
                dayNumber = dayNumber,
                completedCount = completedCount,
                totalActiveCount = totalActive,
                xpEarned = dayXp,
                xpPenalty = existingSummary?.xpPenalty ?: 0,
                status = if (completedCount == 0 && existingSummary?.xpPenalty == 0) DayStatus.PARTIAL.name else status,
                note = existingSummary?.note ?: ""
            )
        )

        val allSummaries = logDao.getAllDaySummariesOnce().associateBy { it.dateIso }
        val newStreak = ChallengeEngine.computeStreakFromSummaries(
            summariesByDate = allSummaries,
            todayIso = todayIso,
            startDateIso = prefs.challengeStartDateIso
        )
        val newLongest = maxOf(prefs.longestStreak, newStreak)
        var updatedXp = (prefs.totalXp + xpDelta).coerceAtLeast(0)

        prefsRepo.updateState {
            it.copy(
                totalXp = updatedXp,
                currentStreak = newStreak,
                longestStreak = newLongest,
                lastEvaluatedDateIso = todayIso
            )
        }

        val unlocked = checkAndUnlockBadges()
        if (unlocked.isNotEmpty()) {
            val bonusXp = unlocked.sumOf { it.xpBonus }
            updatedXp += bonusXp
            prefsRepo.updateState { it.copy(totalXp = updatedXp) }
        }

        val newLevel = ChallengeEngine.levelProgress(updatedXp).level
        return QuestToggleResult(
            xpDelta = xpDelta + unlocked.sumOf { it.xpBonus },
            newLevel = newLevel,
            leveledUp = newLevel > oldLevel,
            unlockedBadges = unlocked
        )
    }

    private suspend fun checkAndUnlockBadges(): List<BadgeEntity> {
        val prefs = prefsRepo.getSnapshot()
        val badges = logDao.getBadgesOnce()
        val summaries = logDao.getAllDaySummariesOnce()
        val completedDays = summaries.count { it.completedCount > 0 && it.status != DayStatus.MISSED.name }
        val totalCompletions = logDao.getAllCompletionsOnce().size
        val focusCount = toolsDao.getFocusSessionsOnce().size
        val meditationCount = toolsDao.getMeditationSessionsOnce().size
        val resistedCount = toolsDao.getDopamineTriggersOnce().count { it.resisted }

        val newlyUnlocked = ChallengeEngine.evaluateUnlockableBadges(
            badges = badges,
            totalXp = prefs.totalXp,
            longestStreak = prefs.longestStreak,
            completedDaysCount = completedDays,
            totalCompletions = totalCompletions,
            focusSessionCount = focusCount,
            meditationSessionCount = meditationCount,
            triggersResistedCount = resistedCount
        )
        val now = System.currentTimeMillis()
        newlyUnlocked.forEach { badge ->
            logDao.markBadgeUnlocked(badge.id, now)
        }
        return newlyUnlocked.map { it.copy(unlockedAt = now) }
    }

    suspend fun addQuest(title: String, description: String, category: String, xpReward: Int) {
        val existing = questDao.getAllQuestsOnce()
        questDao.insertQuest(
            QuestEntity(
                title = title.trim(),
                description = description.trim(),
                category = category,
                xpReward = xpReward.coerceIn(10, 200),
                isActive = true,
                isCustom = true,
                sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: 0) + 1
            )
        )
    }

    suspend fun updateQuest(quest: QuestEntity) {
        questDao.updateQuest(quest)
    }

    suspend fun deleteQuest(questId: Long) {
        questDao.deleteQuestById(questId)
    }

    // Tools & Gamification Reward Logging
    suspend fun logFocusSession(mode: String, durationMinutes: Int): List<BadgeEntity> {
        val xp = (durationMinutes * 2).coerceIn(10, 120)
        toolsDao.insertFocusSession(
            FocusSessionEntity(
                dateIso = DateUtils.todayIso(),
                mode = mode,
                durationMinutes = durationMinutes,
                xpEarned = xp
            )
        )
        return awardToolXp(xp)
    }

    suspend fun logMeditationSession(technique: String, durationSeconds: Int): List<BadgeEntity> {
        val xp = ((durationSeconds / 60) * 8).coerceIn(15, 90)
        toolsDao.insertMeditationSession(
            MeditationSessionEntity(
                dateIso = DateUtils.todayIso(),
                technique = technique,
                durationSeconds = durationSeconds,
                xpEarned = xp
            )
        )
        return awardToolXp(xp)
    }

    private suspend fun awardToolXp(xp: Int): List<BadgeEntity> {
        prefsRepo.updateState { it.copy(totalXp = it.totalXp + xp) }
        val unlocked = checkAndUnlockBadges()
        if (unlocked.isNotEmpty()) {
            val bonus = unlocked.sumOf { it.xpBonus }
            prefsRepo.updateState { it.copy(totalXp = it.totalXp + bonus) }
        }
        return unlocked
    }

    suspend fun addCalorieEntry(
        mealName: String,
        mealType: String,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int
    ) {
        toolsDao.insertCalorieEntry(
            CalorieEntryEntity(
                dateIso = DateUtils.todayIso(),
                mealName = mealName.trim(),
                mealType = mealType,
                calories = calories.coerceAtLeast(0),
                proteinG = proteinG.coerceAtLeast(0),
                carbsG = carbsG.coerceAtLeast(0),
                fatG = fatG.coerceAtLeast(0)
            )
        )
    }

    suspend fun deleteCalorieEntry(id: Long) = toolsDao.deleteCalorieEntry(id)

    suspend fun addHydration(amountMl: Int) {
        toolsDao.insertHydrationEntry(
            HydrationEntryEntity(
                dateIso = DateUtils.todayIso(),
                amountMl = amountMl.coerceAtLeast(50)
            )
        )
    }

    suspend fun deleteHydration(id: Long) = toolsDao.deleteHydrationEntry(id)

    suspend fun saveSleepLog(
        bedtimeLabel: String,
        wakeTimeLabel: String,
        durationHours: Float,
        qualityRating: Int,
        energyRating: Int
    ) {
        toolsDao.upsertSleepLog(
            SleepLogEntity(
                dateIso = DateUtils.todayIso(),
                bedtimeLabel = bedtimeLabel,
                wakeTimeLabel = wakeTimeLabel,
                durationHours = durationHours.coerceIn(0.5f, 16f),
                qualityRating = qualityRating.coerceIn(1, 5),
                energyRating = energyRating.coerceIn(1, 5)
            )
        )
    }

    suspend fun saveJournalEntry(
        winText: String,
        lessonText: String,
        gratitudeText: String,
        mood: String
    ) {
        val prefs = prefsRepo.getSnapshot()
        val today = DateUtils.todayIso()
        val dayNum = ChallengeEngine.currentChallengeDay(prefs.challengeStartDateIso, today)
        toolsDao.upsertJournalEntry(
            JournalEntryEntity(
                dateIso = today,
                dayNumber = dayNum,
                winText = winText.trim(),
                lessonText = lessonText.trim(),
                gratitudeText = gratitudeText.trim(),
                mood = mood
            )
        )
    }

    suspend fun addDopamineTrigger(
        triggerName: String,
        urgeLevel: Int,
        resisted: Boolean,
        replacementAction: String
    ): List<BadgeEntity> {
        toolsDao.insertDopamineTrigger(
            DopamineTriggerEntity(
                dateIso = DateUtils.todayIso(),
                triggerName = triggerName.trim(),
                urgeLevel = urgeLevel.coerceIn(1, 5),
                resisted = resisted,
                replacementAction = replacementAction.trim()
            )
        )
        return if (resisted) awardToolXp(20) else emptyList()
    }

    suspend fun deleteDopamineTrigger(id: Long) = toolsDao.deleteDopamineTrigger(id)

    suspend fun resetDetoxTimer() {
        prefsRepo.updateState { it.copy(detoxStartTimestamp = System.currentTimeMillis()) }
    }

    suspend fun saveManualScreenTime(minutes: Int, note: String) {
        toolsDao.upsertManualScreenTime(
            ManualScreenTimeEntity(
                dateIso = DateUtils.todayIso(),
                minutesLogged = minutes.coerceIn(0, 1440),
                topDistractionNote = note.trim()
            )
        )
    }

    suspend fun toggleCardFavorite(cardId: String, currentFavorite: Boolean) {
        contentDao.setCardFavorite(cardId, !currentFavorite)
    }

    suspend fun toggleBookBookmark(bookId: String, current: Boolean) {
        contentDao.setBookBookmarked(bookId, !current)
    }

    suspend fun toggleBookCompleted(bookId: String, current: Boolean) {
        contentDao.setBookCompleted(bookId, !current)
        if (!current) {
            awardToolXp(25)
        }
    }

    // Settings & Challenge Management
    suspend fun setThemeMode(mode: ThemeMode) {
        prefsRepo.updateState { it.copy(themeMode = mode.name) }
    }

    suspend fun updateHardModeSettings(enabled: Boolean, penaltyType: HardModePenaltyType, xpPenalty: Int) {
        prefsRepo.updateState {
            it.copy(
                hardModeEnabled = enabled,
                hardModePenaltyType = penaltyType.name,
                hardModeXpPenalty = xpPenalty
            )
        }
    }

    suspend fun updateGoals(
        calorieGoal: Int,
        hydrationGoalMl: Int,
        sleepGoalHours: Float,
        screenTimeLimitMin: Int,
        focusGoalMin: Int
    ) {
        prefsRepo.updateState {
            it.copy(
                dailyCalorieGoal = calorieGoal,
                dailyHydrationGoalMl = hydrationGoalMl,
                dailySleepGoalHours = sleepGoalHours,
                dailyScreenTimeLimitMin = screenTimeLimitMin,
                dailyFocusGoalMin = focusGoalMin
            )
        }
    }

    suspend fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
        prefsRepo.updateState {
            it.copy(
                remindersEnabled = enabled,
                reminderHour = hour,
                reminderMinute = minute
            )
        }
    }

    suspend fun restartChallenge66Days() {
        val today = DateUtils.todayIso()
        db.withTransaction {
            logDao.clearAllCompletions()
            logDao.clearAllSummaries()
        }
        prefsRepo.updateState {
            it.copy(
                challengeStartDateIso = today,
                lastEvaluatedDateIso = today,
                currentStreak = 0
            )
        }
    }

    suspend fun resetAllProgress() {
        val today = DateUtils.todayIso()
        db.withTransaction {
            questDao.clearAll()
            logDao.clearAllCompletions()
            logDao.clearAllSummaries()
            logDao.resetAllBadges()
            toolsDao.clearFocusSessions()
            toolsDao.clearMeditationSessions()
            toolsDao.clearCalorieEntries()
            toolsDao.clearHydrationEntries()
            toolsDao.clearSleepLogs()
            toolsDao.clearJournalEntries()
            toolsDao.clearDopamineTriggers()
            toolsDao.clearManualScreenTimes()
        }
        prefsRepo.writeSnapshot(
            UserPreferencesState(
                onboardingCompleted = false,
                challengeStartDateIso = today,
                lastEvaluatedDateIso = today
            )
        )
    }
}
