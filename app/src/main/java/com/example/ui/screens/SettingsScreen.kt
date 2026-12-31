package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.AppSettings
import com.example.data.DefaultMuscleGroups
import com.example.reminder.ReminderConfig
import com.example.reminder.WorkoutReminderScheduler
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.subtleCardBorderColor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightBg
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep
import com.example.ui.theme.OrangePrimaryDark
import com.example.ui.theme.OrangePrimaryLight
import java.util.Locale

private val WEEKDAYS = listOf(1 to "T2", 2 to "T3", 3 to "T4", 4 to "T5", 5 to "T6", 6 to "T7", 7 to "CN")

private enum class SettingsSheetType {
    THEME,
    GOAL,
    TEMPO,
    MUSCLES,
    REMINDER,
    APK
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSetDarkTheme: (Boolean) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onUpdateWorkSeconds: (Int) -> Unit,
    onUpdateRestSeconds: (Int) -> Unit,
    onUpdateBetweenWorkoutRestSeconds: (Int) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onUpdateReminder: (ReminderConfig) -> Unit,
    onUpdateApkUrl: (String) -> Unit,
    onAddMuscleGroup: (String) -> Boolean,
    onRemoveMuscleGroup: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var activeSheet by remember { mutableStateOf<SettingsSheetType?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }

