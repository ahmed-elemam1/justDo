package com.ahmedelemam.justdo.feature.addtask

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.usecase.CreateTaskResult
import com.ahmedelemam.justdo.core.domain.usecase.CreateTaskUseCase
import com.ahmedelemam.justdo.core.domain.usecase.NewTask
import com.ahmedelemam.justdo.core.domain.usecase.UpdateTaskResult
import com.ahmedelemam.justdo.core.domain.usecase.UpdateTaskUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime

/**
 * One form, two modes: new task (optionally prefilled with a date/project) or editing an existing one.
 * Navigation arguments arrive through Hilt assisted injection. The two Long? arguments need names
 * ("projectId", "taskId") so Dagger can tell them apart.
 */
@HiltViewModel(assistedFactory = AddTaskViewModel.Factory::class)
class AddTaskViewModel @AssistedInject constructor(
    @Assisted initialDate: LocalDate?,
    @Assisted("projectId") initialProjectId: Long?,
    @Assisted("taskId") private val editingTaskId: Long?,
    taskRepository: TaskRepository,
    projectRepository: ProjectRepository,
    private val createTask: CreateTaskUseCase,
    private val updateTask: UpdateTaskUseCase,
    clock: Clock,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(
            initialDate: LocalDate?,
            @Assisted("projectId") initialProjectId: Long?,
            @Assisted("taskId") editingTaskId: Long?,
        ): AddTaskViewModel
    }

    /** Text lives in Compose state, not a Flow, so typing never fights the cursor. */
    var title by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set

    private val today = LocalDate.now(clock)
    private val form = MutableStateFlow(
        AddTaskUiState(
            today = today,
            dueDate = initialDate ?: today,
            projectId = initialProjectId,
            editingTaskId = editingTaskId,
        ),
    )

    /** The task being edited, as loaded; null in create mode. */
    private var original: Task? = null

    val uiState: StateFlow<AddTaskUiState> = combine(
        form,
        projectRepository.observeProjects(),
    ) { form, projects ->
        form.copy(projects = projects.map { it.project })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = form.value,
    )

    init {
        if (editingTaskId != null) {
            viewModelScope.launch {
                val task = taskRepository.observeTask(editingTaskId).first() ?: return@launch
                original = task
                title = task.title
                description = task.description
                form.update {
                    it.copy(
                        dueDate = task.dueDate ?: today,
                        dueTime = task.dueTime,
                        category = task.category,
                        projectId = task.projectId,
                        reminderMinutesBefore = task.reminderMinutesBefore,
                    )
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        title = value.take(CreateTaskUseCase.MAX_TITLE_LENGTH)
        if (value.isNotBlank()) form.update { it.copy(titleError = false) }
    }

    fun onDescriptionChange(value: String) {
        description = value.take(MAX_DESCRIPTION_LENGTH)
    }

    fun selectCategory(category: Category) = form.update { it.copy(category = category) }

    fun selectProject(projectId: Long?) = form.update { it.copy(projectId = projectId) }

    fun selectDate(date: LocalDate) = form.update { it.copy(dueDate = date) }

    /** Clearing the time also clears the reminder; it was relative to that time. */
    fun selectTime(time: LocalTime?) = form.update {
        it.copy(dueTime = time, reminderMinutesBefore = if (time == null) null else it.reminderMinutesBefore)
    }

    fun setReminderEnabled(enabled: Boolean) = form.update {
        if (!it.canRemind) it else it.copy(reminderMinutesBefore = if (enabled) DEFAULT_REMINDER_MINUTES else null)
    }

    fun selectReminder(minutes: Int) = form.update { it.copy(reminderMinutesBefore = minutes) }

    fun save() {
        val current = form.value
        if (current.isSaving || current.isSaved || current.isUpdated) return // ignore double taps
        val edits = NewTask(
            title = title,
            description = description,
            projectId = current.projectId,
            category = current.category,
            dueDate = current.dueDate,
            dueTime = current.dueTime,
            reminderMinutesBefore = current.reminderMinutesBefore,
        )
        form.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val editing = original
            if (current.isEditing) {
                if (editing == null) { form.update { it.copy(isSaving = false) }; return@launch } // not loaded yet
                when (updateTask(editing, edits)) {
                    UpdateTaskResult.Updated -> form.update { it.copy(isSaving = false, isUpdated = true) }
                    UpdateTaskResult.BlankTitle -> form.update { it.copy(isSaving = false, titleError = true) }
                }
            } else {
                val result = createTask(edits)
                form.update {
                    when (result) {
                        is CreateTaskResult.Created -> it.copy(
                            isSaving = false,
                            createdTask = CreatedTask(result.id, title.trim(), current.dueDate, current.dueTime),
                        )
                        CreateTaskResult.BlankTitle -> it.copy(isSaving = false, titleError = true)
                    }
                }
            }
        }
    }
}