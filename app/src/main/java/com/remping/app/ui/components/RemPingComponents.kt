package com.remping.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.remping.app.ui.theme.RemPingMotion
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingSpacing
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun RemPingBackground(modifier: Modifier = Modifier) {
    val colors = RemPingThemeTokens.colors
    val verticalGradient = if (colors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0E1119),
                colors.background,
                Color(0xFF0D0F16)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFAF8F3),
                colors.background,
                Color(0xFFEDE9DF)
            )
        )
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(verticalGradient)
    ) {
        // Subtle top ambient light for smoked-glass refraction
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (colors.isDark) {
                    listOf(Color(0x22C8AD7F), Color(0x126E859E), Color.Transparent)
                } else {
                    listOf(Color(0x1EC8AD7F), Color(0x0D4E6882), Color.Transparent)
                },
                center = Offset(size.width * 0.5f, size.height * 0.04f),
                radius = size.width * 0.85f
            ),
            center = Offset(size.width * 0.5f, size.height * 0.04f),
            radius = size.width * 0.85f
        )

        // Subtle lower-edge depth behind floating bottom navigation
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (colors.isDark) {
                    listOf(Color(0x146E859E), Color.Transparent)
                } else {
                    listOf(Color(0x10A3844E), Color.Transparent)
                },
                center = Offset(size.width * 0.5f, size.height * 0.96f),
                radius = size.width * 0.7f
            ),
            center = Offset(size.width * 0.5f, size.height * 0.96f),
            radius = size.width * 0.7f
        )
    }
}

/**
 * Layered smoked-glass surface with specular top-edge highlight for hero cards,
 * bottom navigation, and modal overlays.
 */
@Composable
fun RemPingGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RemPingShapes.large,
    contentPadding: PaddingValues = PaddingValues(RemPingSpacing.lg),
    content: @Composable BoxScope.() -> Unit
) {
    val colors = RemPingThemeTokens.colors
    val fillBrush = if (colors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xCC1B1F2B),
                Color(0xE611141C)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xEBFFFFFF),
                Color(0xF2F5F2EA)
            )
        )
    }
    val specularBorder = if (colors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x38FFFFFF),
                Color(0x10FFFFFF)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFD9D3C7)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 12.dp else 6.dp,
                shape = shape,
                ambientColor = Color(0x28000000),
                spotColor = Color(0x20000000)
            )
            .clip(shape)
            .background(fillBrush)
            .border(0.75.dp, specularBorder, shape)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Crisp, solid architectural card surface for lists and detail blocks.
 */
@Composable
fun RemPingCardSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RemPingShapes.medium,
    contentPadding: PaddingValues = PaddingValues(RemPingSpacing.lg),
    content: @Composable BoxScope.() -> Unit
) {
    val colors = RemPingThemeTokens.colors
    Box(
        modifier = modifier
            .then(
                if (!colors.isDark) Modifier.shadow(1.dp, shape, ambientColor = Color(0x0D000000), spotColor = Color(0x0A000000))
                else Modifier
            )
            .clip(shape)
            .background(colors.surface)
            .border(0.75.dp, colors.hairlineBorder, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun RemPingLogoMark(modifier: Modifier = Modifier) {
    val colors = RemPingThemeTokens.colors
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(colors.secondarySurface)
            .border(0.75.dp, colors.champagneGold.copy(alpha = 0.4f), RoundedCornerShape(9.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = "RemPing",
            tint = colors.champagneGold,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
fun RemPingFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useGoldHighlight: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = RemPingThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = RemPingMotion.gentleSpring(),
        label = "chip_scale"
    )
    val bg by animateColorAsState(
        targetValue = when {
            selected && useGoldHighlight -> colors.champagneGold.copy(alpha = if (colors.isDark) 0.16f else 0.14f)
            selected -> colors.secondarySurface
            else -> Color.Transparent
        },
        animationSpec = RemPingMotion.standardTween(),
        label = "chip_bg"
    )
    val border by animateColorAsState(
        targetValue = when {
            selected && useGoldHighlight -> colors.champagneGold.copy(alpha = 0.55f)
            selected -> colors.textSecondary.copy(alpha = 0.4f)
            else -> colors.hairlineBorder
        },
        animationSpec = RemPingMotion.standardTween(),
        label = "chip_border"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RemPingShapes.small)
            .background(bg)
            .border(0.75.dp, border, RemPingShapes.small)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun RemPingPrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = RemPingMotion.gentleSpring(),
        label = "btn_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .clip(RemPingShapes.medium)
            .background(if (enabled) colors.champagneGold else colors.secondarySurface)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) colors.onAccent else colors.textMuted
        )
    }
}

@Composable
fun RemPingSecondaryButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    tint: Color? = null,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val effectiveTint = tint ?: colors.textPrimary
    Box(
        modifier = modifier
            .clip(RemPingShapes.small)
            .background(colors.secondarySurface)
            .border(0.75.dp, colors.hairlineBorder, RemPingShapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = effectiveTint, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = effectiveTint
            )
        }
    }
}

@Composable
fun RemPingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    placeholder: String = "",
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = label?.let { { Text(it) } },
        placeholder = { Text(placeholder, color = colors.textMuted) },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        leadingIcon = leadingIcon,
        shape = RemPingShapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.champagneGold,
            unfocusedBorderColor = colors.hairlineBorder,
            focusedLabelColor = colors.champagneGold,
            unfocusedLabelColor = colors.textSecondary,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            cursorColor = colors.champagneGold,
            focusedContainerColor = colors.secondarySurface.copy(alpha = 0.55f),
            unfocusedContainerColor = colors.secondarySurface.copy(alpha = 0.35f)
        ),
        modifier = modifier
    )
}

@Composable
fun RemPingStatusIndicator(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

@Composable
fun RemPingQuickAddFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val colors = RemPingThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = RemPingMotion.gentleSpring(),
        label = "fab_scale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .shadow(6.dp, CircleShape, ambientColor = Color(0x33000000), spotColor = Color(0x28000000))
            .size(size)
            .clip(CircleShape)
            .background(colors.champagneGold)
            .border(0.75.dp, Color(0x40FFFFFF), CircleShape)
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
            tint = colors.onAccent,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun RemPingEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    RemPingCardSurface(
        shape = RemPingShapes.large,
        contentPadding = PaddingValues(RemPingSpacing.xxl),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(RemPingSpacing.md))
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(RemPingSpacing.xs))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun RemPingConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    confirmColor: Color? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = RemPingThemeTokens.colors
    val actionColor = confirmColor ?: colors.mutedRed
    Dialog(onDismissRequest = onDismiss) {
        RemPingGlassSurface(
            shape = RemPingShapes.large,
            contentPadding = PaddingValues(RemPingSpacing.xl),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(RemPingSpacing.sm))
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(RemPingSpacing.lg))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = colors.textSecondary)
                    }
                    TextButton(onClick = onConfirm) {
                        Text(confirmLabel, color = actionColor, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
