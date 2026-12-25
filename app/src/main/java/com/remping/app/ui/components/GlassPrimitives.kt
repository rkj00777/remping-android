package com.remping.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.remping.app.ui.theme.RemPingColors

@Composable
fun AuroraCanvas(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "remping_aurora")
    val drift1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift1"
    )
    val drift2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift2"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(RemPingColors.DeepMidnight)
    ) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3D6366F1), Color(0x106366F1), Color.Transparent),
                center = Offset(w * (0.15f + 0.10f * drift1), h * (0.10f + 0.06f * drift2)),
                radius = w * 0.75f
            ),
            center = Offset(w * (0.15f + 0.10f * drift1), h * (0.10f + 0.06f * drift2)),
            radius = w * 0.75f
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3322D3EE), Color(0x0D22D3EE), Color.Transparent),
                center = Offset(w * (0.85f - 0.12f * drift2), h * (0.34f + 0.08f * drift1)),
                radius = w * 0.65f
            ),
            center = Offset(w * (0.85f - 0.12f * drift2), h * (0.34f + 0.08f * drift1)),
            radius = w * 0.65f
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x2EF472B6), Color(0x10A78BFA), Color.Transparent),
                center = Offset(w * (0.25f + 0.12f * drift2), h * (0.80f - 0.08f * drift1)),
                radius = w * 0.68f
            ),
            center = Offset(w * (0.25f + 0.12f * drift2), h * (0.80f - 0.08f * drift1)),
            radius = w * 0.68f
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentGlow: Color = Color.Transparent,
    strong: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            if (strong) Color(0x2EFFFFFF) else Color(0x1FFFFFFF),
            if (strong) Color(0x18FFFFFF) else Color(0x0EFFFFFF),
            if (accentGlow != Color.Transparent) accentGlow.copy(alpha = 0.09f) else Color(0x08FFFFFF)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            if (accentGlow != Color.Transparent) accentGlow.copy(alpha = 0.48f) else RemPingColors.GlassBorderTop,
            RemPingColors.GlassBorderBottom
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(1.dp, borderBrush, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassChip(
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chip_scale"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.26f) else Color(0x14FFFFFF),
        animationSpec = tween(200),
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.8f) else Color(0x29FFFFFF),
        animationSpec = tween(200),
        label = "chip_border"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun GlowingOrbFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fab_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        RemPingColors.Cyan.copy(alpha = 0.85f),
                        RemPingColors.Indigo.copy(alpha = 0.90f),
                        RemPingColors.SoftPink.copy(alpha = 0.75f)
                    )
                )
            )
            .border(1.5.dp, Color(0x99FFFFFF), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun ConfirmationGlassDialog(
    title: String,
    message: String,
    confirmLabel: String,
    confirmColor: Color = RemPingColors.OverdueRed,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            strong = true,
            accentGlow = confirmColor,
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = RemPingColors.TextSecondary)
                    }
                    TextButton(onClick = onConfirm) {
                        Text(confirmLabel, color = confirmColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
