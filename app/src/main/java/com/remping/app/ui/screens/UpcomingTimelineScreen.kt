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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.data.TimelineBucket
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.RemPingCardSurface
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.ReminderCard
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingThemeTokens
import com.remping.app.ui.theme.subtleAccent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val compactDateFmt = DateTimeFormatter.ofPattern("MMM d • h:mm a")

@Composable
fun UpcomingTimelineScreen(
    state: RemPingUiState,
    onBack: () -> Unit,
    onToggleCompactMode: (Boolean) -> Unit,
    onReminderClick: (Long) -> Unit,
    onCompleteClick: (ReminderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val compactMode = state.preferences.timelineCompactMode

    // Group into Today, Tomorrow, This Week, Later
    val grouped = buildMap {
        state.timelineGroups[TimelineBucket.TODAY]?.let { if (it.isNotEmpty()) put("Today", it) }
        state.timelineGroups[TimelineBucket.TOMORROW]?.let { if (it.isNotEmpty()) put("Tomorrow", it) }
        state.timelineGroups[TimelineBucket.THIS_WEEK]?.let { if (it.isNotEmpty()) put("This Week", it) }
        val later = buildList {
            addAll(state.timelineGroups[TimelineBucket.LATER_THIS_MONTH].orEmpty())
            addAll(state.timelineGroups[TimelineBucket.NEXT_MONTH].orEmpty())
            addAll(state.timelineGroups[TimelineBucket.LATER].orEmpty())
        }
        if (later.isNotEmpty()) put("Later", later)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp)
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
                Column {
                    Text("Upcoming", style = MaterialTheme.typography.headlineSmall)
                    Text("Chronological schedule", style = MaterialTheme.typography.labelMedium)
                }
            }

            RemPingFilterChip(
                selected = false,
                onClick = { onToggleCompactMode(!compactMode) },
                useGoldHighlight = false
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (compactMode) Icons.Outlined.Timeline else Icons.AutoMirrored.Rounded.ViewList,
                        contentDescription = null,
                        tint = colors.champagneGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (compactMode) "Timeline" else "Compact",
                        fontSize = 12.sp,
                        color = colors.textPrimary
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            grouped.forEach { (groupLabel, itemsInBucket) ->
                item(key = "header_$groupLabel") {
                    Text(
                        text = groupLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (groupLabel == "Today") colors.champagneGold else colors.textSecondary,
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

@Composable
private fun TimelineNodeRow(
    reminder: ReminderEntity,
    onCardClick: () -> Unit,
    onCompleteClick: () -> Unit
) {
    val colors = RemPingThemeTokens.colors
    val accent = reminder.category.subtleAccent(colors)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(20.dp).fillMaxHeight()
        ) {
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .weight(1f)
                    .background(colors.hairlineBorder)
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
    val colors = RemPingThemeTokens.colors
    val accent = reminder.category.subtleAccent(colors)
    val dateStr = Instant.ofEpochMilli(reminder.dueDateMillis)
        .atZone(ZoneId.systemDefault())
        .format(compactDateFmt)

    RemPingCardSurface(
        shape = RemPingShapes.small,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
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
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = reminder.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = dateStr,
                        fontSize = 11.sp,
                        color = colors.textSecondary
                    )
                }
            }
            if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                Text(
                    text = "${reminder.currencySymbol}${String.format("%.0f", reminder.amount)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            } else {
                Text(
                    text = RecurrenceEngine.formatCountdown(reminder.dueDateMillis),
                    fontSize = 11.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}
