package com.remping.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(RemPingColors.DeepMidnight)
    ) {
        val w = size.width
        val h = size.height

        // Subtle, calm architectural slate-indigo radial sheen at top
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x281E293B),
                    Color(0x0D0F172A),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, -h * 0.05f),
                radius = w * 1.1f
            ),
            center = Offset(w * 0.5f, -h * 0.05f),
            radius = w * 1.1f
        )

        // Very faint cool ambient depth at bottom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x161E1B4B),
                    Color.Transparent
                ),
                center = Offset(w * 0.85f, h * 0.88f),
                radius = w * 0.75f
            ),
            center = Offset(w * 0.85f, h * 0.88f),
            radius = w * 0.75f
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    accentGlow: Color = Color.Transparent,
    strong: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            if (strong) Color(0xE0141926) else Color(0xB810141F),
            if (strong) Color(0xEC0D111A) else Color(0xCC0A0D15)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            RemPingColors.GlassBorderTop,
            RemPingColors.GlassBorderBottom
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(0.75.dp, borderBrush, shape)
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
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "chip_scale"
    )
    val bg by animateColorAsState(
        targetValue = if (selected) Color(0x24FFFFFF) else Color(0x0DFFFFFF),
        animationSpec = tween(160),
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.55f) else Color(0x18FFFFFF),
        animationSpec = tween(160),
        label = "chip_border"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(0.75.dp, border, RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 13.dp, vertical = 8.dp),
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
    size: Dp = 46.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "fab_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(RemPingColors.TextPrimary)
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
            tint = RemPingColors.DeepMidnight,
            modifier = Modifier.size(22.dp)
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
            shape = RoundedCornerShape(20.dp),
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
                        Text(confirmLabel, color = confirmColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
