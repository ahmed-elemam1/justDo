package com.ahmedelemam.justdo.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** App-shell actions that outlive any single screen, such as undoing a just-created task after its sheet closed. */
@HiltViewModel
class JustDoAppViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
) : ViewModel() {

    fun undoCreate(taskId: Long) {
        viewModelScope.launch { taskRepository.deleteTask(taskId) }
    }
}