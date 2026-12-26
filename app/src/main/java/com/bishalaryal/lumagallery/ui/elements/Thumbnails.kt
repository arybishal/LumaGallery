package com.bishalaryal.lumagallery.ui.elements

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bishalaryal.lumagallery.data.MediaItem
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.data.isRawFile
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Shared thumbnail cache (approx 1/8 of heap, capped). Successes only —
 *  failures are never cached, so a transient provider failure retries. */
object ThumbCache {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024 / 8)
        .toInt().coerceIn(16 * 1024, 96 * 1024)
    private val cache = object : LruCache<String, Bitmap>(maxKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }
    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bmp: Bitmap) { cache.put(key, bmp) }
}

/** Cache key includes uri + modified time (v0.5.1): an edited/replaced
 *  file with the same MediaStore id must not serve a stale thumbnail. */
private fun thumbKey(item: MediaItem, sizePx: Int): String =
    "v3_${item.uri}_${item.dateModifiedSec}_${item.isVideo}_$sizePx"

/**
 * True when a bitmap is (near-)uniform black — the classic video
 * first-frame / fade-in thumbnail that rendered album covers as solid
 * black rectangles. Samples a coarse grid so it stays cheap on IO.
 */
private fun Bitmap.isNearBlack(): Boolean {
    if (width <= 0 || height <= 0) return true
    val steps = 8
    var sum = 0L
    var max = 0
    var count = 0
    for (iy in 0 until steps) {
        val y = (height * (iy + 0.5f) / steps).toInt().coerceIn(0, height - 1)
        for (ix in 0 until steps) {
            val x = (width * (ix + 0.5f) / steps).toInt().coerceIn(0, width - 1)
            val p = try { getPixel(x, y) } catch (e: Throwable) { return false }
            val luma = (77 * android.graphics.Color.red(p) +
                150 * android.graphics.Color.green(p) +
                29 * android.graphics.Color.blue(p)) shr 8
            sum += luma
            if (luma > max) max = luma
            count++
        }
    }
    if (count == 0) return true
    return (sum / count) < 14 && max < 36
}

private fun Bitmap.scaledToMax(maxPx: Int): Bitmap {
    val longest = maxOf(width, height)
    if (longest <= maxPx || longest <= 0) return this
    val scale = maxPx.toFloat() / longest
    val w = (width * scale).toInt().coerceAtLeast(1)
    val h = (height * scale).toInt().coerceAtLeast(1)
    return try {
        val scaled = Bitmap.createScaledBitmap(this, w, h, true)
        if (scaled !== this) recycle()
        scaled
    } catch (e: Throwable) {
        this
    }
}

/**
 * Real frame for a video whose MediaStore thumbnail is missing or black:
 * probe several timestamps (past the usual black/fade-in head, and into
 * the clip) with closest-sync then previous-sync, via uri and via file
 * descriptor. Returns the first non-black frame, downscaled. IO thread.
 */
private fun loadVideoFrame(context: Context, item: MediaItem, sizePx: Int): Bitmap? {
    fun probe(retriever: MediaMetadataRetriever): Bitmap? {
        val durationMs = item.durationMs.takeIf { it > 0 }
            ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        val candidatesMs = buildList {
            if (durationMs > 0) {
                add((durationMs * 0.10f).toLong())
                add((durationMs * 0.25f).toLong())
                add((durationMs * 0.50f).toLong())
                add((durationMs * 0.75f).toLong())
                add((durationMs * 0.05f).toLong())
                add(1_000L); add(3_000L); add(5_000L); add(0L)
            } else {
                add(1_000L); add(3_000L); add(5_000L); add(0L)
            }
        }.map { it.coerceIn(0L, if (durationMs > 0) durationMs else Long.MAX_VALUE) }
            .distinct()
        for (ms in candidatesMs) {
            for (option in intArrayOf(
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                MediaMetadataRetriever.OPTION_PREVIOUS_SYNC,
            )) {
                val frame = try {
                    retriever.getFrameAtTime(ms * 1000L, option)
                } catch (e: Throwable) {
                    null
                } ?: continue
                if (!frame.isNearBlack()) return frame.scaledToMax(sizePx)
                frame.recycle()
            }
        }
        return null
    }
    // Path 1: uri. Path 2: file descriptor (some providers/codecs refuse
    // the uri form but accept an fd).
    try {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, item.uri)
            probe(retriever)?.let { return it }
        } finally {
            try { retriever.release() } catch (e: Throwable) { }
        }
    } catch (e: Throwable) { /* fall through to fd */ }
    return try {
        context.contentResolver.openFileDescriptor(item.uri, "r")?.use { pfd ->
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(pfd.fileDescriptor)
                probe(retriever)
            } finally {
                try { retriever.release() } catch (e: Throwable) { }
            }
        }
    } catch (e: Throwable) {
        null
    }
}

