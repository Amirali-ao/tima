package com.tima.app.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.data.db.CategoryEntity
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.domain.model.Priority
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TasksScreen(viewModel: TasksViewModel, onBackHome: () -> Unit = {}) {
    var date by remember { mutableStateOf(LocalDate.now()) }
    var categoryId by remember { mutableStateOf<Long?>(null) }
    var showDone by remember { mutableStateOf(false) }
    var editor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TaskWithDetails?>(null) }
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val all by viewModel.allTasks.collectAsStateWithLifecycle()
    val day by remember(date) { viewModel.observeDay(date) }.collectAsState(initial = emptyList())
    val visible = day.filter { (categoryId == null || it.task.categoryId == categoryId) && (showDone || !it.task.isCompleted) }
    val completed = day.count { it.task.isCompleted }
    val progress = if (day.isEmpty()) 0f else completed.toFloat() / day.size

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("My tasks", style = MaterialTheme.typography.headlineMedium)
                Text("Plan your day, one task at a time", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onBackHome) { Text("Home") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("DAILY OVERVIEW", style = MaterialTheme.typography.labelMedium)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(completed.toString(), style = MaterialTheme.typography.displaySmall)
                    Text(" / " + day.size + " completed", modifier = Modifier.padding(start = 8.dp, bottom = 8.dp))
                    Spacer(Modifier.weight(1f))
                    Text((progress * 100).toInt().toString() + "%", style = MaterialTheme.typography.titleLarge)
                }
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().clip(CircleShape))
                Text((day.size - completed).toString() + " remaining  ·  " + all.count { it.task.dateEpochDay < LocalDate.now().toEpochDay() && !it.task.isCompleted } + " overdue overall", style = MaterialTheme.typography.bodySmall)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { date = date.minusDays(1) }) { Text("‹ Previous") }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (date == LocalDate.now()) "Today" else date.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault())), style = MaterialTheme.typography.titleMedium)
                Text(date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault())), style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = { date = date.plusDays(1) }) { Text("Next ›") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = categoryId == null, onClick = { categoryId = null }, label = { Text("All") })
            categories.forEach { c -> FilterChip(selected = categoryId == c.id, onClick = { categoryId = if (categoryId == c.id) null else c.id }, label = { Text(c.name) }) }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Daily timeline", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = { showDone = !showDone }) { Text(if (showDone) "Hide done" else "Show done") }
        }
        if (visible.isEmpty()) {
            Card(Modifier.fillMaxWidth().padding(top = 10.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Your day is clear", style = MaterialTheme.typography.titleMedium)
                    Text("Add a task to start building your timeline.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.task.id }) { item ->
                    TaskCard(item, { viewModel.complete(item.task.id, !item.task.isCompleted) }, { editing = item; editor = true })
                }
            }
        }
        Button(onClick = { editing = null; editor = true }, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Icon(Icons.Rounded.Add, null); Text("  Add task")
        }
    }
    if (editor) TaskDialog(editing, date, categories, { editor = false; editing = null }, { title, desc, cat, priority ->
        viewModel.save(editing?.task?.id, title, desc, editing?.task?.notes.orEmpty(), date, editing?.task?.startMinute, editing?.task?.endMinute, priority, cat)
        editor = false; editing = null
    }, { editing?.let { viewModel.delete(it.task.id) }; editor = false; editing = null })
}

@Composable
private fun TaskCard(item: TaskWithDetails, toggle: () -> Unit, edit: () -> Unit) {
    val t = item.task
    val time = t.startMinute?.let { "%02d:%02d".format(it / 60, it % 60) } ?: "Any time"
    Card(Modifier.fillMaxWidth().clickable(onClick = edit), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = toggle) {
                Icon(if (t.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, "Toggle completed")
            }
            Column(Modifier.weight(1f)) {
                Text(t.title, style = MaterialTheme.typography.titleSmall)
                Text(time + (item.category?.name?.let { " · " + it } ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (t.description.isNotBlank()) Text(t.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
            }
            Box(Modifier.size(9.dp).clip(CircleShape).background(item.category?.colorArgb?.let(::Color) ?: MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
private fun TaskDialog(
    initial: TaskWithDetails?, date: LocalDate, categories: List<CategoryEntity>,
    dismiss: () -> Unit, save: (String, String, Long?, Priority) -> Unit, delete: () -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.task?.title.orEmpty()) }
    var desc by remember(initial) { mutableStateOf(initial?.task?.description.orEmpty()) }
    var cat by remember(initial) { mutableStateOf(initial?.task?.categoryId) }
    var priority by remember(initial) { mutableStateOf(Priority.fromValue(initial?.task?.priority ?: Priority.MEDIUM.value)) }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(if (initial == null) "New task" else "Edit task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it.take(80) }, label = { Text("Task name") }, singleLine = true)
                OutlinedTextField(desc, { desc = it.take(240) }, label = { Text("Description") }, minLines = 2)
                Text("Category")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.take(3).forEach { c -> FilterChip(selected = cat == c.id, onClick = { cat = c.id }, label = { Text(c.name) }) }
                }
                Text("Priority")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(Priority.HIGH, Priority.MEDIUM, Priority.LOW).forEach { p -> FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.name.lowercase().replaceFirstChar { it.uppercase() }) }) }
                }
                Text("Scheduled for " + date.format(DateTimeFormatter.ofPattern("d MMM yyyy")), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { if (title.isNotBlank()) save(title, desc, cat, priority) }, enabled = title.isNotBlank()) { Text("Save") } },
        dismissButton = { Row { if (initial != null) TextButton(onClick = delete) { Text("Delete") }; TextButton(onClick = dismiss) { Text("Cancel") } } },
    )
}
