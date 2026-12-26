package com.tima.app.core

import android.icu.util.Calendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import com.tima.app.domain.model.CalendarType
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Read-only annual observances. These are calculated from the selected date and calendar;
 * they are never inserted into the user's task/event database.
 */
object AnnualCalendarEvents {
    fun forDate(date: LocalDate, type: CalendarType, language: String): List<String> {
        val fa = language.startsWith("fa")
        val utcMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        return when (type) {
            CalendarType.PERSIAN -> {
                val persian = calendar("persian", utcMillis)
                val month = persian.get(Calendar.MONTH) + 1
                val day = persian.get(Calendar.DAY_OF_MONTH)
                val local = when (month to day) {
                    1 to 1 -> listOf("نوروز")
                    1 to 2 -> listOf("عید نوروز")
                    1 to 3 -> listOf("عید نوروز")
                    1 to 4 -> listOf("عید نوروز")
                    1 to 12 -> listOf("روز جمهوری اسلامی ایران")
                    1 to 13 -> listOf("روز طبیعت")
                    2 to 1 -> listOf("روز بزرگداشت سعدی")
                    2 to 25 -> listOf("روز بزرگداشت فردوسی")
                    3 to 14 -> listOf("رحلت امام خمینی")
                    3 to 15 -> listOf("قیام ۱۵ خرداد")
                    6 to 31 -> listOf("آغاز هفته دفاع مقدس")
                    7 to 1 -> listOf("آغاز سال تحصیلی")
                    8 to 13 -> listOf("روز دانش‌آموز")
                    9 to 16 -> listOf("روز دانشجو")
                    11 to 22 -> listOf("پیروزی انقلاب اسلامی")
                    12 to 29 -> listOf("روز ملی شدن صنعت نفت")
                    else -> emptyList()
                }
                val islamic = calendar("islamic-umalqura", utcMillis)
                val islamicMonth = islamic.get(Calendar.MONTH) + 1
                val islamicDay = islamic.get(Calendar.DAY_OF_MONTH)
                val religious = when (islamicMonth to islamicDay) {
                    1 to 1 -> listOf(if (fa) "آغاز سال هجری قمری" else "Islamic New Year")
                    1 to 10 -> listOf(if (fa) "عاشورا" else "Ashura")
                    3 to 12 -> listOf(if (fa) "میلاد پیامبر اسلام" else "Mawlid")
                    9 to 1 -> listOf(if (fa) "آغاز ماه رمضان" else "First day of Ramadan")
                    10 to 1 -> listOf(if (fa) "عید فطر" else "Eid al-Fitr")
                    12 to 10 -> listOf(if (fa) "عید قربان" else "Eid al-Adha")
                    else -> emptyList()
                }
                (local + religious).distinct()
            }
            CalendarType.GREGORIAN -> {
                val month = date.monthValue
                val day = date.dayOfMonth
                val global = when (month to day) {
                    1 to 1 -> listOf(if (fa) "آغاز سال نو میلادی" else "New Year's Day")
                    2 to 14 -> listOf(if (fa) "روز ولنتاین" else "Valentine's Day")
                    3 to 8 -> listOf(if (fa) "روز جهانی زن" else "International Women's Day")
                    4 to 22 -> listOf(if (fa) "روز زمین" else "Earth Day")
                    5 to 1 -> listOf(if (fa) "روز جهانی کارگر" else "International Workers' Day")
                    6 to 5 -> listOf(if (fa) "روز جهانی محیط زیست" else "World Environment Day")
                    6 to 21 -> listOf(if (fa) "روز جهانی یوگا" else "International Yoga Day")
                    9 to 21 -> listOf(if (fa) "روز جهانی صلح" else "International Day of Peace")
                    10 to 31 -> listOf(if (fa) "هالووین" else "Halloween")
                    12 to 25 -> listOf(if (fa) "کریسمس" else "Christmas Day")
                    else -> emptyList()
                }
                val easter = easterSunday(date.year)
                val christian = when (date) {
                    easter.minusDays(2) -> listOf(if (fa) "جمعه نیک" else "Good Friday")
                    easter -> listOf(if (fa) "عید پاک" else "Easter Sunday")
                    easter.plusDays(1) -> listOf(if (fa) "دوشنبه عید پاک" else "Easter Monday")
                    else -> emptyList()
                }
                (global + christian).distinct()
            }
        }
    }

    private fun calendar(kind: String, millis: Long): Calendar =
        Calendar.getInstance(TimeZone.getTimeZone("UTC"), ULocale("en@calendar=$kind")).apply {
            timeInMillis = millis
        }

    // Gregorian computus for Western Christian Easter.
    private fun easterSunday(year: Int): LocalDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(year, month, day)
    }
}
