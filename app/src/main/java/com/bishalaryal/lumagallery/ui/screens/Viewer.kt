package com.bishalaryal.lumagallery.ui.screens

import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.bishalaryal.lumagallery.data.MediaItem
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.data.Prefs
import com.bishalaryal.lumagallery.data.formatDate
import com.bishalaryal.lumagallery.data.formatDuration
import com.bishalaryal.lumagallery.data.formatSize
import com.bishalaryal.lumagallery.ui.elements.BarIconButton
import com.bishalaryal.lumagallery.ui.elements.FullPhoto
import com.bishalaryal.lumagallery.ui.elements.GlassButton
import com.bishalaryal.lumagallery.ui.elements.GlassIconButton
import com.bishalaryal.lumagallery.ui.elements.LumaSlider
import com.bishalaryal.lumagallery.ui.elements.SettingRow
import com.bishalaryal.lumagallery.ui.elements.glassSurface
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(
    items: List<MediaItem>,
    startIndex: Int,
    slideshow: Boolean,
    prefs: Prefs,
    actions: Actions,
    onBack: () -> Unit,
    onEdit: (MediaItem) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = startIndex) { items.size }
    var chromeVisible by remember { mutableStateOf(true) }
    var detailsOpen by remember { mutableStateOf(false) }
    var moreOpen by remember { mutableStateOf(false) }
    var playingSlideshow by remember { mutableStateOf(slideshow) }
    val current = items[pagerState.currentPage.coerceIn(0, items.lastIndex)]

    val colors = LocalLumaColors.current
    val viewerBg = colors.viewerBackground
    val backdrop = rememberLayerBackdrop {
        drawRect(viewerBg)
        drawContent()
    }

    LaunchedEffect(playingSlideshow, pagerState.currentPage) {
        if (playingSlideshow && items.size > 1) {
            delay(prefs.slideshowSeconds * 1000L)
            val next = (pagerState.currentPage + 1) % items.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(Modifier.fillMaxSize().background(viewerBg)) {
        // Recorded layer: the photo/video pager only.
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val item = items[page]
                if (item.isVideo) {
                    VideoPage(item, isCurrent = page == pagerState.currentPage,
                        onTap = { chromeVisible = !chromeVisible })
                } else {
                    ZoomablePhoto(item, onTap = { chromeVisible = !chromeVisible })
                }
            }
        }

        // iPhone Photos-style chrome (Bishal's reference, 26 Dec 2026):
        // clean full-width glass bars, no heavy grey pills.
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .glassSurface(backdrop, RoundedCornerShape(0.dp))
                    .statusBarsPadding()
                    .padding(horizontal = DesignTokens.Space.Xs, vertical = DesignTokens.Space.Xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack)
                Column(Modifier.weight(1f).padding(horizontal = DesignTokens.Space.Xs)) {
                    Text(
                        viewerDate(current.sortTimeMs),
                        style = MaterialTheme.typography.titleLarge, color = colors.onSurface,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        viewerTime(current.sortTimeMs),
                        style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceMuted,
                        maxLines = 1,
                    )
                }
                if (items.size > 1) {
                    BarIconButton(
                        if (playingSlideshow) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        if (playingSlideshow) "Pause slideshow" else "Play slideshow",
                    ) { playingSlideshow = !playingSlideshow }
                }
            }
        }

        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .glassSurface(backdrop, RoundedCornerShape(0.dp))
                    .navigationBarsPadding()
                    .padding(horizontal = DesignTokens.Space.Md, vertical = DesignTokens.Space.Xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ViewerAction(Icons.Filled.IosShare, "Share", Modifier.weight(1f)) {
                    actions.share(listOf(current))
                }
                ViewerAction(Icons.Filled.EditNote, "Edit", Modifier.weight(1f)) {
                    if (current.isVideo) actions.toast("Editing is for photos")
                    else onEdit(current)
                }
                ViewerAction(
                    if (current.id in prefs.favorites) Icons.Filled.Favorite
                    else Icons.Filled.FavoriteBorder,
                    "Favorite", Modifier.weight(1f),
                    tint = if (current.id in prefs.favorites) colors.accent else colors.onSurface,
                ) {
                    prefs.toggleFavorite(current.id)
                    actions.toast(
                        if (current.id in prefs.favorites) "Added to Favorites"
                        else "Removed from Favorites"
                    )
                }
                ViewerAction(Icons.Filled.DeleteOutline, "Delete", Modifier.weight(1f)) {
                    actions.trash(listOf(current))
                }
                Box(
                    Modifier.weight(1f).height(48.dp)
                        .clickable { moreOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(30.dp)
                            .border(1.5.dp, colors.onSurface, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.MoreHoriz, contentDescription = "More actions",
                            tint = colors.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    if (moreOpen) {
        ModalBottomSheet(onDismissRequest = { moreOpen = false }) {
            Column(Modifier.padding(bottom = DesignTokens.Space.Lg).navigationBarsPadding()) {
                Text(
                    "${pagerState.currentPage + 1} of ${items.size} · ${current.bucketName}",
                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceMuted,
                    modifier = Modifier.padding(
                        horizontal = DesignTokens.Space.Lg, vertical = DesignTokens.Space.Sm),
                )
                if (!current.isVideo) {
                    SettingRow(Icons.Filled.Wallpaper, "Set as wallpaper", onClick = {
                        moreOpen = false
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                MediaRepository.setWallpaper(context, current)
                            }
                            actions.toast(if (ok) "Wallpaper set" else "Could not set wallpaper")
                        }
                    })
                }
                SettingRow(Icons.Filled.Info, "Details", onClick = {
                    moreOpen = false; detailsOpen = true
                })
                if (items.size > 1) {
                    SettingRow(
                        Icons.Filled.Slideshow,
                        if (playingSlideshow) "Pause slideshow" else "Play slideshow",
                        onClick = { moreOpen = false; playingSlideshow = !playingSlideshow },
                    )
                }
            }
        }
    }

    if (detailsOpen) {
        ModalBottomSheet(onDismissRequest = { detailsOpen = false }) {
            DetailsSheet(current, "${pagerState.currentPage + 1} of ${items.size}")
        }
    }
}

@Composable
private fun ViewerAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val colors = LocalLumaColors.current
    Box(
        modifier.height(48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint ?: colors.onSurface,
            modifier = Modifier.size(26.dp))
    }
}

