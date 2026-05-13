package com.example.dailyquest.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.dailyquest.R
import com.example.dailyquest.data.AppDatabase
import com.example.dailyquest.repository.AppRepository
import com.example.dailyquest.utils.DateUtils

class WidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        WidgetFactory(applicationContext, intent)
}

class WidgetFactory(
    private val ctx: Context,
    intent: Intent
) : RemoteViewsService.RemoteViewsFactory {

    private val widgetId = intent.getIntExtra(
        AppWidgetManager.EXTRA_APPWIDGET_ID,
        AppWidgetManager.INVALID_APPWIDGET_ID
    )
    private val repo = AppRepository(AppDatabase.getDatabase(ctx).dao())
    private var items: List<WidgetItem> = emptyList()

    override fun onCreate() {}
    override fun onDestroy() {}

    override fun onDataSetChanged() {
        val today = DateUtils.today()
        val list = mutableListOf<WidgetItem>()

        list += WidgetItem.Header("短期任務")
        repo.getAllShortTodosSync().forEach { todo ->
            list += WidgetItem.Short(todo, todo.completedDate == today)
        }

        list += WidgetItem.Header("長期目標")
        repo.getActiveGoalsSync().forEach { goal ->
            list += WidgetItem.Long(goal, goal.completedDate == today)
        }

        items = list
    }

    override fun getCount() = items.size

    override fun getViewAt(position: Int): RemoteViews {
        return when (val item = items[position]) {

            is WidgetItem.Header -> RemoteViews(ctx.packageName, R.layout.widget_header_item).apply {
                setTextViewText(R.id.tvHeader, item.title)
            }

            is WidgetItem.Short -> RemoteViews(ctx.packageName, R.layout.widget_list_item).apply {
                setTextViewText(R.id.tvTitle, item.todo.title)
                setTextViewText(R.id.tvSub, "")
                styleTitle(this, item.done)
                setOnClickFillInIntent(R.id.rootItem, Intent().apply {
                    putExtra("type", "short")
                    putExtra("id", item.todo.id)
                })
            }

            is WidgetItem.Long -> RemoteViews(ctx.packageName, R.layout.widget_list_item).apply {
                setTextViewText(R.id.tvTitle, item.goal.title)
                val day = DateUtils.dayNumber(item.goal.startDate)
                val total = DateUtils.totalDays(item.goal.startDate, item.goal.targetDate)
                setTextViewText(R.id.tvSub, "第 $day 天 / 共 $total 天")
                styleTitle(this, item.done)
                setOnClickFillInIntent(R.id.rootItem, Intent().apply {
                    putExtra("type", "long")
                    putExtra("id", item.goal.id)
                })
            }
        }
    }

    private fun styleTitle(rv: RemoteViews, done: Boolean) {
        val flags = if (done) Paint.STRIKE_THRU_TEXT_FLAG or Paint.ANTI_ALIAS_FLAG else Paint.ANTI_ALIAS_FLAG
        rv.setInt(R.id.tvTitle, "setPaintFlags", flags)
        rv.setTextColor(
            R.id.tvTitle,
            if (done) ctx.getColor(R.color.text_done) else ctx.getColor(R.color.text_primary)
        )
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount() = 2   // Header layout + Item layout (Short & Long share one layout)
    override fun getItemId(position: Int) = position.toLong()
    override fun hasStableIds() = false
}
