package com.remping.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.remping.app.data.NaturalInputParser
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.components.GlassCard
import com.remping.app.ui.components.GlassChip
import com.remping.app.ui.components.icon
import com.remping.app.ui.theme.RemPingColors
import com.remping.app.ui.theme.accentColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val quickDateFmt = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
private val quickTimeFmt = DateTimeFormatter.ofPattern("h:mm a")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddScreen(
    editingReminder: ReminderEntity?,
    initialCategory: ReminderCategory?,
    editSingleOccurrenceOnly: Boolean,
    defaultCurrency: String,
    onBack: () -> Unit,
    onSave: (
        editingId: Long?,
        title: String,
        category: ReminderCategory,
        dueDateMillis: Long,
        recurrence: RecurrenceType,
        customInterval: Int,
        amount: Double?,
        currencySymbol: String,
        isAutoPay: Boolean,
        isImportant: Boolean,
        leadMinutes: Int,
        personName: String,
        relationship: String,
        milestoneYear: Int?,
        notes: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isEditing = editingReminder != null

    var category by remember(editingReminder, initialCategory) {
        mutableStateOf(editingReminder?.category ?: initialCategory ?: ReminderCategory.TASK)
    }
    var title by remember(editingReminder) { mutableStateOf(editingReminder?.title ?: "") }
    var amountText by remember(editingReminder) { mutableStateOf(editingReminder?.amount?.toString() ?: "") }
    var currency by remember(editingReminder, defaultCurrency) {
        mutableStateOf(editingReminder?.currencySymbol ?: defaultCurrency)
    }
    var isAutoPay by remember(editingReminder) { mutableStateOf(editingReminder?.isAutoPay ?: false) }
    var isImportant by remember(editingReminder) { mutableStateOf(editingReminder?.isImportant ?: false) }
    var recurrence by remember(editingReminder, initialCategory) {
        mutableStateOf(
            editingReminder?.recurrence ?: when (initialCategory) {
                ReminderCategory.BILL -> RecurrenceType.MONTHLY
                ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> RecurrenceType.YEARLY
                else -> RecurrenceType.NONE
            }
        )
    }
    var customIntervalText by remember(editingReminder) {
        mutableStateOf((editingReminder?.customInterval ?: 1).toString())
    }
    var leadMinutes by remember(editingReminder, initialCategory) {
        mutableIntStateOf(
            editingReminder?.leadMinutes ?: when (initialCategory) {
                ReminderCategory.BILL, ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> 1440
                else -> 0
            }
        )
    }
    var personName by remember(editingReminder) { mutableStateOf(editingReminder?.personName ?: "") }
    var relationship by remember(editingReminder) { mutableStateOf(editingReminder?.relationship ?: "") }
    var milestoneYearText by remember(editingReminder) {
        mutableStateOf(editingReminder?.milestoneYear?.toString() ?: "")
    }
    var notes by remember(editingReminder) { mutableStateOf(editingReminder?.notes ?: "") }

    val initialDue = remember(editingReminder) {
        editingReminder?.dueDateMillis ?: ZonedDateTime.now().plusDays(1)
            .withHour(9).withMinute(0).withSecond(0).withNano(0)
            .toInstant().toEpochMilli()
    }
    var dueMillis by remember(editingReminder) { mutableLongStateOf(initialDue) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCustomLeadDialog by remember { mutableStateOf(false) }
    var voiceStatusHint by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                title = spoken
                val parsed = NaturalInputParser.parse(spoken)
                parsed.suggestedCategory?.let { category = it }
                parsed.suggestedAmount?.let { amountText = it.toString() }
                parsed.suggestedCurrency?.let { currency = it }
                parsed.suggestedRecurrence?.let { recurrence = it }
                parsed.suggestedDueMillis?.let { dueMillis = it }
                voiceStatusHint = "Captured from voice"
            }
        }
    }

    val accent by animateColorAsState(targetValue = category.accentColor(), label = "quickadd_accent")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x18FFFFFF))
                        .border(1.dp, Color(0x2EFFFFFF), CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = RemPingColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = when {
                            editSingleOccurrenceOnly -> "Edit This Occurrence"
                            isEditing -> "Edit Reminder"
                            else -> "Quick Add"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = category.displayName,
                        fontSize = 12.sp,
                        color = accent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isImportant) RemPingColors.Amber.copy(alpha = 0.2f) else Color(0x14FFFFFF))
                    .border(
                        1.dp,
                        if (isImportant) RemPingColors.Amber.copy(alpha = 0.7f) else Color(0x29FFFFFF),
                        CircleShape
                    )
                    .clickable { isImportant = !isImportant },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isImportant) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Mark Important",
                    tint = if (isImportant) RemPingColors.Amber else RemPingColors.TextSecondary
                )
            }
        }

        // Core Natural Prompt + Voice Input UI
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            accentGlow = accent,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "What do you want to remember?",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RemPingColors.TextPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { newVal ->
                            title = newVal
                            if (!isEditing && newVal.length > 5) {
                                val parsed = NaturalInputParser.parse(newVal)
                                parsed.suggestedAmount?.let { if (amountText.isEmpty()) amountText = it.toString() }
                                parsed.suggestedCurrency?.let { currency = it }
                            }
                        },
                        placeholder = {
                            Text(
                                "e.g., Pay electricity ₹1850 tomorrow, Mom birthday...",
                                color = RemPingColors.TextMuted
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        colors = remPingFieldColors(accent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(accent.copy(alpha = 0.2f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .clickable {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "What do you want to remember?")
                                }
                                runCatching { speechLauncher.launch(intent) }
                                    .onFailure { voiceStatusHint = "Voice input unavailable on this device" }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice Input",
                            tint = accent
                        )
                    }
                }

                voiceStatusHint?.let { hint ->
                    Text(text = hint, fontSize = 11.sp, color = RemPingColors.Cyan)
                }
            }
        }

        // Category Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Category", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = RemPingColors.TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReminderCategory.entries.forEach { cat ->
                    val catAccent = cat.accentColor()
                    GlassChip(
                        selected = category == cat,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            category = cat
                            if (!isEditing) {
                                recurrence = when (cat) {
                                    ReminderCategory.BILL -> RecurrenceType.MONTHLY
                                    ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> RecurrenceType.YEARLY
                                    else -> RecurrenceType.NONE
                                }
                                leadMinutes = when (cat) {
                                    ReminderCategory.BILL, ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> 1440
                                    ReminderCategory.FUTURE_ACTIVITY -> 4320
                                    else -> 0
                                }
                            }
                        },
                        accentColor = catAccent
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = cat.icon(),
                                contentDescription = null,
                                tint = if (category == cat) catAccent else RemPingColors.TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(cat.shortLabel, fontSize = 13.sp, color = RemPingColors.TextPrimary)
                        }
                    }
                }
            }
            Text(category.helperHint, fontSize = 12.sp, color = RemPingColors.TextMuted)
        }

        // SCREEN 3: BILL / PAYMENT SPECIFIC FIELDS
        AnimatedVisibility(
            visible = category == ReminderCategory.BILL,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                amountText = input
                            }
                        },
                        label = { Text("Amount") },
                        placeholder = { Text("0.00", color = RemPingColors.TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = remPingFieldColors(accent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("₹", "$", "€", "£").forEach { sym ->
                            GlassChip(
                                selected = currency == sym,
                                onClick = { currency = sym },
                                accentColor = accent
                            ) {
                                Text(sym, fontWeight = FontWeight.Bold, color = RemPingColors.TextPrimary)
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x14FFFFFF))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Pay Reminder Only", fontSize = 14.sp, color = RemPingColors.TextPrimary)
                        Text(
                            "Payments are never marked paid without your confirmation",
                            fontSize = 11.sp,
                            color = RemPingColors.TextMuted
                        )
                    }
                    Switch(
                        checked = isAutoPay,
                        onCheckedChange = { isAutoPay = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = RemPingColors.Emerald.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }

        // SCREEN 4: BIRTHDAY / ANNIVERSARY SPECIFIC FIELDS
        AnimatedVisibility(
            visible = category == ReminderCategory.BIRTHDAY || category == ReminderCategory.ANNIVERSARY,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Person's Name") },
                    placeholder = { Text("e.g., Ananya Sharma", color = RemPingColors.TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = remPingFieldColors(accent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = relationship,
                        onValueChange = { relationship = it },
                        label = { Text("Relationship") },
                        placeholder = { Text("Family, Friend...", color = RemPingColors.TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = remPingFieldColors(accent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = milestoneYearText,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) milestoneYearText = it },
                        label = { Text(if (category == ReminderCategory.BIRTHDAY) "Birth Year" else "Start Year") },
                        placeholder = { Text("Optional", color = RemPingColors.TextMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = remPingFieldColors(accent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Family", "Spouse", "Friend", "Colleague").forEach { rel ->
                        GlassChip(
                            selected = relationship.equals(rel, ignoreCase = true),
                            onClick = { relationship = rel },
                            accentColor = accent
                        ) {
                            Text(rel, fontSize = 12.sp, color = RemPingColors.TextPrimary)
                        }
                    }
                }
            }
        }

        // Date & Time Presets
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Due Date & Time", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = RemPingColors.TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Today" to LocalDate.now(),
                    "Tomorrow" to LocalDate.now().plusDays(1),
                    "+7 Days" to LocalDate.now().plusDays(7),
                    "+1 Month" to LocalDate.now().plusMonths(1)
                ).forEach { (label, date) ->
                    GlassChip(
                        selected = false,
                        onClick = { dueMillis = applyPresetDate(dueMillis, date) },
                        accentColor = RemPingColors.Cyan
                    ) {
                        Text(label, fontSize = 12.sp, color = RemPingColors.TextPrimary)
                    }
                }
            }

            val zdt = remember(dueMillis) {
                Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x16FFFFFF))
                        .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(zdt.format(quickDateFmt), fontSize = 13.sp, color = RemPingColors.TextPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x16FFFFFF))
                        .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
                        .clickable { showTimePicker = true }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(zdt.format(quickTimeFmt), fontSize = 13.sp, color = RemPingColors.TextPrimary)
                    }
                }
            }
        }

        // Repeat Frequency
        if (!editSingleOccurrenceOnly) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Repeat", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = RemPingColors.TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecurrenceType.entries.forEach { rec ->
                        GlassChip(
                            selected = recurrence == rec,
                            onClick = { recurrence = rec },
                            accentColor = accent
                        ) {
                            Text(rec.label, fontSize = 12.sp, color = RemPingColors.TextPrimary)
                        }
                    }
                }
                if (recurrence == RecurrenceType.EVERY_X_DAYS || recurrence == RecurrenceType.CUSTOM_MONTHS) {
                    OutlinedTextField(
                        value = customIntervalText,
                        onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) customIntervalText = it },
                        label = {
                            Text(if (recurrence == RecurrenceType.EVERY_X_DAYS) "Every how many days?" else "Every how many months?")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = remPingFieldColors(accent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Notification Timing Presets
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Notification Timing", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = RemPingColors.TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = listOf(
                    0 to "On due date",
                    1440 to "1 day before",
                    4320 to "3 days before",
                    10080 to "7 days before"
                )
                presets.forEach { (mins, label) ->
                    GlassChip(
                        selected = leadMinutes == mins,
                        onClick = { leadMinutes = mins },
                        accentColor = accent
                    ) {
                        Text(label, fontSize = 12.sp, color = RemPingColors.TextPrimary)
                    }
                }
                GlassChip(
                    selected = leadMinutes !in listOf(0, 1440, 4320, 10080),
                    onClick = { showCustomLeadDialog = true },
                    accentColor = accent
                ) {
                    Text("Custom", fontSize = 12.sp, color = RemPingColors.TextPrimary)
                }
            }
        }

        // Notes
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes (optional)") },
            placeholder = { Text("Account #, gift ideas, location...", color = RemPingColors.TextMuted) },
            maxLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            colors = remPingFieldColors(accent),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Save CTA
        val effectiveTitle = title.ifBlank {
            if (personName.isNotBlank() && category == ReminderCategory.BIRTHDAY) "$personName's Birthday"
            else if (personName.isNotBlank() && category == ReminderCategory.ANNIVERSARY) "$personName Anniversary"
            else ""
        }
        val canSave = effectiveTitle.isNotBlank()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = if (canSave) {
                            listOf(accent.copy(alpha = 0.85f), RemPingColors.Indigo.copy(alpha = 0.85f))
                        } else {
                            listOf(Color(0x22FFFFFF), Color(0x16FFFFFF))
                        }
                    )
                )
                .border(1.dp, if (canSave) Color(0x88FFFFFF) else Color(0x22FFFFFF), RoundedCornerShape(18.dp))
                .clickable(enabled = canSave) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(
                        editingReminder?.id,
                        effectiveTitle,
                        category,
                        dueMillis,
                        recurrence,
                        customIntervalText.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                        amountText.toDoubleOrNull(),
                        currency,
                        isAutoPay,
                        isImportant,
                        leadMinutes,
                        personName,
                        relationship,
                        milestoneYearText.toIntOrNull(),
                        notes
                    )
                }
                .padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isEditing) "Save Changes" else "Save Reminder",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (canSave) Color.White else RemPingColors.TextMuted
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDatePicker) {
        val currentLocal = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val initialUtc = currentLocal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtc)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { utc ->
                        val picked = Instant.ofEpochMilli(utc).atZone(ZoneOffset.UTC).toLocalDate()
                        dueMillis = applyPresetDate(dueMillis, picked)
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val cur = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault()).toLocalTime()
        val timeState = rememberTimePickerState(initialHour = cur.hour, initialMinute = cur.minute)
        Dialog(onDismissRequest = { showTimePicker = false }) {
            GlassCard(strong = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = timeState)
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        TextButton(onClick = {
                            val zdt = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault())
                            dueMillis = zdt.withHour(timeState.hour).withMinute(timeState.minute)
                                .withSecond(0).withNano(0).toInstant().toEpochMilli()
                            showTimePicker = false
                        }) { Text("OK") }
                    }
                }
            }
        }
    }

    if (showCustomLeadDialog) {
        var hoursText by remember { mutableStateOf((leadMinutes / 60).coerceAtLeast(1).toString()) }
        Dialog(onDismissRequest = { showCustomLeadDialog = false }) {
            GlassCard(strong = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Custom Advance Alert", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) hoursText = it },
                        label = { Text("Hours before due time") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = remPingFieldColors(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showCustomLeadDialog = false }) { Text("Cancel") }
                        TextButton(onClick = {
                            leadMinutes = (hoursText.toIntOrNull() ?: 2).coerceAtLeast(1) * 60
                            showCustomLeadDialog = false
                        }) { Text("Apply", color = accent, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

private fun applyPresetDate(currentMillis: Long, date: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(currentMillis).atZone(zone).toLocalTime()
    return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
}

@Composable
private fun remPingFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent.copy(alpha = 0.85f),
    unfocusedBorderColor = Color(0x33FFFFFF),
    focusedLabelColor = accent,
    unfocusedLabelColor = RemPingColors.TextSecondary,
    focusedTextColor = RemPingColors.TextPrimary,
    unfocusedTextColor = RemPingColors.TextPrimary,
    cursorColor = accent,
    focusedContainerColor = Color(0x14FFFFFF),
    unfocusedContainerColor = Color(0x0DFFFFFF)
)
