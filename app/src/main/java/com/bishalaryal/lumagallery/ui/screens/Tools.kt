package com.bishalaryal.lumagallery.ui.screens

import androidx.activity.compose.BackHandler
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bishalaryal.lumagallery.data.Album
import com.bishalaryal.lumagallery.data.MediaItem
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.data.Prefs
import com.bishalaryal.lumagallery.data.formatSize
import com.bishalaryal.lumagallery.ui.elements.BarIconButton
import com.bishalaryal.lumagallery.ui.elements.EmptyState
import com.bishalaryal.lumagallery.ui.elements.FilterChip
import com.bishalaryal.lumagallery.ui.elements.GlassButton
import com.bishalaryal.lumagallery.ui.elements.GlassCard
import com.bishalaryal.lumagallery.ui.elements.GlassTopBar
import com.bishalaryal.lumagallery.ui.elements.LumaSlider
import com.bishalaryal.lumagallery.ui.elements.MediaThumbnail
import com.bishalaryal.lumagallery.ui.elements.SectionHeader
import com.bishalaryal.lumagallery.ui.elements.glassSurface
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------------- Collage ----------------

@Composable
fun CollageScreen(
    items: List<MediaItem>,
    prefs: Prefs,
    actions: Actions,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val scope = rememberCoroutineScope()
    val photos = remember(items) { items.filter { !it.isVideo } }
    var selected by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    BackHandler(enabled = selected.isNotEmpty()) { selected = emptyList() }
    var columns by remember { mutableIntStateOf(2) }
    var spacing by remember { mutableFloatStateOf(8f) }
    var saving by remember { mutableStateOf(false) }

    val backdrop = rememberLayerBackdrop {
        val bg = colors.background
        drawRect(bg)
        drawContent()
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Column(Modifier.fillMaxSize()) {
                Spacer(Modifier.statusBarsPadding().height(DesignTokens.Space.TopBarClearance))
                Text(
                    "Pick 2–6 photos (${selected.size} selected)",
                    style = MaterialTheme.typography.titleMedium, color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = DesignTokens.Space.ScreenPadding),
                )
                Spacer(Modifier.height(DesignTokens.Space.Sm))
                if (selected.size >= 2) {
                    // Live collage preview
                    val rows = selected.chunked(columns)
                    Column(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding)
                            .clip(RoundedCornerShape(DesignTokens.Radius.Card))
                            .background(Color.White)
                            .padding(spacing.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.dp),
                    ) {
                        rows.forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing.dp)) {
                                rowItems.forEach { photo ->
                                    MediaThumbnail(
                                        photo,
                                        Modifier.weight(1f).aspectRatio(1f)
                                            .clip(RoundedCornerShape(DesignTokens.Radius.Xs)),
                                        sizePx = 512,
                                    )
                                }
                                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    Spacer(Modifier.height(DesignTokens.Space.Sm))
                    Row(
                        Modifier.padding(horizontal = DesignTokens.Space.ScreenPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs),
                    ) {
                        Text("Columns", color = colors.onSurface,
                            style = MaterialTheme.typography.bodyMedium)
                        listOf(2, 3).forEach { c ->
                            FilterChip("$c", columns == c, { columns = c })
                        }
                        Spacer(Modifier.width(DesignTokens.Space.Sm))
                        Text("Gap", color = colors.onSurface,
                            style = MaterialTheme.typography.bodyMedium)
                        LumaSlider(spacing, { spacing = it }, Modifier.weight(1f), 0f..32f)
                    }
                    Spacer(Modifier.height(DesignTokens.Space.Sm))
                }
                if (photos.isEmpty()) {
                    EmptyState(Icons.Filled.PhotoLibrary, "No photos",
                        "Collage needs photos on this phone.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(prefs.gridColumns),
                        contentPadding = PaddingValues(
                            bottom = WindowInsets.navigationBars.asPaddingValues()
                                .calculateBottomPadding() +
                                DesignTokens.Space.BottomBarClearance,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.GridGap),
                        verticalArrangement = Arrangement.spacedBy(DesignTokens.Space.GridGap),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(photos, key = { it.id }) { photo ->
                            val isSelected = selected.any { it.id == photo.id }
                            MediaCell(
                                item = photo, selected = isSelected, selectionMode = true,
                                favorite = false,
                                onClick = {
                                    selected = if (isSelected) {
                                        selected.filter { it.id != photo.id }
                                    } else if (selected.size < 6) {
                                        selected + photo
                                    } else {
                                        actions.toast("Maximum 6 photos")
                                        selected
                                    }
                                },
                                onLongClick = {},
                            )
                        }
                    }
                }
            }
        }
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()) {
            GlassTopBar(
                backdrop = backdrop, title = "Collage",
                subtitle = "${selected.size} of 6 photos",
                navigation = { BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack) },
                actions = {
                    GlassButton(
                        backdrop, if (saving) "Saving…" else "Save collage",
                        onClick = {
                            if (selected.size < 2) {
                                actions.toast("Pick at least 2 photos")
                                return@GlassButton
                            }
                            saving = true
                            scope.launch {
                                val bmp = withContext(Dispatchers.IO) {
                                    buildCollage(context, selected, columns, spacing.toInt())
                                }
                                val uri = if (bmp != null) {
                                    withContext(Dispatchers.IO) {
                                        MediaRepository.saveBitmapCopy(context, bmp, "LumaCollage")
                                    }
                                } else null
                                saving = false
                                if (uri != null) {
                                    actions.toast("Collage saved to Pictures/Luma Gallery")
                                    actions.refresh()
                                    onBack()
                                } else actions.toast("Could not save collage")
                            }
                        },
                        primary = true, enabled = selected.size >= 2 && !saving,
                    )
                },
            )
        }
    }
}

