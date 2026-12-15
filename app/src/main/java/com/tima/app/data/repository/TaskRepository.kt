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
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Room-backed task and category operations used by the Stage 2 planner. */
class TaskRepository(private val database: TimaDatabase, private val reminderScheduler: ReminderScheduler) {
    private val tasks = database.taskDao()
    private val categoriesDao = database.categoryDao()
    private val reminders = database.reminderDao()

    val categories: Flow<List<CategoryEntity>> = categoriesDao.observeAll()

    fun observeDay(day: LocalDate): Flow<List<TaskWithDetails>> =
        tasks.observeForDay(day.toEpochDay())

    fun observeAllTasks(): Flow<List<TaskWithDetails>> =
        tasks.search(pattern = "", status = 0, priority = -1, categoryId = -1L)

    fun observeTask(id: Long): Flow<TaskWithDetails?> = tasks.observe(id)

    suspend fun getTaskDetails(id: Long): TaskWithDetails? = tasks.getDetails(id)

    suspend fun ensureDefaultCategories() {
        val existing = DefaultCategories.mapNotNull { categoriesDao.getByDefaultKey(it.key) }
            .mapTo(mutableSetOf()) { it.defaultKey }
        val missing = DefaultCategories.filterNot { it.key in existing }
        if (missing.isNotEmpty()) {
            val start = categoriesDao.maxSortOrder() + 1
            categoriesDao.insertAll(missing.mapIndexed { index, category ->
                CategoryEntity(
                    name = category.key.replaceFirstChar { it.uppercase() },
                    defaultKey = category.key,
                    colorArgb = category.colorArgb,
                    sortOrder = start + index,
                )
            })
        }
    }

    suspend fun saveTask(
        id: Long?,
        title: String,
        description: String,
        notes: String,
        date: LocalDate,
        startMinute: Int?,
        endMinute: Int?,
        priority: Priority,
        categoryId: Long?,
        reminderOffsets: Set<Int>,
    ): Long {
        require(title.isNotBlank()) { "A task title is required." }
        require(startMinute == null || startMinute in 0..1439) { "Start time is invalid." }
        require(endMinute == null || endMinute in 0..1439) { "End time is invalid." }
        require(startMinute == null || endMinute == null || endMinute > startMinute) {
            "End time must be after start time."
        }

        val now = System.currentTimeMillis()
        val savedId = database.withTransaction {
            val previous = id?.let { tasks.get(it) }
            val task = TaskEntity(
                id = previous?.id ?: 0,
                title = title.trim(),
                description = description.trim(),
                notes = notes.trim(),
                dateEpochDay = date.toEpochDay(),
                startMinute = startMinute,
                endMinute = endMinute,
                priority = priority.value,
                categoryId = categoryId,
                isCompleted = previous?.isCompleted ?: false,
                completedAt = previous?.completedAt,
                createdAt = previous?.createdAt ?: now,
                updatedAt = now,
            )
            val savedId = if (previous == null) tasks.insert(task) else {
                tasks.update(task)
                previous.id
            }
            reminders.deleteForTask(savedId)
            if (reminderOffsets.isNotEmpty()) {
                reminders.insertAll(reminderOffsets.sorted().map { offset ->
                    ReminderEntity(taskId = savedId, minutesBefore = offset)
                })
            }
            database.alarmDao().updateTaskSchedule(savedId, date.toEpochDay(), title.trim())
            savedId
        }
        tasks.get(savedId)?.let(reminderScheduler::scheduleTask) ?: reminderScheduler.cancelTask(savedId)
        return savedId
    }

    suspend fun setCompleted(id: Long, completed: Boolean) {
        val now = System.currentTimeMillis()
        tasks.setCompleted(id, completed, if (completed) now else null, now)
        if (completed) reminderScheduler.cancelTask(id) else tasks.get(id)?.let(reminderScheduler::scheduleTask)
    }

    suspend fun deleteTask(id: Long) {
        reminderScheduler.cancelTask(id)
        tasks.delete(id)
    }

    suspend fun createCategory(name: String, colorArgb: Int): Long {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "A category name is required." }
        return categoriesDao.insert(
            CategoryEntity(
                name = cleanName,
                colorArgb = colorArgb,
                sortOrder = categoriesDao.maxSortOrder() + 1,
            ),
        )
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
