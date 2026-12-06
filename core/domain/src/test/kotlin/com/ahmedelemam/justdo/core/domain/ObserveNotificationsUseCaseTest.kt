package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.ObserveNotificationsUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.model.UserPreferences
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

class ObserveNotificationsUseCaseTest {

    private val now = Instant.parse("2026-11-16T12:00:00Z") // Monday, noon
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private fun task(
        id: Long, date: LocalDate?, hour: Int? = null, reminder: Int? = null, status: TaskStatus = TaskStatus.TODO,
    ) = Task(
        id = id, title = "T$id", category = Category.WORK, status = status, dueDate = date,
        dueTime = hour?.let { LocalTime.of(it, 0) }, reminderMinutesBefore = reminder, createdAt = now,
    )

    private val tasks = FakeTaskRepository(
        listOf(
            task(1, today.minusDays(2)),                         // overdue (past day, no time)
            task(2, today, hour = 9),                            // overdue (earlier today)
            task(3, today, hour = 15, reminder = 15),            // reminder today 14:45
            task(4, today.plusDays(1), hour = 10, reminder = 30), // reminder tomorrow 09:30
            task(5, today.plusDays(3), hour = 10, reminder = 30), // too far ahead
            task(6, today, hour = 18),                           // due later today: neither
            task(7, today.minusDays(1), status = TaskStatus.DONE), // done: never overdue
        ),
    )

    private fun useCase(prefs: UserPreferences = UserPreferences()) =
        ObserveNotificationsUseCase(tasks, FakeUserPreferencesRepository(prefs), clock)

    @Test
    fun `overdue lists open tasks whose due moment has passed`() = runTest {
        assertEquals(listOf(1L, 2L), useCase()().first().overdue.map { it.id })
    }

    @Test
    fun `reminders cover today and tomorrow, soonest first`() = runTest {
        val reminders = useCase()().first().reminders
        assertEquals(listOf(3L, 4L), reminders.map { it.task.id })
        assertEquals(LocalDateTime.of(2026, 11, 16, 14, 45), reminders.first().remindAt)
    }

    @Test
    fun `no reminders listed when reminders are switched off`() = runTest {
        assertTrue(useCase(UserPreferences(remindersEnabled = false))().first().reminders.isEmpty())
    }

    @Test
    fun `morning summary shows tomorrow's open tasks when enabled`() = runTest {
        assertNull(useCase()().first().morningSummary)

        val summary = useCase(UserPreferences(morningSummaryEnabled = true))().first().morningSummary
        assertEquals(LocalDateTime.of(2026, 11, 17, 8, 0), summary?.at)
        assertEquals(1, summary?.openTasks) // task 4
    }
}
