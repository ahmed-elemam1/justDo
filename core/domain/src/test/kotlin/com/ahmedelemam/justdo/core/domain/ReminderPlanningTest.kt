package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.reminder.nextMorningSummary
import com.ahmedelemam.justdo.core.domain.reminder.planReminders
import com.ahmedelemam.justdo.core.domain.reminder.reminderAt
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

class ReminderPlanningTest {

    private val zone = ZoneOffset.UTC
    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val today = LocalDate.of(2026, 11, 16)

    private fun task(id: Long, hour: Int, minutesBefore: Int? = 15, status: TaskStatus = TaskStatus.TODO) = Task(
        id = id, title = "T$id", category = Category.WORK, status = status,
        dueDate = today, dueTime = LocalTime.of(hour, 0), reminderMinutesBefore = minutesBefore, createdAt = now,
    )

    @Test
    fun `reminder fires the chosen minutes before the due time`() {
        assertEquals(Instant.parse("2026-11-16T09:45:00Z"), task(1, hour = 10).reminderAt(zone))
    }

    @Test
    fun `no reminder without minutes`() {
        assertNull(task(1, hour = 10, minutesBefore = null).reminderAt(zone))
    }

    @Test
    fun `plan skips done tasks and reminders already in the past`() {
        val planned = planReminders(
            listOf(task(1, hour = 10), task(2, hour = 7), task(3, hour = 11, status = TaskStatus.DONE)),
            now, zone, enabled = true,
        )
        assertEquals(listOf(1L), planned.map { it.taskId })
    }

    @Test
    fun `plan is empty when reminders are switched off`() {
        assertTrue(planReminders(listOf(task(1, hour = 10)), now, zone, enabled = false).isEmpty())
    }

    @Test
    fun `morning summary is today before 8 and tomorrow after`() {
        val early = ZonedDateTime.parse("2026-11-16T06:30:00Z")
        val late = ZonedDateTime.parse("2026-11-16T08:00:00Z") // exactly 8:00 counts as "already passed"
        assertEquals(ZonedDateTime.parse("2026-11-16T08:00:00Z"), nextMorningSummary(early))
        assertEquals(ZonedDateTime.parse("2026-11-17T08:00:00Z"), nextMorningSummary(late))
    }
}