package com.tima.app.update

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Reads the latest published release through the official GitHub Releases API (no token needed). */
class GitHubReleaseClient {

    /** Blocking; call from a background dispatcher. */
    fun fetchLatest(): ReleaseInfo {
        val conn = URL(UpdateConfig.LATEST_RELEASE_API).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 20_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        conn.setRequestProperty("User-Agent", "TIMA-Android-Updater")
        try {
            val code = conn.responseCode
            return when {
                code == 404 -> throw UpdateException(UpdateError.NO_RELEASE)
                code in 200..299 -> ReleaseParser.parse(conn.inputStream.bufferedReader().use { it.readText() })
                else -> throw UpdateException(UpdateError.SERVER)
            }
        } catch (e: UpdateException) {
            throw e
        } catch (e: IOException) {
            throw UpdateException(UpdateError.NETWORK, e)
        } finally {
            conn.disconnect()
        }
    }
}
