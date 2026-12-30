package com.example.data

import com.example.notification.AlarmScheduler
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AlarmScheduler
) {
    val allTasksFlow: Flow<List<TaskEntity>> = taskDao.observeAllTasks()

    suspend fun getAllTasksOnce(): List<TaskEntity> = taskDao.getAllTasksOnce()

    suspend fun addTask(task: TaskEntity): Long {
        val id = taskDao.insertTask(task)
        val saved = task.copy(id = id)
        val settings = settingsRepository.getSettingsOnce()
        alarmScheduler.scheduleTaskReminder(saved, settings)
        return id
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
        val settings = settingsRepository.getSettingsOnce()
        if (task.isCompleted) {
            alarmScheduler.cancelTaskReminder(task.id)
        } else {
            alarmScheduler.scheduleTaskReminder(task, settings)
        }
    }

    suspend fun toggleCompleted(task: TaskEntity) {
        val newCompleted = !task.isCompleted
        taskDao.setTaskCompleted(task.id, newCompleted)
        val settings = settingsRepository.getSettingsOnce()
        if (newCompleted) {
            alarmScheduler.cancelTaskReminder(task.id)
        } else {
            alarmScheduler.scheduleTaskReminder(task.copy(isCompleted = false), settings)
        }
    }

    suspend fun deleteTask(task: TaskEntity) {
        alarmScheduler.cancelTaskReminder(task.id)
        taskDao.deleteTask(task)
    }

    suspend fun deleteAllTasks() {
        val existing = taskDao.getAllTasksOnce()
        alarmScheduler.cancelAllTaskReminders(existing)
        taskDao.deleteAllTasks()
    }

    suspend fun rescheduleAllReminders() {
        val tasks = taskDao.getAllTasksOnce()
        val settings = settingsRepository.getSettingsOnce()
        alarmScheduler.rescheduleAll(tasks, settings)
    }
}
