package com.ahmedelemam.justdo.core.domain.reminder

import java.time.Instant

/** Domain-side port; core:notifications implements it with WorkManager. */
interface ReminderScheduler {
    fun schedule(reminder: PlannedReminder)
    fun cancel(taskId: Long)
    fun cancelAllReminders()

    /** Keeps a summary that's already scheduled; otherwise schedules one at [at]. */
    fun scheduleMorningSummary(at: Instant)
    fun cancelMorningSummary()
}