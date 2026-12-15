package com.tima.app

import com.tima.app.platform.ReminderTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeCalculatorTest {
    @Test fun reminderIsExactlyTenMinutesBeforeActivity() {
        val activityAt = 1_800_000_000_000L
        assertEquals(activityAt - 600_000L, ReminderTimeCalculator.reminderAtMillis(activityAt))
        assertEquals(10L, ReminderTimeCalculator.LEAD_MINUTES)
    }
}
