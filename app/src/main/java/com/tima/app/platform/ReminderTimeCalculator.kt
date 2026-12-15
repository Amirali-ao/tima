package com.tima.app.platform

object ReminderTimeCalculator {
    const val LEAD_MINUTES = 10L
    const val LEAD_MILLIS = LEAD_MINUTES * 60_000L

    fun reminderAtMillis(activityAtMillis: Long): Long = activityAtMillis - LEAD_MILLIS
}
