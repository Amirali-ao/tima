package com.tima.app

import com.tima.app.data.db.DailyTaskStats
import com.tima.app.domain.model.ProductivityMath
import com.tima.app.domain.model.ProductivityPeriod
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ProductivityMathTest {
    private val monday = LocalDate.of(2026, 12, 14)

    @Test fun calculatesDayWeekAndMonthRanges() {
        assertEquals(monday, ProductivityMath.range(monday, ProductivityPeriod.DAY).start)
        assertEquals(monday, ProductivityMath.range(monday, ProductivityPeriod.DAY).end)
        assertEquals(monday, ProductivityMath.range(monday.plusDays(4), ProductivityPeriod.WEEK).start)
        assertEquals(monday.plusDays(6), ProductivityMath.range(monday, ProductivityPeriod.WEEK).end)
        assertEquals(LocalDate.of(2026, 12, 1), ProductivityMath.range(monday, ProductivityPeriod.MONTH).start)
        assertEquals(LocalDate.of(2026, 12, 31), ProductivityMath.range(monday, ProductivityPeriod.MONTH).end)
    }

    @Test fun fillsDaysWithoutTasksWithZeroRecords() {
        val rows = listOf(DailyTaskStats(monday.toEpochDay(), 3, 2, 1))
        val result = ProductivityMath.fillHistory(rows, monday, monday.plusDays(2))
        assertEquals(3, result.size)
        assertEquals(3, result.first().total)
        assertEquals(0, result[1].total)
        assertEquals(0, result.last().incomplete)
    }

    @Test fun progressIsSafeForEmptyPeriods() {
        assertEquals(0f, ProductivityMath.progress(0, 0), 0f)
        assertEquals(0.5f, ProductivityMath.progress(2, 4), 0.0001f)
        assertEquals(1f, ProductivityMath.progress(5, 3), 0f)
    }
}
