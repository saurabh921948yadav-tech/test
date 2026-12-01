package com.example.domain

import com.example.data.local.BadgeEntity
import com.example.data.local.DayStatus
import com.example.data.local.DaySummaryEntity
import com.example.data.preferences.HardModePenaltyType
import com.example.data.preferences.UserPreferencesState
import com.example.util.DateUtils
import kotlin.math.floor
import kotlin.math.sqrt

data class LevelProgress(
    val level: Int,
    val rankTitle: String,
    val currentLevelXp: Int,
    val nextLevelXp: Int,
    val progressFraction: Float
)

data class RolloverResult(
    val updatedPrefs: UserPreferencesState,
    val missedSummaries: List<DaySummaryEntity>,
    val hardModeTriggered: Boolean,
    val hardModeMessage: String?,
    val didFullReset: Boolean
)

object ChallengeEngine {
    const val TOTAL_CHALLENGE_DAYS = 66

    fun currentChallengeDay(startDateIso: String, todayIso: String = DateUtils.todayIso()): Int {
        val elapsed = DateUtils.daysBetween(startDateIso, todayIso)
        return (elapsed + 1).coerceIn(1, TOTAL_CHALLENGE_DAYS)
    }

    fun dateForChallengeDay(startDateIso: String, dayNumber: Int): String {
        return DateUtils.addDays(startDateIso, (dayNumber - 1).coerceAtLeast(0))
    }

    fun xpFloorForLevel(level: Int): Int {
        if (level <= 1) return 0
        return 100 * (level - 1) * level
    }

