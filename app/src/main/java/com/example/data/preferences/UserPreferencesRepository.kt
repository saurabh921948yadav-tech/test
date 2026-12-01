package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mayans_track_prefs")

enum class HardModePenaltyType(val label: String, val description: String) {
    XP_DEDUCTION("XP & Streak Penalty", "Deduct configurable XP and reset streak while keeping your day number."),
    FULL_RESET("Day 1 Full Reset", "Missing a full day resets your 66-day challenge back to Day 1.")
}

@Serializable
data class UserPreferencesState(
    val onboardingCompleted: Boolean = false,
    val userName: String = "Challenger",
    val primaryGoal: String = "Build Unbreakable Discipline",
    val lifestyleRhythm: String = "Busy Professional",
    val fitnessLevel: String = "Moderate",
    val disciplineChallenge: String = "Mindless Scrolling",
    val productivityFocus: String = "Deep Work Blocks",
    val themeMode: String = ThemeMode.DARK.name,
    val challengeStartDateIso: String = DateUtils.todayIso(),
    val lastEvaluatedDateIso: String = DateUtils.todayIso(),
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val hardModeEnabled: Boolean = false,
    val hardModePenaltyType: String = HardModePenaltyType.XP_DEDUCTION.name,
    val hardModeXpPenalty: Int = 100,
    val dailyCalorieGoal: Int = 2200,
    val dailyHydrationGoalMl: Int = 2500,
    val dailySleepGoalHours: Float = 7.5f,
    val dailyScreenTimeLimitMin: Int = 120,
    val dailyFocusGoalMin: Int = 60,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val detoxStartTimestamp: Long = System.currentTimeMillis()
) {
    val parsedThemeMode: ThemeMode
        get() = runCatching { ThemeMode.valueOf(themeMode) }.getOrDefault(ThemeMode.DARK)

    val parsedPenaltyType: HardModePenaltyType
        get() = runCatching { HardModePenaltyType.valueOf(hardModePenaltyType) }
            .getOrDefault(HardModePenaltyType.XP_DEDUCTION)
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val PRIMARY_GOAL = stringPreferencesKey("primary_goal")
        val LIFESTYLE_RHYTHM = stringPreferencesKey("lifestyle_rhythm")
        val FITNESS_LEVEL = stringPreferencesKey("fitness_level")
        val DISCIPLINE_CHALLENGE = stringPreferencesKey("discipline_challenge")
        val PRODUCTIVITY_FOCUS = stringPreferencesKey("productivity_focus")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CHALLENGE_START_DATE = stringPreferencesKey("challenge_start_date_iso")
        val LAST_EVALUATED_DATE = stringPreferencesKey("last_evaluated_date_iso")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val LONGEST_STREAK = intPreferencesKey("longest_streak")
        val HARD_MODE_ENABLED = booleanPreferencesKey("hard_mode_enabled")
        val HARD_MODE_PENALTY_TYPE = stringPreferencesKey("hard_mode_penalty_type")
        val HARD_MODE_XP_PENALTY = intPreferencesKey("hard_mode_xp_penalty")
        val DAILY_CALORIE_GOAL = intPreferencesKey("daily_calorie_goal")
        val DAILY_HYDRATION_GOAL_ML = intPreferencesKey("daily_hydration_goal_ml")
        val DAILY_SLEEP_GOAL_HOURS = floatPreferencesKey("daily_sleep_goal_hours")
        val DAILY_SCREEN_TIME_LIMIT_MIN = intPreferencesKey("daily_screen_time_limit_min")
        val DAILY_FOCUS_GOAL_MIN = intPreferencesKey("daily_focus_goal_min")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val DETOX_START_TIMESTAMP = longPreferencesKey("detox_start_timestamp")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val today = DateUtils.todayIso()
        UserPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Challenger",
            primaryGoal = prefs[Keys.PRIMARY_GOAL] ?: "Build Unbreakable Discipline",
            lifestyleRhythm = prefs[Keys.LIFESTYLE_RHYTHM] ?: "Busy Professional",
            fitnessLevel = prefs[Keys.FITNESS_LEVEL] ?: "Moderate",
            disciplineChallenge = prefs[Keys.DISCIPLINE_CHALLENGE] ?: "Mindless Scrolling",
            productivityFocus = prefs[Keys.PRODUCTIVITY_FOCUS] ?: "Deep Work Blocks",
            themeMode = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name,
            challengeStartDateIso = prefs[Keys.CHALLENGE_START_DATE] ?: today,
            lastEvaluatedDateIso = prefs[Keys.LAST_EVALUATED_DATE] ?: today,
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            longestStreak = prefs[Keys.LONGEST_STREAK] ?: 0,
            hardModeEnabled = prefs[Keys.HARD_MODE_ENABLED] ?: false,
            hardModePenaltyType = prefs[Keys.HARD_MODE_PENALTY_TYPE] ?: HardModePenaltyType.XP_DEDUCTION.name,
            hardModeXpPenalty = prefs[Keys.HARD_MODE_XP_PENALTY] ?: 100,
            dailyCalorieGoal = prefs[Keys.DAILY_CALORIE_GOAL] ?: 2200,
            dailyHydrationGoalMl = prefs[Keys.DAILY_HYDRATION_GOAL_ML] ?: 2500,
            dailySleepGoalHours = prefs[Keys.DAILY_SLEEP_GOAL_HOURS] ?: 7.5f,
            dailyScreenTimeLimitMin = prefs[Keys.DAILY_SCREEN_TIME_LIMIT_MIN] ?: 120,
            dailyFocusGoalMin = prefs[Keys.DAILY_FOCUS_GOAL_MIN] ?: 60,
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            detoxStartTimestamp = prefs[Keys.DETOX_START_TIMESTAMP] ?: System.currentTimeMillis()
        )
    }

    suspend fun getSnapshot(): UserPreferencesState = preferencesFlow.first()

    suspend fun updateState(transform: (UserPreferencesState) -> UserPreferencesState) {
        val current = getSnapshot()
        val updated = transform(current)
        writeSnapshot(updated)
    }

    suspend fun writeSnapshot(state: UserPreferencesState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = state.onboardingCompleted
            prefs[Keys.USER_NAME] = state.userName
            prefs[Keys.PRIMARY_GOAL] = state.primaryGoal
            prefs[Keys.LIFESTYLE_RHYTHM] = state.lifestyleRhythm
            prefs[Keys.FITNESS_LEVEL] = state.fitnessLevel
            prefs[Keys.DISCIPLINE_CHALLENGE] = state.disciplineChallenge
            prefs[Keys.PRODUCTIVITY_FOCUS] = state.productivityFocus
            prefs[Keys.THEME_MODE] = state.themeMode
            prefs[Keys.CHALLENGE_START_DATE] = state.challengeStartDateIso
            prefs[Keys.LAST_EVALUATED_DATE] = state.lastEvaluatedDateIso
            prefs[Keys.TOTAL_XP] = state.totalXp.coerceAtLeast(0)
            prefs[Keys.CURRENT_STREAK] = state.currentStreak.coerceAtLeast(0)
            prefs[Keys.LONGEST_STREAK] = state.longestStreak.coerceAtLeast(0)
            prefs[Keys.HARD_MODE_ENABLED] = state.hardModeEnabled
            prefs[Keys.HARD_MODE_PENALTY_TYPE] = state.hardModePenaltyType
            prefs[Keys.HARD_MODE_XP_PENALTY] = state.hardModeXpPenalty.coerceIn(25, 1000)
            prefs[Keys.DAILY_CALORIE_GOAL] = state.dailyCalorieGoal.coerceIn(1000, 6000)
            prefs[Keys.DAILY_HYDRATION_GOAL_ML] = state.dailyHydrationGoalMl.coerceIn(500, 6000)
            prefs[Keys.DAILY_SLEEP_GOAL_HOURS] = state.dailySleepGoalHours.coerceIn(4f, 12f)
            prefs[Keys.DAILY_SCREEN_TIME_LIMIT_MIN] = state.dailyScreenTimeLimitMin.coerceIn(15, 600)
            prefs[Keys.DAILY_FOCUS_GOAL_MIN] = state.dailyFocusGoalMin.coerceIn(15, 480)
            prefs[Keys.REMINDERS_ENABLED] = state.remindersEnabled
            prefs[Keys.REMINDER_HOUR] = state.reminderHour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = state.reminderMinute.coerceIn(0, 59)
            prefs[Keys.DETOX_START_TIMESTAMP] = state.detoxStartTimestamp
        }
    }
}
