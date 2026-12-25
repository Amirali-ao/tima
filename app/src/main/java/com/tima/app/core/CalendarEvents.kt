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
    val persianTitle: String = title,
)

object CalendarEvents {
    // Fixed-date international observances curated from the United Nations observance calendar.
    private val gregorian = mapOf(
        (1 to 1) to listOf(CalendarDayEvent("New Year's Day", persianTitle = "سال نو میلادی")),
        (1 to 24) to listOf(CalendarDayEvent("International Day of Education", persianTitle = "روز جهانی آموزش")),
        (2 to 11) to listOf(CalendarDayEvent("International Day of Women and Girls in Science", persianTitle = "روز جهانی زنان و دختران در علم")),
        (2 to 21) to listOf(CalendarDayEvent("International Mother Language Day", persianTitle = "روز جهانی زبان مادری")),
        (3 to 8) to listOf(CalendarDayEvent("International Women's Day", persianTitle = "روز جهانی زن")),
        (3 to 20) to listOf(CalendarDayEvent("International Day of Happiness", persianTitle = "روز جهانی شادی")),
        (3 to 21) to listOf(CalendarDayEvent("World Poetry Day; International Day of Forests", persianTitle = "روز جهانی شعر و روز جهانی جنگل‌ها")),
        (3 to 22) to listOf(CalendarDayEvent("World Water Day", persianTitle = "روز جهانی آب")),
        (3 to 23) to listOf(CalendarDayEvent("World Meteorological Day", persianTitle = "روز جهانی هواشناسی")),
        (3 to 24) to listOf(CalendarDayEvent("World Tuberculosis Day", persianTitle = "روز جهانی سل")),
        (3 to 30) to listOf(CalendarDayEvent("International Day of Zero Waste", persianTitle = "روز جهانی زباله صفر")),
        (4 to 7) to listOf(CalendarDayEvent("World Health Day", persianTitle = "روز جهانی بهداشت")),
        (4 to 22) to listOf(CalendarDayEvent("International Mother Earth Day", persianTitle = "روز جهانی زمین مادر")),
        (5 to 3) to listOf(CalendarDayEvent("World Press Freedom Day", persianTitle = "روز جهانی آزادی مطبوعات")),
        (5 to 22) to listOf(CalendarDayEvent("International Day for Biological Diversity", persianTitle = "روز جهانی تنوع زیستی")),
        (6 to 5) to listOf(CalendarDayEvent("World Environment Day", persianTitle = "روز جهانی محیط زیست")),
        (6 to 8) to listOf(CalendarDayEvent("World Oceans Day", persianTitle = "روز جهانی اقیانوس‌ها")),
        (6 to 17) to listOf(CalendarDayEvent("World Day to Combat Desertification and Drought", persianTitle = "روز جهانی مقابله با بیابان‌زایی و خشکسالی")),
        (8 to 12) to listOf(CalendarDayEvent("International Youth Day", persianTitle = "روز جهانی جوانان")),
        (9 to 8) to listOf(CalendarDayEvent("International Literacy Day", persianTitle = "روز جهانی سوادآموزی")),
        (9 to 21) to listOf(CalendarDayEvent("International Day of Peace", persianTitle = "روز جهانی صلح")),
        (10 to 1) to listOf(CalendarDayEvent("International Day of Older Persons", persianTitle = "روز جهانی سالمندان")),
        (10 to 5) to listOf(CalendarDayEvent("World Teachers' Day", persianTitle = "روز جهانی معلم")),
        (10 to 10) to listOf(CalendarDayEvent("World Mental Health Day", persianTitle = "روز جهانی سلامت روان")),
        (10 to 24) to listOf(CalendarDayEvent("United Nations Day", persianTitle = "روز ملل متحد")),
        (11 to 20) to listOf(CalendarDayEvent("World Children's Day", persianTitle = "روز جهانی کودک")),
        (12 to 1) to listOf(CalendarDayEvent("World AIDS Day", persianTitle = "روز جهانی ایدز")),
        (12 to 3) to listOf(CalendarDayEvent("International Day of Persons with Disabilities", persianTitle = "روز جهانی افراد دارای معلولیت")),
        (12 to 5) to listOf(CalendarDayEvent("International Volunteer Day", persianTitle = "روز جهانی داوطلبان")),
        (12 to 10) to listOf(CalendarDayEvent("Human Rights Day", persianTitle = "روز جهانی حقوق بشر")),
        (12 to 18) to listOf(CalendarDayEvent("International Migrants Day", persianTitle = "روز جهانی مهاجران")),
    )

