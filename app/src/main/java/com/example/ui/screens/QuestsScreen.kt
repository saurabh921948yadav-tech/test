package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.QuestCategory
import com.example.data.local.QuestEntity
import com.example.ui.components.CategoryBadge
import com.example.ui.components.QuestEditorBottomSheet
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.viewmodel.MainUiState

@Composable
fun QuestsScreen(
    uiState: MainUiState,
    onToggleQuestCompletion: (QuestEntity) -> Unit,
    onAddQuest: (title: String, desc: String, category: String, xp: Int) -> Unit,
    onUpdateQuest: (QuestEntity) -> Unit,
    onDeleteQuest: (Long) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingQuest by remember { mutableStateOf<QuestEntity?>(null) }
    var deletingQuest by remember { mutableStateOf<QuestEntity?>(null) }

    val completedIds = uiState.completedQuestIdsToday
    val filteredQuests = remember(uiState.allQuests, selectedFilter) {
        when (selectedFilter) {
            "ALL" -> uiState.allQuests
            "ACTIVE" -> uiState.allQuests.filter { it.isActive }
            else -> uiState.allQuests.filter { it.category == selectedFilter }
        }
    }

    val activeTotal = uiState.activeQuests.size
    val activeDone = uiState.activeQuests.count { it.id in completedIds }
    val todayXp = uiState.todayCompletions.sumOf { it.xpAwarded }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Daily Quests", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Complete daily quests to earn XP, build your streak, and customize your 66-day load.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$activeDone / $activeTotal Active Completed",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "+$todayXp XP Today",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { uiState.todayCompletionPercent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == "ALL",
                        onClick = { selectedFilter = "ALL" },
                        label = { Text("All (${uiState.allQuests.size})") }
                    )
                    FilterChip(
                        selected = selectedFilter == "ACTIVE",
                        onClick = { selectedFilter = "ACTIVE" },
                        label = { Text("Active ($activeTotal)") }
                    )
                    QuestCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedFilter == cat.name,
                            onClick = { selectedFilter = cat.name },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            if (filteredQuests.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No quests in this view", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap the + button below to create a custom quest.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredQuests, key = { it.id }) { quest ->
                    val isDone = quest.id in completedIds
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDone) EmeraldSuccess
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable(enabled = quest.isActive) {
                                            onToggleQuestCompletion(quest)
                                        }
                                        .testTag("quest_check_${quest.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Mark quest incomplete",
                                            tint = Color(0xFF0A1F14),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = quest.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (quest.description.isNotBlank()) {
                                        Text(
                                            text = quest.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = quest.isActive,
                                    onCheckedChange = { active ->
                                        onUpdateQuest(quest.copy(isActive = active))
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CategoryBadge(quest.category)
                                    Text(
                                        text = "+${quest.xpReward} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (!quest.isActive) {
                                        Text(
                                            text = "Paused",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = { editingQuest = quest },
                                        modifier = Modifier.testTag("edit_quest_${quest.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit quest",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { deletingQuest = quest },
                                        modifier = Modifier.testTag("delete_quest_${quest.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete quest",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_quest_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add new quest")
        }
    }

    if (showCreateSheet) {
        QuestEditorBottomSheet(
            initialQuest = null,
            onDismiss = { showCreateSheet = false },
            onSave = { title, desc, cat, xp ->
                onAddQuest(title, desc, cat, xp)
                showCreateSheet = false
            }
        )
    }

    editingQuest?.let { target ->
        QuestEditorBottomSheet(
            initialQuest = target,
            onDismiss = { editingQuest = null },
            onSave = { title, desc, cat, xp ->
                onUpdateQuest(
                    target.copy(
                        title = title,
                        description = desc,
                        category = cat,
                        xpReward = xp
                    )
                )
                editingQuest = null
            },
            onDelete = {
                onDeleteQuest(target.id)
                editingQuest = null
            }
        )
    }

    deletingQuest?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingQuest = null },
            title = { Text("Delete Quest?") },
            text = { Text("Remove \"${target.title}\" from your daily routine? Historical completions remain in your calendar.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteQuest(target.id)
                        deletingQuest = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingQuest = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
