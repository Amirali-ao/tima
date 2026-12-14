package com.tima.app.update

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UpdateViewModel(private val app: Application) : ViewModel() {

    private val client = GitHubReleaseClient()
    private val downloader = ApkDownloader(app)
    private val verifier = ApkVerifier(app)

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    private var job: Job? = null

    val installedVersion: String = try {
        app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()
    } catch (e: PackageManager.NameNotFoundException) {
        ""
    }

    private val busy: Boolean
        get() = when (_state.value) {
            is UpdateUiState.Checking, is UpdateUiState.Downloading, is UpdateUiState.Verifying -> true
            else -> false
        }

    fun check() {
        if (busy) return
        job = viewModelScope.launch {
            _state.value = UpdateUiState.Checking
            _state.value = try {
                val release = withContext(Dispatchers.IO) { client.fetchLatest() }
                if (VersionComparator.isNewer(release.versionName, installedVersion)) {
                    UpdateUiState.Available(release)
                } else {
                    UpdateUiState.UpToDate
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: UpdateException) {
                if (e.error == UpdateError.NO_RELEASE) UpdateUiState.UpToDate else UpdateUiState.Failed(e.error)
            } catch (e: Exception) {
                UpdateUiState.Failed(UpdateError.BAD_RESPONSE)
            }
        }
    }

    /** Download, verify, then open the Android installer. Needs the "install unknown apps" permission. */
    fun startUpdate(release: ReleaseInfo) {
        if (busy) return
        if (!ApkInstaller.canInstall(app)) {
            _state.value = UpdateUiState.NeedsInstallPermission(release)
            return
        }
        job = viewModelScope.launch {
            try {
                _state.value = UpdateUiState.Downloading(release, 0f)
                val expectedSha = downloader.expectedSha256(release)
                val file = downloader.download(release) { p -> _state.value = UpdateUiState.Downloading(release, p) }
                _state.value = UpdateUiState.Verifying(release)
                withContext(Dispatchers.IO) { verifier.verify(file, expectedSha) }
                _state.value = UpdateUiState.ReadyToInstall(release, file)
                launchInstaller(release, file)
            } catch (e: CancellationException) {
                throw e
            } catch (e: UpdateException) {
                downloader.clear()
                _state.value = UpdateUiState.Failed(e.error, release)
            } catch (e: Exception) {
                downloader.clear()
                _state.value = UpdateUiState.Failed(UpdateError.DOWNLOAD_FAILED, release)
            }
        }
    }

    fun install() {
        val s = _state.value as? UpdateUiState.ReadyToInstall ?: return
        launchInstaller(s.release, s.file)
    }

    fun cancel() {
        val release = when (val s = _state.value) {
            is UpdateUiState.Downloading -> s.release
            is UpdateUiState.Verifying -> s.release
            else -> return
        }
        job?.cancel()
        downloader.clear()
        _state.value = UpdateUiState.Available(release)
    }

    fun openInstallPermissionSettings() {
        try {
            app.startActivity(ApkInstaller.unknownSourcesSettingsIntent(app))
        } catch (e: ActivityNotFoundException) {
            val s = _state.value as? UpdateUiState.NeedsInstallPermission
            _state.value = UpdateUiState.Failed(UpdateError.INSTALL_UNAVAILABLE, s?.release)
        }
    }

    /** Called when the user comes back from the system settings page. */
    fun onResume() {
        val s = _state.value as? UpdateUiState.NeedsInstallPermission ?: return
        if (ApkInstaller.canInstall(app)) startUpdate(s.release)
    }

    private fun launchInstaller(release: ReleaseInfo, file: java.io.File) {
        try {
            app.startActivity(ApkInstaller.installIntent(app, file))
        } catch (e: Exception) {
            _state.value = UpdateUiState.Failed(UpdateError.INSTALL_UNAVAILABLE, release)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { UpdateViewModel(this[APPLICATION_KEY] as Application) }
        }
    }
}
