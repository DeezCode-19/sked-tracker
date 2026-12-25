package com.upnext.app.widgets

import android.content.Context
import android.widget.RemoteViews
import com.upnext.app.R
import com.upnext.app.ui.dayName

/**
 * 4x2 split wide card: left lime Up Next panel, right matte dark list of up to 3 classes today.
 */
class TodayTimelineWidget : BaseUpNextWidget() {

    override val requestCode: Int = 104

    private val classRows = listOf(
        ClassRowIds(R.id.row_class_1, R.id.tv_class_1_name, R.id.tv_class_1_time),
        ClassRowIds(R.id.row_class_2, R.id.tv_class_2_name, R.id.tv_class_2_time),
        ClassRowIds(R.id.row_class_3, R.id.tv_class_3_name, R.id.tv_class_3_time),
    )

    internal override fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_today_timeline)
        val display = WidgetHelper.formatUpNext(snapshot.todayState, snapshot.now)
        val badgeTitle = if (display.badge == "NOW") "Now" else "Up Next"
        val classes = WidgetHelper.selectTodayClasses(snapshot, limit = 3)

        views.setTextViewText(R.id.tv_badge, badgeTitle)
        views.setTextViewText(R.id.tv_countdown, display.countdown)
        views.setTextViewText(R.id.tv_subject, display.subject)
        views.setTextViewText(R.id.tv_meta, display.shortMeta)

        views.setTextViewText(
            R.id.tv_day_label,
            dayName(snapshot.now.dayOfWeek.value, short = true),
        )
        WidgetHelper.bindClassRows(
            views = views,
            classes = classes,
            emptyViewId = R.id.tv_empty_classes,
            rows = classRows,
        )

        views.setOnClickPendingIntent(
            R.id.widget_root,
            WidgetHelper.launchAppPendingIntent(context, requestCode),
        )
        return views
    }
}
