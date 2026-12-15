package com.tima.app.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.TaskEntity
import com.tima.app.data.db.TimaDatabase
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Exact ten-minute reminders. PendingIntent identity is stable per record and record type. */
class ReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val exactAlarms = AlarmScheduler(appContext)

    fun scheduleTask(task: TaskEntity): Boolean {
        if (task.isCompleted || task.startMinute == null) {
            cancelTask(task.id)
            return false
        }
        return schedule(KIND_TASK, task.id, task.dateEpochDay, task.startMinute)
    }

    fun scheduleEvent(event: EventEntity): Boolean {
        if (event.kind == 1 || event.startMinute == null) {
            cancelEvent(event.id)
            return false
        }
        return schedule(KIND_EVENT, event.id, event.dateEpochDay, event.startMinute)
    }

    fun cancelTask(id: Long) = cancel(KIND_TASK, id)
    fun cancelEvent(id: Long) = cancel(KIND_EVENT, id)

    suspend fun rescheduleAll(database: TimaDatabase) {
        if (!exactAlarms.canScheduleExactAlarms()) return
        database.taskDao().getAll().forEach(::scheduleTask)
        database.eventDao().getAll().forEach(::scheduleEvent)
    }

    private fun schedule(kind: String, id: Long, epochDay: Long, startMinute: Int): Boolean {
        cancel(kind, id)
        if (!exactAlarms.canScheduleExactAlarms()) return false
        if (startMinute !in 0..1439) return false
        val activityAt = LocalDate.ofEpochDay(epochDay)
            .atTime(LocalTime.of(startMinute / 60, startMinute % 60))
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val reminderAt = ReminderTimeCalculator.reminderAtMillis(activityAt)
        if (reminderAt < System.currentTimeMillis()) return false

        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .setData(Uri.parse("tima://reminder/$kind/$id"))
            .putExtra(EXTRA_KIND, kind)
            .putExtra(EXTRA_ID, id)
            .putExtra(EXTRA_ACTIVITY_AT, activityAt)
        val operation = PendingIntent.getBroadcast(
            appContext,
            id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return runCatching {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, operation)
            true
        }.getOrDefault(false)
    }

    private fun cancel(kind: String, id: Long) {
        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .setData(Uri.parse("tima://reminder/$kind/$id"))
        val operation = PendingIntent.getBroadcast(
            appContext,
            id.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        manager.cancel(operation)
        operation.cancel()
    }

    companion object {
        const val ACTION_REMIND = "com.tima.app.action.REMIND"
        const val EXTRA_KIND = "reminder_kind"
        const val EXTRA_ID = "reminder_id"
        const val EXTRA_ACTIVITY_AT = "reminder_activity_at"
        const val KIND_TASK = "task"
        const val KIND_EVENT = "event"
    }
}
