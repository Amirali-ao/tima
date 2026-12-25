package com.tima.app.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.tima.app.data.db.TimaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Restores enabled alarms after reboot, app replacement, and exact-alarm access changes. */
class AlarmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            var database: TimaDatabase? = null
            try {
                database = TimaDatabase.build(context)
                val scheduler = AlarmScheduler(context)
                if (scheduler.canScheduleExactAlarms()) {
                    database.alarmDao().getEnabled().forEach(scheduler::schedule)
                }
                // Reminders have an inexact fallback and must be restored even without exact-alarm access.
                ReminderScheduler(context).rescheduleAll(database)
            } catch (error: Exception) {
                Log.e("TIMA.AlarmBootReceiver", "Unable to restore scheduled alarms", error)
            } finally {
                database?.close()
                pending.finish()
            }
        }
    }
}
