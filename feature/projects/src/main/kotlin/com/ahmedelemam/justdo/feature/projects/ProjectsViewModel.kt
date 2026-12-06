package com.ahmedelemam.justdo.feature.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    projectRepository: ProjectRepository,
    clock: Clock,
) : ViewModel() {

    private val today = LocalDate.now(clock)
    private val filter = MutableStateFlow(ProjectFilter.ACTIVE)

    val uiState: StateFlow<ProjectsUiState> = combine(
        projectRepository.observeProjects(includeArchived = true), // one query feeds all three tabs + counts
        filter,
    ) { all, filter ->
        buildProjectsState(all, filter, today)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProjectsUiState.Loading,
    )

    fun selectFilter(newFilter: ProjectFilter) {
        filter.value = newFilter
    }
}