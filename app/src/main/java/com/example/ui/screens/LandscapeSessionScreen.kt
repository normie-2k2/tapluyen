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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.ActiveSessionState
import com.example.ui.SessionExercise
import com.example.ui.components.WorkoutThumbnail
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
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSelectExercise: (Int) -> Unit,
    onToggleChecked: (Int) -> Unit,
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

    val phaseTargetColor = if (session.isRestPhase) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val phaseColor by animateColorAsState(
        targetValue = phaseTargetColor,
        animationSpec = tween(durationMillis = 300),
        label = "phase_color"
    )
    val trackColor = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerHigh
    val tickColor = if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.14f)

    val currentExercise = session.items.getOrNull(session.currentIndex)
    val completedCount = remember(session.items) { session.items.count { it.completed } }
    val overallProgress = remember(completedCount, session.items.size) {
        if (session.items.isEmpty()) 0f else completedCount.toFloat() / session.items.size.toFloat()
    }
    val animatedOverall by animateFloatAsState(
        targetValue = overallProgress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "overall_bar"
    )

    val sweepTarget = (session.remainingSeconds.toFloat() / session.phaseTotalSeconds.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = sweepTarget,
        animationSpec = tween(durationMillis = 260),
        label = "landscape_timer"
    )
    val formattedTime = remember(session.remainingSeconds) {
        String.format(Locale.US, "%02d:%02d", session.remainingSeconds / 60, session.remainingSeconds % 60)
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
                        radius = 850f
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                // Sleek top progress ribbon spanning full width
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

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT COLUMN — Precision Countdown Clock & Icon Controls
                    Column(
                        modifier = Modifier
                            .weight(1.02f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top bar: exit, phase pill with live dot, finish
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

                            Surface(
                                color = if (session.isRestPhase) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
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
                                        text = if (session.isRestPhase) {
                                            stringResource(R.string.session_rest)
                                        } else {
                                            stringResource(R.string.session_work)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = phaseColor
                                    )
                                    Text(
                                        text = "${session.currentIndex + 1}/${session.items.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = phaseColor.copy(alpha = 0.8f)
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

                        // Giant Precision Dual-Ring Countdown Clock with Tick Bezel
                        Box(
                            modifier = Modifier.size(214.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 13.dp.toPx()
                                val inset = stroke / 2f + 12.dp.toPx()
                                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                                val topLeft = Offset(inset, inset)
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val tickOuter = size.minDimension / 2f - 1.dp.toPx()
                                val tickInnerMajor = tickOuter - 7.dp.toPx()
                                val tickInnerMinor = tickOuter - 4.dp.toPx()

                                // Precision bezel ticks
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
                                        color = if (isMajor) phaseColor.copy(alpha = 0.5f) else tickColor,
                                        start = start,
                                        end = end,
                                        strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }

                                // Soft outer glow ring
                                if (animatedSweep > 0.01f) {
                                    drawArc(
                                        color = phaseColor.copy(alpha = if (isDark) 0.24f else 0.14f),
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedSweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke + 10.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }

                                // Base track
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )

                                // Active sweep
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colors = if (session.isRestPhase) {
                                            listOf(phaseColor, phaseColor.copy(alpha = 0.72f), phaseColor)
                                        } else {
                                            listOf(phaseColor, OrangeGlowBright, OrangeGlowDeep, phaseColor)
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
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = formattedTime,
                                    style = TimerDisplayTextStyle.copy(
                                        fontSize = 46.sp,
                                        lineHeight = 50.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.testTag("landscape_timer_text")
                                )
                                Text(
                                    text = currentExercise?.title.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }

                        // Transport Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(22.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPrev,
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("session_prev_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, subtleCardBorderColor(), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.SkipPrevious,
                                        contentDescription = "Trước",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .shadow(
                                        elevation = if (isDark) 14.dp else 6.dp,
                                        shape = CircleShape,
                                        ambientColor = phaseColor,
                                        spotColor = phaseColor
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = if (session.isRestPhase) {
                                                listOf(phaseColor, phaseColor.copy(alpha = 0.8f))
                                            } else {
                                                listOf(OrangeGlowBright, phaseColor, OrangeGlowDeep)
                                            }
                                        )
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onTogglePlay()
                                    }
                                    .testTag("session_play_pause_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (session.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (session.isRunning) "Tạm dừng" else "Chạy",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            IconButton(
                                onClick = onNext,
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("session_next_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, subtleCardBorderColor(), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.SkipNext,
                                        contentDescription = "Tiếp",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // RIGHT COLUMN — Checkable Exercise Queue
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.94f else 1f),
                        border = BorderStroke(1.dp, subtleCardBorderColor()),
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = if (isDark) 6.dp else 2.dp
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = session.sessionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = if (completedCount == session.items.size && session.items.isNotEmpty()) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "$completedCount/${session.items.size}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = if (completedCount == session.items.size && session.items.isNotEmpty()) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(session.items, key = { _, ex -> ex.id }) { idx, ex ->
                                    SessionChecklistRow(
                                        index = idx + 1,
                                        exercise = ex,
                                        isActive = idx == session.currentIndex,
                                        phaseColor = phaseColor,
                                        onSelect = { onSelectExercise(idx) },
                                        onToggleCheck = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onToggleChecked(idx)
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

@Composable
private fun SessionChecklistRow(
    index: Int,
    exercise: SessionExercise,
    isActive: Boolean,
    phaseColor: Color,
    onSelect: () -> Unit,
    onToggleCheck: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isActive -> phaseColor
            exercise.completed -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
            else -> subtleCardBorderColor()
        },
        animationSpec = tween(220),
        label = "row_border"
    )
    val container by animateColorAsState(
        targetValue = when {
            isActive -> phaseColor.copy(alpha = 0.14f)
            exercise.completed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(220),
        label = "row_bg"
    )

    Surface(
        color = container,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("session_exercise_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isActive) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(30.dp)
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

            WorkoutThumbnail(
                imagePath = exercise.imagePath,
                category = exercise.category,
                contentDescription = exercise.title,
                size = 38.dp,
                cornerRadius = 11.dp
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (exercise.completed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (exercise.completed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${exercise.sets}×${exercise.workSeconds}s",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isActive) phaseColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Checkbox(
                checked = exercise.completed,
                onCheckedChange = { onToggleCheck() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.secondary,
                    checkmarkColor = MaterialTheme.colorScheme.onSecondary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("session_check_${exercise.id}")
            )
        }
    }
}
