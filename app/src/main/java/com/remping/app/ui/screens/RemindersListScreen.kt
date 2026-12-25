package com.remping.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.ReminderEntity
import com.remping.app.data.ReminderSortOrder
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.ReminderListFilter
import com.remping.app.ui.components.GlassCard
import com.remping.app.ui.components.GlassChip
import com.remping.app.ui.components.ReminderCard
import com.remping.app.ui.theme.RemPingColors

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
    var sortMenuExpanded by remember { mutableStateOf(false) }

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
            Text(
                text = "Reminders",
                style = MaterialTheme.typography.headlineLarge
            )

            Box {
                GlassChip(
                    selected = false,
                    onClick = { sortMenuExpanded = true },
                    accentColor = RemPingColors.Violet
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sort",
                            tint = RemPingColors.Violet,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = state.preferences.sortOrder.label,
                            fontSize = 12.sp,
                            color = RemPingColors.TextPrimary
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

        // Search
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = RemPingColors.TextMuted)
            },
            placeholder = {
                Text("Search bills, people, tasks...", color = RemPingColors.TextMuted)
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RemPingColors.Cyan.copy(alpha = 0.75f),
                unfocusedBorderColor = Color(0x2EFFFFFF),
                focusedContainerColor = Color(0x16FFFFFF),
                unfocusedContainerColor = Color(0x10FFFFFF),
                focusedTextColor = RemPingColors.TextPrimary,
                unfocusedTextColor = RemPingColors.TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
        )

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReminderListFilter.entries.forEach { filter ->
                val accent = when (filter) {
                    ReminderListFilter.BILLS -> RemPingColors.Amber
                    ReminderListFilter.PEOPLE -> RemPingColors.SoftPink
                    ReminderListFilter.OVERDUE -> RemPingColors.OverdueRed
                    ReminderListFilter.COMPLETED -> RemPingColors.Emerald
                    else -> RemPingColors.Cyan
                }
                GlassChip(
                    selected = state.listFilter == filter,
                    onClick = { onFilterChange(filter) },
                    accentColor = accent
                ) {
                    Text(
                        text = filter.label,
                        fontSize = 13.sp,
                        fontWeight = if (state.listFilter == filter) FontWeight.SemiBold else FontWeight.Normal,
                        color = RemPingColors.TextPrimary
                    )
                }
            }
        }

        if (state.filteredListReminders.isEmpty()) {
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = RemPingColors.Violet,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text("No matching reminders", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Try switching filters or tap + to create a new reminder.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
