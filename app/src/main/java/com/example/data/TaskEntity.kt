package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.util.VietnamTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val note: String = "",
    /** Định dạng ISO yyyy-MM-dd */
    val date: String,
    /** Giờ 0..23 */
    val hour: Int,
    /** Phút 0..59 */
    val minute: Int,
    val priority: String = TaskPriority.MEDIUM.name,
    val category: String = TaskCategory.STUDY.name,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val localDate: LocalDate
        get() = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)

    val localTime: LocalTime
        get() = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    val localDateTime: LocalDateTime
        get() = LocalDateTime.of(localDate, localTime)

    val timeFormatted: String
        get() = "%02d:%02d".format(hour, minute)

    val priorityEnum: TaskPriority
        get() = TaskPriority.fromName(priority)

    val categoryEnum: TaskCategory
        get() = TaskCategory.fromName(category)

    fun isOverdue(now: LocalDateTime = VietnamTime.now()): Boolean =
        !isCompleted && localDateTime.isBefore(now)
}
