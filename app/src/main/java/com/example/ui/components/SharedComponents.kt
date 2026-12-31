package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.WorkoutCategory
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.CardBorderLight
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.io.File

fun workoutCategoryIcon(category: WorkoutCategory): ImageVector = when (category) {
    WorkoutCategory.FULL_BODY -> Icons.Filled.FitnessCenter
    WorkoutCategory.CARDIO -> Icons.AutoMirrored.Filled.DirectionsRun
    WorkoutCategory.CORE -> Icons.Filled.Bolt
    WorkoutCategory.STRETCH -> Icons.Filled.SelfImprovement
}

@Composable
fun workoutCategoryAccent(category: WorkoutCategory): Color = when (category) {
    WorkoutCategory.CARDIO -> MaterialTheme.colorScheme.primary
    WorkoutCategory.STRETCH -> MaterialTheme.colorScheme.secondary
    WorkoutCategory.CORE -> MaterialTheme.colorScheme.tertiary
    WorkoutCategory.FULL_BODY -> MaterialTheme.colorScheme.onSurface
}

@Composable
fun subtleCardBorderColor(): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) CardBorderDark else CardBorderLight
}

@Composable
fun WorkoutThumbnail(
    imagePath: String?,
    category: WorkoutCategory,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    cornerRadius: Dp = 14.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val file = imagePath?.let { File(it) }
    if (file != null && file.exists()) {
        AsyncImage(
            model = file,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
        )
    } else {
        val accent = workoutCategoryAccent(category)
        val baseContainer = when (category) {
            WorkoutCategory.CARDIO -> MaterialTheme.colorScheme.primaryContainer
            WorkoutCategory.STRETCH -> MaterialTheme.colorScheme.secondaryContainer
            WorkoutCategory.CORE -> MaterialTheme.colorScheme.tertiaryContainer
            WorkoutCategory.FULL_BODY -> MaterialTheme.colorScheme.surfaceContainerHigh
        }
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            baseContainer,
                            baseContainer.copy(alpha = 0.6f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = accent.copy(alpha = 0.22f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = workoutCategoryIcon(category),
                contentDescription = contentDescription,
                tint = accent,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@Composable
fun IconBadgeBox(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = tint.copy(alpha = 0.14f),
    size: Dp = 36.dp,
    iconSize: Dp = 19.dp,
    cornerRadius: Dp = 11.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .border(1.dp, tint.copy(alpha = 0.18f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun CompactMetricChip(
    icon: ImageVector,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
    useMono: Boolean = true
) {
    Surface(
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.18f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = if (useMono) JetBrainsMonoFontFamily else MaterialTheme.typography.labelSmall.fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = if (useMono) "tnum" else null
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
