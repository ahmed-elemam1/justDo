package com.ahmedelemam.justdo.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.domain.repository.ProfilePhotoRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.domain.usecase.ObserveProfileStatsUseCase
import com.ahmedelemam.justdo.core.domain.usecase.ProfileStats
import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.model.ThemeMode
import com.ahmedelemam.justdo.core.model.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import javax.inject.Inject

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(
        val preferences: UserPreferences,
        val stats: ProfileStats,
        val photo: ProfilePhoto? = null,
    ) : ProfileUiState
}

internal const val MAX_NAME_LENGTH = 30 // same limit as onboarding

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferencesRepository,
    observeProfileStats: ObserveProfileStatsUseCase,
    private val profilePhotoRepository: ProfilePhotoRepository,
    private val appLanguageRepository: AppLanguageRepository,
) : ViewModel() {

    /** Read on demand, not cached: a language change redraws the screen but keeps this ViewModel. */
    fun selectedLanguage(): AppLanguage? = appLanguageRepository.selected()

    fun phoneLanguage(): AppLanguage? = appLanguageRepository.phoneLanguage()

    val uiState: StateFlow<ProfileUiState> = combine(
        userPreferences.preferences,
        observeProfileStats(),
        profilePhotoRepository.photo,
        ProfileUiState::Success,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState.Loading,
    )

    /** One-off "that image didn't work" events, shown as a toast. */
    private val _photoErrors = Channel<Unit>(Channel.CONFLATED)
    val photoErrors: Flow<Unit> = _photoErrors.receiveAsFlow()

    /** [uri] comes from the photo picker or the camera; the repository copies and crops it. */
    fun setPhoto(uri: String) = launch {
        if (!profilePhotoRepository.setPhoto(uri)) _photoErrors.send(Unit)
    }

    fun removePhoto() = launch { profilePhotoRepository.removePhoto() }

    fun setAvatar(id: String) = launch { profilePhotoRepository.setAvatar(id) }

    /** Blank clears the name; Home then greets without one ("Good evening"). */
    fun setName(name: String) = launch {
        userPreferences.setName(name.trim().take(MAX_NAME_LENGTH).ifEmpty { null })
    }

    fun setThemeMode(mode: ThemeMode) = launch { userPreferences.setThemeMode(mode) }

    fun setRemindersEnabled(enabled: Boolean) = launch { userPreferences.setRemindersEnabled(enabled) }

    fun setMorningSummaryEnabled(enabled: Boolean) = launch { userPreferences.setMorningSummaryEnabled(enabled) }

    fun setWeekStart(day: DayOfWeek) = launch { userPreferences.setWeekStart(day) }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}