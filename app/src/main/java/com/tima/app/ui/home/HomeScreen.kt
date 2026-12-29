@file:OptIn(ExperimentalMaterial3Api::class)

package com.tima.app.ui.home

import com.tima.app.ui.components.GroupDivider
import com.tima.app.ui.components.SettingsRow
import com.tima.app.ui.components.SettingsGroup
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tima.app.R
import com.tima.app.core.TimaDates
import com.tima.app.core.CalendarMath
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.data.db.EventEntity
import com.tima.app.ui.tasks.TasksViewModel
import com.tima.app.ui.alarms.AlarmViewModel
import com.tima.app.platform.AlarmTimeCalculator
import com.tima.app.platform.ReminderTimeCalculator
import com.tima.app.ui.planned.PlannerViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.domain.model.AppSettings
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.CalendarViewMode
import com.tima.app.domain.model.DayPeriod
import com.tima.app.domain.model.DaySummary
import com.tima.app.ui.components.IconChip
import com.tima.app.ui.components.DashedEmptyState
import com.tima.app.ui.components.ProgressRing
import com.tima.app.ui.components.Reveal
import com.tima.app.ui.components.SectionHeader
import com.tima.app.ui.components.TimaLogo
import com.tima.app.ui.components.TimaSurface
import com.tima.app.ui.theme.Radius
import com.tima.app.ui.theme.TimaTheme
import com.tima.app.ui.util.currentLocale
import com.tima.app.ui.util.formatNumber
import com.tima.app.ui.util.formatPercent
import com.tima.app.ui.util.rememberMinuteClock
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import java.time.LocalDate
import java.time.format.TextStyle

