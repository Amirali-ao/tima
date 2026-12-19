package com.tima.app.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/** Restarts the ringing service for a user-requested snooze occurrence. */
class AlarmSnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val service = Intent(context, AlarmRingingService::class.java)
            .putExtra(AlarmRingingService.EXTRA_ID, intent.getLongExtra(AlarmRingingService.EXTRA_ID, 0L))
            .putExtra(AlarmRingingService.EXTRA_LABEL, intent.getStringExtra(AlarmRingingService.EXTRA_LABEL))
            .putExtra(AlarmRingingService.EXTRA_HOUR, intent.getIntExtra(AlarmRingingService.EXTRA_HOUR, 0))
            .putExtra(AlarmRingingService.EXTRA_MINUTE, intent.getIntExtra(AlarmRingingService.EXTRA_MINUTE, 0))
            .putExtra(AlarmRingingService.EXTRA_VOLUME, intent.getIntExtra(AlarmRingingService.EXTRA_VOLUME, 100))
            .putExtra(AlarmRingingService.EXTRA_VIBRATE, intent.getBooleanExtra(AlarmRingingService.EXTRA_VIBRATE, true))
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(service)
            else context.startService(service)
        } catch (_: Exception) {
            // The alarm service notification remains the platform fallback if launch is restricted.
        }
    }
}
