package com.tima.app.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.content.pm.SigningInfo
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.security.MessageDigest

/**
 * Checks a downloaded APK before the installer is opened:
 *  1. SHA-256 matches the value published with the release (when one is published),
 *  2. it is the same application id as the installed app,
 *  3. it has a higher version code,
 *  4. it is signed with the same certificate as the installed app.
 * (Android itself enforces 4 again at install time.)
 */
class ApkVerifier(private val context: Context) {

    @Suppress("DEPRECATION")
    fun verify(file: File, expectedSha256: String?) {
        if (expectedSha256 != null && !sha256Hex(file).equals(expectedSha256, ignoreCase = true)) {
            throw UpdateException(UpdateError.CHECKSUM_MISMATCH)
        }
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES

        val archive = pm.getPackageArchiveInfo(file.absolutePath, flags) ?: throw UpdateException(UpdateError.PACKAGE_MISMATCH)
        if (archive.packageName != context.packageName) throw UpdateException(UpdateError.PACKAGE_MISMATCH)

        val installed = try {
            pm.getPackageInfo(context.packageName, flags)
        } catch (e: PackageManager.NameNotFoundException) {
            throw UpdateException(UpdateError.PACKAGE_MISMATCH, e)
        }
        if (PackageInfoCompat.getLongVersionCode(archive) <= PackageInfoCompat.getLongVersionCode(installed)) {
            throw UpdateException(UpdateError.NOT_NEWER)
        }

        val installedCerts = certificates(installed, includeHistory = false)
        val archiveCerts = certificates(archive, includeHistory = true)
        if (installedCerts.isEmpty() || !archiveCerts.containsAll(installedCerts)) {
            throw UpdateException(UpdateError.SIGNATURE_MISMATCH)
        }
    }

    @Suppress("DEPRECATION")
    private fun certificates(info: PackageInfo, includeHistory: Boolean): Set<String> {
        val signatures: Array<Signature>? = if (Build.VERSION.SDK_INT >= 28) {
            val signing: SigningInfo? = info.signingInfo
            when {
                signing == null -> null
                signing.hasMultipleSigners() -> signing.apkContentsSigners
                includeHistory -> signing.signingCertificateHistory
                else -> signing.apkContentsSigners
            }
        } else {
            info.signatures
        }
        return signatures?.map { sha256Hex(it.toByteArray()) }?.toSet().orEmpty()
    }

    companion object {
        fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        fun sha256Hex(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
