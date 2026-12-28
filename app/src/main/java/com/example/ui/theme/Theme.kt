package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = PureWhite,
    primaryContainer = NavyContainer,
    onPrimaryContainer = MidnightNavy,
    secondary = LiveAmber,
    onSecondary = InkCharcoal,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = OnAmberContainer,
    tertiary = SignalEmerald,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WarmChalk,
    onBackground = InkCharcoal,
    surface = PureWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SoftSlate,
    onSurfaceVariant = BodySlate,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = ColorTokens.SurfaceLow,
    surfaceContainer = SoftSlate,
    surfaceContainerHigh = ColorTokens.SurfaceHigh,
    surfaceContainerHighest = HairlineSlate,
    outline = HairlineSlate,
    outlineVariant = ColorTokens.OutlineSoft,
    error = DangerCrimson,
    onError = PureWhite,
    errorContainer = DangerContainer,
    onErrorContainer = DangerCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightAmber,
    onPrimary = InkCharcoal,
    primaryContainer = DarkNavyContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = LiveAmber,
    onSecondary = InkCharcoal,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = BrightAmber,
    tertiary = SignalEmerald,
    onTertiary = InkCharcoal,
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = SignalEmerald,
    background = ObsidianBg,
    onBackground = DarkTextPrimary,
    surface = ObsidianSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianElevated,
    surfaceContainerHigh = ColorTokens.DarkHigh,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = ColorTokens.DarkOutlineSoft,
    error = DangerCrimson,
    onError = PureWhite,
    errorContainer = ColorTokens.DarkErrorContainer,
    onErrorContainer = ColorTokens.DarkOnError
)

private object ColorTokens {
    val SurfaceLow = androidx.compose.ui.graphics.Color(0xFFF5F7FA)
    val SurfaceHigh = androidx.compose.ui.graphics.Color(0xFFEAEEF4)
    val OutlineSoft = androidx.compose.ui.graphics.Color(0xFFCBD5E1)
    val DarkHigh = androidx.compose.ui.graphics.Color(0xFF21334F)
    val DarkOutlineSoft = androidx.compose.ui.graphics.Color(0xFF1E2D45)
    val DarkErrorContainer = androidx.compose.ui.graphics.Color(0xFF4C1111)
    val DarkOnError = androidx.compose.ui.graphics.Color(0xFFFCA5A5)
}

val VoltCareShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VoltCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VoltCareTypography,
        shapes = VoltCareShapes,
        content = content
    )
}
