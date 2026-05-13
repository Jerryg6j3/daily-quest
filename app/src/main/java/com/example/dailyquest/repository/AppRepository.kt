package com.example.dailyquest.repository

import com.example.dailyquest.data.*
import com.example.dailyquest.utils.DateUtils
import kotlinx.coroutines.flow.Flow

class AppRepository(private val dao: AppDao) {

    val shortTodos: Flow<List<ShortTodo>> = dao.getAllShortTodos()
    val activeGoals: Flow<List<LongTermGoal>> = dao.getActiveGoals()

    suspend fun addShortTodo(title: String) =
        dao.insertShortTodo(ShortTodo(title = title))

    suspend fun toggleShortTodo(todo: ShortTodo) {
        val today = DateUtils.today()
        val updated = if (todo.completedDate == today) {
            todo.copy(completedDate = null)
        } else {
            todo.copy(completedDate = today)
        }
        dao.updateShortTodo(updated)
    }

    suspend fun deleteShortTodo(todo: ShortTodo) = dao.deleteShortTodo(todo)

    suspend fun addGoal(title: String, startDate: String, targetDate: String) =
        dao.insertGoal(LongTermGoal(title = title, startDate = startDate, targetDate = targetDate))

    suspend fun completeGoalToday(goal: LongTermGoal, progressNote: String) {
        val today = DateUtils.today()
        dao.updateGoal(goal.copy(completedDate = today))
        val dayNum = DateUtils.dayNumber(goal.startDate)
        dao.insertProgress(
            DailyProgress(goalId = goal.id, date = today, progressNote = progressNote, dayNumber = dayNum)
        )
    }

    suspend fun archiveGoal(goal: LongTermGoal) =
        dao.updateGoal(goal.copy(isActive = false))

    suspend fun resetDaily() {
        dao.resetAllShortTodos()
        dao.resetAllGoals()
    }

    suspend fun getShortTodoById(id: Int) = dao.getShortTodoById(id)
    suspend fun getGoalById(id: Int) = dao.getGoalById(id)

    fun getAllShortTodosSync() = dao.getAllShortTodosSync()
    fun getActiveGoalsSync() = dao.getActiveGoalsSync()
}
