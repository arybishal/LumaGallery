package com.bishalaryal.lumagallery.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.bishalaryal.lumagallery.ui.screens.ProSettings
import java.io.File

/**
 * RAW develop engine (Pro Mode Phase 2, v0.4.0): LibRaw native library
 * (dual LGPL-2.1 / CDDL-1.0 — Luma elects CDDL-1.0, see NOTICE and
 * Settings > About). Decodes DNG + camera RAW (CR2/CR3/NEF/ARW/RAF/ORF/
 * RW2/PEF/SRW as LibRaw supports) with true white balance, exposure and
 * highlight recovery. If native decode fails, callers fall back to the
 * embedded preview and say so — never faked as RAW develop.
 */
object RawNative {
    val available: Boolean = try {
        System.loadLibrary("lumaraw")
        true
    } catch (_: Throwable) {
        false
    }

    external fun nativeVersion(): String
    external fun nativeProbe(path: String): String
    external fun nativeDecode(
        path: String, tempK: Float, tint: Float, exposureEV: Float,
        halfSize: Boolean, quality: Int, highlightRecovery: Boolean,
    ): ByteArray?
    external fun nativeThumbnail(path: String): ByteArray?

    fun version(): String = if (available) try {
        nativeVersion()
    } catch (_: Throwable) {
        "unavailable"
    } else "unavailable"
}

data class RawInfo(
    val width: Int, val height: Int, val make: String, val model: String,
    val lens: String, val iso: String, val aperture: String,
    val shutter: String, val focal: String, val asShotTempK: String,
) {
    fun summary(): String = listOf(
        listOf(make, model).filter { it.isNotBlank() }.joinToString(" "),
        lens,
        listOf(
            if (iso.isNotBlank()) "ISO $iso" else "",
            if (aperture.isNotBlank()) "f/$aperture" else "",
            if (shutter.isNotBlank()) "${shutter}s" else "",
            if (focal.isNotBlank()) "${focal}mm" else "",
        ).filter { it.isNotBlank() }.joinToString(" · "),
        if (width > 0) "$width × $height" else "",
    ).filter { it.isNotBlank() }.joinToString(" · ")
}

object RawEngine {
    // Decoded-preview cache: key = path + develop params, small LRU.
    private val cache = object : LinkedHashMap<String, Bitmap>(8, 0.75f, true) {
        override fun removeEldestEntry(
            eldest: MutableMap.MutableEntry<String, Bitmap>?,
        ): Boolean = size > 4
    }

    /** Copy a content Uri into cache so LibRaw can open it by path. */
    fun copyToCache(context: Context, uri: Uri, name: String): File? = try {
        val dir = File(context.cacheDir, "raw").apply { mkdirs() }
        val safe = name.ifBlank { "rawfile.dng" }
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        val file = File(dir, "${uri.hashCode()}_$safe")
        val input = context.contentResolver.openInputStream(uri)
        if (input == null) null else {
            input.use { ins ->
                file.outputStream().use { out -> ins.copyTo(out) }
            }
            if (file.length() > 0) file else null
        }
    } catch (_: Exception) {
        null
    }

    fun probe(path: String): RawInfo? {
        if (!RawNative.available) return null
        return try {
            val parts = RawNative.nativeProbe(path).split('|')
            if (parts.isEmpty() || parts[0] != "1") null else RawInfo(
                width = parts.getOrNull(1)?.toIntOrNull() ?: 0,
                height = parts.getOrNull(2)?.toIntOrNull() ?: 0,
                make = parts.getOrNull(3)?.trim() ?: "",
                model = parts.getOrNull(4)?.trim() ?: "",
                lens = parts.getOrNull(5)?.trim() ?: "",
                iso = parts.getOrNull(6)?.trim() ?: "",
                aperture = parts.getOrNull(7)?.trim() ?: "",
                shutter = parts.getOrNull(8)?.trim() ?: "",
                focal = parts.getOrNull(9)?.trim() ?: "",
                asShotTempK = parts.getOrNull(10)?.trim() ?: "",
            )
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Decode RAW at [path] with develop params from [settings].
     * Exposure slider is applied here (true RAW EV), so callers grade
     * with exposure = 0 afterwards. Preview = halfSize; export = full.
     */
    fun decode(path: String, settings: ProSettings, halfSize: Boolean): Bitmap? {
        if (!RawNative.available) return null
        val key = "$path|${settings.rawTempK}|${settings.rawTint}|" +
            "${settings.exposure}|$halfSize|${settings.rawQuality}|" +
            settings.rawHighlight
        synchronized(cache) { cache[key]?.let { return it } }
        val bytes = try {
            RawNative.nativeDecode(
                path,
                tempK = settings.rawTempK,
                tint = settings.rawTint,
                exposureEV = settings.exposure / 50f,
                halfSize = halfSize,
                quality = settings.rawQuality,
                highlightRecovery = settings.rawHighlight,
            )
        } catch (_: Throwable) {
            null
        } ?: return null
        if (bytes.size < 8) return null
        fun beInt(off: Int) = ((bytes[off].toInt() and 0xFF) shl 24) or
            ((bytes[off + 1].toInt() and 0xFF) shl 16) or
            ((bytes[off + 2].toInt() and 0xFF) shl 8) or
            (bytes[off + 3].toInt() and 0xFF)
        val w = beInt(0); val h = beInt(4)
        if (w <= 0 || h <= 0 || w.toLong() * h > 70_000_000L) return null
        if (bytes.size < 8 + w * h * 3) return null
        val pixels = IntArray(w * h)
        var i = 8
        for (idx in pixels.indices) {
            pixels[idx] = (0xFF shl 24) or
                ((bytes[i].toInt() and 0xFF) shl 16) or
                ((bytes[i + 1].toInt() and 0xFF) shl 8) or
                (bytes[i + 2].toInt() and 0xFF)
            i += 3
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        if (halfSize) synchronized(cache) { cache[key] = bmp }
        return bmp
    }

    /** Embedded JPEG preview from the RAW file, if present. */
    fun embeddedPreview(path: String): Bitmap? {
        if (!RawNative.available) return null
        val jpeg = try {
            RawNative.nativeThumbnail(path)
        } catch (_: Throwable) {
            null
        } ?: return null
        return try {
            BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size)
        } catch (_: Exception) {
            null
        }
    }

    /** Decode a RAW content Uri (copies to cache first). */
    fun decodeUri(
        context: Context, uri: Uri, name: String,
        settings: ProSettings, halfSize: Boolean,
    ): Bitmap? {
        val file = copyToCache(context, uri, name) ?: return null
        return decode(file.absolutePath, settings, halfSize)
            ?: embeddedPreview(file.absolutePath)
    }
}
