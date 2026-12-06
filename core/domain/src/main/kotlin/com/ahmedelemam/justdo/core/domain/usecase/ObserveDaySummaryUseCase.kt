package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.DaySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

/** Powers the Home "Today" card and the Calendar list. */
class ObserveDaySummaryUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    operator fun invoke(date: LocalDate): Flow<DaySummary> =
        taskRepository.observeTasksForDate(date).map { DaySummary(date, it) }
}