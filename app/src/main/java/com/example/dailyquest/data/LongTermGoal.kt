package com.example.dailyquest.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "long_term_goals")
data class LongTermGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val startDate: String,       // YYYY-MM-DD
    val targetDate: String,      // YYYY-MM-DD
    val isActive: Boolean = true,
    val completedDate: String? = null  // YYYY-MM-DD; null = not done today
)
