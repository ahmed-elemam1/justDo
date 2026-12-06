package com.ahmedelemam.justdo.feature.addproject

import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import java.time.LocalDate

/** Everything except the two text fields, which live in Compose state in the ViewModel. */
data class AddProjectUiState(
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val color: ProjectColor = ProjectColor.IRIS,
    val icon: ProjectIcon = ProjectIcon.BRIEFCASE,
    val nameError: Boolean = false,
    val isSaving: Boolean = false,
    val createdProjectId: Long? = null,
)

internal const val MAX_DESCRIPTION_LENGTH = 300