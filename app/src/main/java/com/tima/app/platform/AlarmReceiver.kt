package com.tima.app.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tima.app.R
import com.tima.app.data.db.AlarmEntity
import com.tima.app.data.db.TimaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        if (id <= 0L) return
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            var database: TimaDatabase? = null
            try {
                database = TimaDatabase.build(context)
                val dao = database.alarmDao()
                val alarm = dao.get(id) ?: return@launch
                if (!alarm.enabled) return@launch
                val task = alarm.taskId?.let { database.taskDao().get(it) }
                val serviceIntent = Intent(context, AlarmRingingService::class.java)
                    .putExtra(AlarmRingingService.EXTRA_ID, alarm.id)
                    .putExtra(AlarmRingingService.EXTRA_LABEL, alarm.label.ifBlank { task?.title.orEmpty() })
                    .putExtra(AlarmRingingService.EXTRA_HOUR, alarm.hour)
                    .putExtra(AlarmRingingService.EXTRA_MINUTE, alarm.minute)
                    .putExtra(AlarmRingingService.EXTRA_VOLUME, alarm.volumePercent)
                    .putExtra(AlarmRingingService.EXTRA_VIBRATE, alarm.vibrate)
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(serviceIntent)
                    else context.startService(serviceIntent)
                } catch (_: Exception) {
                    postAlarmNotification(context, alarm, task?.title)
                }
                if (alarm.repeatMask == 0) {
                    dao.update(alarm.copy(enabled = false))
                } else {
                    AlarmScheduler(context).scheduleAfterFiring(alarm)
                }
            } catch (error: Exception) {
                Log.e("TIMA.AlarmReceiver", "Unable to process alarm broadcast", error)
            } finally {
                database?.close()
                pending.finish()
            }
        }
    }

    private fun postAlarmNotification(context: Context, alarm: AlarmEntity, taskTitle: String?) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = FALLBACK_CHANNEL_ID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(channelId) == null) {
            val channel = NotificationChannel(
                channelId,
                context.getString(R.string.alarm_notification_channel),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.alarm_notification_description)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                enableVibration(alarm.vibrate)
                if (alarm.vibrate) vibrationPattern = longArrayOf(0, 500, 250, 500)
                setSound(android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI, AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build())
            }
            manager.createNotificationChannel(channel)
        }
        val title = alarm.label.ifBlank { taskTitle ?: context.getString(R.string.alarm_default_label) }
        val text = taskTitle?.let { context.getString(R.string.alarm_task_notification, it) }
            ?: context.getString(R.string.alarm_notification_text)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_alarm_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(alarm.id.toInt(), notification)
        } catch (_: SecurityException) {
            // Android 13+ notification access is requested by the Alarms screen.
        }
    }

    companion object { private const val FALLBACK_CHANNEL_ID = "tima_alarm_system_default" }
}
