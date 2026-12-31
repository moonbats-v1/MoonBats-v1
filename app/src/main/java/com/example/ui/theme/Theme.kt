package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MoonbatsColorScheme = darkColorScheme(
    primary = BloodCrimson,
    onPrimary = MoonSilver,
    primaryContainer = BloodContainer,
    onPrimaryContainer = BloodBright,
    secondary = StormViolet,
    onSecondary = VoidMidnight,
    secondaryContainer = StormVioletDark,
    onSecondaryContainer = StormVioletLight,
    tertiary = RelicAmber,
    onTertiary = VoidMidnight,
    background = VoidMidnight,
    onBackground = MoonSilver,
    surface = CavernIndigo,
    onSurface = MoonSilver,
    surfaceVariant = CavernSlate,
    onSurfaceVariant = MoonMuted,
    surfaceContainerLowest = VoidMidnight,
    surfaceContainerLow = CavernIndigo,
    surfaceContainer = CavernSlate,
    surfaceContainerHigh = CavernElevated,
    surfaceContainerHighest = ColorBridge.ElevatedHighest,
    outline = CavernOutline,
    outlineVariant = CavernElevated,
    error = BloodBright,
    onError = VoidMidnight,
)

private object ColorBridge {
    val ElevatedHighest = androidx.compose.ui.graphics.Color(0xFF31275B)
}

private val MoonbatsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MoonbatsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MoonbatsColorScheme,
        typography = MoonbatsTypography,
        shapes = MoonbatsShapes,
        content = content,
    )
}
