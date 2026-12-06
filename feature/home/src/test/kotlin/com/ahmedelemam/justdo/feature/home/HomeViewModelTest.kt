package com.ahmedelemam.justdo.feature.home

import com.ahmedelemam.justdo.core.domain.usecase.ObserveDaySummaryUseCase
import com.ahmedelemam.justdo.core.domain.usecase.ObserveGreetingUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.model.UserPreferences
import com.ahmedelemam.justdo.core.testing.FakeProfilePhotoRepository
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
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
class HomeViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    // 09:00 UTC on 14 Nov 2026 → morning
    private val now = Instant.parse("2026-11-14T09:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 14)

    private val tasks = FakeTaskRepository()
    private val projects = FakeProjectRepository()
    private val prefs = FakeUserPreferencesRepository(UserPreferences(name = "Ahmed"))

    private fun createViewModel() = HomeViewModel(
        observeGreeting = ObserveGreetingUseCase(prefs, clock),
        observeDaySummary = ObserveDaySummaryUseCase(tasks),
        projectRepository = projects,
        taskRepository = tasks,
        profilePhotoRepository = FakeProfilePhotoRepository(),
        clock = clock,
    )

    private fun task(id: Long, due: LocalDate, status: TaskStatus) = Task(
        id = id, title = "Task $id", category = Category.WORK, status = status, dueDate = due, createdAt = now,
    )

    private fun project(id: Long, total: Int, done: Int) = ProjectWithProgress(
        Project(id, "Project $id", color = ProjectColor.IRIS, icon = ProjectIcon.BRIEFCASE, startDate = today, createdAt = now),
        totalTasks = total, doneTasks = done,
    )

    @Test
    fun `state is Loading before anything is collected`() {
        assertEquals(HomeUiState.Loading, createViewModel().uiState.value)
    }

    @Test
    fun `greets the user by name for the current part of day`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(PartOfDay.MORNING, state.greeting.partOfDay)
        assertEquals("Ahmed", state.greeting.name)
    }

    @Test
    fun `today summary only counts tasks due today`() = runTest {
        tasks.send(
            listOf(
                task(1, today, TaskStatus.DONE),
                task(2, today, TaskStatus.TODO),
                task(3, today.plusDays(1), TaskStatus.TODO),
            ),
        )
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(2, state.today.total)
        assertEquals(1, state.today.done)
    }

    @Test
    fun `in progress only includes started but unfinished projects`() = runTest {
        projects.send(
            listOf(
                project(1, total = 5, done = 0), // not started
                project(2, total = 5, done = 3), // in progress ✓
                project(3, total = 4, done = 4), // finished
            ),
        )
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(listOf(2L), state.inProgress.map { it.project.id })
        assertEquals(3, state.projects.size)
    }

    @Test
    fun `empty when there are no tasks today and no projects`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertTrue((viewModel.uiState.value as HomeUiState.Success).isEmpty)
    }
}