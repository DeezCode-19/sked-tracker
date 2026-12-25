package com.upnext.app.widgets

import android.content.Context
import android.widget.RemoteViews
import com.upnext.app.R

/**
 * 2x2 matte dark square card with lime Tasks pill, open count, done summary, and top task.
 */
class TaskCounterWidget : BaseUpNextWidget() {

    override val requestCode: Int = 103

    internal override fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_task_counter)
        val today = snapshot.now.toLocalDate()
        val openCount = snapshot.openTasks.size
        val topTask = snapshot.openTasks.firstOrNull()

        views.setTextViewText(R.id.tv_open_count, openCount.toString())
        views.setTextViewText(R.id.tv_open_label, if (openCount == 1) "open task" else "open")
        views.setTextViewText(R.id.tv_done_summary, "${snapshot.doneCount} done")

        if (topTask != null) {
            views.setTextViewText(R.id.tv_next_task, topTask.task.title)
            views.setTextViewText(R.id.tv_next_due, WidgetHelper.formatTaskDue(topTask, today))
            views.setTextColor(
                R.id.tv_next_due,
                if (WidgetHelper.isTaskUrgent(topTask, today)) {
                    WidgetHelper.COLOR_LIME
                } else {
                    WidgetHelper.COLOR_MUTED
                },
            )
        } else {
            views.setTextViewText(R.id.tv_next_task, "All caught up")
            views.setTextViewText(R.id.tv_next_due, "Tap to add a task")
            views.setTextColor(R.id.tv_next_due, WidgetHelper.COLOR_MUTED)
        }

        views.setOnClickPendingIntent(
            R.id.widget_root,
            WidgetHelper.launchAppPendingIntent(context, requestCode),
        )
        return views
    }
}
