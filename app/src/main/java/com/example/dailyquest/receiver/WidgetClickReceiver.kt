package com.example.dailyquest.receiver

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.dailyquest.data.AppDatabase
import com.example.dailyquest.repository.AppRepository
import com.example.dailyquest.ui.MainActivity
import com.example.dailyquest.widget.DailyQuestWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WidgetClickReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra("type") ?: return
        val id   = intent.getIntExtra("id", -1)
        if (id == -1) return

        when (type) {
            "short" -> {
                val result = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val repo = AppRepository(AppDatabase.getDatabase(context).dao())
                        val todo = repo.getShortTodoById(id) ?: return@launch
                        repo.toggleShortTodo(todo)
                        refreshWidget(context)
                    } finally {
                        result.finish()
                    }
                }
            }
            "long" -> {
                // Long-term goals need a note — open the app
                context.startActivity(
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        putExtra("complete_goal_id", id)
                    }
                )
            }
        }
    }

    private fun refreshWidget(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, DailyQuestWidget::class.java))
        ids.forEach { DailyQuestWidget.updateWidget(context, mgr, it) }
    }
}
