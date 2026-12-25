package com.remping.app.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.RemPingEmptyState
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingLogoMark
import com.remping.app.ui.components.ReminderCard
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingSpacing
import com.remping.app.ui.theme.RemPingThemeTokens
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val headerDateFmt = DateTimeFormatter.ofPattern("EEEE, MMM d")

@Composable
fun HomeDashboardScreen(
    state: RemPingUiState,
    onReminderClick: (Long) -> Unit,
    onCompleteClick: (ReminderEntity) -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val greeting = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val todayDateText = remember { LocalDate.now().format(headerDateFmt) }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Minimalist Brand + Greeting + Notification Status + Profile Shortcut
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    RemPingLogoMark()
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "$greeting, ${state.preferences.userName}",
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                            text = todayDateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Notification status shortcut
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.hairlineBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (notificationsEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                                contentDescription = "Notification Status",
                                tint = if (notificationsEnabled) colors.sageGreen else colors.softAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (notificationsEnabled) "Alerts on" else "Enable",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Profile / Settings shortcut
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.hairlineBorder, CircleShape)
                            .clickable(onClick = onOpenMore),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonOutline,
                            contentDescription = "Profile and Settings",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        // Selective Glassmorphism: Overview Summary Card
        item {
            Spacer(Modifier.height(2.dp))
            RemPingGlassSurface(
                shape = RemPingShapes.large,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OverviewMetric(
                        label = "Due Today",
                        count = state.todayReminders.size,
                        highlight = state.todayReminders.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                    VerticalHairline()
                    OverviewMetric(
                        label = "This Week",
                        count = state.dueThisWeekCount,
                        highlight = false,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalHairline()
                    OverviewMetric(
                        label = "This Month",
                        count = state.dueThisMonthCount,
                        highlight = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Overdue Section (Only shown when relevant)
        if (state.overdueReminders.isNotEmpty()) {
            item {
                DashboardSectionTitle(
                    title = "Overdue",
                    count = state.overdueReminders.size,
                    isAlert = true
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

        // Due Today Section
        item {
            DashboardSectionTitle(
                title = "Due Today",
                count = state.todayReminders.size
            )
        }
        if (state.todayReminders.isEmpty()) {
            item {
                RemPingEmptyState(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Clear for today",
                    subtitle = "No reminders due today. Tap + below to add one anytime."
                )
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

        // Upcoming Section
        if (state.upcomingReminders.isNotEmpty()) {
            item {
                DashboardSectionTitle(
                    title = "Upcoming",
                    count = state.upcomingReminders.size
                )
            }
            items(state.upcomingReminders.take(6), key = { "upcoming_${it.id}" }) { reminder ->
                ReminderCard(
                    reminder = reminder,
                    onCardClick = { onReminderClick(reminder.id) },
                    onCompleteClick = { onCompleteClick(reminder) }
                )
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    label: String,
    count: Int,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = count.toString(),
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) colors.champagneGold else colors.textPrimary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun VerticalHairline() {
    val colors = RemPingThemeTokens.colors
    Box(
        modifier = Modifier
            .width(0.75.dp)
            .height(28.dp)
            .background(colors.hairlineBorder)
    )
}

@Composable
private fun DashboardSectionTitle(
    title: String,
    count: Int,
    isAlert: Boolean = false
) {
    val colors = RemPingThemeTokens.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = RemPingSpacing.sm)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isAlert) colors.mutedRed else colors.textPrimary
        )
        Text(
            text = "$count",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isAlert) colors.mutedRed else colors.textMuted
        )
    }
}
