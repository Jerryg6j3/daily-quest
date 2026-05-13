package com.example.dailyquest.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailyquest.data.AppDatabase
import com.example.dailyquest.data.LongTermGoal
import com.example.dailyquest.data.ShortTodo
import com.example.dailyquest.repository.AppRepository
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AppRepository(AppDatabase.getDatabase(app).dao())

    val shortTodos = repo.shortTodos
    val activeGoals = repo.activeGoals

    fun addShortTodo(title: String) = viewModelScope.launch { repo.addShortTodo(title) }
    fun toggleShortTodo(todo: ShortTodo) = viewModelScope.launch { repo.toggleShortTodo(todo) }
    fun deleteShortTodo(todo: ShortTodo) = viewModelScope.launch { repo.deleteShortTodo(todo) }

    fun addGoal(title: String, startDate: String, targetDate: String) =
        viewModelScope.launch { repo.addGoal(title, startDate, targetDate) }

    fun completeGoalToday(goal: LongTermGoal, note: String) =
        viewModelScope.launch { repo.completeGoalToday(goal, note) }

    fun archiveGoal(goal: LongTermGoal) = viewModelScope.launch { repo.archiveGoal(goal) }
}