    fun levelProgress(totalXp: Int): LevelProgress {
        val safeXp = totalXp.coerceAtLeast(0)
        // Solve 100 * (L - 1) * L <= safeXp  => L^2 - L - safeXp/100 <= 0
        val level = floor((1.0 + sqrt(1.0 + 4.0 * (safeXp / 100.0))) / 2.0).toInt().coerceAtLeast(1)
        val floorXp = xpFloorForLevel(level)
        val nextXp = xpFloorForLevel(level + 1)
        val span = (nextXp - floorXp).coerceAtLeast(1)
        val fraction = ((safeXp - floorXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        return LevelProgress(
            level = level,
            rankTitle = rankTitleForLevel(level),
            currentLevelXp = safeXp - floorXp,
            nextLevelXp = span,
            progressFraction = fraction
        )
    }

    fun rankTitleForLevel(level: Int): String = when {
        level <= 1 -> "Obsidian Initiate"
        level == 2 -> "Dawn Seeker"
        level == 3 -> "Sunpath Runner"
        level == 4 -> "Stone Warden"
        level == 5 -> "Ember Strategist"
        level in 6..7 -> "Temple Vanguard"
        level in 8..10 -> "Gold Sovereign"
        else -> "Mayan Ascendant"
    }

    fun computeStreakFromSummaries(
        summariesByDate: Map<String, DaySummaryEntity>,
        todayIso: String,
        startDateIso: String
    ): Int {
        var streak = 0
        val todaySummary = summariesByDate[todayIso]
        val startOffset = DateUtils.daysBetween(startDateIso, todayIso).coerceAtLeast(0)
        // If today already has >=1 completed quest (or full completion), include today; otherwise check up to yesterday
        var cursorDate = if (todaySummary != null && todaySummary.completedCount > 0) {
            todayIso
        } else {
            DateUtils.addDays(todayIso, -1)
        }
        var checked = 0
        while (checked <= startOffset && DateUtils.daysBetween(startDateIso, cursorDate) >= 0) {
            val summary = summariesByDate[cursorDate]
            if (summary != null && summary.completedCount > 0 && summary.status != DayStatus.MISSED.name) {
                streak++
                cursorDate = DateUtils.addDays(cursorDate, -1)
                checked++
            } else {
                break
            }
        }
        return streak
    }

    fun evaluateRollover(
        prefs: UserPreferencesState,
        existingSummaries: Map<String, DaySummaryEntity>,
        activeQuestCount: Int,
        todayIso: String = DateUtils.todayIso()
    ): RolloverResult {
        if (!prefs.onboardingCompleted) {
            return RolloverResult(prefs, emptyList(), false, null, false)
        }
        val daysSinceLastEval = DateUtils.daysBetween(prefs.lastEvaluatedDateIso, todayIso)
        if (daysSinceLastEval <= 0) {
            return RolloverResult(prefs, emptyList(), false, null, false)
        }

        val missedSummaries = mutableListOf<DaySummaryEntity>()
        var currentPrefs = prefs
        var hardModeTriggered = false
        var didFullReset = false
        var missedDayCount = 0
        var totalPenaltyApplied = 0

        // Check days from max(startDate, lastEvaluatedDate) up to yesterday
        val evalStart = if (DateUtils.daysBetween(prefs.challengeStartDateIso, prefs.lastEvaluatedDateIso) >= 0) {
            prefs.lastEvaluatedDateIso
        } else {
            prefs.challengeStartDateIso
        }
        val yesterdayIso = DateUtils.addDays(todayIso, -1)
        val span = DateUtils.daysBetween(evalStart, yesterdayIso)

        for (offset in 0..span) {
            val checkDate = DateUtils.addDays(evalStart, offset)
            val dayNum = DateUtils.daysBetween(prefs.challengeStartDateIso, checkDate) + 1
            if (dayNum < 1 || dayNum > TOTAL_CHALLENGE_DAYS) continue

            val summary = existingSummaries[checkDate]
            val hadProgress = summary != null && summary.completedCount > 0
            if (!hadProgress && summary?.status != DayStatus.MISSED.name) {
                missedDayCount++
                var penaltyForDay = 0
                if (prefs.hardModeEnabled) {
                    hardModeTriggered = true
                    if (prefs.parsedPenaltyType == HardModePenaltyType.FULL_RESET) {
                        didFullReset = true
                    } else {
                        penaltyForDay = prefs.hardModeXpPenalty
                        totalPenaltyApplied += penaltyForDay
                    }
                }
                missedSummaries += DaySummaryEntity(
                    dateIso = checkDate,
                    dayNumber = dayNum,
                    completedCount = 0,
                    totalActiveCount = activeQuestCount.coerceAtLeast(1),
                    xpEarned = 0,
                    xpPenalty = penaltyForDay,
                    status = DayStatus.MISSED.name,
                    note = if (penaltyForDay > 0) "Hard Mode penalty: -$penaltyForDay XP" else "Missed day"
                )
            }
        }

        if (didFullReset) {
            currentPrefs = currentPrefs.copy(
                challengeStartDateIso = todayIso,
                lastEvaluatedDateIso = todayIso,
                currentStreak = 0
            )
        } else {
            val newXp = (currentPrefs.totalXp - totalPenaltyApplied).coerceAtLeast(0)
            val newStreak = if (missedDayCount > 0) 0 else currentPrefs.currentStreak
            currentPrefs = currentPrefs.copy(
                totalXp = newXp,
                currentStreak = newStreak,
                lastEvaluatedDateIso = todayIso
            )
        }

        val message = when {
            didFullReset -> "Hard Mode triggered: You missed $missedDayCount day(s). Your 66-day cycle has been reset to Day 1."
            hardModeTriggered && totalPenaltyApplied > 0 ->
                "Hard Mode penalty: -$totalPenaltyApplied XP and streak reset for $missedDayCount missed day(s)."
            else -> null
        }

        return RolloverResult(
            updatedPrefs = currentPrefs,
            missedSummaries = missedSummaries,
            hardModeTriggered = hardModeTriggered,
            hardModeMessage = message,
            didFullReset = didFullReset
        )
    }

    fun evaluateUnlockableBadges(
        badges: List<BadgeEntity>,
        totalXp: Int,
        longestStreak: Int,
        completedDaysCount: Int,
        totalCompletions: Int,
        focusSessionCount: Int,
        meditationSessionCount: Int,
        triggersResistedCount: Int
    ): List<BadgeEntity> {
        return badges.filter { badge ->
            badge.unlockedAt == null && when (badge.requirementType) {
                "COMPLETIONS_TOTAL" -> totalCompletions >= badge.targetValue
                "STREAK" -> longestStreak >= badge.targetValue
                "DAYS_COMPLETED" -> completedDaysCount >= badge.targetValue
                "XP" -> totalXp >= badge.targetValue
                "FOCUS_SESSIONS" -> focusSessionCount >= badge.targetValue
                "MEDITATION_SESSIONS" -> meditationSessionCount >= badge.targetValue
                "TRIGGERS_RESISTED" -> triggersResistedCount >= badge.targetValue
                else -> false
            }
        }
    }
}
