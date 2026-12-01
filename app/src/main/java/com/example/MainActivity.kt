package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.HardModeAlertDialog
import com.example.ui.components.QuestEditorBottomSheet
import com.example.ui.components.RewardCelebrationDialog
import com.example.ui.navigation.CardsRoute
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.MiniToolIds
import com.example.ui.navigation.OnboardingRoute
import com.example.ui.navigation.QuestsRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.ToolDetailRoute
import com.example.ui.navigation.ToolsRoute
import com.example.ui.navigation.TrackerRoute
import com.example.ui.screens.BookSummariesToolScreen
import com.example.ui.screens.CalorieTrackerToolScreen
import com.example.ui.screens.ChallengeTrackerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DopamineDetoxToolScreen
import com.example.ui.screens.FocusTimerToolScreen
import com.example.ui.screens.HydrationJournalToolScreen
import com.example.ui.screens.MeditationToolScreen
import com.example.ui.screens.MotivationCardsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.ScreenTimeToolScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SleepLoggerToolScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.MayansTrackTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.RewardCelebration
import com.example.ui.viewmodel.ToolsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MayansTrackApp
        setContent {
            val mainVm: MainViewModel = viewModel(factory = MainViewModel.factory(app))
            val toolsVm: ToolsViewModel = viewModel(factory = ToolsViewModel.factory(app))
            val uiState by mainVm.uiState.collectAsStateWithLifecycle()

            MayansTrackTheme(themeMode = uiState.prefs.parsedThemeMode) {
                if (!uiState.isReady) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    MayansTrackShell(mainVm = mainVm, toolsVm = toolsVm)
                }
            }
        }
    }
}

