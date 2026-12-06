package com.ahmedelemam.justdo.core.domain.reminder

import com.ahmedelemam.justdo.core.model.Task
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class PlannedReminder(val taskId: Long, val triggerAt: Instant)

/** When this task's reminder should fire, or null if it doesn't have one. */
fun Task.reminderAt(zone: ZoneId): Instant? {
    val minutes = reminderMinutesBefore ?: return null
    val date = dueDate ?: return null
    val time = dueTime ?: return null
    return LocalDateTime.of(date, time).minusMinutes(minutes.toLong()).atZone(zone).toInstant()
}

/** Pure: which reminders should exist right now. Done tasks and reminders already in the past are skipped. */
fun planReminders(tasks: List<Task>, now: Instant, zone: ZoneId, enabled: Boolean): List<PlannedReminder> {
    if (!enabled) return emptyList()
    return tasks
        .filterNot { it.isDone }
        .mapNotNull { task -> task.reminderAt(zone)?.takeIf { it.isAfter(now) }?.let { PlannedReminder(task.id, it) } }
}

val MorningSummaryTime: LocalTime = LocalTime.of(8, 0)

/** The next 08:00 strictly after [now]: today if it's still early, otherwise tomorrow. */
fun nextMorningSummary(now: ZonedDateTime, at: LocalTime = MorningSummaryTime): ZonedDateTime {
    val todayAt = now.with(at)
    return if (todayAt.isAfter(now)) todayAt else todayAt.plusDays(1)
}