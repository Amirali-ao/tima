package com.tima.app

import com.tima.app.platform.ReminderTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ReminderTimeCalculatorTest {
    @Test fun reminderIsExactlyTenMinutesBeforeActivity() {
        val activityAt = 1_800_000_000_000L
        assertEquals(activityAt - 600_000L, ReminderTimeCalculator.reminderAtMillis(activityAt))
        assertEquals(10L, ReminderTimeCalculator.LEAD_MINUTES)
    }

    @Test fun monthlyRecurrenceClampsMonthEndAndFindsNextReminder() {
        val zone = ZoneId.of("UTC")
        val now = LocalDate.of(2027, 2, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val expected = LocalDate.of(2027, 2, 28).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        val actual = ReminderTimeCalculator.nextEventActivityAtMillis(
            LocalDate.of(2027, 1, 31).toEpochDay(), 9 * 60, now, 10, true, false, zone,
        )
        assertEquals(expected, actual)
    }

    @Test fun yearlyLeapDayRecurrenceClampsToFebruaryTwentyEighth() {
        val zone = ZoneId.of("UTC")
        val now = LocalDate.of(2025, 3, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val expected = LocalDate.of(2026, 2, 28).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        val actual = ReminderTimeCalculator.nextEventActivityAtMillis(
            LocalDate.of(2024, 2, 29).toEpochDay(), 9 * 60, now, 10, false, true, zone,
        )
        assertEquals(expected, actual)
    }

    @Test fun recurringEventOccurrenceMustMatchItsConfiguredDateAndTime() {
        val zone = ZoneId.of("UTC")
        val monthlyBase = LocalDate.of(2027, 1, 31)
        val februaryOccurrence = LocalDate.of(2027, 2, 28).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        assertEquals(true, ReminderTimeCalculator.matchesEventOccurrence(
            monthlyBase.toEpochDay(), 9 * 60, februaryOccurrence, true, false, zone,
        ))
        assertEquals(false, ReminderTimeCalculator.matchesEventOccurrence(
            monthlyBase.toEpochDay(), 9 * 60, februaryOccurrence + 60_000, true, false, zone,
        ))
    }


    @Test fun configuredLeadTimeIsAppliedInMinutes() {
        val activityAt = 1_800_000_000_000L
        assertEquals(activityAt - 30 * 60_000L, ReminderTimeCalculator.reminderAtMillis(activityAt, 30))
        assertEquals(activityAt, ReminderTimeCalculator.reminderAtMillis(activityAt, 0))
    }

    @Test fun leadTimeIsClampedToOneYear() {
        val activityAt = 1_800_000_000_000L
        assertEquals(activityAt - 365L * 24L * 60L * 60_000L,
            ReminderTimeCalculator.reminderAtMillis(activityAt, Long.MAX_VALUE))
    }


    @Test fun reminderSchedulesImmediatelyWhenInsideLeadWindow() {
        val now = 1_800_000_000_000L
        assertEquals(now + 1_000L,
            ReminderTimeCalculator.scheduledReminderAtMillis(now + 5 * 60_000L, now, 10))
    }

    @Test fun reminderIsNotScheduledAfterActivityHasPassed() {
        val now = 1_800_000_000_000L
        assertEquals(null, ReminderTimeCalculator.scheduledReminderAtMillis(now - 1, now, 10))
    }


    @Test fun recurringScheduleAdvancesPastAlreadyDeliveredOccurrence() {
        val zone = ZoneId.of("UTC")
        val now = LocalDate.of(2027, 2, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val deliveredAt = LocalDate.of(2027, 2, 28).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        val expected = LocalDate.of(2027, 3, 31).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
        val actual = ReminderTimeCalculator.nextEventActivityAtMillis(
            LocalDate.of(2027, 1, 31).toEpochDay(), 9 * 60, now, 10, true, false, zone,
            afterActivityAtMillis = deliveredAt,
        )
        assertEquals(expected, actual)
    }

}
