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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Snooze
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.remping.app.data.CompletionHistoryEntity
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.components.ConfirmationGlassDialog
import com.remping.app.ui.components.GlassCard
import com.remping.app.ui.components.GlassChip
import com.remping.app.ui.components.icon
import com.remping.app.ui.theme.RemPingColors
import com.remping.app.ui.theme.accentColor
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
    if (reminder == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Reminder not found", color = RemPingColors.TextMuted)
        }
        return
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showEditChoiceDialog by remember { mutableStateOf(false) }

    val accent = reminder.category.accentColor()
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
            .padding(horizontal = 18.dp, vertical = 10.dp),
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x18FFFFFF))
                        .border(1.dp, Color(0x2EFFFFFF), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = RemPingColors.TextPrimary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text("Reminder Details", style = MaterialTheme.typography.headlineSmall)
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RemPingColors.OverdueRed.copy(alpha = 0.16f))
                    .border(1.dp, RemPingColors.OverdueRed.copy(alpha = 0.4f), CircleShape)
                    .clickable { showDeleteConfirm = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = RemPingColors.OverdueRed
                )
            }
        }

        // Main Summary Glass Card
        GlassCard(
            shape = RoundedCornerShape(26.dp),
            accentGlow = accent,
            strong = true,
            contentPadding = PaddingValues(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = reminder.category.icon(),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = reminder.category.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }

                if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                    Text(
                        text = "${reminder.currencySymbol}${String.format("%.2f", reminder.amount)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = RemPingColors.Amber
                    )
                }

                DetailLine("Due Date", formattedDue)

                if (reminder.recurrence != RecurrenceType.NONE) {
                    DetailLine(
                        "Recurrence",
                        reminder.recurrence.badgeLabel(reminder.customInterval),
                        icon = Icons.Rounded.Repeat
                    )
                }

                if (nextOccurrenceMillis != null) {
                    val nextFormatted = Instant.ofEpochMilli(nextOccurrenceMillis)
                        .atZone(ZoneId.systemDefault())
                        .format(detailDateFmt)
                    DetailLine("Next Occurrence", nextFormatted)
                }

                DetailLine(
                    "Notification Schedule",
                    RecurrenceEngine.formatLeadTime(reminder.leadMinutes),
                    icon = Icons.Rounded.NotificationsActive
                )

                if (reminder.personName.isNotBlank()) {
                    val rel = if (reminder.relationship.isNotBlank()) " (${reminder.relationship})" else ""
                    DetailLine("Person", "${reminder.personName}$rel")
                }

                if (reminder.notes.isNotBlank()) {
                    DetailLine("Notes", reminder.notes)
                }
            }
        }

        // Actions
        if (!reminder.isCompleted) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GlassChip(
                    selected = true,
                    onClick = { onComplete(reminder) },
                    accentColor = RemPingColors.Emerald,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = RemPingColors.Emerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (reminder.recurrence != RecurrenceType.NONE) {
                                "${reminder.category.actionVerb} (This Cycle)"
                            } else {
                                reminder.category.actionVerb
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = RemPingColors.TextPrimary
                        )
                    }
                }

                GlassChip(
                    selected = false,
                    onClick = {
                        if (reminder.recurrence != RecurrenceType.NONE) {
                            showEditChoiceDialog = true
                        } else {
                            onEditSeries(reminder)
                        }
                    },
                    accentColor = RemPingColors.Cyan
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Edit, null, tint = RemPingColors.Cyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit", fontSize = 13.sp, color = RemPingColors.TextPrimary)
                    }
                }
            }

            // Snooze row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GlassChip(
                    selected = false,
                    onClick = { onSnooze(reminder.id, 60) },
                    accentColor = RemPingColors.Violet,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Snooze, null, tint = RemPingColors.Violet, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Snooze 1h", fontSize = 12.sp, color = RemPingColors.TextPrimary)
                    }
                }
                GlassChip(
                    selected = false,
                    onClick = { onSnooze(reminder.id, 1440) },
                    accentColor = RemPingColors.Violet,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Snooze, null, tint = RemPingColors.Violet, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Snooze 1 day", fontSize = 12.sp, color = RemPingColors.TextPrimary)
                    }
                }
            }
        }

        // Completion History
        if (history.isNotEmpty()) {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.History, null, tint = RemPingColors.Teal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Completion History", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = RemPingColors.TextPrimary)
                    }
                    history.forEach { entry ->
                        val ts = Instant.ofEpochMilli(entry.completedAtMillis)
                            .atZone(ZoneId.systemDefault())
                            .format(historyDateFmt)
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(ts, fontSize = 12.sp, color = RemPingColors.TextSecondary)
                            if (entry.amountPaid != null) {
                                Text(
                                    "${entry.currencySymbol}${String.format("%.2f", entry.amountPaid)}",
                                    fontSize = 12.sp,
                                    color = RemPingColors.Emerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text("Done", fontSize = 12.sp, color = RemPingColors.Emerald)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showDeleteConfirm) {
        ConfirmationGlassDialog(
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
            GlassCard(
                strong = true,
                accentGlow = RemPingColors.Cyan,
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Edit Recurring Reminder", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Choose whether to update only this upcoming occurrence or the entire recurring series.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    GlassChip(
                        selected = true,
                        onClick = {
                            showEditChoiceDialog = false
                            onEditSingleOccurrence(reminder)
                        },
                        accentColor = RemPingColors.Cyan,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit This Occurrence Only", fontWeight = FontWeight.SemiBold, color = RemPingColors.TextPrimary)
                    }
                    GlassChip(
                        selected = false,
                        onClick = {
                            showEditChoiceDialog = false
                            onEditSeries(reminder)
                        },
                        accentColor = RemPingColors.Violet,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Edit Entire Series", fontWeight = FontWeight.SemiBold, color = RemPingColors.TextPrimary)
                    }
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showEditChoiceDialog = false }) { Text("Cancel") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailLine(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Column {
        Text(label, fontSize = 11.sp, color = RemPingColors.TextMuted)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = RemPingColors.TextSecondary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(value, fontSize = 14.sp, color = RemPingColors.TextPrimary, fontWeight = FontWeight.Medium)
        }
    }
}
