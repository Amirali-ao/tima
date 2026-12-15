package com.tima.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.TaskRepository
import com.tima.app.domain.model.Priority
import com.tima.app.platform.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TaskRepositoryInstrumentedTest {
    @Test
    fun taskCrudImmediatelyUpdatesRoomProductivityAggregates() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = TaskRepository(database, ReminderScheduler(context))
            val date = LocalDate.of(2026, 12, 15)
            val day = date.toEpochDay()
            val taskId = repository.saveTask(
                id = null,
                title = "Database-backed task",
                description = "Integration test",
                notes = "",
                date = date,
                startMinute = null,
                endMinute = null,
                priority = Priority.MEDIUM,
                categoryId = null,
                reminderOffsets = emptySet(),
            )

            var counts = database.taskDao().observeCounts(day, day).first()
            assertEquals(1, counts.total)
            assertEquals(0, counts.completed)
            assertEquals(1, counts.incomplete)

            repository.setCompleted(taskId, true)
            counts = database.taskDao().observeCounts(day, day).first()
            assertEquals(1, counts.total)
            assertEquals(1, counts.completed)
            assertEquals(0, counts.incomplete)

            repository.setCompleted(taskId, false)
            counts = database.taskDao().observeCounts(day, day).first()
            assertEquals(0, counts.completed)
            assertEquals(1, counts.incomplete)

            repository.deleteTask(taskId)
            counts = database.taskDao().observeCounts(day, day).first()
            assertEquals(0, counts.total)
            assertEquals(0, counts.completed)
            assertEquals(0, counts.incomplete)
        } finally {
            database.close()
        }
    }
}
