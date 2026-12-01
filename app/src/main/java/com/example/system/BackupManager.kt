package com.example.system

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.BadgeEntity
import com.example.data.local.BookSummaryEntity
import com.example.data.local.CalorieEntryEntity
import com.example.data.local.DailyCompletionEntity
import com.example.data.local.DaySummaryEntity
import com.example.data.local.DopamineTriggerEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HydrationEntryEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.ManualScreenTimeEntity
import com.example.data.local.MeditationSessionEntity
import com.example.data.local.MotivationCardEntity
import com.example.data.local.QuestEntity
import com.example.data.local.SleepLogEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserPreferencesState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class MayansTrackBackup(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: UserPreferencesState,
    val quests: List<QuestEntity>,
    val dailyCompletions: List<DailyCompletionEntity>,
    val daySummaries: List<DaySummaryEntity>,
    val badges: List<BadgeEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val meditationSessions: List<MeditationSessionEntity>,
    val calorieEntries: List<CalorieEntryEntity>,
    val hydrationEntries: List<HydrationEntryEntity>,
    val sleepLogs: List<SleepLogEntity>,
    val journalEntries: List<JournalEntryEntity>,
    val dopamineTriggers: List<DopamineTriggerEntity>,
    val manualScreenTimes: List<ManualScreenTimeEntity>,
    val motivationCards: List<MotivationCardEntity>,
    val bookSummaries: List<BookSummaryEntity>
)

class BackupManager(
    private val context: Context,
    private val db: AppDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val backup = MayansTrackBackup(
            preferences = prefsRepo.getSnapshot(),
            quests = db.questDao().getAllQuestsOnce(),
            dailyCompletions = db.challengeLogDao().getAllCompletionsOnce(),
            daySummaries = db.challengeLogDao().getAllDaySummariesOnce(),
            badges = db.challengeLogDao().getBadgesOnce(),
            focusSessions = db.toolsDao().getFocusSessionsOnce(),
            meditationSessions = db.toolsDao().getMeditationSessionsOnce(),
            calorieEntries = db.toolsDao().getAllCaloriesOnce(),
            hydrationEntries = db.toolsDao().getAllHydrationOnce(),
            sleepLogs = db.toolsDao().getSleepLogsOnce(),
            journalEntries = db.toolsDao().getJournalEntriesOnce(),
            dopamineTriggers = db.toolsDao().getDopamineTriggersOnce(),
            manualScreenTimes = db.toolsDao().getManualScreenTimesOnce(),
            motivationCards = db.contentDao().getMotivationCardsOnce(),
            bookSummaries = db.contentDao().getBookSummariesOnce()
        )
        json.encodeToString(backup)
    }

    suspend fun exportToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = exportToJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open backup destination.")
        }
    }

    suspend fun importFromJson(rawJson: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val backup = json.decodeFromString<MayansTrackBackup>(rawJson)
            require(backup.schemaVersion >= 1) { "Unsupported backup schema." }
            db.withTransaction {
                db.questDao().clearAll()
                db.questDao().insertQuests(backup.quests)
                db.challengeLogDao().clearAllCompletions()
                db.challengeLogDao().insertCompletions(backup.dailyCompletions)
                db.challengeLogDao().clearAllSummaries()
                db.challengeLogDao().insertDaySummaries(backup.daySummaries)
                if (backup.badges.isNotEmpty()) {
                    db.challengeLogDao().insertBadges(backup.badges)
                }
                db.toolsDao().clearFocusSessions()
                db.toolsDao().insertFocusSessions(backup.focusSessions)
                db.toolsDao().clearMeditationSessions()
                db.toolsDao().insertMeditationSessions(backup.meditationSessions)
                db.toolsDao().clearCalorieEntries()
                db.toolsDao().insertCalorieEntries(backup.calorieEntries)
                db.toolsDao().clearHydrationEntries()
                db.toolsDao().insertHydrationEntries(backup.hydrationEntries)
                db.toolsDao().clearSleepLogs()
                db.toolsDao().insertSleepLogs(backup.sleepLogs)
                db.toolsDao().clearJournalEntries()
                db.toolsDao().insertJournalEntries(backup.journalEntries)
                db.toolsDao().clearDopamineTriggers()
                db.toolsDao().insertDopamineTriggers(backup.dopamineTriggers)
                db.toolsDao().clearManualScreenTimes()
                db.toolsDao().insertManualScreenTimes(backup.manualScreenTimes)
                if (backup.motivationCards.isNotEmpty()) {
                    db.contentDao().insertMotivationCards(backup.motivationCards)
                }
                if (backup.bookSummaries.isNotEmpty()) {
                    db.contentDao().insertBookSummaries(backup.bookSummaries)
                }
            }
            prefsRepo.writeSnapshot(backup.preferences)
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to read selected backup file.")
            importFromJson(content).getOrThrow()
        }
    }
}
