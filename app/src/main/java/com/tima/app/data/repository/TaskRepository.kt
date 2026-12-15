package com.tima.app.data.repository

import androidx.room.withTransaction
import com.tima.app.data.db.CategoryEntity
import com.tima.app.data.db.ReminderEntity
import com.tima.app.data.db.TaskEntity
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.data.db.TimaDatabase
import com.tima.app.domain.model.DefaultCategories
import com.tima.app.domain.model.Priority
import com.tima.app.platform.ReminderScheduler
import com.tima.app.platform.ReminderTimeCalculator
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class TaskRepository(private val database: TimaDatabase, private val reminderScheduler: ReminderScheduler) {
    private val tasks = database.taskDao()
    private val categoriesDao = database.categoryDao()
    private val reminders = database.reminderDao()
    val categories: Flow<List<CategoryEntity>> = categoriesDao.observeAll()
    fun observeDay(day: LocalDate): Flow<List<TaskWithDetails>> = tasks.observeForDay(day.toEpochDay())
    fun observeAllTasks(): Flow<List<TaskWithDetails>> = tasks.search(pattern = "", status = 0, priority = -1, categoryId = -1L)
    fun observeTask(id: Long): Flow<TaskWithDetails?> = tasks.observe(id)
    suspend fun getTaskDetails(id: Long): TaskWithDetails? = tasks.getDetails(id)

    suspend fun ensureDefaultCategories() {
        val existing = DefaultCategories.mapNotNull { categoriesDao.getByDefaultKey(it.key) }.mapTo(mutableSetOf()) { it.defaultKey }
        val missing = DefaultCategories.filterNot { it.key in existing }
        if (missing.isNotEmpty()) {
            val start = categoriesDao.maxSortOrder() + 1
            categoriesDao.insertAll(missing.mapIndexed { index, category ->
                CategoryEntity(name = category.key.replaceFirstChar { it.uppercase() }, defaultKey = category.key,
                    colorArgb = category.colorArgb, sortOrder = start + index)
            })
        }
    }

    suspend fun saveTask(
        id: Long?, title: String, description: String, notes: String, date: LocalDate,
        startMinute: Int?, endMinute: Int?, priority: Priority, categoryId: Long?, reminderOffsets: Set<Int>,
    ): Long {
        require(title.isNotBlank()) { "A task title is required." }
        require(startMinute == null || startMinute in 0..1439) { "Start time is invalid." }
        require(endMinute == null || endMinute in 0..1439) { "End time is invalid." }
        require(startMinute == null || endMinute == null || endMinute > startMinute) { "End time must be after start time." }
        require(reminderOffsets.all { it in 0..10080 }) { "Reminder lead time must be between 0 and 7 days." }
        val now = System.currentTimeMillis()
        val savedId = database.withTransaction {
            val previous = id?.let { tasks.get(it) }
            val task = TaskEntity(id = previous?.id ?: 0, title = title.trim(), description = description.trim(),
                notes = notes.trim(), dateEpochDay = date.toEpochDay(), startMinute = startMinute, endMinute = endMinute,
                priority = priority.value, categoryId = categoryId, isCompleted = previous?.isCompleted ?: false,
                completedAt = previous?.completedAt, createdAt = previous?.createdAt ?: now, updatedAt = now)
            val resultId = if (previous == null) tasks.insert(task) else { tasks.update(task); previous.id }
            reminders.deleteForTask(resultId)
            if (reminderOffsets.isNotEmpty()) reminders.insertAll(reminderOffsets.sorted().map { ReminderEntity(taskId = resultId, minutesBefore = it) })
            database.alarmDao().updateTaskSchedule(resultId, date.toEpochDay(), title.trim())
            resultId
        }
        val saved = tasks.get(savedId)
        val activeOffsets = reminders.getForTask(savedId).filter { it.enabled }.map { it.minutesBefore }
        if (saved != null && activeOffsets.isNotEmpty()) {
            reminderScheduler.scheduleTask(saved, activeOffsets.maxOrNull()?.toLong() ?: ReminderTimeCalculator.DEFAULT_LEAD_MINUTES)
        } else reminderScheduler.cancelTask(savedId)
        return savedId
    }

    suspend fun setCompleted(id: Long, completed: Boolean) {
        val now = System.currentTimeMillis()
        tasks.setCompleted(id, completed, if (completed) now else null, now)
        if (completed) reminderScheduler.cancelTask(id) else {
            val enabled = reminders.getForTask(id).filter { it.enabled }
            val task = tasks.get(id)
            if (task != null && enabled.isNotEmpty()) reminderScheduler.scheduleTask(task, enabled.maxOf { it.minutesBefore }.toLong())
        }
    }
    suspend fun deleteTask(id: Long) { reminderScheduler.cancelTask(id); tasks.delete(id) }
    suspend fun createCategory(name: String, colorArgb: Int): Long {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "A category name is required." }
        return categoriesDao.insert(CategoryEntity(name = cleanName, colorArgb = colorArgb, sortOrder = categoriesDao.maxSortOrder() + 1))
    }
    suspend fun renameCategory(category: CategoryEntity, name: String) {
        val cleanName = name.trim()
        require(category.defaultKey == null) { "Built-in categories cannot be renamed." }
        require(cleanName.isNotEmpty()) { "A category name is required." }
        categoriesDao.update(category.copy(name = cleanName))
    }
    suspend fun deleteCategory(category: CategoryEntity) {
        require(category.defaultKey == null) { "Built-in categories cannot be deleted." }
        categoriesDao.delete(category.id)
    }
}
