package com.tima.app

import com.tima.app.data.db.AlarmEntity
import com.tima.app.platform.AlarmTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmTimeCalculatorTest {
    private val utc = ZoneId.of("UTC")
    private val monday = LocalDate.of(2026, 12, 14)

    private fun millis(date: LocalDate, hour: Int, minute: Int) =
        LocalDateTime.of(date, java.time.LocalTime.of(hour, minute)).atZone(utc).toInstant().toEpochMilli()

    private fun alarm(hour: Int, minute: Int, repeatMask: Int = 0, date: Long? = null) =
        AlarmEntity(hour = hour, minute = minute, repeatMask = repeatMask, dateEpochDay = date, createdAt = 1L)

    @Test fun oneShotWithoutDateMovesToTomorrowWhenTodaysTimePassed() {
        val actual = AlarmTimeCalculator.nextTriggerMillis(alarm(8, 0), millis(monday, 9, 0), utc)
        assertEquals(millis(monday.plusDays(1), 8, 0), actual)
    }

    @Test fun oneShotWithSpecificPastDateIsNotRescheduled() {
        assertNull(AlarmTimeCalculator.nextTriggerMillis(alarm(8, 0, date = monday.minusDays(1).toEpochDay()), millis(monday, 9, 0), utc))
    }

    @Test fun weeklyRepeatUsesMondayAsBitZero() {
        val actual = AlarmTimeCalculator.nextTriggerMillis(alarm(8, 30, repeatMask = 1), millis(monday, 7, 0), utc)
        assertEquals(millis(monday, 8, 30), actual)
    }

    @Test fun weeklyRepeatMovesToNextMatchingWeekday() {
        val actual = AlarmTimeCalculator.nextTriggerMillis(alarm(8, 30, repeatMask = 1), millis(monday, 9, 0), utc)
        assertEquals(millis(monday.plusWeeks(1), 8, 30), actual)
    }

    @Test fun tuesdayBitIsOne() {
        val actual = AlarmTimeCalculator.nextTriggerMillis(alarm(7, 15, repeatMask = 2), millis(monday, 9, 0), utc)
        assertEquals(millis(monday.plusDays(1), 7, 15), actual)
    }
    @Test fun recurringAlarmSkipsTheOccurrenceThatJustFiredEvenIfBroadcastWasEarly() {
        val firedAt = millis(monday, 8, 30) - 500L
        val actual = AlarmTimeCalculator.nextTriggerAfterFiring(
            alarm(8, 30, repeatMask = 1),
            firedAt,
            utc,
        )
        assertEquals(millis(monday.plusWeeks(1), 8, 30), actual)
    }

}
