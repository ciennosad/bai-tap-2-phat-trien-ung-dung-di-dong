package com.example.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.AppSettings
import com.example.data.TaskEntity
import com.example.util.VietnamTime
import java.time.LocalDateTime
import java.time.LocalTime

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager? =
        context.getSystemService(AlarmManager::class.java)

    fun canScheduleExactAlarms(): Boolean {
        val manager = alarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun scheduleTaskReminder(task: TaskEntity, settings: AppSettings) {
        cancelTaskReminder(task.id)
        if (!settings.notificationsEnabled || task.isCompleted) return
        val manager = alarmManager ?: return

        val triggerDateTime = task.localDateTime.minusMinutes(settings.reminderMinutesBefore.toLong())
        val triggerMillis = triggerDateTime
            .atZone(VietnamTime.ZONE)
            .toInstant()
            .toEpochMilli()

        if (triggerMillis <= System.currentTimeMillis()) return

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_TITLE, task.title)
            putExtra(EXTRA_TASK_TIME, task.timeFormatted)
            putExtra(EXTRA_MINUTES_BEFORE, settings.reminderMinutesBefore)
            putExtra(EXTRA_CATEGORY_LABEL, task.categoryEnum.label)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskRequestCode(task.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleExactOrFallback(manager, triggerMillis, pendingIntent)
    }

    fun cancelTaskReminder(taskId: Long) {
        val manager = alarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TASK_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskRequestCode(taskId),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            manager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun scheduleDailySummary(settings: AppSettings) {
        cancelDailySummary()
        if (!settings.notificationsEnabled) return
        val manager = alarmManager ?: return

        val now = VietnamTime.now()
        var nextTrigger = LocalDateTime.of(
            VietnamTime.today(),
            LocalTime.of(settings.dailyReminderHour, settings.dailyReminderMinute)
        )
        if (!nextTrigger.isAfter(now)) {
            nextTrigger = nextTrigger.plusDays(1)
        }

        val triggerMillis = nextTrigger
            .atZone(VietnamTime.ZONE)
            .toInstant()
            .toEpochMilli()

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_SUMMARY
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleExactOrFallback(manager, triggerMillis, pendingIntent)
    }

    fun cancelDailySummary() {
        val manager = alarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_SUMMARY
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            manager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun cancelAllTaskReminders(tasks: List<TaskEntity>) {
        tasks.forEach { cancelTaskReminder(it.id) }
    }

    fun rescheduleAll(tasks: List<TaskEntity>, settings: AppSettings) {
        cancelAllTaskReminders(tasks)
        cancelDailySummary()
        if (!settings.notificationsEnabled) return
        scheduleDailySummary(settings)
        tasks.forEach { task ->
            if (!task.isCompleted) {
                scheduleTaskReminder(task, settings)
            }
        }
    }

    private fun scheduleExactOrFallback(
        manager: AlarmManager,
        triggerMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            if (canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            } else {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }
    }

    private fun taskRequestCode(taskId: Long): Int =
        (TASK_REQUEST_BASE + (taskId % 100_000L)).toInt()

    companion object {
        const val ACTION_TASK_REMINDER = "com.example.action.TASK_REMINDER"
        const val ACTION_DAILY_SUMMARY = "com.example.action.DAILY_SUMMARY"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
        const val EXTRA_TASK_TIME = "extra_task_time"
        const val EXTRA_MINUTES_BEFORE = "extra_minutes_before"
        const val EXTRA_CATEGORY_LABEL = "extra_category_label"

        private const val DAILY_REQUEST_CODE = 800_001
        private const val TASK_REQUEST_BASE = 100_000
    }
}
