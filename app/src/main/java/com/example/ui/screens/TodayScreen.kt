package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorkoutCategory
import com.example.data.WorkoutItem
import com.example.data.formatRepsDistribution
import com.example.ui.DashboardState
import com.example.ui.components.CompactMetricChip
import com.example.ui.components.WorkoutEditorSheet
import com.example.ui.components.WorkoutSummarySheet
import com.example.ui.components.WorkoutThumbnail
import com.example.ui.components.subtleCardBorderColor
import com.example.ui.components.workoutCategoryAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricMonoTextStyle
import com.example.ui.theme.OrangeBorderSubtleDark
import com.example.ui.theme.OrangeBorderSubtleLight
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TodayScreen(
    dashboard: DashboardState,
    onStartAllToday: () -> Unit,
    onStartWorkout: (WorkoutItem) -> Unit,
    onRemoveFromToday: (WorkoutItem) -> Unit,
    onTogglePrivate: (WorkoutItem) -> Unit,
    onAdjustTotalReps: (WorkoutItem, Int) -> Unit,
    onSaveWorkout: (
        existing: WorkoutItem?,
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        exercises: List<String>,
        sets: Int,
        totalReps: Int,
        workSeconds: Int,
        restSeconds: Int,
        betweenWorkoutRestSeconds: Int,
        muscleGroups: List<String>,
        imagePath: String?,
        addToToday: Boolean
    ) -> Unit,
    onGoToWorkouts: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val todayDateBadge = remember {
        SimpleDateFormat("dd/MM", Locale.US).format(Calendar.getInstance().time)
    }

    var summaryWorkoutId by remember { mutableStateOf<Long?>(null) }
    var editingWorkout by remember { mutableStateOf<WorkoutItem?>(null) }
    val summaryWorkout = remember(summaryWorkoutId, dashboard.allWorkouts) {
        summaryWorkoutId?.let { id -> dashboard.allWorkouts.firstOrNull { it.id == id } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Branded Minimal Header
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(
                                elevation = if (isDark) 10.dp else 4.dp,
                                shape = RoundedCornerShape(13.dp),
                                ambientColor = primaryColor,
                                spotColor = primaryColor
                            )
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(OrangeGlowBright, primaryColor, OrangeGlowDeep)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.today_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = todayDateBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("today_streak_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Chuỗi",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${dashboard.currentStreak}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Today Recorded Duration Hero Card (no daily time goal)
        item(key = "today_duration_card") {
            val heroBorder = if (isDark) OrangeBorderSubtleDark else OrangeBorderSubtleLight
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, heroBorder),
                shadowElevation = if (isDark) 8.dp else 4.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(R.drawable.img_workout_hero_1798185395977),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(if (isDark) 0.42f else 0.14f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = if (isDark) {
                                        listOf(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                            Color(0xFF231105).copy(alpha = 0.65f)
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.94f),
                                            Color.White.copy(alpha = 0.86f),
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        )
                                    }
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Thời gian tập hôm nay",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "${dashboard.todayMinutes}",
                                        style = MetricMonoTextStyle.copy(
                                            fontSize = MaterialTheme.typography.displaySmall.fontSize * 1.24f,
                                            lineHeight = MaterialTheme.typography.displaySmall.lineHeight * 1.1f
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = " phút",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 7.dp)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CompactMetricChip(
                                        icon = Icons.Filled.CheckCircle,
                                        value = "${dashboard.todaySessionsCount} buổi",
                                        tint = secondaryColor
                                    )
                                    CompactMetricChip(
                                        icon = Icons.Filled.LocalFireDepartment,
                                        value = "${dashboard.todayCalories}",
                                        tint = primaryColor
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                                    .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(
                                    elevation = if (isDark) 12.dp else 5.dp,
                                    shape = RoundedCornerShape(18.dp),
                                    ambientColor = primaryColor,
                                    spotColor = primaryColor
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(OrangeGlowBright, primaryColor, OrangeGlowDeep)
                                    )
                                )
                                .clickable(onClick = onStartAllToday)
                                .testTag("start_today_session_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = stringResource(R.string.today_start),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Header
        item(key = "list_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.nav_workouts),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${dashboard.todayWorkouts.size}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onGoToWorkouts,
                    modifier = Modifier.testTag("add_today_workout_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(1.dp, subtleCardBorderColor(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.workouts_title),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (dashboard.todayWorkouts.isEmpty()) {
            item(key = "empty_today") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onGoToWorkouts),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, subtleCardBorderColor()),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.today_empty_list),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(dashboard.todayWorkouts, key = { it.id }) { item ->
                TodayWorkoutRow(
                    item = item,
                    onOpenSummary = { summaryWorkoutId = item.id },
                    onDecrementReps = { onAdjustTotalReps(item, -1) },
                    onIncrementReps = { onAdjustTotalReps(item, 1) }
                )
            }
        }

        item(key = "spacer") {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (summaryWorkout != null) {
        WorkoutSummarySheet(
            workout = summaryWorkout,
            onDismiss = { summaryWorkoutId = null },
            onStart = {
                summaryWorkoutId = null
                onStartWorkout(summaryWorkout)
            },
            onEdit = {
                editingWorkout = summaryWorkout
                summaryWorkoutId = null
            },
            onToggleToday = { onRemoveFromToday(summaryWorkout) },
            onTogglePrivate = { onTogglePrivate(summaryWorkout) }
        )
    }

    val editTarget = editingWorkout
    if (editTarget != null) {
        WorkoutEditorSheet(
            existing = editTarget,
            allMuscleGroups = dashboard.settings.allMuscleGroups,
            defaultWorkSeconds = dashboard.settings.defaultWorkSeconds,
            defaultRestSeconds = dashboard.settings.defaultRestSeconds,
            defaultBetweenWorkoutRestSeconds = dashboard.settings.defaultBetweenWorkoutRestSeconds,
            onDismiss = { editingWorkout = null },
            onSave = { existing, title, cat, mins, ex, sets, totalReps, workS, restS, betweenRestS, muscles, imgPath, addToday ->
                onSaveWorkout(existing, title, cat, mins, ex, sets, totalReps, workS, restS, betweenRestS, muscles, imgPath, addToday)
                editingWorkout = null
            }
        )
    }
}

@Composable
private fun TodayWorkoutRow(
    item: WorkoutItem,
    onOpenSummary: () -> Unit,
    onDecrementReps: () -> Unit,
    onIncrementReps: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val perSetLabel = remember(item.totalReps, item.sets) {
        formatRepsDistribution(item.totalReps, item.sets)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenSummary)
            .testTag("today_workout_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            WorkoutThumbnail(
                imagePath = item.imagePath,
                category = item.category,
                contentDescription = item.title,
                size = 60.dp,
                cornerRadius = 16.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${item.totalReps}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = perSetLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(1.dp, subtleCardBorderColor(), RoundedCornerShape(12.dp))
                        .clickable(onClick = onDecrementReps)
                        .testTag("today_reps_minus_${item.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "-",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor.copy(alpha = 0.16f))
                        .border(1.dp, primaryColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onIncrementReps)
                        .testTag("today_reps_plus_${item.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "+",
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
