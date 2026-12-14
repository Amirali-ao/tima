package com.tima.app.update

import java.io.File

/** The only place updates may come from: published releases of the official TIMA repository. */
object UpdateConfig {
    const val OWNER = "Amirali-ao"
    const val REPO = "tima"
    const val LATEST_RELEASE_API = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    private const val DOWNLOAD_PREFIX = "https://github.com/$OWNER/$REPO/releases/download/"

    fun isTrustedAssetUrl(url: String): Boolean = url.startsWith(DOWNLOAD_PREFIX)

    /** GitHub redirects release downloads to its own storage hosts; nothing else is accepted. */
    fun isTrustedDownloadHost(host: String): Boolean =
        host == "github.com" || host.endsWith(".githubusercontent.com") || host == "githubusercontent.com"
}

data class ReleaseInfo(
    val tag: String,
    val versionName: String,
    val title: String,
    val notes: String,
    val apkName: String,
    val apkUrl: String,
    val apkSize: Long,
    /** SHA-256 published by GitHub for the asset, if available. */
    val sha256: String?,
    /** URL of a `<apk>.sha256` asset uploaded by our workflow, if present. */
    val sha256AssetUrl: String?,
)

enum class UpdateError {
    NETWORK, SERVER, NO_APK, BAD_RESPONSE, DOWNLOAD_FAILED, STORAGE,
    UNTRUSTED_SOURCE, CHECKSUM_MISMATCH, PACKAGE_MISMATCH, SIGNATURE_MISMATCH, NOT_NEWER, INSTALL_UNAVAILABLE,

    /** No published release exists (yet). Treated as "nothing to update", not as a failure. */
    NO_RELEASE,
}

class UpdateException(val error: UpdateError, cause: Throwable? = null) : Exception(error.name, cause)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: ReleaseInfo) : UpdateUiState
    data class NeedsInstallPermission(val release: ReleaseInfo) : UpdateUiState

    /** [progress] is 0..1, or null while the size is unknown. */
    data class Downloading(val release: ReleaseInfo, val progress: Float?) : UpdateUiState
    data class Verifying(val release: ReleaseInfo) : UpdateUiState
    data class ReadyToInstall(val release: ReleaseInfo, val file: File) : UpdateUiState
    data class Failed(val error: UpdateError, val release: ReleaseInfo? = null) : UpdateUiState
}
