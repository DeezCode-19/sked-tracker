package com.upnext.app.widgets

import android.content.Context
import android.widget.RemoteViews
import com.upnext.app.R

/**
 * 2x1 compact electric lime pill showing UP NEXT, countdown, and subject name.
 */
class CompactUpNextWidget : BaseUpNextWidget() {

    override val requestCode: Int = 101

    internal override fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_compact_up_next)
        val display = WidgetHelper.formatUpNext(snapshot.todayState, snapshot.now)

        views.setTextViewText(R.id.tv_badge, display.badge)
        views.setTextViewText(R.id.tv_countdown, display.countdown)
        views.setTextViewText(R.id.tv_subject, display.subject)
        views.setOnClickPendingIntent(
            R.id.widget_root,
            WidgetHelper.launchAppPendingIntent(context, requestCode),
        )
        return views
    }
}
