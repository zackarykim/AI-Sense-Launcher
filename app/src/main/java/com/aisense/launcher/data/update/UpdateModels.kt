package com.aisense.launcher.data.update

import kotlinx.serialization.Serializable

@Serializable
data class UpdateManifest(
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val notes: String = "",
    val publishedAt: String = "",
    val sha256: String = "",
    val minSupportedVersionCode: Int = 1
)

@Serializable
data class GitHubReleaseAsset(
    val name: String = "",
    val browser_download_url: String = "",
    val content_type: String? = null
)

@Serializable
data class GitHubRelease(
    val tag_name: String = "",
    val name: String = "",
    val body: String = "",
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val published_at: String = "",
    val assets: List<GitHubReleaseAsset> = emptyList()
)

data class UpdateCheckResult(
    val manifest: UpdateManifest? = null,
    val updateAvailable: Boolean = false,
    val isUpToDate: Boolean = false,
    val error: String? = null,
    val source: String = ""
)

object UpdateLogic {
    fun isUpdateAvailable(installedVersionCode: Int, manifest: UpdateManifest): Boolean {
        return manifest.versionCode > installedVersionCode && manifest.apkUrl.isNotBlank()
    }

    fun parseVersionCodeFromTag(tag: String): Int? {
        // Accept v2, v1.1, 1.1 etc; prefer explicit manifest versionCode when present.
        val cleaned = tag.trim().removePrefix("v").removePrefix("V")
        val major = cleaned.substringBefore('.').toIntOrNull() ?: return null
        // if tag is plain integer like v2 use it; else return null and rely on manifest
        return if (cleaned == major.toString()) major else null
    }

    fun manifestFromRelease(release: GitHubRelease): UpdateManifest? {
        val apk = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) } ?: return null
        val tagVersion = parseVersionCodeFromTag(release.tag_name)
        val versionName = release.tag_name.trim().removePrefix("v").removePrefix("V").ifBlank { release.name }
        val code = tagVersion ?: extractVersionCodeFromBody(release.body) ?: return null
        return UpdateManifest(
            versionCode = code,
            versionName = versionName,
            apkUrl = apk.browser_download_url,
            notes = release.body.ifBlank { release.name },
            publishedAt = release.published_at.take(10)
        )
    }

    fun extractVersionCodeFromBody(body: String): Int? {
        val regex = Regex("""versionCode\s*[:=]\s*(\d+)""")
        return regex.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    fun compare(installedVersionCode: Int, manifest: UpdateManifest?): UpdateCheckResult {
        if (manifest == null) return UpdateCheckResult(error = "No update manifest found")
        if (manifest.versionCode <= 0) return UpdateCheckResult(error = "Invalid update manifest")
        val available = isUpdateAvailable(installedVersionCode, manifest)
        return UpdateCheckResult(
            manifest = manifest,
            updateAvailable = available,
            isUpToDate = !available,
            source = "manifest"
        )
    }
}

