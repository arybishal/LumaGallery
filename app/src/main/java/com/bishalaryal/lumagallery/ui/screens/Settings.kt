package com.bishalaryal.lumagallery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoAlbum
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.LinearProgressIndicator
import com.bishalaryal.lumagallery.data.AiModules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.bishalaryal.lumagallery.data.Album
import com.bishalaryal.lumagallery.data.Prefs
import com.bishalaryal.lumagallery.data.Updater
import com.bishalaryal.lumagallery.ui.elements.BarIconButton
import com.bishalaryal.lumagallery.ui.elements.FilterChip
import com.bishalaryal.lumagallery.ui.elements.GlassButton
import com.bishalaryal.lumagallery.ui.elements.GlassCard
import com.bishalaryal.lumagallery.ui.elements.GlassTopBar
import com.bishalaryal.lumagallery.ui.elements.TopChromeScrim
import com.bishalaryal.lumagallery.ui.elements.LumaSlider
import com.bishalaryal.lumagallery.ui.elements.LumaSwitch
import com.bishalaryal.lumagallery.ui.elements.CollapsibleSection
import com.bishalaryal.lumagallery.ui.elements.SettingRow
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

@Composable
fun SettingsScreen(
    prefs: Prefs,
    actions: Actions,
    deviceAlbums: List<Album>,
    onBack: () -> Unit,
    onOpenHidden: () -> Unit,
    updateChecking: Boolean = false,
    onCheckForUpdates: () -> Unit = {},
) {
    val colors = LocalLumaColors.current
    val context = LocalContext.current
    val currentVersion = Updater.currentVersion(context)
    val backdrop = rememberLayerBackdrop {
        val bg = colors.background
        drawRect(bg)
        drawContent()
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() +
                        DesignTokens.Space.TopBarClearance,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                        DesignTokens.Space.BottomBarClearance,
                ),
            ) {
                item {
                    CollapsibleSection("Appearance", summary = prefs.themeMode.replaceFirstChar { it.uppercase() } + " · ${prefs.gridColumns} columns", initiallyExpanded = true) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column(Modifier.padding(DesignTokens.Space.Md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Filled.DarkMode)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Theme", style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface)
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Sm))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs)) {
                                items(listOf(
                                    "system" to "System", "light" to "Light", "dark" to "Dark",
                                )) { (key, label) ->
                                    FilterChip(label, prefs.themeMode == key, { prefs.updateTheme(key) })
                                }
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Md))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Filled.Palette)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Accent color", style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface)
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Sm))
                            // Equal-weight slots: all 6 circles stay full 48dp circles
                            // inside the card at any phone width (v0.1.1 overflow fix).
                            Row(Modifier.fillMaxWidth()) {
                                DesignTokens.AccentOptions.forEachIndexed { index, (name, color) ->
                                    BoxWithConstraints(
                                        Modifier.weight(1f).height(DesignTokens.Size.IconButton)
                                            .clickable(role = Role.Button) { prefs.updateAccent(index) }
                                            .semantics { contentDescription = "Accent $name" },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        val circle = minOf(DesignTokens.Size.IconButton, maxWidth)
                                        Box(
                                            Modifier.size(circle).clip(CircleShape)
                                                .background(color, CircleShape)
                                                .border(
                                                    if (prefs.accentIndex == index) 3.dp else 1.dp,
                                                    if (prefs.accentIndex == index) colors.onSurface
                                                    else colors.outline,
                                                    CircleShape,
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (prefs.accentIndex == index) {
                                                Icon(Icons.Filled.Check, null, tint = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Md))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Filled.GridView)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Photos grid columns: ${prefs.gridColumns}",
                                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurface,
                                    modifier = Modifier.weight(1f))
                            }
                            LumaSlider(
                                value = prefs.gridColumns.toFloat(),
                                onValueChange = { prefs.updateColumns(it.toInt()) },
                                valueRange = 2f..12f,  // pinch-zoom range (v0.1.3)
                            )
                            // Album detail has its own count (v0.5.1) so
                            // Photos pinch never shrinks Favorites/albums.
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Filled.GridView)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Album grid columns: ${prefs.albumGridColumns}",
                                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurface,
                                    modifier = Modifier.weight(1f))
                            }
                            LumaSlider(
                                value = prefs.albumGridColumns.toFloat(),
                                onValueChange = { prefs.updateAlbumColumns(it.toInt()) },
                                valueRange = 2f..12f,
                            )
                            }
                }
                    }
                }
                item {
                    CollapsibleSection("Liquid glass", summary = if (prefs.glassEnabled) "On · ${(prefs.glassIntensity*100).toInt()}%" else "Off", initiallyExpanded = false) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column(Modifier.padding(vertical = DesignTokens.Space.Xs)) {
                            SettingRow(
                                Icons.Filled.WaterDrop, "Liquid glass",
                                subtitle = "iPhone-style translucent blur and lens. " +
                                    "Turn off for plain translucent bars.",
                                trailing = {
                                    LumaSwitch(prefs.glassEnabled, prefs::updateGlass, "Liquid glass")
                                },
                            )
                            Column(Modifier.padding(horizontal = DesignTokens.Space.Md)) {
                                Text(
                                    "Glass intensity: ${(prefs.glassIntensity * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface,
                                )
                                LumaSlider(
                                    value = prefs.glassIntensity,
                                    onValueChange = { prefs.updateGlassIntensity(it) },
                                    valueRange = 0.4f..1.6f,
                                )
                                Text(
                                    "Blur needs Android 12+, lens refraction Android 13+. " +
                                        "Older phones use the translucent fallback automatically.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceMuted,
                                )
                                Spacer(Modifier.height(DesignTokens.Space.Sm))
                            }
                            }
                }
                    }
                }
                item {
                    CollapsibleSection("Customize pinned", summary = "5 folders", initiallyExpanded = false) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column {
                            PinnedToggle(Icons.Filled.Photo, "All photos", prefs.pinnedAll) { prefs.updatePinned("all", it) }
                            PinnedToggle(Icons.Filled.CameraAlt, "Camera", prefs.pinnedCamera) { prefs.updatePinned("camera", it) }
                            PinnedToggle(Icons.Filled.Screenshot, "Screenshots", prefs.pinnedScreenshots) { prefs.updatePinned("screenshots", it) }
                            PinnedToggle(Icons.Filled.VideoLibrary, "Videos", prefs.pinnedVideos) { prefs.updatePinned("videos", it) }
                            PinnedToggle(Icons.Filled.Favorite, "Favorites", prefs.pinnedFavorites) { prefs.updatePinned("favorites", it) }
                            }
                }
                    }
                }
                item {
                    CollapsibleSection("Library", summary = "${deviceAlbums.size} folders", initiallyExpanded = false) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column {
                            SettingRow(
                                Icons.Filled.History, "On this day",
                                subtitle = "Show memories from this date in past years",
                                trailing = {
                                    LumaSwitch(prefs.onThisDay, prefs::updateOnThisDay, "On this day")
                                },
                            )
                            SettingRow(
                                Icons.Filled.VisibilityOff, "Hidden albums",
                                subtitle = "${prefs.hiddenAlbums.size} hidden · tap to manage",
                                onClick = onOpenHidden,
                            )
                            SettingRow(
                                Icons.Filled.PhotoAlbum, "All albums",
                                subtitle = "${deviceAlbums.size} folders on this phone",
                                onClick = onOpenHidden,
                            )
                            }
                }
                    }
                }
                item {
                    CollapsibleSection("Sharing & slideshow", summary = "${prefs.slideshowSeconds}s slideshow", initiallyExpanded = false) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column {
                            SettingRow(
                                Icons.Filled.Share, "Convert HEIF before sending",
                                subtitle = "Share HEIC/HEIF photos as JPEG",
                                trailing = {
                                    LumaSwitch(prefs.convertHeif, prefs::updateConvertHeif,
                                        "Convert HEIF before sending")
                                },
                            )
                            Column(Modifier.padding(horizontal = DesignTokens.Space.Md)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconTile(Icons.Filled.Slideshow)
                                    Spacer(Modifier.width(DesignTokens.Space.Sm))
                                    Text(
                                        "Slideshow interval: ${prefs.slideshowSeconds}s",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface,
                                    )
                                }
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs),
                                    modifier = Modifier.padding(vertical = DesignTokens.Space.Sm),
                                ) {
                                    items(listOf(2, 3, 5, 10)) { sec ->
                                        FilterChip("${sec}s", prefs.slideshowSeconds == sec,
                                            { prefs.updateSlideshowSeconds(sec) })
                                    }
                                }
                            }
                            }
                }
                    }
                }
                item {
                    CollapsibleSection("App update", summary = "v$currentVersion", initiallyExpanded = true) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column(Modifier.padding(vertical = DesignTokens.Space.Xs)) {
                            SettingRow(
                                Icons.Filled.Update, "Luma Gallery $currentVersion",
                                subtitle = if (prefs.updateLastCheckedAt > 0L) {
                                    "Last checked " + SimpleDateFormat(
                                        "d MMM yyyy, HH:mm", Locale.getDefault(),
                                    ).format(Date(prefs.updateLastCheckedAt)) +
                                        if (prefs.updateLastResult.isNotEmpty())
                                            " · ${prefs.updateLastResult}" else ""
                                } else {
                                    "Not checked yet"
                                },
                            )
                            SettingRow(
                                Icons.Filled.Update, "Check on app open",
                                subtitle = "Silently check GitHub for a new version " +
                                    "every time the app opens. Never blocks offline use.",
                                trailing = {
                                    LumaSwitch(prefs.updateCheckOnOpen,
                                        prefs::updateCheckOnOpen, "Check on app open")
                                },
                            )
                            Column(Modifier.padding(
                                horizontal = DesignTokens.Space.Md,
                                vertical = DesignTokens.Space.Sm,
                            )) {
                                GlassButton(
                                    backdrop = null,
                                    text = if (updateChecking) "Checking…"
                                        else "Check for updates",
                                    onClick = onCheckForUpdates,
                                    modifier = Modifier.fillMaxWidth(),
                                    primary = true,
                                    enabled = !updateChecking,
                                )
                            }
                            }
                }
                    }
                }
                item {
                    AiModulesSection(actions)
                }
                item {
                    CollapsibleSection("About", summary = "v$currentVersion", initiallyExpanded = false) {
                    GlassCard(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    ) {
                        Column(Modifier.padding(DesignTokens.Space.Md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Filled.Info)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Luma Gallery $currentVersion",
                                    style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Sm))
                            Text(
                                "A gallery with iPhone-style liquid glass that works fully offline. " +
                                    "Screenshots and Videos always get their own folders. " +
                                    "Edits and collages save as copies in Pictures/Luma Gallery; " +
                                    "originals are never overwritten.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceMuted,
                            )
                            Spacer(Modifier.height(DesignTokens.Space.Md))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Filled.PrivacyTip)
                                Spacer(Modifier.width(DesignTokens.Space.Sm))
                                Text("Privacy", style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface)
                            }
                            Spacer(Modifier.height(DesignTokens.Space.Xs))
                            Text(
                                "No account, no ads, no tracking, no upload. Your photos never " +
                                    "leave this phone unless you share them yourself. The only " +
                                    "network use is the optional update check to GitHub (and the " +
                                    "one-time AI model download). Favorites, hidden albums and " +
                                    "settings are stored only on this device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceMuted,
                            )
                            Spacer(Modifier.height(DesignTokens.Space.Sm))
                            Text(
                                "Liquid glass by Kyant0 AndroidLiquidGlass (Backdrop), Apache-2.0. " +
                                    "ML Kit / MediaPipe by Google.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceMuted,
                            )
                            }
                    }
                }
            }
        }
        }
        TopChromeScrim(Modifier.align(Alignment.TopCenter))
        Column(
            // Scrim above content / below bar (v0.5.1 ghost fix); the
            // v0.2.1 band was a background on this Column itself.
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .statusBarsPadding(),
        ) {
            GlassTopBar(
                backdrop = backdrop, title = "Settings",
                navigation = { BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack) },
            )
        }
    }
}

