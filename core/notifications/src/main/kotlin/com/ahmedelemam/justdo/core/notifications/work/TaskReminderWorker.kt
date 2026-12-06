package com.ahmedelemam.justdo.core.notifications.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ahmedelemam.justdo.core.domain.reminder.reminderAt
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.notifications.JustDoNotifier
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.Clock

@HiltWorker
internal class TaskReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val taskRepository: TaskRepository,
    private val projectRepository: ProjectRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val notifier: JustDoNotifier,
    private val clock: Clock,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        val expectedTrigger = inputData.getLong(KEY_TRIGGER_AT, -1L)
        val snoozed = inputData.getBoolean(KEY_SNOOZED, false)
        val task = taskRepository.observeTask(taskId).first() ?: return Result.success() // deleted meanwhile

        // Re-check at fire time: the task may have been completed, rescheduled or reminders switched off.
        // A snoozed reminder fires on its own clock, so only the first two checks apply.
        val stillWanted = !task.isDone &&
                preferencesRepository.preferences.first().remindersEnabled &&
                (snoozed || task.reminderAt(clock.zone)?.toEpochMilli() == expectedTrigger)
        if (stillWanted) {
            val projectName = task.projectId?.let { projectRepository.observeProject(it).first()?.project?.name }
            notifier.showReminder(task, projectName)
        }
        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TRIGGER_AT = "trigger_at"
        const val KEY_SNOOZED = "snoozed"
    }
}