package com.remping.app.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderCategory
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.PersonCard
import com.remping.app.ui.components.RemPingEmptyState
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.minimalIcon
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingThemeTokens
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val spotlightDateFmt = DateTimeFormatter.ofPattern("MMMM d")

@Composable
fun PeopleScreen(
    state: RemPingUiState,
    onAddPersonClick: () -> Unit,
    onPersonReminderClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors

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
            Column {
                Text("People", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Birthdays & anniversaries",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            RemPingFilterChip(
                selected = true,
                onClick = onAddPersonClick
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        tint = colors.champagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add Person",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                }
            }
        }

        if (state.peopleReminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    RemPingEmptyState(
                        icon = Icons.Outlined.Cake,
                        title = "No celebrations yet",
                        subtitle = "Save birthdays and anniversaries to get thoughtful advance reminders."
                    )
                    RemPingPrimaryButton(
                        text = "Add Person",
                        onClick = onAddPersonClick
                    )
                }
            }
        } else {
            val spotlight = state.peopleReminders.first()
            val rest = state.peopleReminders.drop(1)
            val days = RecurrenceEngine.daysUntil(spotlight.dueDateMillis)
            val eventDate = Instant.ofEpochMilli(spotlight.dueDateMillis)
                .atZone(ZoneId.systemDefault())
                .format(spotlightDateFmt)
            val milestone = RecurrenceEngine.milestoneCount(spotlight.milestoneYear, spotlight.dueDateMillis)

            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Next Celebration Spotlight Hero
                item(key = "spotlight") {
                    RemPingGlassSurface(
                        shape = RemPingShapes.large,
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPersonReminderClick(spotlight.id) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "NEXT CELEBRATION",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp,
                                    color = colors.champagneGold
                                )
                                Icon(
                                    imageVector = spotlight.category.minimalIcon(),
                                    contentDescription = null,
                                    tint = colors.champagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Text(
                                text = spotlight.personName.ifBlank { spotlight.title },
                                style = MaterialTheme.typography.headlineLarge
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val meta = buildString {
                                    append(spotlight.category.shortLabel)
                                    if (spotlight.relationship.isNotBlank()) append(" • ${spotlight.relationship}")
                                    append(" • $eventDate")
                                    if (milestone != null) {
                                        append(if (spotlight.category == ReminderCategory.BIRTHDAY) " • Turns $milestone" else " • ${milestone}y")
                                    }
                                }
                                Text(
                                    text = meta,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (days == 0L) "Today" else "In ${days}d",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.champagneGold
                                )
                            }
                        }
                    }
                }

                if (rest.isNotEmpty()) {
                    item(key = "all_people_hdr") {
                        Text(
                            text = "All Celebrations",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(rest, key = { "person_${it.id}" }) { item ->
                        PersonCard(
                            reminder = item,
                            onClick = { onPersonReminderClick(item.id) }
                        )
                    }
                }
            }
        }
    }
}
