package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FitnessRepository
import com.example.data.local.NhipTapDatabase
import com.example.data.local.UserSettingsStore
import com.example.reminder.WorkoutReminderScheduler
import com.example.ui.FitnessViewModel
import com.example.ui.components.subtleCardBorderColor
import com.example.ui.screens.LandscapeSessionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.NhipTapTheme
import kotlinx.coroutines.launch

private enum class MainTab(
    val contentDescRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    TODAY(R.string.nav_today, Icons.Filled.Bolt, Icons.Outlined.Bolt, "nav_today"),
    PROGRESS(R.string.nav_progress, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_progress"),
    WORKOUTS(R.string.nav_workouts, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_workouts"),
    SETTINGS(R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WorkoutReminderScheduler.createNotificationChannel(this)
        setContent {
            NhipTapRoot()
        }
    }
}

@Composable
private fun NhipTapRoot() {
    val viewModel: FitnessViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = NhipTapDatabase.getInstance(app)
                val settingsStore = UserSettingsStore(app)
                FitnessViewModel(
                    repository = FitnessRepository(
                        dao = db.fitnessDao(),
                        settingsStore = settingsStore
                    )
                )
            }
        }
    )

    val dashboard by viewModel.dashboard.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.TODAY) }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    NhipTapTheme(darkTheme = dashboard.settings.isDarkTheme) {
        val session = activeSession
        if (session != null) {
            LandscapeSessionScreen(
                session = session,
                onTogglePlay = viewModel::toggleSessionPlayPause,
                onPrev = viewModel::stepPreviousExercise,
                onNext = viewModel::stepNextExercise,
                onSelectExercise = viewModel::selectSessionExercise,
                onToggleChecked = viewModel::toggleSessionExerciseCompleted,
                onFinishSave = viewModel::finishAndSaveSession,
                onDiscard = viewModel::discardSession
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            FloatingIconBottomBar(
                                currentTab = currentTab,
                                onSelectTab = { currentTab = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                                MainTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        alwaysShowLabel = false,
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.contentDescRes),
                                                modifier = Modifier.size(25.dp)
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 680.dp)
                                    .fillMaxSize()
                            ) {
                                AnimatedContent(
                                    targetState = currentTab,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "tab_content"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.TODAY -> TodayScreen(
                                            dashboard = dashboard,
                                            onStartAllToday = viewModel::startTodayCombinedSession,
                                            onStartWorkout = viewModel::startWorkoutPlan,
                                            onRemoveFromToday = viewModel::toggleTodayPlan,
                                            onTogglePrivate = viewModel::togglePrivateLibrary,
                                            onSaveWorkout = { existing, title, cat, mins, ex, sets, workS, restS, muscles, imgPath, addToday ->
                                                viewModel.createOrUpdateWorkout(
                                                    existing = existing,
                                                    title = title,
                                                    category = cat,
                                                    durationMinutes = mins,
                                                    exercises = ex,
                                                    sets = sets,
                                                    workSeconds = workS,
                                                    restSeconds = restS,
                                                    muscleGroups = muscles,
                                                    imagePath = imgPath,
                                                    addToToday = addToday
                                                )
                                            },
                                            onGoToWorkouts = { currentTab = MainTab.WORKOUTS }
                                        )

                                        MainTab.PROGRESS -> ProgressScreen(
                                            dashboard = dashboard,
                                            onDeleteLog = viewModel::deleteWorkoutLog
                                        )

                                        MainTab.WORKOUTS -> WorkoutsScreen(
                                            dashboard = dashboard,
                                            onTogglePrivate = viewModel::togglePrivateLibrary,
                                            onToggleToday = viewModel::toggleTodayPlan,
                                            onStartWorkout = viewModel::startWorkoutPlan,
                                            onDeleteCustom = viewModel::deleteCustomWorkout,
                                            onSaveWorkout = { existing, title, cat, mins, ex, sets, workS, restS, muscles, imgPath, addToday ->
                                                viewModel.createOrUpdateWorkout(
                                                    existing = existing,
                                                    title = title,
                                                    category = cat,
                                                    durationMinutes = mins,
                                                    exercises = ex,
                                                    sets = sets,
                                                    workSeconds = workS,
                                                    restSeconds = restS,
                                                    muscleGroups = muscles,
                                                    imagePath = imgPath,
                                                    addToToday = addToday
                                                )
                                            }
                                        )

                                        MainTab.SETTINGS -> SettingsScreen(
                                            settings = dashboard.settings,
                                            onSetDarkTheme = viewModel::setDarkTheme,
                                            onUpdateDailyGoal = viewModel::updateDailyGoal,
                                            onUpdateWorkSeconds = viewModel::updateDefaultWorkSeconds,
                                            onUpdateRestSeconds = viewModel::updateDefaultRestSeconds,
                                            onSetSoundEnabled = viewModel::setSoundEnabled,
                                            onUpdateReminder = viewModel::updateReminder,
                                            onUpdateApkUrl = viewModel::updateApkDownloadUrl,
                                            onAddMuscleGroup = viewModel::addCustomMuscleGroup,
                                            onRemoveMuscleGroup = viewModel::removeCustomMuscleGroup,
                                            onShowToast = { msg ->
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingIconBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, subtleCardBorderColor()),
            shadowElevation = 10.dp,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (selected) 56.dp else 0.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                        label = "nav_pill"
                    )
                    val dotSize by animateDpAsState(
                        targetValue = if (selected) 4.dp else 0.dp,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
                        label = "nav_dot"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag(tab.tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.Transparent
                                )
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = stringResource(tab.contentDescRes),
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(dotSize)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }
    }
}
