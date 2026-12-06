package com.ahmedelemam.justdo.core.domain.usecase


import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import javax.inject.Inject

/** Saves the (optional) name and marks onboarding as done. Blank names count as "no name". */
class CompleteOnboardingUseCase @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(name: String?) {
        preferencesRepository.setName(name?.trim()?.takeIf { it.isNotEmpty() })
        preferencesRepository.setOnboardingCompleted(true)
    }
}