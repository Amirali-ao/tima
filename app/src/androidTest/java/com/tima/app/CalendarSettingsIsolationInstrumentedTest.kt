package com.tima.app

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.tima.app.data.settings.SettingsRepository
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.CalendarViewMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalendarSettingsIsolationInstrumentedTest {
    @Test fun homeCalendarPreferencesDoNotOverwriteMonthlyCalendarPreferences() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = SettingsRepository(context)
        repository.setCalendarType(CalendarType.PERSIAN)
        repository.setCalendarViewMode(CalendarViewMode.WEEK)
        repository.setMonthlyCalendarType(CalendarType.GREGORIAN)
        repository.setMonthlyCalendarViewMode(CalendarViewMode.MONTH)
        repository.setTasksCalendarType(CalendarType.GREGORIAN)
        repository.setRemindersCalendarType(CalendarType.PERSIAN)

        val settings = repository.settings.first()
        assertEquals(CalendarType.PERSIAN, settings.calendarType)
        assertEquals(CalendarViewMode.WEEK, settings.calendarViewMode)
        assertEquals(CalendarType.GREGORIAN, settings.monthlyCalendarType)
        assertEquals(CalendarViewMode.MONTH, settings.monthlyCalendarViewMode)
        assertEquals(CalendarType.GREGORIAN, settings.tasksCalendarType)
        assertEquals(CalendarType.PERSIAN, settings.remindersCalendarType)

        repository.setCalendarType(CalendarType.GREGORIAN)
        val afterHomeChange = repository.settings.first()
        assertEquals(CalendarType.GREGORIAN, afterHomeChange.calendarType)
        assertEquals(CalendarType.GREGORIAN, afterHomeChange.monthlyCalendarType)
        assertEquals(CalendarType.GREGORIAN, afterHomeChange.tasksCalendarType)
        assertEquals(CalendarType.PERSIAN, afterHomeChange.remindersCalendarType)
    }
}
