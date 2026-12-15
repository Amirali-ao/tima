package com.tima.app.data.repository

import com.tima.app.data.db.DailyTaskStats
import com.tima.app.data.db.TaskCounts
import com.tima.app.data.db.TimaDatabase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Read-only analytics over persisted task records. */
class ProductivityRepository(database: TimaDatabase) {
    private val tasks = database.taskDao()

    fun observeCounts(from: LocalDate, to: LocalDate): Flow<TaskCounts> =
        tasks.observeCounts(from.toEpochDay(), to.toEpochDay())

    fun observeDailyStats(from: LocalDate, to: LocalDate): Flow<List<DailyTaskStats>> =
        tasks.observeDailyStats(from.toEpochDay(), to.toEpochDay())
}
