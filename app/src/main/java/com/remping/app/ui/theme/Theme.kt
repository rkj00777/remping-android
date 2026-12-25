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
    // Deep matte obsidian & smoked slate surfaces
    val DeepMidnight = Color(0xFF07090E)
    val MidnightIndigo = Color(0xFF0D111A)
    val SurfaceElevated = Color(0xFF141926)

    // Hairline glass borders
    val GlassBorderTop = Color(0x26FFFFFF)
    val GlassBorderBottom = Color(0x08FFFFFF)

    // Crisp editorial text hierarchy
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    // Restrained, desaturated editorial accents
    val Indigo = Color(0xFF7C8DB5)
    val Violet = Color(0xFFA59EC9)
    val Cyan = Color(0xFF93C5FD)       // Cool silver-blue primary accent
    val Teal = Color(0xFF7FB3A8)       // Muted sage-teal
    val SoftPink = Color(0xFFCFA0B2)   // Muted rose quartz
    val Coral = Color(0xFFCC9999)      // Muted dusty rose
    val Amber = Color(0xFFD4B483)      // Warm champagne sand
    val Emerald = Color(0xFF7EB89E)    // Muted sage green
    val OverdueRed = Color(0xFFD97B7B) // Muted terracotta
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
    tertiary = RemPingColors.Amber,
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
        fontSize = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.6).sp,
        color = RemPingColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
        color = RemPingColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.1).sp,
        color = RemPingColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 18.sp,
        color = RemPingColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp,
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
