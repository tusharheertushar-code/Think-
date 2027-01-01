package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ClipSparkColorScheme = darkColorScheme(
    primary = CreatorCrimson,
    onPrimary = OnCreatorCrimson,
    primaryContainer = CreatorCrimsonContainer,
    onPrimaryContainer = StudioTextPrimary,
    secondary = StudioViolet,
    onSecondary = OnStudioViolet,
    secondaryContainer = StudioVioletContainer,
    onSecondaryContainer = StudioViolet,
    tertiary = SparkGold,
    onTertiary = StudioObsidian,
    tertiaryContainer = SparkGoldContainer,
    onTertiaryContainer = SparkGold,
    background = StudioObsidian,
    onBackground = StudioTextPrimary,
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioCard,
    onSurfaceVariant = StudioTextMuted,
    surfaceContainerLowest = StudioObsidian,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioCard,
    surfaceContainerHigh = StudioCardHigh,
    surfaceContainerHighest = StudioOutline,
    outline = StudioOutline,
    outlineVariant = StudioOutline,
    error = ScoreRed,
)

val ClipSparkShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun ClipSparkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClipSparkColorScheme,
        typography = Typography,
        shapes = ClipSparkShapes,
        content = content,
    )
}
