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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsNone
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
    ReminderCategory.ONE_TIME -> Icons.Rounded.NotificationsNone
    ReminderCategory.FUTURE_ACTIVITY -> Icons.Rounded.RocketLaunch
}

private val cardDateFormatter = DateTimeFormatter.ofPattern("MMM d • h:mm a")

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

    val statusColor = when {
        reminder.isCompleted -> RemPingColors.Emerald
        isOverdue -> RemPingColors.OverdueRed
        days == 0L -> RemPingColors.Cyan
        else -> RemPingColors.TextSecondary
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Subtle architectural icon tile
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.11f))
                    .border(0.75.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = reminder.category.icon(),
                    contentDescription = reminder.category.displayName,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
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
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Important",
                            tint = RemPingColors.Amber,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                val metaLine = buildString {
                    append(if (reminder.isCompleted) "Completed" else countdown)
                    append(" • ")
                    append(formattedDate)
                    if (reminder.recurrence != RecurrenceType.NONE) {
                        append(" • ")
                        append(reminder.recurrence.badgeLabel(reminder.customInterval))
                    }
                    if (milestone != null) {
                        append(" • ")
                        append(if (reminder.category == ReminderCategory.BIRTHDAY) "Turns $milestone" else "${milestone}y")
                    }
                }
                Text(
                    text = metaLine,
                    fontSize = 12.sp,
                    color = if (isOverdue) RemPingColors.OverdueRed else RemPingColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                    Text(
                        text = "${reminder.currencySymbol}${String.format("%.0f", reminder.amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RemPingColors.TextPrimary
                    )
                }

                if (!reminder.isCompleted) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x14FFFFFF))
                            .border(0.75.dp, Color(0x26FFFFFF), RoundedCornerShape(8.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCompleteClick()
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = reminder.category.actionVerb,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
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
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0x12FFFFFF))
            .border(0.5.dp, color.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(11.dp)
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
