package com.ahmedelemam.justdo.core.notifications.work

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.ahmedelemam.justdo.core.domain.reminder.PlannedReminder
import com.ahmedelemam.justdo.core.domain.reminder.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clock: Clock,
) : ReminderScheduler {

    private val workManager get() = WorkManager.getInstance(context)

    override fun schedule(reminder: PlannedReminder) {
        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delayUntil(reminder.triggerAt))
            .setInputData(
                workDataOf(
                    TaskReminderWorker.KEY_TASK_ID to reminder.taskId,
                    TaskReminderWorker.KEY_TRIGGER_AT to reminder.triggerAt.toEpochMilli(),
                ),
            )
            .addTag(TAG_REMINDER)
            .build()
        // One unique job per task: rescheduling replaces the old one.
        workManager.enqueueUniqueWork(reminderWorkName(reminder.taskId), ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancel(taskId: Long) {
        workManager.cancelUniqueWork(reminderWorkName(taskId))
    }

    override fun cancelAllReminders() {
        workManager.cancelAllWorkByTag(TAG_REMINDER)
    }

    override fun scheduleMorningSummary(at: Instant) = enqueueMorningSummary(at, ExistingWorkPolicy.KEEP)

    /** Called by the summary worker itself; APPEND lets it queue tomorrow's run without cancelling itself. */
    internal fun scheduleNextMorningSummary(at: Instant) = enqueueMorningSummary(at, ExistingWorkPolicy.APPEND_OR_REPLACE)

    override fun cancelMorningSummary() {
        workManager.cancelUniqueWork(MORNING_SUMMARY_WORK)
    }

    private fun enqueueMorningSummary(at: Instant, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<MorningSummaryWorker>()
            .setInitialDelay(delayUntil(at))
            .build()
        workManager.enqueueUniqueWork(MORNING_SUMMARY_WORK, policy, request)
    }

    private fun delayUntil(at: Instant): Duration =
        Duration.between(Instant.now(clock), at).coerceAtLeast(Duration.ZERO)

    private companion object {
        const val TAG_REMINDER = "task_reminder"
        const val MORNING_SUMMARY_WORK = "morning_summary"
        fun reminderWorkName(taskId: Long) = "task_reminder_$taskId"
    }
}

/**
 * Shows a task's reminder again after [delay] (the Snooze button). Its own unique work, outside the reminders tag,
 * so the data sync — which cancels reminders it didn't plan — leaves it alone.
 */
internal fun enqueueSnooze(context: Context, taskId: Long, delay: Duration) {
    val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
        .setInitialDelay(delay)
        .setInputData(
            workDataOf(
                TaskReminderWorker.KEY_TASK_ID to taskId,
                TaskReminderWorker.KEY_SNOOZED to true,
            ),
        )
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork("task_snooze_$taskId", ExistingWorkPolicy.REPLACE, request)
}
