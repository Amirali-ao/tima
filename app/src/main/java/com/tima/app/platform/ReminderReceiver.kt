package com.tima.app.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tima.app.MainActivity
import com.tima.app.R
import com.tima.app.data.db.TimaDatabase
import com.tima.app.data.db.EventEntity
import com.tima.app.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Revalidates the source record and deduplicates before displaying its reminder. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(ReminderScheduler.EXTRA_KIND) ?: return
        val id = intent.getLongExtra(ReminderScheduler.EXTRA_ID, -1L)
        val expectedActivityAt = intent.getLongExtra(ReminderScheduler.EXTRA_ACTIVITY_AT, -1L)
        if (id <= 0L || expectedActivityAt <= 0L) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            var database: TimaDatabase? = null
            try {
                database = TimaDatabase.build(context)
                val title: String
                val actualActivityAt: Long
                var customMessage = ""
                var recurringEvent: EventEntity? = null
                when (kind) {
                    ReminderScheduler.KIND_TASK -> {
                        val task = database.taskDao().get(id) ?: return@launch
                        if (task.isCompleted || task.startMinute == null) return@launch
                        if (database.reminderDao().getForTask(id).none { it.enabled }) return@launch
                        title = task.title
                        customMessage = database.alarmDao().forTask(id).firstOrNull()?.label.orEmpty()
                        actualActivityAt = activityTime(task.dateEpochDay, task.startMinute)
                    }
                    ReminderScheduler.KIND_EVENT -> {
                        val event = database.eventDao().get(id) ?: return@launch
                        if (event.kind == 1 || event.startMinute == null) return@launch
                        if (!ReminderTimeCalculator.matchesEventOccurrence(
                                event.dateEpochDay, event.startMinute, expectedActivityAt,
                                event.repeatsMonthly, event.repeatsYearly,
                            )
                        ) return@launch
                        title = event.title
                        actualActivityAt = expectedActivityAt
                        if (event.repeatsMonthly || event.repeatsYearly) recurringEvent = event
                    }
                    else -> return@launch
                }
                if (actualActivityAt != expectedActivityAt) return@launch

                val minutesUntil = ((actualActivityAt - System.currentTimeMillis()).coerceAtLeast(0L) + 59_999L) / 60_000L
                val deliveryKey = "$kind:$id:$expectedActivityAt"
                val delivered = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                val userName = SettingsRepository(context).settings.first().userName
                var notificationDelivered = false
                synchronized(DELIVERY_LOCK) {
                    if (delivered.getBoolean(deliveryKey, false)) {
                        notificationDelivered = true
                    } else if (NotificationManagerCompat.from(context).areNotificationsEnabled() &&
                        postNotification(context, id, kind, title, userName, customMessage, minutesUntil)
                    ) {
                        delivered.edit().putBoolean(deliveryKey, true).apply()
                        notificationDelivered = true
                    }
                }
                // Do not advance a recurring event when Android blocked delivery. On the next app
                // resume, reconciliation can retry the still-current occurrence after permission
                // or channel access has been restored.
                if (notificationDelivered) {
                    recurringEvent?.let { ReminderScheduler(context).scheduleEvent(it, expectedActivityAt) }
                }
            } catch (error: Exception) {
                Log.e("TIMA.ReminderReceiver", "Unable to process reminder broadcast", error)
            } finally {
                database?.close()
                pending.finish()
            }
        }
    }

    private fun activityTime(epochDay: Long, minute: Int): Long =
        LocalDate.ofEpochDay(epochDay).atTime(LocalTime.of(minute / 60, minute % 60))
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun postNotification(context: Context, id: Long, kind: String, title: String, userName: String, customMessage: String, leadMinutes: Long): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = context.getString(R.string.reminder_channel_description)
                },
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) return false
        val message = customMessage.ifBlank { title }
        val content = if (userName.isBlank()) {
            context.getString(R.string.reminder_notification_text, message, leadMinutes)
        } else {
            context.getString(R.string.reminder_notification_text_named, userName, message, leadMinutes)
        }
        val open = PendingIntent.getActivity(
            context, 42001,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm_notification)
            .setContentTitle(context.getString(if (kind == ReminderScheduler.KIND_TASK) R.string.reminder_task_title else R.string.reminder_event_title))
            .setContentText(content)
            .setContentIntent(open)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(notificationId(kind, id), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun notificationId(kind: String, id: Long): Int =
        (id xor (if (kind == ReminderScheduler.KIND_TASK) 0x13572468 else 0x24681357)).toInt()

    companion object {
        private const val PREFERENCES = "tima_reminder_deliveries"
        private const val CHANNEL_ID = "tima_scheduled_reminders"
        private val DELIVERY_LOCK = Any()
    }
}
