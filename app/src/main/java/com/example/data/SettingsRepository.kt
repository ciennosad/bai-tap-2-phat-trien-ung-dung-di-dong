package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ke_hoach_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val REMINDER_MINUTES_BEFORE = intPreferencesKey("reminder_minutes_before")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val THEME_ACCENT = stringPreferencesKey("theme_accent")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SHOW_LUNAR_CALENDAR = booleanPreferencesKey("show_lunar_calendar")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            reminderMinutesBefore = (prefs[Keys.REMINDER_MINUTES_BEFORE] ?: 15).coerceIn(0, 1440),
            dailyReminderHour = (prefs[Keys.DAILY_REMINDER_HOUR] ?: 7).coerceIn(0, 23),
            dailyReminderMinute = (prefs[Keys.DAILY_REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            themeAccent = ThemeAccent.fromName(prefs[Keys.THEME_ACCENT] ?: ThemeAccent.TEAL.name),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            showLunarCalendar = prefs[Keys.SHOW_LUNAR_CALENDAR] ?: true
        )
    }

    suspend fun getSettingsOnce(): AppSettings = settingsFlow.first()

    suspend fun setReminderMinutesBefore(minutes: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.REMINDER_MINUTES_BEFORE] = minutes.coerceIn(0, 1440)
        }
    }

    suspend fun setDailyReminderTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DAILY_REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.DAILY_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setThemeAccent(accent: ThemeAccent) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME_ACCENT] = accent.name
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setShowLunarCalendar(show: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SHOW_LUNAR_CALENDAR] = show
        }
    }
}
