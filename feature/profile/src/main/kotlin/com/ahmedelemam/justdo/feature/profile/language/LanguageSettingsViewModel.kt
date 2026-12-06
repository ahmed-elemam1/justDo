package com.ahmedelemam.justdo.feature.profile.language

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.model.AppLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LanguageSettingsViewModel @Inject constructor(
    private val repository: AppLanguageRepository,
) : ViewModel() {

    /** null = "Phone language". Kept here too because this ViewModel outlives the redraw a change causes. */
    var selected by mutableStateOf(repository.selected())
        private set

    /** The phone's language if justDo has it; null means the app falls back to English. */
    val phoneLanguage: AppLanguage? = repository.phoneLanguage()

    fun select(language: AppLanguage?) {
        if (language == selected) return
        selected = language
        repository.select(language)
    }
}
