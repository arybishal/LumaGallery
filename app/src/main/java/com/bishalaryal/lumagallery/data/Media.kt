package com.bishalaryal.lumagallery.data

import android.app.RecoverableSecurityException
import android.app.WallpaperManager
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Size
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val isVideo: Boolean,
    val dateTakenMs: Long,
    val dateAddedSec: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val durationMs: Long,
    val bucketId: Long,
    val bucketName: String,
    val relativePath: String,
    val mimeType: String,
    val isTrashed: Boolean = false,
    val trashedDateSec: Long = 0,
) {
    val isScreenshot: Boolean
        get() = bucketName.contains("screenshot", true) ||
            relativePath.contains("screenshot", true) ||
            name.contains("screenshot", true)
    val isCamera: Boolean
        get() = bucketName.equals("Camera", true) ||
            relativePath.contains("DCIM/Camera", true)
    val isSelfie: Boolean
        get() = bucketName.contains("selfie", true) ||
            relativePath.contains("selfie", true) ||
            name.contains("selfie", true)
    val sortTimeMs: Long get() = if (dateTakenMs > 0) dateTakenMs else dateAddedSec * 1000
}

data class Album(
    val id: String,           // bucketId as string, or virtual key
    val name: String,
    val items: List<MediaItem>,
    val isVirtual: Boolean = false,
) {
    val cover: MediaItem? get() = items.firstOrNull()
    val count: Int get() = items.size
}

object MediaRepository {

