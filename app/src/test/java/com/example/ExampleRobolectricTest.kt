package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.preferences.HardModePenaltyType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.MayansTrackRepository
import com.example.data.seed.AssessmentAnswers
import com.example.system.BackupManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Mayanks track`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Mayank's track", appName)
    }

    @Test
    fun `repository persists quests, XP, tools, and JSON backup roundtrip`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.createInMemory(context)
        val prefs = UserPreferencesRepository(context)
        val repo = MayansTrackRepository(db, prefs)
        val backup = BackupManager(context, db, prefs)

        repo.ensureSeededAndEvaluateRollover()
        repo.completeOnboarding(
            answers = AssessmentAnswers(userName = "Mayan"),
            customizedQuests = emptyList(),
            hardModeEnabled = true,
            penaltyType = HardModePenaltyType.XP_DEDUCTION,
            xpPenalty = 75
        )

        val quests = repo.allQuestsFlow.first()
        assertTrue(quests.isNotEmpty())

        val firstQuest = quests.first()
        val toggleResult = repo.toggleQuestCompletion(firstQuest)
        assertTrue(toggleResult.xpDelta >= firstQuest.xpReward)

        repo.addHydration(500)
        repo.addCalorieEntry("Oats Bowl", "Breakfast", 420, 18, 60, 10)
        repo.logFocusSession("Pomodoro 25m", 25)

        val jsonPayload = backup.exportToJson()
        assertTrue(jsonPayload.contains("Oats Bowl"))

        repo.resetAllProgress()
        assertEquals(0, repo.allQuestsFlow.first().size)

        val restoreResult = backup.importFromJson(jsonPayload)
        assertTrue(restoreResult.isSuccess)
        assertEquals(quests.size, repo.allQuestsFlow.first().size)
        db.close()
    }

    @Test
    fun `onboarding through all main tabs and mini tools works end to end`() {
        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithTag("onboarding_begin_button").fetchSemanticsNodes().isNotEmpty()
        }

        // Step 0 -> Step 1
        composeRule.onNodeWithTag("onboarding_begin_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Enter name & advance Steps 1 -> 4
        composeRule.onNodeWithTag("onboarding_name_input").performTextInput("Mayan")
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performClick()
        composeRule.waitForIdle()
        // Launch Day 1
        composeRule.onNodeWithTag("onboarding_next_button").performClick()

        composeRule.waitUntil(timeoutMillis = 8000) {
            composeRule.onAllNodesWithText("Welcome back, Mayan").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Welcome back, Mayan").assertIsDisplayed()

        // Navigate across all bottom tabs
        composeRule.onNodeWithTag("nav_quests").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Daily Quests").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tracker").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("66-Day Tracker").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tools").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Mini Tools").assertIsDisplayed()

        // Open Focus Timer tool and return
        composeRule.onNodeWithTag("tool_card_focus").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_timer_display").assertIsDisplayed()
        composeRule.onNodeWithTag("tool_back_button").performClick()
        composeRule.waitForIdle()

        // Open Wisdom Cards tab
        composeRule.onNodeWithTag("nav_wisdom").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Motivational Cards").assertIsDisplayed()

        // Open Dashboard & Settings
        composeRule.onNodeWithTag("nav_today").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_back_button").performClick()
        composeRule.waitForIdle()
    }
}
