package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.MayansTrackApp
import com.example.data.local.BadgeEntity
import com.example.data.local.BookSummaryEntity
import com.example.data.local.CalorieEntryEntity
import com.example.data.local.DopamineTriggerEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HydrationEntryEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.ManualScreenTimeEntity
import com.example.data.local.MeditationSessionEntity
import com.example.data.local.SleepLogEntity
import com.example.data.preferences.UserPreferencesState
import com.example.data.repository.MayansTrackRepository
import com.example.system.DeviceUsageSnapshot
import com.example.system.ScreenTimeStatsProvider
import com.example.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FocusTimerState(
    val modeLabel: String = "Pomodoro 25m",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
)

enum class MeditationTechnique(val label: String, val subtitle: String) {
    BOX_BREATHING("Box Breathing 4-4-4-4", "4s Inhale · 4s Hold · 4s Exhale · 4s Hold"),
    CALM_478("4-7-8 Deep Calm", "4s Inhale · 7s Hold · 8s Exhale"),
    DEEP_STILLNESS("Deep Stillness", "Unpaced mindful awareness")
}

data class MeditationTimerState(
    val technique: MeditationTechnique = MeditationTechnique.BOX_BREATHING,
    val totalSeconds: Int = 300,
    val remainingSeconds: Int = 300,
    val isRunning: Boolean = false
) {
    val elapsedSeconds: Int get() = (totalSeconds - remainingSeconds).coerceAtLeast(0)

    val phaseText: String
        get() = when (technique) {
            MeditationTechnique.BOX_BREATHING -> {
                when ((elapsedSeconds % 16) / 4) {
                    0 -> "Inhale Slowly (4s)"
                    1 -> "Hold Breath (4s)"
                    2 -> "Exhale Smoothly (4s)"
                    else -> "Hold Empty (4s)"
                }
            }
            MeditationTechnique.CALM_478 -> {
                val mod = elapsedSeconds % 19
                when {
                    mod < 4 -> "Inhale Nose (4s)"
                    mod < 11 -> "Hold Still (7s)"
                    else -> "Exhale Slowly (8s)"
                }
            }
            MeditationTechnique.DEEP_STILLNESS -> if (isRunning) "Observe Breath & Posture" else "Ready for Stillness"
        }

    val orbScaleTarget: Float
        get() = if (!isRunning) {
            0.72f
        } else when (technique) {
            MeditationTechnique.BOX_BREATHING -> when ((elapsedSeconds % 16) / 4) {
                0 -> 1.0f
                1 -> 1.0f
                2 -> 0.65f
                else -> 0.65f
            }
            MeditationTechnique.CALM_478 -> {
                val mod = elapsedSeconds % 19
                when {
                    mod < 4 -> 1.0f
                    mod < 11 -> 1.0f
                    else -> 0.65f
                }
            }
            MeditationTechnique.DEEP_STILLNESS -> if ((elapsedSeconds / 5) % 2 == 0) 0.95f else 0.70f
        }
}

