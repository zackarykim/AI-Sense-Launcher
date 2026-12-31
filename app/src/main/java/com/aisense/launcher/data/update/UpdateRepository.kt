package com.aisense.launcher.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsChannel
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

class UpdateRepository(private val context: Context) {
    companion object {
        const val UPDATE_MANIFEST_URL =
            "https://raw.githubusercontent.com/zackarykim/AI-Sense-Launcher/main/update.json"
        const val RELEASES_API_URL =
            "https://api.github.com/repos/zackarykim/AI-Sense-Launcher/releases?per_page=10"
        const val CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L
    }

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val client = HttpClient(Android) {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 10000
            socketTimeoutMillis = 15000
        }
    }

    suspend fun checkForUpdate(installedVersionCode: Int): UpdateCheckResult = withContext(Dispatchers.IO) {
        // Primary: raw update.json (cache-busted)
        try {
            val manifest: UpdateManifest = client.get(UPDATE_MANIFEST_URL) {
                url { parameters.append("t", System.currentTimeMillis().toString()) }
                header("Accept", "application/json")
                header("User-Agent", "AI-Sense-Launcher-Updater")
            }.body()
            if (manifest.versionCode > 0 && manifest.apkUrl.startsWith("https://")) {
                val result = UpdateLogic.compare(installedVersionCode, manifest)
                return@withContext result.copy(source = "update.json")
            }
        } catch (_: Exception) {
            // fall through to releases API
        }

        // Fallback: GitHub Releases API
        try {
            val releases: List<GitHubRelease> = client.get(RELEASES_API_URL) {
                header("Accept", "application/vnd.github+json")
                header("User-Agent", "AI-Sense-Launcher-Updater")
            }.body()
            val release = releases.firstOrNull { !it.draft && !it.prerelease && it.assets.any { a -> a.name.endsWith(".apk", true) } }
            val manifest = release?.let { UpdateLogic.manifestFromRelease(it) }
            if (manifest != null && manifest.versionCode > 0) {
                val result = UpdateLogic.compare(installedVersionCode, manifest)
                return@withContext result.copy(source = "github-release")
            }
            return@withContext UpdateCheckResult(error = "No release update found")
        } catch (e: Exception) {
            return@withContext UpdateCheckResult(error = e.message ?: "Unable to check for updates")
        }
    }

    suspend fun downloadApk(
        manifest: UpdateManifest,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val url = manifest.apkUrl
            require(url.startsWith("https://")) { "Update URL must use HTTPS" }
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            // clean old downloads
            updatesDir.listFiles()?.forEach { it.delete() }
            val fileName = "AI-Sense-Launcher-v${manifest.versionName}-${manifest.versionCode}.apk"
            val outFile = File(updatesDir, fileName)
            val response = client.get(url) {
                header("User-Agent", "AI-Sense-Launcher-Updater")
            }
            val channel = response.bodyAsChannel()
            val total = response.headers["Content-Length"]?.toLongOrNull() ?: -1L
            var read = 0L
            FileOutputStream(outFile).use { output ->
                val input = channel.toInputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val n = input.read(buffer)
                    if (n <= 0) break
                    output.write(buffer, 0, n)
                    read += n
                    if (total > 0) onProgress(((read * 100) / total).toInt().coerceIn(0, 100))
                }
                output.flush()
            }
            if (manifest.sha256.isNotBlank()) {
                val actual = sha256(outFile)
                if (!actual.equals(manifest.sha256.trim(), ignoreCase = true)) {
                    outFile.delete()
                    return@withContext Result.failure(IllegalStateException("SHA-256 mismatch"))
                }
            }
            onProgress(100)
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else true
    }

    fun openUnknownAppSourcesSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun launchInstaller(apkFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

