package com.ahmedelemam.justdo.feature.notifications

import com.ahmedelemam.justdo.core.domain.usecase.ObserveNotificationsUseCase
import com.ahmedelemam.justdo.core.domain.usecase.SetTaskStatusUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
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
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T12:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private val overdue = Task(
        id = 1, title = "Pay the internet bill", category = Category.PERSONAL,
        dueDate = today.minusDays(1), dueTime = LocalTime.of(18, 0), createdAt = now,
    )
    private val withReminder = Task(
        id = 2, title = "Call the plumber", category = Category.PERSONAL,
        dueDate = today, dueTime = LocalTime.of(17, 0), reminderMinutesBefore = 30, createdAt = now,
    )
    private val tasks = FakeTaskRepository(listOf(overdue, withReminder))

    private fun createViewModel() = NotificationsViewModel(
        observeNotifications = ObserveNotificationsUseCase(tasks, FakeUserPreferencesRepository(), clock),
        projectRepository = FakeProjectRepository(),
        taskRepository = tasks,
        setTaskStatus = SetTaskStatusUseCase(tasks, clock),
        clock = clock,
    )

    private fun TestScope.collect(viewModel: NotificationsViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val NotificationsViewModel.feed get() = (uiState.value as NotificationsUiState.Success).feed
    private fun task(id: Long) = tasks.current().single { it.id == id }

    @Test
    fun `mark done clears it from needs attention, and undo brings it back`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.markDone(overdue)
        assertTrue(viewModel.feed.overdue.isEmpty())
        assertEquals(TaskStatus.DONE, task(1).status)

        viewModel.undo(viewModel.changes.first())
        assertEquals(listOf(1L), viewModel.feed.overdue.map { it.id })
        assertNull(task(1).completedAt)
    }

    @Test
    fun `move to tomorrow keeps the time and leaves needs attention`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.moveToTomorrow(overdue)

        assertEquals(today.plusDays(1), task(1).dueDate)
        assertEquals(LocalTime.of(18, 0), task(1).dueTime)
        assertTrue(viewModel.feed.overdue.isEmpty())
    }

    @Test
    fun `turning off a reminder keeps the task but removes it from coming up`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        assertEquals(listOf(2L), viewModel.feed.reminders.map { it.task.id })

        viewModel.turnOffReminder(withReminder)

        assertNull(task(2).reminderMinutesBefore)
        assertTrue(viewModel.feed.reminders.isEmpty())
    }
}
