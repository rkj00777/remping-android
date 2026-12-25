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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.GlassCard
import com.remping.app.ui.components.GlassChip
import com.remping.app.ui.components.PillTag
import com.remping.app.ui.theme.RemPingColors
import com.remping.app.ui.theme.accentColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val personDateFmt = DateTimeFormatter.ofPattern("MMMM d")

@Composable
fun PeopleScreen(
    state: RemPingUiState,
    onAddPersonClick: () -> Unit,
    onPersonReminderClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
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
                Text("People", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Birthdays & anniversaries",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            GlassChip(
                selected = true,
                onClick = onAddPersonClick,
                accentColor = RemPingColors.SoftPink
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = RemPingColors.SoftPink,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Add Person", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = RemPingColors.TextPrimary)
                }
            }
        }

        if (state.peopleReminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.Cake, null, tint = RemPingColors.SoftPink, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No celebrations yet", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tap Add Person to save a birthday or anniversary with yearly alerts.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.peopleReminders, key = { "person_${it.id}" }) { item ->
                    PersonCelebrationCard(
                        reminder = item,
                        onClick = { onPersonReminderClick(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonCelebrationCard(
    reminder: ReminderEntity,
    onClick: () -> Unit
) {
    val accent = reminder.category.accentColor()
    val displayName = reminder.personName.ifBlank { reminder.title }
    val days = RecurrenceEngine.daysUntil(reminder.dueDateMillis)
    val eventDate = Instant.ofEpochMilli(reminder.dueDateMillis)
        .atZone(ZoneId.systemDefault())
        .format(personDateFmt)
    val milestone = RecurrenceEngine.milestoneCount(reminder.milestoneYear, reminder.dueDateMillis)

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        accentGlow = accent,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.35f), accent.copy(alpha = 0.12f))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (reminder.category == ReminderCategory.BIRTHDAY) Icons.Rounded.Cake else Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                val sub = buildString {
                    append(reminder.category.shortLabel)
                    if (reminder.relationship.isNotBlank()) append(" • ${reminder.relationship}")
                    append(" • $eventDate")
                }
                Text(
                    text = sub,
                    fontSize = 12.sp,
                    color = RemPingColors.TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PillTag(
                        text = if (days == 0L) "Today!" else "${days}d remaining",
                        color = accent
                    )
                    if (milestone != null) {
                        PillTag(
                            text = if (reminder.category == ReminderCategory.BIRTHDAY) "Turning $milestone" else "${milestone}th Year",
                            color = RemPingColors.Violet
                        )
                    }
                }
            }
        }
    }
}
