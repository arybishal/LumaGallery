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

/** Camera RAW formats: badge + embedded-preview viewing only (no RAW develop). */
fun isRawFile(name: String, mimeType: String): Boolean {
    val ext = name.substringAfterLast('.', "").lowercase()
    return ext in setOf("dng", "cr2", "cr3", "nef", "arw", "raf", "rw2", "orf", "pef", "srw") ||
        mimeType.contains("x-adobe-dng", true) || mimeType.contains("raw", true)
}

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
    val dateModifiedSec: Long = 0,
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
    /** Cover fallback chain (v0.5.1): try the first items in order until
     *  one actually loads a photo/frame — a video album whose newest clip
     *  has no usable frame must not show a blank/clapper cover. */
    val coverCandidates: List<MediaItem> get() = items.take(12)
    val count: Int get() = items.size
}

object MediaRepository {

    private val projection = arrayOf(
        MediaStore.Files.FileColumns._ID,
        MediaStore.Files.FileColumns.DISPLAY_NAME,
        MediaStore.Files.FileColumns.MEDIA_TYPE,
        MediaStore.Files.FileColumns.DATE_TAKEN,
        MediaStore.Files.FileColumns.DATE_ADDED,
        MediaStore.Files.FileColumns.DATE_MODIFIED,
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
            val iModified = idx(MediaStore.Files.FileColumns.DATE_MODIFIED)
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
                    dateModifiedSec = if (iModified >= 0) c.getLong(iModified) else 0,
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
        } catch (e: Throwable) {
            // Provider can throw IOException/IllegalState/OOM for odd
            // formats; a thumbnail failure must never crash the grid.
            null
        }
    }

    /**
     * Full-ish bitmap for viewer/editor/thumbnail fallback, downsampled to
     * maxDimension. Robust chain (v0.5.1 — some photos never loaded and
     * sat on a grey placeholder forever):
     *  1. ImageDecoder (API 28+): HEIF/HEIC, AVIF, WebP, GIF, DNG embedded
     *     preview; target-size downsampling in the codec; EXIF orientation
     *     is applied by the platform, so it is NOT applied again here.
     *  2. BitmapFactory sampled decode from stream, then from file
     *     descriptor (some providers fail one path but not the other),
     *     with EXIF orientation (incl. transpose/transverse) applied.
     *  3. On OutOfMemoryError, retry the whole chain at half size.
     * Returns null only when every path fails; callers then fall back to
     * MediaStore thumbnails and show a retryable error, never a dead icon.
     */
    fun loadBitmap(context: Context, uri: Uri, maxDimension: Int = 2560): Bitmap? {
        var target = maxDimension.coerceAtLeast(64)
        while (true) {
            try {
                decodeWithImageDecoder(context, uri, target)?.let { return it }
                decodeWithBitmapFactory(context, uri, target)?.let { return it }
                return null
            } catch (e: OutOfMemoryError) {
                if (target <= 256) return null
                target /= 2
            } catch (e: Throwable) {
                return null
            }
        }
    }

    private fun decodeWithImageDecoder(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        if (Build.VERSION.SDK_INT < 28) return null
        return try {
            val src = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > maxDimension && longest > 0) {
                    val scale = maxDimension.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1),
                    )
                }
                decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
            }
        } catch (e: OutOfMemoryError) {
            throw e
        } catch (e: Throwable) {
            null
        }
    }

    private fun decodeWithBitmapFactory(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        try {
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
        } catch (e: Throwable) { /* bounds may still be set */ }
        var sample = 1
        var w = bounds.outWidth; var h = bounds.outHeight
        // Unknown bounds (w/h <= 0): start sampled so a huge unknown image
        // cannot OOM the viewer; the OOM retry in loadBitmap halves again.
        if (w <= 0 || h <= 0) sample = 4
        while (w / 2 >= maxDimension || h / 2 >= maxDimension) {
            sample *= 2; w /= 2; h /= 2
        }
        var bmp: Bitmap? = null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        try {
            bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        } catch (e: OutOfMemoryError) {
            throw e
        } catch (e: Throwable) { bmp = null }
        if (bmp == null) {
            // Second provider path: decode via file descriptor.
            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    bmp = BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor, null, opts)
                }
            } catch (e: OutOfMemoryError) {
                throw e
            } catch (e: Throwable) { bmp = null }
        }
        val decoded = bmp ?: return null
        return applyExifOrientation(context, uri, decoded)
    }

    private fun applyExifOrientation(context: Context, uri: Uri, bmp: Bitmap): Bitmap {
        var result = bmp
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
                    ExifInterface.ORIENTATION_TRANSPOSE -> {
                        matrix.postRotate(90f); matrix.postScale(-1f, 1f)
                    }
                    ExifInterface.ORIENTATION_TRANSVERSE -> {
                        matrix.postRotate(270f); matrix.postScale(-1f, 1f)
                    }
                }
                if (!matrix.isIdentity) {
                    val rotated = Bitmap.createBitmap(
                        result, 0, 0, result.width, result.height, matrix, true)
                    if (rotated != result) { result.recycle(); result = rotated }
                }
            }
        } catch (e: Throwable) { /* keep unrotated bitmap */ }
        return result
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
