package com.upnext.app.widgets

import android.content.Context
import android.widget.RemoteViews
import com.upnext.app.R

/**
 * 4x2 matte dark wide card with Due Soon title, lime open count pill, and up to 3 open tasks.
 */
class DueSoonWidget : BaseUpNextWidget() {

    override val requestCode: Int = 105

    private val taskRows = listOf(
        TaskRowIds(R.id.row_task_1, R.id.tv_task_1_title, R.id.tv_task_1_due),
        TaskRowIds(R.id.row_task_2, R.id.tv_task_2_title, R.id.tv_task_2_due),
        TaskRowIds(R.id.row_task_3, R.id.tv_task_3_title, R.id.tv_task_3_due),
    )

    internal override fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_due_soon)
        val today = snapshot.now.toLocalDate()
        val openCount = snapshot.openTasks.size
        val pillText = if (openCount == 0) "0 open" else "$openCount open"

        views.setTextViewText(R.id.tv_count_pill, pillText)
        WidgetHelper.bindTaskRows(
            views = views,
            tasks = snapshot.openTasks.take(3),
            today = today,
            emptyViewId = R.id.tv_empty_tasks,
            rows = taskRows,
        )

        views.setOnClickPendingIntent(
            R.id.widget_root,
            WidgetHelper.launchAppPendingIntent(context, requestCode),
        )
        return views
    }
}
