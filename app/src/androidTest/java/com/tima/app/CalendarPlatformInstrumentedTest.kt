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
        assertTrue(month.days.any { it?.date == firstDay && it.dayNumber == "1" })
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
}
