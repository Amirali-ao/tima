package com.tima.app.platform

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tima.app.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Lock-screen alarm UI launched by the alarm's full-screen notification intent. */
class AlarmRingingActivity : ComponentActivity() {
    private var alarmId: Long = 0L
    private var alarmLabel: String = ""
    private var alarmHour: Int = 0
    private var alarmMinute: Int = 0
    private var volume: Int = 100
    private var vibrate: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            )
        }
        readAlarm(intent)
        setContent {
            MaterialTheme {
                AlarmRingingContent(
                    label = alarmLabel.ifBlank { getString(R.string.alarm_default_label) },
                    time = LocalTime.of(alarmHour.coerceIn(0, 23), alarmMinute.coerceIn(0, 59))
                        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())),
                    onDismiss = { stopAlarm(); finish() },
                    onSnooze = { snoozeAlarm(); finish() },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readAlarm(intent)
        recreate()
    }

    private fun readAlarm(intent: Intent?) {
        alarmId = intent?.getLongExtra(AlarmRingingService.EXTRA_ID, 0L) ?: 0L
        alarmLabel = intent?.getStringExtra(AlarmRingingService.EXTRA_LABEL).orEmpty()
        alarmHour = intent?.getIntExtra(AlarmRingingService.EXTRA_HOUR, 0) ?: 0
        alarmMinute = intent?.getIntExtra(AlarmRingingService.EXTRA_MINUTE, 0) ?: 0
        volume = intent?.getIntExtra(AlarmRingingService.EXTRA_VOLUME, 100) ?: 100
        vibrate = intent?.getBooleanExtra(AlarmRingingService.EXTRA_VIBRATE, true) ?: true
    }

    private fun stopAlarm() {
        startService(Intent(this, AlarmRingingService::class.java).setAction(AlarmRingingService.ACTION_STOP))
    }

    private fun snoozeAlarm() {
        startService(
            Intent(this, AlarmRingingService::class.java)
                .setAction(AlarmRingingService.ACTION_SNOOZE)
                .putExtra(AlarmRingingService.EXTRA_ID, alarmId)
                .putExtra(AlarmRingingService.EXTRA_LABEL, alarmLabel)
                .putExtra(AlarmRingingService.EXTRA_HOUR, alarmHour)
                .putExtra(AlarmRingingService.EXTRA_MINUTE, alarmMinute)
                .putExtra(AlarmRingingService.EXTRA_VOLUME, volume)
                .putExtra(AlarmRingingService.EXTRA_VIBRATE, vibrate),
        )
    }
}

@Composable
private fun AlarmRingingContent(
    label: String,
    time: String,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            androidx.compose.material3.Icon(
                Icons.Rounded.Alarm,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(64.dp),
            )
            Spacer(Modifier.height(28.dp))
            Text(label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(time, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.alarm_time_to_wake), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(48.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(62.dp)) {
                Text(stringResource(R.string.alarm_dismiss), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onSnooze, modifier = Modifier.fillMaxWidth().height(58.dp)) {
                Text(stringResource(R.string.alarm_snooze_action), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
