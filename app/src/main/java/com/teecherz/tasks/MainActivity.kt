package com.teecherz.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teecherz.tasks.data.Task
import com.teecherz.tasks.data.TaskDatabase
import com.teecherz.tasks.data.TaskRepository
import com.teecherz.tasks.ui.TodoViewModel
import com.teecherz.tasks.ui.screens.AddEditTaskScreen
import com.teecherz.tasks.ui.screens.TaskListScreen
import com.teecherz.tasks.ui.theme.TeecherzTasksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = TaskRepository(TaskDatabase.getInstance(applicationContext).taskDao())

        setContent {
            TeecherzTasksTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TeecherzTasksApp(repository)
                }
            }
        }
    }
}

private sealed class Screen {
    data object List : Screen()
    data class Edit(val task: Task?) : Screen()
}

@Composable
private fun TeecherzTasksApp(repository: TaskRepository) {
    val viewModel: TodoViewModel = viewModel(factory = TodoViewModel.Factory(repository))
    val tasks by viewModel.tasks.collectAsState()
    val filter by viewModel.filter.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.List) }

    when (val current = screen) {
        is Screen.List -> TaskListScreen(
            tasks = tasks,
            filter = filter,
            onFilterChange = viewModel::setFilter,
            onToggleDone = viewModel::toggleDone,
            onTaskClick = { screen = Screen.Edit(it) },
            onDeleteTask = viewModel::deleteTask,
            onClearCompleted = viewModel::clearCompleted,
            onAddTask = { screen = Screen.Edit(null) }
        )
        is Screen.Edit -> AddEditTaskScreen(
            existingTask = current.task,
            onSave = { title, notes, dueDate, priority ->
                val existing = current.task
                if (existing == null) {
                    viewModel.addTask(title, notes, dueDate, priority)
                } else {
                    viewModel.updateTask(
                        existing.copy(title = title.trim(), notes = notes.trim(), dueDate = dueDate, priority = priority)
                    )
                }
                screen = Screen.List
            },
            onCancel = { screen = Screen.List }
        )
    }
}
