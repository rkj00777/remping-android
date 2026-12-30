package com.remping.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.ReminderCategory

@Immutable
data class RemPingPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val secondarySurface: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val hairlineBorder: Color,
    val champagneGold: Color,
    val steelBlue: Color,
    val sageGreen: Color,
    val softAmber: Color,
    val mutedRed: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val onAccent: Color
)

val DarkRemPingPalette = RemPingPalette(
    isDark = true,
    background = Color(0xFF0B0C10),
    surface = Color(0xFF13151B),
    secondarySurface = Color(0xFF1B1E27),
    glassSurface = Color(0xD9151821),
    glassBorder = Color(0x24FFFFFF),
    hairlineBorder = Color(0xFF252934),
    champagneGold = Color(0xFFC8AD7F),
    steelBlue = Color(0xFF6E859E),
    sageGreen = Color(0xFF6F9E84),
    softAmber = Color(0xFFC89B54),
    mutedRed = Color(0xFFB86B6B),
    textPrimary = Color(0xFFF3F1EC),
    textSecondary = Color(0xFF949AA6),
    textMuted = Color(0xFF636875),
    onAccent = Color(0xFF0B0C10)
)

val LightRemPingPalette = RemPingPalette(
    isDark = false,
    background = Color(0xFFF7F5F0),
    surface = Color(0xFFFFFFFF),
    secondarySurface = Color(0xFFEFECE5),
    glassSurface = Color(0xE8FFFFFF),
    glassBorder = Color(0xFFDAD5CA),
    hairlineBorder = Color(0xFFE4E0D7),
    champagneGold = Color(0xFFA3844E),
    steelBlue = Color(0xFF4E6882),
    sageGreen = Color(0xFF4E7E63),
    softAmber = Color(0xFFA87B32),
    mutedRed = Color(0xFFA84E4E),
    textPrimary = Color(0xFF181A1F),
    textSecondary = Color(0xFF5D626E),
    textMuted = Color(0xFF8C919E),
    onAccent = Color(0xFFFFFFFF)
)

object RemPingSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

object RemPingShapes {
    val small = RoundedCornerShape(10.dp)
    val medium = RoundedCornerShape(14.dp)
    val large = RoundedCornerShape(18.dp)
    val pill = RoundedCornerShape(50)
}

object RemPingMotion {
    val easeOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    fun <T> standardTween() = tween<T>(durationMillis = 220, easing = easeOut)
    fun <T> gentleSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}

val LocalRemPingPalette = staticCompositionLocalOf { DarkRemPingPalette }

object RemPingThemeTokens {
    val colors: RemPingPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalRemPingPalette.current
}

fun ReminderCategory.subtleAccent(palette: RemPingPalette): Color = when (this) {
    ReminderCategory.BILL -> palette.champagneGold
    ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> palette.softAmber
    ReminderCategory.TASK, ReminderCategory.ONE_TIME -> palette.steelBlue
    ReminderCategory.FUTURE_ACTIVITY -> palette.sageGreen
}

@Composable
fun RemPingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val targetPalette = if (darkTheme) DarkRemPingPalette else LightRemPingPalette

    // Smooth theme transitions between light and dark modes
    val bg = animateColorAsState(targetPalette.background, RemPingMotion.standardTween(), label = "bg").value
    val surface = animateColorAsState(targetPalette.surface, RemPingMotion.standardTween(), label = "surface").value
    val secondary = animateColorAsState(targetPalette.secondarySurface, RemPingMotion.standardTween(), label = "sec").value
    val textPrimary = animateColorAsState(targetPalette.textPrimary, RemPingMotion.standardTween(), label = "tp").value
    val textSecondary = animateColorAsState(targetPalette.textSecondary, RemPingMotion.standardTween(), label = "ts").value

    val animatedPalette = targetPalette.copy(
        background = bg,
        surface = surface,
        secondarySurface = secondary,
        textPrimary = textPrimary,
        textSecondary = textSecondary
    )

    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = animatedPalette.champagneGold,
            onPrimary = animatedPalette.onAccent,
            secondary = animatedPalette.steelBlue,
            onSecondary = animatedPalette.textPrimary,
            background = animatedPalette.background,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.surface,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.secondarySurface,
            onSurfaceVariant = animatedPalette.textSecondary,
            error = animatedPalette.mutedRed
        )
    } else {
        lightColorScheme(
            primary = animatedPalette.champagneGold,
            onPrimary = animatedPalette.onAccent,
            secondary = animatedPalette.steelBlue,
            onSecondary = animatedPalette.onAccent,
            background = animatedPalette.background,
            onBackground = animatedPalette.textPrimary,
            surface = animatedPalette.surface,
            onSurface = animatedPalette.textPrimary,
            surfaceVariant = animatedPalette.secondarySurface,
            onSurfaceVariant = animatedPalette.textSecondary,
            error = animatedPalette.mutedRed
        )
    }

    val typography = Typography(
        displayLarge = TextStyle(
            fontSize = 32.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.8).sp,
            color = animatedPalette.textPrimary
        ),
        headlineLarge = TextStyle(
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.5).sp,
            color = animatedPalette.textPrimary
        ),
        headlineSmall = TextStyle(
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
            color = animatedPalette.textPrimary
        ),
        titleMedium = TextStyle(
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.1).sp,
            color = animatedPalette.textPrimary
        ),
        bodyMedium = TextStyle(
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            lineHeight = 19.sp,
            color = animatedPalette.textSecondary
        ),
        labelMedium = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.2.sp,
            color = animatedPalette.textSecondary
        )
    )

    CompositionLocalProvider(LocalRemPingPalette provides animatedPalette) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            content = content
        )
    }
}