@Composable
private fun PinnedToggle(icon: ImageVector, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    SettingRow(
        icon, label,
        trailing = { LumaSwitch(checked, onChange, "Show $label in Pinned") },
    )
}

/** 36dp accent icon tile, same as SettingRow (DESIGN.md 6.9) — used for
 *  in-card label rows so icons align with row icons (v0.1.1 audit fix). */
@Composable
private fun IconTile(icon: ImageVector) {
    val colors = LocalLumaColors.current
    Box(
        Modifier.size(30.dp).clip(RoundedCornerShape(DesignTokens.Radius.Xs))
            .background(colors.accent.copy(alpha = 0.10f), RoundedCornerShape(DesignTokens.Radius.Xs)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(17.dp))
    }
}


@Composable
private fun AiModulesSection(actions: Actions) {
    val colors = LocalLumaColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var refresh by remember { mutableStateOf(0) }
    var downloading by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf(0f) }
    CollapsibleSection("AI modules", summary = "Offline models", initiallyExpanded = false) {
        GlassCard(
            Modifier.fillMaxWidth()
                .padding(horizontal = DesignTokens.Space.ScreenPadding),
        ) {
            Column(Modifier.padding(vertical = DesignTokens.Space.Xs)) {
                Text(
                    "Big AI models download once from GitHub, then work fully offline. " +
                        "Delete anytime to free space.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted,
                    modifier = Modifier.padding(horizontal = DesignTokens.Space.Md,
                        vertical = DesignTokens.Space.Xs),
                )
                AiModules.ALL.forEach { module ->
                    val downloaded = remember(refresh, module.id) {
                        AiModules.isDownloaded(context, module)
                    }
                    SettingRow(
                        Icons.Filled.AutoAwesome, module.title,
                        subtitle = module.blurb + " " +
                            if (downloaded) "Downloaded · offline ready."
                            else "Not downloaded · ${module.sizeLabel}.",
                        trailing = {
                            if (downloading == module.id) {
                                Text("${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.accent)
                            } else if (downloaded) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete ${module.title}",
                                    tint = colors.onSurfaceMuted,
                                    modifier = Modifier.size(22.dp).clickable(role = Role.Button) {
                                        AiModules.delete(context, module)
                                        refresh++
                                        actions.toast("${module.title} deleted")
                                    })
                            } else {
                                Icon(Icons.Filled.Download, contentDescription = "Download ${module.title}",
                                    tint = colors.accent,
                                    modifier = Modifier.size(22.dp).clickable(role = Role.Button) {
                                        downloading = module.id; progress = 0f
                                        scope.launch {
                                            val ok = withContext(Dispatchers.IO) {
                                                AiModules.download(context, module) { p ->
                                                    progress = p
                                                }
                                            }
                                            downloading = null; refresh++
                                            actions.toast(if (ok) "${module.title} ready — works offline now"
                                                else "Download failed. Check internet and retry.")
                                        }
                                    })
                            }
                        },
                    )
                    if (downloading == module.id) {
                        LinearProgressIndicator(
                            progress = { progress },
                            color = colors.accent,
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = DesignTokens.Space.Md),
                        )
                    }
                }
            }
        }
    }
}
