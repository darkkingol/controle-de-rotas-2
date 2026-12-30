package com.controlederotas2.app.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.time.LocalDate

private const val RELEASES_URL =
    "https://api.github.com/repos/darkkingol/controle-de-rotas-2/releases/latest"
private const val UPDATE_PREFERENCES = "update_preferences"
private const val KEY_LAST_CHECK_DATE = "last_check_date"
private const val KEY_SKIPPED_VERSION = "skipped_version"

data class UpdateInfo(
    val version: String,
    val downloadUrl: String,
    val digest: String?,
    val notes: String
)

@Serializable
internal data class ReleaseAsset(
    val name: String,
    @SerialName("browser_download_url") val downloadUrl: String,
    val digest: String? = null
)

@Serializable
internal data class LatestRelease(
    @SerialName("tag_name") val tagName: String,
    val body: String? = null,
    val assets: List<ReleaseAsset> = emptyList()
)

private val releaseJson = Json { ignoreUnknownKeys = true }

fun parseVersion(raw: String): List<Int> =
    raw.trim().removePrefix("v").removePrefix("V")
        .substringBefore('-')
        .split('.')
        .mapNotNull { it.toIntOrNull() }

internal fun isTrustedDownloadUrl(url: String): Boolean {
    val parsed = runCatching { URL(url) }.getOrNull() ?: return false
    if (!parsed.protocol.equals("https", ignoreCase = true)) return false
    val host = parsed.host.lowercase()
    return host == "github.com" || host.endsWith(".githubusercontent.com")
}

fun isNewerVersion(latest: String, current: String): Boolean {
    val left = parseVersion(latest)
    val right = parseVersion(current)
    if (left.isEmpty() || right.isEmpty()) return false
    val size = maxOf(left.size, right.size)
    for (index in 0 until size) {
        val l = left.getOrElse(index) { 0 }
        val r = right.getOrElse(index) { 0 }
        if (l != r) return l > r
    }
    return false
}

internal fun pickApkAsset(release: LatestRelease): ReleaseAsset? =
    release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }

fun shouldCheckAutomatically(context: Context, today: LocalDate = LocalDate.now()): Boolean {
    val prefs = context.getSharedPreferences(UPDATE_PREFERENCES, Context.MODE_PRIVATE)
    return prefs.getString(KEY_LAST_CHECK_DATE, null) != today.toString()
}

fun markCheckedToday(context: Context, today: LocalDate = LocalDate.now()) {
    context.getSharedPreferences(UPDATE_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_LAST_CHECK_DATE, today.toString())
        .apply()
}

fun skippedVersion(context: Context): String? =
    context.getSharedPreferences(UPDATE_PREFERENCES, Context.MODE_PRIVATE)
        .getString(KEY_SKIPPED_VERSION, null)

fun markSkippedVersion(context: Context, version: String) {
    context.getSharedPreferences(UPDATE_PREFERENCES, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_SKIPPED_VERSION, version)
        .apply()
}

object UpdateManager {

    suspend fun checkLatest(currentVersion: String): UpdateInfo? = withContext(Dispatchers.IO) {
        val connection = (URL(RELEASES_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ControleDeRotas-2")
        }
        try {
            if (connection.responseCode != 200) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val release = releaseJson.decodeFromString<LatestRelease>(body)
            if (!isNewerVersion(release.tagName, currentVersion)) return@withContext null
            val asset = pickApkAsset(release) ?: return@withContext null
            if (!isTrustedDownloadUrl(asset.downloadUrl)) return@withContext null
            UpdateInfo(
                version = release.tagName.removePrefix("v").removePrefix("V"),
                downloadUrl = asset.downloadUrl,
                digest = asset.digest,
                notes = release.body.orEmpty().trim()
            )
        } finally {
            connection.disconnect()
        }
    }

    suspend fun downloadApk(
        context: Context,
        info: UpdateInfo,
        onProgress: (Float) -> Unit
    ): File = withContext(Dispatchers.IO) {
        if (!isTrustedDownloadUrl(info.downloadUrl)) {
            throw IllegalStateException("Origem do download não permitida.")
        }
        val dir = File(context.filesDir, "updates").apply { mkdirs() }
        val target = File(dir, "update-${info.version}.apk")
        val part = File(dir, "update-${info.version}.apk.part")
        val connection = (URL(info.downloadUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ControleDeRotas-2")
        }
        try {
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("Download retornou ${connection.responseCode}.")
            }
            val total = connection.contentLengthLong
            var downloaded = 0L
            connection.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (total > 0) onProgress(downloaded.toFloat() / total.toFloat())
                    }
                }
            }
            if (part.length() <= 0L) throw IllegalStateException("APK baixado está vazio.")
            verifyDigest(part, info.digest)
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) throw IllegalStateException("Falha ao salvar o APK.")
            target
        } finally {
            connection.disconnect()
            if (part.exists()) part.delete()
        }
    }

    private fun verifyDigest(file: File, digest: String?) {
        if (digest.isNullOrBlank()) return
        val expected = digest.substringAfter("sha256:", "").trim().lowercase()
        if (expected.isEmpty()) return
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(file.readBytes())
            .joinToString("") { "%02x".format(it) }
        if (actual != expected) {
            throw IllegalStateException("O APK baixado falhou na verificação de integridade.")
        }
    }

    fun canInstallPackages(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun installApk(context: Context, file: File): Boolean {
        if (!canInstallPackages(context)) {
            openInstallPermissionSettings(context)
            return false
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }
}
