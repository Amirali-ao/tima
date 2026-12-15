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

/** Schedules one reminder per opted-in task or timed planner event. */
class ReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val exactAlarms = AlarmScheduler(appContext)

    fun scheduleTask(task: TaskEntity, leadMinutes: Long = ReminderTimeCalculator.DEFAULT_LEAD_MINUTES): Boolean {
        if (task.isCompleted || task.startMinute == null) {
            cancelTask(task.id)
            return false
        }
        return schedule(KIND_TASK, task.id, task.dateEpochDay, task.startMinute, leadMinutes)
    }

    fun scheduleEvent(event: EventEntity, leadMinutes: Long = ReminderTimeCalculator.DEFAULT_LEAD_MINUTES): Boolean {
        if (event.kind == 1 || event.startMinute == null) {
            cancelEvent(event.id)
            return false
        }
        return schedule(KIND_EVENT, event.id, event.dateEpochDay, event.startMinute, leadMinutes)
    }

    fun cancelTask(id: Long) = cancel(KIND_TASK, id)
    fun cancelEvent(id: Long) = cancel(KIND_EVENT, id)

    suspend fun rescheduleAll(database: TimaDatabase) {
        // Inexact allow-while-idle alarms remain available when exact-alarm access is denied.
        database.taskDao().getAll().forEach { task ->
            if (database.reminderDao().getForTask(task.id).any { it.enabled }) {
                val lead = database.reminderDao().getForTask(task.id).filter { it.enabled }.maxOfOrNull { it.minutesBefore }?.toLong()
                    ?: ReminderTimeCalculator.DEFAULT_LEAD_MINUTES
                scheduleTask(task, lead)
            } else cancelTask(task.id)
        }
        database.eventDao().getAll().forEach(::scheduleEvent)
    }

    private fun schedule(kind: String, id: Long, epochDay: Long, startMinute: Int, leadMinutes: Long): Boolean {
        cancel(kind, id)
        if (startMinute !in 0..1439) return false
        val activityAt = runCatching {
            LocalDate.ofEpochDay(epochDay)
                .atTime(LocalTime.of(startMinute / 60, startMinute % 60))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull() ?: return false
        val reminderAt = ReminderTimeCalculator.reminderAtMillis(activityAt, leadMinutes)
        if (reminderAt < System.currentTimeMillis()) return false

        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .setData(Uri.parse("tima://reminder/$kind/$id"))
            .putExtra(EXTRA_KIND, kind)
            .putExtra(EXTRA_ID, id)
            .putExtra(EXTRA_ACTIVITY_AT, activityAt)
        val operation = PendingIntent.getBroadcast(
            appContext, id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return runCatching {
            if (exactAlarms.canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, operation)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, operation)
            }
            true
        }.getOrDefault(false)
    }

    private fun cancel(kind: String, id: Long) {
        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .setData(Uri.parse("tima://reminder/$kind/$id"))
        val operation = PendingIntent.getBroadcast(
            appContext, id.toInt(), intent,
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
