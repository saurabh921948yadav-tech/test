package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.navigation.MiniToolIds
import com.example.ui.theme.CobaltInfo
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealHydration
import com.example.ui.theme.VioletMind
import com.example.ui.viewmodel.ToolsUiState

private data class ToolCardSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val statusBadge: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun ToolsHubScreen(
    toolsState: ToolsUiState,
    onOpenTool: (String) -> Unit
) {
    val cleanHours = ((System.currentTimeMillis() - toolsState.prefs.detoxStartTimestamp) / 3_600_000L).coerceAtLeast(0L)
    val tools = listOf(
        ToolCardSpec(
            id = MiniToolIds.FOCUS,
            title = "Focus Timer",
            subtitle = "Pomodoro & deep work sprints",
            statusBadge = "${toolsState.todayFocusMinutes} / ${toolsState.prefs.dailyFocusGoalMin}m",
            icon = Icons.Default.Timer,
            accent = EmberGold
        ),
        ToolCardSpec(
            id = MiniToolIds.MEDITATION,
            title = "Meditation Guide",
            subtitle = "Box breathing & guided calm",
            statusBadge = "${toolsState.meditationSessions.size} sessions",
            icon = Icons.Default.SelfImprovement,
            accent = VioletMind
        ),
        ToolCardSpec(
            id = MiniToolIds.CALORIES,
            title = "Calorie Tracker",
            subtitle = "Meals, macros & daily budget",
            statusBadge = "${toolsState.totalCaloriesToday} / ${toolsState.prefs.dailyCalorieGoal} kcal",
            icon = Icons.Default.Restaurant,
            accent = EmeraldSuccess
        ),
        ToolCardSpec(
            id = MiniToolIds.BOOKS,
            title = "Book Summaries",
            subtitle = "Actionable habit frameworks",
            statusBadge = "${toolsState.bookSummaries.count { it.isCompleted }}/${toolsState.bookSummaries.size} read",
            icon = Icons.Default.MenuBook,
            accent = CobaltInfo
        ),
        ToolCardSpec(
            id = MiniToolIds.SCREEN_TIME,
            title = "Screen-Time",
            subtitle = "Usage stats & digital budget",
            statusBadge = "${toolsState.effectiveScreenTimeMinutes} / ${toolsState.prefs.dailyScreenTimeLimitMin}m",
            icon = Icons.Default.PhoneAndroid,
            accent = CrimsonAlert
        ),
        ToolCardSpec(
            id = MiniToolIds.DOPAMINE_DETOX,
            title = "Dopamine Detox",
            subtitle = "Clean timer & urge resistance",
            statusBadge = "${cleanHours}h clean",
            icon = Icons.Default.Block,
            accent = EmberGold
        ),
        ToolCardSpec(
            id = MiniToolIds.SLEEP,
            title = "Sleep & Energy",
            subtitle = "Nightly hours & morning drive",
            statusBadge = toolsState.todaySleepLog?.let { "${it.durationHours}h logged" } ?: "Not logged",
            icon = Icons.Default.Bedtime,
            accent = CobaltInfo
        ),
        ToolCardSpec(
            id = MiniToolIds.HYDRATION_JOURNAL,
            title = "Hydration & Journal",
            subtitle = "Water intake & evening reflection",
            statusBadge = "${toolsState.totalHydrationMlToday} ml",
            icon = Icons.Default.WaterDrop,
            accent = TealHydration
        )
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Mini Tools", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Eight offline self-mastery instruments built directly into your 66-day reset.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(tools, key = { it.id }) { tool ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenTool(tool.id) }
                        .testTag("tool_card_${tool.id}")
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
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tool.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tool.icon,
                                    contentDescription = tool.title,
                                    tint = tool.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                tool.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                minLines = 2
                            )
                        }

                        Surface(
                            color = tool.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tool.statusBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = tool.accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
