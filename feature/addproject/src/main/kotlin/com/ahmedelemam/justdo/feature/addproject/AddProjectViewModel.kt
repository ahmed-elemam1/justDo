package com.ahmedelemam.justdo.feature.addproject

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.usecase.CreateProjectResult
import com.ahmedelemam.justdo.core.domain.usecase.CreateProjectUseCase
import com.ahmedelemam.justdo.core.domain.usecase.NewProject
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddProjectViewModel @Inject constructor(
    private val createProject: CreateProjectUseCase,
    clock: Clock,
) : ViewModel() {

    /** Text lives in Compose state, not a Flow, so typing never fights the cursor. */
    var name by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set

    private val _uiState = MutableStateFlow(AddProjectUiState(startDate = LocalDate.now(clock)))
    val uiState: StateFlow<AddProjectUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        name = value.take(CreateProjectUseCase.MAX_NAME_LENGTH)
        if (value.isNotBlank()) _uiState.update { it.copy(nameError = false) }
    }

    fun onDescriptionChange(value: String) {
        description = value.take(MAX_DESCRIPTION_LENGTH)
    }

    fun selectColor(color: ProjectColor) = _uiState.update { it.copy(color = color) }

    fun selectIcon(icon: ProjectIcon) = _uiState.update { it.copy(icon = icon) }

    /** Moving the start past the end pushes the end along, so the range never becomes invalid. */
    fun selectStartDate(date: LocalDate) = _uiState.update {
        it.copy(startDate = date, endDate = it.endDate?.let { end -> if (end.isBefore(date)) date else end })
    }

    fun selectEndDate(date: LocalDate?) = _uiState.update { it.copy(endDate = date) }

    fun save() {
        val current = _uiState.value
        if (current.isSaving || current.createdProjectId != null) return // ignore double taps
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val result = createProject(
                NewProject(
                    name = name,
                    description = description,
                    color = current.color,
                    icon = current.icon,
                    startDate = current.startDate,
                    endDate = current.endDate,
                ),
            )
            _uiState.update {
                when (result) {
                    is CreateProjectResult.Created -> it.copy(isSaving = false, createdProjectId = result.id)
                    CreateProjectResult.BlankName -> it.copy(isSaving = false, nameError = true)
                    // Can't happen through this UI (see selectStartDate), but never trust the caller.
                    CreateProjectResult.EndBeforeStart -> it.copy(isSaving = false, endDate = it.startDate)
                }
            }
        }
    }
}