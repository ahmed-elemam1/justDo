package com.ahmedelemam.justdo.feature.projects

import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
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
class ProjectsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private fun project(
        id: Long, total: Int, done: Int, end: LocalDate? = null, archived: Boolean = false,
    ) = ProjectWithProgress(
        project = Project(
            id = id, name = "P$id", color = ProjectColor.IRIS, icon = ProjectIcon.FLAG,
            startDate = today.minusDays(10), endDate = end, isArchived = archived, createdAt = now,
        ),
        totalTasks = total,
        doneTasks = done,
    )

    private val repo = FakeProjectRepository(
        listOf(
            project(1, total = 10, done = 4, end = today.plusDays(20)), // active, not due soon
            project(2, total = 5, done = 3, end = today.plusDays(6)),   // active, due soon
            project(3, total = 4, done = 1, end = today.minusDays(2)),  // active, overdue → first in due soon
            project(4, total = 0, done = 0),                            // active (empty)
            project(5, total = 3, done = 3, end = today.plusDays(1)),   // completed (never "due soon")
            project(6, total = 2, done = 1, archived = true),           // archived
        ),
    )

    private fun createViewModel() = ProjectsViewModel(repo, clock)

    private fun TestScope.collect(viewModel: ProjectsViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val ProjectsViewModel.success get() = uiState.value as ProjectsUiState.Success

    @Test
    fun `starts on active with counts for every tab`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals(ProjectFilter.ACTIVE, viewModel.success.filter)
        assertEquals(listOf(1L, 2L, 3L, 4L), viewModel.success.projects.map { it.project.id })
        assertEquals(
            mapOf(ProjectFilter.ACTIVE to 4, ProjectFilter.COMPLETED to 1, ProjectFilter.ARCHIVED to 1),
            viewModel.success.counts,
        )
    }

    @Test
    fun `header sums active projects and their tasks`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals(4, viewModel.success.activeCount)
        assertEquals(19, viewModel.success.activeTaskCount) // 10 + 5 + 4 + 0
    }

    @Test
    fun `due soon lists active projects ending within two weeks, nearest first`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals(listOf(3L, 2L), viewModel.success.dueSoon.map { it.item.project.id })
        assertEquals(listOf(-2L, 6L), viewModel.success.dueSoon.map { it.daysLeft })
    }

    @Test
    fun `switching tabs filters the grid and hides due soon`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.selectFilter(ProjectFilter.COMPLETED)
        assertEquals(listOf(5L), viewModel.success.projects.map { it.project.id })
        assertTrue(viewModel.success.dueSoon.isEmpty())

        viewModel.selectFilter(ProjectFilter.ARCHIVED)
        assertEquals(listOf(6L), viewModel.success.projects.map { it.project.id })
    }
}