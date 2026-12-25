package com.remping.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.remping.app.data.ReminderCategory

object RemPingColors {
    val DeepMidnight = Color(0xFF070A16)
    val MidnightIndigo = Color(0xFF0E142B)
    val SurfaceElevated = Color(0xFF141B38)

    val GlassBorderTop = Color(0x52FFFFFF)
    val GlassBorderBottom = Color(0x14FFFFFF)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFB7C3DC)
    val TextMuted = Color(0xFF7E8BA8)

    val Indigo = Color(0xFF6366F1)
    val Violet = Color(0xFFA78BFA)
    val Cyan = Color(0xFF22D3EE)
    val Teal = Color(0xFF2DD4BF)
    val SoftPink = Color(0xFFF472B6)
    val Coral = Color(0xFFFB7185)
    val Amber = Color(0xFFFBBF24)
    val Emerald = Color(0xFF34D399)
    val OverdueRed = Color(0xFFF87171)
}

fun ReminderCategory.accentColor(): Color = when (this) {
    ReminderCategory.BILL -> RemPingColors.Amber
    ReminderCategory.BIRTHDAY -> RemPingColors.SoftPink
    ReminderCategory.ANNIVERSARY -> RemPingColors.Coral
    ReminderCategory.TASK -> RemPingColors.Cyan
    ReminderCategory.ONE_TIME -> RemPingColors.Teal
    ReminderCategory.FUTURE_ACTIVITY -> RemPingColors.Violet
}

private val RemPingDarkScheme = darkColorScheme(
    primary = RemPingColors.Cyan,
    onPrimary = RemPingColors.DeepMidnight,
    secondary = RemPingColors.Violet,
    onSecondary = RemPingColors.DeepMidnight,
    tertiary = RemPingColors.SoftPink,
    background = RemPingColors.DeepMidnight,
    onBackground = RemPingColors.TextPrimary,
    surface = RemPingColors.MidnightIndigo,
    onSurface = RemPingColors.TextPrimary,
    surfaceVariant = RemPingColors.SurfaceElevated,
    onSurfaceVariant = RemPingColors.TextSecondary,
    error = RemPingColors.OverdueRed
)

private val RemPingTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp,
        color = RemPingColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
        color = RemPingColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = RemPingColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = RemPingColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
        color = RemPingColors.TextSecondary
    )
)

@Composable
fun RemPingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RemPingDarkScheme,
        typography = RemPingTypography,
        content = content
    )
}
