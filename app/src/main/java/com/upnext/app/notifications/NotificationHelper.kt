package com.upnext.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.upnext.app.MainActivity
import com.upnext.app.R
import com.upnext.app.data.TaskEntry
import com.upnext.app.domain.TodayState
import com.upnext.app.ui.dueLabel
import com.upnext.app.ui.formatDuration
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.isOverdue
import com.upnext.app.ui.relativeDay
import java.time.LocalDate

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val tag: String,
    val isUrgent: Boolean = false,
    val subjectId: Long? = null,
    val taskId: Long? = null,
)

object NotificationHelper {

    private const val CHANNEL_ID = "sked_tracker_reminders"
    private const val CHANNEL_NAME = "Class & Task Reminders"

    /** Builds real-time in-app notifications from the user's live classes and tasks. */
    fun buildAlerts(todayState: TodayState, tasks: List<TaskEntry>, today: LocalDate): List<AppNotification> {
        val list = mutableListOf<AppNotification>()

        todayState.current?.let { current ->
            list += AppNotification(
                id = "now_${current.session.id}",
                title = "${current.subjectName} is in progress",
                body = listOf(current.room, "Ends at ${formatTime(current.session.endMinute)}")
                    .filter { it.isNotBlank() }
                    .joinToString(" · "),
                tag = "Now",
                isUrgent = true,
                subjectId = current.session.subjectId,
            )
        }

        todayState.next?.let { next ->
            val nextDate = todayState.nextDate ?: today
            val whenText = if (nextDate == today && todayState.minutesUntilNext != null) {
                "Starts in ${formatDuration(todayState.minutesUntilNext)}"
            } else {
                "${relativeDay(nextDate, today)} at ${formatTime(next.session.startMinute)}"
            }
            list += AppNotification(
                id = "next_${next.session.id}",
                title = "Up next: ${next.subjectName}",
                body = listOf(whenText, next.room).filter { it.isNotBlank() }.joinToString(" · "),
                tag = "Class",
                isUrgent = nextDate == today && (todayState.minutesUntilNext ?: 999L) <= 30L,
                subjectId = next.session.subjectId,
            )
        }

        val openTasks = tasks.filter { !it.task.isDone }
        openTasks.filter { isOverdue(it.task.dueEpochDay, today) }.forEach { entry ->
            list += AppNotification(
                id = "overdue_${entry.task.id}",
                title = entry.task.title,
                body = listOf(entry.subjectName, dueLabel(entry.task.dueEpochDay, today))
                    .filterNotNull()
                    .joinToString(" · "),
                tag = "Overdue",
                isUrgent = true,
                taskId = entry.task.id,
            )
        }

        val todayEpoch = today.toEpochDay()
        openTasks.filter { it.task.dueEpochDay == todayEpoch || it.task.dueEpochDay == todayEpoch + 1 }.forEach { entry ->
            val isToday = entry.task.dueEpochDay == todayEpoch
            list += AppNotification(
                id = "due_${entry.task.id}",
                title = entry.task.title,
                body = listOf(entry.subjectName, if (isToday) "Due today" else "Due tomorrow")
                    .filterNotNull()
                    .joinToString(" · "),
                tag = if (isToday) "Today" else "Tomorrow",
                isUrgent = isToday,
                taskId = entry.task.id,
            )
        }

        return list
    }

    fun hasSystemPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Alerts for upcoming classes and task deadlines."
            }
            manager.createNotificationChannel(channel)
        }
    }

    /** Sends a real Android status-bar notification using the latest class/task alert. */
    fun sendReminderNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = 1001,
    ): Boolean {
        if (!hasSystemPermission(context)) return false
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, notification)
        return true
    }
}
