package com.teecherz.tasks.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    fun observeTasks(): Flow<List<Task>> = dao.observeTasks()

    suspend fun upsert(task: Task) {
        if (task.id == 0L) dao.insert(task) else dao.update(task)
    }

    suspend fun toggleDone(task: Task) = dao.update(task.copy(isDone = !task.isDone))

    suspend fun delete(task: Task) = dao.delete(task)

    suspend fun clearCompleted() = dao.clearCompleted()
}