    // Month numbers here are Solar Hijri (Farvardin = 1).
    private val persian = mapOf(
        (1 to 1) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true, englishTitle = "Nowruz")),
        (1 to 2) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true, englishTitle = "Nowruz")),
        (1 to 3) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true, englishTitle = "Nowruz")),
        (1 to 4) to listOf(CalendarDayEvent("نوروز", isPublicHoliday = true, isCultural = true, englishTitle = "Nowruz")),
        (1 to 12) to listOf(CalendarDayEvent("روز جمهوری اسلامی ایران", isPublicHoliday = true, englishTitle = "Islamic Republic Day")),
        (1 to 13) to listOf(CalendarDayEvent("روز طبیعت", isPublicHoliday = true, isCultural = true, englishTitle = "Nature Day (Sizdah Bedar)")),
        (3 to 14) to listOf(CalendarDayEvent("رحلت امام خمینی", isPublicHoliday = true, englishTitle = "Anniversary of Imam Khomeini’s passing")),
        (3 to 15) to listOf(CalendarDayEvent("قیام ۱۵ خرداد", isPublicHoliday = true, englishTitle = "15 Khordad Uprising")),
        (11 to 22) to listOf(CalendarDayEvent("پیروزی انقلاب اسلامی", isPublicHoliday = true, englishTitle = "Islamic Revolution Day")),
        (12 to 29) to listOf(CalendarDayEvent("روز ملی شدن صنعت نفت ایران", isPublicHoliday = true, englishTitle = "Nationalization of the Oil Industry")),
        (9 to 30) to listOf(CalendarDayEvent("شب یلدا", isCultural = true, englishTitle = "Yalda Night")),
    )

    // Verified year-specific lunar observances from the 1405 official Iranian calendar
    // (University of Tehran Institute of Geophysics calendar council).
    private val iranianLunar1405 = mapOf(
        (1 to 1) to listOf(CalendarDayEvent("عید فطر", isPublicHoliday = true, englishTitle = "Eid al-Fitr")),
        (1 to 2) to listOf(CalendarDayEvent("تعطیل عید فطر", isPublicHoliday = true, englishTitle = "Eid al-Fitr holiday")),
        (2 to 9) to listOf(CalendarDayEvent("ولادت امام رضا", englishTitle = "Birth of Imam Reza")),
        (2 to 25) to listOf(CalendarDayEvent("شهادت امام جعفر صادق", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Ja'far al-Sadiq")),
        (3 to 5) to listOf(CalendarDayEvent("روز عرفه", isCultural = true, englishTitle = "Day of Arafah")),
        (3 to 6) to listOf(CalendarDayEvent("عید قربان", isPublicHoliday = true, englishTitle = "Eid al-Adha")),
        (3 to 14) to listOf(CalendarDayEvent("عید غدیر خم", isPublicHoliday = true, englishTitle = "Eid al-Ghadir")),
        (4 to 3) to listOf(CalendarDayEvent("تاسوعای حسینی", isPublicHoliday = true, englishTitle = "Tasu'a")),
        (4 to 4) to listOf(CalendarDayEvent("عاشورای حسینی", isPublicHoliday = true, englishTitle = "Ashura")),
        (5 to 13) to listOf(CalendarDayEvent("اربعین حسینی", isPublicHoliday = true, englishTitle = "Arbaeen")),
        (5 to 21) to listOf(CalendarDayEvent("رحلت پیامبر و شهادت امام حسن", isPublicHoliday = true, englishTitle = "Prophet's passing and martyrdom of Imam Hasan")),
        (5 to 22) to listOf(CalendarDayEvent("شهادت امام رضا", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Reza")),
        (5 to 30) to listOf(CalendarDayEvent("شهادت امام حسن عسکری", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Hasan al-Askari")),
        (6 to 3) to listOf(CalendarDayEvent("میلاد پیامبر اکرم (روایت اهل سنت)", englishTitle = "Prophet Muhammad's birthday (Sunni tradition)")),
        (12 to 7) to listOf(CalendarDayEvent("ضربت خوردن امام علی", englishTitle = "Wounding of Imam Ali")),
        (12 to 8) to listOf(CalendarDayEvent("شب قدر", isCultural = true, englishTitle = "Laylat al-Qadr")),
        (12 to 9) to listOf(CalendarDayEvent("شهادت امام علی", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Ali")),
        (12 to 10) to listOf(CalendarDayEvent("شب قدر", isCultural = true, englishTitle = "Laylat al-Qadr")),
        (12 to 19) to listOf(CalendarDayEvent("عید فطر", isPublicHoliday = true, englishTitle = "Eid al-Fitr")),
        (12 to 20) to listOf(CalendarDayEvent("تعطیل عید فطر", isPublicHoliday = true, englishTitle = "Eid al-Fitr holiday")),
    )

    // Verified year-specific lunar observances from the official 1406 Iranian calendar
    // published by the University of Tehran Institute of Geophysics calendar council.
    private val iranianLunar1406 = mapOf(
        (1 to 14) to listOf(CalendarDayEvent("شهادت امام جعفر صادق", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Ja'far al-Sadiq")),
        (2 to 26) to listOf(CalendarDayEvent("روز عرفه", isCultural = true, englishTitle = "Day of Arafah")),
        (2 to 27) to listOf(CalendarDayEvent("عید قربان", isPublicHoliday = true, englishTitle = "Eid al-Adha")),
        (3 to 4) to listOf(CalendarDayEvent("عید غدیر خم", isPublicHoliday = true, englishTitle = "Eid al-Ghadir")),
        (3 to 14) to listOf(CalendarDayEvent("رحلت امام خمینی", isPublicHoliday = true, englishTitle = "Anniversary of Imam Khomeini’s passing")),
        (3 to 15) to listOf(CalendarDayEvent("قیام ۱۵ خرداد", isPublicHoliday = true, englishTitle = "15 Khordad Uprising")),
        (3 to 24) to listOf(CalendarDayEvent("تاسوعای حسینی", isPublicHoliday = true, englishTitle = "Tasu'a")),
        (3 to 25) to listOf(CalendarDayEvent("عاشورای حسینی", isPublicHoliday = true, englishTitle = "Ashura")),
        (5 to 3) to listOf(CalendarDayEvent("اربعین حسینی", isPublicHoliday = true, englishTitle = "Arbaeen")),
        (5 to 11) to listOf(CalendarDayEvent("رحلت پیامبر و شهادت امام حسن", isPublicHoliday = true, englishTitle = "Prophet's passing and martyrdom of Imam Hasan")),
        (5 to 12) to listOf(CalendarDayEvent("شهادت امام رضا", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Reza")),
        (5 to 20) to listOf(CalendarDayEvent("شهادت امام حسن عسکری", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Hasan al-Askari")),
        (5 to 29) to listOf(CalendarDayEvent("میلاد پیامبر و امام جعفر صادق", isPublicHoliday = true, englishTitle = "Birth of Prophet Muhammad and Imam Ja'far al-Sadiq")),
        (11 to 25) to listOf(CalendarDayEvent("شب قدر", isCultural = true, englishTitle = "Laylat al-Qadr")),
        (11 to 27) to listOf(CalendarDayEvent("شب قدر", isCultural = true, englishTitle = "Laylat al-Qadr")),
        (11 to 28) to listOf(CalendarDayEvent("شهادت امام علی", isPublicHoliday = true, englishTitle = "Martyrdom of Imam Ali")),
        (11 to 29) to listOf(CalendarDayEvent("شب قدر", isCultural = true, englishTitle = "Laylat al-Qadr")),
        (12 to 8) to listOf(CalendarDayEvent("عید فطر", isPublicHoliday = true, englishTitle = "Eid al-Fitr")),
        (12 to 9) to listOf(CalendarDayEvent("تعطیل عید فطر", isPublicHoliday = true, englishTitle = "Eid al-Fitr holiday")),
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
        val solarYear = calendar.get(Calendar.YEAR)
        return buildList {
            addAll(persian[month to day].orEmpty())
            if (solarYear == 1405) addAll(iranianLunar1405[month to day].orEmpty())
            if (solarYear == 1406) addAll(iranianLunar1406[month to day].orEmpty())
        }
    }
}
