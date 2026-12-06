package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.reminder.nextMorningSummary
import com.ahmedelemam.justdo.core.domain.reminder.reminderAt
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.model.Task
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZonedDateTime
import javax.inject.Inject

data class UpcomingReminder(val task: Task, val remindAt: LocalDateTime)

data class MorningSummaryPreview(val at: LocalDateTime, val openTasks: Int)

data class NotificationsFeed(
    val now: LocalDateTime,
    /** Open tasks whose due moment has passed, oldest first. */
    val overdue: List<Task>,
    /** Reminders that will fire between now and the end of tomorrow, soonest first. */
    val reminders: List<UpcomingReminder>,
    /** The next morning summary, when it's switched on. */
    val morningSummary: MorningSummaryPreview?,
) {
    val isEmpty: Boolean get() = overdue.isEmpty() && reminders.isEmpty() && morningSummary == null
}

/**
 * The Notifications screen, built live from the data: nothing is stored, so it's never stale.
 * Uses the same reminder-time rule as the scheduler, so what's listed is what will fire.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ObserveNotificationsUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<NotificationsFeed> {
        val today = LocalDate.now(clock)
        val windowEnd = today.plusDays(2).atStartOfDay() // today and tomorrow

        val summary: Flow<MorningSummaryPreview?> = preferencesRepository.preferences
            .map { it.morningSummaryEnabled }
            .distinctUntilChanged()
            .flatMapLatest { enabled ->
                if (!enabled) {
                    flowOf(null)
                } else {
                    val at = nextMorningSummary(ZonedDateTime.now(clock)).toLocalDateTime()
                    taskRepository.observeTasksForDate(at.toLocalDate())
                        .map { tasks -> MorningSummaryPreview(at, tasks.count { !it.isDone }) }
                }
            }

        return combine(
            taskRepository.observeOpenTasksDueBy(today),
            taskRepository.observeTasksWithReminders(),
            preferencesRepository.preferences.map { it.remindersEnabled }.distinctUntilChanged(),
            summary,
        ) { dueByToday, withReminders, remindersEnabled, summary ->
            val now = LocalDateTime.now(clock)
            NotificationsFeed(
                now = now,
                overdue = dueByToday.filter { it.isOverdue(now) },
                reminders = if (!remindersEnabled) emptyList() else withReminders
                    .mapNotNull { task ->
                        task.reminderAt(clock.zone)
                            ?.let { LocalDateTime.ofInstant(it, clock.zone) }
                            ?.takeIf { it.isAfter(now) && it.isBefore(windowEnd) }
                            ?.let { UpcomingReminder(task, it) }
                    }
                    .sortedBy { it.remindAt },
                morningSummary = summary,
            )
        }
    }
}
