package com.bishalaryal.lumagallery.data

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Downloadable AI modules (v0.2.0): big models are NOT bundled in the APK.
 * They download once from our own GitHub Release, SHA-256 verified, stored in
 * app files, deletable in Settings → AI modules, fully offline afterwards.
 */
data class AiModule(
    val id: String,
    val title: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val blurb: String,
) {
    val url: String
        get() = "https://github.com/arybishal/LumaGallery/releases/download/v0.2.0/$fileName"
    val sizeLabel: String get() = "%.1f MB".format(sizeBytes / 1_000_000.0)
}

object AiModules {
    // Filled with verified sizes/hashes when module files are prepared.
    val ALL: List<AiModule> = listOf(
        AiModule(
            id = "migan-eraser", title = "Object Eraser (MI-GAN)",
            fileName = "migan-eraser.tflite", sizeBytes = 16312640L,
            sha256 = "ef53f8dca69e5ce29629441128322c4d9a0a527b2a043703e0ab497f2463c25f",
            blurb = "Erase small objects, text and wires. MIT model, offline after download.",
        ),
    )

    fun dir(context: Context): File =
        File(context.filesDir, "ai-modules").apply { mkdirs() }

    fun file(context: Context, module: AiModule): File = File(dir(context), module.fileName)

    fun isDownloaded(context: Context, module: AiModule): Boolean {
        val f = file(context, module)
        return f.exists() && f.length() > 0 &&
            (module.sizeBytes == 0L || f.length() == module.sizeBytes)
    }

    fun delete(context: Context, module: AiModule): Boolean =
        file(context, module).delete()

    /** Blocking download with progress 0..1; verifies SHA-256 when known. */
    fun download(context: Context, module: AiModule, onProgress: (Float) -> Unit): Boolean {
        val dest = file(context, module)
        val part = File(dest.absolutePath + ".part")
        return try {
            val conn = URL(module.url).openConnection() as HttpURLConnection
            conn.connectTimeout = 20_000
            conn.readTimeout = 60_000
            conn.instanceFollowRedirects = true
            if (conn.responseCode !in 200..299) return false
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                part.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var done = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (module.sizeBytes > 0 && part.length() != module.sizeBytes) {
                part.delete(); return false
            }
            if (module.sha256.isNotEmpty() && sha256(part) != module.sha256) {
                part.delete(); return false
            }
            part.renameTo(dest)
        } catch (e: Exception) {
            part.delete()
            false
        }
    }

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
