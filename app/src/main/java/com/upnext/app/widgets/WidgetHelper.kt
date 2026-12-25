package com.upnext.app.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.upnext.app.MainActivity
import com.upnext.app.data.AppDatabase
import com.upnext.app.data.ScheduleEntry
import com.upnext.app.data.TaskEntry
import com.upnext.app.domain.TodayState
import com.upnext.app.domain.UpNext
import com.upnext.app.ui.dueLabel
import com.upnext.app.ui.formatDuration
import com.upnext.app.ui.formatTime
import com.upnext.app.ui.relativeDay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

internal data class WidgetSnapshot(
    val now: LocalDateTime,
    val todayState: TodayState,
    val openTasks: List<TaskEntry>,
    val doneCount: Int,
)

internal data class UpNextDisplay(
    val badge: String,
    val countdown: String,
    val subject: String,
    val meta: String,
    val shortMeta: String,
)

internal data class ClassRowIds(
    val containerId: Int,
    val nameId: Int,
    val timeId: Int,
)

internal data class TaskRowIds(
    val containerId: Int,
    val titleId: Int,
    val dueId: Int,
)

object WidgetHelper {

    internal const val COLOR_LIME: Int = 0xFFDCF473.toInt()
    internal const val COLOR_MUTED: Int = 0xFF9A9AA2.toInt()

    private val allWidgetClasses: List<Class<out AppWidgetProvider>> = listOf(
        CompactUpNextWidget::class.java,
        UpNextSquareWidget::class.java,
        TaskCounterWidget::class.java,
        TodayTimelineWidget::class.java,
        DueSoonWidget::class.java,
        StudyDashboardWidget::class.java,
    )

    internal suspend fun loadSnapshot(context: Context): WidgetSnapshot {
        val dao = AppDatabase.get(context).dao()
        val schedule = dao.schedule().first()
        val tasks = dao.tasks().first()
        val now = LocalDateTime.now()
        val todayState = UpNext.compute(schedule, now)
        val openTasks = tasks.filter { !it.task.isDone }
        val doneCount = tasks.count { it.task.isDone }
        return WidgetSnapshot(
            now = now,
            todayState = todayState,
            openTasks = openTasks,
            doneCount = doneCount,
        )
    }

    internal fun launchAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    internal fun formatUpNext(state: TodayState, now: LocalDateTime): UpNextDisplay {
        val today = now.toLocalDate()
        val nowMinute = now.hour * 60 + now.minute

        state.current?.let { current ->
            val minsLeft = (current.session.endMinute - nowMinute).coerceAtLeast(1).toLong()
            val timeText = formatTime(current.session.startMinute)
            val room = current.room.trim()
            val meta = if (room.isNotEmpty()) "$timeText · $room" else "Ends ${formatTime(current.session.endMinute)}"
            return UpNextDisplay(
                badge = "NOW",
                countdown = "${formatDuration(minsLeft)} left",
                subject = current.subjectName,
                meta = meta,
                shortMeta = room.ifEmpty { timeText },
            )
        }

        val next = state.next
        val nextDate = state.nextDate
        val minutesUntil = state.minutesUntilNext
        if (next != null && nextDate != null && minutesUntil != null) {
            val timeText = formatTime(next.session.startMinute)
            val room = next.room.trim()
            val isToday = nextDate == today
            val dayLabel = relativeDay(nextDate, today)
            val countdown = if (isToday) {
                "in ${formatDuration(minutesUntil.coerceAtLeast(1L))}"
            } else {
                dayLabel
            }
            val meta = when {
                isToday && room.isNotEmpty() -> "$timeText · $room"
                isToday -> timeText
                room.isNotEmpty() -> "$timeText · $room"
                else -> "$dayLabel · $timeText"
            }
            return UpNextDisplay(
                badge = "UP NEXT",
                countdown = countdown,
                subject = next.subjectName,
                meta = meta,
                shortMeta = timeText,
            )
        }

        return UpNextDisplay(
            badge = "UP NEXT",
            countdown = "All clear",
            subject = "No classes yet",
            meta = "Tap to add classes",
            shortMeta = "Tap to add",
        )
    }

    internal fun selectTodayClasses(snapshot: WidgetSnapshot, limit: Int = 3): List<ScheduleEntry> {
        val todays = snapshot.todayState.todaysClasses
        if (todays.isEmpty()) return emptyList()
        val nowMin = snapshot.now.hour * 60 + snapshot.now.minute
        val remaining = todays.filter { it.session.endMinute > nowMin }
        return (if (remaining.isNotEmpty()) remaining else todays).take(limit)
    }

    internal fun bindClassRows(
        views: RemoteViews,
        classes: List<ScheduleEntry>,
        emptyViewId: Int,
        rows: List<ClassRowIds>,
    ) {
        if (classes.isEmpty()) {
            views.setViewVisibility(emptyViewId, View.VISIBLE)
            rows.forEach { views.setViewVisibility(it.containerId, View.GONE) }
            return
        }
        views.setViewVisibility(emptyViewId, View.GONE)
        rows.forEachIndexed { index, row ->
            val entry = classes.getOrNull(index)
            if (entry != null) {
                views.setViewVisibility(row.containerId, View.VISIBLE)
                views.setTextViewText(row.nameId, entry.subjectName)
                views.setTextViewText(row.timeId, formatTime(entry.session.startMinute))
            } else {
                views.setViewVisibility(row.containerId, View.GONE)
            }
        }
    }

    internal fun formatTaskDue(entry: TaskEntry, today: LocalDate): String =
        dueLabel(entry.task.dueEpochDay, today) ?: "No due date"

    internal fun isTaskUrgent(entry: TaskEntry, today: LocalDate): Boolean {
        val due = entry.task.dueEpochDay ?: return false
        return due <= today.toEpochDay()
    }

    internal fun bindTaskRows(
        views: RemoteViews,
        tasks: List<TaskEntry>,
        today: LocalDate,
        emptyViewId: Int,
        rows: List<TaskRowIds>,
    ) {
        if (tasks.isEmpty()) {
            views.setViewVisibility(emptyViewId, View.VISIBLE)
            rows.forEach { views.setViewVisibility(it.containerId, View.GONE) }
            return
        }
        views.setViewVisibility(emptyViewId, View.GONE)
        rows.forEachIndexed { index, row ->
            val entry = tasks.getOrNull(index)
            if (entry != null) {
                views.setViewVisibility(row.containerId, View.VISIBLE)
                views.setTextViewText(row.titleId, entry.task.title)
                views.setTextViewText(row.dueId, formatTaskDue(entry, today))
                views.setTextColor(
                    row.dueId,
                    if (isTaskUrgent(entry, today)) COLOR_LIME else COLOR_MUTED,
                )
            } else {
                views.setViewVisibility(row.containerId, View.GONE)
            }
        }
    }

    /** Triggers a refresh for all placed UpNext home screen widgets. */
    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        for (widgetClass in allWidgetClasses) {
            val ids = manager.getAppWidgetIds(ComponentName(context, widgetClass))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, widgetClass).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}

abstract class BaseUpNextWidget : AppWidgetProvider() {

    protected abstract val requestCode: Int

    internal abstract fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val snapshot = try {
                    WidgetHelper.loadSnapshot(context)
                } catch (_: Throwable) {
                    WidgetSnapshot(
                        now = LocalDateTime.now(),
                        todayState = TodayState(),
                        openTasks = emptyList(),
                        doneCount = 0,
                    )
                }
                for (widgetId in appWidgetIds) {
                    val views = buildViews(context, snapshot)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult?.finish()
            }
        }
    }
}
