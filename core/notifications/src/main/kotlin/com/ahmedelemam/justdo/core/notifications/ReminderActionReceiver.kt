package com.ahmedelemam.justdo.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.notifications.work.enqueueSnooze
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** The reminder's buttons: Done (then Undo), Snooze 15 min and Tomorrow. */
class ReminderActionReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface ReceiverEntryPoint {
        fun taskRepository(): TaskRepository
        fun projectRepository(): ProjectRepository
        fun notifier(): JustDoNotifier
        fun clock(): Clock
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action?.takeIf { it in ACTIONS } ?: return
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L).takeIf { it > 0 } ?: return
        val deps = EntryPointAccessors.fromApplication(context.applicationContext, ReceiverEntryPoint::class.java)

        val pending = goAsync() // keep the receiver alive for the database write
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                handle(context.applicationContext, action, taskId, intent, deps)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handle(context: Context, action: String, taskId: Long, intent: Intent, deps: ReceiverEntryPoint) {
        val tasks = deps.taskRepository()
        val notifier = deps.notifier()
        val clock = deps.clock()
        val task = tasks.observeTask(taskId).first() ?: return notifier.cancelReminder(taskId) // deleted meanwhile
        val today = LocalDate.now(clock)

        when (action) {
            ACTION_MARK_DONE -> {
                tasks.setStatus(taskId, TaskStatus.DONE, Instant.now(clock))
                // "6 of 8 today" only makes sense for a task that's due today.
                val doneOfToday = if (task.dueDate == today) {
                    tasks.observeTasksForDate(today).first().let { day -> day.count { it.isDone } to day.size }
                } else {
                    null
                }
                notifier.showMarkedDone(task, doneOfToday, previousStatus = task.status)
            }
            ACTION_UNDO -> {
                val previous = intent.getStringExtra(EXTRA_PREVIOUS_STATUS)
                    ?.let { name -> TaskStatus.entries.firstOrNull { it.name == name } }
                    ?.takeIf { it != TaskStatus.DONE }
                    ?: TaskStatus.TODO
                tasks.setStatus(taskId, previous, null)
                // Bring the reminder back, quietly: the task still needs doing.
                notifier.showReminder(task.copy(status = previous, completedAt = null), projectName(task, deps), silent = true)
            }
            ACTION_SNOOZE -> {
                notifier.cancelReminder(taskId)
                enqueueSnooze(context, taskId, SNOOZE)
            }
            ACTION_TOMORROW -> {
                // Always tomorrow's date, whatever it was due; the time stays.
                tasks.upsertTask(task.copy(dueDate = today.plusDays(1))) // the reminder is rescheduled by SyncNotifications
                notifier.cancelReminder(taskId)
            }
        }
    }

    private suspend fun projectName(task: Task, deps: ReceiverEntryPoint): String? =
        task.projectId?.let { deps.projectRepository().observeProject(it).first()?.project?.name }

    companion object {
        const val ACTION_MARK_DONE = "com.ahmedelemam.justdo.action.MARK_DONE"
        const val ACTION_UNDO = "com.ahmedelemam.justdo.action.UNDO_DONE"
        const val ACTION_SNOOZE = "com.ahmedelemam.justdo.action.SNOOZE"
        const val ACTION_TOMORROW = "com.ahmedelemam.justdo.action.TOMORROW"
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_PREVIOUS_STATUS = "previous_status"
        private val ACTIONS = setOf(ACTION_MARK_DONE, ACTION_UNDO, ACTION_SNOOZE, ACTION_TOMORROW)

        /** Matches the "Snooze 15 min" label. */
        private val SNOOZE: Duration = Duration.ofMinutes(15)
    }
}
