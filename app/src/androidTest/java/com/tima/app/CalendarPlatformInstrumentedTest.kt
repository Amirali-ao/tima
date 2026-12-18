package com.tima.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.core.CalendarMath
import com.tima.app.domain.model.CalendarType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CalendarPlatformInstrumentedTest {
    @Test
    fun persianCalendarMapsNowruzToFirstOfFarvardin() {
        val firstDay = LocalDate.of(2025, 3, 21)
        val month = CalendarMath.month(firstDay, CalendarType.PERSIAN, "fa")
        assertTrue(month.title.contains("فروردین"))
        assertTrue(month.days.any { it?.date == firstDay && it.dayNumber in setOf("1", "۱") })
        assertTrue(CalendarMath.displayDate(firstDay, CalendarType.PERSIAN, "fa").contains("فروردین"))
    }

    @Test
    fun gregorianLeapFebruaryContainsTwentyNineDays() {
        val month = CalendarMath.month(LocalDate.of(2024, 2, 12), CalendarType.GREGORIAN, "en")
        assertEquals(29, month.days.count { it != null })
    }

    @Test
    fun persianMonthNavigationCrossesYearBoundary() {
        val next = CalendarMath.shiftMonth(LocalDate.of(2025, 3, 21), 1, CalendarType.PERSIAN, "fa")
        val month = CalendarMath.month(next, CalendarType.PERSIAN, "fa")
        assertTrue(month.title.contains("اردیبهشت"))
        assertTrue(month.days.any { it?.date == next })
    }

    @Test
    fun weeklyCalendarContainsSevenConsecutiveDatesAroundSelection() {
        val selected = LocalDate.of(2025, 3, 21)
        val week = CalendarMath.week(selected, CalendarType.PERSIAN, "fa")
        assertEquals(7, week.days.size)
        assertTrue(week.days.any { it?.date == selected })
        val dates = week.days.mapNotNull { it?.date }
        assertEquals(6L, java.time.temporal.ChronoUnit.DAYS.between(dates.first(), dates.last()))
    }

    @Test
    fun everyGregorianMonthRendersEveryDateAcrossLeapAndCenturyYears() {
        val years = (1996..2032).toList() + listOf(1900, 2000, 2100)
        for (year in years) {
            for (monthNumber in 1..12) {
                val yearMonth = java.time.YearMonth.of(year, monthNumber)
                val month = CalendarMath.month(yearMonth.atDay(15), CalendarType.GREGORIAN, "en")
                val dates = month.days.filterNotNull().map { it.date }
                assertEquals("$year-$monthNumber day count", yearMonth.lengthOfMonth(), dates.size)
                assertEquals(yearMonth.atDay(1), dates.first())
                assertEquals(yearMonth.atEndOfMonth(), dates.last())
                assertTrue(dates.zipWithNext().all { (left, right) -> left.plusDays(1) == right })
            }
        }
    }

    @Test
    fun everyPersianMonthContainsAllConsecutiveDates() {
        var anchor = LocalDate.of(2025, 3, 21)
        repeat(12) {
            val month = CalendarMath.month(anchor, CalendarType.PERSIAN, "fa")
            val dates = month.days.filterNotNull().map { it.date }
            assertTrue("Persian month should have 29 to 31 dates", dates.size in 29..31)
            assertEquals(anchor, dates.first())
            assertEquals(dates.size, dates.distinct().size)
            assertTrue(dates.zipWithNext().all { (left, right) -> left.plusDays(1) == right })
            anchor = CalendarMath.shiftMonth(anchor, 1, CalendarType.PERSIAN, "fa")
        }
    }

}
