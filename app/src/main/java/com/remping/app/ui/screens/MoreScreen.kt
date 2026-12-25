package com.remping.app.ui.screens

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.remping.app.data.CompletionHistoryEntity
import com.remping.app.data.ThemeMode
import com.remping.app.ui.RemPingUiState
import com.remping.app.ui.components.RemPingCardSurface
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingSecondaryButton
import com.remping.app.ui.components.RemPingStatusIndicator
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingSpacing
import com.remping.app.ui.theme.RemPingThemeTokens
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val moreHistoryFmt = DateTimeFormatter.ofPattern("MMM d • h:mm a")

@Composable
fun MoreScreen(
    state: RemPingUiState,
    recentHistory: List<CompletionHistoryEntity>,
    onOpenTimeline: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onUserNameChange: (String) -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showNameDialog by remember { mutableStateOf(false) }

    fun checkNotifications(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun checkExactAlarms(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else {
            true
        }

    var notificationsEnabled by remember { mutableStateOf(checkNotifications()) }
    var exactAlarmsGranted by remember { mutableStateOf(checkExactAlarms()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = checkNotifications()
                exactAlarmsGranted = checkExactAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text("More", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Schedule views, device readiness & local preferences",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Upcoming Timeline Shortcut
        item {
            RemPingCardSurface(
                shape = RemPingShapes.medium,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenTimeline)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Outlined.Timeline,
                            contentDescription = null,
                            tint = colors.champagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Upcoming Timeline", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Chronological view grouped by Today, Tomorrow & This Week",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textMuted
                    )
                }
            }
        }

        // Device Readiness & Permissions (live-refreshed on ON_RESUME)
        item {
            RemPingCardSurface(
                shape = RemPingShapes.medium,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Device Readiness", style = MaterialTheme.typography.titleMedium)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.NotificationsActive, null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Notifications", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                                Text("Tap to manage OS alert channel", fontSize = 11.sp, color = colors.textMuted)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        RemPingStatusIndicator(
                            text = if (notificationsEnabled) "Allowed" else "Blocked",
                            color = if (notificationsEnabled) colors.sageGreen else colors.mutedRed
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    val intent = Intent(
                                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    runCatching { context.startActivity(intent) }
                                }
                            }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Alarm, null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Exact Alarms", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                                Text(
                                    if (exactAlarmsGranted) "On-time delivery active" else "Tap to allow exact timing",
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        RemPingStatusIndicator(
                            text = if (exactAlarmsGranted) "Exact" else "Fallback",
                            color = if (exactAlarmsGranted) colors.sageGreen else colors.softAmber
                        )
                    }
                }
            }
        }

        // Appearance (Phone / Dark / Light)
        item {
            RemPingCardSurface(
                shape = RemPingShapes.medium,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            RemPingFilterChip(
                                selected = state.preferences.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Local Profile & Default Currency
        item {
            RemPingCardSurface(
                shape = RemPingShapes.medium,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showNameDialog = true }
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Local Profile", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${state.preferences.userName} • Stored offline on this device",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                        Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.champagneGold)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Default Currency", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("₹", "$", "€", "£").forEach { sym ->
                                RemPingFilterChip(
                                    selected = state.preferences.defaultCurrency == sym,
                                    onClick = { onCurrencyChange(sym) }
                                ) {
                                    Text(sym, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                }
                            }
                        }
                    }

                    RemPingSecondaryButton(
                        text = "Update Local Profile",
                        icon = Icons.Outlined.PersonOutline,
                        onClick = onSwitchProfile,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Recent Completion History
        if (recentHistory.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Recent Activity", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                }
            }
            items(recentHistory.take(8), key = { "hist_${it.id}" }) { entry ->
                val dateStr = Instant.ofEpochMilli(entry.completedAtMillis)
                    .atZone(ZoneId.systemDefault())
                    .format(moreHistoryFmt)
                RemPingCardSurface(
                    shape = RemPingShapes.small,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.reminderTitle, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                            Text(dateStr, fontSize = 11.sp, color = colors.textSecondary)
                        }
                        if (entry.amountPaid != null) {
                            Text(
                                text = "${entry.currencySymbol}${String.format("%.0f", entry.amountPaid)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.sageGreen
                            )
                        } else {
                            Text("Done", fontSize = 11.sp, color = colors.sageGreen)
                        }
                    }
                }
            }
        }
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(state.preferences.userName) }
        Dialog(onDismissRequest = { showNameDialog = false }) {
            RemPingGlassSurface(
                shape = RemPingShapes.large,
                contentPadding = PaddingValues(RemPingSpacing.xl),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Your Name", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(12.dp))
                    RemPingTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = "Display Name",
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showNameDialog = false }) {
                            Text("Cancel", color = colors.textSecondary)
                        }
                        TextButton(onClick = {
                            onUserNameChange(nameInput)
                            showNameDialog = false
                        }) {
                            Text("Save", color = colors.champagneGold, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
