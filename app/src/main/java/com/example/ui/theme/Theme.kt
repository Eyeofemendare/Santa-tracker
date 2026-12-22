package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SantaColorScheme = darkColorScheme(
    primary = LanternGold,
    onPrimary = ArcticMidnight,
    primaryContainer = LanternGoldContainer,
    onPrimaryContainer = LanternGold,
    secondary = CranberryRed,
    onSecondary = FrostCream,
    secondaryContainer = CranberryContainer,
    onSecondaryContainer = FrostCream,
    tertiary = AuroraTeal,
    onTertiary = ArcticMidnight,
    tertiaryContainer = AuroraContainer,
    onTertiaryContainer = AuroraTeal,
    background = ArcticMidnight,
    onBackground = FrostCream,
    surface = ArcticDeepSurface,
    onSurface = FrostCream,
    surfaceVariant = ArcticCardSurface,
    onSurfaceVariant = FrostSoft,
    surfaceContainerLowest = ArcticMidnight,
    surfaceContainerLow = ArcticDeepSurface,
    surfaceContainer = ArcticCardSurface,
    surfaceContainerHigh = ArcticCardElevated,
    surfaceContainerHighest = ArcticBorder,
    outline = ArcticBorder,
    outlineVariant = ArcticCardElevated,
    error = CranberryRed,
    onError = FrostCream
)

val SantaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SantaTrackerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SantaColorScheme,
        typography = AppTypography,
        shapes = SantaShapes,
        content = content
    )
}