private fun viewerDate(ms: Long): String =
    if (ms <= 0) "Unknown date"
    else SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(ms))

private fun viewerTime(ms: Long): String =
    if (ms <= 0) "" else SimpleDateFormat("H:mm", Locale.getDefault()).format(Date(ms))

@Composable
private fun ZoomablePhoto(item: MediaItem, onTap: () -> Unit) {
    var scale by remember(item.id) { mutableFloatStateOf(1f) }
    var offset by remember(item.id) { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 6f)
        offset = if (scale > 1f) offset + panChange else Offset.Zero
    }
    Box(
        Modifier.fillMaxSize()
            .pointerInput(item.id) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = {
                        if (scale > 1f) { scale = 1f; offset = Offset.Zero }
                        else scale = 2.5f
                    },
                )
            }
            .transformable(transformState),
        contentAlignment = Alignment.Center,
    ) {
        FullPhoto(
            item,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale; scaleY = scale
                translationX = offset.x; translationY = offset.y
            },
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun VideoPage(item: MediaItem, isCurrent: Boolean, onTap: () -> Unit) {
    var videoView by remember { mutableStateOf<VideoView?>(null) }
    var playing by remember(item.id) { mutableStateOf(false) }
    var positionMs by remember(item.id) { mutableIntStateOf(0) }
    var durationMs by remember(item.id) { mutableIntStateOf(item.durationMs.toInt()) }
    var scrubbing by remember { mutableStateOf(false) }

    DisposableEffect(item.id) {
        onDispose { videoView?.stopPlayback() }
    }
    LaunchedEffect(isCurrent) {
        if (!isCurrent) {
            videoView?.pause(); playing = false
        }
    }
    LaunchedEffect(playing, scrubbing) {
        while (playing && !scrubbing) {
            positionMs = videoView?.currentPosition ?: positionMs
            delay(250)
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(item.uri)
                    setOnPreparedListener { mp ->
                        durationMs = mp.duration
                        if (isCurrent) { start(); playing = true }
                    }
                    setOnCompletionListener { playing = false; positionMs = durationMs }
                    videoView = this
                }
            },
            modifier = Modifier.fillMaxSize()
                .pointerInput(item.id) { detectTapGestures(onTap = { onTap() }) },
        )
        if (!playing) {
            GlassIconButton(
                backdrop = null, icon = Icons.Filled.PlayArrow,
                description = "Play video",
                onClick = { videoView?.start(); playing = true },
                modifier = Modifier.size(72.dp),
            )
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(bottom = 96.dp, start = DesignTokens.Space.Lg, end = DesignTokens.Space.Lg)
                .clip(RoundedCornerShape(DesignTokens.Radius.Lg))
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = DesignTokens.Space.Md, vertical = DesignTokens.Space.Xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BarIconButton(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    if (playing) "Pause" else "Play",
                    onClick = {
                        if (playing) { videoView?.pause(); playing = false }
                        else { videoView?.start(); playing = true }
                    },
                    tint = Color.White,
                )
                Text(formatDuration(positionMs.toLong()), color = Color.White,
                    style = MaterialTheme.typography.labelMedium)
                LumaSlider(
                    value = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f,
                    onValueChange = { fraction ->
                        scrubbing = true
                        positionMs = (fraction * durationMs).toInt()
                    },
                    onValueChangeFinished = {
                        videoView?.seekTo(positionMs)
                        scrubbing = false
                    },
                    modifier = Modifier.weight(1f),
                )
                Text(formatDuration(durationMs.toLong()), color = Color.White,
                    style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun DetailsSheet(item: MediaItem, position: String? = null) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    var exif by remember(item.id) { mutableStateOf<Map<String, String>>(emptyMap()) }
    LaunchedEffect(item.id) {
        exif = withContext(Dispatchers.IO) {
            val base = MediaRepository.readExif(context, item).toMutableMap()
            if (isRawFile(item.name, item.mimeType)) {
                base["Format"] = "RAW"
                val file = com.bishalaryal.lumagallery.data.RawEngine
                    .copyToCache(context, item.uri, item.name)
                val info = file?.let {
                    com.bishalaryal.lumagallery.data.RawEngine.probe(it.absolutePath)
                }
                if (info != null) {
                    if (info.make.isNotBlank()) base["Camera make"] = info.make
                    if (info.model.isNotBlank()) base["Camera model"] = info.model
                    if (info.lens.isNotBlank()) base["Lens"] = info.lens
                    if (info.iso.isNotBlank()) base["ISO"] = info.iso
                    if (info.aperture.isNotBlank()) base["Aperture"] = "f/" + info.aperture
                    if (info.shutter.isNotBlank()) base["Exposure"] = info.shutter + "s"
                    if (info.focal.isNotBlank()) base["Focal length"] = info.focal + "mm"
                    if (info.width > 0) base["RAW dimensions"] =
                        "${info.width} × ${info.height}"
                    if (info.asShotTempK.isNotBlank())
                        base["White balance (as shot)"] = info.asShotTempK + "K"
                }
            }
            base
        }
    }
    Column(
        Modifier.padding(DesignTokens.Space.Lg).navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Text("Details", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
        Spacer(Modifier.height(DesignTokens.Space.Md))
        if (position != null) DetailRow("Position", position)
        DetailRow("Name", item.name)
        DetailRow("Date", formatDate(item.sortTimeMs))
        DetailRow("Album", item.bucketName)
        if (item.relativePath.isNotBlank()) DetailRow("Folder", item.relativePath)
        DetailRow("Size", formatSize(item.sizeBytes))
        if (item.width > 0 && item.height > 0) {
            DetailRow("Dimensions", "${item.width} × ${item.height}")
        }
        if (item.isVideo) DetailRow("Duration", formatDuration(item.durationMs))
        if (item.mimeType.isNotBlank()) DetailRow("Type", item.mimeType)
        exif.forEach { (k, v) -> DetailRow(k, v) }
        Spacer(Modifier.height(DesignTokens.Space.Lg))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = LocalLumaColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = DesignTokens.Space.Xs)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceMuted,
            modifier = Modifier.width(130.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface,
            modifier = Modifier.weight(1f))
    }
}
