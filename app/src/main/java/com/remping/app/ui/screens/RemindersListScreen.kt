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
import com.remping.app.data.ReminderEntity
import com.remping.app.data.ReminderSortOrder
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.ReminderListFilter
import com.remping.app.ui.components.RemPingEmptyState
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.components.ReminderCard
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun RemindersListScreen(
    state: RemPingUiState,
    onFilterChange: (ReminderListFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onSortChange: (ReminderSortOrder) -> Unit,
    onReminderClick: (Long) -> Unit,
    onCompleteClick: (ReminderEntity) -> Unit,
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
            Text("Reminders", style = MaterialTheme.typography.headlineLarge)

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

        // Primary compact filters + secondary status filters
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
                RemPingEmptyState(
                    icon = Icons.Outlined.Inbox,
                    title = "No matching reminders",
                    subtitle = "Try another filter or tap + below to create a reminder."
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.filteredListReminders, key = { it.id }) { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onCardClick = { onReminderClick(reminder.id) },
                        onCompleteClick = { onCompleteClick(reminder) }
                    )
                }
            }
        }
    }
}
