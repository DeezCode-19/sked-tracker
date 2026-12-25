package com.upnext.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.upnext.app.data.AppDatabase
import com.upnext.app.data.UserPrefs
import com.upnext.app.domain.ReminderMath
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.isOverdue
import com.upnext.app.widgets.WidgetHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Schedules local Android alarms for:
 * 1) Upcoming class reminders (e.g., 10 min before class, showing subject & room)
 * 2) Daily summary of tasks due today / overdue (e.g., 8:00 AM)
 *
 * No server or backend needed. Each alarm automatically chains the next one when it fires.
 */
object ReminderScheduler {

    const val ACTION_CLASS_REMINDER = "com.upnext.app.ACTION_CLASS_REMINDER"
    const val ACTION_DAILY_SUMMARY = "com.upnext.app.ACTION_DAILY_SUMMARY"

    const val EXTRA_SUBJECT_NAME = "subject_name"
    const val EXTRA_ROOM = "room"
    const val EXTRA_START_MINUTE = "start_minute"
    const val EXTRA_MINUTES_BEFORE = "minutes_before"

    private const val REQ_CLASS = 2001
    private const val REQ_DAILY = 2002

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun syncAsync(context: Context) {
        val appContext = context.applicationContext
        scope.launch {
            syncNow(appContext)
        }
    }

    suspend fun syncNow(context: Context) {
        val appContext = context.applicationContext
        val profile = UserPrefs(appContext).profile.value
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (!profile.notificationsEnabled) {
            cancelAll(appContext, alarmManager)
            return
        }

        val now = LocalDateTime.now()
        val zone = ZoneId.systemDefault()

        // 1. Schedule next class reminder
        val schedule = AppDatabase.get(appContext).dao().schedule().first()
        val nextClass = ReminderMath.nextClassReminder(schedule, now, profile.classReminderMinutes)
        if (nextClass != null) {
            val intent = Intent(appContext, ReminderReceiver::class.java).apply {
                action = ACTION_CLASS_REMINDER
                putExtra(EXTRA_SUBJECT_NAME, nextClass.entry.subjectName)
                putExtra(EXTRA_ROOM, nextClass.entry.room)
                putExtra(EXTRA_START_MINUTE, nextClass.entry.session.startMinute)
                putExtra(EXTRA_MINUTES_BEFORE, profile.classReminderMinutes)
            }
            val pi = PendingIntent.getBroadcast(
                appContext,
                REQ_CLASS,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val triggerMillis = nextClass.triggerAt.atZone(zone).toInstant().toEpochMilli()
            scheduleAlarm(alarmManager, triggerMillis, pi)
        } else {
            cancelPending(appContext, alarmManager, REQ_CLASS, ACTION_CLASS_REMINDER)
        }

        // 2. Schedule next daily task summary
        val nextSummary = ReminderMath.nextDailySummary(now, profile.dailySummaryHour)
        if (nextSummary != null) {
            val intent = Intent(appContext, ReminderReceiver::class.java).apply {
                action = ACTION_DAILY_SUMMARY
            }
            val pi = PendingIntent.getBroadcast(
                appContext,
                REQ_DAILY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val triggerMillis = nextSummary.atZone(zone).toInstant().toEpochMilli()
            scheduleAlarm(alarmManager, triggerMillis, pi)
        } else {
            cancelPending(appContext, alarmManager, REQ_DAILY, ACTION_DAILY_SUMMARY)
        }
    }

    private fun scheduleAlarm(alarmManager: AlarmManager, triggerMillis: Long, pi: PendingIntent) {
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }

    private fun cancelAll(context: Context, alarmManager: AlarmManager) {
        cancelPending(context, alarmManager, REQ_CLASS, ACTION_CLASS_REMINDER)
        cancelPending(context, alarmManager, REQ_DAILY, ACTION_DAILY_SUMMARY)
    }

    private fun cancelPending(context: Context, alarmManager: AlarmManager, reqCode: Int, action: String) {
        val intent = Intent(context, ReminderReceiver::class.java).apply { this.action = action }
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }
}

/** Fires the local notification when a class or daily summary alarm triggers, then schedules the next one. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val action = intent.action

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val profile = UserPrefs(appContext).profile.value
                if (!profile.notificationsEnabled) return@launch

                when (action) {
                    ReminderScheduler.ACTION_CLASS_REMINDER -> {
                        val subject = intent.getStringExtra(ReminderScheduler.EXTRA_SUBJECT_NAME).orEmpty()
                        val room = intent.getStringExtra(ReminderScheduler.EXTRA_ROOM).orEmpty()
                        val startMinute = intent.getIntExtra(ReminderScheduler.EXTRA_START_MINUTE, -1)
                        val minsBefore = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTES_BEFORE, profile.classReminderMinutes)

                        if (subject.isNotBlank()) {
                            val title = "$subject in $minsBefore min"
                            val bodyParts = mutableListOf<String>()
                            if (startMinute >= 0) bodyParts += "Starts at ${formatTime(startMinute)}"
                            if (room.isNotBlank()) bodyParts += room
                            val body = bodyParts.joinToString(" · ").ifEmpty { "Time to head to class." }
                            NotificationHelper.sendReminderNotification(
                                context = appContext,
                                title = title,
                                body = body,
                                notificationId = 2001,
                            )
                        }
                        WidgetHelper.refreshAll(appContext)
                    }

                    ReminderScheduler.ACTION_DAILY_SUMMARY -> {
                        val today = LocalDate.now()
                        val todayEpoch = today.toEpochDay()
                        val openTasks = AppDatabase.get(appContext).dao().tasks().first().filter { !it.task.isDone }
                        val overdue = openTasks.filter { isOverdue(it.task.dueEpochDay, today) }
                        val dueToday = openTasks.filter { it.task.dueEpochDay == todayEpoch }
                        val relevant = overdue + dueToday

                        if (relevant.isNotEmpty()) {
                            val title = when {
                                overdue.isNotEmpty() && dueToday.isNotEmpty() ->
                                    "${overdue.size} overdue · ${dueToday.size} due today"
                                overdue.isNotEmpty() ->
                                    "${overdue.size} overdue ${if (overdue.size == 1) "task" else "tasks"}"
                                else ->
                                    "${dueToday.size} ${if (dueToday.size == 1) "task" else "tasks"} due today"
                            }
                            val previewTitles = relevant.take(3).joinToString(", ") { it.task.title }
                            val body = if (relevant.size > 3) "$previewTitles, and ${relevant.size - 3} more" else previewTitles
                            NotificationHelper.sendReminderNotification(
                                context = appContext,
                                title = title,
                                body = body,
                                notificationId = 2002,
                            )
                        }
                        WidgetHelper.refreshAll(appContext)
                    }
                }

                // Chain the next upcoming class and tomorrow's daily summary
                ReminderScheduler.syncNow(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/** Restores scheduled reminders automatically after phone restart or app update. */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    ReminderScheduler.syncNow(appContext)
                    WidgetHelper.refreshAll(appContext)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
