package com.upnext.app.widgets

import android.content.Context
import android.widget.RemoteViews
import com.upnext.app.R
import com.upnext.app.ui.dayName

/**
 * 4x4 full daily hub: top lime Up Next banner, middle Today's Classes, bottom Priority Tasks.
 */
class StudyDashboardWidget : BaseUpNextWidget() {

    override val requestCode: Int = 106

    private val classRows = listOf(
        ClassRowIds(R.id.row_class_1, R.id.tv_class_1_name, R.id.tv_class_1_time),
        ClassRowIds(R.id.row_class_2, R.id.tv_class_2_name, R.id.tv_class_2_time),
        ClassRowIds(R.id.row_class_3, R.id.tv_class_3_name, R.id.tv_class_3_time),
    )

    private val taskRows = listOf(
        TaskRowIds(R.id.row_task_1, R.id.tv_task_1_title, R.id.tv_task_1_due),
        TaskRowIds(R.id.row_task_2, R.id.tv_task_2_title, R.id.tv_task_2_due),
        TaskRowIds(R.id.row_task_3, R.id.tv_task_3_title, R.id.tv_task_3_due),
    )

    internal override fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_study_dashboard)
        val today = snapshot.now.toLocalDate()
        val display = WidgetHelper.formatUpNext(snapshot.todayState, snapshot.now)
        val classes = WidgetHelper.selectTodayClasses(snapshot, limit = 3)
        val openCount = snapshot.openTasks.size

        // Top lime banner
        views.setTextViewText(R.id.tv_badge, display.badge)
        views.setTextViewText(R.id.tv_subject, display.subject)
        views.setTextViewText(R.id.tv_meta, display.meta)
        views.setTextViewText(R.id.tv_countdown, display.countdown)

        // Middle: Today's Classes
        views.setTextViewText(
            R.id.tv_classes_meta,
            dayName(snapshot.now.dayOfWeek.value, short = false),
        )
        WidgetHelper.bindClassRows(
            views = views,
            classes = classes,
            emptyViewId = R.id.tv_empty_classes,
            rows = classRows,
        )

        // Bottom: Priority Tasks
        views.setTextViewText(R.id.tv_tasks_badge, "$openCount open")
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
