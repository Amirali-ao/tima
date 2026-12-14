package com.tima.app

import com.tima.app.update.ReleaseNotes
import com.tima.app.update.ReleaseParser
import com.tima.app.update.UpdateError
import com.tima.app.update.UpdateException
import com.tima.app.update.VersionComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class UpdateLogicTest {

    @Test
    fun newerVersionsAreDetected() {
        assertTrue(VersionComparator.isNewer("v0.2.0", "0.1.0"))
        assertTrue(VersionComparator.isNewer("1.0.0", "0.9.9"))
        assertTrue(VersionComparator.isNewer("0.10.0", "0.9.0"))
        assertTrue(VersionComparator.isNewer("1.0.1", "1.0"))
    }

    @Test
    fun sameOrOlderVersionsAreNotUpdates() {
        assertFalse(VersionComparator.isNewer("v0.1.0", "0.1.0"))
        assertFalse(VersionComparator.isNewer("0.1.0", "0.1.0-debug"))
        assertFalse(VersionComparator.isNewer("0.1.0", "0.2.0"))
        assertFalse(VersionComparator.isNewer("1.0", "1.0.0"))
    }

    @Test
    fun unparsableRemoteVersionIsIgnored() {
        assertFalse(VersionComparator.isNewer("nightly", "0.1.0"))
        assertNull(VersionComparator.parse("abc"))
    }

    private val goodJson = """
        {"tag_name":"v0.2.0","name":"TIMA 0.2.0","draft":false,"prerelease":false,"body":"## What's new\n- **Faster** timeline",
         "assets":[
           {"name":"tima-v0.2.0.apk","state":"uploaded","size":1234,"digest":"sha256:ABCDEF",
            "browser_download_url":"https://github.com/Amirali-ao/tima/releases/download/v0.2.0/tima-v0.2.0.apk"},
           {"name":"tima-v0.2.0.apk.sha256","state":"uploaded","size":90,"digest":null,
            "browser_download_url":"https://github.com/Amirali-ao/tima/releases/download/v0.2.0/tima-v0.2.0.apk.sha256"}]}
    """.trimIndent()

    @Test
    fun parsesApkAndChecksumAssets() {
        val r = ReleaseParser.parse(goodJson)
        assertEquals("0.2.0", r.versionName)
        assertEquals("tima-v0.2.0.apk", r.apkName)
        assertEquals(1234L, r.apkSize)
        assertEquals("abcdef", r.sha256)
        assertTrue(r.sha256AssetUrl!!.endsWith(".apk.sha256"))
    }

    @Test
    fun rejectsDownloadsFromOtherRepositories() {
        val evil = goodJson.replace("Amirali-ao/tima", "someone-else/tima")
        try {
            ReleaseParser.parse(evil)
            fail("expected UpdateException")
        } catch (e: UpdateException) {
            assertEquals(UpdateError.UNTRUSTED_SOURCE, e.error)
        }
    }

    @Test
    fun releaseWithoutApkIsReported() {
        val json = """{"tag_name":"v1.0.0","draft":false,"prerelease":false,"assets":[]}"""
        try {
            ReleaseParser.parse(json)
            fail("expected UpdateException")
        } catch (e: UpdateException) {
            assertEquals(UpdateError.NO_APK, e.error)
        }
    }

    @Test
    fun draftsAndPrereleasesAreNotOffered() {
        try {
            ReleaseParser.parse(goodJson.replace("\"draft\":false", "\"draft\":true"))
            fail("expected UpdateException")
        } catch (e: UpdateException) {
            assertEquals(UpdateError.NO_RELEASE, e.error)
        }
    }

    @Test
    fun garbageResponseIsBadResponse() {
        try {
            ReleaseParser.parse("<html>rate limited</html>")
            fail("expected UpdateException")
        } catch (e: UpdateException) {
            assertEquals(UpdateError.BAD_RESPONSE, e.error)
        }
    }

    @Test
    fun releaseNotesAreSummarisedAsPlainText() {
        val text = ReleaseNotes.summarize("## What's new\n- **Faster** [timeline](https://x.y)\n\n- Fixes")
        assertEquals("What's new\n• Faster timeline\n• Fixes", text)
        assertTrue(ReleaseNotes.summarize("a".repeat(500), 100).endsWith("…"))
    }
}
