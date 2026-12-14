package com.tima.app.core

import android.icu.text.SimpleDateFormat
import android.icu.util.ULocale
import java.util.Calendar
import java.util.Date

/**
 * Date formatting backed by Android's built-in ICU library (android.icu), which ships a complete,
 * maintained Persian (Solar Hijri) calendar. No hand-written date conversion is used.
 */
object TimaDates {

    private fun locale(lang: String, calendar: String) = ULocale("$lang@calendar=$calendar")

    fun gregorian(millis: Long, lang: String): String =
        SimpleDateFormat("EEEE d MMMM y", locale(lang, "gregorian")).format(Date(millis))

    fun persian(millis: Long, lang: String): String =
        SimpleDateFormat("EEEE d MMMM y", locale(lang, "persian")).format(Date(millis))

    fun time(millis: Long, lang: String, use24Hour: Boolean): String =
        SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm a", locale(lang, "gregorian"))
            .format(Date(millis))

    fun hourLabel(hour: Int, lang: String, use24Hour: Boolean): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
        }
        val pattern = if (use24Hour) "HH:mm" else "h a"
        return SimpleDateFormat(pattern, locale(lang, "gregorian")).format(cal.time)
    }
}
