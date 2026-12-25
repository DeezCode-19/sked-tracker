package com.upnext.app.widgets

import android.content.Context
import android.widget.RemoteViews
import com.upnext.app.R

/**
 * 2x2 electric lime square hero tile with Up Next badge, bold countdown, subject, and time/room.
 */
class UpNextSquareWidget : BaseUpNextWidget() {

    override val requestCode: Int = 102

    internal override fun buildViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_up_next_square)
        val display = WidgetHelper.formatUpNext(snapshot.todayState, snapshot.now)
        val badgeTitle = if (display.badge == "NOW") "In Class Now" else "Up Next"

        views.setTextViewText(R.id.tv_badge, badgeTitle)
        views.setTextViewText(R.id.tv_countdown, display.countdown)
        views.setTextViewText(R.id.tv_subject, display.subject)
        views.setTextViewText(R.id.tv_meta, display.meta)
        views.setOnClickPendingIntent(
            R.id.widget_root,
            WidgetHelper.launchAppPendingIntent(context, requestCode),
        )
        return views
    }
}
