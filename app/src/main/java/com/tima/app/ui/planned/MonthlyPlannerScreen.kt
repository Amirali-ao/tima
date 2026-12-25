package com.tima.app.ui.planned

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.R
import com.tima.app.ui.components.TimaAnimatedIcon
import com.tima.app.ui.components.TimaIconKind
import com.tima.app.core.CalendarMath
import com.tima.app.core.CalendarEvents
import com.tima.app.core.LanguageManager
import com.tima.app.core.PlannerTime
import com.tima.app.data.db.CategoryEntity
import com.tima.app.data.db.EventEntity
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.CalendarViewMode
import com.tima.app.domain.model.Priority
import com.tima.app.domain.model.TaskTextLimits
import com.tima.app.data.db.TaskWithDetails
import java.time.LocalDate

@Composable
fun MonthlyPlannerScreen(
    settingsCalendar: CalendarType,
    onCalendarTypeChange: (CalendarType) -> Unit,
    calendarViewMode: CalendarViewMode,
    onCalendarViewModeChange: (CalendarViewMode) -> Unit,
    viewModel: PlannerViewModel,
    modifier: Modifier = Modifier,
    onOpenYearlyEvents: () -> Unit = {},
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var monthAnchor by remember { mutableStateOf(LocalDate.now()) }
    var editing by remember { mutableStateOf<EventEntity?>(null) }
    var editingTask by remember { mutableStateOf<TaskWithDetails?>(null) }
    var showTaskEditor by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val entries by viewModel.allEntries.collectAsStateWithLifecycle()
    val language = LanguageManager.current().tag
    val month = remember(monthAnchor, settingsCalendar, language) {
        CalendarMath.month(monthAnchor, settingsCalendar, language)
    }
    val calendarModel = remember(selectedDate, month, calendarViewMode, settingsCalendar, language) {
        if (calendarViewMode == CalendarViewMode.WEEK) CalendarMath.week(selectedDate, settingsCalendar, language) else month
    }
    val calendarDays = calendarModel.days
    var taskStatusFilter by rememberSaveable { mutableStateOf(0) } // 0 all, 1 open, 2 completed
    var taskSortMode by rememberSaveable { mutableStateOf(0) } // 0 time, 1 priority, 2 title
    var categoryFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    val dayTasks: List<TaskWithDetails> = tasks.filter { item: TaskWithDetails ->
        item.task.dateEpochDay == selectedDate.toEpochDay() &&
            (categoryFilter == null || item.task.categoryId == categoryFilter) &&
            when (taskStatusFilter) {
                1 -> !item.task.isCompleted
                2 -> item.task.isCompleted
                else -> true
            }
    }.let { filtered: List<TaskWithDetails> ->
        when (taskSortMode) {
            1 -> filtered.sortedBy { it.task.priority }
            2 -> filtered.sortedBy { it.task.title.lowercase() }
            else -> filtered.sortedWith(compareBy<TaskWithDetails> { it.task.startMinute ?: Int.MAX_VALUE }.thenBy { it.task.title.lowercase() })
        }
    }
    val dayEntries = entries.filter { selectedDate.toEpochDay() in it.dateEpochDay..(it.endDateEpochDay ?: it.dateEpochDay) }
        .sortedWith(compareBy<EventEntity> { it.startMinute ?: -1 }.thenBy { it.title.lowercase() })

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TimaAnimatedIcon(TimaIconKind.CALENDAR, selected = true, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.screen_month),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onOpenYearlyEvents) {
                Text(stringResource(R.string.year_events_open))
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = settingsCalendar == CalendarType.GREGORIAN,
                onClick = { onCalendarTypeChange(CalendarType.GREGORIAN) },
                label = { Text(stringResource(R.string.calendar_gregorian)) },
            )
            FilterChip(
                selected = settingsCalendar == CalendarType.PERSIAN,
                onClick = { onCalendarTypeChange(CalendarType.PERSIAN) },
                label = { Text(stringResource(R.string.calendar_persian)) },
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = calendarViewMode == CalendarViewMode.MONTH, onClick = { monthAnchor = CalendarMath.month(selectedDate, settingsCalendar, language).days.firstOrNull { it != null }?.date ?: selectedDate; onCalendarViewModeChange(CalendarViewMode.MONTH) }, label = { Text(stringResource(R.string.calendar_view_month)) })
            FilterChip(selected = calendarViewMode == CalendarViewMode.WEEK, onClick = { onCalendarViewModeChange(CalendarViewMode.WEEK) }, label = { Text(stringResource(R.string.calendar_view_week)) })
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = {
                if (calendarViewMode == CalendarViewMode.WEEK) selectedDate = selectedDate.minusWeeks(1) else {
                    monthAnchor = CalendarMath.shiftMonth(monthAnchor, -1, settingsCalendar, language)
                    selectedDate = monthAnchor
                }
            }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = stringResource(R.string.calendar_previous_month)) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(calendarModel.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { selectedDate = LocalDate.now(); monthAnchor = LocalDate.now().withDayOfMonth(1) }) {
                    Text(stringResource(R.string.calendar_today))
                }
            }
            IconButton(onClick = {
                if (calendarViewMode == CalendarViewMode.WEEK) selectedDate = selectedDate.plusWeeks(1) else {
                    monthAnchor = CalendarMath.shiftMonth(monthAnchor, 1, settingsCalendar, language)
                    selectedDate = monthAnchor
                }
            }) { Icon(Icons.Rounded.ChevronRight, contentDescription = stringResource(R.string.calendar_next_month)) }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            month.weekdayLabels.forEach { label ->
                Box(Modifier.weight(1f).padding(vertical = 5.dp), contentAlignment = Alignment.Center) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth()
                .height((calendarDays.size / 7 * 52).dp)
                .padding(horizontal = 8.dp)
                .animateContentSize(spring(stiffness = 460f)),
            userScrollEnabled = false,
        ) {
            items(calendarDays) { day ->
                if (day == null) {
                    Box(Modifier.padding(2.dp).fillMaxWidth().height(48.dp))
                } else {
                    val hasTasks = tasks.any { it.task.dateEpochDay == day.date.toEpochDay() }
                    val hasEntries = entries.any { day.date.toEpochDay() in it.dateEpochDay..(it.endDateEpochDay ?: it.dateEpochDay) }
                    val selected = selectedDate == day.date
                    val today = day.date == LocalDate.now()
                    val dayShape = RoundedCornerShape(12.dp)
                    Column(
                        Modifier.padding(2.dp).fillMaxWidth().height(48.dp).clip(dayShape)
                            .then(if (today) Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, dayShape) else Modifier)
                            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else if (today) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable {
                                selectedDate = day.date
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(day.dayNumber, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(6.dp)) {
                            if (hasTasks) Box(Modifier.size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            if (hasEntries) Box(Modifier.size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
                        }
                    }
                }
            }
        }
        val calendarEvents = remember(selectedDate, settingsCalendar, language) {
            CalendarEvents.forDate(selectedDate, settingsCalendar, language)
        }
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
                .animateContentSize(spring(stiffness = 500f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(26.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.calendar_events), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (calendarEvents.isEmpty()) {
                    Text(stringResource(R.string.calendar_events_empty), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                } else {
                    calendarEvents.forEach { event ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(
                                if (event.isPublicHoliday) MaterialTheme.colorScheme.error else if (event.isCultural) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            ))
                            Column(Modifier.weight(1f)) {
                                Text(if (language.startsWith("fa")) event.persianTitle else event.englishTitle, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    stringResource(if (event.isPublicHoliday) R.string.calendar_event_public_holiday else if (event.isCultural) R.string.calendar_event_cultural else R.string.calendar_event_observance),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(selected = categoryFilter == null, onClick = { categoryFilter = null }, label = { Text(stringResource(R.string.tasks_all_categories)) })
            categories.forEach { category ->
                FilterChip(
                    selected = categoryFilter == category.id,
                    onClick = { categoryFilter = if (categoryFilter == category.id) null else category.id },
                    label = { Text(category.name) },
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(R.string.planner_filter_all, R.string.planner_filter_open, R.string.planner_filter_completed).forEachIndexed { index, label ->
                FilterChip(selected = taskStatusFilter == index, onClick = { taskStatusFilter = index }, label = { Text(stringResource(label)) })
            }
            Spacer(Modifier.weight(1f))
            var sortExpanded by remember { mutableStateOf(false) }
            Box {
                TextButton(onClick = { sortExpanded = true }) {
                    Text(stringResource(when (taskSortMode) { 1 -> R.string.planner_sort_priority; 2 -> R.string.planner_sort_title; else -> R.string.planner_sort_time }))
                }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                    listOf(R.string.planner_sort_time, R.string.planner_sort_priority, R.string.planner_sort_title).forEachIndexed { index, label ->
                        DropdownMenuItem(text = { Text(stringResource(label)) }, onClick = { taskSortMode = index; sortExpanded = false })
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(CalendarMath.displayDate(selectedDate, settingsCalendar, language), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.planner_day_summary, dayTasks.size, dayEntries.size), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { editingTask = null; showTaskEditor = true }) {
                    Text(stringResource(R.string.planner_add_task))
                }
                Button(onClick = { editing = null; showEditor = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text(stringResource(R.string.planner_add_entry))
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (dayTasks.isEmpty() && dayEntries.isEmpty()) {
                Text(stringResource(R.string.planner_empty_day), modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (dayTasks.isNotEmpty()) {
                Text(
                    stringResource(R.string.planner_day_tasks),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                )
                dayTasks.forEach { task ->
                    PlannerTaskCard(
                        task,
                        onEdit = { editingTask = task; showTaskEditor = true },
                        onToggle = { viewModel.setTaskCompleted(task.task.id, !task.task.isCompleted) },
                    )
                }
            }
            if (dayEntries.isNotEmpty()) {
                Text(
                    stringResource(R.string.planner_day_events),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                )
                dayEntries.forEach { entry ->
                    PlannerEntryCard(entry, onEdit = { editing = entry; showEditor = true }, onDelete = { viewModel.deleteEntry(entry.id) })
                }
            }
        }
    }

    if (showTaskEditor) {
        PlannerTaskDialog(
            initial = editingTask,
            categories = categories,
            onDismiss = { showTaskEditor = false; editingTask = null },
            onSave = { title, description, startMinute, endMinute, priority, categoryId, reminderEnabled, alarmEnabled, alarmHour, alarmMinute ->
                viewModel.saveTask(editingTask, title, description, selectedDate, startMinute, endMinute, priority, categoryId, reminderEnabled, alarmEnabled, alarmHour, alarmMinute)
                showTaskEditor = false
                editingTask = null
            },
            onCreateCategory = { name -> viewModel.addCategory(name, 0xFF2563EB.toInt()) },
            onDelete = { editingTask?.let { viewModel.deleteTask(it.task.id) }; showTaskEditor = false; editingTask = null },
        )
    }

    if (showEditor) {
        PlannerEntryDialog(
            initial = editing,
            onDismiss = { showEditor = false; editing = null },
            onSave = { title, notes, kind, startMinute, endMinute, repeatsMonthly, repeatsYearly ->
                viewModel.saveEntry(editing?.id, title, notes, selectedDate, kind, startMinute, endMinute, repeatsMonthly, repeatsYearly)
                showEditor = false
                editing = null
            },
            onDelete = { editing?.let { viewModel.deleteEntry(it.id) }; showEditor = false; editing = null },
        )
    }
}

@Composable
private fun PlannerTaskCard(task: TaskWithDetails, onEdit: () -> Unit, onToggle: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().animateContentSize(spring(stiffness = 500f)).clickable(onClick = onEdit),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggle) {
                Icon(if (task.task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = stringResource(if (task.task.isCompleted) R.string.planner_task_done else R.string.planner_task_open))
            }
            Column(Modifier.padding(start = 6.dp).weight(1f)) {
                Text(task.task.title, style = MaterialTheme.typography.titleSmall)
                Text(stringResource(if (task.task.isCompleted) R.string.planner_task_done else R.string.planner_task_open), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PlannerTaskDialog(
    initial: TaskWithDetails?,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, Int?, Int?, Priority, Long?, Boolean, Boolean, Int?, Int?) -> Unit,
    onCreateCategory: (String) -> Unit,
    onDelete: () -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.task?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.task?.description.orEmpty()) }
    var startTime by remember(initial) { mutableStateOf(initial?.task?.startMinute?.let(PlannerTime::formatClock).orEmpty()) }
    var endTime by remember(initial) { mutableStateOf(initial?.task?.endMinute?.let(PlannerTime::formatClock).orEmpty()) }
    var priority by remember(initial) { mutableStateOf(Priority.fromValue(initial?.task?.priority ?: Priority.MEDIUM.value)) }
    var categoryId by remember(initial) { mutableStateOf(initial?.task?.categoryId) }
    var categoryMenu by remember { mutableStateOf(false) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var customSubject by remember { mutableStateOf("") }
    var pendingSubject by remember { mutableStateOf<String?>(null) }
    var subjectError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(categories, pendingSubject) {
        pendingSubject?.let { name ->
            categories.firstOrNull { it.name.equals(name, ignoreCase = true) && it.defaultKey == null }?.let { created ->
                categoryId = created.id
                pendingSubject = null
            }
        }
    }
    var reminderEnabled by remember(initial) { mutableStateOf(initial?.reminders?.any { it.enabled } ?: true) }
    var alarmEnabled by remember(initial) { mutableStateOf(initial?.alarms?.any { it.enabled } ?: false) }
    var alarmTime by remember(initial) { mutableStateOf(initial?.alarms?.firstOrNull { it.enabled }?.let { "%02d:%02d".format(it.hour, it.minute) } ?: initial?.task?.startMinute?.let(PlannerTime::formatClock).orEmpty()) }
    val startMinute = PlannerTime.parseClock(startTime)
    val endMinute = PlannerTime.parseClock(endTime)
    val timeFieldsValid = (startTime.isBlank() || startMinute != null) && (endTime.isBlank() || endMinute != null) && PlannerTime.isValidRange(startMinute, endMinute)
    val selectedCategory = categories.firstOrNull { it.id == categoryId }
    val subjectEmptyMessage = stringResource(R.string.tasks_subject_empty)
    val subjectDuplicateMessage = stringResource(R.string.tasks_subject_duplicate)
    val duplicateSubject = TaskTextLimits.isDuplicateSubject(customSubject, categories.map { it.name })
    val alarmMinuteOfDay = PlannerTime.parseClock(alarmTime)
    val alarmTimeValid = !alarmEnabled || alarmMinuteOfDay != null
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 6.dp,
        title = { Text(stringResource(if (initial == null) R.string.planner_new_task else R.string.planner_edit_task), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = TaskTextLimits.taskName(it) }, label = { Text(stringResource(R.string.planner_title)) }, singleLine = true,
                    supportingText = { Text("${title.length}/1200", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End) })
                OutlinedTextField(description, { description = TaskTextLimits.description(it) }, label = { Text(stringResource(R.string.planner_description)) }, minLines = 3,
                    supportingText = { Text("${description.length}/20000", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End) })
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.planner_category), style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                    FilledTonalIconButton(onClick = { customSubject = ""; subjectError = null; showSubjectDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.tasks_add_custom_subject))
                    }
                }
                Box {
                    TextButton(onClick = { categoryMenu = true }) { Text(selectedCategory?.name ?: stringResource(R.string.planner_no_category)) }
                    DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                        DropdownMenuItem(text = { Text(stringResource(R.string.planner_no_category)) }, onClick = { categoryId = null; categoryMenu = false })
                        categories.filterNot { it.defaultKey == "other" }.forEach { category -> DropdownMenuItem(text = { Text(category.name) }, onClick = { categoryId = category.id; categoryMenu = false }) }
                    }
                }
                Text(stringResource(R.string.planner_priority), style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(Priority.HIGH, Priority.MEDIUM, Priority.LOW).forEach { value ->
                        val lightPalette = MaterialTheme.colorScheme.background.luminance() > 0.5f
                        val priorityColor = when (value) {
                            Priority.HIGH -> if (lightPalette) Color(0xFFC62828) else Color(0xFFFF6B6B)
                            Priority.MEDIUM -> if (lightPalette) Color(0xFF7A5A00) else Color(0xFFFFD54F)
                            Priority.LOW -> if (lightPalette) Color(0xFF2E7D32) else Color(0xFF66BB6A)
                            else -> MaterialTheme.colorScheme.primary
                        }
                        FilterChip(selected = priority == value, onClick = { priority = value },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = priorityColor.copy(alpha = 0.18f), selectedLabelColor = priorityColor),
                            leadingIcon = { Box(Modifier.size(8.dp).clip(CircleShape).background(priorityColor)) },
                            label = { Text(stringResource(when (value) { Priority.HIGH -> R.string.priority_high; Priority.MEDIUM -> R.string.priority_medium; else -> R.string.priority_low })) })
                    }
                }
                OutlinedTextField(startTime, { startTime = it.take(5) }, label = { Text(stringResource(R.string.planner_start_time)) }, placeholder = { Text("09:30") }, singleLine = true)
                OutlinedTextField(endTime, { endTime = it.take(5) }, label = { Text(stringResource(R.string.planner_end_time)) }, placeholder = { Text("10:30") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.tasks_reminder_enabled), Modifier.weight(1f))
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.alarm_task_toggle), Modifier.weight(1f))
                    Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                }
                if (alarmEnabled) OutlinedTextField(alarmTime, { alarmTime = it.take(5) }, label = { Text(stringResource(R.string.alarm_time)) }, placeholder = { Text("08:30") }, singleLine = true)
                if (!timeFieldsValid || !alarmTimeValid) Text(stringResource(R.string.planner_invalid_time), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { if (title.isNotBlank() && timeFieldsValid) onSave(title, description, startMinute, endMinute, priority, categoryId, reminderEnabled, alarmEnabled, alarmMinuteOfDay?.div(60), alarmMinuteOfDay?.rem(60)) }, enabled = title.isNotBlank() && timeFieldsValid && alarmTimeValid) { Text(stringResource(R.string.common_save)) } },
        dismissButton = { Row { if (initial != null) TextButton(onClick = onDelete) { Text(stringResource(R.string.common_delete)) }; TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } } },
    )
    if (showSubjectDialog) {
        val normalized = customSubject.trim()
        AlertDialog(
            onDismissRequest = { showSubjectDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            title = { Text(stringResource(R.string.tasks_add_custom_subject)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = customSubject,
                        onValueChange = { customSubject = TaskTextLimits.customSubject(it); subjectError = null },
                        label = { Text(stringResource(R.string.tasks_custom_subject_name)) },
                        singleLine = true,
                        supportingText = { Text("${customSubject.length}/1200", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (subjectError != null) Text(subjectError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    else if (duplicateSubject) Text(subjectDuplicateMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        normalized.isEmpty() -> subjectError = subjectEmptyMessage
                        duplicateSubject -> subjectError = subjectDuplicateMessage
                        else -> {
                            pendingSubject = normalized
                            onCreateCategory(normalized)
                            showSubjectDialog = false
                        }
                    }
                }) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showSubjectDialog = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

@Composable
private fun PlannerEntryCard(entry: EventEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().animateContentSize(spring(stiffness = 500f)).clickable(onClick = onEdit),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(entry.title, style = MaterialTheme.typography.titleSmall)
                Text(stringResource(when (entry.kind) { 1 -> R.string.planner_note; 2 -> R.string.planner_plan; else -> R.string.planner_event }), style = MaterialTheme.typography.bodySmall)
                val start = entry.startMinute?.let(PlannerTime::formatClock)
                val end = entry.endMinute?.let(PlannerTime::formatClock)
                val timeLabel = when {
                    start == null -> stringResource(R.string.planner_all_day)
                    end == null -> start
                    else -> stringResource(R.string.planner_time_range, start, end)
                }
                Text(timeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (entry.notes.isNotBlank()) Text(entry.notes, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
            TextButton(onClick = onDelete) { Text(stringResource(R.string.common_delete)) }
        }
    }
}

@Composable
private fun PlannerEntryDialog(
    initial: EventEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int?, Int?, Boolean, Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var kind by remember(initial) { mutableStateOf(initial?.kind ?: 0) }
    var startTime by remember(initial) { mutableStateOf(initial?.startMinute?.let(PlannerTime::formatClock).orEmpty()) }
    var endTime by remember(initial) { mutableStateOf(initial?.endMinute?.let(PlannerTime::formatClock).orEmpty()) }
    var repeatsMonthly by remember(initial) { mutableStateOf(initial?.repeatsMonthly == true) }
    var repeatsYearly by remember(initial) { mutableStateOf(initial?.repeatsYearly == true) }
    val startMinute = PlannerTime.parseClock(startTime)
    val endMinute = PlannerTime.parseClock(endTime)
    val timeFieldsValid = (startTime.isBlank() || startMinute != null) &&
        (endTime.isBlank() || endMinute != null) &&
        PlannerTime.isValidRange(startMinute, endMinute)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.planner_new_entry else R.string.planner_edit_entry)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it.take(100) }, label = { Text(stringResource(R.string.planner_title)) }, singleLine = true)
                OutlinedTextField(notes, { notes = it.take(500) }, label = { Text(stringResource(R.string.planner_notes)) }, minLines = 2)
                OutlinedTextField(startTime, { startTime = it.take(5) }, label = { Text(stringResource(R.string.planner_start_time)) }, placeholder = { Text("09:30") }, singleLine = true)
                OutlinedTextField(endTime, { endTime = it.take(5) }, label = { Text(stringResource(R.string.planner_end_time)) }, placeholder = { Text("10:30") }, singleLine = true)
                if (!timeFieldsValid) Text(stringResource(R.string.planner_invalid_time), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.planner_repeat_monthly), Modifier.weight(1f))
                    Switch(checked = repeatsMonthly, onCheckedChange = { repeatsMonthly = it; if (it) repeatsYearly = false })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.planner_repeat_yearly), Modifier.weight(1f))
                    Switch(checked = repeatsYearly, onCheckedChange = { repeatsYearly = it; if (it) repeatsMonthly = false })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0, 1, 2).forEach { value ->
                        FilterChip(
                            selected = kind == value,
                            onClick = { kind = value },
                            label = { Text(stringResource(when (value) { 1 -> R.string.planner_note; 2 -> R.string.planner_plan; else -> R.string.planner_event })) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && timeFieldsValid) onSave(title, notes, kind, startMinute, endMinute, repeatsMonthly, repeatsYearly) },
                enabled = title.isNotBlank() && timeFieldsValid,
            ) {
                Text(stringResource(R.string.common_save))
            }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = onDelete) { Text(stringResource(R.string.common_delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
            }
        },
    )
}

