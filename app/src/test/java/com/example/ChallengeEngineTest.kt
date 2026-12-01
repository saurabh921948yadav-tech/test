package com.example

import com.example.data.local.DayStatus
import com.example.data.local.DaySummaryEntity
import com.example.data.preferences.HardModePenaltyType
import com.example.data.preferences.UserPreferencesState
import com.example.data.seed.AssessmentAnswers
import com.example.data.seed.SeedCatalog
import com.example.domain.ChallengeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeEngineTest {

    @Test
    fun `levelProgress advances smoothly across XP thresholds`() {
        val lvl1 = ChallengeEngine.levelProgress(0)
        assertEquals(1, lvl1.level)
        assertEquals(200, lvl1.nextLevelXp)

        val lvl2 = ChallengeEngine.levelProgress(200)
        assertEquals(2, lvl2.level)

        val lvl3 = ChallengeEngine.levelProgress(600)
        assertEquals(3, lvl3.level)
    }

    @Test
    fun `currentChallengeDay clamps between 1 and 66`() {
        assertEquals(1, ChallengeEngine.currentChallengeDay("2026-01-01", "2026-01-01"))
        assertEquals(10, ChallengeEngine.currentChallengeDay("2026-01-01", "2026-01-10"))
        assertEquals(66, ChallengeEngine.currentChallengeDay("2026-01-01", "2026-05-01"))
    }

    @Test
    fun `hard mode XP deduction subtracts configured XP and resets streak on missed day`() {
        val prefs = UserPreferencesState(
            onboardingCompleted = true,
            challengeStartDateIso = "2026-03-01",
            lastEvaluatedDateIso = "2026-03-01",
            totalXp = 350,
            currentStreak = 4,
            hardModeEnabled = true,
            hardModePenaltyType = HardModePenaltyType.XP_DEDUCTION.name,
            hardModeXpPenalty = 120
        )
        val result = ChallengeEngine.evaluateRollover(
            prefs = prefs,
            existingSummaries = emptyMap(),
            activeQuestCount = 5,
            todayIso = "2026-03-03" // missed Mar 1 and Mar 2
        )

        assertTrue(result.hardModeTriggered)
        assertFalse(result.didFullReset)
        assertEquals(110, result.updatedPrefs.totalXp)
        assertEquals(0, result.updatedPrefs.currentStreak)
        assertEquals(2, result.missedSummaries.size)
        assertEquals(DayStatus.MISSED.name, result.missedSummaries.first().status)
    }

    @Test
    fun `hard mode full reset returns challenge start date to today`() {
        val prefs = UserPreferencesState(
            onboardingCompleted = true,
            challengeStartDateIso = "2026-03-01",
            lastEvaluatedDateIso = "2026-03-05",
            totalXp = 500,
            currentStreak = 5,
            hardModeEnabled = true,
            hardModePenaltyType = HardModePenaltyType.FULL_RESET.name
        )
        val summaries = mapOf(
            "2026-03-05" to DaySummaryEntity("2026-03-05", 5, 0, 5, 0, 0, DayStatus.PARTIAL.name)
        )
        val result = ChallengeEngine.evaluateRollover(
            prefs = prefs,
            existingSummaries = summaries,
            activeQuestCount = 5,
            todayIso = "2026-03-07"
        )

        assertTrue(result.hardModeTriggered)
        assertTrue(result.didFullReset)
        assertEquals("2026-03-07", result.updatedPrefs.challengeStartDateIso)
        assertEquals(0, result.updatedPrefs.currentStreak)
    }

    @Test
    fun `personalized program generates tailored quests and goals`() {
        val program = SeedCatalog.generatePersonalizedProgram(
            AssessmentAnswers(
                userName = "Mayan",
                primaryGoal = "Peak Fitness & Energy",
                fitnessLevel = "Athlete",
                sleepTargetHours = 8.0f,
                disciplineChallenge = "Mindless Scrolling",
                productivityFocus = "Deep Work Blocks"
            )
        )
        assertTrue(program.quests.size >= 4)
        assertEquals(2700, program.recommendedCalorieGoal)
        assertEquals(3250, program.recommendedHydrationMl)
        assertEquals(90, program.recommendedScreenTimeMin)
    }
}
