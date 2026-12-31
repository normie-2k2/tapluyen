package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ActiveSessionState
import com.example.ui.SessionExercise
import com.example.ui.SessionPhase
import com.example.ui.components.subtleCardBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep
import com.example.ui.theme.TimerDisplayTextStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private tailrec fun Context?.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

@Composable
fun LandscapeSessionScreen(
    session: ActiveSessionState,
    onCompleteSet: () -> Unit,
    onSkipRest: () -> Unit,
    onAddRestSeconds: () -> Unit,
    onTapSet: (Int) -> Unit,
    onSelectExercise: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onFinishSave: () -> Unit,
    onDiscard: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Auto-rotate to landscape when active; restore on exit
    DisposableEffect(Unit) {
        val activity = context.findHostActivity()
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = prevOrientation
        }
    }

    BackHandler(onBack = onDiscard)

    val phaseTargetColor = when (session.phase) {
        SessionPhase.WORK -> MaterialTheme.colorScheme.primary
        SessionPhase.SET_REST -> MaterialTheme.colorScheme.secondary
        SessionPhase.WORKOUT_REST -> MaterialTheme.colorScheme.tertiary
        SessionPhase.COMPLETED -> MaterialTheme.colorScheme.secondary
    }
    val phaseContainerColor = when (session.phase) {
        SessionPhase.WORK -> MaterialTheme.colorScheme.primaryContainer
        SessionPhase.SET_REST -> MaterialTheme.colorScheme.secondaryContainer
        SessionPhase.WORKOUT_REST -> MaterialTheme.colorScheme.tertiaryContainer
        SessionPhase.COMPLETED -> MaterialTheme.colorScheme.secondaryContainer
    }
    val phaseColor by animateColorAsState(
        targetValue = phaseTargetColor,
        animationSpec = tween(durationMillis = 280),
        label = "phase_color"
    )

    val trackColor = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh
    val tickColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.14f)

    val currentExercise = session.items.getOrNull(session.currentIndex)
    val safeSetIdx = if (currentExercise != null) {
        session.currentSetIndex.coerceIn(0, (currentExercise.sets - 1).coerceAtLeast(0))
    } else 0
    val currentTargetReps = currentExercise?.setTargets?.getOrNull(safeSetIdx) ?: 0

    val overallProgress = remember(session.completedSetsTotal, session.totalSetsCount) {
        if (session.totalSetsCount <= 0) 0f
        else session.completedSetsTotal.toFloat() / session.totalSetsCount.toFloat()
    }
    val animatedOverall by animateFloatAsState(
        targetValue = overallProgress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "overall_bar"
    )

    val sweepTarget = when (session.phase) {
        SessionPhase.SET_REST, SessionPhase.WORKOUT_REST ->
            (session.remainingSeconds.toFloat() / session.phaseTotalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        SessionPhase.COMPLETED -> 1f
        SessionPhase.WORK -> {
            val setsTotal = (currentExercise?.sets ?: 1).coerceAtLeast(1)
            val doneSets = currentExercise?.completedSetCount ?: 0
            ((doneSets.toFloat() + 0.35f) / setsTotal.toFloat()).coerceIn(0.15f, 1f)
        }
    }
    val animatedSweep by animateFloatAsState(
        targetValue = sweepTarget,
        animationSpec = tween(durationMillis = 260),
        label = "landscape_timer_sweep"
    )

    val displaySeconds = when (session.phase) {
        SessionPhase.SET_REST, SessionPhase.WORKOUT_REST -> session.remainingSeconds
        SessionPhase.WORK -> session.setElapsedSeconds
        SessionPhase.COMPLETED -> session.totalElapsedSeconds
    }
    val formattedTime = remember(displaySeconds) {
        String.format(Locale.US, "%02d:%02d", displaySeconds / 60, displaySeconds % 60)
    }

    val setsListState = rememberLazyListState()
    val workoutsListState = rememberLazyListState()
    LaunchedEffect(session.currentIndex) {
        if (session.currentIndex in session.items.indices) {
            workoutsListState.animateScrollToItem(session.currentIndex)
        }
    }
    LaunchedEffect(session.currentIndex, safeSetIdx) {
        if (currentExercise != null && safeSetIdx in 0 until currentExercise.sets) {
            setsListState.animateScrollToItem(safeSetIdx)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            phaseColor.copy(alpha = if (isDark) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        radius = 900f
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                // Full-width top progress ribbon
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(trackColor)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedOverall.coerceIn(0f, 1f))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(OrangeGlowBright, phaseColor)
                                )
                            )
                    )
                }

                // Responsive split: Landscape 50/50 (Left: Sets 25% + Workouts 25% | Right: Clock 50%); narrow/portrait stacks Clock over Sets+Workouts
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val isCompactPortrait = maxWidth < 520.dp

                    val leftPanels: @Composable (Modifier) -> Unit = { containerMod ->
                        Row(
                            modifier = containerMod,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // FAR-LEFT 1/4: SETS COLUMN (Các hiệp)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("session_sets_column"),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.94f else 1f),
                                border = BorderStroke(1.dp, subtleCardBorderColor()),
                                shape = RoundedCornerShape(20.dp),
                                shadowElevation = if (isDark) 4.dp else 1.dp
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.session_sets_column),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    if (currentExercise != null) {
                                        Surface(
                                            color = phaseContainerColor,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "${currentExercise.completedSetCount}/${currentExercise.sets}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = phaseColor,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                if (currentExercise != null) {
                                    LazyColumn(
                                        state = setsListState,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        itemsIndexed(currentExercise.setTargets) { idx, targetReps ->
                                            val isDone = currentExercise.completedSets.getOrElse(idx) { false }
                                            val isActiveSet = idx == safeSetIdx && session.phase != SessionPhase.COMPLETED
                                            SetRowCard(
                                                setNumber = idx + 1,
                                                targetReps = targetReps,
                                                isDone = isDone,
                                                isActive = isActiveSet,
                                                isNextInRest = isActiveSet && session.isRestPhase,
                                                phaseColor = phaseColor,
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onTapSet(idx)
                                                }
                                            )
                                        }
                                    }

                                    // Compact rest indicators footer
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Hiệp ${currentExercise.setRestSeconds}s",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Bài ${currentExercise.betweenWorkoutRestSeconds}s",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.tertiary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // MID-LEFT 1/4: SEQUENTIAL WORKOUTS LIST (Danh sách lần lượt các bài tập)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("session_workouts_column"),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.94f else 1f),
                                border = BorderStroke(1.dp, subtleCardBorderColor()),
                                shape = RoundedCornerShape(20.dp),
                                shadowElevation = if (isDark) 4.dp else 1.dp
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    val doneWorkouts = remember(session.items) { session.items.count { it.completed } }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.session_workouts_column),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    Surface(
                                        color = if (doneWorkouts == session.items.size && session.items.isNotEmpty()) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer
                                        },
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "$doneWorkouts/${session.items.size}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (doneWorkouts == session.items.size && session.items.isNotEmpty()) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            },
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                LazyColumn(
                                    state = workoutsListState,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    itemsIndexed(session.items, key = { _, ex -> ex.id }) { idx, ex ->
                                        WorkoutQueueRowCard(
                                            index = idx + 1,
                                            exercise = ex,
                                            isActive = idx == session.currentIndex,
                                            phaseColor = phaseColor,
                                            onSelect = { onSelectExercise(idx) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    }

                    // RIGHT HALF (50%): PRECISION CLOCK + PRIMARY ACTION CONTROLS
                    val rightClockPane: @Composable (Modifier) -> Unit = { containerMod ->
                        Column(
                            modifier = containerMod,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top bar: Exit, Phase Pill, Finish/Save
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onDiscard,
                                    modifier = Modifier.testTag("session_exit_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, subtleCardBorderColor(), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = stringResource(R.string.session_exit),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                val phaseTitle = when (session.phase) {
                                    SessionPhase.WORK -> "${stringResource(R.string.session_work)} · H${safeSetIdx + 1}/${currentExercise?.sets ?: 1}"
                                    SessionPhase.SET_REST -> stringResource(R.string.session_rest_set)
                                    SessionPhase.WORKOUT_REST -> stringResource(R.string.session_rest_workout)
                                    SessionPhase.COMPLETED -> stringResource(R.string.session_completed)
                                }
                                Surface(
                                    color = phaseContainerColor,
                                    border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.48f)),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .padding(horizontal = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(phaseColor)
                                        )
                                        Text(
                                            text = phaseTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = phaseColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                FilledIconButton(
                                    onClick = onFinishSave,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ),
                                    modifier = Modifier.testTag("session_finish_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = stringResource(R.string.session_done),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }

                            // Responsive Dual-Ring Precision Clock
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                val dialSize = min(maxWidth, maxHeight).coerceIn(136.dp, 220.dp)
                                Box(
                                    modifier = Modifier.size(dialSize),
                                    contentAlignment = Alignment.Center
                                ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 11.dp.toPx()
                                    val inset = stroke / 2f + 10.dp.toPx()
                                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                    val topLeft = Offset(inset, inset)
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val tickOuter = size.minDimension / 2f - 1.dp.toPx()
                                    val tickInnerMajor = tickOuter - 6.dp.toPx()
                                    val tickInnerMinor = tickOuter - 3.5.dp.toPx()

                                    for (i in 0 until 24) {
                                        val angleRad = (i * 15.0 - 90.0) * PI / 180.0
                                        val isMajor = i % 6 == 0
                                        val rIn = if (isMajor) tickInnerMajor else tickInnerMinor
                                        val start = Offset(
                                            x = center.x + (rIn * cos(angleRad)).toFloat(),
                                            y = center.y + (rIn * sin(angleRad)).toFloat()
                                        )
                                        val end = Offset(
                                            x = center.x + (tickOuter * cos(angleRad)).toFloat(),
                                            y = center.y + (tickOuter * sin(angleRad)).toFloat()
                                        )
                                        drawLine(
                                            color = if (isMajor) phaseColor.copy(alpha = 0.52f) else tickColor,
                                            start = start,
                                            end = end,
                                            strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }

                                    if (animatedSweep > 0.01f) {
                                        drawArc(
                                            color = phaseColor.copy(alpha = if (isDark) 0.22f else 0.14f),
                                            startAngle = -90f,
                                            sweepAngle = 360f * animatedSweep,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = stroke + 8.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }

                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )

                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            colors = if (session.phase == SessionPhase.WORK) {
                                                listOf(phaseColor, OrangeGlowBright, OrangeGlowDeep, phaseColor)
                                            } else {
                                                listOf(phaseColor, phaseColor.copy(alpha = 0.72f), phaseColor)
                                            }
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedSweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                ) {
                                    val timerFontSize = when {
                                        dialSize < 158.dp -> 28.sp
                                        dialSize < 186.dp -> 34.sp
                                        else -> 42.sp
                                    }
                                    Text(
                                        text = formattedTime,
                                        style = TimerDisplayTextStyle.copy(
                                            fontSize = timerFontSize,
                                            lineHeight = timerFontSize * 1.1f
                                        ),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        modifier = Modifier.testTag("landscape_timer_text")
                                    )

                                    val badgeText = when (session.phase) {
                                        SessionPhase.WORK -> "$currentTargetReps lần"
                                        SessionPhase.SET_REST -> "Tiếp: H${safeSetIdx + 1} · $currentTargetReps"
                                        SessionPhase.WORKOUT_REST -> "Bài tiếp · H${safeSetIdx + 1} ($currentTargetReps)"
                                        SessionPhase.COMPLETED -> "${session.completedSetsTotal}/${session.totalSetsCount} hiệp"
                                    }
                                    Surface(
                                        color = phaseContainerColor,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = phaseColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = currentExercise?.title.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Bottom Action Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (session.phase) {
                                SessionPhase.WORK -> {
                                    IconButton(
                                        onClick = onPrev,
                                        modifier = Modifier.testTag("session_prev_button")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, subtleCardBorderColor(), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.SkipPrevious,
                                                contentDescription = "Bài trước",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Primary CTA: Complete Current Set -> Triggers Rest Automatically
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .shadow(
                                                elevation = if (isDark) 10.dp else 4.dp,
                                                shape = RoundedCornerShape(16.dp),
                                                ambientColor = phaseColor,
                                                spotColor = phaseColor
                                            )
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(OrangeGlowBright, phaseColor, OrangeGlowDeep)
                                                )
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onCompleteSet()
                                            }
                                            .testTag("session_complete_set_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.session_complete_set),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePlay()
                                        },
                                        modifier = Modifier.testTag("session_play_pause_button")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, subtleCardBorderColor(), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (session.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = if (session.isRunning) "Tạm dừng" else "Chạy",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = onNext,
                                        modifier = Modifier.testTag("session_next_button")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, subtleCardBorderColor(), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.SkipNext,
                                                contentDescription = "Bài tiếp",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                SessionPhase.SET_REST, SessionPhase.WORKOUT_REST -> {
                                    // +10s quick extend
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, subtleCardBorderColor()),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onAddRestSeconds()
                                            }
                                            .testTag("session_add_rest_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = null,
                                                tint = phaseColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "10s",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    // Skip Rest CTA
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(phaseColor)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSkipRest()
                                            }
                                            .testTag("session_skip_rest_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.FastForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.session_skip_rest),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePlay()
                                        },
                                        modifier = Modifier.testTag("session_play_pause_button")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(1.dp, subtleCardBorderColor(), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (session.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                contentDescription = if (session.isRunning) "Tạm dừng" else "Chạy",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                SessionPhase.COMPLETED -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.secondary)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onFinishSave()
                                            }
                                            .testTag("session_save_completed_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = "Lưu buổi tập",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                    if (isCompactPortrait) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rightClockPane(
                                Modifier
                                    .weight(1.05f)
                                    .fillMaxWidth()
                            )
                            leftPanels(
                                Modifier
                                    .weight(0.95f)
                                    .fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            leftPanels(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            rightClockPane(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetRowCard(
    setNumber: Int,
    targetReps: Int,
    isDone: Boolean,
    isActive: Boolean,
    isNextInRest: Boolean,
    phaseColor: Color,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> phaseColor
            isDone -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            else -> subtleCardBorderColor()
        },
        animationSpec = tween(200),
        label = "set_row_border"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isActive -> phaseColor.copy(alpha = 0.16f)
            isDone -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(200),
        label = "set_row_bg"
    )

    Surface(
        color = bgColor,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("session_set_row_$setNumber")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isActive) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(phaseColor)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hiệp $setNumber",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = when {
                        isDone -> MaterialTheme.colorScheme.onSurfaceVariant
                        isActive -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1
                )
                if (isNextInRest) {
                    Text(
                        text = "Sắp tập",
                        style = MaterialTheme.typography.labelSmall,
                        color = phaseColor,
                        maxLines = 1
                    )
                }
            }

            Surface(
                color = when {
                    isDone -> MaterialTheme.colorScheme.secondaryContainer
                    isActive -> phaseColor.copy(alpha = 0.22f)
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "$targetReps",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = when {
                        isDone -> MaterialTheme.colorScheme.secondary
                        isActive -> phaseColor
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            Icon(
                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (isDone) "Đã xong" else "Chưa xong",
                tint = when {
                    isDone -> MaterialTheme.colorScheme.secondary
                    isActive -> phaseColor
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun WorkoutQueueRowCard(
    index: Int,
    exercise: SessionExercise,
    isActive: Boolean,
    phaseColor: Color,
    onSelect: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> phaseColor
            exercise.completed -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            else -> subtleCardBorderColor()
        },
        animationSpec = tween(200),
        label = "wk_row_border"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isActive -> phaseColor.copy(alpha = 0.14f)
            exercise.completed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(200),
        label = "wk_row_bg"
    )

    Surface(
        color = bgColor,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag("session_exercise_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isActive) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(50))
                        .background(phaseColor)
                )
            } else {
                Text(
                    text = String.format(Locale.US, "%02d", index),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (exercise.completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (exercise.completed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "${exercise.completedSetCount}/${exercise.sets} · ${exercise.totalReps}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isActive) phaseColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            if (exercise.completed) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Hoàn thành",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