    private val projection = arrayOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Files.FileColumns.DATE_TAKEN,
        MediaStore.Files.FileColumns.DATE_ADDED,
        MediaStore.Files.FileColumns.SIZE,
        MediaStore.Files.FileColumns.WIDTH,
        MediaStore.Files.FileColumns.HEIGHT,
        MediaStore.Files.FileColumns.DURATION,
        MediaStore.Files.FileColumns.BUCKET_ID,
        MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
        MediaStore.Files.FileColumns.RELATIVE_PATH,
        MediaStore.Files.FileColumns.MIME_TYPE,
    )

    fun loadAll(context: Context): List<MediaItem> = query(context, trashed = false)

    fun loadTrashed(context: Context): List<MediaItem> =
        if (Build.VERSION.SDK_INT >= 30) query(context, trashed = true) else emptyList()

    private fun query(context: Context, trashed: Boolean): List<MediaItem> {
        val collection = MediaStore.Files.getContentUri("external")
        val selection = "(${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR " +
            "${MediaStore.Files.FileColumns.MEDIA_TYPE}=?)"
        val args = arrayOf(
            MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(),
            MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString(),
        )
        val sort = "${MediaStore.Files.FileColumns.DATE_TAKEN} DESC, " +
            "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
        val cursor = try {
            if (Build.VERSION.SDK_INT >= 30) {
                val bundle = Bundle().apply {
                    putString(android.content.ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putStringArray(android.content.ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, args)
                    putString(android.content.ContentResolver.QUERY_ARG_SQL_SORT_ORDER, sort)
                    putInt(
                        MediaStore.QUERY_ARG_MATCH_TRASHED,
                        if (trashed) MediaStore.MATCH_ONLY else MediaStore.MATCH_EXCLUDE,
                    )
                }
                context.contentResolver.query(collection, projection, bundle, null)
            } else {
                if (trashed) return emptyList()
                context.contentResolver.query(collection, projection, selection, args, sort)
            }
        } catch (e: Exception) {
            null
        } ?: return emptyList()

        val items = ArrayList<MediaItem>()
        cursor.use { c ->
            fun idx(col: String) = c.getColumnIndex(col)
            val iId = idx(MediaStore.Files.FileColumns._ID)
            val iName = idx(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val iType = idx(MediaStore.Files.FileColumns.MEDIA_TYPE)
            val iTaken = idx(MediaStore.Files.FileColumns.DATE_TAKEN)
            val iAdded = idx(MediaStore.Files.FileColumns.DATE_ADDED)
            val iSize = idx(MediaStore.Files.FileColumns.SIZE)
            val iW = idx(MediaStore.Files.FileColumns.WIDTH)
            val iH = idx(MediaStore.Files.FileColumns.HEIGHT)
            val iDur = idx(MediaStore.Files.FileColumns.DURATION)
            val iBucket = idx(MediaStore.Files.FileColumns.BUCKET_ID)
            val iBucketName = idx(MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME)
            val iPath = if (Build.VERSION.SDK_INT >= 29) idx(MediaStore.Files.FileColumns.RELATIVE_PATH) else -1
            val iMime = idx(MediaStore.Files.FileColumns.MIME_TYPE)
            val iTrashed = idx("is_trashed")
            val iTrashedDate = idx("date_expires")
            while (c.moveToNext()) {
                val id = c.getLong(iId)
                val isVideo = c.getInt(iType) == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
                val base = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                items += MediaItem(
                    id = id,
                    uri = ContentUris.withAppendedId(base, id),
                    name = if (iName >= 0) c.getString(iName) ?: "Untitled" else "Untitled",
                    isVideo = isVideo,
                    dateTakenMs = if (iTaken >= 0) c.getLong(iTaken) else 0,
                    dateAddedSec = if (iAdded >= 0) c.getLong(iAdded) else 0,
                    sizeBytes = if (iSize >= 0) c.getLong(iSize) else 0,
                    width = if (iW >= 0) c.getInt(iW) else 0,
                    height = if (iH >= 0) c.getInt(iH) else 0,
                    durationMs = if (iDur >= 0) c.getLong(iDur) else 0,
                    bucketId = if (iBucket >= 0) c.getLong(iBucket) else 0,
                    bucketName = if (iBucketName >= 0) c.getString(iBucketName) ?: "Unknown" else "Unknown",
                    relativePath = if (iPath >= 0) c.getString(iPath) ?: "" else "",
                    mimeType = if (iMime >= 0) c.getString(iMime) ?: "" else "",
                    isTrashed = trashed || (iTrashed >= 0 && c.getInt(iTrashed) == 1),
                    trashedDateSec = if (iTrashedDate >= 0) c.getLong(iTrashedDate) else 0,
                )
            }
        }
        return items
    }

    /** Thumbnail via MediaStore (fast, cached by the system). */
    fun loadThumbnail(context: Context, item: MediaItem, sizePx: Int = 512): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= 29) {
                context.contentResolver.loadThumbnail(item.uri, Size(sizePx, sizePx), null)
            } else {
                @Suppress("DEPRECATION")
                if (item.isVideo) {
                    MediaStore.Video.Thumbnails.getThumbnail(
                        context.contentResolver, item.id,
                        MediaStore.Video.Thumbnails.MINI_KIND, null,
                    )
                } else {
                    MediaStore.Images.Thumbnails.getThumbnail(
                        context.contentResolver, item.id,
                        MediaStore.Images.Thumbnails.MINI_KIND, null,
                    )
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Full-ish bitmap for viewer/editor, downsampled to maxDimension. */
    fun loadBitmap(context: Context, uri: Uri, maxDimension: Int = 2560): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            var w = bounds.outWidth; var h = bounds.outHeight
            while (w / 2 >= maxDimension || h / 2 >= maxDimension) {
                sample *= 2; w /= 2; h /= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            var bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
            if (bmp == null && Build.VERSION.SDK_INT >= 28) {
                // DNG rendered preview + HEIF via platform ImageDecoder.
                // True RAW develop is LibRaw (RawEngine); this is fallback.
                bmp = try {
                    val src = android.graphics.ImageDecoder.createSource(
                        context.contentResolver, uri)
                    android.graphics.ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                        val scale = maxDimension.toFloat() /
                            maxOf(info.size.width, info.size.height)
                        if (scale < 1f) decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1))
                        decoder.allocator =
                            android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                } catch (_: Exception) { null }
            }
            if (bmp == null) return null
            // Apply EXIF orientation
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val exif = ExifInterface(input)
                    val orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL,
                    )
                    val matrix = Matrix()
                    when (orientation) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                    }
                    if (!matrix.isIdentity) {
                        val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
                        if (rotated != bmp) { bmp.recycle(); bmp = rotated }
                    }
                }
            } catch (_: Exception) { }
            bmp
        } catch (e: Exception) {
            null
        }
    }

    fun readExif(context: Context, item: MediaItem): Map<String, String> {
        if (item.isVideo) return emptyMap()
        val out = linkedMapOf<String, String>()
        try {
            context.contentResolver.openInputStream(item.uri)?.use { input ->
                val exif = ExifInterface(input)
                fun add(label: String, tag: String) {
                    exif.getAttribute(tag)?.takeIf { it.isNotBlank() }?.let { out[label] = it }
                }
                add("Camera make", ExifInterface.TAG_MAKE)
                add("Camera model", ExifInterface.TAG_MODEL)
                add("Date taken (EXIF)", ExifInterface.TAG_DATETIME_ORIGINAL)
                add("Exposure", ExifInterface.TAG_EXPOSURE_TIME)
                add("Aperture", ExifInterface.TAG_F_NUMBER)
                add("ISO", ExifInterface.TAG_ISO_SPEED_RATINGS)
                add("Focal length", ExifInterface.TAG_FOCAL_LENGTH)
                add("Flash", ExifInterface.TAG_FLASH)
                add("Lens", ExifInterface.TAG_LENS_MODEL)
                val latLong = exif.latLong
                if (latLong != null) {
                    out["Location"] = String.format(Locale.US, "%.6f, %.6f", latLong[0], latLong[1])
                }
            }
        } catch (_: Exception) { }
        return out
    }

    /** Save a bitmap as a new photo in Pictures/Luma Gallery. Returns Uri or null. */
    fun saveBitmapCopyPng(context: Context, bitmap: Bitmap, namePrefix: String): Uri? {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val name = "${namePrefix}_$stamp.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Luma Gallery")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values,
        ) ?: return null
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: return null
            if (Build.VERSION.SDK_INT >= 29) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            uri
        } catch (e: Exception) {
            try { context.contentResolver.delete(uri, null, null) } catch (_: Exception) { }
            null
        }
    }

    fun saveBitmapCopy(context: Context, bitmap: Bitmap, namePrefix: String): Uri? {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val name = "${namePrefix}_$stamp.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Luma Gallery")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values,
        ) ?: return null
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            } ?: return null
            if (Build.VERSION.SDK_INT >= 29) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            uri
        } catch (e: Exception) {
            try { context.contentResolver.delete(uri, null, null) } catch (_: Exception) { }
            null
        }
    }


    /**
     * Pro Mode export (v0.3.0): JPEG (quality) / PNG / TIFF 16-bit uncompressed.
     * EXIF copied for JPEG where possible. Original never overwritten.
     */
    fun saveProExport(
        context: Context, bitmap: Bitmap, format: String, jpegQuality: Int,
        exifSourceUri: Uri?,
    ): Uri? {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val (ext, mime) = when (format) {
            "PNG" -> "png" to "image/png"
            "TIFF" -> "tif" to "image/tiff"
            else -> "jpg" to "image/jpeg"
        }
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "LumaPro_$stamp.$ext")
            put(MediaStore.Images.Media.MIME_TYPE, mime)
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Luma Gallery")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            val ok = context.contentResolver.openOutputStream(uri)?.use { out ->
                when (format) {
                    "PNG" -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    "TIFF" -> { writeTiff16(bitmap, out); true }
                    else -> bitmap.compress(Bitmap.CompressFormat.JPEG,
                        jpegQuality.coerceIn(40, 100), out)
                }
            } ?: false
            if (!ok) throw IllegalStateException("write failed")
            if (format == "JPEG" && exifSourceUri != null) {
                copyExif(context, exifSourceUri, uri)
            }
            if (Build.VERSION.SDK_INT >= 29) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            uri
        } catch (e: Exception) {
            try { context.contentResolver.delete(uri, null, null) } catch (_: Exception) { }
            null
        }
    }

    private fun copyExif(context: Context, from: Uri, to: Uri) {
        try {
            val tags = listOf(
                ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL,
                ExifInterface.TAG_DATETIME_ORIGINAL, ExifInterface.TAG_DATETIME,
                ExifInterface.TAG_EXPOSURE_TIME, ExifInterface.TAG_F_NUMBER,
                ExifInterface.TAG_ISO_SPEED_RATINGS, ExifInterface.TAG_FOCAL_LENGTH,
                ExifInterface.TAG_FLASH, ExifInterface.TAG_WHITE_BALANCE,
                ExifInterface.TAG_SOFTWARE,
            )
            val src = context.contentResolver.openInputStream(from)?.use { ExifInterface(it) }
                ?: return
            context.contentResolver.openFileDescriptor(to, "rw")?.use { fd ->
                val dst = ExifInterface(fd.fileDescriptor)
                for (tag in tags) src.getAttribute(tag)?.let { dst.setAttribute(tag, it) }
                src.latLong?.let { dst.setLatLong(it[0], it[1]) }
                dst.setAttribute(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL.toString())
                dst.saveAttributes()
            }
        } catch (_: Exception) { }
    }

    /** Minimal uncompressed TIFF, 16 bits/sample RGB, little-endian, strips. */
    private fun writeTiff16(bitmap: Bitmap, out: java.io.OutputStream) {
        val w = bitmap.width; val h = bitmap.height
        val rowsPerStrip = 256
        val stripCount = (h + rowsPerStrip - 1) / rowsPerStrip
        val bytesPerRow = w * 3 * 2
        // Layout: header(8) + IFD + extra arrays + strip data
        val entryCount = 12
        val ifdSize = 2 + entryCount * 12 + 4
        var extraOffset = 8 + ifdSize
        fun align4(v: Int) = (v + 3) and -4
        val bitsOffset = extraOffset; extraOffset += 6
        val stripOffsetsArray = align4(extraOffset); extraOffset = stripOffsetsArray + stripCount * 4
        val stripCountsArray = align4(extraOffset); extraOffset = stripCountsArray + stripCount * 4
        val xResOffset = align4(extraOffset); extraOffset = xResOffset + 8
        val yResOffset = extraOffset; extraOffset += 8
        val dataStart = align4(extraOffset)
        val stripOffsets = IntArray(stripCount) { i ->
            dataStart + i * rowsPerStrip * bytesPerRow }
        val stripCounts = IntArray(stripCount) { i ->
            minOf(rowsPerStrip, h - i * rowsPerStrip) * bytesPerRow }

        val buf = java.io.ByteArrayOutputStream()
        fun u16(v: Int) { buf.write(v and 0xFF); buf.write((v shr 8) and 0xFF) }
        fun u32(v: Int) { for (s in 0..24 step 8) buf.write((v shr s) and 0xFF) }
        buf.write('I'.code); buf.write('I'.code); u16(42); u32(8)
        u16(entryCount)
        fun entry(tag: Int, type: Int, count: Int, value: Int) {
            u16(tag); u16(type); u32(count); u32(value)
        }
        entry(256, 4, 1, w)                       // ImageWidth LONG
        entry(257, 4, 1, h)                       // ImageLength
        entry(258, 3, 3, bitsOffset)              // BitsPerSample SHORT x3
        entry(259, 3, 1, 1)                       // Compression none
        entry(262, 3, 1, 2)                       // Photometric RGB
        entry(273, 4, stripCount,
            if (stripCount == 1) stripOffsets[0] else stripOffsetsArray) // StripOffsets
        entry(277, 3, 1, 3)                       // SamplesPerPixel
        entry(278, 4, 1, rowsPerStrip)            // RowsPerStrip
        entry(279, 4, stripCount,
            if (stripCount == 1) stripCounts[0] else stripCountsArray)   // StripByteCounts
        entry(282, 5, 1, xResOffset)              // XResolution RATIONAL
        entry(283, 5, 1, yResOffset)              // YResolution
        entry(296, 3, 1, 2)                       // ResolutionUnit inch
        u32(0)                                    // next IFD
        while (buf.size() < bitsOffset) buf.write(0)
        u16(16); u16(16); u16(16)
        while (buf.size() < stripOffsetsArray) buf.write(0)
        if (stripCount > 1) stripOffsets.forEach { u32(it) }
        while (buf.size() < stripCountsArray) buf.write(0)
        if (stripCount > 1) stripCounts.forEach { u32(it) }
        while (buf.size() < xResOffset) buf.write(0)
        u32(300); u32(1)                          // 300 dpi
        u32(300); u32(1)
        while (buf.size() < dataStart) buf.write(0)
        out.write(buf.toByteArray())
        val row = IntArray(w)
        val rowBytes = ByteArray(bytesPerRow)
        for (y in 0 until h) {
            bitmap.getPixels(row, 0, w, 0, y, w, 1)
            var o = 0
            for (x in 0 until w) {
                val p = row[x]
                for (shift in intArrayOf(16, 8, 0)) {
                    val v = (p shr shift) and 0xFF
                    val v16 = (v shl 8) or v
                    rowBytes[o++] = (v16 and 0xFF).toByte()
                    rowBytes[o++] = ((v16 shr 8) and 0xFF).toByte()
                }
            }
            out.write(rowBytes)
        }
        out.flush()
    }

    /** IntentSender for system trash/delete confirmation (API 30+), else null. */
    fun trashRequest(context: Context, uris: List<Uri>, trash: Boolean): IntentSender? {
        if (Build.VERSION.SDK_INT < 30 || uris.isEmpty()) return null
        return try {
            MediaStore.createTrashRequest(context.contentResolver, uris, trash).intentSender
        } catch (e: Exception) { null }
    }

    fun deleteRequest(context: Context, uris: List<Uri>): IntentSender? {
        if (Build.VERSION.SDK_INT < 30 || uris.isEmpty()) return null
        return try {
            MediaStore.createDeleteRequest(context.contentResolver, uris).intentSender
        } catch (e: Exception) { null }
    }

    /** Direct delete for pre-API-30; returns IntentSender if user consent is needed. */
    fun deleteDirect(context: Context, uris: List<Uri>): IntentSender? {
        var sender: IntentSender? = null
        for (uri in uris) {
            try {
                context.contentResolver.delete(uri, null, null)
            } catch (e: RecoverableSecurityException) {
                if (Build.VERSION.SDK_INT >= 29) sender = e.userAction.actionIntent.intentSender
            } catch (_: Exception) { }
        }
        return sender
    }

    fun shareIntent(context: Context, items: List<MediaItem>, convertHeif: Boolean): Intent? {
        if (items.isEmpty()) return null
        val uris = items.map { item ->
            if (convertHeif && !item.isVideo &&
                (item.mimeType.contains("heic", true) || item.mimeType.contains("heif", true) ||
                    item.name.endsWith(".heic", true) || item.name.endsWith(".heif", true))
            ) {
                convertToJpegUri(context, item) ?: item.uri
            } else item.uri
        }
        val mime = when {
            items.all { it.isVideo } -> "video/*"
            items.none { it.isVideo } -> "image/*"
            else -> "*/*"
        }
        return if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = items[0].mimeType.ifBlank { mime }
                putExtra(Intent.EXTRA_STREAM, uris[0])
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = mime
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    private fun convertToJpegUri(context: Context, item: MediaItem): Uri? {
        val bmp = loadBitmap(context, item.uri, 4096) ?: return null
        return try {
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, item.name.substringBeforeLast('.') + ".jpg")
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            FileProvider.getUriForFile(
                context, "com.bishalaryal.lumagallery.fileprovider", file,
            )
        } catch (e: Exception) { null }
    }

    fun setWallpaper(context: Context, item: MediaItem): Boolean {
        val bmp = loadBitmap(context, item.uri, 2560) ?: return false
        return try {
            WallpaperManager.getInstance(context).setBitmap(bmp)
            true
        } catch (e: Exception) { false }
    }
}

