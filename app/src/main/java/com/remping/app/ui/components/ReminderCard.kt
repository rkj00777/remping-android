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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingThemeTokens
import com.remping.app.ui.theme.subtleAccent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun ReminderCategory.minimalIcon(): ImageVector = when (this) {
    ReminderCategory.BILL -> Icons.AutoMirrored.Outlined.ReceiptLong
    ReminderCategory.BIRTHDAY -> Icons.Outlined.Cake
    ReminderCategory.ANNIVERSARY -> Icons.Outlined.FavoriteBorder
    ReminderCategory.TASK -> Icons.Outlined.TaskAlt
    ReminderCategory.ONE_TIME -> Icons.Outlined.NotificationsNone
    ReminderCategory.FUTURE_ACTIVITY -> Icons.AutoMirrored.Outlined.EventNote
}

private val cardDateFmt = DateTimeFormatter.ofPattern("MMM d • h:mm a")
private val personDateFmt = DateTimeFormatter.ofPattern("MMMM d")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableReminderCard(
    reminder: ReminderEntity,
    onCardClick: () -> Unit,
    onCompleteClick: () -> Unit,
    onSnoozeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (reminder.isCompleted) {
        ReminderCard(
            reminder = reminder,
            onCardClick = onCardClick,
            onCompleteClick = onCompleteClick,
            modifier = modifier
        )
        return
    }

    val colors = RemPingThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { totalDistance -> totalDistance * 0.45f },
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCompleteClick()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSnoozeClick()
                    false
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val isComplete = dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd
            val isSnooze = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val bgColor = when {
                isComplete -> colors.sageGreen.copy(alpha = 0.18f)
                isSnooze -> colors.steelBlue.copy(alpha = 0.18f)
                else -> colors.secondarySurface.copy(alpha = 0.5f)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (isSnooze) Arrangement.End else Arrangement.Start,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RemPingShapes.medium)
                    .background(bgColor)
                    .padding(horizontal = 18.dp)
            ) {
                if (isComplete) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = colors.sageGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(reminder.category.actionVerb, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.sageGreen)
                } else if (isSnooze) {
                    Text("Snooze 1h", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.steelBlue)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Outlined.Snooze, contentDescription = null, tint = colors.steelBlue, modifier = Modifier.size(18.dp))
                }
            }
        }
    ) {
        ReminderCard(
            reminder = reminder,
            onCardClick = onCardClick,
            onCompleteClick = onCompleteClick
        )
    }
}

@Composable
fun ReminderCard(
    reminder: ReminderEntity,
    onCardClick: () -> Unit,
    onCompleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (reminder.category == ReminderCategory.BILL) {
        BillCard(
            reminder = reminder,
            onCardClick = onCardClick,
            onMarkPaidClick = onCompleteClick,
            modifier = modifier
        )
        return
    }

    val colors = RemPingThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val accent = reminder.category.subtleAccent(colors)
    val days = RecurrenceEngine.daysUntil(reminder.dueDateMillis)
    val isOverdue = RecurrenceEngine.isOverdue(reminder)
    val countdown = RecurrenceEngine.formatCountdown(reminder.dueDateMillis)
    val formattedDate = remember(reminder.dueDateMillis) {
        Instant.ofEpochMilli(reminder.dueDateMillis).atZone(ZoneId.systemDefault()).format(cardDateFmt)
    }
    val milestone = remember(reminder.milestoneYear, reminder.dueDateMillis) {
        RecurrenceEngine.milestoneCount(reminder.milestoneYear, reminder.dueDateMillis)
    }

    RemPingCardSurface(
        shape = RemPingShapes.medium,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.hairlineBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = reminder.category.minimalIcon(),
                    contentDescription = reminder.category.displayName,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (reminder.isCompleted) colors.textMuted else colors.textPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (reminder.isImportant && !reminder.isCompleted) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Important",
                            tint = colors.champagneGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                val meta = buildString {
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
                    text = meta,
                    fontSize = 12.sp,
                    color = when {
                        isOverdue -> colors.mutedRed
                        days == 0L && !reminder.isCompleted -> colors.champagneGold
                        else -> colors.textSecondary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (reminder.amount != null) {
                    Text(
                        text = "${reminder.currencySymbol}${String.format("%.0f", reminder.amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
                if (!reminder.isCompleted) {
                    ActionPill(
                        label = reminder.category.actionVerb,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCompleteClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BillCard(
    reminder: ReminderEntity,
    onCardClick: () -> Unit,
    onMarkPaidClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val isOverdue = RecurrenceEngine.isOverdue(reminder)
    val countdown = RecurrenceEngine.formatCountdown(reminder.dueDateMillis)
    val formattedDate = remember(reminder.dueDateMillis) {
        Instant.ofEpochMilli(reminder.dueDateMillis).atZone(ZoneId.systemDefault()).format(cardDateFmt)
    }

    RemPingCardSurface(
        shape = RemPingShapes.medium,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.hairlineBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = "Bill",
                    tint = colors.champagneGold,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (reminder.isCompleted) colors.textMuted else colors.textPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                val meta = buildString {
                    append(if (reminder.isCompleted) "Paid" else countdown)
                    append(" • ")
                    append(formattedDate)
                    if (reminder.recurrence != RecurrenceType.NONE) {
                        append(" • ")
                        append(reminder.recurrence.badgeLabel(reminder.customInterval))
                    }
                }
                Text(
                    text = meta,
                    fontSize = 12.sp,
                    color = if (isOverdue) colors.mutedRed else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (reminder.amount != null) {
                    Text(
                        text = "${reminder.currencySymbol}${String.format("%.0f", reminder.amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
                if (!reminder.isCompleted) {
                    ActionPill(
                        label = "Mark Paid",
                        highlight = true,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onMarkPaidClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PersonCard(
    reminder: ReminderEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val displayName = reminder.personName.ifBlank { reminder.title }
    val days = RecurrenceEngine.daysUntil(reminder.dueDateMillis)
    val eventDate = remember(reminder.dueDateMillis) {
        Instant.ofEpochMilli(reminder.dueDateMillis).atZone(ZoneId.systemDefault()).format(personDateFmt)
    }
    val milestone = remember(reminder.milestoneYear, reminder.dueDateMillis) {
        RecurrenceEngine.milestoneCount(reminder.milestoneYear, reminder.dueDateMillis)
    }

    RemPingCardSurface(
        shape = RemPingShapes.medium,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.hairlineBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = reminder.category.minimalIcon(),
                    contentDescription = null,
                    tint = colors.champagneGold,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val subtitle = buildString {
                    append(reminder.category.shortLabel)
                    if (reminder.relationship.isNotBlank()) append(" • ${reminder.relationship}")
                    append(" • $eventDate")
                    if (milestone != null) {
                        append(if (reminder.category == ReminderCategory.BIRTHDAY) " • Turns $milestone" else " • ${milestone}y")
                    }
                }
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = if (days == 0L) "Today" else "${days}d",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (days <= 3) colors.champagneGold else colors.textSecondary
            )
        }
    }
}

@Composable
private fun ActionPill(
    label: String,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    val colors = RemPingThemeTokens.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (highlight) colors.champagneGold.copy(alpha = 0.14f) else colors.secondarySurface)
            .border(
                0.75.dp,
                if (highlight) colors.champagneGold.copy(alpha = 0.45f) else colors.hairlineBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = if (highlight) colors.champagneGold else colors.textSecondary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )
        }
    }
}
