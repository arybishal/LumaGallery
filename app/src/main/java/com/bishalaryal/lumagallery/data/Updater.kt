package com.bishalaryal.lumagallery.data

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** One GitHub Release that may be newer than the installed app. */
data class UpdateInfo(
    val version: String,          // tag without leading "v", e.g. "0.1.3"
    val notes: String,            // raw release body (markdown)
    val bullets: List<String>,    // feature bullets parsed from the notes
    val apkName: String?,         // null when the release has no APK asset
    val downloadUrl: String?,
    val apkSize: Long,            // bytes, 0 when unknown
)

data class UpdateCheck(
    val currentVersion: String,
    val latest: UpdateInfo,
    val isNewer: Boolean,
)

/**
 * In-app updater (v0.1.2): checks GitHub Releases for arybishal/LumaGallery,
 * downloads the APK asset in-app and hands it to the system installer.
 * No new dependencies — HttpURLConnection + org.json (both built into Android).
 * All network functions are blocking: call them from Dispatchers.IO.
 */
object Updater {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/arybishal/LumaGallery/releases/latest"
    private const val USER_AGENT = "LumaGallery-Android-Updater"
    private const val TIMEOUT_MS = 10_000
    private const val DOWNLOAD_TIMEOUT_MS = 30_000

    fun currentVersion(context: Context): String = try {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
    } catch (e: Exception) {
        "0.0.0"
    }

    fun hasNetwork(context: Context): Boolean = try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: Exception) {
        false
    }

    /** Semver-ish compare: numeric dot parts, suffixes ignored. >0 when a is newer. */
    fun compareVersions(a: String, b: String): Int {
        fun parts(v: String) = v.trim().removePrefix("v").removePrefix("V")
            .split(".").map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val pa = parts(a)
        val pb = parts(b)
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val diff = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
            if (diff != 0) return diff
        }
        return 0
    }

    /** Blocking. Throws IOException with an honest message on any failure. */
    fun checkForUpdate(context: Context): UpdateCheck {
        val json = JSONObject(httpGetText(LATEST_RELEASE_URL))
        val tag = json.optString("tag_name").trim()
        if (tag.isEmpty()) throw IOException("GitHub release has no version tag")
        val version = tag.removePrefix("v").removePrefix("V")
        val notes = json.optString("body")
        var apkName: String? = null
        var downloadUrl: String? = null
        var apkSize = 0L
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                if (name.startsWith("LumaGallery-v") && name.endsWith(".apk")) {
                    apkName = name
                    downloadUrl = asset.optString("browser_download_url")
                        .takeIf { it.isNotEmpty() }
                    apkSize = asset.optLong("size", 0L)
                    break
                }
            }
        }
        val current = currentVersion(context)
        return UpdateCheck(
            currentVersion = current,
            latest = UpdateInfo(
                version = version,
                notes = notes,
                bullets = parseBullets(notes),
                apkName = apkName,
                downloadUrl = downloadUrl,
                apkSize = apkSize,
            ),
            isNewer = compareVersions(version, current) > 0,
        )
    }

    /** Feature bullets: lines starting with "- " or "•", markdown stripped. */
    fun parseBullets(notes: String): List<String> = notes.lines()
        .map { it.trim() }
        .filter { it.startsWith("- ") || it.startsWith("•") }
        .map { line ->
            line.removePrefix("-").removePrefix("•").trim()
                .replace(Regex("\\[([^]]+)]\\([^)]*\\)"), "$1") // [text](url) -> text
                .replace("**", "").replace("__", "").replace("`", "")
                .replace(Regex("^#+\\s*"), "")
                .trim()
        }
        .filter { it.isNotEmpty() }

    /**
     * Blocking download to cacheDir/updates/. Progress callback receives
     * (downloadedBytes, totalBytes); total is the asset size when known.
     * Verifies the final size against the asset size. Throws on failure
     * and removes the partial file.
     */
    fun downloadApk(
        context: Context,
        info: UpdateInfo,
        onProgress: (Long, Long) -> Unit,
    ): File {
        val url = info.downloadUrl ?: throw IOException("This release has no APK to download")
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, info.apkName ?: "LumaGallery-v${info.version}.apk")
        val part = File(dir, target.name + ".part")
        try {
            var currentUrl = url
            var redirects = 0
            while (true) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = TIMEOUT_MS
                    readTimeout = DOWNLOAD_TIMEOUT_MS
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", USER_AGENT)
                }
                val code = conn.responseCode
                if (code in intArrayOf(301, 302, 303, 307, 308)) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrEmpty() || ++redirects > 5) {
                        throw IOException("Download redirect failed")
                    }
                    currentUrl = URL(URL(currentUrl), location).toString()
                    continue
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    conn.disconnect()
                    throw IOException("Download failed (HTTP $code)")
                }
                val total = if (info.apkSize > 0) info.apkSize else conn.contentLengthLong
                var downloaded = 0L
                conn.inputStream.use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            onProgress(downloaded, total)
                        }
                    }
                }
                conn.disconnect()
                break
            }
            if (info.apkSize > 0 && part.length() != info.apkSize) {
                throw IOException(
                    "Download incomplete: got ${part.length()} of ${info.apkSize} bytes"
                )
            }
            if (part.length() == 0L) throw IOException("Downloaded file is empty")
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) {
                part.copyTo(target, overwrite = true)
                part.delete()
            }
            return target
        } catch (e: Exception) {
            part.delete()
            throw if (e is IOException) e else IOException(e.message ?: "Download failed")
        }
    }

    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()

    /** Opens the system installer. Returns false when install permission is missing. */
    fun installApk(context: Context, apk: File): Boolean {
        if (!canInstall(context)) return false
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return true
    }

    /** "Install unknown apps" settings page for this app. */
    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.fromParts("package", context.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun httpGetText(url: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", USER_AGENT)
        }
        try {
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw IOException(
                    if (code == 404) "No published release found on GitHub yet"
                    else "Update check failed (HTTP $code)"
                )
            }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
