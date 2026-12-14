package com.tima.app.update

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Downloads the release APK into the app's private cache (never to shared storage). */
class ApkDownloader(private val context: Context) {

    private val dir get() = File(context.cacheDir, "updates")

    fun clear() {
        dir.listFiles()?.forEach { it.delete() }
    }

    /** Expected SHA-256 (hex) from GitHub's asset digest or our `.sha256` asset; null when neither exists. */
    suspend fun expectedSha256(release: ReleaseInfo): String? = withContext(Dispatchers.IO) {
        release.sha256?.let { return@withContext it }
        val url = release.sha256AssetUrl ?: return@withContext null
        try {
            val conn = open(url)
            try {
                conn.inputStream.bufferedReader().use { it.readText() }
                    .trim().substringBefore(' ').lowercase()
                    .takeIf { Regex("[0-9a-f]{64}").matches(it) }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            null // optional check: fall back to the signature verification
        }
    }

    suspend fun download(release: ReleaseInfo, onProgress: (Float?) -> Unit): File = withContext(Dispatchers.IO) {
        if (!UpdateConfig.isTrustedAssetUrl(release.apkUrl)) throw UpdateException(UpdateError.UNTRUSTED_SOURCE)
        dir.mkdirs()
        clear()
        val part = File(dir, "tima-update.apk.part")
        val target = File(dir, "tima-update.apk")
        try {
            val conn = open(release.apkUrl)
            try {
                val total = conn.contentLengthLong.takeIf { it > 0 } ?: release.apkSize.takeIf { it > 0 }
                var done = 0L
                var lastPercent = -1
                conn.inputStream.use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            done += n
                            if (total != null) {
                                val percent = (done * 100 / total).toInt()
                                if (percent != lastPercent) {
                                    lastPercent = percent
                                    onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                                }
                            } else if (lastPercent != -2) {
                                lastPercent = -2
                                onProgress(null)
                            }
                        }
                    }
                }
                if (total != null && done != total) throw UpdateException(UpdateError.DOWNLOAD_FAILED)
            } finally {
                conn.disconnect()
            }
            if (!part.renameTo(target)) throw UpdateException(UpdateError.STORAGE)
            target
        } catch (e: UpdateException) {
            part.delete()
            throw e
        } catch (e: IOException) {
            part.delete()
            val noSpace = e.message?.contains("ENOSPC", ignoreCase = true) == true
            throw UpdateException(if (noSpace) UpdateError.STORAGE else UpdateError.DOWNLOAD_FAILED, e)
        } catch (e: Throwable) {
            part.delete()
            throw e
        }
    }

    /** Opens an https connection and checks the final (post-redirect) host is a GitHub host. */
    private fun open(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "TIMA-Android-Updater")
        try {
            if (conn.responseCode !in 200..299) throw UpdateException(UpdateError.DOWNLOAD_FAILED)
            val finalUrl = conn.url
            if (finalUrl.protocol != "https" || !UpdateConfig.isTrustedDownloadHost(finalUrl.host)) {
                throw UpdateException(UpdateError.UNTRUSTED_SOURCE)
            }
        } catch (e: Exception) {
            conn.disconnect()
            throw e
        }
        return conn
    }
}
