package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
        val initialStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = initialStyle, navigationBarStyle = initialStyle)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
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

    val context = LocalContext.current
    val isDarkTheme = dashboard.settings.isDarkTheme

    LaunchedEffect(isDarkTheme) {
        val activity = context as? ComponentActivity ?: return@LaunchedEffect
        val style = if (isDarkTheme) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        }
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activity.window.isNavigationBarContrastEnforced = false
        }
    }

    NhipTapTheme(darkTheme = isDarkTheme) {
        val session = activeSession
        if (session != null) {
            LandscapeSessionScreen(
                session = session,
                onCompleteSet = viewModel::completeCurrentSet,
                onSkipRest = viewModel::skipRest,
                onAddRestSeconds = { viewModel.addRestSeconds(10) },
                onTapSet = viewModel::onTapSessionSet,
                onSelectExercise = viewModel::selectSessionExercise,
                onTogglePlay = viewModel::toggleSessionPlayPause,
                onPrev = viewModel::stepPreviousExercise,
                onNext = viewModel::stepNextExercise,
                onFinishSave = viewModel::finishAndSaveSession,
                onDiscard = viewModel::discardSession
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.statusBars,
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
                            DockedIconBottomBar(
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
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(140)) togetherWith fadeOut(animationSpec = tween(110))
                                    },
                                    label = "tab_content"
                                ) { tab ->
                                    when (tab) {
                                        MainTab.TODAY -> TodayScreen(
                                            dashboard = dashboard,
                                            onStartAllToday = viewModel::startTodayCombinedSession,
                                            onStartWorkout = viewModel::startWorkoutPlan,
                                            onRemoveFromToday = viewModel::toggleTodayPlan,
                                            onTogglePrivate = viewModel::togglePrivateLibrary,
                                            onAdjustTotalReps = viewModel::adjustWorkoutTotalReps,
                                            onSaveWorkout = { existing, title, cat, mins, ex, sets, totalReps, workS, restS, betweenRestS, muscles, imgPath, addToday ->
                                                viewModel.createOrUpdateWorkout(
                                                    existing = existing,
                                                    title = title,
                                                    category = cat,
                                                    durationMinutes = mins,
                                                    exercises = ex,
                                                    sets = sets,
                                                    totalReps = totalReps,
                                                    workSeconds = workS,
                                                    restSeconds = restS,
                                                    betweenWorkoutRestSeconds = betweenRestS,
                                                    muscleGroups = muscles,
                                                    imagePath = imgPath,
                                                    addToToday = addToday
                                                )
                                            },
                                            onGoToWorkouts = { currentTab = MainTab.WORKOUTS }
                                        )

                                        MainTab.PROGRESS -> ProgressScreen(
                                            dashboard = dashboard,
                                            onDeleteLog = viewModel::deleteWorkoutLog,
                                            onToggleWorkoutForDate = viewModel::toggleWorkoutForDate,
                                            onToggleSelectAllForDate = viewModel::setAllWorkoutsForDate,
                                            onStartDayWorkouts = viewModel::startWorkoutsForDate
                                        )

                                        MainTab.WORKOUTS -> WorkoutsScreen(
                                            dashboard = dashboard,
                                            onTogglePrivate = viewModel::togglePrivateLibrary,
                                            onToggleToday = viewModel::toggleTodayPlan,
                                            onStartWorkout = viewModel::startWorkoutPlan,
                                            onDeleteCustom = viewModel::deleteCustomWorkout,
                                            onImportPrivateJson = { rawJson ->
                                                viewModel.importPrivateWorkouts(context, rawJson)
                                            },
                                            onShowToast = { msg ->
                                                scope.launch { snackbarHostState.showSnackbar(msg) }
                                            },
                                            onSaveWorkout = { existing, title, cat, mins, ex, sets, totalReps, workS, restS, betweenRestS, muscles, imgPath, addToday ->
                                                viewModel.createOrUpdateWorkout(
                                                    existing = existing,
                                                    title = title,
                                                    category = cat,
                                                    durationMinutes = mins,
                                                    exercises = ex,
                                                    sets = sets,
                                                    totalReps = totalReps,
                                                    workSeconds = workS,
                                                    restSeconds = restS,
                                                    betweenWorkoutRestSeconds = betweenRestS,
                                                    muscleGroups = muscles,
                                                    imagePath = imgPath,
                                                    addToToday = addToday
                                                )
                                            }
                                        )

                                        MainTab.SETTINGS -> SettingsScreen(
                                            settings = dashboard.settings,
                                            onSetDarkTheme = viewModel::setDarkTheme,
                                            onUpdateBetweenWorkoutRestSeconds = viewModel::updateDefaultBetweenWorkoutRestSeconds,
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
private fun DockedIconBottomBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val barBg = MaterialTheme.colorScheme.surface
    val borderColor = subtleCardBorderColor()
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        color = barBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MainTab.entries.forEach { tab ->
                        key(tab) {
                            val selected = currentTab == tab
                            val interactionSource = remember { MutableInteractionSource() }
                            val pillColor by animateColorAsState(
                                targetValue = if (selected) primaryContainerColor else Color.Transparent,
                                animationSpec = tween(durationMillis = 160),
                                label = "nav_pill_color"
                            )
                            val iconTint by animateColorAsState(
                                targetValue = if (selected) primaryColor else inactiveColor,
                                animationSpec = tween(durationMillis = 160),
                                label = "nav_icon_tint"
                            )
                            val dotAlpha by animateFloatAsState(
                                targetValue = if (selected) 1f else 0f,
                                animationSpec = tween(durationMillis = 160),
                                label = "nav_dot_alpha"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        role = Role.Tab,
                                        interactionSource = interactionSource,
                                        indication = ripple(bounded = true, color = primaryColor),
                                        onClick = { if (!selected) onSelectTab(tab) }
                                    )
                                    .testTag(tab.tag),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(pillColor)
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.contentDescRes),
                                        tint = iconTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .graphicsLayer {
                                                alpha = dotAlpha
                                                scaleX = 0.5f + 0.5f * dotAlpha
                                                scaleY = 0.5f + 0.5f * dotAlpha
                                            }
                                            .clip(CircleShape)
                                            .background(primaryColor)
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
