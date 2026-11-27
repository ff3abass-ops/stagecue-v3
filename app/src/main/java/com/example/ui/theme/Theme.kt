package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StageDarkColorScheme = darkColorScheme(
    primary = StageAmberPrimary,
    onPrimary = StageObsidian,
    primaryContainer = StageAmberContainer,
    onPrimaryContainer = StageAmberBright,
    secondary = StageCyanSecondary,
    onSecondary = StageObsidian,
    secondaryContainer = StageCyanContainer,
    onSecondaryContainer = StageCyanSecondary,
    tertiary = StageVioletMood,
    onTertiary = StageObsidian,
    background = StageObsidian,
    onBackground = StageTextPrimary,
    surface = StageConsoleSurface,
    onSurface = StageTextPrimary,
    surfaceVariant = StageCardSurface,
    onSurfaceVariant = StageTextSecondary,
    surfaceContainerLow = StageConsoleSurface,
    surfaceContainer = StageCardSurface,
    surfaceContainerHigh = StageCardElevated,
    outline = StageBorderSubtle,
    outlineVariant = StageBorderSubtle,
    error = StageCrimsonStop,
    onError = StageTextPrimary,
    errorContainer = StageCrimsonDark,
    onErrorContainer = StageCrimsonStop
)

val StageShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun StageCueTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StageDarkColorScheme,
        typography = StageTypography,
        shapes = StageShapes,
        content = content
    )
}
