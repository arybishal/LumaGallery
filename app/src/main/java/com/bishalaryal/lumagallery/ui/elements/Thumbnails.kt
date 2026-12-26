package com.bishalaryal.lumagallery.ui.elements

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Movie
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

@Composable
fun MediaThumbnail(
    item: MediaItem,
    modifier: Modifier = Modifier,
    sizePx: Int = 512,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val key = "${item.id}_${item.isVideo}_$sizePx"
    var bitmap by remember(key) { mutableStateOf(ThumbCache.get(key)) }
    var failed by remember(key) { mutableStateOf(false) }
    LaunchedEffect(key) {
        if (bitmap == null) {
            val loaded = withContext(Dispatchers.IO) {
                MediaRepository.loadThumbnail(context, item, sizePx)
            }
            if (loaded != null) {
                ThumbCache.put(key, loaded)
                bitmap = loaded
            } else {
                failed = true
            }
        }
    }
    Box(
        modifier.background(colors.surface.copy(alpha = 0.6f)),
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
                contentDescription = null, tint = colors.onSurfaceMuted,
            )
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
