package com.example.subtrack.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.subtrack.domain.model.DashboardPeriod
import com.example.subtrack.domain.model.ThemeMode
import com.example.subtrack.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "subtrack_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val REPORTING_CURRENCY = stringPreferencesKey("reporting_currency")
        val DEFAULT_REMINDER_LEAD_DAYS = intPreferencesKey("default_reminder_lead_days")
        val REMINDERS_ENABLED_BY_DEFAULT = booleanPreferencesKey("reminders_enabled_by_default")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DASHBOARD_PERIOD = stringPreferencesKey("dashboard_period")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        val leadEnabled = prefs[Keys.REMINDERS_ENABLED_BY_DEFAULT] ?: true
        val leadDays = if (leadEnabled) prefs[Keys.DEFAULT_REMINDER_LEAD_DAYS] ?: 3 else null
        UserSettings(
            reportingCurrency = prefs[Keys.REPORTING_CURRENCY] ?: "INR",
            defaultReminderLeadDays = leadDays,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            defaultDashboardPeriod = prefs[Keys.DASHBOARD_PERIOD]?.let {
                runCatching { DashboardPeriod.valueOf(it) }.getOrNull()
            } ?: DashboardPeriod.MONTHLY,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        )
    }

    suspend fun setReportingCurrency(currencyCode: String) {
        context.settingsDataStore.edit { it[Keys.REPORTING_CURRENCY] = currencyCode }
    }

    suspend fun setDefaultReminderLeadDays(leadDays: Int?) {
        context.settingsDataStore.edit {
            if (leadDays == null) {
                it[Keys.REMINDERS_ENABLED_BY_DEFAULT] = false
            } else {
                it[Keys.REMINDERS_ENABLED_BY_DEFAULT] = true
                it[Keys.DEFAULT_REMINDER_LEAD_DAYS] = leadDays
            }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDashboardPeriod(period: DashboardPeriod) {
        context.settingsDataStore.edit { it[Keys.DASHBOARD_PERIOD] = period.name }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun resetDefaults() {
        context.settingsDataStore.edit { it.clear() }
    }
}
