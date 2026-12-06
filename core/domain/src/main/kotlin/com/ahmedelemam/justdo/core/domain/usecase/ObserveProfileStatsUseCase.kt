package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class ProfileStats(
    val tasksDone: Int,
    val streakDays: Int,
    val activeProjects: Int,
)

class ObserveProfileStatsUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val projectRepository: ProjectRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<ProfileStats> = combine(
        taskRepository.observeCompletedAt(),
        projectRepository.observeProjects(), // archived excluded by default
    ) { completedAt, projects ->
        val completionDays = completedAt.filterNotNull().map { it.atZone(clock.zone).toLocalDate() }.toSet()
        ProfileStats(
            tasksDone = completedAt.size,
            streakDays = currentStreak(completionDays, LocalDate.now(clock)),
            activeProjects = projects.count { !it.isCompleted },
        )
    }
}

/**
 * Consecutive days with at least one completion, ending today, or yesterday when nothing has been
 * finished today yet (so the streak doesn't "break" at breakfast).
 */
fun currentStreak(completionDays: Set<LocalDate>, today: LocalDate): Int {
    var day = if (today in completionDays) today else today.minusDays(1)
    var streak = 0
    while (day in completionDays) {
        streak++
        day = day.minusDays(1)
    }
    return streak
}