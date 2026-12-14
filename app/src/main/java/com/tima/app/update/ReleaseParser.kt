package com.tima.app.update

import org.json.JSONException
import org.json.JSONObject

/** Turns a GitHub "latest release" API response into a [ReleaseInfo]. Pure, unit-tested. */
object ReleaseParser {

    fun parse(json: String): ReleaseInfo {
        try {
            val root = JSONObject(json)
            if (root.optBoolean("draft") || root.optBoolean("prerelease")) throw UpdateException(UpdateError.NO_RELEASE)

            val tag = root.getString("tag_name")
            val assets = root.optJSONArray("assets") ?: throw UpdateException(UpdateError.NO_APK)

            var apk: JSONObject? = null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.getString("name").endsWith(".apk", ignoreCase = true) && a.optString("state", "uploaded") == "uploaded") {
                    apk = a
                    break
                }
            }
            if (apk == null) throw UpdateException(UpdateError.NO_APK)

            val apkName = apk.getString("name")
            val apkUrl = apk.getString("browser_download_url")
            if (!UpdateConfig.isTrustedAssetUrl(apkUrl)) throw UpdateException(UpdateError.UNTRUSTED_SOURCE)

            val digest = if (apk.isNull("digest")) null else apk.getString("digest")
            val sha256 = digest?.takeIf { it.startsWith("sha256:", ignoreCase = true) }?.substringAfter(':')?.lowercase()

            var shaUrl: String? = null
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.getString("name") == "$apkName.sha256") {
                    shaUrl = a.getString("browser_download_url").takeIf(UpdateConfig::isTrustedAssetUrl)
                }
            }

            val notes = if (root.isNull("body")) "" else root.getString("body")
            val title = if (root.isNull("name")) "" else root.getString("name")

            return ReleaseInfo(
                tag = tag,
                versionName = tag.removePrefix("v").removePrefix("V"),
                title = title.ifBlank { tag },
                notes = notes,
                apkName = apkName,
                apkUrl = apkUrl,
                apkSize = apk.optLong("size", -1L),
                sha256 = sha256,
                sha256AssetUrl = shaUrl,
            )
        } catch (e: JSONException) {
            throw UpdateException(UpdateError.BAD_RESPONSE, e)
        }
    }
}

/** Short plain-text version of release notes for the Settings screen. */
object ReleaseNotes {
    fun summarize(markdown: String, maxChars: Int = 280): String {
        val cleaned = markdown.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { line ->
                line.trimStart('#', ' ')
                    .replace(Regex("\\[([^\\]]*)]\\([^)]*\\)"), "$1")
                    .replace("**", "").replace("__", "").replace("`", "")
                    .replace(Regex("^[-*]\\s+"), "• ")
            }
            .joinToString("\n")
        return if (cleaned.length <= maxChars) cleaned else cleaned.take(maxChars).trimEnd() + "…"
    }
}
