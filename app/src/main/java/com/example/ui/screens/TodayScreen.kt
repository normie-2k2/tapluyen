package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private val WEEK_SHORT_LABELS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

@Composable
fun TodayScreen(
    dashboard: DashboardState,
    onStartAllToday: () -> Unit,
    onStartWorkout: (WorkoutItem) -> Unit,
    onRemoveFromToday: (WorkoutItem) -> Unit,
    onTogglePrivate: (WorkoutItem) -> Unit,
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
    val goalMinutes = dashboard.settings.dailyGoalMinutes.coerceAtLeast(1)
    val progressFraction = (dashboard.todayMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "goal_ring"
    )
    val goalMet = dashboard.todayMinutes >= goalMinutes
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val ringColor = if (goalMet) secondaryColor else primaryColor
    val trackColor = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh

    val plannedMinutes = remember(dashboard.todayWorkouts) {
        dashboard.todayWorkouts.sumOf { it.durationMinutes }
    }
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

        // Dramatic Hero Goal Card
        item(key = "goal_card") {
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
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "${dashboard.todayMinutes}",
                                        style = MetricMonoTextStyle.copy(
                                            fontSize = MaterialTheme.typography.displaySmall.fontSize * 1.18f,
                                            lineHeight = MaterialTheme.typography.displaySmall.lineHeight * 1.1f
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = " / ${goalMinutes}p",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 7.dp)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CompactMetricChip(
                                        icon = Icons.Filled.LocalFireDepartment,
                                        value = "${dashboard.todayCalories}",
                                        tint = primaryColor
                                    )
                                    CompactMetricChip(
                                        icon = Icons.Outlined.Timer,
                                        value = "${plannedMinutes}p",
                                        tint = if (goalMet) secondaryColor else MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier.size(106.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 10.dp.toPx()
                                    val inset = strokeWidth / 2f + 4.dp.toPx()
                                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                    val topLeft = Offset(inset, inset)

                                    if (animatedProgress > 0.02f) {
                                        drawArc(
                                            color = ringColor.copy(alpha = if (isDark) 0.22f else 0.14f),
                                            startAngle = -90f,
                                            sweepAngle = 360f * animatedProgress,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            colors = if (goalMet) {
                                                listOf(secondaryColor, secondaryColor.copy(alpha = 0.7f), secondaryColor)
                                            } else {
                                                listOf(primaryColor, OrangeGlowBright, OrangeGlowDeep, primaryColor)
                                            }
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (goalMet) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = secondaryColor,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${(animatedProgress * 100).toInt()}%",
                                            style = MetricMonoTextStyle.copy(
                                                fontSize = MaterialTheme.typography.titleLarge.fontSize
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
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

        // Compact Weekly Rhythm Strip
        item(key = "week_strip") {
            WeeklyRhythmStrip(
                minutesByDate = dashboard.minutesByDate,
                dailyGoalMinutes = goalMinutes
            )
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
                    onPlay = { onStartWorkout(item) },
                    onRemove = { onRemoveFromToday(item) }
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
private fun WeeklyRhythmStrip(
    minutesByDate: Map<String, Int>,
    dailyGoalMinutes: Int
) {
    val weekDays = remember {
        val cal = Calendar.getInstance()
        val todayKey = String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val diffToMon = (dow + 5) % 7
        cal.add(Calendar.DAY_OF_YEAR, -diffToMon)

        (0..6).map { idx ->
            val key = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            val result = Triple(WEEK_SHORT_LABELS[idx], key, key == todayKey)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            result
        }
    }

    val safeGoal = dailyGoalMinutes.coerceAtLeast(1)
    val dayMinutes = weekDays.map { (_, key, _) -> minutesByDate[key] ?: 0 }
    val weeklyTotal = dayMinutes.sum()
    val activeDays = dayMinutes.count { it > 0 }
    val maxScale = maxOf(safeGoal, dayMinutes.maxOrNull() ?: 0, 10)
    val goalLineRatio = (safeGoal.toFloat() / maxScale.toFloat()).coerceIn(0.15f, 1f)
    val barMaxHeight = 108.dp
    val primaryColor = MaterialTheme.colorScheme.primary
    val goalLineColor = primaryColor.copy(alpha = 0.32f)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_weekly_chart")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact icon-first header: weekly total minutes + active days + goal mark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactMetricChip(
                        icon = Icons.Outlined.Timer,
                        value = "${weeklyTotal}p",
                        tint = primaryColor
                    )
                    Text(
                        text = "$activeDays/7",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "${safeGoal}p",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = primaryColor.copy(alpha = 0.85f)
                )
            }

            // Elongated 7-day duration bars with goal dashed line locked to bar track height
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Duration labels row
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekDays.forEachIndexed { idx, (_, _, isToday) ->
                        val mins = dayMinutes[idx]
                        val metGoal = mins >= safeGoal
                        Text(
                            text = if (mins > 0) "${mins}p" else "0p",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (mins > 0 || isToday) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = when {
                                metGoal -> primaryColor
                                mins > 0 -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Exact-height bar layer with dashed goal guide line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barMaxHeight)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y = size.height * (1f - goalLineRatio)
                        drawLine(
                            color = goalLineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weekDays.forEachIndexed { idx, (_, _, isToday) ->
                            val mins = dayMinutes[idx]
                            val heightFraction = if (mins > 0) {
                                (mins.toFloat() / maxScale.toFloat()).coerceIn(0.14f, 1f)
                            } else {
                                0f
                            }
                            val metGoal = mins >= safeGoal

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(barMaxHeight)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                        .then(
                                            if (isToday) Modifier.border(
                                                1.dp,
                                                primaryColor.copy(alpha = 0.75f),
                                                RoundedCornerShape(10.dp)
                                            ) else Modifier
                                        ),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (heightFraction > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(barMaxHeight * heightFraction)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = if (metGoal) {
                                                            listOf(OrangeGlowBright, primaryColor, OrangeGlowDeep)
                                                        } else {
                                                            listOf(
                                                                primaryColor.copy(alpha = 0.9f),
                                                                primaryColor.copy(alpha = 0.58f)
                                                            )
                                                        }
                                                    )
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Weekday labels row
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekDays.forEach { (label, _, isToday) ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isToday) primaryColor
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayWorkoutRow(
    item: WorkoutItem,
    onOpenSummary: () -> Unit,
    onPlay: () -> Unit,
    onRemove: () -> Unit
) {
    val accent = workoutCategoryAccent(item.category)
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
                .padding(start = 12.dp, top = 11.dp, bottom = 11.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.75f))
            )

            WorkoutThumbnail(
                imagePath = item.imagePath,
                category = item.category,
                contentDescription = item.title,
                size = 50.dp,
                cornerRadius = 15.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactMetricChip(
                        icon = Icons.Outlined.Timer,
                        value = "${item.durationMinutes}p",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${formatRepsDistribution(item.totalReps, item.sets)} · ${item.restSeconds}s",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onPlay,
                    modifier = Modifier.testTag("play_today_${item.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.today_start),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_today_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.common_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
