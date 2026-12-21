package com.gulab.workerbook.ui.theme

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

enum class ThemeAnimation {
    NONE,
    RIVER,
    MUSTARD,
    RAIN,
    PETALS,
    FIREFLIES
}

enum class AppThemeStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val headerColor: Color,
    val swatchBottom: Color,
    val isDark: Boolean,
    val animation: ThemeAnimation = ThemeAnimation.NONE
) {
    // 5 Live Animated Background Themes (header & bottom bar remain solid)
    RIVER("river", "Behta Paani", "Live River Waves", Color(0xFF0E7490), Color(0xFF67E8F9), false, ThemeAnimation.RIVER),
    MUSTARD("mustard", "Sarso Khet", "Swaying Flowers", Color(0xFF2E6B46), Color(0xFFFACC15), false, ThemeAnimation.MUSTARD),
    RAIN("rain", "Halki Baarish", "Live Monsoon Rain", Color(0xFF334155), Color(0xFF94A3B8), false, ThemeAnimation.RAIN),
    PETALS("petals", "Gulab Breeze", "Floating Petals", Color(0xFF9F1239), Color(0xFFFDA4AF), false, ThemeAnimation.PETALS),
    FIREFLIES("fireflies", "Raat Ke Jugnu", "Night Fireflies", Color(0xFF0F172A), Color(0xFFFDE047), true, ThemeAnimation.FIREFLIES),

    // 6 Classic Solid Themes
    NAVY("navy", "Classic Navy", "Original", Color(0xFF1A3A7A), Color(0xFFEFF6FF), false),
    FOREST("forest", "Forest Green", "Calm Sage", Color(0xFF2E6B46), Color(0xFFCFE2CF), false),
    SUNSET("sunset", "Golden Sunset", "Warm Coral", Color(0xFFBE185D), Color(0xFFFDE68A), false),
    SKY("sky", "Sky Breeze", "Fresh Blue", Color(0xFF0369A1), Color(0xFFBAE6FD), false),
    VIOLET("violet", "Royal Violet", "Pastel Pop", Color(0xFF6D28D9), Color(0xFFF5D0FE), false),
    DARK("dark", "Night Sky", "Dark Mode", Color(0xFF0B1938), Color(0xFF1D4ED8), true);

    companion object {
        val animatedThemes: List<AppThemeStyle>
            get() = values().filter { it.animation != ThemeAnimation.NONE }

        val solidThemes: List<AppThemeStyle>
            get() = values().filter { it.animation == ThemeAnimation.NONE }

        fun fromId(id: String?): AppThemeStyle {
            return values().firstOrNull { it.id == id } ?: NAVY
        }
    }
}

private val RiverColors = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF0891B2),
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color.Transparent,
    onBackground = Color(0xFF0F172A),
    surface = CardWhite,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF0F9FF),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFBAE6FD)
)

private val MustardColors = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF9C3),
    onPrimaryContainer = Color(0xFF3F6212),
    secondary = Color(0xFFCA8A04),
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color.Transparent,
    onBackground = Color(0xFF1F2D23),
    surface = CardWhite,
    onSurface = Color(0xFF1F2D23),
    surfaceVariant = Color(0xFFFEFCE8),
    onSurfaceVariant = Color(0xFF4D6B43),
    outline = Color(0xFFD9F99D)
)

private val RainColors = lightColorScheme(
    primary = Color(0xFF0369A1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF1F5F9),
    onPrimaryContainer = Color(0xFF1E293B),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color.Transparent,
    onBackground = Color(0xFF0F172A),
    surface = CardWhite,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

private val PetalsColors = lightColorScheme(
    primary = Color(0xFFBE123C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E6),
    onPrimaryContainer = Color(0xFF881337),
    secondary = Color(0xFFE11D48),
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color.Transparent,
    onBackground = Color(0xFF3B1628),
    surface = CardWhite,
    onSurface = Color(0xFF3B1628),
    surfaceVariant = Color(0xFFFFF1F2),
    onSurfaceVariant = Color(0xFF7F4C60),
    outline = Color(0xFFFECDD3)
)

private val FirefliesColors = darkColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172C54),
    onPrimaryContainer = Color(0xFFFEF08A),
    secondary = Color(0xFFFACC15),
    onSecondary = Color(0xFF0F172A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = Color.Transparent,
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF13203D),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1A294D),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF24355A)
)

private val NavyColors = lightColorScheme(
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
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = TextMuted,
    outline = BorderGray
)

private val ForestColors = lightColorScheme(
    primary = Color(0xFF2E6B46),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF4EC),
    onPrimaryContainer = Color(0xFF1B432B),
    secondary = GreenSuccess,
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color(0xFFF3F7F2),
    onBackground = Color(0xFF1F2D23),
    surface = CardWhite,
    onSurface = Color(0xFF1F2D23),
    surfaceVariant = Color(0xFFF0F5EF),
    onSurfaceVariant = Color(0xFF5C7262),
    outline = Color(0xFFD6E4D6)
)

private val SunsetColors = lightColorScheme(
    primary = Color(0xFFDB2777),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDF2F8),
    onPrimaryContainer = Color(0xFF831843),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color(0xFFFFF7ED),
    onBackground = Color(0xFF3B1628),
    surface = CardWhite,
    onSurface = Color(0xFF3B1628),
    surfaceVariant = Color(0xFFFFF1F2),
    onSurfaceVariant = Color(0xFF86536B),
    outline = Color(0xFFFBD5E3)
)

private val SkyColors = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = GreenSuccess,
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color(0xFFF0F9FF),
    onBackground = Color(0xFF0C2F4A),
    surface = CardWhite,
    onSurface = Color(0xFF0C2F4A),
    surfaceVariant = Color(0xFFECF6FD),
    onSurfaceVariant = Color(0xFF52738C),
    outline = Color(0xFFCCE7F7)
)

private val VioletColors = lightColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E8FF),
    onPrimaryContainer = Color(0xFF4C1D95),
    secondary = Color(0xFF9333EA),
    onSecondary = Color.White,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedSoftBg,
    onErrorContainer = RedDanger,
    background = Color(0xFFF7F4FF),
    onBackground = Color(0xFF2A1847),
    surface = CardWhite,
    onSurface = Color(0xFF2A1847),
    surfaceVariant = Color(0xFFF5F0FF),
    onSurfaceVariant = Color(0xFF6E5A8C),
    outline = Color(0xFFE2D7FA)
)

private val NightColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0A1F44),
    primaryContainer = Color(0xFF172C54),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF4ADE80),
    onSecondary = Color(0xFF052E16),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = Color(0xFF0A1226),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF13203D),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1A294D),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF24355A)
)

@Composable
fun GulabWorkerBookTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.NAVY,
    content: @Composable () -> Unit
) {
    val scheme = when (themeStyle) {
        AppThemeStyle.RIVER -> RiverColors
        AppThemeStyle.MUSTARD -> MustardColors
        AppThemeStyle.RAIN -> RainColors
        AppThemeStyle.PETALS -> PetalsColors
        AppThemeStyle.FIREFLIES -> FirefliesColors
        AppThemeStyle.NAVY -> NavyColors
        AppThemeStyle.FOREST -> ForestColors
        AppThemeStyle.SUNSET -> SunsetColors
        AppThemeStyle.SKY -> SkyColors
        AppThemeStyle.VIOLET -> VioletColors
        AppThemeStyle.DARK -> NightColors
    }
    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