private fun buildCollage(
    context: android.content.Context,
    photos: List<MediaItem>,
    columns: Int,
    gapPx: Int,
): Bitmap? {
    val cell = 800
    val rows = (photos.size + columns - 1) / columns
    val width = columns * cell + (columns + 1) * gapPx * 4
    val height = rows * cell + (rows + 1) * gapPx * 4
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint().apply { isFilterBitmap = true }
    photos.forEachIndexed { index, photo ->
        val bmp = MediaRepository.loadBitmap(context, photo.uri, 1200) ?: return@forEachIndexed
        val col = index % columns
        val row = index / columns
        val left = gapPx * 4 + col * (cell + gapPx * 4)
        val top = gapPx * 4 + row * (cell + gapPx * 4)
        // Center-crop source to square
        val side = minOf(bmp.width, bmp.height)
        val src = android.graphics.Rect(
            (bmp.width - side) / 2, (bmp.height - side) / 2,
            (bmp.width + side) / 2, (bmp.height + side) / 2,
        )
        val dst = android.graphics.Rect(left, top, left + cell, top + cell)
        canvas.drawBitmap(bmp, src, dst, paint)
    }
    return out
}

// ---------------- Free up space ----------------

@Composable
fun FreeUpScreen(
    items: List<MediaItem>,
    prefs: Prefs,
    actions: Actions,
    onBack: () -> Unit,
    onOpenAlbum: (String) -> Unit,
) {
    val colors = LocalLumaColors.current
    val totalBytes = remember(items) { items.sumOf { it.sizeBytes } }
    val large = remember(items) {
        items.filter { it.sizeBytes >= 10_000_000 }.sortedByDescending { it.sizeBytes }
    }
    val duplicates = remember(items) {
        items.groupBy { Triple(it.sizeBytes, it.width, it.height) }
            .values.filter { group ->
                group.size > 1 && group.first().sizeBytes > 0 &&
                    (group.map { it.name.substringBeforeLast('.').lowercase() }.distinct().size < group.size ||
                        group.size >= 2)
            }
            .flatten()
            .sortedByDescending { it.sizeBytes }
    }
    val screenshots = remember(items) { items.filter { it.isScreenshot } }
    var selected by remember { mutableStateOf<Set<Long>>(emptySet()) }
    BackHandler(enabled = selected.isNotEmpty()) { selected = emptySet() }
    var section by remember { mutableStateOf("large") }

    val backdrop = rememberLayerBackdrop {
        val bg = colors.background
        drawRect(bg)
        drawContent()
    }

    val shown = when (section) {
        "duplicates" -> duplicates
        "screenshots" -> screenshots
        else -> large
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() +
                        DesignTokens.Space.TopBarClearance,
                    bottom = WindowInsets.navigationBars.asPaddingValues()
                        .calculateBottomPadding() +
                        DesignTokens.Space.BottomBarClearance,
                    start = DesignTokens.Space.ScreenPadding,
                    end = DesignTokens.Space.ScreenPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm),
            ) {
                item {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(DesignTokens.Space.Md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Storage, null, tint = colors.accent)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Library size", style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface)
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Xs))
                            Text(
                                "${items.size} items · ${formatSize(totalBytes)} total\n" +
                                    "${items.count { it.isVideo }} videos · " +
                                    "${screenshots.size} screenshots · " +
                                    "${large.size} large files (10 MB+)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceMuted,
                            )
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs)) {
                        item { FilterChip("Large files", section == "large", { section = "large"; selected = emptySet() }) }
                        item { FilterChip("Possible duplicates", section == "duplicates", { section = "duplicates"; selected = emptySet() }) }
                        item { FilterChip("Screenshots", section == "screenshots", { section = "screenshots"; selected = emptySet() }) }
                    }
                }
                item {
                    Text(
                        when (section) {
                            "duplicates" -> "Same size and dimensions — check before deleting. " +
                                "Nothing is deleted without your selection and system confirmation."
                            "screenshots" -> "Review screenshots and move old ones to trash."
                            else -> "Files of 10 MB or more, largest first."
                        },
                        style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted,
                    )
                }
                if (shown.isEmpty()) {
                    item {
                        EmptyState(Icons.Filled.Storage, "Nothing to clean",
                            "No items in this section. Your library looks tidy.")
                    }
                }
                items(shown, key = { it.id }) { item ->
                    val isSelected = item.id in selected
                    GlassCard(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(DesignTokens.Space.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MediaThumbnail(
                                item,
                                Modifier.size(56.dp).clip(RoundedCornerShape(DesignTokens.Radius.Sm)),
                            )
                            Spacer(Modifier.width(DesignTokens.Space.Sm))
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${formatSize(item.sizeBytes)} · ${item.bucketName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceMuted,
                                )
                            }
                            GlassButton(
                                null, if (isSelected) "Selected" else "Select",
                                onClick = {
                                    selected = if (isSelected) selected - item.id
                                    else selected + item.id
                                },
                                primary = isSelected,
                            )
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(DesignTokens.Space.Md))
                    GlassButton(
                        null, "Open Screenshots folder",
                        { onOpenAlbum("screenshots") }, Modifier.fillMaxWidth(),
                        icon = Icons.Filled.Screenshot,
                    )
                }
            }
        }
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()) {
            if (selected.isNotEmpty()) {
                val selectedBytes = items.filter { it.id in selected }.sumOf { it.sizeBytes }
                GlassTopBar(
                    backdrop = backdrop,
                    title = "${selected.size} selected",
                    subtitle = "Frees ${formatSize(selectedBytes)}",
                    navigation = {
                        BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack)
                    },
                    actions = {
                        GlassButton(
                            backdrop, "Move to trash",
                            onClick = {
                                actions.trash(items.filter { it.id in selected })
                                selected = emptySet()
                            },
                            primary = true, icon = Icons.Filled.Delete,
                        )
                    },
                )
            } else {
                GlassTopBar(
                    backdrop = backdrop, title = "Free up space",
                    navigation = { BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack) },
                )
            }
        }
    }
}

