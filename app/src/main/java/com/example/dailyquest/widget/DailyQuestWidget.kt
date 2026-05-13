package com.example.dailyquest.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.dailyquest.R
import com.example.dailyquest.receiver.WidgetClickReceiver
import com.example.dailyquest.ui.MainActivity

class DailyQuestWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, mgr, it) }
    }

    companion object {
        fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            // Remote adapter for the ListView
            val serviceIntent = Intent(context, WidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                // unique data URI so PendingIntent cache doesn't collapse
                data = android.net.Uri.parse("widget://$widgetId")
            }
            views.setRemoteAdapter(R.id.lvTodos, serviceIntent)
            views.setEmptyView(R.id.lvTodos, R.id.tvEmpty)

            // Title opens the app
            val appIntent = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tvWidgetTitle, appIntent)

            // Template for item clicks
            val clickTemplate = PendingIntent.getBroadcast(
                context, widgetId,
                Intent(context, WidgetClickReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            views.setPendingIntentTemplate(R.id.lvTodos, clickTemplate)

            mgr.updateAppWidget(widgetId, views)
            mgr.notifyAppWidgetViewDataChanged(widgetId, R.id.lvTodos)
        }
    }
}
