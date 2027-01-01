package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.PrivateWorkoutExportSheet
import com.example.ui.components.WorkoutEditorSheet
import com.example.ui.components.WorkoutSummarySheet
import com.example.ui.components.WorkoutThumbnail
import com.example.ui.components.subtleCardBorderColor
import com.example.ui.components.workoutCategoryAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep

@Composable
fun WorkoutsScreen(
    dashboard: DashboardState,
    onTogglePrivate: (WorkoutItem) -> Unit,
    onToggleToday: (WorkoutItem) -> Unit,
    onStartWorkout: (WorkoutItem) -> Unit,
    onDeleteCustom: (Long) -> Unit,
    onImportPrivateJson: (String) -> Unit,
    onShowToast: (String) -> Unit,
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
    ) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    var selectedSegment by remember { mutableIntStateOf(0) }
    var selectedMuscleFilter by remember { mutableStateOf<String?>(null) }

    var summaryWorkoutId by remember { mutableStateOf<Long?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<WorkoutItem?>(null) }

    val baseList = if (selectedSegment == 0) {
        dashboard.privateWorkouts
    } else {
        dashboard.builtInWorkouts
    }
    val displayedList = remember(baseList, selectedMuscleFilter) {
        baseList.filter { item ->
            selectedMuscleFilter == null ||
                item.muscleGroups.any { it.equals(selectedMuscleFilter, ignoreCase = true) }
        }
    }

    val summaryWorkout = remember(summaryWorkoutId, dashboard.allWorkouts) {
        summaryWorkoutId?.let { id -> dashboard.allWorkouts.firstOrNull { it.id == id } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.workouts_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedSegment == 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, subtleCardBorderColor()),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showExportSheet = true }
                                    .testTag("workouts_export_private_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.IosShare,
                                        contentDescription = "Xuất bài tập riêng tư",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Xuất",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${displayedList.size}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Pill Segmented Switcher
            item(key = "segment") {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, subtleCardBorderColor()),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SegmentPillButton(
                            label = "${stringResource(R.string.workouts_private)} (${dashboard.privateWorkouts.size})",
                            selected = selectedSegment == 0,
                            onClick = { selectedSegment = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("workouts_tab_private")
                        )
                        SegmentPillButton(
                            label = "${stringResource(R.string.workouts_library)} (${dashboard.builtInWorkouts.size})",
                            selected = selectedSegment == 1,
                            onClick = { selectedSegment = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("workouts_tab_library")
                        )
                    }
                }
            }

            // Muscle group quick chips
            item(key = "muscle_filter") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "all") {
                        FilterChip(
                            selected = selectedMuscleFilter == null,
                            onClick = { selectedMuscleFilter = null },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = "Tất cả",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Tất cả") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    items(dashboard.settings.allMuscleGroups, key = { "muscle_$it" }) { muscle ->
                        FilterChip(
                            selected = selectedMuscleFilter.equals(muscle, ignoreCase = true),
                            onClick = {
                                selectedMuscleFilter = if (selectedMuscleFilter.equals(muscle, ignoreCase = true)) null else muscle
                            },
                            label = { Text(muscle) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            if (displayedList.isEmpty()) {
                item(key = "empty") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                editingWorkout = null
                                showEditorSheet = true
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, subtleCardBorderColor()),
                        shape = RoundedCornerShape(20.dp)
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
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = stringResource(R.string.workouts_create),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(displayedList, key = { it.id }) { item ->
                    if (selectedSegment == 0) {
                        PrivateWorkoutRow(
                            item = item,
                            onOpenSummary = { summaryWorkoutId = item.id },
                            onToggleToday = { onToggleToday(item) },
                            onDeleteOrRemove = {
                                if (item.builtIn) onTogglePrivate(item) else onDeleteCustom(item.id)
                            }
                        )
                    } else {
                        LibraryWorkoutRow(
                            item = item,
                            onOpenSummary = { summaryWorkoutId = item.id },
                            onTogglePrivate = { onTogglePrivate(item) },
                            onPlay = { onStartWorkout(item) }
                        )
                    }
                }
            }
        }

        // Gradient Glowing Floating Action Button -> Create Workout Sheet
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(58.dp)
                .shadow(
                    elevation = if (isDark) 12.dp else 6.dp,
                    shape = CircleShape,
                    ambientColor = MaterialTheme.colorScheme.primary,
                    spotColor = MaterialTheme.colorScheme.primary
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(OrangeGlowBright, MaterialTheme.colorScheme.primary, OrangeGlowDeep)
                    )
                )
                .clickable {
                    editingWorkout = null
                    showEditorSheet = true
                }
                .testTag("fab_create_workout"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.workouts_create),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }

    // Floating Workout Summary Sheet (tap any workout -> summary + Edit + Start)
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
                showEditorSheet = true
            },
            onToggleToday = { onToggleToday(summaryWorkout) },
            onTogglePrivate = { onTogglePrivate(summaryWorkout) }
        )
    }

    // Floating Create / Edit Workout Sheet
    if (showEditorSheet) {
        WorkoutEditorSheet(
            existing = editingWorkout,
            allMuscleGroups = dashboard.settings.allMuscleGroups,
            defaultWorkSeconds = dashboard.settings.defaultWorkSeconds,
            defaultRestSeconds = dashboard.settings.defaultRestSeconds,
            defaultBetweenWorkoutRestSeconds = dashboard.settings.defaultBetweenWorkoutRestSeconds,
            onDismiss = {
                showEditorSheet = false
                editingWorkout = null
            },
            onSave = { existing, title, cat, mins, ex, sets, totalReps, workS, restS, betweenRestS, muscles, imgPath, addToday ->
                onSaveWorkout(existing, title, cat, mins, ex, sets, totalReps, workS, restS, betweenRestS, muscles, imgPath, addToday)
                showEditorSheet = false
                editingWorkout = null
                if (existing == null) selectedSegment = 0
            }
        )
    }

    if (showExportSheet) {
        PrivateWorkoutExportSheet(
            privateWorkouts = dashboard.privateWorkouts,
            onImportJson = onImportPrivateJson,
            onShowToast = onShowToast,
            onDismiss = { showExportSheet = false }
        )
    }
}

