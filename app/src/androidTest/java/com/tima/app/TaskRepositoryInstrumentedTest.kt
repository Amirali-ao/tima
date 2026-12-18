package com.tima.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.repository.TaskRepository
import com.tima.app.data.repository.AlarmRepository
import com.tima.app.platform.AlarmScheduler
import com.tima.app.domain.model.Priority
import com.tima.app.platform.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

            val alarmRepository = AlarmRepository(database, AlarmScheduler(context))
            alarmRepository.saveTaskAlarm(taskId, 8, 0, "System reminder", false)
            alarmRepository.saveTaskAlarm(taskId, 8, 30, "Updated system reminder")
            var taskAlarm = database.alarmDao().forTask(taskId).single()
            assertEquals("Updated system reminder", taskAlarm.label)
            assertEquals("classic", taskAlarm.soundId)
            assertFalse(taskAlarm.vibrate)
            alarmRepository.setTaskAlarmsEnabled(taskId, false)
            taskAlarm = database.alarmDao().forTask(taskId).single()
            assertFalse(taskAlarm.enabled)
            alarmRepository.setTaskAlarmsEnabled(taskId, true)
            taskAlarm = database.alarmDao().forTask(taskId).single()
            assertTrue(taskAlarm.enabled)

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
            assertTrue(database.alarmDao().forTask(taskId).isEmpty())
            counts = database.taskDao().observeCounts(day, day).first()
            assertEquals(0, counts.total)
            assertEquals(0, counts.completed)
            assertEquals(0, counts.incomplete)
        } finally {
            database.close()
        }
    }
    @Test
    fun concurrentTaskCreationPreservesEveryTask() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, TimaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repository = TaskRepository(database, ReminderScheduler(context))
            val date = LocalDate.of(2026, 12, 17)
            val ids = coroutineScope {
                (1..40).map { index ->
                    async(Dispatchers.IO) {
                        repository.saveTask(
                            id = null,
                            title = "Concurrent task $index",
                            description = "Stress test",
                            notes = "",
                            date = date,
                            startMinute = (index % 24) * 60,
                            endMinute = null,
                            priority = Priority.MEDIUM,
                            categoryId = null,
                            reminderOffsets = emptySet(),
                        )
                    }
                }.awaitAll()
            }
            assertEquals(40, ids.distinct().size)
            val counts = database.taskDao().observeCounts(date.toEpochDay(), date.toEpochDay()).first()
            assertEquals(40, counts.total)
            assertEquals(40, counts.incomplete)

            val edited = repository.saveTask(
                id = ids.first(),
                title = "Edited concurrent task",
                description = "Still editable",
                notes = "",
                date = date.plusDays(1),
                startMinute = 9 * 60,
                endMinute = null,
                priority = Priority.HIGH,
                categoryId = null,
                reminderOffsets = emptySet(),
            )
            assertEquals(ids.first(), edited)
            assertEquals("Edited concurrent task", database.taskDao().get(edited)?.title)
            repository.deleteTask(ids.last())
            assertEquals(null, database.taskDao().get(ids.last()))
        } finally {
            database.close()
        }
    }

}
