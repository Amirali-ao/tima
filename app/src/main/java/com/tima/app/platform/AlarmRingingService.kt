package com.tima.app.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.tima.app.MainActivity
import com.tima.app.R

/** Keeps a triggered alarm audible until the user explicitly stops it. */
class AlarmRingingService : Service() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val id = intent?.getLongExtra(EXTRA_ID, 0L) ?: 0L
        val label = intent?.getStringExtra(EXTRA_LABEL).orEmpty().ifBlank { getString(R.string.alarm_default_label) }
        val hour = intent?.getIntExtra(EXTRA_HOUR, 0) ?: 0
        val minute = intent?.getIntExtra(EXTRA_MINUTE, 0) ?: 0
        val volume = intent?.getIntExtra(EXTRA_VOLUME, 100) ?: 100
        val vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true
        if (intent?.action == ACTION_SNOOZE) {
            val scheduled = AlarmScheduler(this).scheduleSnooze(id, label, hour, minute, volume, vibrate)
            if (scheduled) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            return START_NOT_STICKY
        }

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification(id, label, hour, minute, volume, vibrate))
        startPlayback(volume.coerceIn(0, 100) / 100f)
        if (vibrate) startVibration()
        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(R.string.alarm_ringing_channel), NotificationManager.IMPORTANCE_HIGH).apply {
                    description = getString(R.string.alarm_ringing_description)
                    setSound(null, null)
                    enableVibration(false)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                },
            )
        }
    }

    private fun buildNotification(
        alarmId: Long,
        label: String,
        hour: Int,
        minute: Int,
        volume: Int,
        vibrate: Boolean,
    ): Notification {
        val alarmIntent = Intent(this, AlarmRingingActivity::class.java)
            .putExtra(EXTRA_ID, alarmId)
            .putExtra(EXTRA_LABEL, label)
            .putExtra(EXTRA_HOUR, hour)
            .putExtra(EXTRA_MINUTE, minute)
            .putExtra(EXTRA_VOLUME, volume)
            .putExtra(EXTRA_VIBRATE, vibrate)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val fullScreenIntent = PendingIntent.getActivity(
            this,
            (alarmId xor 0x41414141).toInt(),
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val openIntent = PendingIntent.getActivity(
            this, 41001,
            Intent(this, AlarmRingingActivity::class.java)
                .putExtras(alarmIntent)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this, (alarmId xor 0x6A6A6A6A).toInt(),
            Intent(this, AlarmRingingService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snoozeIntent = PendingIntent.getService(
            this, (alarmId xor 0x5B5B5B5B).toInt(),
            Intent(this, AlarmRingingService::class.java)
                .setAction(ACTION_SNOOZE)
                .putExtra(EXTRA_ID, alarmId)
                .putExtra(EXTRA_LABEL, label)
                .putExtra(EXTRA_HOUR, hour)
                .putExtra(EXTRA_MINUTE, minute)
                .putExtra(EXTRA_VOLUME, volume)
                .putExtra(EXTRA_VIBRATE, vibrate),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm_notification)
            .setContentTitle(label)
            .setContentText(getString(R.string.alarm_ringing_text))
            .setContentIntent(openIntent)
            .setFullScreenIntent(fullScreenIntent, true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(R.drawable.ic_alarm_notification, getString(R.string.alarm_snooze), snoozeIntent)
            .addAction(R.drawable.ic_alarm_notification, getString(R.string.alarm_stop), stopIntent)
            .build()
    }

    private fun startPlayback(volume: Float) {
        releasePlayer()
        val systemAlarmSound = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
            ?: Settings.System.DEFAULT_ALARM_ALERT_URI
        player = createPlayer(systemAlarmSound, volume, null)
            ?: if (systemAlarmSound != Settings.System.DEFAULT_ALARM_ALERT_URI) {
                createPlayer(Settings.System.DEFAULT_ALARM_ALERT_URI, volume, null)
            } else null
    }

    private fun createPlayer(uri: Uri, volume: Float, fallback: Uri?): MediaPlayer? {
        val candidate = MediaPlayer()
        return runCatching {
            candidate.setWakeMode(this@AlarmRingingService, android.os.PowerManager.PARTIAL_WAKE_LOCK)
            candidate.setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build(),
            )
            candidate.isLooping = true
            candidate.setVolume(volume, volume)
            candidate.setDataSource(this@AlarmRingingService, uri)
            candidate.setOnPreparedListener { it.start() }
            candidate.setOnErrorListener { failedPlayer, _, _ ->
                if (fallback != null) {
                    runCatching { failedPlayer.release() }
                    if (player === failedPlayer) player = createPlayer(fallback, volume, null)
                } else {
                    stopSelf()
                }
                true
            }
            candidate.prepareAsync()
            candidate
        }.getOrElse {
            runCatching { candidate.release() }
            null
        }
    }

    private fun startVibration() {
        val deviceVibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        vibrator = deviceVibrator
        if (deviceVibrator.hasVibrator()) {
            deviceVibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 350, 700), 0))
        }
    }

    private fun releasePlayer() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    override fun onDestroy() {
        releasePlayer()
        runCatching { vibrator?.cancel() }
        vibrator = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.tima.app.action.STOP_RINGING"
        const val ACTION_SNOOZE = "com.tima.app.action.SNOOZE_RINGING"
        const val EXTRA_ID = "alarm_id"
        const val EXTRA_LABEL = "alarm_label"
        const val EXTRA_HOUR = "alarm_hour"
        const val EXTRA_MINUTE = "alarm_minute"
        const val EXTRA_VOLUME = "alarm_volume"
        const val EXTRA_VIBRATE = "alarm_vibrate"
        private const val CHANNEL_ID = "tima_alarm_ringing"
        private const val NOTIFICATION_ID = 4100
    }
}
