package com.tima.app

import com.tima.app.domain.model.DayPeriod
import com.tima.app.domain.model.DaySummary
import org.junit.Assert.assertEquals
import org.junit.Test

class DomainModelTest {

    @Test
    fun dayPeriodBoundaries() {
        assertEquals(DayPeriod.NIGHT, DayPeriod.forHour(4))
        assertEquals(DayPeriod.MORNING, DayPeriod.forHour(5))
        assertEquals(DayPeriod.MORNING, DayPeriod.forHour(11))
        assertEquals(DayPeriod.AFTERNOON, DayPeriod.forHour(12))
        assertEquals(DayPeriod.AFTERNOON, DayPeriod.forHour(16))
        assertEquals(DayPeriod.EVENING, DayPeriod.forHour(17))
        assertEquals(DayPeriod.EVENING, DayPeriod.forHour(20))
        assertEquals(DayPeriod.NIGHT, DayPeriod.forHour(21))
        assertEquals(DayPeriod.NIGHT, DayPeriod.forHour(0))
    }

    @Test
    fun emptyDayHasZeroProgress() {
        assertEquals(0f, DaySummary().progress, 0f)
    }

    @Test
    fun progressIsCompletedOverTotal() {
        val s = DaySummary(completed = 5, remaining = 3)
        assertEquals(8, s.total)
        assertEquals(0.625f, s.progress, 0.0001f)
    }
}
