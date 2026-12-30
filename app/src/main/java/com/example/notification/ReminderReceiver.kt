package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.util.VietnamTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        when (action) {
            AlarmScheduler.ACTION_TASK_REMINDER -> {
                val taskId = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1L)
                val title = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_TITLE) ?: return
                val time = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_TIME) ?: ""
                val minutesBefore = intent.getIntExtra(AlarmScheduler.EXTRA_MINUTES_BEFORE, 15)
                val categoryLabel = intent.getStringExtra(AlarmScheduler.EXTRA_CATEGORY_LABEL) ?: ""
                if (taskId > 0) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val db = AppDatabase.getInstance(context)
                            val task = db.taskDao().getTaskById(taskId)
                            val settings = SettingsRepository(context).getSettingsOnce()
                            if (settings.notificationsEnabled && task != null && !task.isCompleted) {
                                NotificationHelper.showTaskReminder(
                                    context = context,
                                    taskId = taskId,
                                    title = title,
                                    timeText = time,
                                    minutesBefore = minutesBefore,
                                    categoryLabel = categoryLabel
                                )
                            }
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }

            AlarmScheduler.ACTION_DAILY_SUMMARY -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val db = AppDatabase.getInstance(context)
                        val settings = SettingsRepository(context).getSettingsOnce()
                        val scheduler = AlarmScheduler(context)
                        if (settings.notificationsEnabled) {
                            val todayIso = VietnamTime.today().format(DateTimeFormatter.ISO_LOCAL_DATE)
                            val pendingTasks = db.taskDao().getPendingTasksForDate(todayIso)
                            val firstSummary = pendingTasks.firstOrNull()?.let {
                                "${it.timeFormatted} - ${it.title}"
                            }
                            NotificationHelper.showDailySummary(
                                context = context,
                                pendingCount = pendingTasks.size,
                                firstTaskSummary = firstSummary
                            )
                            scheduler.scheduleDailySummary(settings)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
