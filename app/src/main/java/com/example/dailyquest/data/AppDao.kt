package com.example.dailyquest.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // ── Short todos ──────────────────────────────────────────────────────────

    @Query("SELECT * FROM short_todos ORDER BY id ASC")
    fun getAllShortTodos(): Flow<List<ShortTodo>>

    @Query("SELECT * FROM short_todos ORDER BY id ASC")
    fun getAllShortTodosSync(): List<ShortTodo>

    @Query("SELECT * FROM short_todos WHERE id = :id")
    suspend fun getShortTodoById(id: Int): ShortTodo?

    @Insert
    suspend fun insertShortTodo(todo: ShortTodo)

    @Update
    suspend fun updateShortTodo(todo: ShortTodo)

    @Delete
    suspend fun deleteShortTodo(todo: ShortTodo)

    @Query("UPDATE short_todos SET completedDate = NULL")
    suspend fun resetAllShortTodos()

    // ── Long-term goals ──────────────────────────────────────────────────────

    @Query("SELECT * FROM long_term_goals WHERE isActive = 1 ORDER BY id ASC")
    fun getActiveGoals(): Flow<List<LongTermGoal>>

    @Query("SELECT * FROM long_term_goals WHERE isActive = 1 ORDER BY id ASC")
    fun getActiveGoalsSync(): List<LongTermGoal>

    @Query("SELECT * FROM long_term_goals WHERE id = :id")
    suspend fun getGoalById(id: Int): LongTermGoal?

    @Insert
    suspend fun insertGoal(goal: LongTermGoal)

    @Update
    suspend fun updateGoal(goal: LongTermGoal)

    @Query("UPDATE long_term_goals SET completedDate = NULL WHERE isActive = 1")
    suspend fun resetAllGoals()

    // ── Daily progress ───────────────────────────────────────────────────────

    @Insert
    suspend fun insertProgress(progress: DailyProgress)

    @Query("SELECT * FROM daily_progress WHERE goalId = :goalId ORDER BY date ASC")
    fun getProgressForGoal(goalId: Int): Flow<List<DailyProgress>>
}
