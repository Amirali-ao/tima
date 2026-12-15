package com.tima.app.ui.alarms

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tima.app.R
import com.tima.app.core.LanguageManager
import com.tima.app.core.PlannerTime
import com.tima.app.data.db.AlarmEntity
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AlarmScreen(viewModel: AlarmViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    var exactAllowed by remember { mutableStateOf(viewModel.canScheduleExactAlarms()) }
    var notificationsAllowed by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }
    var editing by remember { mutableStateOf<AlarmEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactAllowed = viewModel.canScheduleExactAlarms()
                notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                if (exactAllowed) viewModel.rescheduleEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val exactPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        exactAllowed = viewModel.canScheduleExactAlarms()
        if (exactAllowed) viewModel.rescheduleEnabled()
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsAllowed = it
    }
    var pendingSound by remember { mutableStateOf<(String) -> Unit>({}) }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            pendingSound(uri.toString())
        }
    }

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.screen_alarms), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.alarm_screen_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { editing = null; showEditor = true }) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.alarm_add))
            }
        }
        if (!exactAllowed || !notificationsAllowed) {
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.alarm_permissions_title), style = MaterialTheme.typography.titleSmall)
                    if (!exactAllowed) {
                        Text(stringResource(R.string.alarm_exact_permission_explanation), style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { exactPermissionLauncher.launch(viewModel.exactAlarmSettingsIntent()) }) {
                            Text(stringResource(R.string.alarm_allow_exact))
                        }
                    }
                    if (!notificationsAllowed && Build.VERSION.SDK_INT >= 33) {
                        Text(stringResource(R.string.alarm_notification_permission_explanation), style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text(stringResource(R.string.alarm_allow_notifications))
                        }
                    }
                }
            }
        }
        if (alarms.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.Alarm, null, Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.alarm_empty_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.alarm_empty_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { editing = null; showEditor = true }, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.alarm_add))
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onToggle = { viewModel.setEnabled(alarm.id, it) },
                        onEdit = { editing = alarm; showEditor = true },
                        onDelete = { viewModel.delete(alarm.id) },
                    )
                }
                item { Spacer(Modifier.padding(bottom = 18.dp)) }
            }
        }
    }

    if (showEditor) {
        AlarmDialog(
            initial = editing,
            onDismiss = { showEditor = false; editing = null },
            onSave = { label, hour, minute, repeatMask, soundId, vibrate, enabled ->
                viewModel.save(editing?.id, label, hour, minute, repeatMask, soundId, vibrate, enabled)
                showEditor = false
                editing = null
            },
            onPickSound = { callback ->
                pendingSound = callback
                audioPicker.launch(arrayOf("audio/*"))
            },
            onPreviewSound = viewModel::previewSound,
            onStopPreview = viewModel::stopPreview,
            onDelete = { editing?.let { viewModel.delete(it.id) }; showEditor = false; editing = null },
        )
    }
}

@Composable
private fun AlarmCard(
    alarm: AlarmEntity,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val locale = Locale.forLanguageTag(LanguageManager.current().tag)
    val days = DayOfWeek.entries.filter { alarm.repeatMask and (1 shl (it.value - 1)) != 0 }
        .joinToString(" · ") { it.getDisplayName(TextStyle.SHORT, locale) }
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onEdit),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("%02d:%02d".format(alarm.hour, alarm.minute), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text(alarm.label.ifBlank { stringResource(R.string.alarm_default_label) }, style = MaterialTheme.typography.titleSmall)
                Text(if (days.isBlank()) stringResource(R.string.alarm_one_time) else days, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = alarm.enabled, onCheckedChange = onToggle)
            IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.alarm_edit)) }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.common_delete)) }
        }
    }
}

@Composable
private fun AlarmDialog(
    initial: AlarmEntity?,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Int, String, Boolean, Boolean) -> Unit,
    onPickSound: ((String) -> Unit) -> Unit,
    onPreviewSound: (String) -> Unit,
    onStopPreview: () -> Unit,
    onDelete: () -> Unit,
) {
    var label by remember(initial) { mutableStateOf(initial?.label.orEmpty()) }
    var time by remember(initial) { mutableStateOf("%02d:%02d".format(initial?.hour ?: 8, initial?.minute ?: 0)) }
    var repeatMask by remember(initial) { mutableStateOf(initial?.repeatMask ?: 0) }
    var soundId by remember(initial) { mutableStateOf(initial?.soundId ?: "classic") }
    var vibrate by remember(initial) { mutableStateOf(initial?.vibrate ?: true) }
    var enabled by remember(initial) { mutableStateOf(initial?.enabled ?: true) }
    val minutes = PlannerTime.parseClock(time)
    val timeValid = minutes != null
    val locale = Locale.forLanguageTag(LanguageManager.current().tag)
    val dayNames = DayOfWeek.entries.map { it.getDisplayName(TextStyle.SHORT, locale) }

    AlertDialog(
        onDismissRequest = { onStopPreview(); onDismiss() },
        title = { Text(stringResource(if (initial == null) R.string.alarm_new_title else R.string.alarm_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(label, { label = it.take(60) }, label = { Text(stringResource(R.string.alarm_label)) }, singleLine = true)
                OutlinedTextField(time, { time = it.take(5) }, label = { Text(stringResource(R.string.alarm_time)) }, placeholder = { Text("08:30") }, singleLine = true)
                if (!timeValid) Text(stringResource(R.string.planner_invalid_time), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.alarm_repeat_days), style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    DayOfWeek.entries.forEachIndexed { index, day ->
                        FilterChip(
                            selected = repeatMask and (1 shl index) != 0,
                            onClick = { repeatMask = repeatMask xor (1 shl index) },
                            label = { Text(dayNames[index]) },
                        )
                    }
                }
                Text(stringResource(R.string.alarm_sound), style = MaterialTheme.typography.labelMedium)
                Text(if (soundId == "classic") stringResource(R.string.alarm_default_sound) else stringResource(R.string.alarm_custom_sound), style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onPickSound { soundId = it } }) { Text(stringResource(R.string.alarm_choose_sound)) }
                    TextButton(onClick = { onPreviewSound(soundId) }) { Text(stringResource(R.string.alarm_preview_sound)) }
                    TextButton(onClick = onStopPreview) { Text(stringResource(R.string.alarm_stop_preview)) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.alarm_vibrate), Modifier.weight(1f))
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.alarm_enabled), Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { minutes?.let { onSave(label, it / 60, it % 60, repeatMask, soundId, vibrate, enabled) }; onStopPreview() },
                enabled = timeValid,
            ) { Text(stringResource(R.string.common_save)) }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = { onStopPreview(); onDelete() }) { Text(stringResource(R.string.common_delete)) }
                TextButton(onClick = { onStopPreview(); onDismiss() }) { Text(stringResource(R.string.common_cancel)) }
            }
        },
    )
}
