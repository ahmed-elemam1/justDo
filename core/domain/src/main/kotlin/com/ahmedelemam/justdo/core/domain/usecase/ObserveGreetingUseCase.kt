package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.model.PartOfDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject

data class Greeting(val partOfDay: PartOfDay, val name: String?)

/** "Good morning, Ahmed" — or just "Good morning" if the user skipped the name step. */
class ObserveGreetingUseCase @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<Greeting> = preferencesRepository.preferences.map { prefs ->
        Greeting(
            partOfDay = PartOfDay.from(LocalTime.now(clock)),
            name = prefs.name?.takeIf { it.isNotBlank() },
        )
    }
}