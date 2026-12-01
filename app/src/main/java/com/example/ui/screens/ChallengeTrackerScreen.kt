package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.BadgeEntity
import com.example.data.local.DayStatus
import com.example.domain.ChallengeEngine
import com.example.ui.components.MetricChipCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.viewmodel.MainUiState
import com.example.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChallengeTrackerScreen(
    uiState: MainUiState,
    onRestartChallenge: () -> Unit
) {
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var showRestartConfirm by remember { mutableStateOf(false) }

    val summariesByDate = remember(uiState.daySummaries) {
        uiState.daySummaries.associateBy { it.dateIso }
    }
    val completedDaysCount = uiState.daySummaries.count {
        it.completedCount > 0 && it.status != DayStatus.MISSED.name
    }
    val completionRate = if (uiState.currentDay > 0) {
        ((completedDaysCount.toFloat() / uiState.currentDay.toFloat()) * 100f).toInt().coerceIn(0, 100)
    } else 0

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("66-Day Tracker", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            "Day ${uiState.currentDay} of 66 · ${66 - uiState.currentDay} days remaining",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showRestartConfirm = true },
                        modifier = Modifier.testTag("tracker_restart_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restart")
                    }
                }
            }

            // Overall Progress Statistics
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChipCard(
                        icon = Icons.Default.CheckCircle,
                        iconTint = EmeraldSuccess,
                        label = "Active Days",
                        value = "$completedDaysCount",
                        modifier = Modifier.weight(1f)
                    )
                    MetricChipCard(
                        icon = Icons.Default.LocalFireDepartment,
                        iconTint = EmberGold,
                        label = "Best Streak",
                        value = "${uiState.prefs.longestStreak}d",
                        modifier = Modifier.weight(1f)
                    )
                    MetricChipCard(
                        icon = Icons.Default.Bolt,
                        iconTint = MaterialTheme.colorScheme.primary,
                        label = "Consistency",
                        value = "$completionRate%",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 66-Day Grid Calendar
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
                        Text("66-Day Map (Tap any day for history)", style = MaterialTheme.typography.titleMedium)

                        // Legend
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CalendarLegendDot(EmeraldSuccess, "Completed")
                            CalendarLegendDot(EmberGold, "Partial / Today")
                            CalendarLegendDot(CrimsonAlert, "Missed")
                            CalendarLegendDot(MaterialTheme.colorScheme.surfaceVariant, "Upcoming")
                        }

                        // 6 columns x 11 rows = 66 days
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in 0 until 11) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (col in 0 until 6) {
                                        val dayNum = row * 6 + col + 1
                                        val dateIso = ChallengeEngine.dateForChallengeDay(
                                            uiState.prefs.challengeStartDateIso,
                                            dayNum
                                        )
                                        val summary = summariesByDate[dateIso]
                                        val isCurrent = dayNum == uiState.currentDay
                                        val isUpcoming = dayNum > uiState.currentDay

                                        val cellStatus = when {
                                            summary?.status == DayStatus.COMPLETED.name -> DayStatus.COMPLETED
                                            summary != null && summary.completedCount > 0 -> DayStatus.PARTIAL
                                            summary?.status == DayStatus.MISSED.name -> DayStatus.MISSED
                                            dayNum < uiState.currentDay -> DayStatus.MISSED
                                            else -> DayStatus.UPCOMING
                                        }

                                        val bgColor = when (cellStatus) {
                                            DayStatus.COMPLETED -> EmeraldSuccess.copy(alpha = 0.24f)
                                            DayStatus.PARTIAL -> EmberGold.copy(alpha = 0.24f)
                                            DayStatus.MISSED -> CrimsonAlert.copy(alpha = 0.20f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        }
                                        val borderColor = when {
                                            isCurrent -> EmberGold
                                            cellStatus == DayStatus.COMPLETED -> EmeraldSuccess.copy(alpha = 0.6f)
                                            cellStatus == DayStatus.MISSED -> CrimsonAlert.copy(alpha = 0.5f)
                                            else -> Color.Transparent
                                        }
                                        val textColor = when {
                                            isUpcoming -> MaterialTheme.colorScheme.onSurfaceVariant
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(bgColor)
                                                .border(
                                                    width = if (isCurrent) 2.dp else 1.dp,
                                                    color = borderColor,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { selectedDay = dayNum }
                                                .testTag("calendar_day_$dayNum"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                color = textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Milestone Checkpoints
            item {
                Text("66-Day Milestones", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                val milestones = listOf(
                    7 to "First Week Foundation",
                    14 to "Momentum Lock-In",
                    21 to "Habit Circuit Formed",
                    30 to "30-Day Obsidian Wall",
                    45 to "Deep Identity Shift",
                    66 to "Complete 66-Day Reset"
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    milestones.forEach { (dayTarget, title) ->
                        val reached = uiState.currentDay >= dayTarget && completedDaysCount >= (dayTarget / 2).coerceAtLeast(1)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (reached) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (reached) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = "Day $dayTarget",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (reached) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Achievement Badges
            item {
                val unlockedCount = uiState.badges.count { it.unlockedAt != null }
                Text(
                    "Achievement Badges ($unlockedCount/${uiState.badges.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(uiState.badges, key = { it.id }) { badge ->
                BadgeRow(badge)
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    selectedDay?.let { dayNum ->
        val dateIso = ChallengeEngine.dateForChallengeDay(uiState.prefs.challengeStartDateIso, dayNum)
        val summary = summariesByDate[dateIso]
        val dayCompletions = uiState.allCompletions.filter { it.dateIso == dateIso }
        AlertDialog(
            onDismissRequest = { selectedDay = null },
            title = { Text("Day $dayNum · ${DateUtils.formatPrettyDate(dateIso)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val statusLabel = when {
                        dayNum > uiState.currentDay -> "Upcoming Day"
                        summary?.status == DayStatus.COMPLETED.name -> "Completed (${summary.completedCount}/${summary.totalActiveCount})"
                        summary != null && summary.completedCount > 0 -> "Partial (${summary.completedCount}/${summary.totalActiveCount})"
                        else -> "Missed Day"
                    }
                    Text("Status: $statusLabel", style = MaterialTheme.typography.titleSmall)
                    if (summary != null) {
                        Text(
                            "XP Earned: +${summary.xpEarned}" +
                                if (summary.xpPenalty > 0) " · Penalty: -${summary.xpPenalty} XP" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (summary.note.isNotBlank()) {
                            Text(
                                summary.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    if (dayCompletions.isNotEmpty()) {
                        Text("Completed Quests:", style = MaterialTheme.typography.labelLarge)
                        dayCompletions.forEach { item ->
                            Text(
                                "• ${item.questTitle} (+${item.xpAwarded} XP)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else if (dayNum <= uiState.currentDay) {
                        Text(
                            "No quests recorded on this day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDay = null }) {
                    Text("Close")
                }
            }
        )
    }

    if (showRestartConfirm) {
        AlertDialog(
            onDismissRequest = { showRestartConfirm = false },
            title = { Text("Restart 66-Day Cycle?") },
            text = {
                Text("This restarts your calendar at Day 1 today and clears past daily check-in history while keeping your customized quests and tools.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestartChallenge()
                        showRestartConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Restart at Day 1")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun BadgeRow(badge: BadgeEntity) {
    val unlocked = badge.unlockedAt != null
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (unlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                    contentDescription = if (unlocked) "Unlocked badge" else "Locked badge",
                    tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(badge.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    badge.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "+${badge.xpBonus} XP",
                style = MaterialTheme.typography.labelMedium,
                color = if (unlocked) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End
            )
        }
    }
}
