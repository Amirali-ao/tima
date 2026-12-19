package com.tima.app.domain.model

import com.tima.app.data.db.DailyTaskStats
import java.time.DayOfWeek
import java.time.LocalDate

enum class ProductivityPeriod { DAY, WEEK, MONTH }

data class DateRange(val start: LocalDate, val end: LocalDate)

object ProductivityMath {
    fun range(date: LocalDate, period: ProductivityPeriod): DateRange = when (period) {
        ProductivityPeriod.DAY -> DateRange(date, date)
        ProductivityPeriod.WEEK -> {
            val start = date.minusDays((date.dayOfWeek.value - DayOfWeek.MONDAY.value).toLong())
            DateRange(start, start.plusDays(6))
        }
        ProductivityPeriod.MONTH -> {
            val start = date.withDayOfMonth(1)
            DateRange(start, start.withDayOfMonth(start.lengthOfMonth()))
        }
    }

    fun fillHistory(rows: List<DailyTaskStats>, from: LocalDate, to: LocalDate): List<DailyTaskStats> {
        val byDay = rows.associateBy { it.dateEpochDay }
        return generateSequence(from) { current -> current.plusDays(1).takeIf { it <= to } }
            .map { day -> byDay[day.toEpochDay()] ?: DailyTaskStats(day.toEpochDay(), 0, 0, 0) }
            .toList()
    }

    fun progress(completed: Int, total: Int): Float =
        if (total <= 0) 0f else (completed.toFloat() / total).coerceIn(0f, 1f)
}
