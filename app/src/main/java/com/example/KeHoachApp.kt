package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.data.TaskRepository
import com.example.notification.AlarmScheduler
import com.example.notification.NotificationHelper

class KeHoachApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var alarmScheduler: AlarmScheduler
        private set
    lateinit var taskRepository: TaskRepository
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        database = AppDatabase.getInstance(this)
        settingsRepository = SettingsRepository(this)
        alarmScheduler = AlarmScheduler(this)
        taskRepository = TaskRepository(
            taskDao = database.taskDao(),
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler
        )
    }
}
