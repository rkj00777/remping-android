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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.remping.app.ui.components.RemPingCardSurface
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingLogoMark
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingSecondaryButton
import com.remping.app.ui.components.SwipeableReminderCard
import com.remping.app.ui.components.minimalIcon
import com.remping.app.ui.theme.RemPingMotion
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingSpacing
import com.remping.app.ui.theme.RemPingThemeTokens
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val headerDateFmt = DateTimeFormatter.ofPattern("EEEE, MMM d")
private val heroDateFmt = DateTimeFormatter.ofPattern("EEE, MMM d • h:mm a")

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
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val listState = rememberLazyListState()

    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36 }
    }
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 0.5f else 1f,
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
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 118.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 1. Compact Scroll-Reactive Header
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
            // Clean-Slate Welcome Hero (genuinely empty user data)
            item {
                Spacer(Modifier.height(6.dp))
                RemPingGlassSurface(
                    shape = RemPingShapes.large,
                    contentPadding = PaddingValues(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "LIFE BRIEFING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            color = colors.champagneGold
                        )
                        Text(
                            text = "Your life, quietly organized.",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Add your first recurring bill, birthday, anniversary, or custom event. RemPing keeps everything privately on this device and pings you right on time.",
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
                Text(
                    text = "Quick start by category",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        CategoryStarterCard(
                            category = ReminderCategory.BILL,
                            onClick = { onQuickAddWithCategory(ReminderCategory.BILL) },
                            modifier = Modifier.weight(1f)
                        )
                        CategoryStarterCard(
                            category = ReminderCategory.BIRTHDAY,
                            onClick = { onQuickAddWithCategory(ReminderCategory.BIRTHDAY) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        CategoryStarterCard(
                            category = ReminderCategory.TASK,
                            onClick = { onQuickAddWithCategory(ReminderCategory.TASK) },
                            modifier = Modifier.weight(1f)
                        )
                        CategoryStarterCard(
                            category = ReminderCategory.FUTURE_ACTIVITY,
                            onClick = { onQuickAddWithCategory(ReminderCategory.FUTURE_ACTIVITY) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            // 2. Large Hero Card highlighting the Next Important Life Event
            item {
                val heroReminder = state.overdueReminders.firstOrNull()
                    ?: state.importantReminders.firstOrNull()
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
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = heroScale
                            scaleY = heroScale
                            alpha = heroAlpha
                        }
                ) {
                    if (heroReminder != null) {
                        val isOverdue = RecurrenceEngine.isOverdue(heroReminder)
                        val dueFormatted = remember(heroReminder.dueDateMillis) {
                            Instant.ofEpochMilli(heroReminder.dueDateMillis)
                                .atZone(ZoneId.systemDefault())
                                .format(heroDateFmt)
                        }
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onReminderClick(heroReminder.id) }
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isOverdue) "OVERDUE • ${heroReminder.category.shortLabel.uppercase()}"
                                    else "NEXT PRIORITY • ${heroReminder.category.shortLabel.uppercase()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.9.sp,
                                    color = if (isOverdue) colors.mutedRed else colors.champagneGold
                                )
                                Text(
                                    text = RecurrenceEngine.formatCountdown(heroReminder.dueDateMillis),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isOverdue) colors.mutedRed else colors.champagneGold
                                )
                            }

                            Text(
                                text = heroReminder.title,
                                style = MaterialTheme.typography.headlineLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = dueFormatted,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                    if (heroReminder.amount != null) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "${heroReminder.currencySymbol}${String.format("%.2f", heroReminder.amount)}",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.champagneGold.copy(alpha = 0.16f))
                                        .border(0.75.dp, colors.champagneGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onCompleteClick(heroReminder)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = colors.champagneGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = heroReminder.category.actionVerb,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "ALL CAUGHT UP",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.9.sp,
                                color = colors.sageGreen
                            )
                            Text("No active reminders pending", style = MaterialTheme.typography.headlineSmall)
                            Text("Tap + below whenever something new comes up.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // 3. Bento Visual Overview Grid (Payments + Today + This Week)
            item {
                val upcomingBills = remember(state.allReminders) {
                    state.allReminders.filter { !it.isCompleted && it.category == ReminderCategory.BILL }
                }
                val nextBill = upcomingBills.firstOrNull()

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    // Left Bento Tile: Payments & Bills
                    RemPingCardSurface(
                        shape = RemPingShapes.large,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                            .clickable {
                                if (nextBill != null) onReminderClick(nextBill.id)
                                else onQuickAddWithCategory(ReminderCategory.BILL)
                            }
                    ) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Payments", fontSize = 12.sp, color = colors.textSecondary)
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = colors.champagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Column {
                                AnimatedContent(
                                    targetState = upcomingBills.size,
                                    transitionSpec = { fadeIn(RemPingMotion.standardTween()) togetherWith fadeOut(RemPingMotion.standardTween()) },
                                    label = "bills_count"
                                ) { count ->
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.displayLarge
                                    )
                                }
                                Text(
                                    text = if (nextBill != null) {
                                        "Next: ${nextBill.title}"
                                    } else {
                                        "No bills pending"
                                    },
                                    fontSize = 11.sp,
                                    color = if (nextBill != null) colors.champagneGold else colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Right Bento Column: Due Today & This Week
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(0.85f)
                    ) {
                        RemPingCardSurface(
                            shape = RemPingShapes.medium,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Today", fontSize = 12.sp, color = colors.textSecondary)
                                AnimatedContent(
                                    targetState = state.todayReminders.size,
                                    transitionSpec = { fadeIn(RemPingMotion.standardTween()) togetherWith fadeOut(RemPingMotion.standardTween()) },
                                    label = "today_count"
                                ) { count ->
                                    Text(
                                        text = count.toString(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (count > 0) colors.champagneGold else colors.textPrimary
                                    )
                                }
                            }
                        }

                        RemPingCardSurface(
                            shape = RemPingShapes.medium,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("This Week", fontSize = 12.sp, color = colors.textSecondary)
                                AnimatedContent(
                                    targetState = state.dueThisWeekCount,
                                    transitionSpec = { fadeIn(RemPingMotion.standardTween()) togetherWith fadeOut(RemPingMotion.standardTween()) },
                                    label = "week_count"
                                ) { count ->
                                    Text(
                                        text = count.toString(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Overdue Section (only when relevant)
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

            // 5. Today's Agenda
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

            // 6. Upcoming Payments & Important
            val upcomingList = state.upcomingReminders
                .filter { it.category == ReminderCategory.BILL || it.isImportant }
                .distinctBy { it.id }
                .take(4)
            if (upcomingList.isNotEmpty()) {
                item {
                    DashboardSectionTitle(
                        title = "Upcoming & Important",
                        count = upcomingList.size
                    )
                }
                items(upcomingList, key = { "up_${it.id}" }) { reminder ->
                    SwipeableReminderCard(
                        reminder = reminder,
                        onCardClick = { onReminderClick(reminder.id) },
                        onCompleteClick = { onCompleteClick(reminder) },
                        onSnoozeClick = { onSnoozeClick(reminder.id) }
                    )
                }
            }

            // 7. Celebration Spotlight
            if (state.peopleReminders.isNotEmpty()) {
                item {
                    DashboardSectionTitle(
                        title = "Celebration Spotlight",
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

            // 8. Clear Add Reminder CTA
            item {
                Spacer(Modifier.height(4.dp))
                RemPingSecondaryButton(
                    text = "Add Reminder",
                    icon = Icons.Outlined.Add,
                    tint = colors.champagneGold,
                    onClick = { onQuickAddWithCategory(null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CategoryStarterCard(
    category: ReminderCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    RemPingCardSurface(
        shape = RemPingShapes.medium,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = category.minimalIcon(),
                contentDescription = null,
                tint = colors.champagneGold,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = category.displayName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.subtitle,
                    fontSize = 11.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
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
            .padding(top = RemPingSpacing.xs)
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
