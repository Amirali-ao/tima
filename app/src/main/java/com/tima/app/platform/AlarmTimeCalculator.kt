package com.tima.app.platform

import com.tima.app.data.db.AlarmEntity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Deterministic next-occurrence calculation; Monday is repeat-mask bit zero. */
object AlarmTimeCalculator {
    fun nextTriggerMillis(
        alarm: AlarmEntity,
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long? {
        val now = Instant.ofEpochMilli(nowMillis).atZone(zone)
        if (alarm.repeatMask == 0) {
            val date = alarm.dateEpochDay?.let(LocalDate::ofEpochDay) ?: now.toLocalDate()
            var candidate = date.atTime(alarm.hour, alarm.minute).atZone(zone)
            if (alarm.dateEpochDay == null && !candidate.isAfter(now)) candidate = candidate.plusDays(1)
            return candidate.takeIf { it.isAfter(now) }?.toInstant()?.toEpochMilli()
        }
        for (offset in 0..7) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val bit = 1 shl (date.dayOfWeek.value - 1)
            if ((alarm.repeatMask and bit) == 0) continue
            val candidate = LocalDateTime.of(date, LocalTime.of(alarm.hour, alarm.minute)).atZone(zone)
            if (candidate.isAfter(now)) return candidate.toInstant().toEpochMilli()
        }
        return null
    } 
    /** Moves past the minute that just fired so an early broadcast cannot re-arm itself. */
    fun nextTriggerAfterFiring(
        alarm: AlarmEntity,
        firedAtMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): Long? = nextTriggerMillis(alarm, firedAtMillis + 60_000L, zone)

}
