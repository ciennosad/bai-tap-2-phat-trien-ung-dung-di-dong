package com.example.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object VietnamTime {
    val ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

    fun now(): LocalDateTime = LocalDateTime.now(ZONE)

    fun today(): LocalDate = LocalDate.now(ZONE)

    fun currentTime(): LocalTime = LocalTime.now(ZONE)
}