// ---------------- Pro Mode picker (v0.3.0) ----------------

/** More -> Creativity -> Pro Mode: pick a photo, opens editor in Pro. */
@Composable
fun ProPickerScreen(
    items: List<MediaItem>,
    actions: Actions,
    onBack: () -> Unit,
    onPick: (MediaItem) -> Unit,
) {
    val colors = LocalLumaColors.current
    val photos = remember(items) { items.filter { !it.isVideo } }
    val backdrop = rememberLayerBackdrop {
        val bg = colors.background
        drawRect(bg)
        drawContent()
    }
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Column(Modifier.fillMaxSize()) {
                Spacer(Modifier.statusBarsPadding()
                    .height(DesignTokens.Space.TopBarClearance))
                Text(
                    "Pick a photo for Pro Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(
                        horizontal = DesignTokens.Space.ScreenPadding),
                )
                Text(
                    "Curves, HSL, color wheels, LUTs, scopes, presets, mask brush. " +
                        "RAW (DNG/CR2/CR3/NEF/ARW/RAF) develops with LibRaw.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceMuted,
                    modifier = Modifier.padding(
                        horizontal = DesignTokens.Space.ScreenPadding,
                        vertical = DesignTokens.Space.Xs),
                )
                if (photos.isEmpty()) {
                    EmptyState(Icons.Filled.PhotoLibrary, "No photos yet",
                        "Pro Mode needs photos on this phone.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(DesignTokens.Space.Xs),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(photos, key = { it.id }) { item ->
                            Box(Modifier.aspectRatio(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onPick(item) }) {
                                MediaThumbnail(item, Modifier.fillMaxSize(),
                                    sizePx = 384)
                                if (isRawFile(item.name, item.mimeType)) {
                                    Text("RAW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Black,
                                        modifier = Modifier.align(Alignment.TopStart)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(DesignTokens.Editor.SelectedYellow)
                                            .padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        GlassTopBar(
            backdrop = backdrop, title = "Pro Mode",
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            navigation = {
                BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back",
                    onClick = onBack)
            },
        )
    }
}
