package com.remping.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.data.TimelineBucket
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.GlassCard
import com.remping.app.ui.components.GlassChip
import com.remping.app.ui.components.ReminderCard
import com.remping.app.ui.theme.RemPingColors
import com.remping.app.ui.theme.accentColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val compactDateFmt = DateTimeFormatter.ofPattern("MMM d • h:mm a")

@Composable
fun UpcomingTimelineScreen(
    state: RemPingUiState,
    onToggleCompactMode: (Boolean) -> Unit,
    onReminderClick: (Long) -> Unit,
    onCompleteClick: (ReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val compactMode = state.preferences.timelineCompactMode

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            Column {
                Text("Upcoming Timeline", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Chronological view of what's ahead",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            GlassChip(
                selected = true,
                onClick = { onToggleCompactMode(!compactMode) },
                accentColor = RemPingColors.Cyan
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (compactMode) Icons.Rounded.Timeline else Icons.AutoMirrored.Rounded.ViewList,
                        contentDescription = null,
                        tint = RemPingColors.Cyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (compactMode) "Timeline" else "Compact",
                        fontSize = 12.sp,
                        color = RemPingColors.TextPrimary
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            TimelineBucket.entries.forEach { bucket ->
                val itemsInBucket = state.timelineGroups[bucket].orEmpty()
                if (itemsInBucket.isNotEmpty()) {
                    item(key = "header_${bucket.name}") {
                        Text(
                            text = bucket.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (bucket) {
                                TimelineBucket.TODAY -> RemPingColors.Cyan
                                TimelineBucket.TOMORROW -> RemPingColors.Teal
                                TimelineBucket.THIS_WEEK -> RemPingColors.Violet
                                else -> RemPingColors.SoftPink
                            },
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }

                    items(itemsInBucket, key = { "tl_${it.id}" }) { reminder ->
                        if (compactMode) {
                            CompactTimelineRow(
                                reminder = reminder,
                                onClick = { onReminderClick(reminder.id) }
                            )
                        } else {
                            TimelineNodeRow(
                                reminder = reminder,
                                onCardClick = { onReminderClick(reminder.id) },
                                onCompleteClick = { onCompleteClick(reminder) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineNodeRow(
    reminder: ReminderEntity,
    onCardClick: () -> Unit,
    onCompleteClick: () -> Unit
) {
    val accent = reminder.category.accentColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp).fillMaxHeight()
        ) {
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(accent)
                    .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(accent.copy(alpha = 0.25f))
            )
        }
        Spacer(Modifier.width(8.dp))
        ReminderCard(
            reminder = reminder,
            onCardClick = onCardClick,
            onCompleteClick = onCompleteClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CompactTimelineRow(
    reminder: ReminderEntity,
    onClick: () -> Unit
) {
    val accent = reminder.category.accentColor()
    val dateStr = Instant.ofEpochMilli(reminder.dueDateMillis)
        .atZone(ZoneId.systemDefault())
        .format(compactDateFmt)

    GlassCard(
        shape = RoundedCornerShape(16.dp),
        accentGlow = accent,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = reminder.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RemPingColors.TextPrimary
                    )
                    Text(
                        text = dateStr,
                        fontSize = 11.sp,
                        color = RemPingColors.TextSecondary
                    )
                }
            }
            if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                Text(
                    text = "${reminder.currencySymbol}${String.format("%.0f", reminder.amount)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RemPingColors.Amber
                )
            } else {
                Text(
                    text = RecurrenceEngine.formatCountdown(reminder.dueDateMillis),
                    fontSize = 11.sp,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
