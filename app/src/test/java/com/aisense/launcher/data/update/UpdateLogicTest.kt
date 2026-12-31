package com.aisense.launcher.data.update

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateLogicTest {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun parseManifest_andCompare_updateAvailable() {
        val manifest = json.decodeFromString(
            UpdateManifest.serializer(),
            """
            {
              "versionCode": 2,
              "versionName": "1.1",
              "apkUrl": "https://example.com/app.apk",
              "notes": "New features",
              "publishedAt": "2026-12-31",
              "sha256": "abc123"
            }
            """.trimIndent()
        )
        val result = UpdateLogic.compare(installedVersionCode = 1, manifest = manifest)
        assertTrue(result.updateAvailable)
        assertFalse(result.isUpToDate)
        assertEquals(2, result.manifest?.versionCode)
        assertEquals("1.1", result.manifest?.versionName)
    }

    @Test
    fun compare_upToDate_whenSameOrNewerInstalled() {
        val manifest = UpdateManifest(versionCode = 2, versionName = "1.1", apkUrl = "https://example.com/app.apk")
        assertFalse(UpdateLogic.isUpdateAvailable(2, manifest))
        assertFalse(UpdateLogic.isUpdateAvailable(3, manifest))
        val result = UpdateLogic.compare(2, manifest)
        assertTrue(result.isUpToDate)
        assertFalse(result.updateAvailable)
    }

    @Test
    fun compare_noUpdateWhenNoApkUrl() {
        val manifest = UpdateManifest(versionCode = 9, versionName = "9.0", apkUrl = "")
        assertFalse(UpdateLogic.isUpdateAvailable(1, manifest))
    }

    @Test
    fun manifestFromGitHubRelease_parsesApkAsset() {
        val release = GitHubRelease(
            tag_name = "v2",
            name = "v1.1",
            body = "versionCode: 2\n- Added updates",
            draft = false,
            prerelease = false,
            published_at = "2026-12-31T00:00:00Z",
            assets = listOf(GitHubReleaseAsset(name = "AI-Sense-Launcher-v1.1.apk", browser_download_url = "https://github.com/x/y/releases/download/v2/app.apk"))
        )
        val manifest = UpdateLogic.manifestFromRelease(release)
        assertEquals(2, manifest?.versionCode)
        assertEquals("https://github.com/x/y/releases/download/v2/app.apk", manifest?.apkUrl)
        assertTrue(manifest?.notes?.contains("Added updates") == true)
    }
}

