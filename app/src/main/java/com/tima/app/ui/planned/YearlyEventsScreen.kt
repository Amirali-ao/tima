package com.tima.app.ui.planned

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tima.app.R
import com.tima.app.core.CalendarEvents
import com.tima.app.core.CalendarMath
import com.tima.app.core.LanguageManager
import com.tima.app.domain.model.CalendarType
import java.time.LocalDate

private data class DatedCalendarEvent(val date: LocalDate, val title: String, val kind: Int)

@Composable
fun YearlyEventsScreen(calendarType: CalendarType, onBack: () -> Unit = {}) {
    val language = LanguageManager.current().tag
    val today = LocalDate.now()
    val datedEvents = remember(today.year, today, calendarType, language) {
        (0L..365L).map { today.plusDays(it) }.flatMap { date ->
            CalendarEvents.forDate(date, calendarType, language).map { event ->
                DatedCalendarEvent(
                    date = date,
                    title = if (language.startsWith("fa")) event.persianTitle else event.englishTitle,
                    kind = when {
                        event.isPublicHoliday -> 2
                        event.isCultural -> 1
                        else -> 0
                    },
                )
            }
        }.distinctBy { Triple(it.date, it.title, it.kind) }
    }
    val grouped = datedEvents.groupBy { java.time.YearMonth.from(it.date) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) }
            Column {
                Text(stringResource(R.string.year_events_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.year_events_subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (datedEvents.isEmpty()) {
            Text(stringResource(R.string.calendar_events_empty), Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                grouped.forEach { (month, events) ->
                    item(key = "month-${month.year}-${month.monthValue}") {
                        Text(
                            CalendarMath.month(events.first().date, calendarType, language).title,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    items(events, key = { "${it.date.toEpochDay()}-${it.title}" }) { event ->
                        AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically { it / 5 }) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            ) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text(event.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                        Text(
                                            CalendarMath.displayDate(event.date, calendarType, language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        stringResource(when (event.kind) {
                                            2 -> R.string.calendar_event_public_holiday
                                            1 -> R.string.calendar_event_cultural
                                            else -> R.string.calendar_event_observance
                                        }),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (event.kind) {
                                            2 -> MaterialTheme.colorScheme.error
                                            1 -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.primary
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
