package com.tima.app.platform

object ReminderTimeCalculator {
    const val DEFAULT_LEAD_MINUTES = 10L
    const val LEAD_MINUTES = DEFAULT_LEAD_MINUTES
    const val LEAD_MILLIS = DEFAULT_LEAD_MINUTES * 60_000L

    fun reminderAtMillis(activityAtMillis: Long): Long = reminderAtMillis(activityAtMillis, DEFAULT_LEAD_MINUTES)

    fun reminderAtMillis(activityAtMillis: Long, leadMinutes: Long): Long =
        activityAtMillis - leadMinutes.coerceIn(0L, 365L * 24L * 60L) * 60_000L
}
