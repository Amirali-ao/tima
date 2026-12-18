package com.tima.app

import com.tima.app.core.CalendarGridMath
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarGridMathTest {
    @Test fun sundayFirstCalendarOffsets() {
        assertEquals(0, CalendarGridMath.leadingCells(1, 1))
        assertEquals(1, CalendarGridMath.leadingCells(1, 2))
        assertEquals(6, CalendarGridMath.leadingCells(1, 7))
        assertEquals(6, CalendarGridMath.weekdayLabelStartOffset(1))
    }

    @Test fun mondayFirstCalendarOffsets() {
        assertEquals(0, CalendarGridMath.leadingCells(2, 2))
        assertEquals(6, CalendarGridMath.leadingCells(2, 1))
        assertEquals(0, CalendarGridMath.weekdayLabelStartOffset(2))
    }

    @Test fun saturdayFirstPersianCalendarOffsets() {
        assertEquals(0, CalendarGridMath.leadingCells(7, 7))
        assertEquals(1, CalendarGridMath.leadingCells(7, 1))
        assertEquals(5, CalendarGridMath.weekdayLabelStartOffset(7))
    }
    @Test fun gregorianMonthLengthsCoverShortLongAndLeapMonths() {
        assertEquals(28, CalendarGridMath.gregorianDaysInMonth(2025, 2))
        assertEquals(29, CalendarGridMath.gregorianDaysInMonth(2024, 2))
        assertEquals(29, CalendarGridMath.gregorianDaysInMonth(2000, 2))
        assertEquals(28, CalendarGridMath.gregorianDaysInMonth(1900, 2))
        assertEquals(30, CalendarGridMath.gregorianDaysInMonth(2026, 4))
        assertEquals(31, CalendarGridMath.gregorianDaysInMonth(2026, 1))
    }

}
