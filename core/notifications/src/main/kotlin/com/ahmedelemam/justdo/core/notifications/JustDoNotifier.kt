package com.ahmedelemam.justdo.core.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Typeface
import android.os.Build
import android.os.LocaleList
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.model.withLatinDigits
import com.ahmedelemam.justdo.core.ui.capitalizeDateNames
import com.ahmedelemam.justdo.core.ui.displayName
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds and posts every notification the app shows. Standard Android templates only, so they look native
 * on every phone: the app's card as the small icon, a category tile / date tile as the large icon.
 */
@Singleton
class JustDoNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appLanguage: AppLanguageRepository,
    private val clock: Clock,
) {
    private val manager = NotificationManagerCompat.from(context)
    private val art = NotificationArt(context)

    /**
     * Notifications are built from the application context, which below Android 13 doesn't follow the
     * app's own language, so resolve it here: the chosen language (else the phone's), with Western digits.
     */
    private fun locale(): Locale =
        appLanguage.selected()?.locale ?: context.resources.configuration.locales[0].withLatinDigits()

    private var localized: Pair<Locale, Context>? = null

    private fun strings(): Context {
        val locale = locale()
        localized?.let { (cached, ctx) -> if (cached == locale) return ctx }
        val config = Configuration(context.resources.configuration).apply { setLocales(LocaleList(locale)) }
        return context.createConfigurationContext(config).also { localized = locale to it }
    }

    /**
     * "Send the proposal to Sara" / "Due 3:00 PM · in 15 min", the project in the header, the category tile on
     * the right. Expanded: the task's notes and Done · Snooze 15 min · Tomorrow. [silent] re-posts without
     * sound or heads-up (after Undo).
     */
    @SuppressLint("MissingPermission") // checked in canNotify()
    fun showReminder(task: Task, projectName: String?, silent: Boolean = false) {
        if (!canNotify()) return
        ensureChannels()
        val s = strings()
        val now = LocalDateTime.now(clock)
        val overdue = task.isOverdue(now)
        val due = dueText(task, now, overdue)
        val notes = task.description.trim()
        val expanded = if (notes.isEmpty()) due else SpannableStringBuilder(due).append('\n').append(notes)
        val id = reminderNotificationId(task.id)

        val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.core_notifications_ic_notification)
            .setColor(IRIS)
            .setContentTitle(task.title)
            .setContentText(due)
            .setSubText(projectName)
            .setLargeIcon(art.categoryTile(task.category))
            .setStyle(NotificationCompat.BigTextStyle().bigText(expanded))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setGroup(GROUP_REMINDERS)
            .setSilent(silent)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(taskId = task.id))
            .addAction(0, s.getString(R.string.core_notifications_done), actionIntent(ReminderActionReceiver.ACTION_MARK_DONE, task.id))
        // Snoozing something already late doesn't help; moving it to tomorrow does.
        if (!overdue) {
            builder.addAction(0, s.getString(R.string.core_notifications_snooze), actionIntent(ReminderActionReceiver.ACTION_SNOOZE, task.id))
        }
        builder.addAction(0, s.getString(R.string.core_notifications_tomorrow), actionIntent(ReminderActionReceiver.ACTION_TOMORROW, task.id))

        manager.notify(id, builder.build())
        refreshReminderGroup(posted = id to task.title)
    }

    /** Replaces the reminder after Done: "Marked done" / "Title · 6 of 8 today", with Undo, gone after 5 s. */
    @SuppressLint("MissingPermission") // checked in canNotify()
    fun showMarkedDone(task: Task, doneOfToday: Pair<Int, Int>?, previousStatus: TaskStatus) {
        val id = reminderNotificationId(task.id)
        if (!canNotify()) {
            cancelReminder(task.id)
            return
        }
        val s = strings()
        val text = doneOfToday?.let { (done, total) ->
            task.title + SEPARATOR + s.getString(R.string.core_notifications_done_today, done, total)
        } ?: task.title
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.core_notifications_ic_notification)
            .setColor(IRIS)
            .setContentTitle(s.getString(R.string.core_notifications_marked_done))
            .setContentText(text)
            .setLargeIcon(art.doneTile())
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setTimeoutAfter(MARKED_DONE_TIMEOUT_MS)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(taskId = task.id))
            .addAction(0, s.getString(R.string.core_notifications_undo), undoIntent(task.id, previousStatus))
            .build()
        manager.notify(id, notification)
        refreshReminderGroup(removedId = id) // it left the reminders group
    }

    /** "Good morning, Ahmed" / "5 tasks today · first at 9:00 AM", today's date tile, up to 5 tasks with times. */
    @SuppressLint("MissingPermission") // checked in canNotify()
    fun showMorningSummary(openTasks: List<Task>, name: String?) {
        if (openTasks.isEmpty() || !canNotify()) return
        ensureChannels()
        val s = strings()
        val locale = locale()
        val title = name?.let { s.getString(R.string.core_notifications_summary_title_named, it) }
            ?: s.getString(R.string.core_notifications_summary_title)
        val tasks = openTasks.sortedWith(compareBy(nullsLast<LocalTime>()) { it.dueTime })
        val count = s.resources.getQuantityString(R.plurals.core_notifications_summary_text, tasks.size, tasks.size)
        val firstTime = tasks.firstNotNullOfOrNull { it.dueTime }?.formatShort()
        val text = firstTime?.let { count + SEPARATOR + s.getString(R.string.core_notifications_first_at, it) } ?: count

        // Expanded: "9:00 AM  Review the cart PR", the time in bold.
        val inbox = NotificationCompat.InboxStyle().setBigContentTitle(title)
        tasks.take(MAX_LINES).forEach { task ->
            val time = task.dueTime?.formatShort()
            inbox.addLine(
                if (time == null) task.title
                else SpannableStringBuilder().append(time, StyleSpan(Typeface.BOLD), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE).append("  ").append(task.title),
            )
        }
        if (tasks.size > MAX_LINES) {
            inbox.setSummaryText(s.getString(R.string.core_notifications_summary_more, tasks.size - MAX_LINES))
        }

        val today = LocalDate.now(clock)
        val weekday = today.dayOfWeek.displayName(TextStyle.SHORT, locale).trimEnd('.').uppercase(locale)
        val notification = NotificationCompat.Builder(context, CHANNEL_SUMMARY)
            .setSmallIcon(R.drawable.core_notifications_ic_notification)
            .setColor(IRIS)
            .setContentTitle(title)
            .setContentText(text)
            .setSubText(s.getString(R.string.core_notifications_today))
            .setLargeIcon(art.dateTile(weekday, today.dayOfMonth.toString()))
            .setStyle(inbox)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .addAction(0, s.getString(R.string.core_notifications_open_today), openAppIntent())
            .addAction(0, s.getString(R.string.core_notifications_add_task), addTaskIntent())
            .build()
        manager.notify(MORNING_SUMMARY_NOTIFICATION_ID, notification)
    }

    fun cancelReminder(taskId: Long) {
        val id = reminderNotificationId(taskId)
        manager.cancel(id)
        refreshReminderGroup(removedId = id)
    }

    /**
     * Today: "Due 3:00 PM · in 15 min" (minutes only within the hour), "Due now"; later days: "Due tomorrow, 3:00 PM",
     * "Due Mon 23 Nov, 3:00 PM"; late: "Overdue · was due 11:00 AM" with Overdue in coral.
     */
    private fun dueText(task: Task, now: LocalDateTime, overdue: Boolean): CharSequence {
        val s = strings()
        val date = task.dueDate
        val time = task.dueTime
        val today = now.toLocalDate()
        if (overdue) {
            val label = SpannableString(s.getString(R.string.core_notifications_overdue)).apply {
                setSpan(ForegroundColorSpan(art.overdueColor), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            val was = time?.let {
                val whenText = if (date == today || date == null) it.formatShort() else "${date.formatShortDate()}, ${it.formatShort()}"
                s.getString(R.string.core_notifications_was_due, whenText)
            } ?: return label
            return TextUtils.concat(label, SEPARATOR, was)
        }
        if (date == null || time == null) return ""
        val minutesLeft = Duration.between(now, LocalDateTime.of(date, time)).toMinutes()
        if (minutesLeft <= 0) return s.getString(R.string.core_notifications_due_now)
        val due = when (date) {
            today -> s.getString(R.string.core_notifications_due_at, time.formatShort())
            today.plusDays(1) -> s.getString(R.string.core_notifications_due_tomorrow, time.formatShort())
            else -> s.getString(R.string.core_notifications_due_on, date.formatShortDate(), time.formatShort())
        }
        if (minutesLeft >= 60) return due
        val minutes = minutesLeft.toInt()
        return due + SEPARATOR + s.resources.getQuantityString(R.plurals.core_notifications_in_minutes, minutes, minutes)
    }

    /**
     * Two or more reminders showing at once are bundled under "justDo · 3 reminders", listing their titles.
     * The system only tells us what's showing, so [posted] / [removedId] cover the change being made right now.
     */
    @SuppressLint("MissingPermission") // checked in canNotify()
    private fun refreshReminderGroup(posted: Pair<Int, String>? = null, removedId: Int? = null) {
        val showing = context.getSystemService(NotificationManager::class.java)?.activeNotifications.orEmpty()
            .filter { it.notification.group == GROUP_REMINDERS && (it.notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0 }
            .filter { it.id != posted?.first && it.id != removedId }
            .mapNotNull { it.notification.extras.getCharSequence(NotificationCompat.EXTRA_TITLE) }
        val titles = showing + listOfNotNull(posted?.second)
        if (titles.size < 2 || !canNotify()) {
            manager.cancel(REMINDER_GROUP_SUMMARY_ID)
            return
        }
        val s = strings()
        val title = s.resources.getQuantityString(R.plurals.core_notifications_reminders_count, titles.size, titles.size)
        val inbox = NotificationCompat.InboxStyle().setBigContentTitle(title)
        titles.take(MAX_LINES).forEach { inbox.addLine(it) }
        val summary = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.core_notifications_ic_notification)
            .setColor(IRIS)
            .setContentTitle(title)
            .setContentText(TextUtils.join(", ", titles))
            .setStyle(inbox)
            .setGroup(GROUP_REMINDERS)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN) // the reminders alert, not the bundle
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()
        manager.notify(REMINDER_GROUP_SUMMARY_ID, summary)
    }

    private fun canNotify(): Boolean =
        manager.areNotificationsEnabled() &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

    /** Idempotent: creating an existing channel just updates its name/description. */
    private fun ensureChannels() {
        manager.createNotificationChannelsCompat(
            listOf(
                NotificationChannelCompat.Builder(CHANNEL_REMINDERS, NotificationManagerCompat.IMPORTANCE_HIGH)
                    .setName(strings().getString(R.string.core_notifications_channel_reminders))
                    .setDescription(strings().getString(R.string.core_notifications_channel_reminders_desc))
                    .build(),
                NotificationChannelCompat.Builder(CHANNEL_SUMMARY, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                    .setName(strings().getString(R.string.core_notifications_channel_summary))
                    .setDescription(strings().getString(R.string.core_notifications_channel_summary_desc))
                    .build(),
            ),
        )
    }

    /** Opens the app; with a task id, MainActivity goes straight to that task's detail screen. */
    private fun openAppIntent(taskId: Long? = null): PendingIntent? {
        val launch = launchIntent()?.apply { if (taskId != null) putExtra(EXTRA_OPEN_TASK_ID, taskId) } ?: return null
        // A request code per task, or every reminder would share (and overwrite) one PendingIntent's extras.
        val requestCode = taskId?.let(::reminderNotificationId) ?: 0
        return PendingIntent.getActivity(context, requestCode, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    /** Opens the app with the Add task sheet up. */
    private fun addTaskIntent(): PendingIntent? {
        val launch = launchIntent()?.putExtra(EXTRA_ADD_TASK, true) ?: return null
        return PendingIntent.getActivity(context, ADD_TASK_REQUEST_CODE, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun launchIntent(): Intent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    /** Each action has its own Intent action, so one request code per task keeps them all apart. */
    private fun actionIntent(action: String, taskId: Long, extras: Intent.() -> Unit = {}): PendingIntent {
        val intent = Intent(context, ReminderActionReceiver::class.java)
            .setAction(action)
            .putExtra(ReminderActionReceiver.EXTRA_TASK_ID, taskId)
            .apply(extras)
        return PendingIntent.getBroadcast(
            context, reminderNotificationId(taskId), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun undoIntent(taskId: Long, previousStatus: TaskStatus) =
        actionIntent(ReminderActionReceiver.ACTION_UNDO, taskId) {
            putExtra(ReminderActionReceiver.EXTRA_PREVIOUS_STATUS, previousStatus.name)
        }

    private fun LocalTime.formatShort(): String = format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale()))

    private fun LocalDate.formatShortDate(): String {
        val locale = locale()
        return format(DateTimeFormatter.ofPattern("EEE d MMM", locale)).capitalizeDateNames(locale)
    }

    companion object {
        const val EXTRA_OPEN_TASK_ID = "com.ahmedelemam.justdo.extra.OPEN_TASK_ID"
        const val EXTRA_ADD_TASK = "com.ahmedelemam.justdo.extra.ADD_TASK"
        const val CHANNEL_REMINDERS = "task_reminders"
        const val CHANNEL_SUMMARY = "morning_summary"
        private const val GROUP_REMINDERS = "com.ahmedelemam.justdo.REMINDERS"
        private const val MORNING_SUMMARY_NOTIFICATION_ID = 1
        private const val REMINDER_GROUP_SUMMARY_ID = 2
        private const val ADD_TASK_REQUEST_CODE = 1
        private const val MAX_LINES = 5
        private const val MARKED_DONE_TIMEOUT_MS = 5_000L
        private const val SEPARATOR = " · "
        private const val IRIS = 0xFF6A4CFF.toInt()

        /** One notification per task; 1000+ keeps clear of the summaries' ids. */
        fun reminderNotificationId(taskId: Long): Int = (taskId % 1_000_000_000L).toInt() + 1000
    }
}