@Composable
fun HomeScreen(
    settings: AppSettings,
    tasksViewModel: TasksViewModel,
    plannerViewModel: PlannerViewModel,
    alarmViewModel: AlarmViewModel,
    onAddTask: () -> Unit,
    onOpenDaily: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val now by rememberMinuteClock()
    val today = remember(now) {
        java.time.Instant.ofEpochMilli(now).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    }
    var selectedDate by remember { mutableStateOf(today) }
    LaunchedEffect(today) { selectedDate = today }
    val todayTasks by remember(today) { tasksViewModel.observeDay(today) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val selectedTasks by remember(selectedDate) { tasksViewModel.observeDay(selectedDate) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val entries by plannerViewModel.allEntries.collectAsStateWithLifecycle()
    val allTasks by tasksViewModel.allTasks.collectAsStateWithLifecycle()
    val alarms by alarmViewModel.alarms.collectAsStateWithLifecycle()
    val nextAlarmAt = remember(alarms, now) {
        alarms.asSequence().filter { it.enabled }
            .mapNotNull { AlarmTimeCalculator.nextTriggerMillis(it, now) }
            .minOrNull()
    }
    val alarmSummary = nextAlarmAt?.let { TimaDates.time(it, locale.language, settings.use24Hour) }
        ?: stringResource(R.string.home_no_alarm)
    val reminderCount = remember(allTasks, entries, now, settings.dailyReminderLeadMinutes, settings.monthlyReminderLeadMinutes, settings.yearlyReminderLeadMinutes) {
        val taskCount = allTasks.count { item ->
            !item.task.isCompleted && item.reminders.any { it.enabled } && item.task.startMinute?.let { reminderAtMillis(item.task.dateEpochDay, it, settings.dailyReminderLeadMinutes) >= now } == true
        }
        val eventCount = entries.count { event ->
            val minute = event.startMinute ?: return@count false
            val lead = when {
                event.repeatsYearly -> settings.yearlyReminderLeadMinutes
                event.repeatsMonthly -> settings.monthlyReminderLeadMinutes
                else -> settings.dailyReminderLeadMinutes
            }
            val activityAt = ReminderTimeCalculator.nextEventActivityAtMillis(
                event.dateEpochDay, minute, now, lead.toLong(), event.repeatsMonthly, event.repeatsYearly,
            )
            event.kind != 1 && activityAt?.let { ReminderTimeCalculator.scheduledReminderAtMillis(it, now, lead.toLong()) != null } == true
        }
        taskCount + eventCount
    }
    val remindersSummary = if (reminderCount == 0) stringResource(R.string.home_no_reminders)
        else stringResource(R.string.home_reminder_count, reminderCount)
    val selectedEntries = entries.filter {
        val lastDay = it.endDateEpochDay ?: it.dateEpochDay
        selectedDate.toEpochDay() in it.dateEpochDay..lastDay
    }
    val summary = DaySummary(
        completed = todayTasks.count { it.task.isCompleted },
        remaining = todayTasks.count { !it.task.isCompleted },
    )

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") { Reveal(0) { HomeHeader(now, settings, locale) } }
            item(key = "hero") { Reveal(1) { ProgressHero(summary, locale) } }
            item(key = "tiles") {
                Reveal(2) {
                    SettingsGroup {
                        SettingsRow(Icons.Rounded.Alarm, stringResource(R.string.home_next_alarm), subtitle = alarmSummary, onClick = onOpenAlarms)
                        GroupDivider()
                        SettingsRow(Icons.Rounded.NotificationsActive, stringResource(R.string.home_reminders), subtitle = remindersSummary, onClick = onOpenReminders)
                    }
                }
            }
            item(key = "calendar") {
                Reveal(3) {
                    val calendarModel = remember(selectedDate, settings.calendarType, settings.calendarViewMode, locale) {
                        if (settings.calendarViewMode == CalendarViewMode.WEEK) {
                            CalendarMath.week(selectedDate, settings.calendarType, locale.toLanguageTag())
                        } else {
                            CalendarMath.month(selectedDate, settings.calendarType, locale.toLanguageTag())
                        }
                    }
                    var expanded by rememberSaveable { mutableStateOf(true) }
                    TimaSurface(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionHeader(R.string.home_calendar_title, Modifier.weight(1f), actionLabel = R.string.home_see_calendar, onAction = onOpenCalendar)
                            IconButton(onClick = { expanded = !expanded }) {
                                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = stringResource(R.string.home_calendar_title))
                            }
                        }
                        AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                selectedDate = if (settings.calendarViewMode == CalendarViewMode.WEEK) selectedDate.minusWeeks(1)
                                    else CalendarMath.shiftMonth(selectedDate, -1, settings.calendarType, locale.toLanguageTag())
                            }) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                            }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(calendarModel.title, style = MaterialTheme.typography.titleSmall)
                                TextButton(onClick = { selectedDate = today }) { Text(stringResource(R.string.calendar_today)) }
                            }
                            IconButton(onClick = {
                                selectedDate = if (settings.calendarViewMode == CalendarViewMode.WEEK) selectedDate.plusWeeks(1)
                                    else CalendarMath.shiftMonth(selectedDate, 1, settings.calendarType, locale.toLanguageTag())
                            }) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                            }
                        }
                        if (settings.calendarViewMode == CalendarViewMode.WEEK) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(calendarModel.days.filterNotNull(), key = { it.date.toEpochDay() }) { day ->
                                    Column(
                                        Modifier.width(48.dp).clip(RoundedCornerShape(15.dp))
                                            .background(if (day.date == selectedDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                                            .clickable { selectedDate = day.date }.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(day.dayNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                                            color = if (day.date == selectedDate) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(6.dp)) {
                                            if (allTasks.any { it.task.dateEpochDay == day.date.toEpochDay() }) {
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                            }
                                            if (entries.any { day.date.toEpochDay() in it.dateEpochDay..(it.endDateEpochDay ?: it.dateEpochDay) }) {
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth()) {
                                calendarModel.weekdayLabels.forEach { label ->
                                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                calendarModel.days.chunked(7).forEach { week ->
                                    Row(Modifier.fillMaxWidth()) {
                                        week.forEach { day ->
                                            if (day == null) {
                                                Box(Modifier.weight(1f).aspectRatio(1.05f))
                                            } else {
                                                Column(
                                                    Modifier.weight(1f).aspectRatio(1.05f).padding(2.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(if (day.date == selectedDate) MaterialTheme.colorScheme.primary else Color.Transparent)
                                                        .clickable { selectedDate = day.date }
                                                        .padding(vertical = 3.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                ) {
                                                    Text(day.dayNumber, style = MaterialTheme.typography.labelMedium,
                                                        color = if (day.date == selectedDate) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.height(4.dp)) {
                                                        if (allTasks.any { it.task.dateEpochDay == day.date.toEpochDay() }) {
                                                            Box(Modifier.size(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                                        }
                                                        if (entries.any { day.date.toEpochDay() in it.dateEpochDay..(it.endDateEpochDay ?: it.dateEpochDay) }) {
                                                            Box(Modifier.size(3.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }
                        }
                    }
                    }
                }
            }
            item(key = "daily_tasks_header") {
                Reveal(4) { SectionHeader(R.string.home_daily_tasks, actionLabel = R.string.home_open_tasks, onAction = onOpenDaily) }
            }
            if (selectedTasks.isEmpty() && selectedEntries.isEmpty()) {
                item(key = "daily_empty") {
                    DashedEmptyState(Icons.Rounded.EventAvailable, R.string.home_no_daily_items)
                }
            }
            items(selectedTasks, key = { "task-${it.task.id}" }) { item ->
                HomeTaskRow(item, onToggle = { tasksViewModel.complete(item.task.id, !item.task.isCompleted) }, onOpen = onOpenDaily)
            }
            items(selectedEntries, key = { "entry-${it.id}" }) { entry -> HomeEntryRow(entry) }
        }

        var fabVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { delay(450); fabVisible = true }
        AnimatedVisibility(
            visible = fabVisible,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
        ) {
            ExtendedFloatingActionButton(
                onClick = onAddTask,
                shape = RoundedCornerShape(Radius.Medium),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.home_add_task), style = MaterialTheme.typography.labelLarge) },
            )
        }
    }
}

@Composable
private fun HomeTaskRow(item: TaskWithDetails, onToggle: () -> Unit, onOpen: () -> Unit) {
    TimaSurface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(Radius.Large), onClick = onOpen) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggle) {
                Icon(
                    if (item.task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (item.task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(item.task.title, style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (item.task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (item.task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                val time = item.task.startMinute?.let { "%02d:%02d".format(it / 60, it % 60) }
                if (time != null) Text(time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun HomeEntryRow(entry: EventEntity) {
    TimaSurface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(Radius.Large)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.title, style = MaterialTheme.typography.titleSmall)
                Text(stringResource(when (entry.kind) {
                    0 -> R.string.planner_event
                    1 -> R.string.planner_note
                    else -> R.string.planner_plan
                }), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            entry.startMinute?.let { Text("%02d:%02d".format(it / 60, it % 60), style = MaterialTheme.typography.labelMedium) }
        }
    }
}

private fun reminderAtMillis(epochDay: Long, startMinute: Int, leadMinutes: Int): Long {
    val activityAt = LocalDate.ofEpochDay(epochDay).atTime(startMinute / 60, startMinute % 60)
        .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    return ReminderTimeCalculator.scheduledReminderAtMillis(activityAt, System.currentTimeMillis(), leadMinutes.toLong()) ?: Long.MIN_VALUE
}

@Composable
private fun HomeHeader(now: Long, settings: AppSettings, locale: Locale) {
    val lang = locale.language
    val hour = remember(now) { Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY) }
    val greetingRes = when (DayPeriod.forHour(hour)) {
        DayPeriod.MORNING -> R.string.greeting_morning
        DayPeriod.AFTERNOON -> R.string.greeting_afternoon
        DayPeriod.EVENING -> R.string.greeting_evening
        DayPeriod.NIGHT -> R.string.greeting_night
    }
    val greeting = stringResource(greetingRes)
    val greetingLine = if (settings.userName.isBlank()) greeting
    else stringResource(R.string.greeting_with_name, greeting, settings.userName)
    val time = remember(now, lang, settings.use24Hour) { TimaDates.time(now, lang, settings.use24Hour) }
    val persian = remember(now, lang) { TimaDates.persian(now, lang) }
    val gregorian = remember(now, lang) { TimaDates.gregorian(now, lang) }
    val persianFirst = settings.calendarType == CalendarType.PERSIAN

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF2563EB), Color(0xFF173B91))))
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.07f),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width * 0.98f, size.height * 0.10f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.045f),
                    radius = size.minDimension * 0.48f,
                    center = Offset(size.width * 0.80f, size.height * 0.86f),
                )
            }
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TimaLogo(
                    size = 38.dp,
                    elevated = false,
                    plate = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))),
                    markTint = Color.White,
                    accent = Color(0xFFBFDBFE),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(greetingLine, style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.94f))
                    Text("TIMA", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.70f))
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                ) {
                    Text(stringResource(R.string.calendar_today), style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
            Text(time, style = MaterialTheme.typography.displaySmall, color = Color.White)
            DateLine(if (persianFirst) persian else gregorian, Color(0xFFBFDBFE), strong = true, inverse = true)
            DateLine(if (persianFirst) gregorian else persian, Color.White.copy(alpha = 0.65f), strong = false, inverse = true)
        }
    }
}