    val reminder = settings.reminder
    var hasNotifPermission by remember {
        mutableStateOf(WorkoutReminderScheduler.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            WorkoutReminderScheduler.showReminderNotification(
                context = context,
                message = reminder.message,
                isTest = true
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = BuildConfig.VERSION_NAME,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Compact rows — each setting opens its own floating bottom sheet
        item(key = "row_theme") {
            SettingsActionTile(
                icon = if (settings.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                title = stringResource(R.string.settings_theme),
                valueText = if (settings.isDarkTheme) "Tối" else "Sáng",
                tint = MaterialTheme.colorScheme.primary,
                onClick = { activeSheet = SettingsSheetType.THEME },
                tag = "settings_tile_theme"
            )
        }

        item(key = "row_goal") {
            SettingsActionTile(
                icon = Icons.Filled.Flag,
                title = stringResource(R.string.settings_goal),
                valueText = "${settings.dailyGoalMinutes}p",
                tint = MaterialTheme.colorScheme.primary,
                onClick = { activeSheet = SettingsSheetType.GOAL },
                tag = "settings_tile_goal"
            )
        }

        item(key = "row_tempo") {
            SettingsActionTile(
                icon = Icons.Filled.Timer,
                title = stringResource(R.string.settings_tempo),
                valueText = "${settings.defaultRestSeconds}s / ${settings.defaultBetweenWorkoutRestSeconds}s",
                tint = MaterialTheme.colorScheme.tertiary,
                onClick = { activeSheet = SettingsSheetType.TEMPO },
                tag = "settings_tile_tempo"
            )
        }

        item(key = "row_muscles") {
            SettingsActionTile(
                icon = Icons.Filled.Category,
                title = stringResource(R.string.settings_muscles),
                valueText = "${settings.allMuscleGroups.size}",
                tint = MaterialTheme.colorScheme.secondary,
                onClick = { activeSheet = SettingsSheetType.MUSCLES },
                tag = "settings_tile_muscles"
            )
        }

        item(key = "row_reminder") {
            SettingsActionTile(
                icon = Icons.Filled.Notifications,
                title = stringResource(R.string.settings_reminder),
                valueText = if (reminder.enabled) {
                    String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute)
                } else {
                    "Tắt"
                },
                tint = if (reminder.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { activeSheet = SettingsSheetType.REMINDER },
                tag = "settings_tile_reminder"
            )
        }

        item(key = "row_apk") {
            val hostLabel = remember(settings.apkDownloadUrl) {
                settings.apkDownloadUrl.trim().takeIf { it.isNotBlank() }?.let { raw ->
                    Uri.parse(raw).host ?: raw
                } ?: "URL"
            }
            SettingsActionTile(
                icon = Icons.Filled.Download,
                title = stringResource(R.string.settings_apk),
                valueText = hostLabel,
                tint = MaterialTheme.colorScheme.primary,
                onClick = { activeSheet = SettingsSheetType.APK },
                tag = "settings_tile_apk"
            )
        }

        item(key = "row_version") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, subtleCardBorderColor()),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconBadgeBox(
                            icon = Icons.Filled.Info,
                            tint = MaterialTheme.colorScheme.secondary,
                            size = 38.dp,
                            iconSize = 20.dp,
                            cornerRadius = 12.dp
                        )
                        Text(
                            text = stringResource(R.string.settings_version),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("app_version_badge"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = BuildConfig.VERSION_NAME,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    // Floating ModalBottomSheet per setting function
    val currentSheet = activeSheet
    if (currentSheet != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentSheet) {
                    SettingsSheetType.THEME -> {
                        SheetTitleHeader(
                            icon = if (settings.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            title = stringResource(R.string.settings_theme),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ThemeSwatchTile(
                                isDarkOption = true,
                                selected = settings.isDarkTheme,
                                onClick = { onSetDarkTheme(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_theme_dark")
                            )
                            ThemeSwatchTile(
                                isDarkOption = false,
                                selected = !settings.isDarkTheme,
                                onClick = { onSetDarkTheme(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_theme_light")
                            )
                        }
                    }

                    SettingsSheetType.GOAL -> {
                        SheetTitleHeader(
                            icon = Icons.Filled.Flag,
                            title = "${stringResource(R.string.settings_goal)} · ${settings.dailyGoalMinutes}p",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(10, 15, 20, 30, 45, 60, 90)) { mins ->
                                FilterChip(
                                    selected = settings.dailyGoalMinutes == mins,
                                    onClick = { onUpdateDailyGoal(mins) },
                                    label = {
                                        Text(
                                            "${mins}p",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    SettingsSheetType.TEMPO -> {
                        SheetTitleHeader(
                            icon = Icons.Filled.Timer,
                            title = stringResource(R.string.settings_tempo),
                            tint = MaterialTheme.colorScheme.tertiary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconBadgeBox(icon = Icons.Filled.SelfImprovement, tint = MaterialTheme.colorScheme.secondary, size = 34.dp, iconSize = 18.dp)
                                Text(
                                    text = "${stringResource(R.string.settings_rest_set_sec)} · ${settings.defaultRestSeconds}s",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf(10, 15, 20, 30, 45, 60)) { sec ->
                                    CompactSecondsPill(
                                        value = "${sec}s",
                                        selected = settings.defaultRestSeconds == sec,
                                        accent = MaterialTheme.colorScheme.secondary,
                                        onAccent = MaterialTheme.colorScheme.onSecondary,
                                        onClick = { onUpdateRestSeconds(sec) }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconBadgeBox(icon = Icons.Filled.HourglassTop, tint = MaterialTheme.colorScheme.tertiary, size = 34.dp, iconSize = 18.dp)
                                Text(
                                    text = "${stringResource(R.string.settings_rest_workout_sec)} · ${settings.defaultBetweenWorkoutRestSeconds}s",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf(30, 45, 60, 90, 120)) { sec ->
                                    CompactSecondsPill(
                                        value = "${sec}s",
                                        selected = settings.defaultBetweenWorkoutRestSeconds == sec,
                                        accent = MaterialTheme.colorScheme.tertiary,
                                        onAccent = MaterialTheme.colorScheme.onTertiary,
                                        onClick = { onUpdateBetweenWorkoutRestSeconds(sec) }
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, subtleCardBorderColor()),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconBadgeBox(icon = Icons.Filled.VolumeUp, tint = MaterialTheme.colorScheme.tertiary, size = 34.dp, iconSize = 18.dp)
                                    Text(stringResource(R.string.settings_sound), style = MaterialTheme.typography.titleSmall)
                                }
                                Switch(
                                    checked = settings.soundEnabled,
                                    onCheckedChange = onSetSoundEnabled,
                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("settings_sound_switch")
                                )
                            }
                        }
                    }

                    SettingsSheetType.MUSCLES -> {
                        var draftMuscle by remember { mutableStateOf("") }
                        SheetTitleHeader(
                            icon = Icons.Filled.Category,
                            title = stringResource(R.string.settings_muscles),
                            tint = MaterialTheme.colorScheme.secondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draftMuscle,
                                onValueChange = { if (it.length <= 30) draftMuscle = it },
                                label = { Text(stringResource(R.string.workouts_muscles)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("muscle_group_input")
                            )
                            Button(
                                onClick = {
                                    if (onAddMuscleGroup(draftMuscle)) {
                                        draftMuscle = ""
                                    }
                                },
                                enabled = draftMuscle.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("add_muscle_group_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.common_add)
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            settings.allMuscleGroups.forEach { muscle ->
                                val isDefault = DefaultMuscleGroups.items.any { it.equals(muscle, ignoreCase = true) }
                                Surface(
                                    color = if (isDefault) MaterialTheme.colorScheme.surfaceContainerHigh
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDefault) subtleCardBorderColor()
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = 12.dp,
                                            end = if (isDefault) 12.dp else 4.dp,
                                            top = 6.dp,
                                            bottom = 6.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = muscle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isDefault) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        if (!isDefault) {
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onRemoveMuscleGroup(muscle) }
                                                    .testTag("remove_muscle_$muscle"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = stringResource(R.string.common_delete),
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsSheetType.REMINDER -> {
                        SheetTitleHeader(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(R.string.settings_reminder),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = reminder.enabled,
                                onCheckedChange = { enable ->
                                    if (enable && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onUpdateReminder(reminder.copy(enabled = enable))
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("settings_reminder_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, subtleCardBorderColor()),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showTimePicker = true }
                                    .testTag("settings_time_picker")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        WorkoutReminderScheduler.showReminderNotification(
                                            context = context,
                                            message = reminder.message,
                                            isTest = true
                                        )
                                        onShowToast("Đã gửi thử")
                                    }
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = "Thử thông báo",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WEEKDAYS.forEach { (dayNum, label) ->
                                val active = dayNum in reminder.days
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                        .clickable {
                                            val next = if (active && reminder.days.size > 1) {
                                                reminder.days - dayNum
                                            } else {
                                                (reminder.days + dayNum).distinct().sorted()
                                            }
                                            onUpdateReminder(reminder.copy(days = next))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    SettingsSheetType.APK -> {
                        var draftUrl by remember(settings.apkDownloadUrl) { mutableStateOf(settings.apkDownloadUrl) }
                        SheetTitleHeader(
                            icon = Icons.Filled.Download,
                            title = stringResource(R.string.settings_apk),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = draftUrl,
                            onValueChange = { draftUrl = it },
                            label = { Text("https://...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("apk_url_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateApkUrl(draftUrl)
                                    activeSheet = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text(stringResource(R.string.common_save))
                            }
                            Button(
                                onClick = {
                                    val url = draftUrl.trim()
                                    onUpdateApkUrl(url)
                                    if (url.startsWith("http://") || url.startsWith("https://")) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        } catch (_: Exception) {
                                            onShowToast("Không mở được liên kết")
                                        }
                                    } else {
                                        onShowToast("URL không hợp lệ")
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("settings_open_apk_link")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mở")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(
            initialHour = reminder.hour,
            initialMinute = reminder.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.settings_reminder)) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = state)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateReminder(reminder.copy(hour = state.hour, minute = state.minute))
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsActionTile(
    icon: ImageVector,
    title: String,
    valueText: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBadgeBox(
                icon = icon,
                tint = tint,
                size = 38.dp,
                iconSize = 20.dp,
                cornerRadius = 12.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SheetTitleHeader(
    icon: ImageVector,
    title: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconBadgeBox(
            icon = icon,
            tint = tint,
            size = 38.dp,
            iconSize = 20.dp,
            cornerRadius = 12.dp
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ThemeSwatchTile(
    isDarkOption: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatchBg = if (isDarkOption) ObsidianBg else LightBg
    val swatchAccent = if (isDarkOption) OrangePrimaryDark else OrangePrimaryLight
    val swatchIcon = if (isDarkOption) Icons.Filled.DarkMode else Icons.Filled.LightMode
    val iconTint = if (isDarkOption) Color.White else Color(0xFF18181B)

    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(swatchBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) swatchAccent else subtleCardBorderColor(),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(OrangeGlowBright, swatchAccent, OrangeGlowDeep)
                        )
                    )
            )
            Icon(
                imageVector = swatchIcon,
                contentDescription = if (isDarkOption) "Tối" else "Sáng",
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isDarkOption) "Tối" else "Sáng",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = iconTint
            )
        }
    }
}

@Composable
private fun CompactSecondsPill(
    value: String,
    selected: Boolean,
    accent: Color,
    onAccent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) accent else MaterialTheme.colorScheme.surfaceContainerHigh
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = if (selected) onAccent else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
