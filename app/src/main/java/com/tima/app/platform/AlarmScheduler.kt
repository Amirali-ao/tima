package com.tima.app.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.tima.app.MainActivity
import com.tima.app.data.db.AlarmEntity

/** Exact alarm scheduling backed by durable Room records. */
class AlarmScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()

    fun exactAlarmSettingsIntent(): Intent =
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${appContext.packageName}"))

    fun schedule(alarm: AlarmEntity): Boolean = scheduleAt(alarm, afterCurrentOccurrence = false)

    /** Used only after a repeating alarm fires; skips the current minute even if delivery was early. */
    fun scheduleAfterFiring(alarm: AlarmEntity): Boolean = scheduleAt(alarm, afterCurrentOccurrence = true)

    private fun scheduleAt(alarm: AlarmEntity, afterCurrentOccurrence: Boolean): Boolean {
        if (!alarm.enabled || !canScheduleExactAlarms()) return false
        val now = System.currentTimeMillis()
        val triggerAt = if (afterCurrentOccurrence) {
            AlarmTimeCalculator.nextTriggerAfterFiring(alarm, now)
        } else {
            AlarmTimeCalculator.nextTriggerMillis(alarm, now)
        } ?: return false
        val operation = alarmPendingIntent(alarm.id) ?: return false
        val showIntent = PendingIntent.getActivity(
            appContext,
            (alarm.id xor 0x5A5A5A5A).toInt(),
            Intent(appContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return runCatching {
            manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, showIntent), operation)
            true
        }.getOrDefault(false)
    }

    /** Schedules a one-off nine-minute snooze without changing the original alarm record. */
    fun scheduleSnooze(
        id: Long,
        label: String,
        hour: Int,
        minute: Int,
        volume: Int,
        vibrate: Boolean,
    ): Boolean {
        val intent = Intent(appContext, AlarmSnoozeReceiver::class.java)
            .setAction(ACTION_SNOOZE_ALARM)
            .putExtra(AlarmRingingService.EXTRA_ID, id)
            .putExtra(AlarmRingingService.EXTRA_LABEL, label)
            .putExtra(AlarmRingingService.EXTRA_HOUR, hour)
            .putExtra(AlarmRingingService.EXTRA_MINUTE, minute)
            .putExtra(AlarmRingingService.EXTRA_VOLUME, volume)
            .putExtra(AlarmRingingService.EXTRA_VIBRATE, vibrate)
        val operation = PendingIntent.getBroadcast(
            appContext,
            (id xor SNOOZE_REQUEST_CODE_MASK).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = System.currentTimeMillis() + SNOOZE_DELAY_MILLIS
        return if (canScheduleExactAlarms()) {
            runCatching {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, operation)
                true
            }.getOrElse {
                runCatching {
                    manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, operation)
                    true
                }.getOrDefault(false)
            }
        } else {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, operation)
                true
            }.getOrDefault(false)
        }
    }

    fun cancelSnooze(id: Long) {
        val intent = Intent(appContext, AlarmSnoozeReceiver::class.java).setAction(ACTION_SNOOZE_ALARM)
        val operation = PendingIntent.getBroadcast(
            appContext,
            (id xor SNOOZE_REQUEST_CODE_MASK).toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        manager.cancel(operation)
        operation.cancel()
    }

    fun cancel(id: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java)
            .setAction(ACTION_FIRE_ALARM)
            .putExtra(EXTRA_ALARM_ID, id)
        val operation = PendingIntent.getBroadcast(
            appContext,
            id.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        manager.cancel(operation)
        operation.cancel()
    }

    private fun alarmPendingIntent(id: Long): PendingIntent? {
        val intent = Intent(appContext, AlarmReceiver::class.java)
            .setAction(ACTION_FIRE_ALARM)
            .putExtra(EXTRA_ALARM_ID, id)
        return PendingIntent.getBroadcast(
            appContext,
            id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val ACTION_FIRE_ALARM = "com.tima.app.action.FIRE_ALARM"
        const val EXTRA_ALARM_ID = "com.tima.app.extra.ALARM_ID"
        private const val ACTION_SNOOZE_ALARM = "com.tima.app.action.SNOOZE_ALARM"
        private const val SNOOZE_DELAY_MILLIS = 9 * 60 * 1000L
        private const val SNOOZE_REQUEST_CODE_MASK = 0x2B2B2B2BL
    }
}
