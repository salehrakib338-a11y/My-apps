package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.GamificationEngine
import com.example.ui.components.ActiveStopwatchBar
import com.example.ui.components.CelebrationToastPill
import com.example.ui.components.ChestRevealDialog
import com.example.ui.components.ConfettiOverlay
import com.example.ui.screens.PrayersAndStatsScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.RoutineScreen
import com.example.ui.state.StudyViewModel
import com.example.ui.theme.StudyRoutineTheme
import kotlinx.coroutines.delay

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    ROUTINE("রুটিন", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    PRAYERS("নামাজ ও অর্জন", Icons.Filled.Mosque, Icons.Outlined.Mosque),
    REWARDS("রিওয়ার্ড", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: StudyViewModel = viewModel()
            StudyRoutineApp(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyRoutineApp(viewModel: StudyViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val confettiNonce by viewModel.confettiBurstNonce.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.ROUTINE) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.celebrations.collect { banner ->
            toastMessage = banner.message
            delay(2300L)
            if (toastMessage == banner.message) {
                toastMessage = null
            }
        }
    }

    BackHandler(enabled = currentTab != AppTab.ROUTINE) {
        currentTab = AppTab.ROUTINE
    }

    StudyRoutineTheme(themeMode = state.meta.themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = when (currentTab) {
                                    AppTab.ROUTINE -> "📚 আমার স্টাডি রুটিন"
                                    AppTab.PRAYERS -> "🕌 নামাজ ও অগ্রগতি"
                                    AppTab.REWARDS -> "🛍️ রিওয়ার্ড দোকান"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.cycleThemeMode() },
                                modifier = Modifier.testTag("theme_toggle_button")
                            ) {
                                val (icon, desc) = when (state.meta.themeMode) {
                                    1 -> Icons.Filled.LightMode to "লাইট থিম"
                                    2 -> Icons.Filled.DarkMode to "ডার্ক থিম"
                                    else -> Icons.Filled.BrightnessAuto to "সিস্টেম থিম"
                                }
                                Icon(imageVector = icon, contentDescription = desc)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val badgeCount = if (tab == AppTab.REWARDS) state.stats.availableChests else 0
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            badgeCount = badgeCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val badgeCount = if (tab == AppTab.REWARDS) state.stats.availableChests else 0
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            badgeCount = badgeCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (state.isLoading) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {
                            when (currentTab) {
                                AppTab.ROUTINE -> RoutineScreen(
                                    state = state,
                                    onToggleWeekExpanded = viewModel::toggleWeekExpanded,
                                    onToggleWeekDone = viewModel::toggleWeekDone,
                                    onToggleTopicDone = viewModel::toggleTopicDone,
                                    onCycleTopicDifficulty = viewModel::cycleTopicDifficulty,
                                    onUpdateTopic = viewModel::updateTopicDetails,
                                    onDeleteTopic = viewModel::deleteTopic,
                                    onAddTopic = viewModel::addTopic,
                                    onUpdateSubject = viewModel::updateSubject,
                                    onDeleteSubject = viewModel::deleteSubject,
                                    onAddSubject = { weekId, name -> viewModel.addSubject(weekId, name, null) },
                                    onUpdateWeekTitle = viewModel::updateWeekTitle,
                                    onDeleteWeek = viewModel::deleteWeek,
                                    onAddWeek = viewModel::addWeek,
                                    onResetRoutine = viewModel::resetRoutineToDefault,
                                    onToggleStopwatch = viewModel::toggleStopwatch,
                                    onOpenYouTubeLink = viewModel::startStopwatchForYouTube,
                                    onTogglePrayer = viewModel::togglePrayer,
                                    onSetFilter = viewModel::setFilter,
                                    onSetStartDate = viewModel::setStartDate,
                                    onOpenMysteryBox = viewModel::openMysteryBox,
                                    onNavigateToRewards = { currentTab = AppTab.REWARDS }
                                )

                                AppTab.PRAYERS -> PrayersAndStatsScreen(
                                    state = state,
                                    onTogglePrayer = viewModel::togglePrayer
                                )

                                AppTab.REWARDS -> RewardsScreen(
                                    state = state,
                                    onOpenMysteryBox = viewModel::openMysteryBox,
                                    onClaimReward = viewModel::claimReward,
                                    onToggleEditMode = viewModel::toggleRewardEditMode,
                                    onDeleteReward = viewModel::deleteReward,
                                    onAddCustomReward = viewModel::addCustomReward
                                )
                            }
                        }

                        // Floating Active Stopwatch Mini-Bar
                        ActiveStopwatchBar(
                            active = state.activeStopwatch,
                            onPauseClick = viewModel::pauseActiveStopwatch,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            // Celebration Toast Pill near top safe area
            CelebrationToastPill(
                message = toastMessage,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 16.dp, end = 16.dp)
            )

            // Confetti Overlay
            ConfettiOverlay(burstNonce = confettiNonce)

            // Mystery Box / Reward Reveal Dialog
            state.chestReveal?.let { result ->
                ChestRevealDialog(
                    result = result,
                    onDismiss = viewModel::dismissChestReveal
                )
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(GamificationEngine.toBengaliDigits(badgeCount))
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