/**
 * One thumbnail load attempt, full fallback chain (v0.5.1). Root cause of
 * the grey grid: only MediaStore.loadThumbnail was tried for photos, so
 * any format/provider it refuses (HEIF variants, AVIF, odd WebP, pending
 * items) stayed grey forever. Now:
 *  photo: loadThumbnail(size) -> loadThumbnail(256) -> decode the file
 *         sampled (ImageDecoder -> BitmapFactory, EXIF) -> loadThumbnail(1024)
 *  video: loadThumbnail(size) -> loadThumbnail(256) -> retriever frame
 *         at many timestamps (uri, then fd); black results rejected.
 * IO thread. Null only when everything failed.
 */
private fun loadThumbBitmap(context: Context, item: MediaItem, sizePx: Int): Bitmap? {
    var bmp = MediaRepository.loadThumbnail(context, item, sizePx)
    if (bmp != null && item.isVideo && bmp.isNearBlack()) {
        bmp.recycle(); bmp = null
    }
    if (bmp == null && sizePx != 256) {
        bmp = MediaRepository.loadThumbnail(context, item, 256)
        if (bmp != null && item.isVideo && bmp.isNearBlack()) {
            bmp.recycle(); bmp = null
        }
    }
    if (bmp == null && item.isVideo) {
        bmp = loadVideoFrame(context, item, sizePx)
    }
    if (bmp == null && !item.isVideo) {
        // Decode the actual file, sampled to thumbnail size. Covers RAW
        // embedded previews too (DNG via ImageDecoder).
        bmp = MediaRepository.loadBitmap(context, item.uri, sizePx.coerceAtLeast(256))
    }
    if (bmp == null && !item.isVideo && sizePx < 1024) {
        bmp = MediaRepository.loadThumbnail(context, item, 1024)
    }
    return bmp?.scaledToMax(sizePx.coerceAtLeast(192))
}

