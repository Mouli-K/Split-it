package com.mouli.splitit.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val SplitItDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFF42ADA4),
    onPrimary = Color(0xFF071A18),
    secondary = Color(0xFF0C8470),
    onSecondary = Color(0xFFF5FFFD),
    tertiary = Color(0xFFC8AB3B),
    onTertiary = Color(0xFF1E1807),
    error = Color(0xFFEF4444),
    background = Color(0xFF0D0E0F),
    onBackground = Color(0xFFF4F7F6),
    surface = Color(0xFF131718),
    onSurface = Color(0xFFF4F7F6),
    surfaceContainer = Color(0xFF171D1E),
    surfaceContainerHigh = Color(0xFF1C2324),
    surfaceContainerHighest = Color(0xFF222A2B),
    outline = Color(0xFF4E5E5B),
    outlineVariant = Color(0xFF24302E),
)

private val SplitItLightScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF0C8470),
    onPrimary = Color(0xFFF6FFFC),
    secondary = Color(0xFF42ADA4),
    onSecondary = Color(0xFF06201D),
    tertiary = Color(0xFFC8AB3B),
    onTertiary = Color(0xFF2E260A),
    error = Color(0xFFD14343),
    background = Color(0xFFF4F7F6),
    onBackground = Color(0xFF0D0E0F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0D0E0F),
    surfaceContainer = Color(0xFFF7FAF9),
    surfaceContainerHigh = Color(0xFFEEF3F1),
    surfaceContainerHighest = Color(0xFFE6ECEA),
    outline = Color(0xFFD9DDE3),
    outlineVariant = Color(0xFFC8D2CE),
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
    content: @Composable () -> Unit,
) {
    val scheme = if (themeMode == ThemeMode.DARK) SplitItDarkScheme else SplitItLightScheme
    SplitItColors.update(themeMode)
    MaterialTheme(
        colorScheme = scheme,
        typography = SplitItTypography,
        content = content,
    )
}

object SplitItColors {
    var Card: Color = Color(0xFF171D1E)
        private set
    var CardMuted: Color = Color(0xFF131718)
        private set
    var Border: Color = Color(0xFF24302E)
        private set
    var TextMuted: Color = Color(0xFFAAB9B0)
        private set
    var Positive: Color = Color(0xFF54A448)
        private set
    var Negative: Color = Color(0xFFEF4444)
        private set
    var Primary: Color = Color(0xFF42ADA4)
        private set
    var Accent: Color = Color(0xFFC8AB3B)
        private set
    var BackdropTop: Color = Color(0xFF0D0E0F)
        private set
    var BackdropBottom: Color = Color(0xFF091312)
        private set

    fun update(themeMode: ThemeMode) {
        if (themeMode == ThemeMode.DARK) {
            Card = Color(0xFF171D1E)
            CardMuted = Color(0xFF131718)
            Border = Color(0xFF24302E)
            TextMuted = Color(0xFFAAB9B0)
            Positive = Color(0xFF54A448)
            Negative = Color(0xFFEF4444)
            Primary = Color(0xFF42ADA4)
            Accent = Color(0xFFC8AB3B)
            BackdropTop = Color(0xFF0D0E0F)
            BackdropBottom = Color(0xFF091312)
        } else {
            Card = Color(0xFFFFFFFF)
            CardMuted = Color(0xFFF2F6F4)
            Border = Color(0xFFD9DDE3)
            TextMuted = Color(0xFF4E5E5B)
            Positive = Color(0xFF54A448)
            Negative = Color(0xFFD14343)
            Primary = Color(0xFF0C8470)
            Accent = Color(0xFFC8AB3B)
            BackdropTop = Color(0xFFF4F7F6)
            BackdropBottom = Color(0xFFE8EFEC)
        }
    }
}
