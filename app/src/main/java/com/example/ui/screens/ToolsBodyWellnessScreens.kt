package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.system.ScreenTimeStatsProvider
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.theme.CobaltInfo
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealHydration
import com.example.ui.viewmodel.ToolsUiState
import com.example.util.DateUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalorieTrackerToolScreen(
    toolsState: ToolsUiState,
    onAddMeal: (name: String, type: String, calories: Int, protein: Int, carbs: Int, fat: Int) -> Unit,
    onDeleteMeal: (Long) -> Unit
) {
    var mealName by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf("Lunch") }
    var caloriesStr by remember { mutableStateOf("") }
    var proteinStr by remember { mutableStateOf("") }
    var carbsStr by remember { mutableStateOf("") }
    var fatStr by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf(false) }

    val totalCal = toolsState.totalCaloriesToday
    val goalCal = toolsState.prefs.dailyCalorieGoal.coerceAtLeast(1)
    val progress = (totalCal.toFloat() / goalCal.toFloat()).coerceIn(0f, 1f)
    val totalP = toolsState.todayCalories.sumOf { it.proteinG }
    val totalC = toolsState.todayCalories.sumOf { it.carbsG }
    val totalF = toolsState.todayCalories.sumOf { it.fatG }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Today's Intake", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                                Text("$totalCal / $goalCal kcal", style = MaterialTheme.typography.headlineMedium)
                            }
                            Text(
                                "${(goalCal - totalCal)} left",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (totalCal > goalCal) CrimsonAlert else MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Protein: ${totalP}g", style = MaterialTheme.typography.bodySmall)
                            Text("Carbs: ${totalC}g", style = MaterialTheme.typography.bodySmall)
                            Text("Fat: ${totalF}g", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Log Meal", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Breakfast", "Lunch", "Dinner", "Snack").forEach { type ->
                                FilterChip(
                                    selected = mealType == type,
                                    onClick = { mealType = type },
                                    label = { Text(type) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = mealName,
                            onValueChange = {
                                mealName = it
                                if (inputError) inputError = false
                            },
                            label = { Text("Meal name") },
                            placeholder = { Text("e.g., Grilled chicken bowl") },
                            isError = inputError,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calorie_meal_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = caloriesStr,
                                onValueChange = {
                                    caloriesStr = it.filter(Char::isDigit)
                                    if (inputError) inputError = false
                                },
                                label = { Text("kcal") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calorie_kcal_input")
                            )
                            OutlinedTextField(
                                value = proteinStr,
                                onValueChange = { proteinStr = it.filter(Char::isDigit) },
                                label = { Text("P (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = carbsStr,
                                onValueChange = { carbsStr = it.filter(Char::isDigit) },
                                label = { Text("C (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = fatStr,
                                onValueChange = { fatStr = it.filter(Char::isDigit) },
                                label = { Text("F (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                val kcal = caloriesStr.toIntOrNull()
                                if (mealName.isBlank() || kcal == null || kcal <= 0) {
                                    inputError = true
                                } else {
                                    onAddMeal(
                                        mealName.trim(),
                                        mealType,
                                        kcal,
                                        proteinStr.toIntOrNull() ?: 0,
                                        carbsStr.toIntOrNull() ?: 0,
                                        fatStr.toIntOrNull() ?: 0
                                    )
                                    mealName = ""
                                    caloriesStr = ""
                                    proteinStr = ""
                                    carbsStr = ""
                                    fatStr = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("calorie_add_button")
                        ) {
                            Text("Add Entry")
                        }
                    }
                }
            }

            items(toolsState.todayCalories, key = { it.id }) { entry ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${entry.mealName} · ${entry.mealType}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${entry.calories} kcal (P ${entry.proteinG}g · C ${entry.carbsG}g · F ${entry.fatG}g)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteMeal(entry.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete meal")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenTimeToolScreen(
    toolsState: ToolsUiState,
    onRefreshUsage: () -> Unit,
    onSaveManualMinutes: (Int, String) -> Unit
) {
    val context = LocalContext.current
    val provider = remember(context) { ScreenTimeStatsProvider(context) }

    val existingManual = toolsState.todayManualScreenTime
    var manualMinutes by remember(existingManual) {
        mutableFloatStateOf((existingManual?.minutesLogged ?: 45).toFloat())
    }
    var note by remember(existingManual) {
        mutableStateOf(existingManual?.topDistractionNote ?: "")
    }

    val limit = toolsState.prefs.dailyScreenTimeLimitMin.coerceAtLeast(1)
    val used = toolsState.effectiveScreenTimeMinutes
    val fraction = (used.toFloat() / limit.toFloat()).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Screen Budget", style = MaterialTheme.typography.labelMedium, color = EmberGold)
                            Text("$used / $limit min", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                if (toolsState.deviceUsage.permissionGranted) "Live Android Usage Stats active"
                                else "Manual check-in mode (grant Usage Access for automatic app totals)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        AnimatedProgressRing(
                            progress = fraction,
                            size = 92.dp,
                            strokeWidth = 9.dp,
                            startColor = if (used > limit) CrimsonAlert else EmberGold,
                            endColor = if (used > limit) CrimsonAlert else EmeraldSuccess
                        ) {
                            Text(
                                "${(fraction * 100).roundToInt()}%",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            // Android UsageStatsManager Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Android Usage Telemetry", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = onRefreshUsage) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh device usage")
                            }
                        }

                        if (!toolsState.deviceUsage.permissionGranted) {
                            Text(
                                "Allow Usage Access in Android Settings to read real per-app foreground time directly on your device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(provider.createUsageAccessSettingsIntent())
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Open Usage Access Settings")
                            }
                        } else if (toolsState.deviceUsage.topApps.isEmpty()) {
                            Text(
                                "Usage Access granted. No other app foreground usage recorded yet today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            toolsState.deviceUsage.topApps.forEach { app ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(app.appLabel, style = MaterialTheme.typography.bodyMedium)
                                    Text("${app.minutesUsed} min", style = MaterialTheme.typography.labelLarge, color = EmberGold)
                                }
                            }
                        }
                    }
                }
            }

            // Manual Screen-Time Fallback Logger
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Manual Screen-Time Log", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Leisure screen time today", style = MaterialTheme.typography.bodyMedium)
                            Text("${manualMinutes.roundToInt()} min", color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = manualMinutes,
                            onValueChange = { manualMinutes = it },
                            valueRange = 0f..360f
                        )
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Top distraction or win") },
                            placeholder = { Text("e.g., Kept phone docked during work") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSaveManualMinutes(manualMinutes.roundToInt(), note) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_screentime_button")
                        ) {
                            Text("Save Today's Log")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SleepLoggerToolScreen(
    toolsState: ToolsUiState,
    onSaveSleep: (bedtime: String, wakeTime: String, durationHours: Float, quality: Int, energy: Int) -> Unit
) {
    val existing = toolsState.todaySleepLog
    var bedtime by remember(existing) { mutableStateOf(existing?.bedtimeLabel ?: "10:30 PM") }
    var wakeTime by remember(existing) { mutableStateOf(existing?.wakeTimeLabel ?: "6:00 AM") }
    var duration by remember(existing) { mutableFloatStateOf(existing?.durationHours ?: toolsState.prefs.dailySleepGoalHours) }
    var quality by remember(existing) { mutableIntStateOf(existing?.qualityRating ?: 4) }
    var energy by remember(existing) { mutableIntStateOf(existing?.energyRating ?: 4) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Sleep & Morning Energy (Goal: ${toolsState.prefs.dailySleepGoalHours}h)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = bedtime,
                                onValueChange = { bedtime = it },
                                label = { Text("Bedtime") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = wakeTime,
                                onValueChange = { wakeTime = it },
                                label = { Text("Wake Time") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sleep Duration", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "${((duration * 2f).roundToInt() / 2f)} hrs",
                                color = CobaltInfo
                            )
                        }
                        Slider(
                            value = duration,
                            onValueChange = { duration = it },
                            valueRange = 3f..12f,
                            steps = 17
                        )

                        Text("Sleep Quality (1–5)", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..5).forEach { score ->
                                FilterChip(
                                    selected = quality == score,
                                    onClick = { quality = score },
                                    label = { Text("$score") }
                                )
                            }
                        }

                        Text("Morning Energy (1–5)", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..5).forEach { score ->
                                FilterChip(
                                    selected = energy == score,
                                    onClick = { energy = score },
                                    label = { Text("$score") }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val rounded = (duration * 2f).roundToInt() / 2f
                                onSaveSleep(bedtime, wakeTime, rounded, quality, energy)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_sleep_button")
                        ) {
                            Text("Save Today's Sleep Log")
                        }
                    }
                }
            }

            item {
                Text("Recent Sleep Logs", style = MaterialTheme.typography.titleMedium)
            }

            items(toolsState.sleepLogs.take(7), key = { it.dateIso }) { log ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(DateUtils.formatPrettyDate(log.dateIso), style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${log.bedtimeLabel} → ${log.wakeTimeLabel} · Quality ${log.qualityRating}/5 · Energy ${log.energyRating}/5",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("${log.durationHours}h", style = MaterialTheme.typography.titleMedium, color = CobaltInfo)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HydrationJournalToolScreen(
    toolsState: ToolsUiState,
    onAddWater: (Int) -> Unit,
    onDeleteWater: (Long) -> Unit,
    onSaveJournal: (win: String, lesson: String, gratitude: String, mood: String) -> Unit
) {
    val existingJournal = toolsState.todayJournal
    var winText by remember(existingJournal) { mutableStateOf(existingJournal?.winText ?: "") }
    var lessonText by remember(existingJournal) { mutableStateOf(existingJournal?.lessonText ?: "") }
    var gratitudeText by remember(existingJournal) { mutableStateOf(existingJournal?.gratitudeText ?: "") }
    var mood by remember(existingJournal) { mutableStateOf(existingJournal?.mood ?: "Focused") }

    val totalWater = toolsState.totalHydrationMlToday
    val waterGoal = toolsState.prefs.dailyHydrationGoalMl.coerceAtLeast(1)
    val waterProgress = (totalWater.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hydration Tracker Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Hydration Tracker", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "$totalWater / $waterGoal ml",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TealHydration
                                )
                            }
                            AnimatedProgressRing(
                                progress = waterProgress,
                                size = 76.dp,
                                strokeWidth = 8.dp,
                                startColor = TealHydration,
                                endColor = EmeraldSuccess
                            ) {
                                Icon(Icons.Default.WaterDrop, contentDescription = "Water", tint = TealHydration)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(250, 500, 750).forEach { ml ->
                                Button(
                                    onClick = { onAddWater(ml) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_water_${ml}")
                                ) {
                                    Text("+${ml}ml")
                                }
                            }
                        }

                        if (toolsState.todayHydration.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                toolsState.todayHydration.take(4).forEach { entry ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "+${entry.amountMl} ml at ${DateUtils.formatTime(entry.createdAt)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        IconButton(onClick = { onDeleteWater(entry.id) }) {
                                            Icon(
                                                Icons.Default.DeleteOutline,
                                                contentDescription = "Undo water entry",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Reflection Journal Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Daily Reflection Journal", style = MaterialTheme.typography.titleLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Focused", "Energized", "Steady", "Tested", "Grateful").forEach { m ->
                                FilterChip(
                                    selected = mood == m,
                                    onClick = { mood = m },
                                    label = { Text(m) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = winText,
                            onValueChange = { winText = it },
                            label = { Text("Win of the day") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("journal_win_input")
                        )
                        OutlinedTextField(
                            value = lessonText,
                            onValueChange = { lessonText = it },
                            label = { Text("Key lesson or adjustment") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = gratitudeText,
                            onValueChange = { gratitudeText = it },
                            label = { Text("Grateful for") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSaveJournal(winText, lessonText, gratitudeText, mood) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_journal_button")
                        ) {
                            Text("Save Reflection")
                        }
                    }
                }
            }

            if (toolsState.journalEntries.isNotEmpty()) {
                item {
                    Text("Reflection Archive", style = MaterialTheme.typography.titleMedium)
                }
                items(toolsState.journalEntries.take(7), key = { it.dateIso }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Day ${entry.dayNumber} · ${DateUtils.formatPrettyDate(entry.dateIso)}", style = MaterialTheme.typography.labelLarge, color = EmberGold)
                                Text(entry.mood, style = MaterialTheme.typography.labelSmall)
                            }
                            if (entry.winText.isNotBlank()) {
                                Text("Win: ${entry.winText}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (entry.lessonText.isNotBlank()) {
                                Text("Lesson: ${entry.lessonText}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
