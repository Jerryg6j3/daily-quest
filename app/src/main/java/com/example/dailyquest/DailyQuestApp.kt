package com.example.dailyquest

import android.app.Application
import com.example.dailyquest.data.AppDatabase

class DailyQuestApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
