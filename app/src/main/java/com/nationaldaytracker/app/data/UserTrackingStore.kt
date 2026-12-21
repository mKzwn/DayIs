package com.nationaldaytracker.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nationaldaytracker.app.data.model.AppSettings
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.ReminderSettings
import com.nationaldaytracker.app.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.trackingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "national_day_tracker_prefs"
)

class UserTrackingStore(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val CUSTOM_DAYS_JSON = stringPreferencesKey("custom_days_json")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val GITHUB_REPO = stringPreferencesKey("github_repo")
    }

    val favoriteIdsFlow: Flow<Set<String>> = context.trackingDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS] ?: emptySet()
    }

    val customDaysFlow: Flow<List<NationalDay>> = context.trackingDataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_DAYS_JSON].orEmpty()
        runCatching { NationalDayJsonParser.parseNationalDays(raw, markCustom = true) }.getOrDefault(emptyList())
    }

    val reminderSettingsFlow: Flow<ReminderSettings> = context.trackingDataStore.data.map { prefs ->
        ReminderSettings(
            enabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            hour = prefs[Keys.REMINDER_HOUR] ?: 9,
            minute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    val appSettingsFlow: Flow<AppSettings> = context.trackingDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            githubRepo = prefs[Keys.GITHUB_REPO].orEmpty()
        )
    }

    suspend fun toggleFavorite(dayId: String) {
        context.trackingDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(dayId)) {
                current.remove(dayId)
            }
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun addCustomDay(day: NationalDay) {
        context.trackingDataStore.edit { prefs ->
            val current = runCatching {
                NationalDayJsonParser.parseNationalDays(prefs[Keys.CUSTOM_DAYS_JSON].orEmpty(), markCustom = true)
            }.getOrDefault(emptyList()).toMutableList()

            current.add(day.copy(isCustom = true))
            prefs[Keys.CUSTOM_DAYS_JSON] = NationalDayJsonParser.serializeNationalDays(current)
        }
    }

    suspend fun deleteCustomDay(dayId: String) {
        context.trackingDataStore.edit { prefs ->
            val current = runCatching {
                NationalDayJsonParser.parseNationalDays(prefs[Keys.CUSTOM_DAYS_JSON].orEmpty(), markCustom = true)
            }.getOrDefault(emptyList())

            val updated = current.filterNot { it.id == dayId }
            prefs[Keys.CUSTOM_DAYS_JSON] = NationalDayJsonParser.serializeNationalDays(updated)

            val favs = prefs[Keys.FAVORITE_IDS]?.toMutableSet()
            if (favs != null && favs.remove(dayId)) {
                prefs[Keys.FAVORITE_IDS] = favs
            }
        }
    }

    suspend fun updateReminderSettings(settings: ReminderSettings) {
        context.trackingDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = settings.enabled
            prefs[Keys.REMINDER_HOUR] = settings.hour
            prefs[Keys.REMINDER_MINUTE] = settings.minute
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.trackingDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateDynamicColor(enabled: Boolean) {
        context.trackingDataStore.edit { prefs ->
            prefs[Keys.DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun updateGitHubRepo(repo: String) {
        context.trackingDataStore.edit { prefs ->
            prefs[Keys.GITHUB_REPO] = GitHubUpdateChecker.normalizeRepo(repo)
        }
    }
}
