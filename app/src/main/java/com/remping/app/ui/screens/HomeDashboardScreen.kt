package com.remping.app.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.PersonCard
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingLogoMark
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.SwipeableReminderCard
import com.remping.app.ui.components.minimalIcon
import com.remping.app.ui.theme.RemPingMotion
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
    onSnoozeClick: (Long) -> Unit,
    onQuickAddWithCategory: (ReminderCategory?) -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()

    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36 }
    }
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 0.55f else 1f,
        animationSpec = RemPingMotion.standardTween(),
        label = "header_alpha"
    )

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
    val hasAnyReminders = state.allReminders.isNotEmpty()

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Scroll-reactive Brand + Greeting + Notification Status + Profile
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
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = todayDateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.alpha(subtitleAlpha)
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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

        if (!hasAnyReminders) {
            // Clean-Slate Welcome Hero (no fake totals or sample data)
            item {
                Spacer(Modifier.height(8.dp))
                RemPingGlassSurface(
                    shape = RemPingShapes.large,
                    contentPadding = PaddingValues(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Your life, quietly organized.",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Add your first recurring bill, birthday, anniversary, or future plan. RemPing keeps everything on this device and pings you right on time.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(2.dp))
                        RemPingPrimaryButton(
                            text = "Add your first reminder",
                            onClick = { onQuickAddWithCategory(null) }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Or start with a category",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        ReminderCategory.BILL,
                        ReminderCategory.BIRTHDAY,
                        ReminderCategory.TASK,
                        ReminderCategory.FUTURE_ACTIVITY
                    ).forEach { cat ->
                        RemPingFilterChip(
                            selected = false,
                            onClick = { onQuickAddWithCategory(cat) },
                            useGoldHighlight = false,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = cat.minimalIcon(),
                                    contentDescription = null,
                                    tint = colors.champagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = cat.shortLabel,
                                    fontSize = 11.sp,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Contextual Hero Briefing Card
            item {
                val nextUrgent = state.overdueReminders.firstOrNull()
                    ?: state.todayReminders.firstOrNull()
                    ?: state.upcomingReminders.firstOrNull()

                val heroProgress by remember {
                    derivedStateOf {
                        if (listState.firstVisibleItemIndex > 0) 1f
                        else (listState.firstVisibleItemScrollOffset / 240f).coerceIn(0f, 1f)
                    }
                }
                val heroScale by animateFloatAsState(
                    targetValue = 1f - (0.03f * heroProgress),
                    animationSpec = RemPingMotion.standardTween(),
                    label = "hero_scale"
                )
                val heroAlpha by animateFloatAsState(
                    targetValue = 1f - (0.14f * heroProgress),
                    animationSpec = RemPingMotion.standardTween(),
                    label = "hero_alpha"
                )

                RemPingGlassSurface(
                    shape = RemPingShapes.large,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = heroScale
                            scaleY = heroScale
                            alpha = heroAlpha
                        }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (nextUrgent != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onReminderClick(nextUrgent.id) }
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.overdueReminders.isNotEmpty()) "NEEDS ATTENTION" else "NEXT ON YOUR HORIZON",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.8.sp,
                                        color = if (state.overdueReminders.isNotEmpty()) colors.mutedRed else colors.champagneGold
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = nextUrgent.title,
                                        style = MaterialTheme.typography.headlineSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = RecurrenceEngine.formatCountdown(nextUrgent.dueDateMillis),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.overdueReminders.isNotEmpty()) colors.mutedRed else colors.champagneGold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.75.dp)
                                    .background(colors.hairlineBorder)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OverviewMetric(
                                label = "Today",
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
            }

            // Overdue Section (only when relevant)
            if (state.overdueReminders.isNotEmpty()) {
                item {
                    DashboardSectionTitle(
                        title = "Needs Attention",
                        count = state.overdueReminders.size,
                        isAlert = true
                    )
                }
                items(state.overdueReminders, key = { "overdue_${it.id}" }) { reminder ->
                    SwipeableReminderCard(
                        reminder = reminder,
                        onCardClick = { onReminderClick(reminder.id) },
                        onCompleteClick = { onCompleteClick(reminder) },
                        onSnoozeClick = { onSnoozeClick(reminder.id) }
                    )
                }
            }

            // Upcoming Payments & Important
            val billsAndImportant = (state.upcomingReminders.filter { it.category == ReminderCategory.BILL || it.isImportant })
                .distinctBy { it.id }
                .take(3)
            if (billsAndImportant.isNotEmpty()) {
                item {
                    DashboardSectionTitle(
                        title = "Payments & Important",
                        count = billsAndImportant.size
                    )
                }
                items(billsAndImportant, key = { "imp_${it.id}" }) { reminder ->
                    SwipeableReminderCard(
                        reminder = reminder,
                        onCardClick = { onReminderClick(reminder.id) },
                        onCompleteClick = { onCompleteClick(reminder) },
                        onSnoozeClick = { onSnoozeClick(reminder.id) }
                    )
                }
            }

            // Today's Agenda
            if (state.todayReminders.isNotEmpty()) {
                item {
                    DashboardSectionTitle(
                        title = "Today's Agenda",
                        count = state.todayReminders.size
                    )
                }
                items(state.todayReminders, key = { "today_${it.id}" }) { reminder ->
                    SwipeableReminderCard(
                        reminder = reminder,
                        onCardClick = { onReminderClick(reminder.id) },
                        onCompleteClick = { onCompleteClick(reminder) },
                        onSnoozeClick = { onSnoozeClick(reminder.id) }
                    )
                }
            }

            // Upcoming Birthdays & Anniversaries
            if (state.peopleReminders.isNotEmpty()) {
                item {
                    DashboardSectionTitle(
                        title = "Upcoming Celebrations",
                        count = state.peopleReminders.size
                    )
                }
                items(state.peopleReminders.take(2), key = { "celeb_${it.id}" }) { person ->
                    PersonCard(
                        reminder = person,
                        onClick = { onReminderClick(person.id) }
                    )
                }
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
        AnimatedContent(
            targetState = count,
            transitionSpec = { fadeIn(RemPingMotion.standardTween()) togetherWith fadeOut(RemPingMotion.standardTween()) },
            label = "metric_count"
        ) { targetCount ->
            Text(
                text = targetCount.toString(),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (highlight) colors.champagneGold else colors.textPrimary
            )
        }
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
            .height(30.dp)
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
