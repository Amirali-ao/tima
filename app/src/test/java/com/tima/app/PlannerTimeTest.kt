package com.tima.app

import com.tima.app.core.PlannerTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerTimeTest {
    @Test fun parsesAndFormatsClockValues() {
        assertEquals(0, PlannerTime.parseClock("00:00"))
        assertEquals(570, PlannerTime.parseClock("09:30"))
        assertEquals(1439, PlannerTime.parseClock("23:59"))
        assertEquals("09:30", PlannerTime.formatClock(570))
    }

    @Test fun rejectsMalformedClockValues() {
        assertNull(PlannerTime.parseClock("9:30"))
        assertNull(PlannerTime.parseClock("24:00"))
        assertNull(PlannerTime.parseClock("noon"))
    }

    @Test fun validatesAllDayAndTimedRanges() {
        assertTrue(PlannerTime.isValidRange(null, null))
        assertTrue(PlannerTime.isValidRange(540, 600))
        assertTrue(PlannerTime.isValidRange(1439, null))
        assertFalse(PlannerTime.isValidRange(null, 600))
        assertFalse(PlannerTime.isValidRange(600, 600))
        assertFalse(PlannerTime.isValidRange(600, 540))
        assertFalse(PlannerTime.isValidRange(1440, null))
    }
}
