package com.remping.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.remping.app.data.CompletionHistoryEntity
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.components.RemPingCardSurface
import com.remping.app.ui.components.RemPingConfirmationDialog
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingSecondaryButton
import com.remping.app.ui.components.RemPingStatusIndicator
import com.remping.app.ui.components.minimalIcon
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingSpacing
import com.remping.app.ui.theme.RemPingThemeTokens
import com.remping.app.ui.theme.subtleAccent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val detailDateFmt = DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy • h:mm a")
private val historyDateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a")

@Composable
fun ReminderDetailsScreen(
    reminder: ReminderEntity?,
    history: List<CompletionHistoryEntity>,
    onBack: () -> Unit,
    onComplete: (ReminderEntity) -> Unit,
    onSnooze: (Long, Int) -> Unit,
    onEditSeries: (ReminderEntity) -> Unit,
    onEditSingleOccurrence: (ReminderEntity) -> Unit,
    onDelete: (ReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    if (reminder == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Reminder not found", color = colors.textMuted)
        }
        return
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditChoiceDialog by remember { mutableStateOf(false) }

    val accent = reminder.category.subtleAccent(colors)
    val isOverdue = RecurrenceEngine.isOverdue(reminder)
    val formattedDue = Instant.ofEpochMilli(reminder.dueDateMillis)
        .atZone(ZoneId.systemDefault())
        .format(detailDateFmt)

    val nextOccurrenceMillis = if (reminder.recurrence != RecurrenceType.NONE) {
        RecurrenceEngine.nextOccurrenceMillis(
            currentDueMillis = reminder.dueDateMillis,
            recurrence = reminder.recurrence,
            customInterval = reminder.customInterval
        )
    } else null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.secondarySurface)
                        .border(0.75.dp, colors.hairlineBorder, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text("Details", style = MaterialTheme.typography.headlineSmall)
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.hairlineBorder, CircleShape)
                    .clickable { showDeleteConfirm = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete",
                    tint = colors.mutedRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Main Summary Card
        RemPingCardSurface(
            shape = RemPingShapes.large,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.secondarySurface)
                                .border(0.75.dp, colors.hairlineBorder, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = reminder.category.minimalIcon(),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = reminder.category.displayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                            Text(
                                text = reminder.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                    }

                    RemPingStatusIndicator(
                        text = when {
                            reminder.isCompleted -> "Completed"
                            isOverdue -> "Overdue"
                            else -> RecurrenceEngine.formatCountdown(reminder.dueDateMillis)
                        },
                        color = when {
                            reminder.isCompleted -> colors.sageGreen
                            isOverdue -> colors.mutedRed
                            else -> colors.champagneGold
                        }
                    )
                }

                if ((reminder.category == ReminderCategory.BILL || reminder.category == ReminderCategory.FUTURE_ACTIVITY) && reminder.amount != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RemPingShapes.medium)
                            .background(colors.secondarySurface)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Amount Due", fontSize = 12.sp, color = colors.textSecondary)
                            Text(
                                text = "${reminder.currencySymbol}${String.format("%.2f", reminder.amount)}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                DetailRow("Due Date", formattedDue)

                if (reminder.recurrence != RecurrenceType.NONE) {
                    DetailRow(
                        "Recurrence",
                        reminder.recurrence.badgeLabel(reminder.customInterval),
                        icon = Icons.Outlined.Repeat
                    )
                }

                if (nextOccurrenceMillis != null) {
                    val nextFormatted = Instant.ofEpochMilli(nextOccurrenceMillis)
                        .atZone(ZoneId.systemDefault())
                        .format(detailDateFmt)
                    DetailRow("Next Occurrence", nextFormatted)
                }

                DetailRow(
                    "Notification Schedule",
                    RecurrenceEngine.formatLeadTime(reminder.leadMinutes),
                    icon = Icons.Outlined.NotificationsActive
                )

                if (reminder.personName.isNotBlank()) {
                    val rel = if (reminder.relationship.isNotBlank()) " (${reminder.relationship})" else ""
                    DetailRow("Person", "${reminder.personName}$rel")
                }

                if (reminder.notes.isNotBlank()) {
                    DetailRow("Notes", reminder.notes)
                }
            }
        }

        // Actions
        if (!reminder.isCompleted) {
            RemPingPrimaryButton(
                text = if (reminder.recurrence != RecurrenceType.NONE) {
                    "${reminder.category.actionVerb} (This Cycle)"
                } else {
                    reminder.category.actionVerb
                },
                onClick = { onComplete(reminder) }
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RemPingSecondaryButton(
                    text = "Snooze 1h",
                    icon = Icons.Outlined.Snooze,
                    onClick = { onSnooze(reminder.id, 60) },
                    modifier = Modifier.weight(1f)
                )
                RemPingSecondaryButton(
                    text = "Tomorrow",
                    icon = Icons.Outlined.Snooze,
                    onClick = { onSnooze(reminder.id, 1440) },
                    modifier = Modifier.weight(1f)
                )
                RemPingSecondaryButton(
                    text = "Edit",
                    icon = Icons.Outlined.Edit,
                    tint = colors.champagneGold,
                    onClick = {
                        if (reminder.recurrence != RecurrenceType.NONE) {
                            showEditChoiceDialog = true
                        } else {
                            onEditSeries(reminder)
                        }
                    },
                    modifier = Modifier.weight(0.9f)
                )
            }
        }

        // Completion History
        if (history.isNotEmpty()) {
            RemPingCardSurface(
                shape = RemPingShapes.medium,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.History, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Completion History", style = MaterialTheme.typography.titleMedium)
                    }
                    history.forEach { entry ->
                        val ts = Instant.ofEpochMilli(entry.completedAtMillis)
                            .atZone(ZoneId.systemDefault())
                            .format(historyDateFmt)
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(ts, fontSize = 12.sp, color = colors.textSecondary)
                            if (entry.amountPaid != null) {
                                Text(
                                    "${entry.currencySymbol}${String.format("%.2f", entry.amountPaid)}",
                                    fontSize = 12.sp,
                                    color = colors.sageGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text("Done", fontSize = 12.sp, color = colors.sageGreen)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showDeleteConfirm) {
        RemPingConfirmationDialog(
            title = "Delete Reminder?",
            message = "This will permanently remove \"${reminder.title}\" and cancel all scheduled notifications.",
            confirmLabel = "Delete",
            onConfirm = {
                showDeleteConfirm = false
                onDelete(reminder)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    if (showEditChoiceDialog) {
        Dialog(onDismissRequest = { showEditChoiceDialog = false }) {
            RemPingGlassSurface(
                shape = RemPingShapes.large,
                contentPadding = PaddingValues(RemPingSpacing.xl),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit Recurring Reminder", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Update only this upcoming occurrence or the entire recurring series.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    RemPingFilterChip(
                        selected = true,
                        onClick = {
                            showEditChoiceDialog = false
                            onEditSingleOccurrence(reminder)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit This Occurrence Only", fontWeight = FontWeight.Medium, color = colors.textPrimary)
                    }
                    RemPingFilterChip(
                        selected = false,
                        onClick = {
                            showEditChoiceDialog = false
                            onEditSeries(reminder)
                        },
                        useGoldHighlight = false,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit Entire Series", fontWeight = FontWeight.Medium, color = colors.textPrimary)
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showEditChoiceDialog = false }) {
                            Text("Cancel", color = colors.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    icon: ImageVector? = null
) {
    val colors = RemPingThemeTokens.colors
    Column {
        Text(label, fontSize = 11.sp, color = colors.textMuted)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = colors.textSecondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(value, fontSize = 14.sp, color = colors.textPrimary, fontWeight = FontWeight.Medium)
        }
    }
}
