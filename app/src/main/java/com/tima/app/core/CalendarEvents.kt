package com.tima.app.core

import android.icu.util.Calendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import com.tima.app.domain.model.CalendarType
import java.time.LocalDate
import java.time.ZoneOffset

/** Curated, date-stable observances. Islamic lunar dates are intentionally not guessed. */
data class CalendarDayEvent(
    val title: String,
    val isPublicHoliday: Boolean = false,
    val isCultural: Boolean = false,
    val englishTitle: String = title,
)

object CalendarEvents {
    private val gregorian = mapOf(
        (1 to 1) to listOf(CalendarDayEvent("New Year's Day")),
        (3 to 8) to listOf(CalendarDayEvent("International Women's Day")),
        (3 to 22) to listOf(CalendarDayEvent("World Water Day")),
        (4 to 7) to listOf(CalendarDayEvent("World Health Day")),
        (4 to 22) to listOf(CalendarDayEvent("International Mother Earth Day")),
        (5 to 3) to listOf(CalendarDayEvent("World Press Freedom Day")),
        (6 to 5) to listOf(CalendarDayEvent("World Environment Day")),
        (9 to 21) to listOf(CalendarDayEvent("International Day of Peace")),
        (10 to 24) to listOf(CalendarDayEvent("United Nations Day")),
        (12 to 10) to listOf(CalendarDayEvent("Human Rights Day")),
        (12 to 18) to listOf(CalendarDayEvent("International Migrants Day")),
    )

    // Month numbers here are Solar Hijri (Farvardin = 1).
    private val persian = mapOf(
        (1 to 1) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true, englishTitle = "Nowruz")),
        (1 to 2) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true)),
        (1 to 3) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true)),
        (1 to 4) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true)),
        (1 to 12) to listOf(CalendarDayEvent("روز جمهوری اسلامی ایران", isPublicHoliday = true, englishTitle = "Islamic Republic Day")),
        (1 to 13) to listOf(CalendarDayEvent("روز طبیعت", isPublicHoliday = true, isCultural = true, englishTitle = "Nature Day (Sizdah Bedar)")),
        (3 to 14) to listOf(CalendarDayEvent("رحلت امام خمینی", isPublicHoliday = true, englishTitle = "Anniversary of Imam Khomeini’s passing")),
        (3 to 15) to listOf(CalendarDayEvent("قیام ۱۵ خرداد", isPublicHoliday = true, englishTitle = "15 Khordad Uprising")),
        (11 to 22) to listOf(CalendarDayEvent("پیروزی انقلاب اسلامی", isPublicHoliday = true, englishTitle = "Islamic Revolution Day")),
        (12 to 29) to listOf(CalendarDayEvent("روز ملی شدن صنعت نفت ایران", isPublicHoliday = true, englishTitle = "Nationalization of the Oil Industry")),
        (9 to 30) to listOf(CalendarDayEvent("شب یلدا", isCultural = true, englishTitle = "Yalda Night")),
    )

    fun forDate(date: LocalDate, type: CalendarType, languageTag: String): List<CalendarDayEvent> {
        if (type == CalendarType.GREGORIAN) {
            return gregorian[date.monthValue to date.dayOfMonth].orEmpty()
        }
        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("UTC"),
            ULocale("$languageTag@calendar=persian"),
        ).apply {
            timeInMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        }
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return persian[month to day].orEmpty()
    }
}
