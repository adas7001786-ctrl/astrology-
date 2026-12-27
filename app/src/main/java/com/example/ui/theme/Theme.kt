package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CelestialLightColorScheme = lightColorScheme(
    primary = AntiqueGold,
    onPrimary = Color.White,
    primaryContainer = RoyalPlum,
    onPrimaryContainer = BrightGold,
    secondary = SaffronFlame,
    onSecondary = Color.White,
    secondaryContainer = SoftAura,
    onSecondaryContainer = StarlightCream,
    tertiary = CelestialTeal,
    onTertiary = Color.White,
    tertiaryContainer = SoftAura,
    onTertiaryContainer = StarlightCream,
    background = VoidIndigo,
    onBackground = StarlightCream,
    surface = MidnightNavy,
    onSurface = StarlightCream,
    surfaceVariant = SoftAura,
    onSurfaceVariant = MoonSilver,
    surfaceContainerLowest = MidnightNavy,
    surfaceContainerLow = VoidIndigo,
    surfaceContainer = SoftAura,
    surfaceContainerHigh = RoyalPlum,
    surfaceContainerHighest = ParchmentSurface,
    outline = SubtleGoldBorder,
    outlineVariant = SubtleIndigoBorder,
    error = DoshaCoral,
    onError = Color.White
)

val JyotishShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun JyotishVedaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CelestialLightColorScheme,
        typography = JyotishTypography,
        shapes = JyotishShapes,
        content = content
    )
}
