package com.tima.app.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.TaskEntity
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Schedules reminders using independent daily, monthly and yearly lead-time preferences. */
class ReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val exactAlarms = AlarmScheduler(appContext)
    private val settings = SettingsRepository(appContext)

    suspend fun scheduleTask(task: TaskEntity): Boolean {
        if (task.isCompleted || task.startMinute == null) {
            cancelTask(task.id)
            return false
        }
        val lead = settings.settings.first().dailyReminderLeadMinutes.toLong()
        return schedule(KIND_TASK, task.id, task.dateEpochDay, task.startMinute, lead)
    }

    suspend fun scheduleEvent(event: EventEntity, afterActivityAtMillis: Long? = null): Boolean {
        if (event.kind == 1 || event.startMinute == null) {
            cancelEvent(event.id)
            return false
        }
        val preferences = settings.settings.first()
        val lead = when {
            event.repeatsYearly -> preferences.yearlyReminderLeadMinutes
            event.repeatsMonthly -> preferences.monthlyReminderLeadMinutes
            else -> preferences.dailyReminderLeadMinutes
        }
        val delivered = appContext.getSharedPreferences(DELIVERY_PREFERENCES, Context.MODE_PRIVATE)
        var activityAt = ReminderTimeCalculator.nextEventActivityAtMillis(
            event.dateEpochDay, event.startMinute, System.currentTimeMillis(), lead.toLong(),
            event.repeatsMonthly, event.repeatsYearly, afterActivityAtMillis = afterActivityAtMillis,
        )
        while (activityAt != null && delivered.getBoolean("$KIND_EVENT:${event.id}:$activityAt", false)) {
            activityAt = ReminderTimeCalculator.nextEventActivityAtMillis(
                event.dateEpochDay, event.startMinute, System.currentTimeMillis(), lead.toLong(),
                event.repeatsMonthly, event.repeatsYearly, afterActivityAtMillis = activityAt,
            )
        }
        if (activityAt == null) { cancelEvent(event.id); return false }
        cancelEvent(event.id)
        return scheduleAt(KIND_EVENT, event.id, activityAt, lead.toLong())
    }

    fun cancelTask(id: Long) = cancel(KIND_TASK, id)
    fun cancelEvent(id: Long) = cancel(KIND_EVENT, id)

    suspend fun rescheduleAll(database: TimaDatabase) {
        for (task in database.taskDao().getAll()) {
            if (database.reminderDao().getForTask(task.id).any { it.enabled }) scheduleTask(task)
            else cancelTask(task.id)
        }
        for (event in database.eventDao().getAll()) scheduleEvent(event)
    }

    private fun schedule(kind: String, id: Long, epochDay: Long, startMinute: Int, leadMinutes: Long): Boolean {
        cancel(kind, id)
        if (startMinute !in 0..1439) return false
        val activityAt = runCatching {
            LocalDate.ofEpochDay(epochDay).atTime(LocalTime.of(startMinute / 60, startMinute % 60))
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull() ?: return false
        if (kind == KIND_TASK && appContext.getSharedPreferences(DELIVERY_PREFERENCES, Context.MODE_PRIVATE)
                .getBoolean("$KIND_TASK:$id:$activityAt", false)
        ) return false
        return scheduleAt(kind, id, activityAt, leadMinutes)
    }

    private fun scheduleAt(kind: String, id: Long, activityAt: Long, leadMinutes: Long): Boolean {
        val reminderAt = ReminderTimeCalculator.scheduledReminderAtMillis(activityAt, System.currentTimeMillis(), leadMinutes) ?: return false
        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .setData(Uri.parse("tima://reminder/$kind/$id"))
            .putExtra(EXTRA_KIND, kind)
            .putExtra(EXTRA_ID, id)
            .putExtra(EXTRA_ACTIVITY_AT, activityAt)
            .putExtra(EXTRA_LEAD_MINUTES, leadMinutes)
        val operation = PendingIntent.getBroadcast(
            appContext, id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return runCatching {
            if (exactAlarms.canScheduleExactAlarms()) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, operation)
            else manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAt, operation)
            true
        }.getOrDefault(false)
    }

    private fun cancel(kind: String, id: Long) {
        val intent = Intent(appContext, ReminderReceiver::class.java)
            .setAction(ACTION_REMIND)
            .setData(Uri.parse("tima://reminder/$kind/$id"))
        val operation = PendingIntent.getBroadcast(appContext, id.toInt(), intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE) ?: return
        manager.cancel(operation)
        operation.cancel()
    }

    companion object {
        const val ACTION_REMIND = "com.tima.app.action.REMIND"
        const val EXTRA_KIND = "reminder_kind"
        const val EXTRA_ID = "reminder_id"
        const val EXTRA_ACTIVITY_AT = "reminder_activity_at"
        const val EXTRA_LEAD_MINUTES = "reminder_lead_minutes"
        const val KIND_TASK = "task"
        const val KIND_EVENT = "event"
        private const val DELIVERY_PREFERENCES = "tima_reminder_deliveries"
    }
}