@Composable
private fun DateLine(text: String, dot: Color, strong: Boolean, inverse: Boolean = false) {
    Row(Modifier.padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(9.dp))
        Text(
            text,
            style = if (strong) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (inverse) Color.White.copy(alpha = if (strong) 0.96f else 0.76f)
                else if (strong) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProgressHero(summary: DaySummary, locale: Locale) {
    val progress by animateFloatAsState(summary.progress.coerceIn(0f, 1f), label = "dayProgress")
    TimaSurface(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    stringResource(R.string.home_today_progress),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    formatPercent(locale, summary.progress),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    formatNumber(locale, summary.completed) + " " + stringResource(R.string.home_completed) + " · " +
                        formatNumber(locale, summary.remaining) + " " + stringResource(R.string.home_remaining),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProgressRing(
                progress = progress,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                progressColor = MaterialTheme.colorScheme.primary,
                size = 72.dp,
                strokeWidth = 7.dp,
            ) {
                Text(
                    if (summary.total == 0) "—" else formatNumber(locale, summary.completed),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/**
 * Hourly timeline with a live "now" marker. [content] receives the hour height and is drawn over the
 * grid; Stage 2 places task blocks (including overlapping ones) there.
 */
@Composable
fun DayTimeline(
    nowMillis: Long,
    use24Hour: Boolean,
    locale: Locale,
    modifier: Modifier = Modifier,
    startHour: Int = 6,
    endHour: Int = 22,
    hourHeight: Dp = 52.dp,
    content: @Composable BoxScope.(hourHeight: Dp) -> Unit = {},
) {
    val lang = locale.language
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val nowHour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60f
    val labels = remember(lang, use24Hour) { (startHour..endHour).map { TimaDates.hourLabel(it, lang, use24Hour) } }
    val labelWidth = 64.dp

    Box(modifier.fillMaxWidth()) {
        Column {
            labels.forEach { label ->
                Row(Modifier.height(hourHeight), verticalAlignment = Alignment.Top) {
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.width(labelWidth).offset(y = (-9).dp),
                    )
                    HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                }
            }
        }
        Box(Modifier.padding(start = labelWidth).matchParentSize()) { content(hourHeight) }
        if (nowHour >= startHour && nowHour <= endHour) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = labelWidth - 5.dp)
                    .offset(y = hourHeight * (nowHour - startHour) - 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Box(Modifier.weight(1f).height(2.dp).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}
