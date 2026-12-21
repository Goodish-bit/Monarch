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

private val DarkGlassTokens = GlassTokens(
    isDark = true,
    panelTop = Color.White.copy(alpha = 0.105f),
    panelBottom = Color.White.copy(alpha = 0.04f),
    borderTop = Color.White.copy(alpha = 0.28f),
    borderBottom = Color.White.copy(alpha = 0.07f),
    highlightPill = Color(0xFF34D399).copy(alpha = 0.18f),
    subtleText = TextLightSecondary,
    auroraEmerald = Color(0xFF10B981).copy(alpha = 0.22f),
    auroraGold = Color(0xFFF59E0B).copy(alpha = 0.13f),
    auroraSapphire = Color(0xFF3B82F6).copy(alpha = 0.14f),
    canvasBase = ObsidianBg
)

private val LightGlassTokens = GlassTokens(
    isDark = false,
    panelTop = Color.White.copy(alpha = 0.86f),
    panelBottom = Color.White.copy(alpha = 0.62f),
    borderTop = Color.White.copy(alpha = 0.96f),
    borderBottom = Color(0xFF0F172A).copy(alpha = 0.10f),
    highlightPill = Color(0xFF059669).copy(alpha = 0.14f),
    subtleText = TextDarkSecondary,
    auroraEmerald = Color(0xFF10B981).copy(alpha = 0.16f),
    auroraGold = Color(0xFFF59E0B).copy(alpha = 0.11f),
    auroraSapphire = Color(0xFF3B82F6).copy(alpha = 0.12f),
    canvasBase = AlabasterBg
)

val LocalGlassTokens = staticCompositionLocalOf { DarkGlassTokens }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGlow,
    onPrimary = Color(0xFF04261B),
    primaryContainer = Color(0xFF0F3B2E),
    onPrimaryContainer = Color(0xFFB5F7DC),
    secondary = SovereignGold,
    onSecondary = Color(0xFF2B1A00),
    secondaryContainer = Color(0xFF42310E),
    onSecondaryContainer = Color(0xFFFEE5A8),
    tertiary = SapphireMist,
    onTertiary = Color(0xFF082247),
    background = ObsidianBg,
    onBackground = TextLightPrimary,
    surface = ObsidianSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextLightSecondary,
    error = CoralAlert,
    onError = Color(0xFF3B0909),
    outline = Color.White.copy(alpha = 0.16f)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = GoldDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF2563EB),
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = TextDarkPrimary,
    surface = AlabasterSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = TextDarkSecondary,
    error = Color(0xFFDC2626),
    onError = Color.White,
    outline = Color(0xFF0F172A).copy(alpha = 0.14f)
)

val MonarchShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MonarchTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glass = if (darkTheme) DarkGlassTokens else LightGlassTokens

    CompositionLocalProvider(LocalGlassTokens provides glass) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MonarchTypography,
            shapes = MonarchShapes,
            content = content
        )
    }
}
