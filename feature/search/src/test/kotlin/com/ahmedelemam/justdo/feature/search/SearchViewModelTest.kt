package com.ahmedelemam.justdo.feature.search

import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeRecentSearchRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private val tasks = FakeTaskRepository(
        listOf(
            Task(id = 1, title = "Review the cart PR", category = Category.WORK, createdAt = now),
            Task(id = 2, title = "Weekly review", category = Category.PERSONAL, createdAt = now),
            Task(id = 3, title = "Call the plumber", category = Category.PERSONAL, createdAt = now),
        ),
    )
    private val projects = FakeProjectRepository(
        listOf(
            ProjectWithProgress(
                Project(id = 1, name = "Code review", color = ProjectColor.MINT, icon = ProjectIcon.FLAG, startDate = today, createdAt = now),
                totalTasks = 6, doneTasks = 3,
            ),
        ),
    )
    private val recent = FakeRecentSearchRepository(listOf("plumber"))

    private fun createViewModel() = SearchViewModel(
        taskRepository = tasks,
        projectRepository = projects,
        recentSearchRepository = recent,
        toggleTaskCompletion = ToggleTaskCompletionUseCase(tasks, clock),
        clock = clock,
    )

    private fun TestScope.collect(viewModel: SearchViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    @Test
    fun `empty field shows recent searches and no results`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertFalse(viewModel.uiState.value.hasQuery)
        assertEquals(listOf("plumber"), viewModel.uiState.value.recentSearches)
    }

    @Test
    fun `typing finds tasks and projects after the debounce`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.onQueryChange("review")
        assertFalse(viewModel.uiState.value.hasQuery) // still waiting for the debounce

        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)
        val state = viewModel.uiState.value
        assertEquals(listOf(1L, 2L), state.tasks.map { it.id })
        assertEquals(listOf(1L), state.projects.map { it.project.id })
        assertEquals(3, state.count(SearchFilter.ALL))
    }

    @Test
    fun `a single character doesn't search`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.onQueryChange("r")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)

        assertFalse(viewModel.uiState.value.hasQuery)
        assertTrue(viewModel.uiState.value.tasks.isEmpty())
    }

    @Test
    fun `tasks filter hides projects but keeps both counts`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.onQueryChange("review")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)

        viewModel.selectFilter(SearchFilter.TASKS)

        assertTrue(viewModel.uiState.value.visibleProjects.isEmpty())
        assertEquals(2, viewModel.uiState.value.visibleTasks.size)
        assertEquals(1, viewModel.uiState.value.count(SearchFilter.PROJECTS))
    }

    @Test
    fun `submitting saves the query to recent searches`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.onQueryChange("  review ")
        viewModel.saveQuery()

        assertEquals(listOf("review", "plumber"), viewModel.uiState.value.recentSearches)
    }

    @Test
    fun `results stay live when a task changes`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.onQueryChange("plumber")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1)

        viewModel.toggle(viewModel.uiState.value.tasks.single())

        assertTrue(viewModel.uiState.value.tasks.single().isDone)
    }
}