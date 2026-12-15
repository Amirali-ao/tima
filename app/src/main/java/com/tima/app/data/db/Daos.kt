package com.tima.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

private const val ORDER_BY_TIME = "ORDER BY dateEpochDay, COALESCE(startMinute, 100000), priority, id"

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    @Query("SELECT * FROM categories WHERE defaultKey = :key LIMIT 1")
    suspend fun getByDefaultKey(key: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun get(id: Long): CategoryEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM categories")
    suspend fun maxSortOrder(): Int

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Insert
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface TaskDao {
    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun get(id: Long): TaskEntity?

    @Query("SELECT * FROM tasks")
    suspend fun getAll(): List<TaskEntity>

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getDetails(id: Long): TaskWithDetails?

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :id")
    fun observe(id: Long): Flow<TaskWithDetails?>

    @Transaction
    @Query("SELECT * FROM tasks WHERE dateEpochDay = :day $ORDER_BY_TIME")
    fun observeForDay(day: Long): Flow<List<TaskWithDetails>>

    @Transaction
    @Query("SELECT * FROM tasks WHERE dateEpochDay BETWEEN :from AND :to $ORDER_BY_TIME")
    fun observeRange(from: Long, to: Long): Flow<List<TaskWithDetails>>

    @Transaction
    @Query(
        "SELECT * FROM tasks WHERE isCompleted = 0 AND dateEpochDay >= :day $ORDER_BY_TIME LIMIT :limit",
    )
    fun observeOpenFrom(day: Long, limit: Int): Flow<List<TaskWithDetails>>

    /** status: 0 all, 1 open, 2 completed. priority/categoryId: negative = any. */
    @Transaction
    @Query(
        "SELECT * FROM tasks WHERE " +
            "(:pattern = '' OR title LIKE '%' || :pattern || '%' OR description LIKE '%' || :pattern || '%' " +
            "OR notes LIKE '%' || :pattern || '%') " +
            "AND (:status = 0 OR (:status = 1 AND isCompleted = 0) OR (:status = 2 AND isCompleted = 1)) " +
            "AND (:priority < 0 OR priority = :priority) " +
            "AND (:categoryId < 0 OR categoryId = :categoryId) $ORDER_BY_TIME",
    )
    fun search(pattern: String, status: Int, priority: Int, categoryId: Long): Flow<List<TaskWithDetails>>

    @Query("UPDATE tasks SET isCompleted = :done, completedAt = :completedAt, updatedAt = :now WHERE id = :id")
    suspend fun setCompleted(id: Long, done: Boolean, completedAt: Long?, now: Long)

    @Query("UPDATE tasks SET dateEpochDay = :day, updatedAt = :now WHERE id = :id")
    suspend fun setDate(id: Long, day: Long, now: Long)

    @Query("UPDATE tasks SET categoryId = :to WHERE categoryId = :from")
    suspend fun reassignCategory(from: Long, to: Long)

    @Query("SELECT categoryId, COUNT(*) AS count FROM tasks GROUP BY categoryId")
    fun observeCategoryCounts(): Flow<List<CategoryCount>>

    @Query("""
        SELECT COUNT(*) AS total,
               COUNT(CASE WHEN isCompleted = 1 THEN 1 END) AS completed,
               COUNT(CASE WHEN isCompleted = 0 THEN 1 END) AS incomplete
        FROM tasks WHERE dateEpochDay BETWEEN :fromDay AND :toDay
    """)
    fun observeCounts(fromDay: Long, toDay: Long): Flow<TaskCounts>

    @Query("""
        SELECT dateEpochDay, COUNT(*) AS total,
               COUNT(CASE WHEN isCompleted = 1 THEN 1 END) AS completed,
               COUNT(CASE WHEN isCompleted = 0 THEN 1 END) AS incomplete
        FROM tasks WHERE dateEpochDay BETWEEN :fromDay AND :toDay
        GROUP BY dateEpochDay ORDER BY dateEpochDay
    """)
    fun observeDailyStats(fromDay: Long, toDay: Long): Flow<List<DailyTaskStats>>
}

@Dao
interface ReminderDao {
    @Insert
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: Long)

    @Query("SELECT * FROM reminders WHERE taskId = :taskId ORDER BY minutesBefore DESC")
    suspend fun getForTask(taskId: Long): List<ReminderEntity>
}

@Dao
interface AlarmDao {
    @Insert
    suspend fun insert(alarm: AlarmEntity): Long

    @Update
    suspend fun update(alarm: AlarmEntity)

    @Query("DELETE FROM alarms WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM alarms WHERE id = :id")
    suspend fun get(id: Long): AlarmEntity?

    @Query("SELECT * FROM alarms WHERE enabled = 1")
    suspend fun getEnabled(): List<AlarmEntity>

    @Query("DELETE FROM alarms WHERE taskId = :taskId")
    suspend fun deleteForTask(taskId: Long)

    @Query("SELECT * FROM alarms WHERE taskId = :taskId")
    suspend fun forTask(taskId: Long): List<AlarmEntity>

    @Query("UPDATE alarms SET dateEpochDay = :day, label = :label WHERE taskId = :taskId")
    suspend fun updateTaskSchedule(taskId: Long, day: Long, label: String)

    @Transaction
    @Query("SELECT * FROM alarms WHERE enabled = 1")
    fun observeEnabledWithTask(): Flow<List<AlarmWithTask>>

    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun observeAll(): Flow<List<AlarmEntity>>
}

@Dao
interface EventDao {
    @Insert
    suspend fun insert(event: EventEntity): Long

    @Update
    suspend fun update(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun get(id: Long): EventEntity?

    @Query("SELECT * FROM events")
    suspend fun getAll(): List<EventEntity>

    @Query("SELECT * FROM events ORDER BY dateEpochDay, COALESCE(startMinute, 100000), id")
    fun observeAll(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE dateEpochDay BETWEEN :from AND :to ORDER BY dateEpochDay, COALESCE(startMinute, 100000)")
    fun observeRange(from: Long, to: Long): Flow<List<EventEntity>>
}
