package com.example.dailyquest.utils

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object DateUtils {
    fun today(): String = LocalDate.now().toString()

    fun dayNumber(startDate: String, today: String = today()): Int {
        val days = ChronoUnit.DAYS.between(LocalDate.parse(startDate), LocalDate.parse(today))
        return (days + 1).toInt().coerceAtLeast(1)
    }

    fun totalDays(startDate: String, targetDate: String): Int {
        val days = ChronoUnit.DAYS.between(LocalDate.parse(startDate), LocalDate.parse(targetDate))
        return (days + 1).toInt().coerceAtLeast(1)
    }

    fun isExpired(targetDate: String): Boolean =
        LocalDate.parse(targetDate).isBefore(LocalDate.now())
}
