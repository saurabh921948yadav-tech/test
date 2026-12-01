package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookSummaryEntity
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.VioletMind
import com.example.ui.viewmodel.FocusTimerState
import com.example.ui.viewmodel.MeditationTechnique
import com.example.ui.viewmodel.MeditationTimerState
import com.example.ui.viewmodel.ToolsUiState
import com.example.util.DateUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusTimerToolScreen(
    timerState: FocusTimerState,
    toolsState: ToolsUiState,
    onSelectMode: (String, Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onFinishAndLog: () -> Unit
) {
    val progress = if (timerState.totalSeconds > 0) {
        1f - (timerState.remainingSeconds.toFloat() / timerState.totalSeconds.toFloat())
    } else 0f
    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    val timeText = "${DateUtils.formatTwoDigits(mins)}:${DateUtils.formatTwoDigits(secs)}"

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Sprint 15m" to 15,
                        "Pomodoro 25m" to 25,
                        "Deep Work 50m" to 50,
                        "Short Break 5m" to 5
                    ).forEach { (label, duration) ->
                        FilterChip(
                            selected = timerState.modeLabel == label,
                            onClick = { onSelectMode(label, duration) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(timerState.modeLabel, style = MaterialTheme.typography.titleLarge)
                        AnimatedProgressRing(
                            progress = progress,
                            size = 210.dp,
                            strokeWidth = 14.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.displayLarge,
                                    modifier = Modifier.testTag("focus_timer_display")
                                )
                                Text(
                                    text = if (timerState.isRunning) "FOCUSING" else "READY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onResetTimer,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset timer")
                                Spacer(Modifier.width(6.dp))
                                Text("Reset")
                            }
                            Button(
                                onClick = onToggleTimer,
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(50.dp)
                                    .testTag("focus_start_pause_button")
                            ) {
                                Icon(
                                    if (timerState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (timerState.isRunning) "Pause" else "Start")
                            }
                        }

                        TextButton(
                            onClick = onFinishAndLog,
                            modifier = Modifier.testTag("focus_complete_now_button")
                        ) {
                            Text("Complete & Claim XP Now")
                        }
                    }
                }
            }

            item {
                Text(
                    "Today's Focus: ${toolsState.todayFocusMinutes} / ${toolsState.prefs.dailyFocusGoalMin} min",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(toolsState.focusSessions.take(8), key = { it.id }) { session ->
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
                            Text(session.mode, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${session.durationMinutes} min · ${DateUtils.formatTime(session.completedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "+${session.xpEarned} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeditationToolScreen(
    meditationState: MeditationTimerState,
    toolsState: ToolsUiState,
    onSelectTechnique: (MeditationTechnique) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCompleteSession: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = meditationState.orbScaleTarget,
        animationSpec = tween(durationMillis = 1200),
        label = "breath_orb"
    )
    val mins = meditationState.remainingSeconds / 60
    val secs = meditationState.remainingSeconds % 60
    val timeText = "${DateUtils.formatTwoDigits(mins)}:${DateUtils.formatTwoDigits(secs)}"

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeditationTechnique.entries.forEach { tech ->
                        FilterChip(
                            selected = meditationState.technique == tech,
                            onClick = { onSelectTechnique(tech) },
                            label = { Text(tech.label) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 5, 10, 15).forEach { m ->
                        FilterChip(
                            selected = meditationState.totalSeconds == m * 60,
                            onClick = { onSelectMinutes(m) },
                            label = { Text("${m}m") }
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            meditationState.technique.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Box(
                            modifier = Modifier.size(210.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(190.dp)
                                    .scale(scale)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                VioletMind.copy(alpha = 0.55f),
                                                VioletMind.copy(alpha = 0.14f)
                                            )
                                        )
                                    )
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(timeText, style = MaterialTheme.typography.displayMedium)
                                Text(
                                    meditationState.phaseText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VioletMind
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onResetTimer,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text("Reset")
                            }
                            Button(
                                onClick = onToggleTimer,
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(50.dp)
                                    .testTag("meditation_start_button")
                            ) {
                                Text(if (meditationState.isRunning) "Pause" else "Begin Session")
                            }
                        }

                        TextButton(onClick = onCompleteSession) {
                            Text("Log Session Now")
                        }
                    }
                }
            }

            item {
                Text("Recent Sessions (${toolsState.meditationSessions.size})", style = MaterialTheme.typography.titleMedium)
            }

            items(toolsState.meditationSessions.take(6), key = { it.id }) { session ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(session.technique, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${session.durationSeconds / 60} min · ${DateUtils.formatPrettyDate(session.dateIso)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("+${session.xpEarned} XP", style = MaterialTheme.typography.labelLarge, color = VioletMind)
                    }
                }
            }
        }
    }
}

@Composable
fun BookSummariesToolScreen(
    toolsState: ToolsUiState,
    onToggleBookmark: (BookSummaryEntity) -> Unit,
    onToggleCompleted: (BookSummaryEntity) -> Unit
) {
    var filterSaved by remember { mutableStateOf(false) }
    var selectedBook by remember { mutableStateOf<BookSummaryEntity?>(null) }

    val books = remember(toolsState.bookSummaries, filterSaved) {
        if (filterSaved) toolsState.bookSummaries.filter { it.isBookmarked }
        else toolsState.bookSummaries
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !filterSaved,
                        onClick = { filterSaved = false },
                        label = { Text("All (${toolsState.bookSummaries.size})") }
                    )
                    FilterChip(
                        selected = filterSaved,
                        onClick = { filterSaved = true },
                        label = { Text("Bookmarked (${toolsState.bookSummaries.count { it.isBookmarked }})") }
                    )
                }
            }

            items(books, key = { it.id }) { book ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (book.isCompleted) EmeraldSuccess.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedBook = book }
                        .testTag("book_item_${book.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${book.category} · ${book.readMinutes} min read",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row {
                                IconButton(onClick = { onToggleBookmark(book) }) {
                                    Icon(
                                        if (book.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark summary",
                                        tint = if (book.isBookmarked) EmberGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onToggleCompleted(book) }) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Mark read",
                                        tint = if (book.isCompleted) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(book.title, style = MaterialTheme.typography.titleLarge)
                        Text(book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(book.coreThesis, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    selectedBook?.let { book ->
        AlertDialog(
            onDismissRequest = { selectedBook = null },
            title = { Text(book.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(book.coreThesis, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Key Takeaways:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    book.keyTakeaways.split("||").forEach { point ->
                        Text("• $point", style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("ACTION RULE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(book.actionRule, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (!book.isCompleted) onToggleCompleted(book)
                    selectedBook = null
                }) {
                    Text(if (book.isCompleted) "Done" else "Mark Read (+25 XP)")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedBook = null }) { Text("Close") }
            }
        )
    }
}

@Composable
fun DopamineDetoxToolScreen(
    toolsState: ToolsUiState,
    onLogTrigger: (trigger: String, urge: Int, resisted: Boolean, swap: String) -> Unit,
    onDeleteTrigger: (Long) -> Unit,
    onResetCleanTimer: () -> Unit
) {
    var triggerInput by remember { mutableStateOf("") }
    var swapInput by remember { mutableStateOf("") }
    var urgeSlider by remember { mutableFloatStateOf(3f) }
    var resisted by remember { mutableStateOf(true) }
    var showError by remember { mutableStateOf(false) }

    val elapsedMillis = (System.currentTimeMillis() - toolsState.prefs.detoxStartTimestamp).coerceAtLeast(0L)
    val cleanDays = elapsedMillis / 86_400_000L
    val cleanHours = (elapsedMillis % 86_400_000L) / 3_600_000L
    val resistedCount = toolsState.dopamineTriggers.count { it.resisted }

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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Clean Streak", style = MaterialTheme.typography.labelMedium, color = EmberGold)
                            Text("${cleanDays}d ${cleanHours}h", style = MaterialTheme.typography.displayMedium)
                            Text(
                                "$resistedCount urges resisted total",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onResetCleanTimer) {
                            Text("Reset Timer")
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
                        Text("Log Trigger & Avoidance", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = triggerInput,
                            onValueChange = {
                                triggerInput = it
                                if (showError && it.isNotBlank()) showError = false
                            },
                            label = { Text("Trigger / Temptation") },
                            placeholder = { Text("e.g., Short-form video feed") },
                            isError = showError,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("detox_trigger_input")
                        )
                        OutlinedTextField(
                            value = swapInput,
                            onValueChange = { swapInput = it },
                            label = { Text("Replacement Action Taken") },
                            placeholder = { Text("e.g., 10 push-ups & glass of water") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Urge Intensity", style = MaterialTheme.typography.labelLarge)
                            Text("${urgeSlider.roundToInt()} / 5", color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = urgeSlider,
                            onValueChange = { urgeSlider = it },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Resisted Successfully (+20 XP)", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = resisted, onCheckedChange = { resisted = it })
                        }
                        Button(
                            onClick = {
                                if (triggerInput.isBlank()) {
                                    showError = true
                                } else {
                                    onLogTrigger(
                                        triggerInput.trim(),
                                        urgeSlider.roundToInt(),
                                        resisted,
                                        swapInput.ifBlank { "Mindful pause" }
                                    )
                                    triggerInput = ""
                                    swapInput = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("detox_submit_button")
                        ) {
                            Text("Log Trigger")
                        }
                    }
                }
            }

            items(toolsState.dopamineTriggers, key = { it.id }) { item ->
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(item.triggerName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (item.resisted) "RESISTED" else "SLIPPED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.resisted) EmeraldSuccess else CrimsonAlert
                                )
                            }
                            Text(
                                "Swap: ${item.replacementAction} · Urge ${item.urgeLevel}/5",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteTrigger(item.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete trigger")
                        }
                    }
                }
            }
        }
    }
}
