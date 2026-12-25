package com.remping.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.theme.RemPingColors
import com.remping.app.ui.theme.accentColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun ReminderCategory.icon(): ImageVector = when (this) {
    ReminderCategory.BILL -> Icons.AutoMirrored.Rounded.ReceiptLong
    ReminderCategory.BIRTHDAY -> Icons.Rounded.Cake
    ReminderCategory.ANNIVERSARY -> Icons.Rounded.Favorite
    ReminderCategory.TASK -> Icons.Rounded.TaskAlt
    ReminderCategory.ONE_TIME -> Icons.Rounded.NotificationsActive
    ReminderCategory.FUTURE_ACTIVITY -> Icons.Rounded.RocketLaunch
}

private val cardDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d • h:mm a")

@Composable
fun ReminderCard(
    reminder: ReminderEntity,
    onCardClick: () -> Unit,
    onCompleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val accent = reminder.category.accentColor()
    val days = RecurrenceEngine.daysUntil(reminder.dueDateMillis)
    val isOverdue = RecurrenceEngine.isOverdue(reminder)
    val countdown = RecurrenceEngine.formatCountdown(reminder.dueDateMillis)
    val formattedDate = remember(reminder.dueDateMillis) {
        Instant.ofEpochMilli(reminder.dueDateMillis)
            .atZone(ZoneId.systemDefault())
            .format(cardDateFormatter)
    }
    val milestone = remember(reminder.milestoneYear, reminder.dueDateMillis) {
        RecurrenceEngine.milestoneCount(reminder.milestoneYear, reminder.dueDateMillis)
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(22.dp),
        accentGlow = if (isOverdue) RemPingColors.OverdueRed else accent,
        contentPadding = PaddingValues(15.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.10f))
                            )
                        )
                        .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = reminder.category.icon(),
                        contentDescription = reminder.category.displayName,
                        tint = accent,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (reminder.isCompleted) RemPingColors.TextMuted else RemPingColors.TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (reminder.isImportant && !reminder.isCompleted) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Important",
                                tint = RemPingColors.Amber,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = RemPingColors.TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val statusColor = when {
                    reminder.isCompleted -> RemPingColors.Emerald
                    isOverdue -> RemPingColors.OverdueRed
                    days == 0L -> RemPingColors.Cyan
                    else -> accent
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(statusColor.copy(alpha = 0.18f))
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (reminder.isCompleted) "Completed" else countdown,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(11.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                        PillTag(
                            text = "${reminder.currencySymbol}${String.format("%.2f", reminder.amount)}",
                            color = RemPingColors.Amber
                        )
                    }
                    if (reminder.recurrence != RecurrenceType.NONE) {
                        PillTag(
                            text = reminder.recurrence.badgeLabel(reminder.customInterval),
                            color = accent,
                            icon = Icons.Rounded.Repeat
                        )
                    }
                    if (milestone != null) {
                        val label = if (reminder.category == ReminderCategory.BIRTHDAY) "Turns $milestone" else "${milestone}y"
                        PillTag(text = label, color = accent, icon = Icons.Rounded.Bolt)
                    }
                }

                if (!reminder.isCompleted) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCompleteClick()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = RemPingColors.TextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = reminder.category.actionVerb,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RemPingColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PillTag(
    text: String,
    color: Color,
    icon: ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}
