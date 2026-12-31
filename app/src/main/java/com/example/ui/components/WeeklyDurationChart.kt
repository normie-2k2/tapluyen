package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrangeGlowBright
import com.example.ui.theme.OrangeGlowDeep
import java.util.Calendar
import java.util.Locale

private val WEEK_SHORT_LABELS = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

@Composable
fun WeeklyDurationChart(
    minutesByDate: Map<String, Int>,
    modifier: Modifier = Modifier,
    barMaxHeight: Dp = 96.dp,
    tag: String = "weekly_duration_chart"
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

    val dayMinutes = weekDays.map { (_, key, _) -> minutesByDate[key] ?: 0 }
    val weeklyTotal = dayMinutes.sum()
    val activeDays = dayMinutes.count { it > 0 }
    val peakMinutes = dayMinutes.maxOrNull() ?: 0
    val maxScale = maxOf(peakMinutes, 10)
    val primaryColor = MaterialTheme.colorScheme.primary

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, subtleCardBorderColor()),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        text = "$activeDays/7 ngày",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = if (peakMinutes > 0) "Đỉnh ${peakMinutes}p" else "Tuần này",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Duration labels row
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekDays.forEachIndexed { idx, (_, _, isToday) ->
                        val mins = dayMinutes[idx]
                        val isPeak = peakMinutes > 0 && mins == peakMinutes
                        Text(
                            text = "${mins}p",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (mins > 0 || isToday) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = when {
                                isPeak -> primaryColor
                                mins > 0 -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 7-day bars scaled strictly by real weekly training duration
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barMaxHeight)
                ) {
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
                            val isPeak = peakMinutes > 0 && mins == peakMinutes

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
                                                        colors = if (isPeak || isToday) {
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
