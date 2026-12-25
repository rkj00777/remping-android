package com.remping.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.remping.app.data.SignInMethod
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingLogoMark
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingSecondaryButton
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingThemeTokens

@Composable
fun LoginScreen(
    onSignIn: (method: SignInMethod, name: String, email: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RemPingThemeTokens.colors
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPhoneMode by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            text = "Quietly organized bills, moments, and plans",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))

        RemPingGlassSurface(
            shape = RemPingShapes.large,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (showPhoneMode) "Sign in with Phone" else "Sign in with Email",
                    style = MaterialTheme.typography.titleMedium
                )

                RemPingTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Your Name",
                    placeholder = "e.g., Rahul",
                    modifier = Modifier.fillMaxWidth()
                )

                AnimatedVisibility(visible = !showPhoneMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        RemPingTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                errorMessage = null
                            },
                            label = "Email",
                            placeholder = "you@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            leadingIcon = { Icon(Icons.Outlined.MailOutline, null, tint = colors.textMuted) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        RemPingTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                            },
                            label = "Password",
                            placeholder = "Minimum 6 characters",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = colors.textMuted) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                AnimatedVisibility(visible = showPhoneMode) {
                    RemPingTextField(
                        value = phoneInput,
                        onValueChange = {
                            phoneInput = it
                            errorMessage = null
                        },
                        label = "Mobile Number",
                        placeholder = "+91 98765 43210",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, null, tint = colors.textMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                errorMessage?.let { err ->
                    Text(text = err, fontSize = 12.sp, color = colors.mutedRed)
                }

                RemPingPrimaryButton(
                    text = if (showPhoneMode) "Continue with Phone" else "Sign In",
                    onClick = {
                        if (showPhoneMode) {
                            if (phoneInput.filter { it.isDigit() }.length < 8) {
                                errorMessage = "Enter a valid mobile number"
                            } else {
                                val resolvedName = name.ifBlank { "Friend" }
                                onSignIn(SignInMethod.PHONE, resolvedName, phoneInput)
                            }
                        } else {
                            if (!email.contains("@") || password.length < 6) {
                                errorMessage = "Enter a valid email and 6+ character password"
                            } else {
                                val resolvedName = name.ifBlank { email.substringBefore("@").replaceFirstChar { it.uppercase() } }
                                onSignIn(SignInMethod.EMAIL, resolvedName, email)
                            }
                        }
                    }
                )

                Text(
                    text = if (showPhoneMode) "Use Email & Password instead" else "Use Phone / Passkey instead",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.champagneGold,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clickable {
                            showPhoneMode = !showPhoneMode
                            errorMessage = null
                        }
                        .padding(vertical = 2.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Alternative Sign-In Methods
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RemPingSecondaryButton(
                text = "Continue with Google",
                icon = Icons.Outlined.AccountCircle,
                tint = colors.textPrimary,
                onClick = {
                    val resolvedName = name.ifBlank { "Google User" }
                    onSignIn(SignInMethod.GOOGLE, resolvedName, email)
                },
                modifier = Modifier.fillMaxWidth()
            )

            RemPingSecondaryButton(
                text = "Continue with Passkey / Biometric",
                icon = Icons.Outlined.Fingerprint,
                tint = colors.champagneGold,
                onClick = {
                    val resolvedName = name.ifBlank { "Friend" }
                    onSignIn(SignInMethod.PHONE, resolvedName, "")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSignIn(SignInMethod.GUEST, name.ifBlank { "Friend" }, "")
                    }
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = "Continue offline as Guest",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
            }
        }
    }
}
