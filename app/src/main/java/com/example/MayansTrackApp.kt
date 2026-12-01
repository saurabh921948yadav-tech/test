package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.MayansTrackRepository
import com.example.system.BackupManager
import com.example.system.ReminderNotificationHelper
import com.example.system.ScreenTimeStatsProvider

class MayansTrackApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val repository: MayansTrackRepository by lazy { MayansTrackRepository(database, preferencesRepository) }
    val backupManager: BackupManager by lazy { BackupManager(this, database, preferencesRepository) }
    val screenTimeStatsProvider: ScreenTimeStatsProvider by lazy { ScreenTimeStatsProvider(this) }

    override fun onCreate() {
        super.onCreate()
        ReminderNotificationHelper.ensureChannel(this)
    }
}
