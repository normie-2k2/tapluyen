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
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSetDarkTheme: (Boolean) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onUpdateWorkSeconds: (Int) -> Unit,
    onUpdateRestSeconds: (Int) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onUpdateReminder: (ReminderConfig) -> Unit,
    onUpdateApkUrl: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }
    var showApkUrlDialog by remember { mutableStateOf(false) }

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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with Brand Emblem
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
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

        // GROUP 1: Appearance Theme Selector (Obsidian Dark vs Crisp Light visual swatches)
        item(key = "theme") {
            SettingsGroupCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsRowLabel(
                        icon = if (settings.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                        label = stringResource(R.string.settings_theme),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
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
            }
        }

        // GROUP 2: Goal + Tempo + Sound
        item(key = "training") {
            SettingsGroupCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Daily Goal
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsRowLabel(
                            icon = Icons.Filled.Flag,
                            label = stringResource(R.string.settings_goal),
                            badgeText = "${settings.dailyGoalMinutes}p",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf(10, 15, 20, 30, 45, 60)) { mins ->
                                FilterChip(
                                    selected = settings.dailyGoalMinutes == mins,
                                    onClick = { onUpdateDailyGoal(mins) },
                                    label = {
                                        Text(
                                            "${mins}p",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.SemiBold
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

                    HorizontalDivider(color = subtleCardBorderColor())

                    // Work seconds
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsRowLabel(
                            icon = Icons.Filled.HourglassTop,
                            label = stringResource(R.string.settings_work_sec),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(30, 45, 60).forEach { sec ->
                                CompactSecondsPill(
                                    value = "${sec}s",
                                    selected = settings.defaultWorkSeconds == sec,
                                    accent = MaterialTheme.colorScheme.primary,
                                    onAccent = MaterialTheme.colorScheme.onPrimary,
                                    onClick = { onUpdateWorkSeconds(sec) }
                                )
                            }
                        }
                    }

                    // Rest seconds
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsRowLabel(
                            icon = Icons.Filled.SelfImprovement,
                            label = stringResource(R.string.settings_rest_sec),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(10, 15, 20).forEach { sec ->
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

                    HorizontalDivider(color = subtleCardBorderColor())

                    // Sound Alert
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsRowLabel(
                            icon = Icons.Filled.VolumeUp,
                            label = stringResource(R.string.settings_sound),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onSetSoundEnabled,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("settings_sound_switch")
                        )
                    }
                }
            }
        }

        // GROUP 3: Daily Reminder Schedule
        item(key = "reminder") {
            SettingsGroupCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsRowLabel(
                            icon = Icons.Filled.Notifications,
                            label = stringResource(R.string.settings_reminder),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Switch(
                            checked = reminder.enabled,
                            onCheckedChange = { enable ->
                                if (enable && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onUpdateReminder(reminder.copy(enabled = enable))
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            ),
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
                                modifier = Modifier.padding(horizontal = 14.dp),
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
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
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
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Weekday T2-CN circle chips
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
            }
        }

        // GROUP 4: External APK Download Link + App Version Card
        item(key = "app_info") {
            SettingsGroupCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SettingsRowLabel(
                                icon = Icons.Filled.Download,
                                label = stringResource(R.string.settings_apk),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            val hostText = remember(settings.apkDownloadUrl) {
                                settings.apkDownloadUrl.trim().takeIf { it.isNotBlank() }?.let { raw ->
                                    Uri.parse(raw).host ?: raw
                                }
                            }
                            if (hostText != null) {
                                Text(
                                    text = hostText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 46.dp)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showApkUrlDialog = true },
                                modifier = Modifier.testTag("settings_edit_apk_url")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Sửa liên kết",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    val url = settings.apkDownloadUrl.trim()
                                    if (url.startsWith("http://") || url.startsWith("https://")) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        } catch (_: Exception) {
                                            onShowToast("Không mở được liên kết")
                                        }
                                    } else {
                                        showApkUrlDialog = true
                                    }
                                },
                                modifier = Modifier.testTag("settings_open_apk_link")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = stringResource(R.string.settings_apk),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = subtleCardBorderColor())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsRowLabel(
                            icon = Icons.Filled.Info,
                            label = stringResource(R.string.settings_version),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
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

        item(key = "pad") {
            Spacer(modifier = Modifier.height(6.dp))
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

    if (showApkUrlDialog) {
        var draftUrl by remember { mutableStateOf(settings.apkDownloadUrl) }
        AlertDialog(
            onDismissRequest = { showApkUrlDialog = false },
            title = { Text(stringResource(R.string.settings_apk)) },
            text = {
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateApkUrl(draftUrl)
                        showApkUrlDialog = false
                    }
                ) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showApkUrlDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            content = content
        )
    }
}

@Composable
private fun SettingsRowLabel(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.primary,
    badgeText: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconBadgeBox(
            icon = icon,
            tint = tint,
            size = 36.dp,
            iconSize = 19.dp,
            cornerRadius = 11.dp
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (badgeText != null) {
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = tint,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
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
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(swatchBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) swatchAccent else subtleCardBorderColor(),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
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
                modifier = Modifier.size(18.dp)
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
