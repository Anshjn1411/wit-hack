package dev.ansh.withack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Brand palette: Rose → Coral → Emergency Red ──────────────
val EmergencyRed     = Color(0xFFD32F2F)
val DeepRed          = Color(0xFFB71C1C)
val CoralRed         = Color(0xFFEF5350)
val SoftRose         = Color(0xFFFCE4EC)
val WarmRose         = Color(0xFFF8BBD0)
val LightCoral       = Color(0xFFFFCDD2)
val ConfirmGreen     = Color(0xFF43A047)
val SoftGreen        = Color(0xFFE8F5E9)
val PureWhite        = Color(0xFFFFFFFF)
val SnowWhite        = Color(0xFFFAFAFC)
val CardWhite        = Color(0xFFFFFFFF)
val TextPrimary      = Color(0xFF1A1A2E)
val TextSecondary    = Color(0xFF6B7280)
val TextMuted        = Color(0xFF9CA3AF)
val DividerGray      = Color(0xFFE5E7EB)

// Pastel card backgrounds
val PastelRose       = Color(0xFFFFF0F3)
val PastelBlue       = Color(0xFFEFF6FF)
val PastelAmber      = Color(0xFFFFF8E1)
val PastelGreen      = Color(0xFFF0FFF4)
val PastelLavender   = Color(0xFFF3E8FF)

private val LightColorScheme = lightColorScheme(
    primary            = EmergencyRed,
    onPrimary          = PureWhite,
    primaryContainer   = LightCoral,
    onPrimaryContainer = DeepRed,
    secondary          = CoralRed,
    onSecondary        = PureWhite,
    secondaryContainer = WarmRose,
    onSecondaryContainer = DeepRed,
    tertiary           = ConfirmGreen,
    onTertiary         = PureWhite,
    error              = DeepRed,
    onError            = PureWhite,
    background         = SnowWhite,
    onBackground       = TextPrimary,
    surface            = CardWhite,
    onSurface          = TextPrimary,
    surfaceVariant     = SoftRose,
    onSurfaceVariant   = TextSecondary,
    outline            = DividerGray
)

private val DarkColorScheme = darkColorScheme(
    primary            = CoralRed,
    onPrimary          = Color(0xFF1A1A2E),
    primaryContainer   = DeepRed,
    onPrimaryContainer = LightCoral,
    secondary          = Color(0xFFEF9A9A),
    onSecondary        = Color(0xFF410002),
    error              = Color(0xFFEF9A9A),
    onError            = Color(0xFF690005),
    background         = Color(0xFF0F0F1A),
    onBackground       = Color(0xFFF0F0F5),
    surface            = Color(0xFF1A1A2E),
    onSurface          = Color(0xFFF0F0F5),
    surfaceVariant     = Color(0xFF2A1A2E),
    onSurfaceVariant   = Color(0xFFB0A0B5),
    outline            = Color(0xFF4A4A5A)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight  = FontWeight.Bold,
        fontSize    = 30.sp,
        lineHeight  = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight  = FontWeight.Bold,
        fontSize    = 24.sp,
        lineHeight  = 32.sp
    ),
    headlineSmall = TextStyle(
        fontWeight  = FontWeight.SemiBold,
        fontSize    = 20.sp,
        lineHeight  = 28.sp
    ),
    titleLarge = TextStyle(
        fontWeight  = FontWeight.SemiBold,
        fontSize    = 18.sp,
        lineHeight  = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight  = FontWeight.SemiBold,
        fontSize    = 15.sp,
        lineHeight  = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontWeight  = FontWeight.Medium,
        fontSize    = 13.sp,
        lineHeight  = 18.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontWeight  = FontWeight.Normal,
        fontSize    = 16.sp,
        lineHeight  = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight  = FontWeight.Normal,
        fontSize    = 14.sp,
        lineHeight  = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight  = FontWeight.Normal,
        fontSize    = 12.sp,
        lineHeight  = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight  = FontWeight.Medium,
        fontSize    = 11.sp,
        lineHeight  = 16.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun BioShieldTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography  = AppTypography,
        content     = content
    )
}
