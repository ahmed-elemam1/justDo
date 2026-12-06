package com.ahmedelemam.justdo.core.testing

import com.ahmedelemam.justdo.core.domain.reminder.PlannedReminder
import com.ahmedelemam.justdo.core.domain.reminder.ReminderScheduler
import java.time.Instant

/** Records what would be scheduled, so tests can assert on it. */
class FakeReminderScheduler : ReminderScheduler {
    val scheduled = mutableMapOf<Long, Instant>()
    var morningSummaryAt: Instant? = null
        private set
    var cancelAllCalls = 0
        private set

    override fun schedule(reminder: PlannedReminder) { scheduled[reminder.taskId] = reminder.triggerAt }
    override fun cancel(taskId: Long) { scheduled.remove(taskId) }
    override fun cancelAllReminders() { cancelAllCalls++; scheduled.clear() }
    override fun scheduleMorningSummary(at: Instant) { if (morningSummaryAt == null) morningSummaryAt = at }
    override fun cancelMorningSummary() { morningSummaryAt = null }
}