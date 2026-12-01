package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.QuestEntity
import com.example.data.preferences.HardModePenaltyType
import com.example.data.seed.AssessmentAnswers
import com.example.data.seed.SeedCatalog
import com.example.ui.components.CategoryBadge
import com.example.ui.components.QuestEditorBottomSheet
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onCompleteOnboarding: (
        answers: AssessmentAnswers,
        customizedQuests: List<QuestEntity>,
        hardModeEnabled: Boolean,
        penaltyType: HardModePenaltyType,
        xpPenalty: Int
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var userName by remember { mutableStateOf("") }
    var primaryGoal by remember { mutableStateOf("Build Unbreakable Discipline") }
    var lifestyleRhythm by remember { mutableStateOf("Busy Professional") }
    var sleepTargetHours by remember { mutableFloatStateOf(7.5f) }
    var fitnessLevel by remember { mutableStateOf("Moderate") }
    var disciplineChallenge by remember { mutableStateOf("Mindless Scrolling") }
    var productivityFocus by remember { mutableStateOf("Deep Work Blocks") }

    var hardModeEnabled by remember { mutableStateOf(false) }
    var penaltyType by remember { mutableStateOf(HardModePenaltyType.XP_DEDUCTION) }
    var xpPenalty by remember { mutableFloatStateOf(100f) }

    val customQuests = remember { mutableStateListOf<QuestEntity>() }
    var editingQuestIndex by remember { mutableStateOf<Int?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = step > 0) {
        step--
    }

    val currentAnswers = AssessmentAnswers(
        userName = userName,
        primaryGoal = primaryGoal,
        lifestyleRhythm = lifestyleRhythm,
        sleepTargetHours = (sleepTargetHours * 2f).roundToInt() / 2f,
        fitnessLevel = fitnessLevel,
        disciplineChallenge = disciplineChallenge,
        productivityFocus = productivityFocus
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            if (step > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { step-- }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous step")
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Step $step of 4",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { step / 4f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> WelcomeStep(
                        onBegin = { step = 1 }
                    )

                    1 -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Who is stepping onto the track?",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "66 days rewires automatic behavior. Tell us your anchor goal and daily rhythm.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { userName = it },
                            label = { Text("Your Name or Callsign") },
                            placeholder = { Text("e.g., Mayank") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )

                        SelectionGroup(
                            title = "Primary 66-Day Mission",
                            options = listOf(
                                "Build Unbreakable Discipline",
                                "Peak Fitness & Energy",
                                "Laser Focus & Career Mastery",
                                "Mental Clarity & Calm"
                            ),
                            selected = primaryGoal,
                            onSelect = { primaryGoal = it }
                        )

                        SelectionGroup(
                            title = "Current Lifestyle Rhythm",
                            options = listOf(
                                "Busy Professional",
                                "Student / Builder",
                                "Founder / Creator",
                                "Shift / Flexible Schedule"
                            ),
                            selected = lifestyleRhythm,
                            onSelect = { lifestyleRhythm = it }
                        )
                    }

                    2 -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Body & Recovery Baseline",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Calibrate your daily physical training and sleep recovery targets.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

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
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Nightly Sleep Target", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${((sleepTargetHours * 2f).roundToInt() / 2f)} hrs",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = sleepTargetHours,
                                    onValueChange = { sleepTargetHours = it },
                                    valueRange = 5.5f..9.5f,
                                    steps = 7
                                )
                            }
                        }

                        SelectionGroup(
                            title = "Fitness Conditioning",
                            options = listOf("Beginner", "Moderate", "Athlete"),
                            selected = fitnessLevel,
                            onSelect = { fitnessLevel = it }
                        )
                    }

                    3 -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Discipline & Focus",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Identify your primary friction point so your program directly neutralizes it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        SelectionGroup(
                            title = "Biggest Daily Friction",
                            options = listOf(
                                "Mindless Scrolling",
                                "Procrastination",
                                "Inconsistent Routine",
                                "Impulse Cravings"
                            ),
                            selected = disciplineChallenge,
                            onSelect = { disciplineChallenge = it }
                        )

                        SelectionGroup(
                            title = "Productivity Focus",
                            options = listOf(
                                "Deep Work Blocks",
                                "Creative Output",
                                "Study & Reading"
                            ),
                            selected = productivityFocus,
                            onSelect = { productivityFocus = it }
                        )
                    }

                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Your 66-Day Blueprint",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Customize every daily quest and choose whether Hard Mode enforces penalties on missed days.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daily Quests (${customQuests.count { it.isActive }} active)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = { showAddSheet = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Quest")
                            }
                        }

                        customQuests.forEachIndexed { index, quest ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = quest.isActive,
                                        onCheckedChange = { checked ->
                                            customQuests[index] = quest.copy(isActive = checked)
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = quest.title,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Spacer(Modifier.height(4.dp))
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
                                        }
                                    }
                                    IconButton(onClick = { editingQuestIndex = index }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Customize quest")
                                    }
                                }
                            }
                        }

                        // Hard Mode Card
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (hardModeEnabled) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (hardModeEnabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                            )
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Shield,
                                            contentDescription = "Hard Mode",
                                            tint = if (hardModeEnabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text("Hard Mode", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "Enforce accountability for missed days",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = hardModeEnabled,
                                        onCheckedChange = { hardModeEnabled = it },
                                        modifier = Modifier.testTag("onboarding_hardmode_switch")
                                    )
                                }

                                if (hardModeEnabled) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HardModePenaltyType.entries.forEach { type ->
                                            FilterChip(
                                                selected = penaltyType == type,
                                                onClick = { penaltyType = type },
                                                label = { Text(type.label) }
                                            )
                                        }
                                    }
                                    if (penaltyType == HardModePenaltyType.XP_DEDUCTION) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Penalty per missed day", style = MaterialTheme.typography.labelMedium)
                                            Text(
                                                "-${xpPenalty.roundToInt()} XP",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                        Slider(
                                            value = xpPenalty,
                                            onValueChange = { xpPenalty = it },
                                            valueRange = 50f..350f,
                                            steps = 5
                                        )
                                    } else {
                                        Text(
                                            text = "Warning: Missing an entire day resets your cycle back to Day 1.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            if (step > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { step-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text("Back")
                        }
                        Button(
                            onClick = {
                                if (step < 3) {
                                    step++
                                } else if (step == 3) {
                                    val generated = SeedCatalog.generatePersonalizedProgram(currentAnswers)
                                    customQuests.clear()
                                    customQuests.addAll(generated.quests)
                                    step = 4
                                } else {
                                    onCompleteOnboarding(
                                        currentAnswers,
                                        customQuests.toList(),
                                        hardModeEnabled,
                                        penaltyType,
                                        xpPenalty.roundToInt()
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(2f)
                                .height(50.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Text(if (step < 4) "Continue" else "Start Day 1")
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                if (step < 4) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        QuestEditorBottomSheet(
            initialQuest = null,
            onDismiss = { showAddSheet = false },
            onSave = { title, desc, cat, xp ->
                customQuests.add(
                    QuestEntity(
                        title = title,
                        description = desc,
                        category = cat,
                        xpReward = xp,
                        isActive = true,
                        isCustom = true,
                        sortOrder = customQuests.size
                    )
                )
                showAddSheet = false
            }
        )
    }

    val editIdx = editingQuestIndex
    if (editIdx != null && editIdx in customQuests.indices) {
        QuestEditorBottomSheet(
            initialQuest = customQuests[editIdx],
            onDismiss = { editingQuestIndex = null },
            onSave = { title, desc, cat, xp ->
                customQuests[editIdx] = customQuests[editIdx].copy(
                    title = title,
                    description = desc,
                    category = cat,
                    xpReward = xp
                )
                editingQuestIndex = null
            },
            onDelete = {
                customQuests.removeAt(editIdx)
                editingQuestIndex = null
            }
        )
    }
}

@Composable
private fun WelcomeStep(onBegin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_onboarding_hero_1796147691935),
                    contentDescription = "Mayank's track 66-day ascent illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon_foreground_img),
                        contentDescription = "Mayank's track emblem",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "MAYANK'S TRACK",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "66-Day Life Reset",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Text(
                text = "Sixty-six days to forge an automatic new baseline.",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "Research shows it takes an average of 66 days for deliberate habits to become second nature. Answer four quick prompts to generate your custom daily quests, XP rank system, and 8 self-mastery tools.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WelcomeBullet("Personalized 66-day quests & full customization")
                WelcomeBullet("Offline-first local persistence & JSON backups")
                WelcomeBullet("8 productivity tools: Focus, Sleep, Detox, Screen-Time & more")
                WelcomeBullet("Zero subscriptions. Zero mandatory accounts.")
            }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onBegin,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("onboarding_begin_button")
        ) {
            Icon(Icons.Default.Bolt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Begin Personal Assessment", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun WelcomeBullet(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SelectionGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(option) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (isSelected) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
