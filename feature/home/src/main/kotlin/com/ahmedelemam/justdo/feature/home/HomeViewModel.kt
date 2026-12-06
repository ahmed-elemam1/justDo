package com.ahmedelemam.justdo.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProfilePhotoRepository
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.usecase.ObserveDaySummaryUseCase
import com.ahmedelemam.justdo.core.domain.usecase.ObserveGreetingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeGreeting: ObserveGreetingUseCase,
    observeDaySummary: ObserveDaySummaryUseCase,
    projectRepository: ProjectRepository,
    taskRepository: TaskRepository,
    profilePhotoRepository: ProfilePhotoRepository,
    clock: Clock,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        observeGreeting(),
        observeDaySummary(LocalDate.now(clock)),
        projectRepository.observeProjects(),
        taskRepository.observeOpenTasksDueBy(LocalDate.now(clock))
            .map { open -> open.any { it.isOverdue(LocalDateTime.now(clock)) } },
        profilePhotoRepository.photo,
    ) { greeting, today, projects, hasOverdue, photo ->
        HomeUiState.Success(
            greeting = greeting,
            today = today,
            // "In progress" = started but not finished, soonest deadline first.
            inProgress = projects
                .filter { it.doneTasks > 0 && it.remainingTasks > 0 }
                .sortedBy { it.project.endDate ?: LocalDate.MAX },
            projects = projects,
            hasOverdue = hasOverdue,
            photo = photo,
        )
    }.stateIn(
        scope = viewModelScope,
        // Keep the upstream alive 5s across config changes (rotation) — no re-query.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading,
    )
}