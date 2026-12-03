package com.losyash.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "losyash_settings")

class SettingsStore(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val currency = stringPreferencesKey("currency")
        val languageTag = stringPreferencesKey("language_tag")
        val welcomeCompleted = booleanPreferencesKey("welcome_completed")
        val remindersEnabled = booleanPreferencesKey("reminders_enabled")
        val goalNotificationsEnabled = booleanPreferencesKey("goal_notifications_enabled")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            theme = prefs[Keys.theme] ?: THEME_SYSTEM,
            currency = prefs[Keys.currency] ?: "RUB",
            languageTag = prefs[Keys.languageTag] ?: "ru",
            welcomeCompleted = prefs[Keys.welcomeCompleted] ?: false,
            remindersEnabled = prefs[Keys.remindersEnabled] ?: false,
            goalNotificationsEnabled = prefs[Keys.goalNotificationsEnabled] ?: false
        )
    }

    suspend fun setTheme(value: String) {
        context.settingsDataStore.edit { it[Keys.theme] = value }
    }

    suspend fun setCurrency(value: String) {
        context.settingsDataStore.edit { it[Keys.currency] = value }
    }

    suspend fun setLanguageTag(value: String) {
        context.settingsDataStore.edit { it[Keys.languageTag] = value }
    }

    suspend fun completeWelcome() {
        context.settingsDataStore.edit { it[Keys.welcomeCompleted] = true }
    }

    suspend fun setRemindersEnabled(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.remindersEnabled] = value }
    }

    suspend fun setGoalNotificationsEnabled(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.goalNotificationsEnabled] = value }
    }

    suspend fun resetWelcome() {
        context.settingsDataStore.edit { it[Keys.welcomeCompleted] = false }
    }

    suspend fun resetAll() {
        context.settingsDataStore.edit { it.clear() }
    }
}

data class AppSettings(
    val theme: String = THEME_SYSTEM,
    val currency: String = "RUB",
    val languageTag: String = "ru",
    val welcomeCompleted: Boolean = false,
    val remindersEnabled: Boolean = false,
    val goalNotificationsEnabled: Boolean = false
)

const val THEME_SYSTEM = "system"
const val THEME_LIGHT = "light"
const val THEME_DARK = "dark"
