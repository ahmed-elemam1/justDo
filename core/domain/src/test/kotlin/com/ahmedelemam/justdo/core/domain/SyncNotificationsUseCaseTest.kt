package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.SyncNotificationsUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.model.UserPreferences
import com.ahmedelemam.justdo.core.testing.FakeReminderScheduler
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class SyncNotificationsUseCaseTest {

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private fun task(id: Long, hour: Int) = Task(
        id = id, title = "T$id", category = Category.WORK, dueDate = today,
        dueTime = LocalTime.of(hour, 0), reminderMinutesBefore = 15, createdAt = now,
    )

    private val tasks = FakeTaskRepository(listOf(task(1, 10), task(2, 12)))
    private val preferences = FakeUserPreferencesRepository(UserPreferences(remindersEnabled = true))
    private val scheduler = FakeReminderScheduler()
    private val sync = SyncNotificationsUseCase(tasks, preferences, scheduler, clock)

    private fun TestScope.start() = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { sync() }

    @Test
    fun `schedules every open task's reminder on start`() = runTest {
        start()

        assertEquals(1, scheduler.cancelAllCalls) // stale work cleared first
        assertEquals(
            mapOf(1L to Instant.parse("2026-11-16T09:45:00Z"), 2L to Instant.parse("2026-11-16T11:45:00Z")),
            scheduler.scheduled,
        )
    }

    @Test
    fun `completing a task cancels its reminder, adding one schedules it`() = runTest {
        start()

        tasks.setStatus(1, TaskStatus.DONE, now)
        tasks.upsertTask(task(0, 15)) // id 0 → new task with id 3

        assertEquals(setOf(2L, 3L), scheduler.scheduled.keys)
    }

    @Test
    fun `switching reminders off cancels them all`() = runTest {
        start()

        preferences.setRemindersEnabled(false)

        assertTrue(scheduler.scheduled.isEmpty())
    }

    @Test
    fun `morning summary follows its setting`() = runTest {
        start()
        assertNull(scheduler.morningSummaryAt)

        preferences.setMorningSummaryEnabled(true)
        assertEquals(Instant.parse("2026-11-17T08:00:00Z"), scheduler.morningSummaryAt)

        preferences.setMorningSummaryEnabled(false)
        assertNull(scheduler.morningSummaryAt)
    }
}