package com.ahmedelemam.justdo.core.notifications.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ahmedelemam.justdo.core.domain.reminder.nextMorningSummary
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.notifications.JustDoNotifier
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import java.time.ZonedDateTime

/** Posts today's summary, then queues tomorrow's run (a one-off chain stays on 8:00; periodic work drifts). */
@HiltWorker
internal class MorningSummaryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskRepository: TaskRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val notifier: JustDoNotifier,
    private val scheduler: WorkManagerReminderScheduler,
    private val clock: Clock,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val preferences = preferencesRepository.preferences.first()
        if (!preferences.morningSummaryEnabled) return Result.success() // switched off: end the chain

        val openToday = taskRepository.observeTasksForDate(LocalDate.now(clock)).first().filterNot { it.isDone }
        notifier.showMorningSummary(openToday, preferences.name) // no-op on a free day

        scheduler.scheduleNextMorningSummary(nextMorningSummary(ZonedDateTime.now(clock)).toInstant())
        return Result.success()
    }
}
