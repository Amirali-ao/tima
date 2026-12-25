package com.tima.app

import com.tima.app.domain.model.TaskTextLimits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskTextLimitsTest {
    @Test fun taskNameIsLimitedTo1200Characters() {
        assertEquals(1_200, TaskTextLimits.taskName("x".repeat(1_500)).length)
        assertEquals(1_200, TaskTextLimits.TASK_NAME_MAX)
    }

    @Test fun descriptionIsLimitedTo20000Characters() {
        assertEquals(20_000, TaskTextLimits.description("x".repeat(20_500)).length)
        assertEquals(20_000, TaskTextLimits.DESCRIPTION_MAX)
    }

    @Test fun customSubjectIsLimitedTo1200Characters() {
        assertEquals(1_200, TaskTextLimits.customSubject("x".repeat(1_201)).length)
        assertEquals(1_200, TaskTextLimits.CUSTOM_SUBJECT_MAX)
    }

    @Test fun customSubjectDuplicateCheckIgnoresCaseAndOuterWhitespace() {
        assertTrue(TaskTextLimits.isDuplicateSubject("  Work  ", listOf("work", "Study")))
        assertFalse(TaskTextLimits.isDuplicateSubject("Creative", listOf("work", "Study")))
        assertFalse(TaskTextLimits.isDuplicateSubject("   ", listOf("work")))
    }
}
