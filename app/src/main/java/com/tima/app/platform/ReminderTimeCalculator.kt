package com.tima.app.platform

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

object ReminderTimeCalculator {
    const val DEFAULT_LEAD_MINUTES = 10L
    const val LEAD_MINUTES = DEFAULT_LEAD_MINUTES
    const val LEAD_MILLIS = DEFAULT_LEAD_MINUTES * 60_000L
    private const val MAX_LEAD_MINUTES = 365L * 24L * 60L

    fun reminderAtMillis(activityAtMillis: Long): Long = reminderAtMillis(activityAtMillis, DEFAULT_LEAD_MINUTES)

    fun reminderAtMillis(activityAtMillis: Long, leadMinutes: Long): Long =
        activityAtMillis - leadMinutes.coerceIn(0L, MAX_LEAD_MINUTES) * 60_000L

    /** Schedules immediately when an item is created inside its lead-time window. */
    fun scheduledReminderAtMillis(activityAtMillis: Long, nowMillis: Long, leadMinutes: Long): Long? {
        if (activityAtMillis <= nowMillis) return null
        return maxOf(reminderAtMillis(activityAtMillis, leadMinutes), nowMillis + 1_000L)
    }

    fun nextEventActivityAtMillis(
        dateEpochDay: Long,
        startMinute: Int,
        nowMillis: Long,
        leadMinutes: Long,
        repeatsMonthly: Boolean,
        repeatsYearly: Boolean,
        zone: ZoneId = ZoneId.systemDefault(),
        afterActivityAtMillis: Long? = null,
    ): Long? {
        if (startMinute !in 0..1439) return null
        val baseDate = runCatching { LocalDate.ofEpochDay(dateEpochDay) }.getOrNull() ?: return null
        val time = LocalTime.of(startMinute / 60, startMinute % 60)
        val threshold = maxOf(nowMillis, afterActivityAtMillis ?: Long.MIN_VALUE)
        if (!repeatsMonthly && !repeatsYearly) {
            val candidate = baseDate.atTime(time).atZone(zone).toInstant().toEpochMilli()
            return candidate.takeIf { it > threshold }
        }
        val limit = if (repeatsYearly) 120 else 2400
        for (offset in 0..limit) {
            val yearMonth = if (repeatsYearly) YearMonth.of(baseDate.year + offset, baseDate.month)
            else YearMonth.from(baseDate).plusMonths(offset.toLong())
            val date = yearMonth.atDay(minOf(baseDate.dayOfMonth, yearMonth.lengthOfMonth()))
            val candidate = date.atTime(time).atZone(zone).toInstant().toEpochMilli()
            if (candidate > threshold) return candidate
        }
        return null
    }

    fun matchesEventOccurrence(
        dateEpochDay: Long,
        startMinute: Int,
        expectedActivityAtMillis: Long,
        repeatsMonthly: Boolean,
        repeatsYearly: Boolean,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Boolean {
        val baseDate = runCatching { LocalDate.ofEpochDay(dateEpochDay) }.getOrNull() ?: return false
        if (startMinute !in 0..1439) return false
        val actual = Instant.ofEpochMilli(expectedActivityAtMillis).atZone(zone)
        if (actual.toLocalTime() != LocalTime.of(startMinute / 60, startMinute % 60)) return false
        val date = actual.toLocalDate()
        return when {
            repeatsYearly -> date.month == baseDate.month && date.dayOfMonth == minOf(baseDate.dayOfMonth, date.lengthOfMonth())
            repeatsMonthly -> date.dayOfMonth == minOf(baseDate.dayOfMonth, date.lengthOfMonth())
            else -> date == baseDate
        }
    }
}
