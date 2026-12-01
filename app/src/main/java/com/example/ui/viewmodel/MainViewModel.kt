package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.MayansTrackApp
import com.example.data.local.BadgeEntity
import com.example.data.local.BookSummaryEntity
import com.example.data.local.DailyCompletionEntity
import com.example.data.local.DaySummaryEntity
import com.example.data.local.MotivationCardEntity
import com.example.data.local.QuestEntity
import com.example.data.preferences.HardModePenaltyType
import com.example.data.preferences.UserPreferencesState
import com.example.data.repository.MayansTrackRepository
import com.example.data.seed.AssessmentAnswers
import com.example.domain.ChallengeEngine
import com.example.domain.LevelProgress
import com.example.system.BackupManager
import com.example.ui.theme.ThemeMode
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RewardCelebration(
    val xpGained: Int,
    val newLevel: Int?,
    val unlockedBadges: List<BadgeEntity>
)

data class MainUiState(
    val isReady: Boolean = false,
    val prefs: UserPreferencesState = UserPreferencesState(),
    val currentDay: Int = 1,
    val levelProgress: LevelProgress = ChallengeEngine.levelProgress(0),
    val allQuests: List<QuestEntity> = emptyList(),
    val activeQuests: List<QuestEntity> = emptyList(),
    val todayCompletions: List<DailyCompletionEntity> = emptyList(),
    val allCompletions: List<DailyCompletionEntity> = emptyList(),
    val daySummaries: List<DaySummaryEntity> = emptyList(),
    val badges: List<BadgeEntity> = emptyList(),
    val motivationCards: List<MotivationCardEntity> = emptyList(),
    val bookSummaries: List<BookSummaryEntity> = emptyList(),
    val todayCompletionPercent: Float = 0f
) {
    val completedQuestIdsToday: Set<Long>
        get() = todayCompletions.map { it.questId }.toSet()
}

