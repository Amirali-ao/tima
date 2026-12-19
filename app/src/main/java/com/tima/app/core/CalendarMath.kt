package com.tima.app.core

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import com.tima.app.domain.model.CalendarType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Date

data class CalendarDay(
    val date: LocalDate,
    val dayNumber: String,
)

data class CalendarMonth(
    val title: String,
    val weekdayLabels: List<String>,
    val days: List<CalendarDay?>,
)

/**
 * Calendar display is a projection over Gregorian LocalDate values. The date stored by the app
 * never changes when the user switches between Gregorian and Solar Hijri presentation.
 */
object CalendarMath {
    private fun locale(languageTag: String, type: CalendarType) =
        ULocale("$languageTag@calendar=${if (type == CalendarType.PERSIAN) "persian" else "gregorian"}")

    private fun calendar(date: LocalDate, languageTag: String, type: CalendarType): Calendar =
        Calendar.getInstance(TimeZone.getTimeZone("UTC"), locale(languageTag, type)).apply {
            timeInMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        }

    fun month(anchor: LocalDate, type: CalendarType, languageTag: String): CalendarMonth {
        // The anchor can be the first day of a Jalali month, which is not necessarily
        // Gregorian day 1. Let ICU normalize the selected calendar instead.
        val cal = calendar(anchor, languageTag, type)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val formatter = SimpleDateFormat("MMMM y", locale(languageTag, type)).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val dayFormatter = SimpleDateFormat("d", locale(languageTag, type)).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val title = formatter.format(Date(cal.timeInMillis))
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val count = if (type == CalendarType.GREGORIAN) {
            CalendarGridMath.gregorianDaysInMonth(anchor.year, anchor.monthValue)
        } else {
            cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        // Respect the calendar locale: Persian calendars commonly start on Saturday,
        // while English locales may start on Sunday or Monday.
        val firstDayOfWeek = cal.firstDayOfWeek
        val leading = CalendarGridMath.leadingCells(firstDayOfWeek, cal.get(Calendar.DAY_OF_WEEK))
        val days = MutableList<CalendarDay?>(leading) { null }
        for (day in 1..count) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            val millis = cal.timeInMillis
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            days += CalendarDay(date, dayFormatter.format(Date(millis)))
        }
        while (days.size % 7 != 0) days += null
        val weekdayFormatter = SimpleDateFormat("EEEEE", locale(languageTag, type)).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val firstDayOffsetFromMonday = CalendarGridMath.weekdayLabelStartOffset(firstDayOfWeek)
        val weekdayLabels = (0..6).map { offset ->
            val weekday = LocalDate.of(2024, 1, 1).plusDays(((firstDayOffsetFromMonday + offset) % 7).toLong())
            weekdayFormatter.format(Date(weekday.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()))
        }
        return CalendarMonth(title, weekdayLabels, days)
    }


    /** Returns the seven dates in the selected calendar's locale-specific week. */
    fun week(anchor: LocalDate, type: CalendarType, languageTag: String): CalendarMonth {
        val cal = calendar(anchor, languageTag, type)
        val firstDayOfWeek = cal.firstDayOfWeek
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val daysBefore = (dayOfWeek - firstDayOfWeek + 7) % 7
        val start = anchor.minusDays(daysBefore.toLong())
        val monthInfo = month(anchor, type, languageTag)
        val dayFormatter = SimpleDateFormat("d", locale(languageTag, type)).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val days = (0..6).map { offset ->
            val date = start.plusDays(offset.toLong())
            val millis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
            CalendarDay(date, dayFormatter.format(Date(millis)))
        }
        return CalendarMonth(monthInfo.title, monthInfo.weekdayLabels, days)
    }

    fun shiftMonth(date: LocalDate, amount: Int, type: CalendarType, languageTag: String): LocalDate {
        val cal = calendar(date, languageTag, type)
        // The anchor may be a non-Gregorian month start (e.g. Solar Hijri day 1),
        // so never truncate it using Gregorian LocalDate.withDayOfMonth(1).
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, amount)
        return Instant.ofEpochMilli(cal.timeInMillis).atZone(ZoneOffset.UTC).toLocalDate()
    }

    fun displayDate(date: LocalDate, type: CalendarType, languageTag: String): String {
        val pattern = "EEEE d MMMM y"
        return SimpleDateFormat(pattern, locale(languageTag, type)).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()))
    }
}
