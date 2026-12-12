package com.nileshgadgi.sparkstep.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class TaskRepository(
    context: Context,
    databaseName: String = "sparkstep_tasks.db",
    prefsName: String = PREFS_NAME
) {

    private val appContext = context.applicationContext
    private val dbHelper = TaskDatabaseHelper(appContext, databaseName)
    private val prefs = appContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    private val dbDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + dbDispatcher)

    private val _tasks = MutableStateFlow<List<TodoTask>>(emptyList())
    val tasks: StateFlow<List<TodoTask>> = _tasks.asStateFlow()

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromName(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    init {
        scope.launch {
            seedInitialTasksIfNeeded()
            refreshTasks()
        }
    }

    private fun seedInitialTasksIfNeeded() {
        if (prefs.getBoolean(KEY_SEEDED, false)) return
        val existing = dbHelper.getAllTasks()
        if (existing.isEmpty()) {
            val now = System.currentTimeMillis()
            val todayUtc = localDayAsUtcMidnight(0)
            val tomorrowUtc = localDayAsUtcMidnight(1)
            val samples = listOf(
                TodoTask(
                    title = "Review monthly budget & subscriptions",
                    notes = "Cancel any unused trials before renewal.",
                    energy = EnergyLevel.HIGH,
                    duration = DurationEstimate.TWENTY_FIVE_MIN,
                    category = TaskCategory.PERSONAL,
                    dueDateMillis = tomorrowUtc,
                    starterStep = "Open your bank app and check only the top 3 charges",
                    createdAtMillis = now - 3_000L
                ),
                TodoTask(
                    title = "Draft project status update",
                    notes = "Share wins, blockers, and next week's goal.",
                    energy = EnergyLevel.STEADY,
                    duration = DurationEstimate.TEN_MIN,
                    category = TaskCategory.WORK,
                    dueDateMillis = todayUtc,
                    starterStep = "Open a blank note and write just 3 rough bullet points",
                    createdAtMillis = now - 2_000L
                ),
                TodoTask(
                    title = "Pick up groceries for dinner",
                    notes = "Fresh veggies, oats, coffee beans.",
                    energy = EnergyLevel.LOW,
                    duration = DurationEstimate.TEN_MIN,
                    category = TaskCategory.ERRANDS,
                    dueDateMillis = todayUtc,
                    starterStep = "Jot down the top 3 items you need most",
                    createdAtMillis = now - 1_000L
                ),
                TodoTask(
                    title = "15-minute evening stretch & hydration",
                    notes = "Shoulder and lower back mobility.",
                    energy = EnergyLevel.LOW,
                    duration = DurationEstimate.TEN_MIN,
                    category = TaskCategory.HEALTH,
                    starterStep = "Fill a glass of water and roll out a mat",
                    createdAtMillis = now
                )
            )
            samples.forEach { dbHelper.insertTask(it) }
        }
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }

    private fun refreshTasks() {
        _tasks.value = dbHelper.getAllTasks()
    }

    fun saveTask(task: TodoTask) {
        scope.launch {
            if (task.id == 0L) {
                dbHelper.insertTask(task)
            } else {
                dbHelper.updateTask(task)
            }
            refreshTasks()
        }
    }

    fun toggleTaskCompleted(task: TodoTask) {
        scope.launch {
            val nextCompleted = !task.isCompleted
            val updated = task.copy(
                isCompleted = nextCompleted,
                completedAtMillis = if (nextCompleted) System.currentTimeMillis() else null
            )
            dbHelper.updateTask(updated)
            refreshTasks()
        }
    }

    fun toggleStarterDone(task: TodoTask) {
        scope.launch {
            val updated = task.copy(starterDone = !task.starterDone)
            dbHelper.updateTask(updated)
            refreshTasks()
        }
    }

    fun deleteTask(taskId: Long) {
        scope.launch {
            dbHelper.deleteTask(taskId)
            refreshTasks()
        }
    }

    fun clearCompleted() {
        scope.launch {
            dbHelper.deleteCompletedTasks()
            refreshTasks()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    private fun localDayAsUtcMidnight(offsetDays: Int): Long {
        val local = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    companion object {
        private const val PREFS_NAME = "sparkstep_prefs"
        private const val KEY_SEEDED = "seeded_v1"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}

