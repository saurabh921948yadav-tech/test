package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.preferences.HardModePenaltyType
import com.example.system.ReminderNotificationHelper
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.MainUiState
import com.example.util.DateUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onHardModeUpdate: (Boolean, HardModePenaltyType, Int) -> Unit,
    onGoalsUpdate: (Int, Int, Float, Int, Int) -> Unit,
    onRemindersUpdate: (Boolean, Int, Int) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onRestartChallenge: () -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current
    val prefs = uiState.prefs

    var calorieGoal by remember(prefs.dailyCalorieGoal) { mutableFloatStateOf(prefs.dailyCalorieGoal.toFloat()) }
    var hydrationGoal by remember(prefs.dailyHydrationGoalMl) { mutableFloatStateOf(prefs.dailyHydrationGoalMl.toFloat()) }
    var sleepGoal by remember(prefs.dailySleepGoalHours) { mutableFloatStateOf(prefs.dailySleepGoalHours) }
    var screenGoal by remember(prefs.dailyScreenTimeLimitMin) { mutableFloatStateOf(prefs.dailyScreenTimeLimitMin.toFloat()) }
    var focusGoal by remember(prefs.dailyFocusGoalMin) { mutableFloatStateOf(prefs.dailyFocusGoalMin.toFloat()) }

    var hardModeEnabled by remember(prefs.hardModeEnabled) { mutableStateOf(prefs.hardModeEnabled) }
    var penaltyType by remember(prefs.hardModePenaltyType) { mutableStateOf(prefs.parsedPenaltyType) }
    var xpPenalty by remember(prefs.hardModeXpPenalty) { mutableFloatStateOf(prefs.hardModeXpPenalty.toFloat()) }

    var reminderHour by remember(prefs.reminderHour) { mutableIntStateOf(prefs.reminderHour) }
    var reminderMinute by remember(prefs.reminderMinute) { mutableIntStateOf(prefs.reminderMinute) }
    var notificationStatusNote by remember { mutableStateOf<String?>(null) }

    var showRestartDialog by remember { mutableStateOf(false) }
    var showFullResetDialog by remember { mutableStateOf(false) }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderNotificationHelper.scheduleDailyReminder(context, reminderHour, reminderMinute)
            onRemindersUpdate(true, reminderHour, reminderMinute)
            notificationStatusNote = "Daily reminders enabled for ${DateUtils.formatTwoDigits(reminderHour)}:${DateUtils.formatTwoDigits(reminderMinute)}"
        } else {
            onRemindersUpdate(false, reminderHour, reminderMinute)
            notificationStatusNote = "Notification permission denied. Enable it in system settings if needed."
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let(onExportBackup)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(onImportBackup)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Theme Mode
                item {
                    SettingsSectionCard(
                        icon = Icons.Default.Palette,
                        title = "Theme & Appearance"
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                ThemeMode.DARK to "Obsidian Dark",
                                ThemeMode.LIGHT to "Warm Light",
                                ThemeMode.SYSTEM to "System Default"
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = prefs.parsedThemeMode == mode,
                                    onClick = { onThemeChange(mode) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Hard Mode
                item {
                    SettingsSectionCard(
                        icon = Icons.Default.Shield,
                        title = "Hard Mode & Penalties"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable Hard Mode", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Applies automatic penalties if a challenge day passes with 0 completed quests.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = hardModeEnabled,
                                onCheckedChange = {
                                    hardModeEnabled = it
                                    onHardModeUpdate(it, penaltyType, xpPenalty.roundToInt())
                                },
                                modifier = Modifier.testTag("settings_hardmode_switch")
                            )
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HardModePenaltyType.entries.forEach { type ->
                                FilterChip(
                                    selected = penaltyType == type,
                                    onClick = {
                                        penaltyType = type
                                        onHardModeUpdate(hardModeEnabled, type, xpPenalty.roundToInt())
                                    },
                                    label = { Text(type.label) }
                                )
                            }
                        }

                        if (penaltyType == HardModePenaltyType.XP_DEDUCTION) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Missed-Day XP Deduction", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "-${xpPenalty.roundToInt()} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Slider(
                                value = xpPenalty,
                                onValueChange = { xpPenalty = it },
                                onValueChangeFinished = {
                                    onHardModeUpdate(hardModeEnabled, penaltyType, xpPenalty.roundToInt())
                                },
                                valueRange = 50f..350f,
                                steps = 5
                            )
                        }
                    }
                }

                // Reminders
                item {
                    SettingsSectionCard(
                        icon = Icons.Default.Notifications,
                        title = "Notification Reminders"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Daily Check-In Reminder", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Scheduled around ${DateUtils.formatTwoDigits(reminderHour)}:${DateUtils.formatTwoDigits(reminderMinute)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.remindersEnabled,
                                onCheckedChange = { enable ->
                                    if (enable) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            ReminderNotificationHelper.scheduleDailyReminder(
                                                context,
                                                reminderHour,
                                                reminderMinute
                                            )
                                            onRemindersUpdate(true, reminderHour, reminderMinute)
                                            notificationStatusNote = "Reminder active"
                                        }
                                    } else {
                                        ReminderNotificationHelper.cancelDailyReminder(context)
                                        onRemindersUpdate(false, reminderHour, reminderMinute)
                                        notificationStatusNote = "Reminder paused"
                                    }
                                },
                                modifier = Modifier.testTag("settings_reminder_switch")
                            )
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(8 to 0, 12 to 30, 18 to 0, 20 to 0, 21 to 30).forEach { (h, m) ->
                                FilterChip(
                                    selected = reminderHour == h && reminderMinute == m,
                                    onClick = {
                                        reminderHour = h
                                        reminderMinute = m
                                        if (prefs.remindersEnabled) {
                                            ReminderNotificationHelper.scheduleDailyReminder(context, h, m)
                                        }
                                        onRemindersUpdate(prefs.remindersEnabled, h, m)
                                    },
                                    label = {
                                        Text("${DateUtils.formatTwoDigits(h)}:${DateUtils.formatTwoDigits(m)}")
                                    }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    ReminderNotificationHelper.showReminderNotification(context)
                                    notificationStatusNote = "Test notification sent"
                                }
                            }
                        ) {
                            Text("Send Test Reminder")
                        }

                        notificationStatusNote?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Customizable Goals
                item {
                    SettingsSectionCard(
                        icon = Icons.Default.Tune,
                        title = "Customizable Daily Goals"
                    ) {
                        GoalSliderRow("Calorie Target", "${calorieGoal.roundToInt()} kcal", calorieGoal, 1400f..4000f) {
                            calorieGoal = it
                        }
                        GoalSliderRow("Hydration Target", "${hydrationGoal.roundToInt()} ml", hydrationGoal, 1000f..5000f) {
                            hydrationGoal = it
                        }
                        GoalSliderRow(
                            "Sleep Target",
                            "${((sleepGoal * 2f).roundToInt() / 2f)} hrs",
                            sleepGoal,
                            5.5f..10f
                        ) { sleepGoal = it }
                        GoalSliderRow("Screen-Time Limit", "${screenGoal.roundToInt()} min", screenGoal, 30f..300f) {
                            screenGoal = it
                        }
                        GoalSliderRow("Daily Focus Goal", "${focusGoal.roundToInt()} min", focusGoal, 25f..240f) {
                            focusGoal = it
                        }
                        Button(
                            onClick = {
                                onGoalsUpdate(
                                    calorieGoal.roundToInt(),
                                    hydrationGoal.roundToInt(),
                                    (sleepGoal * 2f).roundToInt() / 2f,
                                    screenGoal.roundToInt(),
                                    focusGoal.roundToInt()
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_goals_button")
                        ) {
                            Text("Save Daily Goals")
                        }
                    }
                }

                // Backup & Restore
                item {
                    SettingsSectionCard(
                        icon = Icons.Default.Backup,
                        title = "Data Backup & Restore"
                    ) {
                        Text(
                            "Export your quests, 66-day history, XP, badges, and tool logs to a portable JSON file, or restore anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    exportLauncher.launch("mayans_track_backup_${DateUtils.todayIso()}.json")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_backup_button")
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Export")
                            }
                            OutlinedButton(
                                onClick = {
                                    importLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_backup_button")
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore")
                            }
                        }
                    }
                }

                // Danger Zone
                item {
                    SettingsSectionCard(
                        icon = Icons.Default.RestartAlt,
                        title = "Challenge & Progress Reset"
                    ) {
                        OutlinedButton(
                            onClick = { showRestartDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Restart 66-Day Cycle at Day 1")
                        }
                        Button(
                            onClick = { showFullResetDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reset_all_progress_button")
                        ) {
                            Text("Reset All Progress & Onboarding")
                        }
                    }
                }
            }
        }
    }

    if (showRestartDialog) {
        AlertDialog(
            onDismissRequest = { showRestartDialog = false },
            title = { Text("Restart 66-Day Cycle?") },
            text = { Text("Resets your challenge calendar to Day 1 while preserving your quests, XP, and tools.") },
            confirmButton = {
                Button(onClick = {
                    onRestartChallenge()
                    showRestartDialog = false
                }) { Text("Restart") }
            },
            dismissButton = {
                TextButton(onClick = { showRestartDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showFullResetDialog) {
        AlertDialog(
            onDismissRequest = { showFullResetDialog = false },
            title = { Text("Reset Everything?") },
            text = { Text("This erases all quests, XP, badges, 66-day history, and tool logs, and returns you to Onboarding.") },
            confirmButton = {
                Button(
                    onClick = {
                        showFullResetDialog = false
                        onResetAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Erase & Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showFullResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}

@Composable
private fun GoalSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
