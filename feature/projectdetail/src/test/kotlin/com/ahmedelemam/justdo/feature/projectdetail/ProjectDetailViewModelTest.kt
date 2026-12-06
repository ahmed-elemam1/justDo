package com.ahmedelemam.justdo.feature.projectdetail

import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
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
import com.ahmedelemam.justdo.core.ui.TaskFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectDetailViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private val project = Project(
        id = 1, name = "Grocery app", color = ProjectColor.IRIS, icon = ProjectIcon.BRIEFCASE,
        startDate = today, createdAt = now,
    )
    private val projects = FakeProjectRepository(listOf(ProjectWithProgress(project, totalTasks = 3, doneTasks = 1)))

    private fun task(id: Long, status: TaskStatus, projectId: Long = 1) = Task(
        id = id, title = "Task $id", projectId = projectId, category = Category.WORK,
        status = status, dueDate = today, createdAt = now,
    )

    private val tasks = FakeTaskRepository(
        listOf(
            task(1, TaskStatus.TODO),
            task(2, TaskStatus.IN_PROGRESS),
            task(3, TaskStatus.DONE),
            task(4, TaskStatus.TODO, projectId = 99), // another project: must not appear
        ),
    )

    private fun createViewModel(projectId: Long = 1) = ProjectDetailViewModel(
        projectId = projectId,
        projectRepository = projects,
        taskRepository = tasks,
        toggleTaskCompletion = ToggleTaskCompletionUseCase(tasks, clock),
        clock = clock,
    )

    private fun TestScope.collect(viewModel: ProjectDetailViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val ProjectDetailViewModel.success get() = uiState.value as ProjectDetailUiState.Success

    @Test
    fun `splits this project's tasks into open and done`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        val groups = viewModel.success.groups
        assertEquals(listOf(TaskGroupKind.OPEN, TaskGroupKind.DONE), groups.map { it.kind })
        assertEquals(listOf(1L, 2L), groups[0].tasks.map { it.id })
        assertEquals(listOf(3L), groups[1].tasks.map { it.id })
    }

    @Test
    fun `filter narrows the list and counts every status`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.selectFilter(TaskFilter.IN_PROGRESS)

        assertEquals(listOf(2L), viewModel.success.groups.flatMap { it.tasks }.map { it.id })
        assertEquals(
            mapOf(TaskFilter.ALL to 3, TaskFilter.TODO to 1, TaskFilter.IN_PROGRESS to 1, TaskFilter.DONE to 1),
            viewModel.success.counts,
        )
    }

    @Test
    fun `ticking an open task moves it to done`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.toggle(viewModel.success.groups[0].tasks.first())

        assertEquals(listOf(1L, 3L), viewModel.success.groups.last().tasks.map { it.id }.sorted())
    }

    @Test
    fun `archive toggles the project's archived flag`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setArchived(true)
        assertTrue(viewModel.success.project.project.isArchived)
    }

    @Test
    fun `delete removes the project and signals the screen to close`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.delete()

        assertTrue(viewModel.isDeleted.value)
        assertNull(projects.observeProject(1).first())
    }

    @Test
    fun `unknown project shows not found`() = runTest {
        val viewModel = createViewModel(projectId = 42).also { collect(it) }
        assertEquals(ProjectDetailUiState.NotFound, viewModel.uiState.value)
    }
}