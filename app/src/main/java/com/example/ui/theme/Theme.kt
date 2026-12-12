package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class KantaExtraColors(
    val fanfoldPaper: Color,
    val fanfoldEdge: Color,
    val fanfoldInk: Color,
    val fanfoldInkMuted: Color,
    val perforationLine: Color,
    val perforationSoft: Color,
    val ledBackground: Color,
    val ledAmberDigit: Color,
    val ledEmeraldDigit: Color,
    val ledLabel: Color,
    val pendingContainer: Color,
    val pendingOnContainer: Color,
    val completedContainer: Color,
    val completedOnContainer: Color
)

val LocalKantaExtraColors = staticCompositionLocalOf {
    KantaExtraColors(
        fanfoldPaper = FanfoldPaperCream,
        fanfoldEdge = FanfoldPaperEdge,
        fanfoldInk = FanfoldInk,
        fanfoldInkMuted = FanfoldInkMuted,
        perforationLine = PerforationCrimson,
        perforationSoft = PerforationCrimsonSoft,
        ledBackground = LedBackdrop,
        ledAmberDigit = LedDigitAmber,
        ledEmeraldDigit = LedDigitEmerald,
        ledLabel = LedSubtleText,
        pendingContainer = SignalAmberSoft,
        pendingOnContainer = SignalAmberDark,
        completedContainer = IndustrialEmeraldSoft,
        completedOnContainer = IndustrialEmerald
    )
}

private val LightColorScheme = lightColorScheme(
    primary = SlateNavy,
    onPrimary = Color.White,
    primaryContainer = SlateMist,
    onPrimaryContainer = SlateNavy,
    secondary = SignalAmber,
    onSecondary = Color.White,
    secondaryContainer = SignalAmberSoft,
    onSecondaryContainer = SignalAmberDark,
    tertiary = IndustrialEmerald,
    onTertiary = Color.White,
    tertiaryContainer = IndustrialEmeraldSoft,
    onTertiaryContainer = IndustrialEmerald,
    background = SlateSurfaceLight,
    onBackground = FanfoldInk,
    surface = SlateSurfaceCard,
    onSurface = FanfoldInk,
    surfaceVariant = SlateMist,
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder,
    outlineVariant = SlateMist,
    error = PerforationCrimson,
    onError = Color.White,
    errorContainer = PerforationCrimsonSoft,
    onErrorContainer = PerforationCrimson
)

private val DarkColorScheme = darkColorScheme(
    primary = SignalAmberBright,
    onPrimary = SlateNavy,
    primaryContainer = SlateSteel,
    onPrimaryContainer = DarkOnSurface,
    secondary = IndustrialEmeraldLight,
    onSecondary = SlateNavy,
    secondaryContainer = Color(0xFF113B38),
    onSecondaryContainer = IndustrialEmeraldSoft,
    tertiary = SignalAmberSoft,
    onTertiary = SlateNavy,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = PerforationCrimsonSoft
)

val KantaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KantaParchiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = KantaExtraColors(
        fanfoldPaper = FanfoldPaperCream,
        fanfoldEdge = FanfoldPaperEdge,
        fanfoldInk = FanfoldInk,
        fanfoldInkMuted = FanfoldInkMuted,
        perforationLine = PerforationCrimson,
        perforationSoft = if (darkTheme) Color(0xFF451414) else PerforationCrimsonSoft,
        ledBackground = LedBackdrop,
        ledAmberDigit = LedDigitAmber,
        ledEmeraldDigit = LedDigitEmerald,
        ledLabel = LedSubtleText,
        pendingContainer = if (darkTheme) Color(0xFF452A08) else SignalAmberSoft,
        pendingOnContainer = if (darkTheme) SignalAmberBright else SignalAmberDark,
        completedContainer = if (darkTheme) Color(0xFF0E3734) else IndustrialEmeraldSoft,
        completedOnContainer = if (darkTheme) IndustrialEmeraldLight else IndustrialEmerald
    )

    CompositionLocalProvider(LocalKantaExtraColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = KantaShapes,
            content = content
        )
    }
}
