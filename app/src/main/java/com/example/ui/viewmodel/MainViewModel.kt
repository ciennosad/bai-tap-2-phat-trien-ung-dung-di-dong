package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.KeHoachApp
import com.example.data.AppSettings
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.data.ThemeAccent
import com.example.util.VietnamTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as KeHoachApp
    private val taskRepository = app.taskRepository
    private val settingsRepository = app.settingsRepository
    val alarmScheduler = app.alarmScheduler

    val allTasks: StateFlow<List<TaskEntity>> = taskRepository.allTasksFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    private val _selectedDate = MutableStateFlow(VietnamTime.today())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            taskRepository.rescheduleAllReminders()
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun addTask(
        title: String,
        note: String,
        date: LocalDate,
        hour: Int,
        minute: Int,
        priority: TaskPriority,
        category: TaskCategory
    ) {
        viewModelScope.launch {
            val task = TaskEntity(
                title = title.trim(),
                note = note.trim(),
                date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                hour = hour,
                minute = minute,
                priority = priority.name,
                category = category.name
            )
            taskRepository.addTask(task)
            _statusMessage.value = "Đã thêm công việc"
        }
    }

    fun updateTask(
        existing: TaskEntity,
        title: String,
        note: String,
        date: LocalDate,
        hour: Int,
        minute: Int,
        priority: TaskPriority,
        category: TaskCategory
    ) {
        viewModelScope.launch {
            val updated = existing.copy(
                title = title.trim(),
                note = note.trim(),
                date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                hour = hour,
                minute = minute,
                priority = priority.name,
                category = category.name
            )
            taskRepository.updateTask(updated)
            _statusMessage.value = "Đã cập nhật công việc"
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.toggleCompleted(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
            _statusMessage.value = "Đã xóa công việc"
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            taskRepository.deleteAllTasks()
            _statusMessage.value = "Đã xóa toàn bộ dữ liệu"
        }
    }

    fun setReminderMinutesBefore(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setReminderMinutesBefore(minutes)
            taskRepository.rescheduleAllReminders()
        }
    }

    fun setDailyReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setDailyReminderTime(hour, minute)
            val currentSettings = settingsRepository.getSettingsOnce()
            alarmScheduler.scheduleDailySummary(currentSettings)
        }
    }

    fun setThemeAccent(accent: ThemeAccent) {
        viewModelScope.launch {
            settingsRepository.setThemeAccent(accent)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setNotificationsEnabled(enabled)
            taskRepository.rescheduleAllReminders()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDarkMode(enabled)
        }
    }

    fun setShowLunarCalendar(show: Boolean) {
        viewModelScope.launch {
            settingsRepository.setShowLunarCalendar(show)
        }
    }
}
