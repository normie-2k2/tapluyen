package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorkoutLog
import com.example.ui.DashboardState
import com.example.ui.FitnessViewModel
import com.example.ui.components.CompactMetricChip
import com.example.ui.components.IconBadgeBox
import com.example.ui.components.WorkoutThumbnail
import com.example.ui.components.subtleCardBorderColor
import com.example.ui.components.workoutCategoryAccent
import com.example.ui.theme.HeatmapEmptyDark
import com.example.ui.theme.HeatmapEmptyLight
import com.example.ui.theme.HeatmapLevel1
import com.example.ui.theme.HeatmapLevel2
import com.example.ui.theme.HeatmapLevel3
import com.example.ui.theme.HeatmapLevel4
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MetricMonoTextStyle
import com.example.ui.theme.OrangeBorderSubtleDark
import com.example.ui.theme.OrangeBorderSubtleLight
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val DAY_HEADERS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

@Composable
fun ProgressScreen(
    dashboard: DashboardState,
    onDeleteLog: (Long) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val initialCal = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(FitnessViewModel.todayDateKey()) }

    val monthPrefix = remember(displayedYear, displayedMonth) {
        String.format(Locale.US, "%04d-%02d", displayedYear, displayedMonth + 1)
    }
    val monthEntries = remember(dashboard.minutesByDate, monthPrefix) {
        dashboard.minutesByDate.entries.filter { it.key.startsWith(monthPrefix) && it.value > 0 }
    }
    val monthMinutes = remember(monthEntries) { monthEntries.sumOf { it.value } }
    val activeDaysCount = monthEntries.size

    val selectedDayLogs = remember(dashboard.logsByDate, selectedDateKey) {
        dashboard.logsByDate[selectedDateKey].orEmpty()
    }
    val selectedDayMinutes = dashboard.minutesByDate[selectedDateKey] ?: 0
    val selectedDayCalories = selectedDayLogs.sumOf { it.caloriesBurned }

    val monthCells = remember(displayedYear, displayedMonth) {
        buildMonthCells(displayedYear, displayedMonth)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Atmospheric Banner Header with bundled chart artwork
        item(key = "banner") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isDark) OrangeBorderSubtleDark else OrangeBorderSubtleLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(98.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_progress_banner_1798185397532),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(if (isDark) 0.45f else 0.16f)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (isDark) {
                                        listOf(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                            Color.Transparent
                                        )
                                    } else {
                                        listOf(
                                            Color.White.copy(alpha = 0.94f),
                                            Color.White.copy(alpha = 0.80f),
                                            Color.Transparent
                                        )
                                    }
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.progress_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompactMetricChip(
                                    icon = Icons.Outlined.Timer,
                                    value = "${monthMinutes}p",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                CompactMetricChip(
                                    icon = Icons.Filled.CalendarMonth,
                                    value = "$activeDaysCount",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        IconBadgeBox(
                            icon = Icons.Filled.BarChart,
                            tint = MaterialTheme.colorScheme.primary,
                            size = 44.dp,
                            iconSize = 24.dp,
                            cornerRadius = 14.dp
                        )
                    }
                }
            }
        }

        // Top Monthly Heatmap Calendar
        item(key = "heatmap") {
            MonthlyHeatmapCard(
                year = displayedYear,
                monthZeroBased = displayedMonth,
                cells = monthCells,
                minutesByDate = dashboard.minutesByDate,
                dailyGoalMinutes = dashboard.settings.dailyGoalMinutes,
                isDarkTheme = dashboard.settings.isDarkTheme,
                selectedDateKey = selectedDateKey,
                onPrevMonth = {
                    if (displayedMonth == 0) {
                        displayedMonth = 11
                        displayedYear -= 1
                    } else {
                        displayedMonth -= 1
                    }
                },
                onNextMonth = {
                    if (displayedMonth == 11) {
                        displayedMonth = 0
                        displayedYear += 1
                    } else {
                        displayedMonth += 1
                    }
                },
                onSelectDate = { dateKey -> selectedDateKey = dateKey }
            )
        }

        // Compact 3-Icon Stat Strip
        item(key = "kpi_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactStatTile(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = "${dashboard.currentStreak}",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                CompactStatTile(
                    icon = Icons.Filled.EmojiEvents,
                    value = "${dashboard.bestStreak}",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                CompactStatTile(
                    icon = Icons.Outlined.Timer,
                    value = "${monthMinutes}p",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Compact 7-Day Activity Bar Chart
        item(key = "weekly_chart") {
            WeeklyMiniBarChart(
                minutesByDate = dashboard.minutesByDate,
                dailyGoalMinutes = dashboard.settings.dailyGoalMinutes
            )
        }

        // Selected Day Pill Summary
        item(key = "selected_day_summary") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, subtleCardBorderColor()),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selectedDayMinutes > 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                        )
                        Text(
                            text = formatShortDate(selectedDateKey),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactMetricChip(
                            icon = Icons.Outlined.Timer,
                            value = "${selectedDayMinutes}p",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        CompactMetricChip(
                            icon = Icons.Filled.LocalFireDepartment,
                            value = "$selectedDayCalories",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }

        // Logs for selected day (or recent logs if selected day empty and logs exist)
        val displayLogs = selectedDayLogs.ifEmpty { dashboard.logs.take(15) }
        if (displayLogs.isNotEmpty()) {
            items(displayLogs, key = { it.id }) { log ->
                HistoryLogRow(
                    log = log,
                    onDelete = { onDeleteLog(log.id) }
                )
            }
        }

        item(key = "bottom_pad") {
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

private data class CalendarDayCell(
    val dateKey: String,
    val dayNumber: Int
)

private fun buildMonthCells(year: Int, monthZeroBased: Int): List<CalendarDayCell?> {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val leadingBlanks = (firstDayOfWeek + 5) % 7
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val list = mutableListOf<CalendarDayCell?>()
    repeat(leadingBlanks) { list.add(null) }
    for (day in 1..daysInMonth) {
        val key = String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day)
        list.add(CalendarDayCell(dateKey = key, dayNumber = day))
    }
    while (list.size % 7 != 0) {
        list.add(null)
    }
    return list
}

@Composable
private fun MonthlyHeatmapCard(
    year: Int,
    monthZeroBased: Int,
    cells: List<CalendarDayCell?>,
    minutesByDate: Map<String, Int>,
    dailyGoalMinutes: Int,
    isDarkTheme: Boolean,
    selectedDateKey: String,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    val todayKey = remember { FitnessViewModel.todayDateKey() }
    val emptyColor = if (isDarkTheme) HeatmapEmptyDark else HeatmapEmptyLight
    val weeks = remember(cells) { cells.chunked(7) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Month switcher header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.testTag("heatmap_prev_month")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Tháng trước",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = String.format(Locale.US, "%02d / %04d", monthZeroBased + 1, year),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("heatmap_next_month")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Tháng sau",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Weekday labels (matched 6.dp spacing with matrix below)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DAY_HEADERS.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Heatmap Matrix
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { cell ->
                            if (cell == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val mins = minutesByDate[cell.dateKey] ?: 0
                                val bg = heatmapColor(mins, dailyGoalMinutes, emptyColor)
                                val isSelected = cell.dateKey == selectedDateKey
                                val isToday = cell.dateKey == todayKey
                                val textColor = if (mins > 0) {
                                    Color.White
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(bg)
                                        .then(
                                            when {
                                                isSelected -> Modifier.border(
                                                    2.dp,
                                                    MaterialTheme.colorScheme.onSurface,
                                                    RoundedCornerShape(9.dp)
                                                )
                                                isToday -> Modifier.border(
                                                    1.5.dp,
                                                    MaterialTheme.colorScheme.primary,
                                                    RoundedCornerShape(9.dp)
                                                )
                                                else -> Modifier
                                            }
                                        )
                                        .clickable { onSelectDate(cell.dateKey) }
                                        .testTag("heatmap_day_${cell.dateKey}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${cell.dayNumber}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = if (mins > 0 || isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Minimal intensity legend (swatches only)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(emptyColor, HeatmapLevel1, HeatmapLevel2, HeatmapLevel3, HeatmapLevel4).forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .padding(start = 5.dp)
                            .size(13.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(swatch)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyMiniBarChart(
    minutesByDate: Map<String, Int>,
    dailyGoalMinutes: Int
) {
    val barData = remember(minutesByDate) {
        val cal = Calendar.getInstance()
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
            val mins = minutesByDate[key] ?: 0
            cal.add(Calendar.DAY_OF_YEAR, 1)
            DAY_HEADERS[idx] to mins
        }
    }
    val maxVal = maxOf(dailyGoalMinutes, barData.maxOfOrNull { it.second } ?: 0, 1).toFloat()
    val goalRatio = (dailyGoalMinutes.toFloat() / maxVal).coerceIn(0f, 1f)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val goalLineColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                val goalY = size.height * (1f - goalRatio)
                drawLine(
                    color = goalLineColor,
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dash
                )

                val slotWidth = size.width / 7f
                val barWidth = (slotWidth * 0.44f).coerceAtMost(24.dp.toPx())
                val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                barData.forEachIndexed { i, (_, mins) ->
                    val x = slotWidth * i + (slotWidth - barWidth) / 2f
                    // Track column
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = radius
                    )
                    if (mins > 0) {
                        val frac = (mins.toFloat() / maxVal).coerceIn(0.08f, 1f)
                        val barH = size.height * frac
                        val topY = size.height - barH
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(OrangeGlowBright, primaryColor, OrangeGlowDeep),
                                startY = topY,
                                endY = size.height
                            ),
                            topLeft = Offset(x, topY),
                            size = Size(barWidth, barH),
                            cornerRadius = radius
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                barData.forEach { (label, _) ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun heatmapColor(
    minutes: Int,
    goalMinutes: Int,
    emptyColor: Color
): Color {
    if (minutes <= 0) return emptyColor
    val ratio = minutes.toFloat() / goalMinutes.coerceAtLeast(1).toFloat()
    return when {
        ratio >= 1.0f -> HeatmapLevel4
        ratio >= 0.65f -> HeatmapLevel3
        ratio >= 0.35f -> HeatmapLevel2
        else -> HeatmapLevel1
    }
}

@Composable
private fun CompactStatTile(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconBadgeBox(
                icon = icon,
                tint = tint,
                size = 34.dp,
                iconSize = 18.dp,
                cornerRadius = 11.dp
            )
            Text(
                text = value,
                style = MetricMonoTextStyle.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HistoryLogRow(
    log: WorkoutLog,
    onDelete: () -> Unit
) {
    val accent = workoutCategoryAccent(log.category)
    val timeText = remember(log.createdAtMillis, log.dateKey) {
        if (log.createdAtMillis > 0L) {
            SimpleDateFormat("dd/MM · HH:mm", Locale.US).format(Date(log.createdAtMillis))
        } else {
            formatShortDate(log.dateKey)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_log_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.7f))
            )
            WorkoutThumbnail(
                imagePath = null,
                category = log.category,
                contentDescription = log.title,
                size = 44.dp,
                cornerRadius = 13.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = log.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${log.durationMinutes}p",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    Text(
                        text = "· ${log.caloriesBurned} · $timeText",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_log_${log.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.common_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

private fun formatShortDate(dateKey: String): String {
    val parts = dateKey.split("-")
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else dateKey
}
