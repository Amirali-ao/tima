package com.tima.app.ui.tasks

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.R
import com.tima.app.core.CalendarMath
import com.tima.app.core.LanguageManager
import com.tima.app.core.PlannerTime
import com.tima.app.data.db.CategoryEntity
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.Priority
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TasksScreen(
    viewModel: TasksViewModel,
    calendarType: CalendarType,
    onBackHome: () -> Unit = {},
    onOpenPlanLine: () -> Unit = {},
    initiallyOpenEditor: Boolean = false,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val language = LanguageManager.current().tag
    val locale = remember(language) { Locale.forLanguageTag(language) }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var showDone by remember { mutableStateOf(true) }
    var editor by remember { mutableStateOf(initiallyOpenEditor) }
    var editing by remember { mutableStateOf<TaskWithDetails?>(null) }
    var presetStartMinute by remember { mutableStateOf<Int?>(null) }
    var exactAllowed by remember { mutableStateOf(viewModel.canScheduleExactAlarms()) }
    var notificationsAllowed by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val all by viewModel.allTasks.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val day by remember(date) { viewModel.observeDay(date) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val visible = day.filter { (categoryId == null || it.task.categoryId == categoryId) && (showDone || !it.task.isCompleted) }
    val completed = day.count { it.task.isCompleted }
    val progress = if (day.isEmpty()) 0f else completed.toFloat() / day.size

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactAllowed = viewModel.canScheduleExactAlarms()
                notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                if (exactAllowed) viewModel.rescheduleAllTaskAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val exactPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        exactAllowed = viewModel.canScheduleExactAlarms()
        if (exactAllowed) viewModel.rescheduleAllTaskAlarms()
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsAllowed = it
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.tasks_title), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.tasks_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!initiallyOpenEditor) TextButton(onClick = onOpenPlanLine) {
                    Icon(Icons.Rounded.AccountTree, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.nav_plan_line))
                }
                TextButton(onClick = onBackHome) { Text(stringResource(R.string.nav_home)) }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF2563EB), Color(0xFF1D4ED8))))
                .padding(18.dp)
                .animateContentSize(tween(300)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(stringResource(R.string.tasks_daily_overview), style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.82f))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(completed.toString(), style = MaterialTheme.typography.displaySmall, color = Color.White)
                    Text(" / ${day.size} " + stringResource(R.string.tasks_completed), modifier = Modifier.padding(start = 8.dp, bottom = 8.dp), color = Color.White.copy(alpha = 0.88f))
                    Spacer(Modifier.weight(1f))
                    Text(if (day.isEmpty()) "—" else "${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.24f),
                )
                Text(
                    stringResource(R.string.tasks_remaining_overdue, day.size - completed,
                        all.count { it.task.dateEpochDay < LocalDate.now().toEpochDay() && !it.task.isCompleted }),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f),
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { date = date.minusDays(1) }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = null) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(CalendarMath.displayDate(date, calendarType, language), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { date = LocalDate.now() }) { Text(stringResource(R.string.calendar_today)) }
            }
            IconButton(onClick = { date = date.plusDays(1) }) { Icon(Icons.Rounded.ChevronRight, contentDescription = null) }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            items((-3L..3L).map { date.plusDays(it) }, key = { it.toEpochDay() }) { dayDate ->
                val label = dayDate.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
                val dayNum = CalendarMath.month(dayDate, calendarType, language).days.firstOrNull { it?.date == dayDate }?.dayNumber
                    ?: dayDate.dayOfMonth.toString()
                val selectedDay = dayDate == date
                Column(
                    Modifier.width(48.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (selectedDay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { date = dayDate }.padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall,
                        color = if (selectedDay) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(dayNum, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                        color = if (selectedDay) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = categoryId == null, onClick = { categoryId = null }, label = { Text(stringResource(R.string.tasks_all_categories)) })
            categories.forEach { category ->
                FilterChip(
                    selected = categoryId == category.id,
                    onClick = { categoryId = if (categoryId == category.id) null else category.id },
                    label = { Text(category.name) },
                )
            }
        }
        if (!exactAllowed || !notificationsAllowed) {
            Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.tasks_alarm_permissions), style = MaterialTheme.typography.titleSmall)
                    if (!exactAllowed) TextButton(onClick = { exactPermissionLauncher.launch(viewModel.exactAlarmSettingsIntent()) }) {
                        Text(stringResource(R.string.alarm_allow_exact))
                    }
                    if (!notificationsAllowed && Build.VERSION.SDK_INT >= 33) TextButton(onClick = {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }) { Text(stringResource(R.string.alarm_allow_notifications)) }
                }
            }
        }

        // Keep the task list directly under the category filters; don't leave a blank
        // timeline-sized gap before the user's active work.
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 10.dp),
        ) {
            Text(stringResource(R.string.tasks_active_tasks), style = MaterialTheme.typography.titleLarge)
            val activeTasks = all.filter { showDone || !it.task.isCompleted }
            activeTasks.forEach { item ->
                key(item.task.id) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 3 },
                    ) {
                        TaskCard(
                            item,
                            { viewModel.complete(item.task.id, !item.task.isCompleted) },
                            { editing = item; date = LocalDate.ofEpochDay(item.task.dateEpochDay); presetStartMinute = null; editor = true },
                            dateLabel = CalendarMath.displayDate(LocalDate.ofEpochDay(item.task.dateEpochDay), calendarType, language),
                        )
                    }
                }
            }
            if (activeTasks.isEmpty()) {
                Text(
                    stringResource(R.string.tasks_empty_day),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.tasks_timeline), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = { showDone = !showDone }) {
                Text(stringResource(if (showDone) R.string.tasks_hide_completed else R.string.tasks_show_completed))
            }
        }

        val timedTasksByHour = remember(visible) {
            visible.filter { it.task.startMinute != null }
                .groupBy { it.task.startMinute!! / 60 }
                .toSortedMap()
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
            Text(stringResource(R.string.tasks_am), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            val morningGroups = timedTasksByHour.filterKeys { it < 12 }
            if (morningGroups.isEmpty()) {
                Text(stringResource(R.string.tasks_empty_day_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                morningGroups.forEach { (hour, hourTasks) ->
                    HourSlot(
                        hour = hour, tasks = hourTasks,
                        onAdd = { presetStartMinute = hour * 60; editing = null; editor = true },
                        onToggle = { item -> viewModel.complete(item.task.id, !item.task.isCompleted) },
                        onEdit = { item -> editing = item; date = LocalDate.ofEpochDay(item.task.dateEpochDay); presetStartMinute = null; editor = true },
                        locale = locale,
                    )
                }
            }
            Text(stringResource(R.string.tasks_pm), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 6.dp))
            val eveningGroups = timedTasksByHour.filterKeys { it >= 12 }
            if (eveningGroups.isEmpty()) {
                Text(stringResource(R.string.tasks_empty_day_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                eveningGroups.forEach { (hour, hourTasks) ->
                    HourSlot(
                        hour = hour, tasks = hourTasks,
                        onAdd = { presetStartMinute = hour * 60; editing = null; editor = true },
                        onToggle = { item -> viewModel.complete(item.task.id, !item.task.isCompleted) },
                        onEdit = { item -> editing = item; date = LocalDate.ofEpochDay(item.task.dateEpochDay); presetStartMinute = null; editor = true },
                        locale = locale,
                    )
                }
            }
        }
        if (visible.isEmpty()) {
            Card(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.tasks_empty_day), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.tasks_empty_day_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Button(onClick = { editing = null; presetStartMinute = null; editor = true }, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Icon(Icons.Rounded.Add, null)
            Text("  " + stringResource(R.string.tasks_add))
        }
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text(stringResource(R.string.tasks_title)) },
            text = { Text(errorMessage.orEmpty()) },
            confirmButton = {
                TextButton(onClick = viewModel::clearError) { Text(stringResource(R.string.common_cancel)) }
            },
        )
    }

    AnimatedVisibility(
        visible = editor,
        enter = fadeIn(tween(180)) + slideInVertically(tween(260)) { it / 5 },
        exit = fadeOut(tween(120)) + slideOutVertically(tween(180)) { it / 6 },
    ) {
        TaskDialog(
            initial = editing,
            initialDate = date,
            presetStartMinute = presetStartMinute,
            categories = categories,
            calendarType = calendarType,
            language = language,
            onDismiss = { editor = false; editing = null; presetStartMinute = null },
            onSave = { title, description, selectedDate, start, end, priority, category, reminderEnabled, alarmEnabled, alarmMinute, message ->
                viewModel.save(
                    editing?.task?.id, title, description, editing?.task?.notes.orEmpty(),
                    selectedDate, start, end, priority, category, reminderEnabled, alarmEnabled, alarmMinute, message,
                )
                date = selectedDate
                editor = false
                editing = null
                presetStartMinute = null
            },
            onDelete = {
                editing?.let { viewModel.delete(it.task.id) }
                editor = false
                editing = null
                presetStartMinute = null
            },
        )
    }
}

@Composable
private fun HourTimeline(
    hours: IntRange,
    tasks: List<TaskWithDetails>,
    onAdd: (Int) -> Unit,
 ) {
    // A fixed-width 12-point timeline: only the surrounding Tasks list scrolls.
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        hours.forEach { hour ->
            val count = tasks.count { it.task.startMinute?.div(60) == hour }
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { onAdd(hour) }
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    (if (hour % 12 == 0) 12 else hour % 12).toString(),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    Modifier.size(5.dp).clip(CircleShape)
                        .background(if (count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                )
                if (count > 0) {
                    Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun HourSlot(
    hour: Int,
    tasks: List<TaskWithDetails>,
    onAdd: () -> Unit,
    onToggle: (TaskWithDetails) -> Unit,
    onEdit: (TaskWithDetails) -> Unit,
    locale: Locale,
) {
    val label = java.time.LocalTime.of(hour, 0).format(java.time.format.DateTimeFormatter.ofPattern("h a", locale))
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.width(60.dp).heightIn(min = 82.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Box(
                Modifier.padding(top = 9.dp).size(12.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            )
            Box(
                Modifier.padding(top = 6.dp).width(2.dp).height(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            tasks.forEach { item ->
                TaskCard(item, { onToggle(item) }, { onEdit(item) })
            }
            TextButton(onClick = onAdd, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                Text(stringResource(R.string.tasks_add_at_time), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun TaskCard(item: TaskWithDetails, toggle: () -> Unit, edit: () -> Unit, dateLabel: String? = null) {
    val task = item.task
    Card(
        Modifier.fillMaxWidth().animateContentSize(tween(300)).clickable(onClick = edit),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 2.dp),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = toggle, modifier = Modifier.size(38.dp)) {
                Icon(
                    if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = stringResource(if (task.isCompleted) R.string.planner_task_done else R.string.planner_task_open),
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                val detail = buildString {
                    task.startMinute?.let { append("%02d:%02d".format(it / 60, it % 60)) }
                    if (task.endMinute != null) {
                        if (isNotEmpty()) append(" – ")
                        append("%02d:%02d".format(task.endMinute / 60, task.endMinute % 60))
                    }
                    item.category?.let { category ->
                        if (isNotEmpty()) append(" · ")
                        append(category.name)
                    }
                }
                if (detail.isNotBlank()) Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (task.description.isNotBlank()) Text(task.description, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                if (dateLabel != null) Text(dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
            }
            if (item.alarms.any { it.enabled }) Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun TaskDialog(
    initial: TaskWithDetails?,
    initialDate: LocalDate,
    presetStartMinute: Int?,
    categories: List<CategoryEntity>,
    calendarType: CalendarType,
    language: String,
    onDismiss: () -> Unit,
    onSave: (String, String, LocalDate, Int?, Int?, Priority, Long?, Boolean, Boolean, Int?, String) -> Unit,
    onDelete: () -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.task?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.task?.description.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.task?.categoryId) }
    var priority by remember(initial) { mutableStateOf(Priority.fromValue(initial?.task?.priority ?: Priority.MEDIUM.value)) }
    var selectedDate by remember(initial, initialDate) {
        mutableStateOf(initial?.task?.dateEpochDay?.let(LocalDate::ofEpochDay) ?: initialDate)
    }
    var startText by remember(initial, presetStartMinute) {
        mutableStateOf(initial?.task?.startMinute?.let(PlannerTime::formatClock) ?: presetStartMinute?.let(PlannerTime::formatClock).orEmpty())
    }
    var endText by remember(initial) { mutableStateOf(initial?.task?.endMinute?.let(PlannerTime::formatClock).orEmpty()) }
    val existingAlarm = initial?.alarms?.firstOrNull()
    var reminderEnabled by remember(initial) { mutableStateOf(initial?.reminders?.any { it.enabled } ?: true) }
    var alarmEnabled by remember(initial) { mutableStateOf(existingAlarm?.enabled == true) }
    var alarmTime by remember(initial, presetStartMinute) {
        mutableStateOf(existingAlarm?.let { "%02d:%02d".format(it.hour, it.minute) }
            ?: presetStartMinute?.let(PlannerTime::formatClock)
            ?: initial?.task?.startMinute?.let(PlannerTime::formatClock)
            ?: "08:00")
    }
    var alarmMessage by remember(initial) { mutableStateOf(existingAlarm?.label?.takeUnless { it == initial?.task?.title }.orEmpty()) }
    var showCalendar by remember { mutableStateOf(false) }
    val start = PlannerTime.parseClock(startText)
    val end = PlannerTime.parseClock(endText)
    val alarm = PlannerTime.parseClock(alarmTime)
    val timeValid = (startText.isBlank() || start != null) && (endText.isBlank() || end != null) &&
        PlannerTime.isValidRange(start, end) && (!alarmEnabled || alarm != null)
    val titleValid = title.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.tasks_new else R.string.tasks_edit)) },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it.take(80) },
                    label = { Text(stringResource(R.string.tasks_name)) }, singleLine = true,
                    isError = !titleValid && title.isNotEmpty(), modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it.take(500) },
                    label = { Text(stringResource(R.string.tasks_description)) }, minLines = 2, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(onClick = { showCalendar = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(CalendarMath.displayDate(selectedDate, calendarType, language))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(startText, { startText = it.take(5) }, label = { Text(stringResource(R.string.tasks_start_time)) }, placeholder = { Text("09:00") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(endText, { endText = it.take(5) }, label = { Text(stringResource(R.string.tasks_end_time)) }, placeholder = { Text("10:00") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                if (!timeValid) Text(stringResource(R.string.tasks_invalid_time), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.planner_category), style = MaterialTheme.typography.labelMedium)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { item ->
                        FilterChip(selected = category == item.id, onClick = { category = item.id }, label = { Text(item.name) })
                    }
                }
                Text(stringResource(R.string.planner_priority), style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(Priority.HIGH, Priority.MEDIUM, Priority.LOW).forEach { value ->
                        FilterChip(selected = priority == value, onClick = { priority = value },
                            label = { Text(stringResource(when (value) {
                                Priority.HIGH -> R.string.priority_high
                                Priority.MEDIUM -> R.string.priority_medium
                                else -> R.string.priority_low
                            })) })
                    }
                }
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.tasks_reminder_enabled), Modifier.weight(1f))
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.tasks_task_alarm), Modifier.weight(1f).padding(start = 8.dp))
                    Switch(checked = alarmEnabled, onCheckedChange = {
                        alarmEnabled = it
                        if (it && alarmTime.isBlank()) alarmTime = startText.ifBlank { "08:00" }
                    })
                }
                if (alarmEnabled) {
                    OutlinedTextField(alarmTime, { alarmTime = it.take(5) }, label = { Text(stringResource(R.string.tasks_alarm_time)) }, placeholder = { Text("08:30") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(alarmMessage, { alarmMessage = it.take(120) }, label = { Text(stringResource(R.string.tasks_alarm_message)) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (titleValid && timeValid) onSave(title, description, selectedDate, start, end, priority, category, reminderEnabled, alarmEnabled, alarm, alarmMessage) },
                enabled = titleValid && timeValid,
            ) { Text(stringResource(R.string.tasks_save)) }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = onDelete) { Text(stringResource(R.string.tasks_delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.tasks_cancel)) }
            }
        },
    )
    if (showCalendar) {
        TaskDateCalendarDialog(selectedDate, calendarType, language, onDismiss = { showCalendar = false }, onSelect = {
            selectedDate = it
            showCalendar = false
        })
    }
}

@Composable
private fun TaskDateCalendarDialog(
    selectedDate: LocalDate,
    calendarType: CalendarType,
    language: String,
    onDismiss: () -> Unit,
    onSelect: (LocalDate) -> Unit,
) {
    var anchor by remember(selectedDate) { mutableStateOf(selectedDate) }
    val month = remember(anchor, calendarType, language) { CalendarMath.month(anchor, calendarType, language) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(month.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { anchor = CalendarMath.shiftMonth(anchor, -1, calendarType, language) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { anchor = CalendarMath.shiftMonth(anchor, 1, calendarType, language) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
                Row {
                    month.weekdayLabels.forEach { label ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(label, style = MaterialTheme.typography.labelSmall) }
                    }
                }
                month.days.chunked(7).forEach { week ->
                    Row {
                        week.forEach { day ->
                            if (day == null) Box(Modifier.weight(1f).aspectRatio(1f))
                            else {
                                val chosen = day.date == selectedDate
                                Box(
                                    Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                                        .clip(CircleShape)
                                        .background(if (chosen) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                        .clickable { onSelect(day.date) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(day.dayNumber, color = if (chosen) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSelect(LocalDate.now()) }) { Text(stringResource(R.string.calendar_today)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.tasks_cancel)) } },
    )
}
