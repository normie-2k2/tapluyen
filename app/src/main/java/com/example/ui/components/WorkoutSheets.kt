package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.WorkoutCategory
import com.example.data.WorkoutItem
import com.example.data.distributeRepsPerSet
import com.example.data.formatRepsDistribution
import com.example.data.local.ImageStorageHelper
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutSummarySheet(
    workout: WorkoutItem,
    onDismiss: () -> Unit,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onToggleToday: () -> Unit,
    onTogglePrivate: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val perSetBreakdown = remember(workout.totalReps, workout.sets) {
        distributeRepsPerSet(workout.totalReps, workout.sets)
    }
    val distLabel = remember(workout.totalReps, workout.sets) {
        formatRepsDistribution(workout.totalReps, workout.sets)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: thumbnail, title, quick pin toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorkoutThumbnail(
                    imagePath = workout.imagePath,
                    category = workout.category,
                    contentDescription = workout.title,
                    size = 62.dp,
                    cornerRadius = 18.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = workout.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${workout.durationMinutes}p · $distLabel",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = workoutCategoryAccent(workout.category)
                    )
                }

                IconButton(
                    onClick = onToggleToday,
                    modifier = Modifier.testTag("summary_pin_today")
                ) {
                    Icon(
                        imageVector = if (workout.inTodayPlan) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.nav_today),
                        tint = if (workout.inTodayPlan) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (workout.builtIn) {
                    IconButton(
                        onClick = onTogglePrivate,
                        modifier = Modifier.testTag("summary_toggle_private")
                    ) {
                        Icon(
                            imageVector = if (workout.inPrivateLibrary) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = stringResource(R.string.workouts_private),
                            tint = if (workout.inPrivateLibrary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Muscle groups chips
            if (workout.muscleGroups.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    workout.muscleGroups.forEach { muscle ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = muscle,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 4-Metric Compact Grid: Sets, Total Reps, Set Rest, Workout Rest
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStatBox(
                    icon = Icons.Filled.Repeat,
                    value = "${workout.sets}",
                    label = stringResource(R.string.workouts_sets),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    icon = Icons.Filled.FitnessCenter,
                    value = "${workout.totalReps}",
                    label = stringResource(R.string.workouts_reps),
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    icon = Icons.Filled.SelfImprovement,
                    value = "${workout.restSeconds}s",
                    label = "Nghỉ hiệp",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatBox(
                    icon = Icons.Filled.HourglassTop,
                    value = "${workout.betweenWorkoutRestSeconds}s",
                    label = "Nghỉ bài",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Per-set breakdown strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                perSetBreakdown.forEachIndexed { idx, count ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, subtleCardBorderColor()),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "H${idx + 1}: $count",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Exercise list
            if (workout.exercises.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, subtleCardBorderColor()),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        workout.exercises.forEachIndexed { idx, ex ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%d", idx + 1),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = ex,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = distLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons: Edit + Start
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, subtleCardBorderColor()),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(54.dp)
                        .testTag("summary_edit_workout_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.workouts_edit),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(OrangeGlowBright, MaterialTheme.colorScheme.primary, OrangeGlowDeep)
                            )
                        )
                        .clickable(onClick = onStart)
                        .testTag("summary_start_workout_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.today_start),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatBox(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutEditorSheet(
    existing: WorkoutItem?,
    allMuscleGroups: List<String>,
    defaultWorkSeconds: Int,
    defaultRestSeconds: Int,
    defaultBetweenWorkoutRestSeconds: Int,
    onDismiss: () -> Unit,
    onSave: (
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    val category = existing?.category ?: WorkoutCategory.FULL_BODY
    var sets by remember(existing?.id) { mutableIntStateOf(existing?.sets ?: 3) }
    var totalRepsText by remember(existing?.id) { mutableStateOf((existing?.totalReps ?: 36).toString()) }
    val parsedTotalReps = (totalRepsText.toIntOrNull() ?: 1).coerceIn(1, 2000)
    val perSetPreview = remember(parsedTotalReps, sets) {
        distributeRepsPerSet(parsedTotalReps, sets)
    }

    val workSeconds = existing?.workSeconds ?: defaultWorkSeconds
    var restSeconds by remember(existing?.id) { mutableIntStateOf(existing?.restSeconds ?: defaultRestSeconds) }
    var betweenWorkoutRestSeconds by remember(existing?.id) {
        mutableIntStateOf(existing?.betweenWorkoutRestSeconds ?: defaultBetweenWorkoutRestSeconds)
    }
    var selectedMuscles by remember(existing?.id) { mutableStateOf(existing?.muscleGroups.orEmpty()) }
    var exercisesText by remember(existing?.id) {
        mutableStateOf(
            existing?.exercises?.joinToString(", ") ?: "Squat, Push-up, Plank"
        )
    }
    var pickedImagePath by remember(existing?.id) { mutableStateOf(existing?.imagePath) }
    val keepInToday = existing?.inTodayPlan ?: false

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = ImageStorageHelper.copyPickerImageToInternal(context, uri)
                if (savedPath != null) pickedImagePath = savedPath
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (existing != null) stringResource(R.string.workouts_edit) else stringResource(R.string.workouts_create),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Photo Upload Picker Tile + Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val file = pickedImagePath?.let { File(it) }
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("pick_workout_photo_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (file != null && file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = stringResource(R.string.workouts_pick_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = stringResource(R.string.workouts_pick_photo),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.workouts_pick_photo),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 60) title = it },
                    label = { Text("Tên") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_workout_title_input")
                )
            }

            // Top option row: Muscle groups only (includes custom groups from Settings)
            if (allMuscleGroups.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.workouts_muscles),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        allMuscleGroups.forEach { muscle ->
                            val selected = selectedMuscles.any { it.equals(muscle, ignoreCase = true) }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedMuscles = if (selected) {
                                        selectedMuscles.filterNot { it.equals(muscle, ignoreCase = true) }
                                    } else {
                                        selectedMuscles + muscle
                                    }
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
            }

            // Detailed setup: Sets (default 3) + Total Quantity (auto-divided per set) + Set Rest + Workout Rest
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, subtleCardBorderColor()),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StepperSettingRow(
                        icon = Icons.Filled.Repeat,
                        label = stringResource(R.string.workouts_sets),
                        valueText = "$sets",
                        tint = MaterialTheme.colorScheme.primary,
                        onDecrement = { sets = (sets - 1).coerceAtLeast(1) },
                        onIncrement = { sets = (sets + 1).coerceAtMost(20) },
                        testTagPrefix = "editor_sets"
                    )

                    // Total reps direct input + quick stepper + live auto-division per set
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconBadgeBox(
                                    icon = Icons.Filled.FitnessCenter,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    size = 32.dp,
                                    iconSize = 17.dp,
                                    cornerRadius = 10.dp
                                )
                                Text(
                                    text = stringResource(R.string.workouts_total_reps),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .clickable {
                                            val next = (parsedTotalReps - 5).coerceAtLeast(1)
                                            totalRepsText = next.toString()
                                        }
                                        .testTag("editor_total_reps_minus"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Remove,
                                        contentDescription = "-",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                OutlinedTextField(
                                    value = totalRepsText,
                                    onValueChange = { raw ->
                                        val digits = raw.filter { it.isDigit() }.take(4)
                                        totalRepsText = digits
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                        color = MaterialTheme.colorScheme.tertiary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .width(78.dp)
                                        .testTag("editor_total_reps_input")
                                )

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f))
                                        .clickable {
                                            val next = (parsedTotalReps + 5).coerceAtMost(2000)
                                            totalRepsText = next.toString()
                                        }
                                        .testTag("editor_total_reps_plus"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "+",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Auto-divided per-set preview strip
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, subtleCardBorderColor()),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_per_set_preview")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${stringResource(R.string.workouts_per_set)} (${perSetPreview.size} hiệp)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    perSetPreview.forEachIndexed { idx, count ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "H${idx + 1}: $count",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    StepperSettingRow(
                        icon = Icons.Filled.SelfImprovement,
                        label = stringResource(R.string.workouts_rest_set),
                        valueText = "${restSeconds}s",
                        tint = MaterialTheme.colorScheme.secondary,
                        onDecrement = { restSeconds = (restSeconds - 5).coerceAtLeast(5) },
                        onIncrement = { restSeconds = (restSeconds + 5).coerceAtMost(180) },
                        testTagPrefix = "editor_rest"
                    )

                    StepperSettingRow(
                        icon = Icons.Filled.HourglassTop,
                        label = stringResource(R.string.workouts_rest_workout),
                        valueText = "${betweenWorkoutRestSeconds}s",
                        tint = MaterialTheme.colorScheme.tertiary,
                        onDecrement = { betweenWorkoutRestSeconds = (betweenWorkoutRestSeconds - 5).coerceAtLeast(10) },
                        onIncrement = { betweenWorkoutRestSeconds = (betweenWorkoutRestSeconds + 5).coerceAtMost(300) },
                        testTagPrefix = "editor_workout_rest"
                    )
                }
            }

            // Exercises input
            OutlinedTextField(
                value = exercisesText,
                onValueChange = { exercisesText = it },
                label = { Text("Động tác (,)") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_workout_exercises_input")
            )

            // Gradient Save CTA Button
            val canSave = title.isNotBlank() && parsedTotalReps >= 1
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (canSave) {
                            Brush.horizontalGradient(
                                colors = listOf(OrangeGlowBright, MaterialTheme.colorScheme.primary, OrangeGlowDeep)
                            )
                        } else {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            )
                        }
                    )
                    .clickable(enabled = canSave) {
                        val parsed = exercisesText.split(",", "\n")
                            .map { it.trim() }
                            .filter { it.isNotBlank() }
                        val exCount = parsed.size.coerceAtLeast(1)
                        val totalSec = exCount * (sets * workSeconds + (sets - 1).coerceAtLeast(0) * restSeconds) +
                            (exCount - 1).coerceAtLeast(0) * betweenWorkoutRestSeconds
                        val computedMinutes = ((totalSec + 59) / 60).coerceIn(1, 180)
                        onSave(
                            existing,
                            title.trim(),
                            category,
                            computedMinutes,
                            parsed,
                            sets,
                            parsedTotalReps,
                            workSeconds,
                            restSeconds,
                            betweenWorkoutRestSeconds,
                            selectedMuscles,
                            pickedImagePath,
                            keepInToday
                        )
                    }
                    .testTag("save_created_workout_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.common_save),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (canSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StepperSettingRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    tint: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconBadgeBox(
                icon = icon,
                tint = tint,
                size = 32.dp,
                iconSize = 17.dp,
                cornerRadius = 10.dp
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onDecrement)
                    .testTag("${testTagPrefix}_minus"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "-",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = tint,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .testTag("${testTagPrefix}_value")
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.16f))
                    .clickable(onClick = onIncrement)
                    .testTag("${testTagPrefix}_plus"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "+",
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
