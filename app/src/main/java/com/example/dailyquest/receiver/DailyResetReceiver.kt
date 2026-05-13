package com.example.dailyquest.receiver

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.dailyquest.data.AppDatabase
import com.example.dailyquest.repository.AppRepository
import com.example.dailyquest.widget.DailyQuestWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyResetReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val result = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                AppRepository(AppDatabase.getDatabase(context).dao()).resetDaily()
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, DailyQuestWidget::class.java))
                ids.forEach { DailyQuestWidget.updateWidget(context, mgr, it) }
            } finally {
                result.finish()
            }
        }
    }
}