// ---- Formatting helpers ----
fun formatDuration(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1000
    val h = totalSec / 3600; val m = (totalSec % 3600) / 60; val s = totalSec % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}

fun formatSize(bytes: Long): String = when {
    bytes >= 1_000_000_000 -> String.format(Locale.US, "%.2f GB", bytes / 1e9)
    bytes >= 1_000_000 -> String.format(Locale.US, "%.1f MB", bytes / 1e6)
    bytes >= 1_000 -> String.format(Locale.US, "%.0f KB", bytes / 1e3)
    else -> "$bytes B"
}

fun formatDate(ms: Long): String =
    if (ms <= 0) "Unknown date"
    else SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(ms))

fun dayLabel(ms: Long): String {
    if (ms <= 0) return "Unknown date"
    val now = java.util.Calendar.getInstance()
    val then = java.util.Calendar.getInstance().apply { timeInMillis = ms }
    fun sameDay(a: java.util.Calendar, b: java.util.Calendar) =
        a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR) &&
            a.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR)
    if (sameDay(now, then)) return "Today"
    val yesterday = (now.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
    if (sameDay(yesterday, then)) return "Yesterday"
    val sameYear = now.get(java.util.Calendar.YEAR) == then.get(java.util.Calendar.YEAR)
    val pattern = if (sameYear) "EEEE, d MMMM" else "d MMMM yyyy"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(ms))
}
