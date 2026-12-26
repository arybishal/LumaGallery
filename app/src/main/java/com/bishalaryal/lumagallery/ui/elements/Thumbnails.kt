package com.bishalaryal.lumagallery.ui.elements

import com.bishalaryal.lumagallery.ui.theme.DesignTokens

import androidx.compose.ui.unit.dp

import androidx.compose.material3.Text

import androidx.compose.foundation.layout.padding

import androidx.compose.ui.draw.clip

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.graphics.Color

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.bishalaryal.lumagallery.data.MediaItem
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Shared thumbnail cache (approx 1/8 of heap, capped). */
object ThumbCache {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024 / 8)
        .toInt().coerceIn(16 * 1024, 96 * 1024)
    private val cache = object : LruCache<String, Bitmap>(maxKb) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }
    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bmp: Bitmap) { cache.put(key, bmp) }
}

/**
 * True when a bitmap is (near-)uniform black — the classic video
 * first-frame / fade-in thumbnail that rendered album covers as solid
 * black rectangles (v0.2.1 evidence: "barbarians s2", "Queen of Tears").
 * Samples a coarse grid so it stays cheap on the IO thread.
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
            val p = try { getPixel(x, y) } catch (e: Exception) { return false }
            // Rec.601 luma, integer math.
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
    } catch (e: Exception) {
        this
    }
}

/**
 * Real frame for a video whose MediaStore thumbnail is missing or black:
 * probe a few timestamps (past the usual black/fade-in head) and return
 * the first non-black frame, downscaled to thumbnail size. Runs on IO.
 */
private fun loadVideoFrame(context: Context, item: MediaItem, sizePx: Int): Bitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, item.uri)
        val durationMs = item.durationMs.takeIf { it > 0 }
            ?: retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        // Candidate instants: skip the head, then walk into the clip.
        val candidatesMs = buildList {
            if (durationMs > 0) {
                add((durationMs * 0.10f).toLong())
                add((durationMs * 0.25f).toLong())
                add((durationMs * 0.50f).toLong())
                add(1_000L)
                add(3_000L)
            } else {
                add(1_000L); add(3_000L); add(0L)
            }
        }.map { it.coerceIn(0L, if (durationMs > 0) durationMs else Long.MAX_VALUE) }
            .distinct()
        var fallback: Bitmap? = null
        for (ms in candidatesMs) {
            val frame = try {
                retriever.getFrameAtTime(ms * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } catch (e: Exception) {
                null
            } ?: continue
            if (!frame.isNearBlack()) {
                fallback?.recycle()
                return frame.scaledToMax(sizePx)
            }
            if (fallback == null) fallback = frame else frame.recycle()
        }
        // Every probed frame is black: report failure so the UI shows the
        // clean placeholder instead of a solid black rectangle.
        fallback?.recycle()
        null
    } catch (e: Exception) {
        null
    } finally {
        try { retriever.release() } catch (e: Exception) { /* already released */ }
    }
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
    // v2: black video thumbnails cached by older builds must not stick.
    val key = "v2_${item.id}_${item.isVideo}_$sizePx"
    var bitmap by remember(key) { mutableStateOf(ThumbCache.get(key)) }
    var failed by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key) {
        if (bitmap == null) {
            val loaded = withContext(Dispatchers.IO) {
                var bmp = MediaRepository.loadThumbnail(context, item, sizePx)
                if (bmp == null && sizePx > 256) {
                    // Some providers refuse large thumbnail requests.
                    bmp = MediaRepository.loadThumbnail(context, item, 256)
                }
                if (item.isVideo && (bmp == null || bmp.isNearBlack())) {
                    // Black/missing video thumb -> real frame from the clip.
                    val frame = loadVideoFrame(context, item, sizePx)
                    if (frame != null) {
                        if (bmp !== frame) bmp?.recycle()
                        bmp = frame
                    } else if (bmp != null && bmp.isNearBlack()) {
                        // Genuinely black clip: placeholder beats black box.
                        bmp.recycle()
                        bmp = null
                    }
                }
                if (bmp == null && !item.isVideo &&
                    com.bishalaryal.lumagallery.ui.screens.isRawFile(
                        item.name, item.mimeType)) {
                    // RAW grid thumb: embedded preview via LibRaw.
                    val file = com.bishalaryal.lumagallery.data.RawEngine
                        .copyToCache(context, item.uri, item.name)
                    if (file != null) bmp = com.bishalaryal.lumagallery.data
                        .RawEngine.embeddedPreview(file.absolutePath)
                }
                bmp
            }
            if (loaded != null) {
                ThumbCache.put(key, loaded)
                bitmap = loaded
            } else {
                failed = true
            }
        }
    }
    // Clean placeholder (loading AND failed): solid surface + muted glyph,
    // never a blank white/black rectangle. Opaque surface also stops the
    // translucent-white band seen over the recorded backdrop layer.
    Box(
        modifier.background(colors.surface),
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
        } else {
            Icon(
                when {
                    item.isVideo -> Icons.Filled.Movie
                    failed -> Icons.Filled.BrokenImage
                    else -> Icons.Filled.Photo
                },
                contentDescription = null,
                tint = colors.onSurfaceMuted.copy(alpha = if (failed) 0.75f else 0.38f),
                modifier = Modifier.fillMaxSize(0.38f),
            )
        }
        if (!item.isVideo && com.bishalaryal.lumagallery.ui.screens
                .isRawFile(item.name, item.mimeType)) {
            Text("RAW", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.TopStart).padding(4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(DesignTokens.Editor.SelectedYellow)
                    .padding(horizontal = 5.dp, vertical = 1.dp))
        }
    }
}

/** Full photo for the viewer (downsampled, EXIF-rotated). */
@Composable
fun FullPhoto(item: MediaItem, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit) {
    val context = LocalContext.current
    var bitmap by remember(item.id) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.id) {
        bitmap = withContext(Dispatchers.IO) {
            MediaRepository.loadBitmap(context, item.uri, 1920)  // faster viewer open; screen-width class
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(), contentDescription = item.name,
            modifier = modifier, contentScale = contentScale,
        )
    } else {
        MediaThumbnail(item, modifier, sizePx = 1024, contentScale = contentScale)
    }
}
