package com.ahmedelemam.justdo.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ahmedelemam.justdo.core.model.ThemeMode
import com.ahmedelemam.justdo.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.DayOfWeek
import javax.inject.Inject

/** Reads/writes user settings. The only class that knows the DataStore keys. */
class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val NAME = stringPreferencesKey("name")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val MORNING_SUMMARY_ENABLED = booleanPreferencesKey("morning_summary_enabled")
        val WEEK_START = stringPreferencesKey("week_start")
        val PROFILE_PHOTO_VERSION = longPreferencesKey("profile_photo_version")
        val PROFILE_AVATAR = stringPreferencesKey("profile_avatar")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
    }

    private val defaults = UserPreferences()

    val preferences: Flow<UserPreferences> = dataStore.data
        // A corrupted/unreadable file shouldn't crash the app — fall back to defaults.
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            UserPreferences(
                name = prefs[Keys.NAME],
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED]
                    ?: defaults.onboardingCompleted,
                themeMode = prefs[Keys.THEME_MODE].toEnumOrNull<ThemeMode>() ?: defaults.themeMode,
                remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: defaults.remindersEnabled,
                morningSummaryEnabled = prefs[Keys.MORNING_SUMMARY_ENABLED]
                    ?: defaults.morningSummaryEnabled,
                weekStart = prefs[Keys.WEEK_START].toEnumOrNull<DayOfWeek>() ?: defaults.weekStart,
            )
        }

    /** Stored as one string; the unit separator can't be typed into a search field. */
    val recentSearches: Flow<List<String>> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[Keys.RECENT_SEARCHES]?.split(RECENT_SEPARATOR)?.filter { it.isNotEmpty() } ?: emptyList() }

    suspend fun setRecentSearches(searches: List<String>) {
        dataStore.edit { prefs ->
            if (searches.isEmpty()) prefs.remove(Keys.RECENT_SEARCHES)
            else prefs[Keys.RECENT_SEARCHES] = searches.joinToString(RECENT_SEPARATOR)
        }
    }
    suspend fun setName(name: String?) {
        dataStore.edit { prefs ->
            val trimmed = name?.trim()
            if (trimmed.isNullOrEmpty()) prefs.remove(Keys.NAME) else prefs[Keys.NAME] = trimmed
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun setMorningSummaryEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.MORNING_SUMMARY_ENABLED] = enabled }
    }

    /** Changes whenever the profile photo file is replaced; null = no photo. */
    val profilePhotoVersion: Flow<Long?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[Keys.PROFILE_PHOTO_VERSION] }

    suspend fun setProfilePhotoVersion(version: Long?) {
        dataStore.edit { prefs ->
            if (version == null) {
                prefs.remove(Keys.PROFILE_PHOTO_VERSION)
            } else {
                prefs[Keys.PROFILE_PHOTO_VERSION] = version
                prefs.remove(Keys.PROFILE_AVATAR)
            }
        }
    }

    /** The chosen built-in avatar's id; null = none (a photo or the initial shows instead). */
    val profileAvatar: Flow<String?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[Keys.PROFILE_AVATAR] }

    /** Avatar and photo are exclusive: choosing one clears the other in the same write. */
    suspend fun setProfileAvatar(id: String?) {
        dataStore.edit { prefs ->
            if (id == null) {
                prefs.remove(Keys.PROFILE_AVATAR)
            } else {
                prefs[Keys.PROFILE_AVATAR] = id
                prefs.remove(Keys.PROFILE_PHOTO_VERSION)
            }
        }
    }

    suspend fun setWeekStart(day: DayOfWeek) {
        dataStore.edit { it[Keys.WEEK_START] = day.name }
    }
}
/** Unknown/renamed enum values in storage fall back to the default instead of crashing. */
private inline fun <reified T : Enum<T>> String?.toEnumOrNull(): T? =
    this?.let { value -> enumValues<T>().firstOrNull { it.name == value } }
private const val RECENT_SEPARATOR = "\u001F"