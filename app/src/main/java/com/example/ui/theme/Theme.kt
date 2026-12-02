package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PulseDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = DeepVoid,
    primaryContainer = ElectricBlueDark,
    onPrimaryContainer = TextPure,
    secondary = NeonPurple,
    onSecondary = TextPure,
    secondaryContainer = NeonPurpleDark,
    onSecondaryContainer = TextPure,
    tertiary = HotPink,
    onTertiary = TextPure,
    background = DeepVoid,
    onBackground = TextPure,
    surface = ObsidianSurface,
    onSurface = TextPure,
    surfaceVariant = MidnightNavy,
    onSurfaceVariant = TextMuted,
    outline = GlassStroke,
    error = DangerRed,
    onError = TextPure,
)

private val PulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PulseBlocksTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PulseDarkColorScheme,
        typography = PulseTypography,
        shapes = PulseShapes,
        content = content,
    )
}
