package com.ahmedelemam.justdo.feature.calendar

import com.ahmedelemam.justdo.core.domain.usecase.ObserveDaySummaryUseCase
import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import com.ahmedelemam.justdo.core.ui.TaskFilter
import com.ahmedelemam.justdo.core.model.UserPreferences
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import java.time.DayOfWeek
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
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private fun task(id: Long, date: LocalDate, hour: Int, status: TaskStatus = TaskStatus.TODO) = Task(
        id = id, title = "Task $id", category = Category.WORK, status = status,
        dueDate = date, dueTime = LocalTime.of(hour, 0), createdAt = now,
    )

    private val tasks = FakeTaskRepository(
        listOf(
            task(1, today, 7, TaskStatus.DONE),       // morning
            task(2, today, 13),                       // afternoon
            task(3, today, 19, TaskStatus.IN_PROGRESS), // evening
            task(4, today.plusDays(2), 9),            // another day
        ),
    )

    private fun createViewModel(
        preferences: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
    ) = CalendarViewModel(
        taskRepository = tasks,
        projectRepository = FakeProjectRepository(),
        userPreferencesRepository = preferences,
        observeDaySummary = ObserveDaySummaryUseCase(tasks),
        toggleTaskCompletion = ToggleTaskCompletionUseCase(tasks, clock),
        clock = clock,
    )

    private fun TestScope.collect(viewModel: CalendarViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val CalendarViewModel.success get() = uiState.value as CalendarUiState.Success

    @Test
    fun `starts on today with tasks grouped by part of day`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals(today, viewModel.success.selectedDate)
        assertEquals(
            listOf(PartOfDay.MORNING, PartOfDay.AFTERNOON, PartOfDay.EVENING),
            viewModel.success.sections.map { it.partOfDay },
        )
    }

    @Test
    fun `strip is the whole month and marks days that have tasks`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        val days = viewModel.success.days
        assertEquals(30, days.size) // November 2026
        assertEquals(LocalDate.of(2026, 11, 1), days.first())
        assertEquals(LocalDate.of(2026, 11, 30), days.last())
        assertEquals(setOf(today, today.plusDays(2)), viewModel.success.datesWithTasks)
    }

    @Test
    fun `next month lands on the 1st and the strip follows`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.showNextMonth()

        assertEquals(LocalDate.of(2026, 12, 1), viewModel.success.selectedDate)
        assertEquals(31, viewModel.success.days.size)
        assertEquals(emptySet<LocalDate>(), viewModel.success.datesWithTasks)
    }

    @Test
    fun `previous month lands on its last day, and coming back lands on today`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.showPreviousMonth()
        assertEquals(LocalDate.of(2026, 10, 31), viewModel.success.selectedDate)

        viewModel.showNextMonth()
        assertEquals(today, viewModel.success.selectedDate) // November holds today
    }

    @Test
    fun `picking a date in another year switches the strip to that month`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.selectDate(LocalDate.of(2028, 2, 10))

        assertEquals(29, viewModel.success.days.size) // leap year
        assertTrue(LocalDate.of(2028, 2, 10) in viewModel.success.days)
    }

    @Test
    fun `filter shows only matching tasks and counts every status`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.selectFilter(TaskFilter.DONE)

        assertEquals(listOf(1L), viewModel.success.sections.flatMap { it.tasks }.map { it.id })
        assertEquals(
            mapOf(TaskFilter.ALL to 3, TaskFilter.TODO to 1, TaskFilter.IN_PROGRESS to 1, TaskFilter.DONE to 1),
            viewModel.success.counts,
        )
    }

    @Test
    fun `selecting another day switches tasks and resets the filter`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.selectFilter(TaskFilter.DONE)
        viewModel.selectDate(today.plusDays(2))

        assertEquals(TaskFilter.ALL, viewModel.success.filter)
        assertEquals(listOf(4L), viewModel.success.summary.tasks.map { it.id })
    }

    @Test
    fun `ticking a task marks it done and the summary updates`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        val open = viewModel.success.summary.tasks.first { it.id == 2L }

        viewModel.toggle(open)

        assertEquals(2, viewModel.success.summary.done)
        assertTrue(viewModel.success.summary.tasks.first { it.id == 2L }.isDone)
    }

    @Test
    fun `week start reaches the state for the month picker`() = runTest {
        val viewModel = createViewModel(
            FakeUserPreferencesRepository(UserPreferences(weekStart = DayOfWeek.MONDAY)),
        ).also { collect(it) }

        assertEquals(DayOfWeek.MONDAY, viewModel.success.weekStart)
    }
}
