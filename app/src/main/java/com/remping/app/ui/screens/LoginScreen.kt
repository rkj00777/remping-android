package com.remping.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.ThemeMode
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingLogoMark
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.theme.RemPingMotion
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun LoginScreen(
    initialName: String = "",
    currentTheme: ThemeMode = ThemeMode.SYSTEM,
    currentCurrency: String = "₹",
    currentDefaultHour: Int = 9,
    onThemeChange: (ThemeMode) -> Unit = {},
    onCurrencyChange: (String) -> Unit = {},
    onDefaultHourChange: (Int) -> Unit = {},
    onContinueOffline: (name: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    var step by remember { mutableIntStateOf(0) }
    var name by remember(initialName) {
        mutableStateOf(if (initialName == "Friend") "" else initialName)
    }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    val resolvedName = name.trim().ifEmpty { "Friend" }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onContinueOffline(resolvedName)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 28.dp)
            .imePadding()
    ) {
        RemPingLogoMark()
        Spacer(Modifier.height(14.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(RemPingMotion.standardTween()) togetherWith fadeOut(RemPingMotion.standardTween()) },
            label = "onboarding_step"
        ) { currentStep ->
            when (currentStep) {
                0 -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Never miss what matters.",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "A calm, private personal life organizer — stored 100% offline on your device.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(24.dp))

                        RemPingGlassSurface(
                            shape = RemPingShapes.large,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                ValuePillarRow(
                                    icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    title = "Bills & Renewals",
                                    subtitle = "Track recurring payments with advance alerts"
                                )
                                ValuePillarRow(
                                    icon = Icons.Outlined.Cake,
                                    title = "Birthdays & Anniversaries",
                                    subtitle = "Remember milestones and people who matter"
                                )
                                ValuePillarRow(
                                    icon = Icons.AutoMirrored.Outlined.EventNote,
                                    title = "Tasks & Future Plans",
                                    subtitle = "Natural-language quick add without calendar clutter"
                                )
                            }
                        }

                        Spacer(Modifier.height(22.dp))
                        RemPingPrimaryButton(
                            text = "Get Started",
                            onClick = { step = 1 }
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Skip setup",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clickable { onContinueOffline(resolvedName) }
                                .padding(vertical = 8.dp, horizontal = 16.dp)
                        )
                    }
                }

                1 -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Make it yours",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Optional preferences you can change anytime in More.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(20.dp))

                        RemPingGlassSurface(
                            shape = RemPingShapes.large,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                RemPingTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Display Name (optional)",
                                    placeholder = "e.g., Rahul",
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Appearance", style = MaterialTheme.typography.labelMedium)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        ThemeMode.entries.forEach { mode ->
                                            RemPingFilterChip(
                                                selected = currentTheme == mode,
                                                onClick = { onThemeChange(mode) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(mode.label, fontSize = 12.sp, color = colors.textPrimary)
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Currency", style = MaterialTheme.typography.labelMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("₹", "$", "€", "£").forEach { sym ->
                                            RemPingFilterChip(
                                                selected = currentCurrency == sym,
                                                onClick = { onCurrencyChange(sym) }
                                            ) {
                                                Text(sym, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                            }
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Default Reminder Time", style = MaterialTheme.typography.labelMedium)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        listOf(9 to "9 AM", 10 to "10 AM", 18 to "6 PM", 20 to "8 PM").forEach { (hr, lbl) ->
                                            RemPingFilterChip(
                                                selected = currentDefaultHour == hr,
                                                onClick = { onDefaultHourChange(hr) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(lbl, fontSize = 12.sp, color = colors.textPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        RemPingPrimaryButton(
                            text = "Continue",
                            onClick = { step = 2 }
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Skip for now",
                            fontSize = 13.sp,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clickable { step = 2 }
                                .padding(vertical = 8.dp, horizontal = 16.dp)
                        )
                    }
                }

                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Timely alerts, never spam",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "RemPing only notifies you when a bill is due, a milestone arrives, or an advance alert triggers.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(24.dp))

                        RemPingGlassSurface(
                            shape = RemPingShapes.large,
                            contentPadding = PaddingValues(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = colors.champagneGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text("On-Device Notifications", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "Mark bills paid or snooze 1 hour directly from your notification shade.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(22.dp))
                        RemPingPrimaryButton(
                            text = "Enable Alerts & Finish",
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onContinueOffline(resolvedName)
                                }
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Maybe later",
                            fontSize = 13.sp,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clickable { onContinueOffline(resolvedName) }
                                .padding(vertical = 8.dp, horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ValuePillarRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = RemPingThemeTokens.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.champagneGold,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, fontSize = 12.sp, color = colors.textSecondary)
        }
    }
}
