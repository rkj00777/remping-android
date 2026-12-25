package com.remping.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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

data class UserPreferences(
    val userName: String = "Friend",
    val defaultCurrency: String = "₹",
    val timelineCompactMode: Boolean = false,
    val sortOrder: ReminderSortOrder = ReminderSortOrder.DUE_DATE
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
        val TIMELINE_COMPACT = booleanPreferencesKey("timeline_compact_mode")
        val SORT_ORDER = stringPreferencesKey("sort_order")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val sortName = prefs[Keys.SORT_ORDER] ?: ReminderSortOrder.DUE_DATE.name
        val sortOrder = runCatching { ReminderSortOrder.valueOf(sortName) }
            .getOrDefault(ReminderSortOrder.DUE_DATE)
        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Friend",
            defaultCurrency = prefs[Keys.DEFAULT_CURRENCY] ?: "₹",
            timelineCompactMode = prefs[Keys.TIMELINE_COMPACT] ?: false,
            sortOrder = sortOrder
        )
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Friend" } }
    }

    suspend fun setDefaultCurrency(currency: String) {
        context.dataStore.edit { it[Keys.DEFAULT_CURRENCY] = currency }
    }

    suspend fun setTimelineCompactMode(compact: Boolean) {
        context.dataStore.edit { it[Keys.TIMELINE_COMPACT] = compact }
    }

    suspend fun setSortOrder(order: ReminderSortOrder) {
        context.dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }
}
