package com.mouli.splitit.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LocalUiScale = staticCompositionLocalOf { 1.0f }

@Composable
fun Dp.scaled(): Dp = this * LocalUiScale.current

private val SplitItDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD), // Soft blue
    onPrimary = Color(0xFF1E3A8A),
    secondary = Color(0xFFC084FC), // Soft purple
    onSecondary = Color(0xFF3B0764),
    tertiary = Color(0xFFFDE047), // Soft yellow
    onTertiary = Color(0xFF422006),
    error = Color(0xFFF87171),
    background = Color(0xFF0F172A), // Slate 900
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF1E293B), // Slate 800
    onSurface = Color(0xFFF1F5F9),
    surfaceContainer = Color(0xFF334155),
    surfaceContainerHigh = Color(0xFF475569),
    surfaceContainerHighest = Color(0xFF64748B),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFF475569),
)

private val SplitItLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF3B82F6), // Blue 500
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF8B5CF6), // Violet 500
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFF59E0B), // Amber 500
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFEF4444),
    background = Color(0xFFF8FAFC), // Slate 50
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFE2E8F0),
)

private val SplitItTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Black, fontSize = 48.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 10.sp),
)

@Composable
fun SplitItTheme(
    themeMode: ThemeMode,
    uiScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val scheme = if (themeMode == ThemeMode.DARK) SplitItDarkScheme else SplitItLightScheme
    SplitItColors.update(themeMode)
    CompositionLocalProvider(LocalUiScale provides uiScale) {
        MaterialTheme(
            colorScheme = scheme,
            typography = SplitItTypography,
            content = content,
        )
    }
}

object SplitItColors {
    var Card: Color = Color(0xFF1E293B)
        private set
    var CardMuted: Color = Color(0xFF0F172A)
        private set
    var Border: Color = Color(0xFF334155)
        private set
    var TextMuted: Color = Color(0xFF94A3B8)
        private set
    var Positive: Color = Color(0xFF10B981) // Emerald 500
        private set
    var Negative: Color = Color(0xFFEF4444) // Red 500
        private set
    var Primary: Color = Color(0xFF3B82F6) // Blue 500
        private set
    var Secondary: Color = Color(0xFF8B5CF6) // Violet 500
        private set
    var Accent: Color = Color(0xFFF59E0B) // Amber 500
        private set
    var BackdropTop: Color = Color(0xFF0F172A)
        private set
    var BackdropBottom: Color = Color(0xFF1E293B)
        private set

    fun update(themeMode: ThemeMode) {
        if (themeMode == ThemeMode.DARK) {
            Card = Color(0xFF1E293B)
            CardMuted = Color(0xFF0F172A)
            Border = Color(0xFF334155)
            TextMuted = Color(0xFF94A3B8)
            Positive = Color(0xFF10B981)
            Negative = Color(0xFFEF4444)
            Primary = Color(0xFF93C5FD)
            Secondary = Color(0xFFC084FC)
            Accent = Color(0xFFFDE047)
            BackdropTop = Color(0xFF020617) // Slate 950
            BackdropBottom = Color(0xFF0F172A) // Slate 900
        } else {
            Card = Color(0xFFFFFFFF)
            CardMuted = Color(0xFFF1F5F9)
            Border = Color(0xFFE2E8F0)
            TextMuted = Color(0xFF64748B)
            Positive = Color(0xFF059669) // Emerald 600
            Negative = Color(0xFFDC2626) // Red 600
            Primary = Color(0xFF2563EB)
            Secondary = Color(0xFF8B5CF6)
            Accent = Color(0xFFD97706) // Amber 600
            BackdropTop = Color(0xFFF8FAFC) // Slate 50
            BackdropBottom = Color(0xFFF1F5F9) // Slate 100
        }
    }
}
