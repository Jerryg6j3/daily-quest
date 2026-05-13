package com.example.dailyquest.widget

import com.example.dailyquest.data.LongTermGoal
import com.example.dailyquest.data.ShortTodo

sealed class WidgetItem {
    data class Header(val title: String) : WidgetItem()
    data class Short(val todo: ShortTodo, val done: Boolean) : WidgetItem()
    data class Long(val goal: LongTermGoal, val done: Boolean) : WidgetItem()

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_SHORT  = 1
        const val TYPE_LONG   = 2
    }
}
