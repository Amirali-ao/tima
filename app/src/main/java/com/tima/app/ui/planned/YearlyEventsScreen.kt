package com.tima.app.ui.planned

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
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
    val horizonDays = remember(today) { java.time.temporal.ChronoUnit.DAYS.between(today, today.plusYears(1)) }
    val datedEvents = remember(today, horizonDays, calendarType, language) {
        (0L..horizonDays).map { today.plusDays(it) }.flatMap { date ->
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
                        Row(
                            Modifier.fillMaxWidth().padding(start = 4.dp, top = 10.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                CalendarMath.month(events.first().date, calendarType, language).title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                events.size.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    items(events, key = { "${it.date.toEpochDay()}-${it.kind}-${it.title}" }) { event ->
                        AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically { it / 7 }) {
                            val eventColor = when (event.kind) {
                                2 -> MaterialTheme.colorScheme.error
                                1 -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        Modifier.size(width = 54.dp, height = 58.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .padding(vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            event.date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            event.date.dayOfWeek.getDisplayName(
                                                java.time.format.TextStyle.SHORT,
                                                java.util.Locale.forLanguageTag(language),
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            event.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            CalendarMath.displayDate(event.date, calendarType, language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            stringResource(when (event.kind) {
                                                2 -> R.string.calendar_event_public_holiday
                                                1 -> R.string.calendar_event_cultural
                                                else -> R.string.calendar_event_observance
                                            }),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = eventColor,
                                        )
                                    }
                                    androidx.compose.material3.Icon(
                                        androidx.compose.material.icons.Icons.Rounded.EventAvailable,
                                        contentDescription = null,
                                        tint = eventColor,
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
