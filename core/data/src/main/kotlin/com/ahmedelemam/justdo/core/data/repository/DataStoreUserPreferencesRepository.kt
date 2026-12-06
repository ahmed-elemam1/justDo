package com.ahmedelemam.justdo.core.data.repository

import com.ahmedelemam.justdo.core.datastore.UserPreferencesDataSource
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.model.ThemeMode
import com.ahmedelemam.justdo.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import javax.inject.Inject

internal class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserPreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataSource.preferences

    override suspend fun setName(name: String?) { dataSource.setName(name) }
    override suspend fun setOnboardingCompleted(completed: Boolean) { dataSource.setOnboardingCompleted(completed) }
    override suspend fun setThemeMode(mode: ThemeMode) { dataSource.setThemeMode(mode) }
    override suspend fun setRemindersEnabled(enabled: Boolean) { dataSource.setRemindersEnabled(enabled) }
    override suspend fun setMorningSummaryEnabled(enabled: Boolean) { dataSource.setMorningSummaryEnabled(enabled) }
    override suspend fun setWeekStart(day: DayOfWeek) { dataSource.setWeekStart(day) }
}