package com.tima.app

import android.content.Context
import android.content.ComponentName
import android.content.pm.ActivityInfo
import android.os.Build
import android.app.AlarmManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tima.app.data.db.AlarmEntity
import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.TaskEntity
import com.tima.app.platform.AlarmScheduler
import com.tima.app.platform.AlarmRingingActivity
import com.tima.app.platform.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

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
    fun taskReminderUsesAlarmManagerWithPermissionFallback() = runBlocking {
        val scheduler = ReminderScheduler(context)
        val activityTime = LocalDateTime.now().plusDays(2)
        val task = TaskEntity(
            id = 991_002L,
            title = "Instrumented reminder",
            dateEpochDay = activityTime.toLocalDate().toEpochDay(),
            startMinute = activityTime.hour * 60 + activityTime.minute,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        assertEquals(true, scheduler.scheduleTask(task))
        scheduler.cancelTask(task.id)
    }

    @Test
    fun eventReminderUsesAlarmManagerWithPermissionFallback() = runBlocking {
        val scheduler = ReminderScheduler(context)
        val activityTime = LocalDateTime.now().plusDays(2)
        val event = EventEntity(
            id = 991_003L,
            title = "Instrumented event",
            dateEpochDay = activityTime.toLocalDate().toEpochDay(),
            startMinute = activityTime.hour * 60 + activityTime.minute,
            kind = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        assertEquals(true, scheduler.scheduleEvent(event))
        scheduler.cancelEvent(event.id)
    }

    @Test
    fun deliveredTaskReminderIsNotScheduledAgainOnResume() {
        runBlocking {
        val activityTime = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0)
        val activityAt = activityTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val taskId = 991_004L
        val key = "task:$taskId:$activityAt"
        val prefs = context.getSharedPreferences("tima_reminder_deliveries", Context.MODE_PRIVATE)
        prefs.edit().putBoolean(key, true).commit()
        val task = TaskEntity(
            id = taskId,
            title = "Already delivered",
            dateEpochDay = activityTime.toLocalDate().toEpochDay(),
            startMinute = activityTime.hour * 60 + activityTime.minute,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
        )
        assertEquals(false, ReminderScheduler(context).scheduleTask(task))
        prefs.edit().remove(key).commit()
        }
    }

    @Test
    fun snoozeSchedulesOneShotAlarmAndCanBeCancelled() {
        val scheduler = AlarmScheduler(context)
        val alarmId = 991_005L
        assertTrue(
            scheduler.scheduleSnooze(
                id = alarmId,
                label = "Instrumented snooze",
                hour = 8,
                minute = 30,
                volume = 100,
                vibrate = true,
            ),
        )
        scheduler.cancelSnooze(alarmId)
    }

    @Test
    fun customAlarmActivityIsRegisteredForLockScreenDisplay() {
        val info = context.packageManager.getActivityInfo(
            ComponentName(context, AlarmRingingActivity::class.java),
            0,
        )
        assertNotNull(info)
        assertTrue(info.flags and ActivityInfo.FLAG_SHOW_WHEN_LOCKED != 0)
        assertTrue(info.flags and ActivityInfo.FLAG_TURN_SCREEN_ON != 0)
    }

}
