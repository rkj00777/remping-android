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

enum class ThemeMode(val label: String) {
    SYSTEM("Phone"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class SignInMethod(val label: String) {
    NONE("Not Signed In"),
    GOOGLE("Google Account"),
    EMAIL("Email & Password"),
    PHONE("Phone / Passkey"),
    GUEST("Offline Guest")
}

data class UserPreferences(
    val userName: String = "Friend",
    val userEmail: String = "",
    val defaultCurrency: String = "₹",
    val timelineCompactMode: Boolean = false,
    val sortOrder: ReminderSortOrder = ReminderSortOrder.DUE_DATE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedAuth: Boolean = false,
    val signInMethod: SignInMethod = SignInMethod.NONE
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val DEFAULT_CURRENCY = stringPreferencesKey("default_currency")
        val TIMELINE_COMPACT = booleanPreferencesKey("timeline_compact_mode")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HAS_COMPLETED_AUTH = booleanPreferencesKey("has_completed_auth")
        val SIGN_IN_METHOD = stringPreferencesKey("sign_in_method")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val sortName = prefs[Keys.SORT_ORDER] ?: ReminderSortOrder.DUE_DATE.name
        val sortOrder = runCatching { ReminderSortOrder.valueOf(sortName) }
            .getOrDefault(ReminderSortOrder.DUE_DATE)

        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeName) }
            .getOrDefault(ThemeMode.SYSTEM)

        val methodName = prefs[Keys.SIGN_IN_METHOD] ?: SignInMethod.NONE.name
        val signInMethod = runCatching { SignInMethod.valueOf(methodName) }
            .getOrDefault(SignInMethod.NONE)

        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Friend",
            userEmail = prefs[Keys.USER_EMAIL] ?: "",
            defaultCurrency = prefs[Keys.DEFAULT_CURRENCY] ?: "₹",
            timelineCompactMode = prefs[Keys.TIMELINE_COMPACT] ?: false,
            sortOrder = sortOrder,
            themeMode = themeMode,
            hasCompletedAuth = prefs[Keys.HAS_COMPLETED_AUTH] ?: false,
            signInMethod = signInMethod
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

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun signIn(method: SignInMethod, name: String, email: String = "") {
        context.dataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = true
            it[Keys.SIGN_IN_METHOD] = method.name
            if (name.isNotBlank()) it[Keys.USER_NAME] = name.trim()
            it[Keys.USER_EMAIL] = email.trim()
        }
    }

    suspend fun signOut() {
        context.dataStore.edit {
            it[Keys.HAS_COMPLETED_AUTH] = false
            it[Keys.SIGN_IN_METHOD] = SignInMethod.NONE.name
            it[Keys.USER_EMAIL] = ""
        }
    }
}