@Composable
private fun SegmentPillButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(200),
        label = "seg_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "seg_fg"
    )
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun PrivateWorkoutRow(
    item: WorkoutItem,
    onOpenSummary: () -> Unit,
    onToggleToday: () -> Unit,
    onDeleteOrRemove: () -> Unit
) {
    val accent = workoutCategoryAccent(item.category)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenSummary)
            .testTag("private_workout_${item.id}"),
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
                    .background(accent.copy(alpha = 0.72f))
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
                    onClick = onToggleToday,
                    modifier = Modifier.testTag("pin_today_${item.id}")
                ) {
                    Icon(
                        imageVector = if (item.inTodayPlan) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.nav_today),
                        tint = if (item.inTodayPlan) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDeleteOrRemove,
                    modifier = Modifier.testTag("remove_private_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.common_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryWorkoutRow(
    item: WorkoutItem,
    onOpenSummary: () -> Unit,
    onTogglePrivate: () -> Unit,
    onPlay: () -> Unit
) {
    val accent = workoutCategoryAccent(item.category)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenSummary)
            .testTag("library_workout_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (item.inPrivateLibrary) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (item.inPrivateLibrary) 1.5.dp else 1.dp,
            color = if (item.inPrivateLibrary) MaterialTheme.colorScheme.primary else subtleCardBorderColor()
        ),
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
                    .background(accent.copy(alpha = 0.72f))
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
                IconButton(onClick = onPlay) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.today_start),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onTogglePrivate,
                    modifier = Modifier.testTag("toggle_library_check_${item.id}")
                ) {
                    Icon(
                        imageVector = if (item.inPrivateLibrary) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                        contentDescription = stringResource(R.string.workouts_private),
                        tint = if (item.inPrivateLibrary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