@Composable
fun MediaThumbnail(
    item: MediaItem,
    modifier: Modifier = Modifier,
    sizePx: Int = 512,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val key = thumbKey(item, sizePx)
    var bitmap by remember(key) { mutableStateOf(ThumbCache.get(key)) }
    var failed by remember(key) { mutableStateOf(false) }
    var retryTick by remember(key) { mutableIntStateOf(0) }
    LaunchedEffect(key, retryTick) {
        if (bitmap != null) return@LaunchedEffect
        failed = false
        // Auto-retry transient failures; never cache a failure.
        for (attempt in 0..2) {
            if (attempt > 0) delay(if (attempt == 1) 500L else 1500L)
            val loaded = withContext(Dispatchers.IO) {
                loadThumbBitmap(context, item, sizePx)
            }
            if (loaded != null) {
                ThumbCache.put(key, loaded)
                bitmap = loaded
                return@LaunchedEffect
            }
        }
        failed = true
    }
    Box(
        modifier.background(colors.surface)
            .then(
                if (failed && bitmap == null) {
                    Modifier.clickable { retryTick++ }
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
        } else if (failed) {
            Icon(
                if (item.isVideo) Icons.Filled.Movie else Icons.Filled.BrokenImage,
                contentDescription = "Thumbnail failed to load, tap to retry",
                tint = colors.onSurfaceMuted.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxSize(0.38f),
            )
        } else {
            // Loading only: subtle spinner, never a dead grey icon.
            CircularProgressIndicator(
                color = colors.onSurfaceMuted.copy(alpha = 0.55f),
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        }
        if (!item.isVideo && isRawFile(item.name, item.mimeType)) {
            Text("RAW", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.TopStart).padding(4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(DesignTokens.Editor.SelectedYellow)
                    .padding(horizontal = 5.dp, vertical = 1.dp))
        }
    }
}

/**
 * Album cover (v0.5.1): tries the first [candidates] in order until one
 * loads a real photo/frame. OnePiece/Dark-style video albums whose newest
 * clip has no usable frame no longer show a blank/clapper cover when an
 * older item would load fine.
 */
@Composable
fun AlbumCoverThumbnail(
    candidates: List<MediaItem>,
    modifier: Modifier = Modifier,
    sizePx: Int = 384,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val candidatesKey = candidates.joinToString(",") { "${it.uri}:${it.dateModifiedSec}" }
    var bitmap by remember(candidatesKey, sizePx) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(candidatesKey, sizePx) { mutableStateOf(false) }
    var retryTick by remember(candidatesKey, sizePx) { mutableIntStateOf(0) }
    LaunchedEffect(candidatesKey, sizePx, retryTick) {
        if (bitmap != null) return@LaunchedEffect
        failed = false
        val loaded = withContext(Dispatchers.IO) {
            var result: Bitmap? = null
            for (candidate in candidates.take(12)) {
                val key = thumbKey(candidate, sizePx)
                result = ThumbCache.get(key)
                    ?: loadThumbBitmap(context, candidate, sizePx)?.also {
                        ThumbCache.put(key, it)
                    }
                if (result != null) break
            }
            result
        }
        if (loaded != null) bitmap = loaded else failed = true
    }
    Box(
        modifier.background(colors.surface)
            .then(
                if (failed && bitmap == null) {
                    Modifier.clickable { retryTick++ }
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        val bmp = bitmap
        when {
            bmp != null -> Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
            failed -> Icon(
                Icons.Filled.Folder,
                contentDescription = "Cover failed to load, tap to retry",
                tint = colors.onSurfaceMuted.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxSize(0.34f),
            )
            else -> CircularProgressIndicator(
                color = colors.onSurfaceMuted.copy(alpha = 0.55f),
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Full photo for the viewer (v0.5.1). Never a grey placeholder forever:
 * fast thumbnail preview first, then the full decode chain
 * (ImageDecoder -> BitmapFactory sampled -> fd, EXIF, HEIF/AVIF, OOM
 * halving), then large MediaStore thumbnails, with auto-retry. If every
 * path fails: clear message + tap-to-retry. Loading shows a spinner.
 */
@Composable
fun FullPhoto(item: MediaItem, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val key = "full_${item.uri}_${item.dateModifiedSec}"
    var bitmap by remember(key) { mutableStateOf(ThumbCache.get(key)) }
    var failed by remember(key) { mutableStateOf(false) }
    var retryTick by remember(key) { mutableIntStateOf(0) }
    LaunchedEffect(key, retryTick) {
        if (bitmap != null && retryTick == 0) return@LaunchedEffect
        failed = false
        // 1) Fast preview so the viewer is never blank/grey while the
        //    full decode runs (only if nothing is showing yet).
        if (bitmap == null) {
            val preview = withContext(Dispatchers.IO) {
                loadThumbBitmap(context, item, 512)
            }
            if (preview != null) bitmap = preview
        }
        // 2) Full decode chain, shrinking on failure, auto-retry once.
        for (attempt in 0..1) {
            if (attempt > 0) delay(700L)
            val full = withContext(Dispatchers.IO) {
                MediaRepository.loadBitmap(context, item.uri, 1920)
                    ?: MediaRepository.loadBitmap(context, item.uri, 1280)
                    ?: MediaRepository.loadBitmap(context, item.uri, 1024)
                    ?: MediaRepository.loadThumbnail(context, item, 1024)
                    ?: MediaRepository.loadThumbnail(context, item, 512)
            }
            if (full != null) {
                ThumbCache.put(key, full)
                bitmap = full
                return@LaunchedEffect
            }
            if (bitmap != null) return@LaunchedEffect // preview is showing
        }
        failed = true
    }
    val bmp = bitmap
    when {
        bmp != null -> Image(
            bitmap = bmp.asImageBitmap(), contentDescription = item.name,
            modifier = modifier, contentScale = contentScale,
        )
        failed -> Column(
            modifier.clickable { retryTick++ }.padding(DesignTokens.Space.Lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Filled.BrokenImage,
                contentDescription = null,
                tint = colors.onSurfaceMuted,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(DesignTokens.Space.Md))
            Text(
                "Couldn't load this photo",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.height(DesignTokens.Space.Xs))
            Text(
                "The file may be damaged or in a format this phone can't " +
                    "read. Tap to retry.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceMuted,
            )
        }
        else -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = colors.accent)
        }
    }
}
