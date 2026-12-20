package com.tima.app.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK, SAKURA, CHRISTMAS }

enum class CalendarType { GREGORIAN, PERSIAN }

enum class CalendarViewMode { MONTH, WEEK }

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    PERSIAN("fa"),
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val calendarType: CalendarType = CalendarType.GREGORIAN,
    val use24Hour: Boolean = true,
    val userName: String = "",
    val defaultPriority: Priority = Priority.MEDIUM,
    val dailyReminderLeadMinutes: Int = 10,
    val monthlyReminderLeadMinutes: Int = 10,
    val yearlyReminderLeadMinutes: Int = 10,
    val calendarViewMode: CalendarViewMode = CalendarViewMode.WEEK,
    // Independent preferences for Monthly Calendar; legacy calendar settings remain Home-only.
    val monthlyCalendarType: CalendarType = CalendarType.GREGORIAN,
    val monthlyCalendarViewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val tasksCalendarType: CalendarType = CalendarType.GREGORIAN,
    val remindersCalendarType: CalendarType = CalendarType.GREGORIAN,
    val hasSeenTutorial: Boolean = false,
)

enum class DayPeriod {
    MORNING, AFTERNOON, EVENING, NIGHT;

    companion object {
        fun forHour(hour: Int): DayPeriod = when (hour) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            in 17..20 -> EVENING
            else -> NIGHT
        }
    }
}

/** Completed / remaining counters shown on the dashboard. Backed by the database from Stage 2. */
data class DaySummary(val completed: Int = 0, val remaining: Int = 0) {
    val total: Int get() = completed + remaining
    val progress: Float get() = if (total == 0) 0f else completed.toFloat() / total
}

/** Task priority. [value] is what is stored in the database (lower = more urgent). */
enum class Priority(val value: Int) {
    CRITICAL(0), HIGH(1), MEDIUM(2), LOW(3);

    companion object {
        fun fromValue(value: Int): Priority = entries.firstOrNull { it.value == value } ?: MEDIUM
    }
}

/** The nine categories every installation starts with. Names are localised through string resources. */
data class DefaultCategory(val key: String, val colorArgb: Int)

val DefaultCategories = listOf(
    DefaultCategory("work", 0xFF2563EB.toInt()),
    DefaultCategory("study", 0xFF7C3AED.toInt()),
    DefaultCategory("personal", 0xFFDB2777.toInt()),
    DefaultCategory("exercise", 0xFFEA580C.toInt()),
    DefaultCategory("health", 0xFF059669.toInt()),
    DefaultCategory("shopping", 0xFFD97706.toInt()),
    DefaultCategory("family", 0xFF0891B2.toInt()),
    DefaultCategory("entertainment", 0xFFC026D3.toInt()),
    DefaultCategory("other", 0xFF64748B.toInt()),
)

/** Everything the task editor can save. */
data class TaskDraft(
    val id: Long?,
    val title: String,
    val description: String,
    val notes: String,
    val dateEpochDay: Long,
    val startMinute: Int?,
    val endMinute: Int?,
    val priority: Priority,
    val categoryId: Long?,
    /** Minutes before the start time (0 = at start, negative = after). */
    val reminderOffsets: Set<Int>,
    val alarmEnabled: Boolean,
)
