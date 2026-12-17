@file:OptIn(ExperimentalMaterial3Api::class)

package com.tima.app.ui.home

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
import com.tima.app.domain.model.ThemeMode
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
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(key = "header") { Reveal(0) { HomeHeader(now, settings, locale) } }
            item(key = "hero") { Reveal(1) { ProgressHero(summary, locale) } }
            item(key = "tiles") {
                Reveal(2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        InfoTile(Modifier.weight(1f), Icons.Rounded.Alarm, R.string.home_next_alarm, alarmSummary, onOpenAlarms)
                        InfoTile(Modifier.weight(1f), Icons.Rounded.NotificationsActive, R.string.home_reminders, remindersSummary, onOpenReminders)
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(R.string.home_calendar_title, actionLabel = R.string.home_see_calendar, onAction = onOpenCalendar)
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
                                            .background(if (day.date == selectedDate) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
                                            .clickable { selectedDate = day.date }.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(day.dayNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                                            color = if (day.date == selectedDate) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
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
                                                        .background(if (day.date == selectedDate) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                                        .clickable { selectedDate = day.date }
                                                        .padding(vertical = 3.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                ) {
                                                    Text(day.dayNumber, style = MaterialTheme.typography.labelMedium,
                                                        color = if (day.date == selectedDate) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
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
            item(key = "daily_tasks_header") {
                Reveal(4) { SectionHeader(R.string.home_daily_tasks, actionLabel = R.string.home_open_tasks, onAction = onOpenDaily) }
            }
            if (selectedTasks.isEmpty() && selectedEntries.isEmpty()) {
                item(key = "daily_empty") {
                    Text(stringResource(R.string.home_no_daily_items), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(selectedTasks, key = { "task-\${it.task.id}" }) { item ->
                HomeTaskRow(item, onToggle = { tasksViewModel.complete(item.task.id, !item.task.isCompleted) }, onOpen = onOpenDaily)
            }
            items(selectedEntries, key = { "entry-\${it.id}" }) { entry -> HomeEntryRow(entry) }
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
                Text(item.task.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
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

    Column {
        val logoPlate = when (settings.themeMode) {
            ThemeMode.SAKURA -> Brush.linearGradient(listOf(Color(0xFFF3B8CE), Color(0xFFB83280)))
            ThemeMode.CHRISTMAS -> Brush.linearGradient(listOf(Color(0xFF2E8B57), Color(0xFF0F4930)))
            else -> Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)))
        }
        val logoMark = if (settings.themeMode == ThemeMode.SAKURA) Color(0xFF6B2044) else Color.White
        val logoAccent = when (settings.themeMode) {
            ThemeMode.SAKURA -> Color(0xFFFFDCE9)
            ThemeMode.CHRISTMAS -> Color(0xFFFFD166)
            else -> Color(0xFF93C5FD)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TimaLogo(size = 36.dp, elevated = false, plate = logoPlate, markTint = logoMark, accent = logoAccent)
            Spacer(Modifier.width(12.dp))
            Text(greetingLine, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(12.dp))
        Text(time, style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(4.dp))
        DateLine(if (persianFirst) persian else gregorian, MaterialTheme.colorScheme.primary, strong = true)
        DateLine(if (persianFirst) gregorian else persian, MaterialTheme.colorScheme.tertiary, strong = false)
    }
}

@Composable
private fun DateLine(text: String, dot: Color, strong: Boolean) {
    Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(10.dp))
        Text(
            text,
            style = if (strong) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = if (strong) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProgressHero(summary: DaySummary, locale: Locale) {
    val shape = RoundedCornerShape(Radius.XLarge)
    val gradient = TimaTheme.extras.heroGradient
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(14.dp, shape, ambientColor = MaterialTheme.colorScheme.primary, spotColor = MaterialTheme.colorScheme.primary)
            .clip(shape)
            .background(Brush.linearGradient(gradient))
            .drawBehind {
                drawCircle(Color.White.copy(alpha = 0.08f), size.minDimension * 0.62f, Offset(size.width * 0.96f, size.height * 0.02f))
                drawCircle(Color.White.copy(alpha = 0.06f), size.minDimension * 0.4f, Offset(size.width * 0.35f, size.height * 1.08f))
            }
            .padding(22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProgressRing(
            progress = summary.progress,
            trackColor = Color.White.copy(alpha = 0.22f),
            progressColor = Color.White,
            size = 116.dp,
            strokeWidth = 11.dp,
        ) {
            Text(
                if (summary.total == 0) "—" else formatPercent(locale, summary.progress),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
            )
        }
        Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.home_today_progress),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.88f),
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroStat(Modifier.weight(1f), formatNumber(locale, summary.completed), R.string.home_completed)
                HeroStat(Modifier.weight(1f), formatNumber(locale, summary.remaining), R.string.home_remaining)
            }
        }
    }
}

@Composable
private fun HeroStat(modifier: Modifier, value: String, @StringRes label: Int) {
    Column(
        modifier
            .clip(RoundedCornerShape(Radius.Medium))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f), maxLines = 1)
    }
}

@Composable
private fun InfoTile(
    modifier: Modifier,
    icon: ImageVector,
    @StringRes title: Int,
    value: String,
    onClick: () -> Unit,
) {
    TimaSurface(modifier, shape = RoundedCornerShape(Radius.Large), onClick = onClick) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            IconChip(icon, size = 38.dp)
            Spacer(Modifier.height(14.dp))
            Text(stringResource(title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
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