class MainViewModel(
    private val repository: MayansTrackRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    private val _isSeeded = MutableStateFlow(false)
    private val _rewardCelebration = MutableStateFlow<RewardCelebration?>(null)
    val rewardCelebration: StateFlow<RewardCelebration?> = _rewardCelebration

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    val hardModeAlert: StateFlow<String?> = repository.hardModeAlert

    private val coreDataFlow = combine(
        repository.preferencesFlow,
        repository.allQuestsFlow,
        repository.observeTodayCompletions(),
        repository.allDaySummariesFlow,
        repository.badgesFlow
    ) { prefs, allQuests, todayCompletions, daySummaries, badges ->
        CoreBundle(prefs, allQuests, todayCompletions, daySummaries, badges)
    }

    private val contentDataFlow = combine(
        repository.motivationCardsFlow,
        repository.bookSummariesFlow,
        repository.allCompletionsFlow,
        _isSeeded
    ) { cards, books, allCompletions, isSeeded ->
        ContentBundle(cards, books, allCompletions, isSeeded)
    }

    val uiState: StateFlow<MainUiState> = combine(coreDataFlow, contentDataFlow) { core, content ->
        val activeQuests = core.allQuests.filter { it.isActive }
        val completedIds = core.todayCompletions.map { it.questId }.toSet()
        val doneCount = activeQuests.count { it.id in completedIds }
        val pct = if (activeQuests.isEmpty()) 0f else (doneCount.toFloat() / activeQuests.size.toFloat()).coerceIn(0f, 1f)
        val day = ChallengeEngine.currentChallengeDay(core.prefs.challengeStartDateIso)
        val levelProg = ChallengeEngine.levelProgress(core.prefs.totalXp)

        MainUiState(
            isReady = content.isSeeded,
            prefs = core.prefs,
            currentDay = day,
            levelProgress = levelProg,
            allQuests = core.allQuests,
            activeQuests = activeQuests,
            todayCompletions = core.todayCompletions,
            allCompletions = content.allCompletions,
            daySummaries = core.daySummaries,
            badges = core.badges,
            motivationCards = content.cards,
            bookSummaries = content.books,
            todayCompletionPercent = pct
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeededAndEvaluateRollover()
            _isSeeded.value = true
        }
    }

    fun dismissHardModeAlert() = repository.dismissHardModeAlert()
    fun dismissRewardCelebration() { _rewardCelebration.value = null }
    fun clearStatusMessage() { _statusMessage.value = null }

    fun completeOnboarding(
        answers: AssessmentAnswers,
        customizedQuests: List<QuestEntity>,
        hardModeEnabled: Boolean,
        penaltyType: HardModePenaltyType,
        xpPenalty: Int
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                answers = answers,
                customizedQuests = customizedQuests,
                hardModeEnabled = hardModeEnabled,
                penaltyType = penaltyType,
                xpPenalty = xpPenalty
            )
        }
    }

    fun toggleQuest(quest: QuestEntity) {
        viewModelScope.launch {
            val result = repository.toggleQuestCompletion(quest)
            if (result.leveledUp || result.unlockedBadges.isNotEmpty()) {
                _rewardCelebration.value = RewardCelebration(
                    xpGained = result.xpDelta,
                    newLevel = if (result.leveledUp) result.newLevel else null,
                    unlockedBadges = result.unlockedBadges
                )
            } else if (result.xpDelta > 0) {
                _statusMessage.value = "+${result.xpDelta} XP earned"
            }
        }
    }

    fun addQuest(title: String, description: String, category: String, xpReward: Int) {
        viewModelScope.launch {
            repository.addQuest(title, description, category, xpReward)
            _statusMessage.value = "Quest added"
        }
    }

    fun updateQuest(quest: QuestEntity) {
        viewModelScope.launch {
            repository.updateQuest(quest)
            _statusMessage.value = "Quest updated"
        }
    }

    fun deleteQuest(questId: Long) {
        viewModelScope.launch {
            repository.deleteQuest(questId)
            _statusMessage.value = "Quest deleted"
        }
    }

    fun toggleCardFavorite(card: MotivationCardEntity) {
        viewModelScope.launch {
            repository.toggleCardFavorite(card.id, card.isFavorite)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun updateHardMode(enabled: Boolean, penaltyType: HardModePenaltyType, xpPenalty: Int) {
        viewModelScope.launch {
            repository.updateHardModeSettings(enabled, penaltyType, xpPenalty)
            _statusMessage.value = "Hard Mode settings saved"
        }
    }

    fun updateGoals(
        calorieGoal: Int,
        hydrationGoalMl: Int,
        sleepGoalHours: Float,
        screenTimeLimitMin: Int,
        focusGoalMin: Int
    ) {
        viewModelScope.launch {
            repository.updateGoals(
                calorieGoal,
                hydrationGoalMl,
                sleepGoalHours,
                screenTimeLimitMin,
                focusGoalMin
            )
            _statusMessage.value = "Daily goals updated"
        }
    }

    fun updateReminders(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.updateReminderSettings(enabled, hour, minute)
        }
    }

    fun restartChallenge() {
        viewModelScope.launch {
            repository.restartChallenge66Days()
            _statusMessage.value = "66-day cycle restarted at Day 1"
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val result = backupManager.exportToUri(uri)
            _statusMessage.value = if (result.isSuccess) {
                "Backup exported successfully"
            } else {
                "Backup failed: ${result.exceptionOrNull()?.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val result = backupManager.importFromUri(uri)
            _statusMessage.value = if (result.isSuccess) {
                "Backup restored successfully"
            } else {
                "Restore failed: ${result.exceptionOrNull()?.localizedMessage ?: "Invalid backup file"}"
            }
        }
    }

    private data class CoreBundle(
        val prefs: UserPreferencesState,
        val allQuests: List<QuestEntity>,
        val todayCompletions: List<DailyCompletionEntity>,
        val daySummaries: List<DaySummaryEntity>,
        val badges: List<BadgeEntity>
    )

    private data class ContentBundle(
        val cards: List<MotivationCardEntity>,
        val books: List<BookSummaryEntity>,
        val allCompletions: List<DailyCompletionEntity>,
        val isSeeded: Boolean
    )

    companion object {
        fun factory(app: MayansTrackApp): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(app.repository, app.backupManager) as T
                }
            }
    }
}
