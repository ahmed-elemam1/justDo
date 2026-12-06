package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.reminder.PlannedReminder
import com.ahmedelemam.justdo.core.domain.reminder.ReminderScheduler
import com.ahmedelemam.justdo.core.domain.reminder.nextMorningSummary
import com.ahmedelemam.justdo.core.domain.reminder.planReminders
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.ZonedDateTime
import javax.inject.Inject

/**
 * Runs for the app's lifetime and keeps scheduled notifications in step with the data:
 * any change to tasks or settings, from any screen, flows through here.
 */
class SyncNotificationsUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val scheduler: ReminderScheduler,
    private val clock: Clock,
) {
    suspend operator fun invoke() = coroutineScope {
        launch { syncTaskReminders() }
        launch { syncMorningSummary() }
    }

    private suspend fun syncTaskReminders() {
        var scheduled: Map<Long, Instant>? = null // null until the first pass of this process
        combine(
            taskRepository.observeTasksWithReminders(),
            preferencesRepository.preferences.map { it.remindersEnabled }.distinctUntilChanged(),
        ) { tasks, enabled ->
            planReminders(tasks, Instant.now(clock), clock.zone, enabled).associate { it.taskId to it.triggerAt }
        }.collect { planned ->
            val previous = scheduled
            if (previous == null) {
                scheduler.cancelAllReminders() // fresh process: drop anything stale, then rebuild
            } else {
                (previous.keys - planned.keys).forEach(scheduler::cancel)
            }
            planned.forEach { (taskId, triggerAt) ->
                if (previous?.get(taskId) != triggerAt) scheduler.schedule(PlannedReminder(taskId, triggerAt))
            }
            scheduled = planned
        }
    }

    private suspend fun syncMorningSummary() {
        preferencesRepository.preferences
            .map { it.morningSummaryEnabled }
            .distinctUntilChanged()
            .collect { enabled ->
                if (enabled) scheduler.scheduleMorningSummary(nextMorningSummary(ZonedDateTime.now(clock)).toInstant())
                else scheduler.cancelMorningSummary()
            }
    }
}