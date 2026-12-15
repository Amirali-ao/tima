package com.tima.app.core

import java.time.LocalTime
import java.time.format.DateTimeParseException

/** Pure time parsing/formatting shared by planner UI and JVM unit tests. */
object PlannerTime {
    fun parseClock(value: String): Int? {
        if (value.isBlank()) return null
        val parsed = try {
            LocalTime.parse(value)
        } catch (_: DateTimeParseException) {
            return null
        }
        return parsed.hour * 60 + parsed.minute
    }

    fun formatClock(minutes: Int): String {
        require(minutes in 0..1439) { "Minutes must be within a day" }
        return "%02d:%02d".format(minutes / 60, minutes % 60)
    }

    fun isValidRange(startMinute: Int?, endMinute: Int?): Boolean =
        (startMinute == null && endMinute == null) ||
            (startMinute != null && startMinute in 0..1439 &&
                (endMinute == null || endMinute in (startMinute + 1)..1440))
}
