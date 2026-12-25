package com.remping.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.GlassCard
import com.remping.app.ui.components.ReminderCard
import com.remping.app.ui.theme.RemPingColors
import java.time.LocalTime

@Composable
fun HomeDashboardScreen(
    state: RemPingUiState,
    onReminderClick: (Long) -> Unit,
    onCompleteClick: (ReminderEntity) -> Unit,
    onQuickAddClick: () -> Unit,
    onUpdateUserName: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }

    val greeting = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Greeting & Personalized Welcome
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showNameDialog = true }
                    ) {
                        Text(
                            text = "$greeting, ${state.preferences.userName}",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Name",
                            tint = RemPingColors.TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Here is your personal briefing for today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RemPingColors.TextSecondary
                    )
                }
            }
        }

        // Compact Overview: Due Soon / Due This Week / Due This Month
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BriefingStatCard(
                    label = "Due Soon",
                    count = state.dueSoonCount,
                    accent = RemPingColors.Cyan,
                    modifier = Modifier.weight(1f)
                )
                BriefingStatCard(
                    label = "This Week",
                    count = state.dueThisWeekCount,
                    accent = RemPingColors.Violet,
                    modifier = Modifier.weight(1f)
                )
                BriefingStatCard(
                    label = "This Month",
                    count = state.dueThisMonthCount,
                    accent = RemPingColors.SoftPink,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Overdue Section (highlighted if present)
        if (state.overdueReminders.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Needs Attention",
                    count = state.overdueReminders.size,
                    icon = Icons.Rounded.PriorityHigh,
                    accent = RemPingColors.OverdueRed
                )
            }
            items(state.overdueReminders, key = { "overdue_${it.id}" }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onCardClick = { onReminderClick(reminder.id) },
                    onCompleteClick = { onCompleteClick(reminder) }
                )
            }
        }

        // Today Section
        item {
            SectionHeader(
                title = "Today",
                count = state.todayReminders.size,
                icon = Icons.Rounded.Today,
                accent = RemPingColors.Cyan
            )
        }
        if (state.todayReminders.isEmpty()) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onQuickAddClick)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = RemPingColors.Teal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Nothing due today — tap + to add a reminder in seconds",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RemPingColors.TextSecondary
                        )
                    }
                }
            }
        } else {
            items(state.todayReminders, key = { "today_${it.id}" }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onCardClick = { onReminderClick(reminder.id) },
                    onCompleteClick = { onCompleteClick(reminder) }
                )
            }
        }

        // Important Section
        if (state.importantReminders.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Important",
                    count = state.importantReminders.size,
                    icon = Icons.Rounded.Star,
                    accent = RemPingColors.Amber
                )
            }
            items(state.importantReminders.take(4), key = { "imp_${it.id}" }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onCardClick = { onReminderClick(reminder.id) },
                    onCompleteClick = { onCompleteClick(reminder) }
                )
            }
        }

        // Upcoming Section
        if (state.upcomingReminders.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Upcoming",
                    count = state.upcomingReminders.size,
                    icon = Icons.Rounded.Upcoming,
                    accent = RemPingColors.Violet
                )
            }
            items(state.upcomingReminders.take(5), key = { "up_${it.id}" }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onCardClick = { onReminderClick(reminder.id) },
                    onCompleteClick = { onCompleteClick(reminder) }
                )
            }
        }
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(state.preferences.userName) }
        Dialog(onDismissRequest = { showNameDialog = false }) {
            GlassCard(
                strong = true,
                accentGlow = RemPingColors.Cyan,
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Personalize Greeting", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RemPingColors.Cyan,
                            unfocusedBorderColor = Color(0x33FFFFFF),
                            focusedTextColor = RemPingColors.TextPrimary,
                            unfocusedTextColor = RemPingColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
                        TextButton(onClick = {
                            onUpdateUserName(nameInput)
                            showNameDialog = false
                        }) {
                            Text("Save", color = RemPingColors.Cyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BriefingStatCard(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        accentGlow = accent,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column {
            Text(
                text = count.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = RemPingColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = accent
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    icon: ImageVector,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontSize = 17.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$count",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent
        )
    }
}
