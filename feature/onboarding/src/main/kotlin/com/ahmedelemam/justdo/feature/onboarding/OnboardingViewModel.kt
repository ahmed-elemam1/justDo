package com.ahmedelemam.justdo.feature.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.domain.repository.ProfilePhotoRepository
import com.ahmedelemam.justdo.core.domain.repository.effective
import com.ahmedelemam.justdo.core.domain.usecase.CompleteOnboardingUseCase
import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val profilePhotoRepository: ProfilePhotoRepository,
    private val appLanguageRepository: AppLanguageRepository,
    clock: Clock,
) : ViewModel() {

    /** Drives the live "Good morning, …" preview on the name page. */
    val partOfDay: PartOfDay = PartOfDay.from(LocalTime.now(clock))

    /** What the app shows now: preselected to the phone's language when justDo has it. */
    var language by mutableStateOf(appLanguageRepository.effective())
        private set

    /**
     * Applies straight away (the screen redraws in the new language; this ViewModel survives that).
     * Picking the phone's own language stores "follow the phone" rather than pinning it.
     */
    fun selectLanguage(value: AppLanguage) {
        language = value
        appLanguageRepository.select(if (value == appLanguageRepository.phoneLanguage()) null else value)
    }

    /** Text-field state lives as Compose state (recommended for TextField input). */
    var name by mutableStateOf("")
        private set

    /** Optional: tapping the avatar on the name page sets it, saved straight away (also on Skip). */
    val photo: StateFlow<ProfilePhoto?> = profilePhotoRepository.photo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _photoErrors = Channel<Unit>(Channel.CONFLATED)
    val photoErrors: Flow<Unit> = _photoErrors.receiveAsFlow()

    fun setPhoto(uri: String) {
        viewModelScope.launch { if (!profilePhotoRepository.setPhoto(uri)) _photoErrors.send(Unit) }
    }

    fun removePhoto() {
        viewModelScope.launch { profilePhotoRepository.removePhoto() }
    }

    fun setAvatar(id: String) {
        viewModelScope.launch { profilePhotoRepository.setAvatar(id) }
    }

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    fun onNameChange(value: String) {
        name = value.take(MAX_NAME_LENGTH)
    }

    /** [saveName] = false for Skip / Maybe later. */
    fun finish(saveName: Boolean) {
        viewModelScope.launch {
            completeOnboarding(if (saveName) name else null)
            _isCompleted.value = true
        }
    }

    companion object {
        const val MAX_NAME_LENGTH = 30
    }
}