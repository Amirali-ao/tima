package com.tima.app.core

import java.time.YearMonth

/** Week-layout arithmetic shared by the ICU calendar renderer and JVM tests. */
object CalendarGridMath {
    /** Exact Gregorian month length, including century and leap-year rules. */
    fun gregorianDaysInMonth(year: Int, month: Int): Int =
        YearMonth.of(year, month).lengthOfMonth()

    /** ICU weekday constants are Sunday=1 through Saturday=7. */
    fun leadingCells(firstDayOfWeek: Int, actualDayOfWeek: Int): Int {
        require(firstDayOfWeek in 1..7 && actualDayOfWeek in 1..7)
        return (actualDayOfWeek - firstDayOfWeek + 7) % 7
    }

    /** Offset from Monday in a Monday-based weekday-label sequence. */
    fun weekdayLabelStartOffset(firstDayOfWeek: Int): Int {
        require(firstDayOfWeek in 1..7)
        return (firstDayOfWeek + 5) % 7
    }
}
