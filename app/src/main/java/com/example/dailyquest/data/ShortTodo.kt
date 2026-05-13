package com.example.dailyquest.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "short_todos")
data class ShortTodo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val completedDate: String? = null  // YYYY-MM-DD; null = not done today
)
