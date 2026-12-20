package com.tima.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.core.CalendarEvents
import com.tima.app.domain.model.CalendarType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class CalendarEventsInstrumentedTest {
    @Test fun gregorianCalendarShowsGlobalObservancesOnly() {
        val events = CalendarEvents.forDate(LocalDate.of(2026, 3, 22), CalendarType.GREGORIAN, "en")
        assertTrue(events.any { it.englishTitle == "World Water Day" })
        assertTrue(events.any { it.persianTitle == "روز جهانی آب" })
        assertFalse(events.any { it.englishTitle.contains("Nowruz") })
    }

    @Test fun jalaliCalendarShowsIranianEventsWithoutGregorianCollection() {
        val events = CalendarEvents.forDate(LocalDate.of(2026, 3, 21), CalendarType.PERSIAN, "fa")
        assertTrue(events.any { it.englishTitle == "Nowruz" })
        assertTrue(events.any { it.englishTitle == "Eid al-Fitr" })
        assertFalse(events.any { it.englishTitle == "World Water Day" })
    }

    @Test fun official1405LunarDatesIncludeAshura() {
        val events = CalendarEvents.forDate(LocalDate.of(2026, 6, 25), CalendarType.PERSIAN, "fa")
        assertTrue(events.any { it.englishTitle == "Ashura" && it.isPublicHoliday })
    }

    @Test fun official1406LunarDatesIncludeAshura() {
        val events = CalendarEvents.forDate(LocalDate.of(2027, 6, 15), CalendarType.PERSIAN, "fa")
        assertTrue(events.any { it.englishTitle == "Ashura" && it.isPublicHoliday })
    }
}
