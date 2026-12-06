package com.ahmedelemam.justdo.feature.home

import com.ahmedelemam.justdo.core.domain.usecase.Greeting
import com.ahmedelemam.justdo.core.model.DaySummary
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.model.ProjectWithProgress

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val greeting: Greeting,
        val today: DaySummary,
        val inProgress: List<ProjectWithProgress>,
        val projects: List<ProjectWithProgress>,
        /** Drives the coral dot on the bell. */
        val hasOverdue: Boolean = false,
        val photo: ProfilePhoto? = null,
    ) : HomeUiState {
        /** First run: nothing scheduled and no projects yet. */
        val isEmpty: Boolean get() = today.total == 0 && projects.isEmpty()
    }
}