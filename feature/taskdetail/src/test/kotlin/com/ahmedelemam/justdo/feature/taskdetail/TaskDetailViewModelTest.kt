package com.ahmedelemam.justdo.feature.taskdetail

import com.ahmedelemam.justdo.core.domain.usecase.SetTaskStatusUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private val project = Project(id = 3, name = "Grocery app", color = ProjectColor.IRIS, icon = ProjectIcon.BRIEFCASE, startDate = today, createdAt = now)
    private val tasks = FakeTaskRepository(
        listOf(Task(id = 1, title = "Review the cart PR", projectId = 3, category = Category.WORK, dueDate = today, createdAt = now)),
    )
    private val projects = FakeProjectRepository(listOf(ProjectWithProgress(project, 1, 0)))

    private fun createViewModel(taskId: Long = 1) = TaskDetailViewModel(
        taskId = taskId,
        taskRepository = tasks,
        projectRepository = projects,
        setTaskStatus = SetTaskStatusUseCase(tasks, clock),
        clock = clock,
    )

    private fun TestScope.collect(viewModel: TaskDetailViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val TaskDetailViewModel.success get() = uiState.value as TaskDetailUiState.Success

    @Test
    fun `shows the task with its project`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals("Review the cart PR", viewModel.success.task.title)
        assertEquals("Grocery app", viewModel.success.project?.name)
    }

    @Test
    fun `mark as done stamps completedAt, reopening clears it`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setStatus(TaskStatus.DONE)
        assertEquals(TaskStatus.DONE, viewModel.success.task.status)
        assertEquals(now, viewModel.success.task.completedAt)

        viewModel.setStatus(TaskStatus.TODO)
        assertEquals(null, viewModel.success.task.completedAt)
    }

    @Test
    fun `start working on it moves the task to in progress`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setStatus(TaskStatus.IN_PROGRESS)

        assertEquals(TaskStatus.IN_PROGRESS, viewModel.success.task.status)
    }

    @Test
    fun `delete removes the task and signals the screen to close`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.delete()

        assertTrue(viewModel.isDeleted.value)
        assertTrue(tasks.current().isEmpty())
    }

    @Test
    fun `unknown task shows not found`() = runTest {
        val viewModel = createViewModel(taskId = 99).also { collect(it) }
        assertEquals(TaskDetailUiState.NotFound, viewModel.uiState.value)
    }
}