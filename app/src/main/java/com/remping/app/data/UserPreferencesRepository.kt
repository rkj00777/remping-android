package com.remping.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "remping_prefs")

enum class ReminderSortOrder(val label: String) {
    DUE_DATE("Due Date"),
    CATEGORY("Category"),
    TITLE("Title")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Phone"),
    DARK("Dark"),
    LIGHT("Light")
}

data class UserPreferences(
    val userName: String = "Friend",
    val defaultCurrency: String = "₹",
    val defaultReminderHour: Int = 9,
    val defaultReminderMinute: Int = 0,
    val timelineCompactMode: Boolean = false,
    val sortOrder: ReminderSortOrder = ReminderSortOrder.DUE_DATE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedOnboarding: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
        val DEFAULT_REMINDER_HOUR = intPreferencesKey("default_reminder_hour")
        val DEFAULT_REMINDER_MINUTE = intPreferencesKey("default_reminder_minute")
        val TIMELINE_COMPACT = booleanPreferencesKey("timeline_compact_mode")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_auth")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val sortName = prefs[Keys.SORT_ORDER] ?: ReminderSortOrder.DUE_DATE.name
        val sortOrder = runCatching { ReminderSortOrder.valueOf(sortName) }
            .getOrDefault(ReminderSortOrder.DUE_DATE)

        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeName) }
            .getOrDefault(ThemeMode.SYSTEM)

        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Friend",
            defaultCurrency = prefs[Keys.DEFAULT_CURRENCY] ?: "₹",
            defaultReminderHour = (prefs[Keys.DEFAULT_REMINDER_HOUR] ?: 9).coerceIn(0, 23),
            defaultReminderMinute = (prefs[Keys.DEFAULT_REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            timelineCompactMode = prefs[Keys.TIMELINE_COMPACT] ?: false,
            sortOrder = sortOrder,
            themeMode = themeMode,
            hasCompletedOnboarding = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false
        )
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Friend" } }
    }

    suspend fun setDefaultCurrency(currency: String) {
        context.dataStore.edit { it[Keys.DEFAULT_CURRENCY] = currency }
    }

    suspend fun setDefaultReminderTime(hour: Int, minute: Int = 0) {
        context.dataStore.edit {
            it[Keys.DEFAULT_REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.DEFAULT_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setTimelineCompactMode(compact: Boolean) {
        context.dataStore.edit { it[Keys.TIMELINE_COMPACT] = compact }
    }

    suspend fun setSortOrder(order: ReminderSortOrder) {
        context.dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun completeOfflineOnboarding(name: String) {
        context.dataStore.edit {
            it[Keys.HAS_COMPLETED_ONBOARDING] = true
            it[Keys.USER_NAME] = name.trim().ifEmpty { "Friend" }
        }
    }

    suspend fun reopenOnboarding() {
        context.dataStore.edit {
            it[Keys.HAS_COMPLETED_ONBOARDING] = false
        }
    }
}