data class ToolsUiState(
    val prefs: UserPreferencesState = UserPreferencesState(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val meditationSessions: List<MeditationSessionEntity> = emptyList(),
    val todayCalories: List<CalorieEntryEntity> = emptyList(),
    val todayHydration: List<HydrationEntryEntity> = emptyList(),
    val sleepLogs: List<SleepLogEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val dopamineTriggers: List<DopamineTriggerEntity> = emptyList(),
    val manualScreenTimes: List<ManualScreenTimeEntity> = emptyList(),
    val bookSummaries: List<BookSummaryEntity> = emptyList(),
    val deviceUsage: DeviceUsageSnapshot = DeviceUsageSnapshot(false, 0, emptyList())
) {
    val todayIso: String get() = DateUtils.todayIso()
    val todayFocusMinutes: Int
        get() = focusSessions.filter { it.dateIso == todayIso }.sumOf { it.durationMinutes }
    val totalCaloriesToday: Int get() = todayCalories.sumOf { it.calories }
    val totalHydrationMlToday: Int get() = todayHydration.sumOf { it.amountMl }
    val todaySleepLog: SleepLogEntity? get() = sleepLogs.firstOrNull { it.dateIso == todayIso }
    val todayJournal: JournalEntryEntity? get() = journalEntries.firstOrNull { it.dateIso == todayIso }
    val todayManualScreenTime: ManualScreenTimeEntity? get() = manualScreenTimes.firstOrNull { it.dateIso == todayIso }
    val effectiveScreenTimeMinutes: Int
        get() = if (deviceUsage.permissionGranted && deviceUsage.totalMinutesToday > 0) {
            deviceUsage.totalMinutesToday
        } else {
            todayManualScreenTime?.minutesLogged ?: 0
        }
}

class ToolsViewModel(
    private val repository: MayansTrackRepository,
    private val screenTimeProvider: ScreenTimeStatsProvider
) : ViewModel() {

    private val _focusTimer = MutableStateFlow(FocusTimerState())
    val focusTimer: StateFlow<FocusTimerState> = _focusTimer.asStateFlow()

    private val _meditationTimer = MutableStateFlow(MeditationTimerState())
    val meditationTimer: StateFlow<MeditationTimerState> = _meditationTimer.asStateFlow()

    private val _deviceUsage = MutableStateFlow(DeviceUsageSnapshot(false, 0, emptyList()))
    private val _toolFeedback = MutableStateFlow<String?>(null)
    val toolFeedback: StateFlow<String?> = _toolFeedback.asStateFlow()

    private val _unlockedBadges = MutableStateFlow<List<BadgeEntity>>(emptyList())
    val unlockedBadges: StateFlow<List<BadgeEntity>> = _unlockedBadges.asStateFlow()

    private var focusJob: Job? = null
    private var meditationJob: Job? = null

    private val firstBundle = combine(
        repository.preferencesFlow,
        repository.focusSessionsFlow,
        repository.meditationSessionsFlow,
        repository.observeTodayCalories(),
        repository.observeTodayHydration()
    ) { prefs, focus, med, cal, hyd ->
        FirstToolsBundle(prefs, focus, med, cal, hyd)
    }

    private val secondBundle = combine(
        repository.sleepLogsFlow,
        repository.journalEntriesFlow,
        repository.dopamineTriggersFlow,
        repository.manualScreenTimesFlow,
        repository.bookSummariesFlow
    ) { sleep, journal, detox, manualScreen, books ->
        SecondToolsBundle(sleep, journal, detox, manualScreen, books)
    }

    val uiState: StateFlow<ToolsUiState> = combine(firstBundle, secondBundle, _deviceUsage) { b1, b2, usage ->
        ToolsUiState(
            prefs = b1.prefs,
            focusSessions = b1.focus,
            meditationSessions = b1.med,
            todayCalories = b1.cal,
            todayHydration = b1.hyd,
            sleepLogs = b2.sleep,
            journalEntries = b2.journal,
            dopamineTriggers = b2.detox,
            manualScreenTimes = b2.manualScreen,
            bookSummaries = b2.books,
            deviceUsage = usage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ToolsUiState()
    )

    init {
        refreshScreenTimeStats()
    }

    fun clearFeedback() { _toolFeedback.value = null }
    fun clearBadges() { _unlockedBadges.value = emptyList() }

    fun refreshScreenTimeStats() {
        viewModelScope.launch {
            _deviceUsage.value = screenTimeProvider.queryTodayUsage()
        }
    }

    // Focus Timer Actions
    fun selectFocusMode(label: String, minutes: Int) {
        focusJob?.cancel()
        val secs = minutes.coerceIn(1, 120) * 60
        _focusTimer.value = FocusTimerState(
            modeLabel = label,
            totalSeconds = secs,
            remainingSeconds = secs,
            isRunning = false
        )
    }

    fun toggleFocusTimer() {
        val current = _focusTimer.value
        if (current.isRunning) {
            focusJob?.cancel()
            _focusTimer.value = current.copy(isRunning = false)
        } else {
            _focusTimer.value = current.copy(isRunning = true)
            focusJob?.cancel()
            focusJob = viewModelScope.launch {
                while (_focusTimer.value.remainingSeconds > 0 && _focusTimer.value.isRunning) {
                    delay(1000L)
                    val next = _focusTimer.value.remainingSeconds - 1
                    _focusTimer.value = _focusTimer.value.copy(remainingSeconds = next)
                }
                if (_focusTimer.value.remainingSeconds == 0 && _focusTimer.value.isRunning) {
                    val completedMins = (_focusTimer.value.totalSeconds / 60).coerceAtLeast(1)
                    val mode = _focusTimer.value.modeLabel
                    _focusTimer.value = _focusTimer.value.copy(isRunning = false)
                    completeFocusSession(mode, completedMins)
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusJob?.cancel()
        val current = _focusTimer.value
        _focusTimer.value = current.copy(remainingSeconds = current.totalSeconds, isRunning = false)
    }

    fun finishFocusEarlyAndLog() {
        focusJob?.cancel()
        val current = _focusTimer.value
        val elapsedMins = ((current.totalSeconds - current.remainingSeconds) / 60).coerceAtLeast(
            (current.totalSeconds / 60).coerceAtLeast(5)
        )
        _focusTimer.value = current.copy(remainingSeconds = current.totalSeconds, isRunning = false)
        viewModelScope.launch {
            completeFocusSession(current.modeLabel, elapsedMins)
        }
    }

    private suspend fun completeFocusSession(mode: String, minutes: Int) {
        val badges = repository.logFocusSession(mode, minutes)
        _toolFeedback.value = "Focus session logged: $minutes min (+${(minutes * 2).coerceIn(10, 120)} XP)"
        if (badges.isNotEmpty()) _unlockedBadges.value = badges
    }

    // Meditation Timer Actions
    fun selectMeditationTechnique(technique: MeditationTechnique) {
        meditationJob?.cancel()
        val current = _meditationTimer.value
        _meditationTimer.value = current.copy(
            technique = technique,
            remainingSeconds = current.totalSeconds,
            isRunning = false
        )
    }

    fun selectMeditationMinutes(minutes: Int) {
        meditationJob?.cancel()
        val secs = minutes.coerceIn(1, 60) * 60
        val current = _meditationTimer.value
        _meditationTimer.value = current.copy(
            totalSeconds = secs,
            remainingSeconds = secs,
            isRunning = false
        )
    }

    fun toggleMeditationTimer() {
        val current = _meditationTimer.value
        if (current.isRunning) {
            meditationJob?.cancel()
            _meditationTimer.value = current.copy(isRunning = false)
        } else {
            _meditationTimer.value = current.copy(isRunning = true)
            meditationJob?.cancel()
            meditationJob = viewModelScope.launch {
                while (_meditationTimer.value.remainingSeconds > 0 && _meditationTimer.value.isRunning) {
                    delay(1000L)
                    val next = _meditationTimer.value.remainingSeconds - 1
                    _meditationTimer.value = _meditationTimer.value.copy(remainingSeconds = next)
                }
                if (_meditationTimer.value.remainingSeconds == 0 && _meditationTimer.value.isRunning) {
                    val secs = _meditationTimer.value.totalSeconds
                    val tech = _meditationTimer.value.technique.label
                    _meditationTimer.value = _meditationTimer.value.copy(isRunning = false)
                    completeMeditation(tech, secs)
                }
            }
        }
    }

    fun resetMeditationTimer() {
        meditationJob?.cancel()
        val current = _meditationTimer.value
        _meditationTimer.value = current.copy(remainingSeconds = current.totalSeconds, isRunning = false)
    }

    fun finishMeditationAndLog() {
        meditationJob?.cancel()
        val current = _meditationTimer.value
        val elapsed = current.elapsedSeconds.coerceAtLeast(60)
        _meditationTimer.value = current.copy(remainingSeconds = current.totalSeconds, isRunning = false)
        viewModelScope.launch {
            completeMeditation(current.technique.label, elapsed)
        }
    }

    private suspend fun completeMeditation(technique: String, seconds: Int) {
        val badges = repository.logMeditationSession(technique, seconds)
        _toolFeedback.value = "Meditation completed (${seconds / 60}m)"
        if (badges.isNotEmpty()) _unlockedBadges.value = badges
    }

    // Calories
    fun addCalorieEntry(name: String, type: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            repository.addCalorieEntry(name, type, calories, protein, carbs, fat)
            _toolFeedback.value = "Added $name ($calories kcal)"
        }
    }

    fun deleteCalorieEntry(id: Long) {
        viewModelScope.launch { repository.deleteCalorieEntry(id) }
    }

    // Hydration
    fun addHydration(amountMl: Int) {
        viewModelScope.launch {
            repository.addHydration(amountMl)
            _toolFeedback.value = "+$amountMl ml water logged"
        }
    }

    fun deleteHydration(id: Long) {
        viewModelScope.launch { repository.deleteHydration(id) }
    }

    // Sleep
    fun saveSleepLog(bedtime: String, wakeTime: String, durationHours: Float, quality: Int, energy: Int) {
        viewModelScope.launch {
            repository.saveSleepLog(bedtime, wakeTime, durationHours, quality, energy)
            _toolFeedback.value = "Sleep log saved"
        }
    }

    // Journal
    fun saveJournalEntry(win: String, lesson: String, gratitude: String, mood: String) {
        viewModelScope.launch {
            repository.saveJournalEntry(win, lesson, gratitude, mood)
            _toolFeedback.value = "Daily reflection saved"
        }
    }

    // Dopamine Detox
    fun logDopamineTrigger(trigger: String, urge: Int, resisted: Boolean, swap: String) {
        viewModelScope.launch {
            val badges = repository.addDopamineTrigger(trigger, urge, resisted, swap)
            _toolFeedback.value = if (resisted) "Trigger resisted! +20 XP" else "Trigger logged"
            if (badges.isNotEmpty()) _unlockedBadges.value = badges
        }
    }

    fun deleteDopamineTrigger(id: Long) {
        viewModelScope.launch { repository.deleteDopamineTrigger(id) }
    }

    fun resetDetoxTimer() {
        viewModelScope.launch {
            repository.resetDetoxTimer()
            _toolFeedback.value = "Clean detox timer reset"
        }
    }

    // Screen Time Manual Log
    fun saveManualScreenTime(minutes: Int, note: String) {
        viewModelScope.launch {
            repository.saveManualScreenTime(minutes, note)
            _toolFeedback.value = "Screen-time log saved"
        }
    }

    // Books
    fun toggleBookBookmark(book: BookSummaryEntity) {
        viewModelScope.launch { repository.toggleBookBookmark(book.id, book.isBookmarked) }
    }

    fun toggleBookCompleted(book: BookSummaryEntity) {
        viewModelScope.launch {
            repository.toggleBookCompleted(book.id, book.isCompleted)
            if (!book.isCompleted) _toolFeedback.value = "Summary completed! +25 XP"
        }
    }

    override fun onCleared() {
        focusJob?.cancel()
        meditationJob?.cancel()
        super.onCleared()
    }

    private data class FirstToolsBundle(
        val prefs: UserPreferencesState,
        val focus: List<FocusSessionEntity>,
        val med: List<MeditationSessionEntity>,
        val cal: List<CalorieEntryEntity>,
        val hyd: List<HydrationEntryEntity>
    )

    private data class SecondToolsBundle(
        val sleep: List<SleepLogEntity>,
        val journal: List<JournalEntryEntity>,
        val detox: List<DopamineTriggerEntity>,
        val manualScreen: List<ManualScreenTimeEntity>,
        val books: List<BookSummaryEntity>
    )

    companion object {
        fun factory(app: MayansTrackApp): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ToolsViewModel(app.repository, app.screenTimeStatsProvider) as T
                }
            }
    }
}
