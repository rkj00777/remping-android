package com.remping.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.ui.components.RemPingCardSurface
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingLogoMark
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun LoginScreen(
    initialName: String = "",
    onContinueOffline: (name: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    var name by remember(initialName) {
        mutableStateOf(if (initialName == "Friend") "" else initialName)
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
        Text(
            text = "RemPing",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Private, offline-first personal life organizer",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))

        // Primary Offline Local Profile Onboarding
        RemPingGlassSurface(
            shape = RemPingShapes.large,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Local Profile",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Your reminders, bills, and milestones are stored privately on this device. No account required.",
                    style = MaterialTheme.typography.bodyMedium
                )

                RemPingTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Your Name (optional)",
                    placeholder = "e.g., Rahul",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                RemPingPrimaryButton(
                    text = "Continue Offline",
                    onClick = { onContinueOffline(name.trim().ifEmpty { "Friend" }) }
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Honest Future Cloud / Account Sign-In Options (Disabled / Coming Soon)
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Cloud Sync & Accounts",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            ComingSoonAuthRow(
                icon = Icons.Outlined.AccountCircle,
                label = "Google Sign-In"
            )
            ComingSoonAuthRow(
                icon = Icons.Outlined.MailOutline,
                label = "Email & Password"
            )
            ComingSoonAuthRow(
                icon = Icons.Outlined.PhoneAndroid,
                label = "Phone & Passkey"
            )
            ComingSoonAuthRow(
                icon = Icons.Outlined.Fingerprint,
                label = "Biometric App Lock"
            )
        }
    }
}

@Composable
private fun ComingSoonAuthRow(
    icon: ImageVector,
    label: String
) {
    val colors = RemPingThemeTokens.colors
    RemPingCardSurface(
        shape = RemPingShapes.small,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.secondarySurface)
                    .border(0.75.dp, colors.hairlineBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Coming Soon",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
            }
        }
    }
}
