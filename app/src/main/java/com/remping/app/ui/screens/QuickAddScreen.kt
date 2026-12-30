package com.remping.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.remping.app.data.NaturalInputParser
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.ui.components.RemPingCardSurface
import com.remping.app.ui.components.RemPingFilterChip
import com.remping.app.ui.components.RemPingGlassSurface
import com.remping.app.ui.components.RemPingPrimaryButton
import com.remping.app.ui.components.RemPingTextField
import com.remping.app.ui.components.minimalIcon
import com.remping.app.ui.theme.RemPingShapes
import com.remping.app.ui.theme.RemPingSpacing
import com.remping.app.ui.theme.RemPingThemeTokens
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
    defaultHour: Int = 9,
    defaultMinute: Int = 0,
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
    val colors = RemPingThemeTokens.colors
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

    val initialDue = remember(editingReminder, defaultHour, defaultMinute) {
        editingReminder?.dueDateMillis ?: ZonedDateTime.now().plusDays(1)
            .withHour(defaultHour.coerceIn(0, 23))
            .withMinute(defaultMinute.coerceIn(0, 59))
            .withSecond(0).withNano(0)
            .toInstant().toEpochMilli()
    }
    var dueMillis by remember(editingReminder) { mutableLongStateOf(initialDue) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCustomLeadDialog by remember { mutableStateOf(false) }
    var showAdvancedOptions by remember(editingReminder) { mutableStateOf(isEditing) }
    var manualCategory by remember(editingReminder, initialCategory) { mutableStateOf(initialCategory != null) }
    var manualRecurrence by remember(editingReminder) { mutableStateOf(false) }
    var manualDate by remember(editingReminder) { mutableStateOf(false) }
    var manualLeadMinutes by remember(editingReminder) { mutableStateOf(false) }
    var hasAutoDetected by remember { mutableStateOf(false) }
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.secondarySurface)
                        .border(0.75.dp, colors.hairlineBorder, CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = when {
                            editSingleOccurrenceOnly -> "Edit Occurrence"
                            isEditing -> "Edit Reminder"
                            else -> "New Reminder"
                        },
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = category.displayName,
                        fontSize = 12.sp,
                        color = colors.champagneGold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isImportant) colors.champagneGold.copy(alpha = 0.16f) else colors.secondarySurface)
                    .border(
                        0.75.dp,
                        if (isImportant) colors.champagneGold.copy(alpha = 0.5f) else colors.hairlineBorder,
                        CircleShape
                    )
                    .clickable { isImportant = !isImportant },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isImportant) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Mark Important",
                    tint = if (isImportant) colors.champagneGold else colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Core Prompt Card (Selective Glassmorphism)
        RemPingGlassSurface(
            shape = RemPingShapes.large,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "What should I remember?",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RemPingTextField(
                        value = title,
                        onValueChange = { newVal ->
                            title = newVal
                            if (!isEditing && newVal.trim().length > 4) {
                                val parsed = NaturalInputParser.parse(newVal)
                                val anyMatch = parsed.suggestedCategory != null ||
                                    parsed.suggestedAmount != null ||
                                    parsed.suggestedRecurrence != null ||
                                    parsed.suggestedDueMillis != null ||
                                    parsed.suggestedLeadMinutes != null
                                hasAutoDetected = anyMatch
                                if (!manualCategory) parsed.suggestedCategory?.let { category = it }
                                parsed.suggestedAmount?.let { amountText = it.toString() }
                                parsed.suggestedCurrency?.let { currency = it }
                                if (!manualRecurrence) parsed.suggestedRecurrence?.let { recurrence = it }
                                if (!manualDate) parsed.suggestedDueMillis?.let { dueMillis = it }
                                if (!manualLeadMinutes) parsed.suggestedLeadMinutes?.let { leadMinutes = it }
                            } else {
                                hasAutoDetected = false
                            }
                        },
                        placeholder = "e.g., Electricity bill ₹4,320 on the 15th every month, remind me one day before",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RemPingShapes.medium)
                            .background(colors.secondarySurface)
                            .border(0.75.dp, colors.hairlineBorder, RemPingShapes.medium)
                            .clickable {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "What should I remember?")
                                }
                                runCatching { speechLauncher.launch(intent) }
                                    .onFailure { voiceStatusHint = "Voice input unavailable on this device" }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = "Voice Input",
                            tint = colors.champagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                voiceStatusHint?.let { hint ->
                    Text(text = hint, fontSize = 11.sp, color = colors.steelBlue)
                }

                // Live Preview (clearly distinguishes auto-detected vs default schedule)
                AnimatedVisibility(visible = title.trim().length >= 3) {
                    val previewZdt = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault())
                    val parsedAmt = amountText.toDoubleOrNull()
                    val headerPrefix = if (hasAutoDetected) "DETECTED" else "WILL SAVE AS"
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RemPingShapes.small)
                            .background(colors.secondarySurface.copy(alpha = 0.7f))
                            .border(0.75.dp, colors.hairlineBorder, RemPingShapes.small)
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "$headerPrefix • ${category.displayName.uppercase()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                color = colors.champagneGold
                            )
                            if (category == ReminderCategory.BILL && parsedAmt != null) {
                                Text(
                                    text = "$currency${String.format("%.2f", parsedAmt)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                        Text(
                            text = "${previewZdt.format(quickDateFmt)} • ${previewZdt.format(quickTimeFmt)} • ${recurrence.badgeLabel(customIntervalText.toIntOrNull() ?: 1)} • ${RecurrenceEngine.formatLeadTime(leadMinutes)}",
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // 2-Column Large Touch-Friendly Category Selection Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Category", style = MaterialTheme.typography.labelMedium)
            val rows = ReminderCategory.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { cat ->
                            val selected = category == cat
                            RemPingCardSurface(
                                shape = RemPingShapes.medium,
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (selected) {
                                            Modifier.border(
                                                1.dp,
                                                colors.champagneGold.copy(alpha = 0.7f),
                                                RemPingShapes.medium
                                            )
                                        } else Modifier
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        manualCategory = true
                                        category = cat
                                        if (!isEditing) {
                                            if (!manualRecurrence) {
                                                recurrence = when (cat) {
                                                    ReminderCategory.BILL -> RecurrenceType.MONTHLY
                                                    ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> RecurrenceType.YEARLY
                                                    else -> RecurrenceType.NONE
                                                }
                                            }
                                            if (!manualLeadMinutes) {
                                                leadMinutes = when (cat) {
                                                    ReminderCategory.BILL, ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> 1440
                                                    ReminderCategory.FUTURE_ACTIVITY -> 4320
                                                    else -> 0
                                                }
                                            }
                                        }
                                    }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                if (selected) colors.champagneGold.copy(alpha = 0.16f)
                                                else colors.secondarySurface
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = cat.minimalIcon(),
                                            contentDescription = null,
                                            tint = if (selected) colors.champagneGold else colors.textSecondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.displayName,
                                            fontSize = 13.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (selected) colors.champagneGold else colors.textPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = cat.subtitle,
                                            fontSize = 10.sp,
                                            color = colors.textMuted,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Amount Fields (for Bills & optional for Others)
        AnimatedVisibility(
            visible = category == ReminderCategory.BILL || category == ReminderCategory.FUTURE_ACTIVITY,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RemPingTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                amountText = input
                            }
                        },
                        label = if (category == ReminderCategory.BILL) "Amount" else "Amount (optional)",
                        placeholder = "0.00",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("₹", "$", "€", "£").forEach { sym ->
                            RemPingFilterChip(
                                selected = currency == sym,
                                onClick = { currency = sym }
                            ) {
                                Text(sym, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            }
                        }
                    }
                }

                if (category == ReminderCategory.BILL) {
                    RemPingCardSurface(
                        shape = RemPingShapes.medium,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-Pay Reminder", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Bills always require your confirmation before marking paid",
                                    fontSize = 11.sp,
                                    color = colors.textMuted
                                )
                            }
                            Switch(
                                checked = isAutoPay,
                                onCheckedChange = { isAutoPay = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = colors.onAccent,
                                    checkedTrackColor = colors.champagneGold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Birthday / Anniversary Fields
        AnimatedVisibility(
            visible = category == ReminderCategory.BIRTHDAY || category == ReminderCategory.ANNIVERSARY,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RemPingTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = "Person's Name",
                    placeholder = "e.g., Ananya Sharma",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RemPingTextField(
                        value = relationship,
                        onValueChange = { relationship = it },
                        label = "Relationship",
                        placeholder = "Family, Friend...",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.weight(1.2f)
                    )
                    RemPingTextField(
                        value = milestoneYearText,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) milestoneYearText = it },
                        label = if (category == ReminderCategory.BIRTHDAY) "Birth Year" else "Start Year",
                        placeholder = "Optional",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        RemPingFilterChip(
                            selected = relationship.equals(rel, ignoreCase = true),
                            onClick = { relationship = rel },
                            useGoldHighlight = false
                        ) {
                            Text(rel, fontSize = 12.sp, color = colors.textPrimary)
                        }
                    }
                }
            }
        }

        // Date & Time
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Due Date & Time", style = MaterialTheme.typography.labelMedium)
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
                    RemPingFilterChip(
                        selected = false,
                        onClick = { dueMillis = applyPresetDate(dueMillis, date) },
                        useGoldHighlight = false
                    ) {
                        Text(label, fontSize = 12.sp, color = colors.textPrimary)
                    }
                }
            }

            val zdt = remember(dueMillis) {
                Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                RemPingCardSurface(
                    shape = RemPingShapes.medium,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .clickable { showDatePicker = true }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarMonth, null, tint = colors.champagneGold, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(zdt.format(quickDateFmt), fontSize = 13.sp, color = colors.textPrimary)
                    }
                }
                RemPingCardSurface(
                    shape = RemPingShapes.medium,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .clickable { showTimePicker = true }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, null, tint = colors.champagneGold, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(zdt.format(quickTimeFmt), fontSize = 13.sp, color = colors.textPrimary)
                    }
                }
            }
        }

        // Progressive Disclosure: More Options (Repeat, Notification Timing, Notes)
        RemPingCardSurface(
            shape = RemPingShapes.medium,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showAdvancedOptions = !showAdvancedOptions }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("More options", style = MaterialTheme.typography.titleMedium)
                    val summary = "${recurrence.badgeLabel(customIntervalText.toIntOrNull() ?: 1)} • ${RecurrenceEngine.formatLeadTime(leadMinutes)}"
                    Text(summary, fontSize = 12.sp, color = colors.textSecondary)
                }
                Icon(
                    imageVector = if (showAdvancedOptions) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (showAdvancedOptions) "Collapse options" else "Expand options",
                    tint = colors.textSecondary
                )
            }
        }

        AnimatedVisibility(
            visible = showAdvancedOptions,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Repeat Frequency
                if (!editSingleOccurrenceOnly) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Repeat", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecurrenceType.entries.forEach { rec ->
                                RemPingFilterChip(
                                    selected = recurrence == rec,
                                    onClick = { recurrence = rec }
                                ) {
                                    Text(rec.label, fontSize = 12.sp, color = colors.textPrimary)
                                }
                            }
                        }
                        if (recurrence == RecurrenceType.EVERY_X_DAYS || recurrence == RecurrenceType.CUSTOM_MONTHS) {
                            RemPingTextField(
                                value = customIntervalText,
                                onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) customIntervalText = it },
                                label = if (recurrence == RecurrenceType.EVERY_X_DAYS) "Every how many days?" else "Every how many months?",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Notification Timing
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Notification Timing", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            0 to "On due date",
                            1440 to "1 day before",
                            4320 to "3 days before",
                            10080 to "7 days before"
                        ).forEach { (mins, label) ->
                            RemPingFilterChip(
                                selected = leadMinutes == mins,
                                onClick = { leadMinutes = mins }
                            ) {
                                Text(label, fontSize = 12.sp, color = colors.textPrimary)
                            }
                        }
                        RemPingFilterChip(
                            selected = leadMinutes !in listOf(0, 1440, 4320, 10080),
                            onClick = { showCustomLeadDialog = true }
                        ) {
                            Text("Custom", fontSize = 12.sp, color = colors.textPrimary)
                        }
                    }
                }

                // Notes
                RemPingTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes (optional)",
                    placeholder = "Account #, gift ideas, location...",
                    singleLine = false,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        val effectiveTitle = title.ifBlank {
            if (personName.isNotBlank() && category == ReminderCategory.BIRTHDAY) "$personName's Birthday"
            else if (personName.isNotBlank() && category == ReminderCategory.ANNIVERSARY) "$personName Anniversary"
            else ""
        }
        val canSave = effectiveTitle.isNotBlank()

        RemPingPrimaryButton(
            text = if (isEditing) "Save Changes" else "Save Reminder",
            enabled = canSave,
            onClick = {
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
        )

        Spacer(Modifier.height(24.dp))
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
            RemPingGlassSurface(
                shape = RemPingShapes.large,
                contentPadding = PaddingValues(RemPingSpacing.lg),
                modifier = Modifier.fillMaxWidth()
            ) {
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
            RemPingGlassSurface(
                shape = RemPingShapes.large,
                contentPadding = PaddingValues(RemPingSpacing.xl),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Custom Advance Alert", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    RemPingTextField(
                        value = hoursText,
                        onValueChange = { if (it.all { c -> c.isDigit() }) hoursText = it },
                        label = "Hours before due time",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showCustomLeadDialog = false }) { Text("Cancel") }
                        TextButton(onClick = {
                            leadMinutes = (hoursText.toIntOrNull() ?: 2).coerceAtLeast(1) * 60
                            showCustomLeadDialog = false
                        }) { Text("Apply", color = colors.champagneGold, fontWeight = FontWeight.SemiBold) }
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
