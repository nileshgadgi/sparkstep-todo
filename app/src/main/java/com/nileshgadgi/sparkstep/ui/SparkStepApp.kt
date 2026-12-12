package com.nileshgadgi.sparkstep.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nileshgadgi.sparkstep.data.BatteryMood
import com.nileshgadgi.sparkstep.data.TaskRepository
import com.nileshgadgi.sparkstep.data.TodoTask
import com.nileshgadgi.sparkstep.ui.theme.SparkStepTheme
import kotlinx.coroutines.launch

private enum class MainTab(val label: String) {
    TASKS("Tasks"),
    INSIGHTS("Insights"),
    PRIVACY("Privacy")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SparkStepApp(repository: TaskRepository) {
    val tasks by repository.tasks.collectAsStateWithLifecycle()
    val themeMode by repository.themeMode.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.TASKS) }
    var selectedMood by remember { mutableStateOf(BatteryMood.ALL) }
    var isEditorOpen by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TodoTask?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    SparkStepTheme(themeMode = themeMode) {
        BackHandler(enabled = isEditorOpen) {
            isEditorOpen = false
            editingTask = null
        }

        if (isEditorOpen) {
            TaskEditScreen(
                initialTask = editingTask,
                themeMode = themeMode,
                onBack = {
                    isEditorOpen = false
                    editingTask = null
                },
                onSave = { savedTask ->
                    repository.saveTask(savedTask)
                    isEditorOpen = false
                    editingTask = null
                },
                onDelete = { taskToDelete ->
                    repository.deleteTask(taskToDelete.id)
                    isEditorOpen = false
                    editingTask = null
                    coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = "Deleted \"${taskToDelete.title}\"",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            repository.saveTask(taskToDelete.copy(id = 0L))
                        }
                    }
                }
            )
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (currentTab) {
                                    MainTab.TASKS -> "SparkStep"
                                    MainTab.INSIGHTS -> "Energy Insights"
                                    MainTab.PRIVACY -> "Privacy & Settings"
                                }
                            )
                        }
                    )
                },
                floatingActionButton = {
                    if (currentTab == MainTab.TASKS) {
                        FloatingActionButton(
                            onClick = {
                                editingTask = null
                                isEditorOpen = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New task"
                            )
                        }
                    }
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentTab == MainTab.TASKS,
                            onClick = { currentTab = MainTab.TASKS },
                            icon = { Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null) },
                            label = { Text(MainTab.TASKS.label) }
                        )
                        NavigationBarItem(
                            selected = currentTab == MainTab.INSIGHTS,
                            onClick = { currentTab = MainTab.INSIGHTS },
                            icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                            label = { Text(MainTab.INSIGHTS.label) }
                        )
                        NavigationBarItem(
                            selected = currentTab == MainTab.PRIVACY,
                            onClick = { currentTab = MainTab.PRIVACY },
                            icon = { Icon(Icons.Rounded.PrivacyTip, contentDescription = null) },
                            label = { Text(MainTab.PRIVACY.label) }
                        )
                    }
                }
            ) { innerPadding ->
                when (currentTab) {
                    MainTab.TASKS -> HomeScreen(
                        tasks = tasks,
                        selectedMood = selectedMood,
                        themeMode = themeMode,
                        onMoodSelected = { selectedMood = it },
                        onToggleComplete = repository::toggleTaskCompleted,
                        onToggleStarterDone = repository::toggleStarterDone,
                        onEditTask = { task ->
                            editingTask = task
                            isEditorOpen = true
                        },
                        onClearCompleted = repository::clearCompleted,
                        modifier = Modifier.padding(innerPadding)
                    )

                    MainTab.INSIGHTS -> InsightsScreen(
                        tasks = tasks,
                        themeMode = themeMode,
                        modifier = Modifier.padding(innerPadding)
                    )

                    MainTab.PRIVACY -> AboutPrivacyScreen(
                        themeMode = themeMode,
                        onThemeModeChanged = repository::setThemeMode,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

