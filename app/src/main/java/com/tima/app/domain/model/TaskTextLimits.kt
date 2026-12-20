package com.tima.app.domain.model

/** Centralized input limits used by task and custom-subject editors. */
object TaskTextLimits {
    const val TASK_NAME_MAX = 1_200
    const val DESCRIPTION_MAX = 20_000
    const val CUSTOM_SUBJECT_MAX = 1_200

    fun taskName(value: String): String = value.take(TASK_NAME_MAX)
    fun description(value: String): String = value.take(DESCRIPTION_MAX)
    fun customSubject(value: String): String = value.take(CUSTOM_SUBJECT_MAX)

    fun isDuplicateSubject(value: String, existing: Iterable<String>): Boolean {
        val candidate = value.trim()
        return candidate.isNotEmpty() && existing.any { it.trim().equals(candidate, ignoreCase = true) }
    }
}
