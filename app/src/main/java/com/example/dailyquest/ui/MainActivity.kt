package com.example.dailyquest.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dailyquest.R
import com.example.dailyquest.data.LongTermGoal
import com.example.dailyquest.databinding.ActivityMainBinding
import com.example.dailyquest.utils.DateUtils
import com.example.dailyquest.viewmodel.MainViewModel
import com.example.dailyquest.widget.DailyQuestWidget
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var shortAdapter: ShortTodoAdapter
    private lateinit var longAdapter: LongGoalAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclers()
        setupObservers()
        setupButtons()
        AlarmScheduler.scheduleDailyReset(this)

        // Opened from widget to complete a long-term goal
        handleWidgetIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent) {
        val goalId = intent.getIntExtra("complete_goal_id", -1)
        if (goalId == -1) return
        lifecycleScope.launch {
            val repo = com.example.dailyquest.repository.AppRepository(
                com.example.dailyquest.data.AppDatabase.getDatabase(this@MainActivity).dao()
            )
            val goal = repo.getGoalById(goalId) ?: return@launch
            if (goal.completedDate != DateUtils.today()) showCompleteGoalDialog(goal)
        }
    }

    private fun setupRecyclers() {
        shortAdapter = ShortTodoAdapter(
            onToggle = { viewModel.toggleShortTodo(it); notifyWidget() },
            onDelete = { viewModel.deleteShortTodo(it); notifyWidget() }
        )
        longAdapter = LongGoalAdapter(
            onComplete = { showCompleteGoalDialog(it) },
            onDelete = { viewModel.archiveGoal(it); notifyWidget() }
        )
        binding.rvShortTodos.apply {
            adapter = shortAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            isNestedScrollingEnabled = false
        }
        binding.rvLongGoals.apply {
            adapter = longAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
            isNestedScrollingEnabled = false
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.shortTodos.collect { shortAdapter.submitList(it) }
        }
        lifecycleScope.launch {
            viewModel.activeGoals.collect { longAdapter.submitList(it) }
        }
    }

    private fun setupButtons() {
        binding.btnAddShort.setOnClickListener { showAddShortDialog() }
        binding.btnAddLong.setOnClickListener { showAddLongDialog() }
    }

    private fun showAddShortDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_short_todo, null)
        val et = view.findViewById<EditText>(R.id.etTitle)
        AlertDialog.Builder(this)
            .setTitle(R.string.add_short_todo)
            .setView(view)
            .setPositiveButton(R.string.add) { _, _ ->
                val t = et.text.toString().trim()
                if (t.isNotEmpty()) { viewModel.addShortTodo(t); notifyWidget() }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showAddLongDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_long_goal, null)
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etStart = view.findViewById<EditText>(R.id.etStartDate)
        val etTarget = view.findViewById<EditText>(R.id.etTargetDate)
        etStart.setText(DateUtils.today())
        AlertDialog.Builder(this)
            .setTitle(R.string.add_long_goal)
            .setView(view)
            .setPositiveButton(R.string.add) { _, _ ->
                val t = etTitle.text.toString().trim()
                val s = etStart.text.toString().trim()
                val e = etTarget.text.toString().trim()
                if (t.isNotEmpty() && s.isNotEmpty() && e.isNotEmpty()) {
                    viewModel.addGoal(t, s, e); notifyWidget()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showCompleteGoalDialog(goal: LongTermGoal) {
        val view = layoutInflater.inflate(R.layout.dialog_complete_goal, null)
        val etNote = view.findViewById<EditText>(R.id.etProgressNote)
        val day = DateUtils.dayNumber(goal.startDate)
        val total = DateUtils.totalDays(goal.startDate, goal.targetDate)
        AlertDialog.Builder(this)
            .setTitle("今天做了什麼？（第 $day 天 / 共 $total 天）")
            .setMessage(goal.title)
            .setView(view)
            .setPositiveButton(R.string.done) { _, _ ->
                val note = etNote.text.toString().trim()
                if (note.isNotEmpty()) { viewModel.completeGoalToday(goal, note); notifyWidget() }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun notifyWidget() {
        val mgr = AppWidgetManager.getInstance(this)
        val ids = mgr.getAppWidgetIds(ComponentName(this, DailyQuestWidget::class.java))
        if (ids.isNotEmpty()) {
            val intent = Intent(this, DailyQuestWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            sendBroadcast(intent)
        }
    }
}
