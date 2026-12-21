package com.example.ui.theme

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
data class GlassTokens(
    val isDark: Boolean,
    val panelTop: Color,
    val panelBottom: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val highlightPill: Color,
    val subtleText: Color,
    val auroraEmerald: Color,
    val auroraGold: Color,
    val auroraSapphire: Color,
    val canvasBase: Color
)

private val AmoledTokens = GlassTokens(
    isDark = true,
    panelTop = AmoledSurface,
    panelBottom = AmoledSurface,
    borderTop = AmoledBorder,
    borderBottom = AmoledBorder,
    highlightPill = EmeraldGlow.copy(alpha = 0.14f),
    subtleText = TextLightSecondary,
    auroraEmerald = Color.Transparent,
    auroraGold = Color.Transparent,
    auroraSapphire = Color.Transparent,
    canvasBase = AmoledBlack
)

private val MatteLightTokens = GlassTokens(
    isDark = false,
    panelTop = MatteLightSurface,
    panelBottom = MatteLightSurface,
    borderTop = MatteLightBorder,
    borderBottom = MatteLightBorder,
    highlightPill = EmeraldDeep.copy(alpha = 0.12f),
    subtleText = TextDarkSecondary,
    auroraEmerald = Color.Transparent,
    auroraGold = Color.Transparent,
    auroraSapphire = Color.Transparent,
    canvasBase = MatteLightBg
)

val LocalGlassTokens = staticCompositionLocalOf { AmoledTokens }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = Color(0xFF041F0E),
    primaryContainer = Color(0xFF0C2B18),
    onPrimaryContainer = Color(0xFFBBF7D0),
    secondary = SovereignGold,
    onSecondary = Color(0xFF231600),
    secondaryContainer = Color(0xFF2D2105),
    onSecondaryContainer = Color(0xFFFEF08A),
    tertiary = SapphireMist,
    onTertiary = Color(0xFF062033),
    background = AmoledBlack,
    onBackground = TextLightPrimary,
    surface = AmoledSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = AmoledSurfaceElevated,
    onSurfaceVariant = TextLightSecondary,
    error = CoralAlert,
    onError = Color.White,
    outline = AmoledBorder,
    outlineVariant = AmoledSurfaceHigh
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCFCE7),
    onPrimaryContainer = Color(0xFF14532D),
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    background = MatteLightBg,
    onBackground = TextDarkPrimary,
    surface = MatteLightSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = MatteLightSurfaceVariant,
    onSurfaceVariant = TextDarkSecondary,
    error = Color(0xFFDC2626),
    onError = Color.White,
    outline = MatteLightBorder,
    outlineVariant = MatteLightSurfaceVariant
)

val MonarchShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun MonarchTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val tokens = if (darkTheme) AmoledTokens else MatteLightTokens

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MonarchTypography,
            shapes = MonarchShapes,
            content = content
        )
    }
}
