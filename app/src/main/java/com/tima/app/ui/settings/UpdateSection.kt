@file:OptIn(ExperimentalMaterial3Api::class)

package com.tima.app.ui.settings

import androidx.annotation.StringRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tima.app.R
import com.tima.app.ui.components.GroupDivider
import com.tima.app.ui.components.SettingsGroup
import com.tima.app.ui.components.SettingsRow
import com.tima.app.ui.util.currentLocale
import com.tima.app.ui.util.formatPercent
import com.tima.app.update.ReleaseInfo
import com.tima.app.update.ReleaseNotes
import com.tima.app.update.UpdateError
import com.tima.app.update.UpdateUiState
import com.tima.app.update.UpdateViewModel

/** "App Updates" group of the Settings screen: checks GitHub Releases and installs newer TIMA builds. */
@Composable
fun UpdateSection(modifier: Modifier = Modifier) {
    val vm: UpdateViewModel = viewModel(factory = UpdateViewModel.Factory)
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.onResume() }

    val working = state is UpdateUiState.Checking || state is UpdateUiState.Downloading || state is UpdateUiState.Verifying

    val subtitle = when (state) {
        UpdateUiState.Checking -> stringResource(R.string.update_checking)
        UpdateUiState.UpToDate -> stringResource(R.string.update_up_to_date)
        else -> stringResource(R.string.update_installed_version, vm.installedVersion)
    }

    val checkingIndicator: (@Composable () -> Unit)? =
        if (state is UpdateUiState.Checking) {
            @Composable { CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp) }
        } else {
            null
        }

    SettingsGroup(modifier, title = stringResource(R.string.update_section)) {
        SettingsRow(
            icon = Icons.Rounded.SystemUpdate,
            title = stringResource(R.string.update_check),
            subtitle = subtitle,
            onClick = if (working) null else vm::check,
            trailing = checkingIndicator,
        )
        Column(Modifier.animateContentSize(tween(250))) {
            when (val s = state) {
                is UpdateUiState.Available -> {
                    GroupDivider()
                    AvailablePanel(s.release, onUpdate = { vm.startUpdate(s.release) })
                }
                is UpdateUiState.NeedsInstallPermission -> {
                    GroupDivider()
                    MessagePanel(R.string.update_permission_text, R.string.update_permission_button, vm::openInstallPermissionSettings)
                }
                is UpdateUiState.Downloading -> {
                    GroupDivider()
                    ProgressPanel(R.string.update_downloading, s.progress, onCancel = vm::cancel)
                }
                is UpdateUiState.Verifying -> {
                    GroupDivider()
                    ProgressPanel(R.string.update_verifying, null, onCancel = null)
                }
                is UpdateUiState.ReadyToInstall -> {
                    GroupDivider()
                    MessagePanel(R.string.update_ready, R.string.update_install, vm::install)
                }
                is UpdateUiState.Failed -> {
                    GroupDivider()
                    val retry = s.release
                    MessagePanel(
                        text = s.error.messageRes(),
                        action = R.string.update_retry,
                        isError = true,
                        onAction = { if (retry != null && s.error.isDownloadStage()) vm.startUpdate(retry) else vm.check() },
                    )
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun AvailablePanel(release: ReleaseInfo, onUpdate: () -> Unit) {
    val notes = ReleaseNotes.summarize(release.notes).ifBlank { stringResource(R.string.update_notes_default) }
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.update_available_badge),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            )
            Text(
                stringResource(R.string.update_available_title, release.versionName),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onUpdate, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Text(stringResource(R.string.update_now))
        }
    }
}

@Composable
private fun ProgressPanel(@StringRes label: Int, progress: Float?, onCancel: (() -> Unit)?) {
    val animated by animateFloatAsState(progress ?: 0f, tween(250), label = "dl")
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
            if (progress != null) {
                Text(formatPercent(currentLocale(), progress), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        if (progress != null) {
            LinearProgressIndicator(progress = { animated }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)))
        } else {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)))
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel) { Text(stringResource(R.string.common_cancel)) }
        }
    }
}

@Composable
private fun MessagePanel(@StringRes text: Int, @StringRes action: Int, onAction: () -> Unit, isError: Boolean = false) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            stringResource(text),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(0.dp))
        Button(onClick = onAction, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
            Text(stringResource(action))
        }
    }
}

@StringRes
private fun UpdateError.messageRes(): Int = when (this) {
    UpdateError.NETWORK -> R.string.update_error_network
    UpdateError.SERVER -> R.string.update_error_server
    UpdateError.NO_APK -> R.string.update_error_no_apk
    UpdateError.BAD_RESPONSE, UpdateError.NO_RELEASE -> R.string.update_error_bad_response
    UpdateError.DOWNLOAD_FAILED -> R.string.update_error_download
    UpdateError.STORAGE -> R.string.update_error_storage
    UpdateError.UNTRUSTED_SOURCE -> R.string.update_error_untrusted
    UpdateError.CHECKSUM_MISMATCH -> R.string.update_error_checksum
    UpdateError.PACKAGE_MISMATCH -> R.string.update_error_package
    UpdateError.SIGNATURE_MISMATCH -> R.string.update_error_signature
    UpdateError.NOT_NEWER -> R.string.update_error_not_newer
    UpdateError.INSTALL_UNAVAILABLE -> R.string.update_error_install
}

private fun UpdateError.isDownloadStage(): Boolean = when (this) {
    UpdateError.DOWNLOAD_FAILED, UpdateError.STORAGE, UpdateError.INSTALL_UNAVAILABLE -> true
    else -> false
}
