package com.tima.app.ui.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.R
import com.tima.app.core.CalendarMath
import com.tima.app.core.LanguageManager
import com.tima.app.core.TimaDates
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.AppSettings
import com.tima.app.ui.planned.PlannerViewModel
import com.tima.app.ui.tasks.TasksViewModel
import com.tima.app.platform.ReminderTimeCalculator
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId

private data class ReminderRow(
    val key: String,
    val title: String,
    val message: String,
    val dateEpochDay: Long,
    val activityMinute: Int,
    val reminderAt: Long,
    val isEvent: Boolean,
)

@Composable
fun RemindersScreen(
    tasksViewModel: TasksViewModel,
    plannerViewModel: PlannerViewModel,
    calendarType: CalendarType,
    use24Hour: Boolean,
    settings: AppSettings,
    onDailyLeadChange: (Int) -> Unit,
    onMonthlyLeadChange: (Int) -> Unit,
    onYearlyLeadChange: (Int) -> Unit,
    onBack: () -> Unit,
    onOpenTasks: () -> Unit,
) {
    val language = LanguageManager.current().tag
    val tasks by tasksViewModel.allTasks.collectAsStateWithLifecycle()
    val entries by plannerViewModel.allEntries.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }
    val rows = remember(tasks, entries, now, settings.dailyReminderLeadMinutes, settings.monthlyReminderLeadMinutes, settings.yearlyReminderLeadMinutes) {
        val zone = ZoneId.systemDefault()
        val taskRows = tasks.mapNotNull { item ->
            val minute = item.task.startMinute ?: return@mapNotNull null
            if (item.task.isCompleted || item.reminders.none { it.enabled }) return@mapNotNull null
            val activityAt = LocalDate.ofEpochDay(item.task.dateEpochDay).atTime(minute / 60, minute % 60)
                .atZone(zone).toInstant().toEpochMilli()
            val reminderAt = ReminderTimeCalculator.scheduledReminderAtMillis(activityAt, now, settings.dailyReminderLeadMinutes.toLong()) ?: return@mapNotNull null
            val message = item.alarms.firstOrNull()?.label
                ?.takeIf { it.isNotBlank() && it != item.task.title } ?: item.task.title
            ReminderRow("task-${item.task.id}", item.task.title, message, item.task.dateEpochDay, minute, reminderAt, false)
        }
        val eventRows = entries.mapNotNull { entry ->
            if (entry.kind == 1) return@mapNotNull null
            val minute = entry.startMinute ?: return@mapNotNull null
            val lead = when {
                entry.repeatsYearly -> settings.yearlyReminderLeadMinutes
                entry.repeatsMonthly -> settings.monthlyReminderLeadMinutes
                else -> settings.dailyReminderLeadMinutes
            }
            val activityAt = ReminderTimeCalculator.nextEventActivityAtMillis(
                entry.dateEpochDay, minute, now, lead.toLong(), entry.repeatsMonthly, entry.repeatsYearly, zone,
            ) ?: return@mapNotNull null
            val reminderAt = ReminderTimeCalculator.scheduledReminderAtMillis(activityAt, now, lead.toLong()) ?: return@mapNotNull null
            val nextDate = java.time.Instant.ofEpochMilli(activityAt).atZone(zone).toLocalDate()
            ReminderRow("event-${entry.id}", entry.title, entry.title, nextDate.toEpochDay(), minute, reminderAt, true)
        }
        (taskRows + eventRows).sortedBy { it.reminderAt }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.tasks_back)) }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.reminders_title), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.reminders_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(
            Modifier.fillMaxWidth().padding(bottom = 12.dp),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.reminders_lead_settings), style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = settings.dailyReminderLeadMinutes.toString(),
                    onValueChange = { it.toIntOrNull()?.takeIf { value -> value in 0..1440 }?.let(onDailyLeadChange) },
                    label = { Text(stringResource(R.string.reminders_daily_lead)) },
                    supportingText = { Text(stringResource(R.string.reminders_minutes_range, 1440)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = settings.monthlyReminderLeadMinutes.toString(),
                    onValueChange = { it.toIntOrNull()?.takeIf { value -> value in 0..43200 }?.let(onMonthlyLeadChange) },
                    label = { Text(stringResource(R.string.reminders_monthly_lead)) },
                    supportingText = { Text(stringResource(R.string.reminders_minutes_range, 43200)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = settings.yearlyReminderLeadMinutes.toString(),
                    onValueChange = { it.toIntOrNull()?.takeIf { value -> value in 0..525600 }?.let(onYearlyLeadChange) },
                    label = { Text(stringResource(R.string.reminders_yearly_lead)) },
                    supportingText = { Text(stringResource(R.string.reminders_minutes_range, 525600)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (rows.isEmpty()) {
            Card(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.reminders_empty_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.reminders_empty_body), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = onOpenTasks) { Text(stringResource(R.string.reminders_open_tasks)) }
                }
            }
        } else {
            Text(stringResource(R.string.reminders_count, rows.size), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)) {
                items(rows, key = { it.key }) { row ->
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (row.isEvent) Icons.Rounded.Event else Icons.Rounded.TaskAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(row.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(row.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(CalendarMath.displayDate(LocalDate.ofEpochDay(row.dateEpochDay), calendarType, language),
                                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    stringResource(
                                        R.string.reminders_at_time,
                                        TimaDates.time(row.reminderAt, language, use24Hour),
                                        TimaDates.time(
                                            LocalDate.ofEpochDay(row.dateEpochDay).atTime(row.activityMinute / 60, row.activityMinute % 60)
                                                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                                            language,
                                            use24Hour,
                                        ),
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
