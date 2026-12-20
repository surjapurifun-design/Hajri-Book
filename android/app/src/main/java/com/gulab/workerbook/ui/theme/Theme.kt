package com.gulab.workerbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NavyPrimary = Color(0xFF1A3A7A)
val NavyDark = Color(0xFF102A5E)
val BlueLightBg = Color(0xFFEFF6FF)
val MonthBarBg = Color(0xFFF0F4FF)
val AppBackground = Color(0xFFF4F6F9)
val CardWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1F2937)
val TextMuted = Color(0xFF6B7280)
val BorderGray = Color(0xFFE5E7EB)
val AbsentBorderGray = Color(0xFFD1D5DB)
val GreenSuccess = Color(0xFF16A34A)
val GreenSoftBg = Color(0xFFDCFCE7)
val GreenSoftText = Color(0xFF166534)
val GreenSoftBorder = Color(0xFFBBF7D0)
val RedDanger = Color(0xFFDC2626)
val RedSoftBg = Color(0xFFFEE2E2)
val RedSoftBorder = Color(0xFFFECACA)
val AmberHighlight = Color(0xFFB45309)

private val LightColors = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = BlueLightBg,
    onPrimaryContainer = NavyDark,
    secondary = GreenSuccess,
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF9FAFB),
    onSurfaceVariant = TextMuted,
    outline = BorderGray
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0A1F44),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFF4ADE80),
    onSecondary = Color(0xFF052E16),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF273449),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155)
)

@Composable
fun GulabWorkerBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
