package com.tima.app

import android.content.Context
import android.os.Build
import android.app.AlarmManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.data.db.AlarmEntity
import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.TaskEntity
import com.tima.app.platform.AlarmScheduler
import com.tima.app.platform.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class AlarmPlatformInstrumentedTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun exactAlarmManagerScheduleAndCancelUseAndroidApi() {
        val scheduler = AlarmScheduler(context)
        val target = LocalTime.now().plusMinutes(15)
        val alarm = AlarmEntity(
            id = 991_001L,
            hour = target.hour,
            minute = target.minute,
            repeatMask = 0,
            enabled = true,
            createdAt = System.currentTimeMillis(),
        )
        val scheduled = scheduler.schedule(alarm)
        assertEquals(scheduler.canScheduleExactAlarms(), scheduled)
        scheduler.cancel(alarm.id)
    }

    @Test
    fun taskReminderUsesExactAlarmManagerApi() {
        val scheduler = ReminderScheduler(context)
        val activityTime = LocalDateTime.now().plusMinutes(25)
        val task = TaskEntity(
            id = 991_002L,
            title = "Instrumented reminder",
            dateEpochDay = activityTime.toLocalDate().toEpochDay(),
            startMinute = activityTime.hour * 60 + activityTime.minute,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        assertEquals(AlarmScheduler(context).canScheduleExactAlarms(), scheduler.scheduleTask(task))
        scheduler.cancelTask(task.id)
    }

    @Test
    fun eventReminderUsesExactAlarmManagerApi() {
        val scheduler = ReminderScheduler(context)
        val activityTime = LocalDateTime.now().plusMinutes(25)
        val event = EventEntity(
            id = 991_003L,
            title = "Instrumented event",
            dateEpochDay = activityTime.toLocalDate().toEpochDay(),
            startMinute = activityTime.hour * 60 + activityTime.minute,
            kind = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        assertEquals(AlarmScheduler(context).canScheduleExactAlarms(), scheduler.scheduleEvent(event))
        scheduler.cancelEvent(event.id)
    }
}