private data class TopNavItem(
    val label: String,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayansTrackShell(
    mainVm: MainViewModel,
    toolsVm: ToolsViewModel
) {
    val uiState by mainVm.uiState.collectAsStateWithLifecycle()
    val toolsState by toolsVm.uiState.collectAsStateWithLifecycle()
    val focusTimer by toolsVm.focusTimer.collectAsStateWithLifecycle()
    val meditationTimer by toolsVm.meditationTimer.collectAsStateWithLifecycle()
    val rewardCelebration by mainVm.rewardCelebration.collectAsStateWithLifecycle()
    val hardModeAlert by mainVm.hardModeAlert.collectAsStateWithLifecycle()
    val mainStatus by mainVm.statusMessage.collectAsStateWithLifecycle()
    val toolFeedback by toolsVm.toolFeedback.collectAsStateWithLifecycle()
    val toolBadges by toolsVm.unlockedBadges.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDashboardAddQuest by remember { mutableStateOf(false) }

    LaunchedEffect(mainStatus) {
        mainStatus?.let {
            snackbarHostState.showSnackbar(it)
            mainVm.clearStatusMessage()
        }
    }

    LaunchedEffect(toolFeedback) {
        toolFeedback?.let {
            snackbarHostState.showSnackbar(it)
            toolsVm.clearFeedback()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val topNavItems = listOf(
        TopNavItem("Today", DashboardRoute, Icons.Filled.Home, Icons.Outlined.Home, "nav_today"),
        TopNavItem("Quests", QuestsRoute, Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle, "nav_quests"),
        TopNavItem("66-Day", TrackerRoute, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_tracker"),
        TopNavItem("Tools", ToolsRoute, Icons.Filled.Construction, Icons.Outlined.Construction, "nav_tools"),
        TopNavItem("Wisdom", CardsRoute, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_wisdom")
    )

    val isMainTab = currentDest?.let { dest ->
        dest.hasRoute(DashboardRoute::class) ||
            dest.hasRoute(QuestsRoute::class) ||
            dest.hasRoute(TrackerRoute::class) ||
            dest.hasRoute(ToolsRoute::class) ||
            dest.hasRoute(CardsRoute::class)
    } ?: false

    if (!uiState.prefs.onboardingCompleted) {
        OnboardingScreen(
            onCompleteOnboarding = { answers, quests, hardMode, penaltyType, xpPenalty ->
                mainVm.completeOnboarding(answers, quests, hardMode, penaltyType, xpPenalty)
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp && isMainTab

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isMainTab && !useNavRail) {
                    NavigationBar {
                        topNavItems.forEach { item ->
                            val selected = currentDest?.hasRoute(item.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        topNavItems.forEach { item ->
                            val selected = currentDest?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = DashboardRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<OnboardingRoute> {
                        OnboardingScreen(
                            onCompleteOnboarding = { answers, quests, hardMode, penaltyType, xpPenalty ->
                                mainVm.completeOnboarding(answers, quests, hardMode, penaltyType, xpPenalty)
                            }
                        )
                    }

                    composable<DashboardRoute> {
                        DashboardScreen(
                            uiState = uiState,
                            todayFocusMinutes = toolsState.todayFocusMinutes,
                            todayHydrationMl = toolsState.totalHydrationMlToday,
                            onToggleQuest = mainVm::toggleQuest,
                            onOpenSettings = { navController.navigate(SettingsRoute) },
                            onOpenAllQuests = { navController.navigate(QuestsRoute) },
                            onOpenTracker = { navController.navigate(TrackerRoute) },
                            onOpenTool = { toolId -> navController.navigate(ToolDetailRoute(toolId)) },
                            onOpenCards = { navController.navigate(CardsRoute) },
                            onAddQuestClick = { showDashboardAddQuest = true }
                        )
                    }

                    composable<QuestsRoute> {
                        QuestsScreen(
                            uiState = uiState,
                            onToggleQuestCompletion = mainVm::toggleQuest,
                            onAddQuest = mainVm::addQuest,
                            onUpdateQuest = mainVm::updateQuest,
                            onDeleteQuest = mainVm::deleteQuest
                        )
                    }

                    composable<TrackerRoute> {
                        ChallengeTrackerScreen(
                            uiState = uiState,
                            onRestartChallenge = mainVm::restartChallenge
                        )
                    }

                    composable<ToolsRoute> {
                        ToolsHubScreen(
                            toolsState = toolsState,
                            onOpenTool = { toolId -> navController.navigate(ToolDetailRoute(toolId)) }
                        )
                    }

                    composable<ToolDetailRoute> { entry ->
                        val route = entry.toRoute<ToolDetailRoute>()
                        val toolTitle = when (route.toolId) {
                            MiniToolIds.FOCUS -> "Focus Timer"
                            MiniToolIds.MEDITATION -> "Meditation Guide"
                            MiniToolIds.CALORIES -> "Calorie Tracker"
                            MiniToolIds.BOOKS -> "Book Summaries"
                            MiniToolIds.SCREEN_TIME -> "Screen-Time Tracker"
                            MiniToolIds.DOPAMINE_DETOX -> "Dopamine Detox"
                            MiniToolIds.SLEEP -> "Sleep & Energy"
                            MiniToolIds.HYDRATION_JOURNAL -> "Hydration & Journal"
                            else -> "Tool"
                        }
                        Scaffold(
                            topBar = {
                                TopAppBar(
                                    title = { Text(toolTitle) },
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { navController.popBackStack() },
                                            modifier = Modifier.testTag("tool_back_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to tools")
                                        }
                                    }
                                )
                            }
                        ) { toolPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(toolPadding)
                            ) {
                                when (route.toolId) {
                                    MiniToolIds.FOCUS -> FocusTimerToolScreen(
                                        timerState = focusTimer,
                                        toolsState = toolsState,
                                        onSelectMode = toolsVm::selectFocusMode,
                                        onToggleTimer = toolsVm::toggleFocusTimer,
                                        onResetTimer = toolsVm::resetFocusTimer,
                                        onFinishAndLog = toolsVm::finishFocusEarlyAndLog
                                    )
                                    MiniToolIds.MEDITATION -> MeditationToolScreen(
                                        meditationState = meditationTimer,
                                        toolsState = toolsState,
                                        onSelectTechnique = toolsVm::selectMeditationTechnique,
                                        onSelectMinutes = toolsVm::selectMeditationMinutes,
                                        onToggleTimer = toolsVm::toggleMeditationTimer,
                                        onResetTimer = toolsVm::resetMeditationTimer,
                                        onCompleteSession = toolsVm::finishMeditationAndLog
                                    )
                                    MiniToolIds.CALORIES -> CalorieTrackerToolScreen(
                                        toolsState = toolsState,
                                        onAddMeal = toolsVm::addCalorieEntry,
                                        onDeleteMeal = toolsVm::deleteCalorieEntry
                                    )
                                    MiniToolIds.BOOKS -> BookSummariesToolScreen(
                                        toolsState = toolsState,
                                        onToggleBookmark = toolsVm::toggleBookBookmark,
                                        onToggleCompleted = toolsVm::toggleBookCompleted
                                    )
                                    MiniToolIds.SCREEN_TIME -> ScreenTimeToolScreen(
                                        toolsState = toolsState,
                                        onRefreshUsage = toolsVm::refreshScreenTimeStats,
                                        onSaveManualMinutes = toolsVm::saveManualScreenTime
                                    )
                                    MiniToolIds.DOPAMINE_DETOX -> DopamineDetoxToolScreen(
                                        toolsState = toolsState,
                                        onLogTrigger = toolsVm::logDopamineTrigger,
                                        onDeleteTrigger = toolsVm::deleteDopamineTrigger,
                                        onResetCleanTimer = toolsVm::resetDetoxTimer
                                    )
                                    MiniToolIds.SLEEP -> SleepLoggerToolScreen(
                                        toolsState = toolsState,
                                        onSaveSleep = toolsVm::saveSleepLog
                                    )
                                    MiniToolIds.HYDRATION_JOURNAL -> HydrationJournalToolScreen(
                                        toolsState = toolsState,
                                        onAddWater = toolsVm::addHydration,
                                        onDeleteWater = toolsVm::deleteHydration,
                                        onSaveJournal = toolsVm::saveJournalEntry
                                    )
                                }
                            }
                        }
                    }

                    composable<CardsRoute> {
                        MotivationCardsScreen(
                            uiState = uiState,
                            onToggleFavorite = mainVm::toggleCardFavorite
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onThemeChange = mainVm::setThemeMode,
                            onHardModeUpdate = mainVm::updateHardMode,
                            onGoalsUpdate = mainVm::updateGoals,
                            onRemindersUpdate = mainVm::updateReminders,
                            onExportBackup = mainVm::exportBackup,
                            onImportBackup = mainVm::importBackup,
                            onRestartChallenge = mainVm::restartChallenge,
                            onResetAll = mainVm::resetAllProgress
                        )
                    }
                }
            }
        }
    }

    if (showDashboardAddQuest) {
        QuestEditorBottomSheet(
            initialQuest = null,
            onDismiss = { showDashboardAddQuest = false },
            onSave = { title, desc, cat, xp ->
                mainVm.addQuest(title, desc, cat, xp)
                showDashboardAddQuest = false
            }
        )
    }

    rewardCelebration?.let { celebration ->
        RewardCelebrationDialog(
            celebration = celebration,
            onDismiss = mainVm::dismissRewardCelebration
        )
    }

    if (toolBadges.isNotEmpty()) {
        RewardCelebrationDialog(
            celebration = RewardCelebration(
                xpGained = toolBadges.sumOf { it.xpBonus },
                newLevel = null,
                unlockedBadges = toolBadges
            ),
            onDismiss = toolsVm::clearBadges
        )
    }

    hardModeAlert?.let { message ->
        HardModeAlertDialog(
            message = message,
            onDismiss = mainVm::dismissHardModeAlert
        )
    }
}
