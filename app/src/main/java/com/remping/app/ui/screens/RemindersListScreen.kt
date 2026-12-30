package com.remping.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderEntity
import com.remping.app.data.ReminderSortOrder
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.ReminderListFilter
import com.remping.app.ui.components.RemPingEmptyState
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.components.SwipeableReminderCard
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun RemindersListScreen(
    state: RemPingUiState,
    onFilterChange: (ReminderListFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onSortChange: (ReminderSortOrder) -> Unit,
    onReminderClick: (Long) -> Unit,
    onCompleteClick: (ReminderEntity) -> Unit,
    onSnoozeClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    var sortMenuExpanded by remember { mutableStateOf(false) }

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
                Text("Inbox", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Swipe right to complete • left to snooze",
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }

            Box {
                RemPingFilterChip(
                    selected = false,
                    onClick = { sortMenuExpanded = true },
                    useGoldHighlight = false
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sort",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = state.preferences.sortOrder.label,
                            fontSize = 12.sp,
                            color = colors.textPrimary
                        )
                    }
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false }
                ) {
                    ReminderSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.label) },
                            onClick = {
                                onSortChange(order)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        RemPingTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = "Search bills, people, tasks...",
            leadingIcon = {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = colors.textMuted)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReminderListFilter.entries.forEach { filter ->
                val selected = state.listFilter == filter
                RemPingFilterChip(
                    selected = selected,
                    onClick = { onFilterChange(filter) }
                ) {
                    Text(
                        text = filter.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = colors.textPrimary
                    )
                }
            }
        }

        if (state.filteredListReminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                val (emptyTitle, emptySubtitle) = when {
                    state.searchQuery.isNotBlank() -> "No search results" to "Try a different keyword or clear your search."
                    state.listFilter == ReminderListFilter.BILLS -> "No bills scheduled" to "Add a recurring bill or subscription using +."
                    state.listFilter == ReminderListFilter.COMPLETED -> "No completed items yet" to "Completed tasks and paid bills will appear here."
                    else -> "Inbox is clear" to "Tap + below to add a reminder in seconds."
                }
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    RemPingEmptyState(
                        icon = Icons.Outlined.Inbox,
                        title = emptyTitle,
                        subtitle = emptySubtitle
                    )
                    when {
                        state.searchQuery.isNotBlank() -> RemPingPrimaryButton(
                            text = "Clear Search",
                            onClick = { onSearchChange("") }
                        )
                        state.listFilter != ReminderListFilter.ALL -> RemPingPrimaryButton(
                            text = "Show All Reminders",
                            onClick = { onFilterChange(ReminderListFilter.ALL) }
                        )
                        else -> RemPingPrimaryButton(
                            text = "Add Reminder",
                            onClick = onAddClick
                        )
                    }
                }
            }
        } else {
            val useGrouped = state.listFilter == ReminderListFilter.ALL &&
                state.preferences.sortOrder == ReminderSortOrder.DUE_DATE &&
                state.searchQuery.isBlank()

            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (useGrouped) {
                    val now = System.currentTimeMillis()
                    val overdue = state.filteredListReminders.filter { RecurrenceEngine.isOverdue(it, now) }
                    val today = state.filteredListReminders.filter {
                        !RecurrenceEngine.isOverdue(it, now) && RecurrenceEngine.daysUntil(it.dueDateMillis, now) == 0L
                    }
                    val thisWeek = state.filteredListReminders.filter {
                        RecurrenceEngine.daysUntil(it.dueDateMillis, now) in 1..7
                    }
                    val later = state.filteredListReminders.filter {
                        RecurrenceEngine.daysUntil(it.dueDateMillis, now) > 7
                    }

                    if (overdue.isNotEmpty()) {
                        item(key = "grp_overdue") {
                            Text("Overdue", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.mutedRed)
                        }
                        items(overdue, key = { it.id }) { reminder ->
                            SwipeableReminderCard(
                                reminder = reminder,
                                onCardClick = { onReminderClick(reminder.id) },
                                onCompleteClick = { onCompleteClick(reminder) },
                                onSnoozeClick = { onSnoozeClick(reminder.id) }
                            )
                        }
                    }
                    if (today.isNotEmpty()) {
                        item(key = "grp_today") {
                            Text("Today", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.champagneGold)
                        }
                        items(today, key = { it.id }) { reminder ->
                            SwipeableReminderCard(
                                reminder = reminder,
                                onCardClick = { onReminderClick(reminder.id) },
                                onCompleteClick = { onCompleteClick(reminder) },
                                onSnoozeClick = { onSnoozeClick(reminder.id) }
                            )
                        }
                    }
                    if (thisWeek.isNotEmpty()) {
                        item(key = "grp_week") {
                            Text("This Week", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        }
                        items(thisWeek, key = { it.id }) { reminder ->
                            SwipeableReminderCard(
                                reminder = reminder,
                                onCardClick = { onReminderClick(reminder.id) },
                                onCompleteClick = { onCompleteClick(reminder) },
                                onSnoozeClick = { onSnoozeClick(reminder.id) }
                            )
                        }
                    }
                    if (later.isNotEmpty()) {
                        item(key = "grp_later") {
                            Text("Later", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                        }
                        items(later, key = { it.id }) { reminder ->
                            SwipeableReminderCard(
                                reminder = reminder,
                                onCardClick = { onReminderClick(reminder.id) },
                                onCompleteClick = { onCompleteClick(reminder) },
                                onSnoozeClick = { onSnoozeClick(reminder.id) }
                            )
                        }
                    }
                } else {
                    items(state.filteredListReminders, key = { it.id }) { reminder ->
                        SwipeableReminderCard(
                            reminder = reminder,
                            onCardClick = { onReminderClick(reminder.id) },
                            onCompleteClick = { onCompleteClick(reminder) },
                            onSnoozeClick = { onSnoozeClick(reminder.id) }
                        )
                    }
                }
            }
        }
    }
}
