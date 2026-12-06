package com.ahmedelemam.justdo.core.domain.repository

import com.ahmedelemam.justdo.core.model.ThemeMode
import com.ahmedelemam.justdo.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setName(name: String?)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setRemindersEnabled(enabled: Boolean)
    suspend fun setMorningSummaryEnabled(enabled: Boolean)
    suspend fun setWeekStart(day: DayOfWeek)
}