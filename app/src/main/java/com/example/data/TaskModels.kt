package com.example.data

import androidx.compose.ui.graphics.Color

enum class TaskPriority(val label: String, val sortOrder: Int, val colorHex: Long) {
    HIGH("Cao", 0, 0xFFDC2626),
    MEDIUM("Vừa", 1, 0xFFD97706),
    LOW("Thấp", 2, 0xFF16A34A);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromName(value: String): TaskPriority =
            entries.find { it.name == value } ?: MEDIUM
    }
}

enum class TaskCategory(val label: String, val colorHex: Long) {
    STUDY("Học tập", 0xFF2563EB),
    PERSONAL("Cá nhân", 0xFF7C3AED),
    HEALTH("Sức khỏe", 0xFF059669);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromName(value: String): TaskCategory =
            entries.find { it.name == value } ?: PERSONAL
    }
}

enum class ThemeAccent(val label: String, val hex: Long, val hexText: String) {
    TEAL("Xanh ngọc", 0xFF0F766E, "#0F766E"),
    BLUE("Xanh dương", 0xFF1D4ED8, "#1D4ED8"),
    PURPLE("Tím", 0xFF6D28D9, "#6D28D9"),
    PINK("Hồng", 0xFFBE185D, "#BE185D"),
    ORANGE("Cam", 0xFFC2410C, "#C2410C");

    val color: Color get() = Color(hex)

    companion object {
        fun fromName(value: String): ThemeAccent =
            entries.find { it.name == value } ?: TEAL
    }
}

data class AppSettings(
    val reminderMinutesBefore: Int = 15,
    val dailyReminderHour: Int = 7,
    val dailyReminderMinute: Int = 0,
    val themeAccent: ThemeAccent = ThemeAccent.TEAL,
    val notificationsEnabled: Boolean = true,
    val darkMode: Boolean = false,
    val showLunarCalendar: Boolean = true
)
