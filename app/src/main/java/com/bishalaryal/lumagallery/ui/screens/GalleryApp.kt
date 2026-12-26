package com.bishalaryal.lumagallery.ui.screens

import androidx.compose.material.icons.automirrored.filled.Sort
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoAlbum
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Screenshot
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bishalaryal.lumagallery.data.Album
import com.bishalaryal.lumagallery.data.MediaItem
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.data.Prefs
import com.bishalaryal.lumagallery.data.UpdateInfo
import com.bishalaryal.lumagallery.data.Updater
import com.bishalaryal.lumagallery.data.dayLabel
import com.bishalaryal.lumagallery.data.formatDuration
import com.bishalaryal.lumagallery.ui.elements.BarIconButton
import com.bishalaryal.lumagallery.ui.elements.CollapsibleSection
import com.bishalaryal.lumagallery.ui.elements.DurationBadge
import com.bishalaryal.lumagallery.ui.elements.EmptyState
import com.bishalaryal.lumagallery.ui.elements.FilterChip
import com.bishalaryal.lumagallery.ui.elements.GlassBottomBar
import com.bishalaryal.lumagallery.ui.elements.GlassPanel
import com.bishalaryal.lumagallery.ui.elements.GlassButton
import com.bishalaryal.lumagallery.ui.elements.GlassTopBar
import com.bishalaryal.lumagallery.ui.elements.AlbumCoverThumbnail
import com.bishalaryal.lumagallery.ui.elements.BottomChromeScrim
import com.bishalaryal.lumagallery.ui.elements.MediaThumbnail
import com.bishalaryal.lumagallery.ui.elements.TopChromeScrim
import com.bishalaryal.lumagallery.ui.elements.SectionHeader
import com.bishalaryal.lumagallery.ui.elements.SelectionBadge
import com.bishalaryal.lumagallery.ui.elements.SettingRow
import com.bishalaryal.lumagallery.ui.elements.TabItem
import com.bishalaryal.lumagallery.ui.elements.UpdateCard
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface Route {
    data object Tabs : Route
    data class AlbumDetail(val albumId: String, val title: String) : Route
    data object AllAlbums : Route
    data class Viewer(val itemIds: List<Long>, val index: Int, val slideshow: Boolean = false) : Route
    data class Editor(val itemId: Long) : Route
    data object Collage : Route
    data object FreeUp : Route
    data object Settings : Route
    data object Trash : Route
}

class Actions(
    val trash: (List<MediaItem>) -> Unit,
    val deletePermanently: (List<MediaItem>) -> Unit,
    val restore: (List<MediaItem>) -> Unit,
    val share: (List<MediaItem>) -> Unit,
    val toast: (String) -> Unit,
    val refresh: () -> Unit,
)

fun hasMediaPermission(context: Context): Boolean {
    fun granted(p: String) =
        ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED
    return if (Build.VERSION.SDK_INT >= 33) {
        granted(Manifest.permission.READ_MEDIA_IMAGES) ||
            granted(Manifest.permission.READ_MEDIA_VIDEO) ||
            (Build.VERSION.SDK_INT >= 34 &&
                granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED))
    } else {
        granted(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}

fun isLimitedAccess(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 34) return false
    fun granted(p: String) =
        ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED
    return granted(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) &&
        !granted(Manifest.permission.READ_MEDIA_IMAGES)
}

@Composable
fun GalleryApp(prefs: Prefs) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val scope = rememberCoroutineScope()

    var permissionGranted by remember { mutableStateOf(hasMediaPermission(context)) }
    var limited by remember { mutableStateOf(isLimitedAccess(context)) }
    var loading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var items by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var trashed by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    // Back stack (v0.1.3): one Back press = exactly one step back.
    // Root is Tabs; every navigation pushes, Back pops one entry.
    // Only Back at the root (Photos tab, nothing selected) exits the app.
    val backStack = remember { mutableStateListOf<Route>(Route.Tabs) }
    val route: Route = backStack.last()  // snapshot list read -> recomposes on push/pop
    fun navigateTo(next: Route) {
        if (backStack.last() != next) backStack.add(next)
    }
    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
    var tab by remember { mutableIntStateOf(0) }
    var selectedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var pendingUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var glassToast by remember { mutableStateOf<String?>(null) }
    fun showGlassToast(msg: String) { glassToast = msg }
    LaunchedEffect(glassToast) { if (glassToast != null) { kotlinx.coroutines.delay(2600); glassToast = null } }
    var updateChecking by remember { mutableStateOf(false) }

    // Central Back handling, priority order (dialogs/sheets/menus and the
    // editor's unsaved-changes guard register their own handlers on top):
    // 1) clear multi-selection, 2) pop one route, 3) non-Photos tab -> Photos,
    // 4) disabled at root so the system exits the app.
    BackHandler(
        enabled = selectedIds.isNotEmpty() || backStack.size > 1 || tab != 0,
    ) {
        when {
            selectedIds.isNotEmpty() &&
                (route is Route.Tabs || route is Route.AlbumDetail) ->
                selectedIds = emptySet()
            backStack.size > 1 -> goBack()
            tab != 0 -> tab = 0
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        permissionGranted = hasMediaPermission(context)
        limited = isLimitedAccess(context)
        if (permissionGranted) refreshTick++
    }

    fun requestPermission() {
        val perms = when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
            )
            Build.VERSION.SDK_INT >= 33 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(perms)
    }

    // In-app updater (v0.1.2): silent check on every app open when enabled.
    // Offline or failure stays silent and never blocks the gallery.
    LaunchedEffect(Unit) {
        if (!prefs.updateCheckOnOpen) return@LaunchedEffect
        if (!Updater.hasNetwork(context)) return@LaunchedEffect
        try {
            val check = withContext(Dispatchers.IO) { Updater.checkForUpdate(context) }
            prefs.updateRecordCheck(
                if (check.isNewer) "Update available: ${check.latest.version}"
                else "Up to date (${check.currentVersion})"
            )
            if (check.isNewer &&
                prefs.updateSkippedVersion != check.latest.version &&
                System.currentTimeMillis() > prefs.updateRemindAfter
            ) {
                pendingUpdate = check.latest
            }
        } catch (e: Exception) {
            prefs.updateRecordCheck("Check failed: ${e.message ?: "network error"}")
        }
    }

    // Manual check from Settings: always shows a result.
    fun checkForUpdatesManually() {
        if (updateChecking) return
        updateChecking = true
        scope.launch {
            try {
                if (!Updater.hasNetwork(context)) {
                    prefs.updateRecordCheck("No internet connection")
                    showGlassToast("No internet connection")
                    return@launch
                }
                val check = withContext(Dispatchers.IO) { Updater.checkForUpdate(context) }
                if (check.isNewer) {
                    prefs.updateRecordCheck("Update available: ${check.latest.version}")
                    pendingUpdate = check.latest
                } else {
                    prefs.updateRecordCheck("Up to date (${check.currentVersion})")
                    showGlassToast("Luma Gallery is up to date (${check.currentVersion})")
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Update check failed"
                prefs.updateRecordCheck("Check failed: $msg")
                showGlassToast(msg)
            } finally {
                updateChecking = false
            }
        }
    }

    LaunchedEffect(permissionGranted, refreshTick) {
        if (!permissionGranted) return@LaunchedEffect
        loading = true
        loadError = null
        try {
            val (all, trash) = withContext(Dispatchers.IO) {
                MediaRepository.loadAll(context) to MediaRepository.loadTrashed(context)
            }
            items = all
            trashed = trash
        } catch (e: Exception) {
            loadError = e.message ?: "Could not read your library"
        }
        loading = false
    }

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedIds = emptySet()
            refreshTick++
        }
    }

    val actions = remember(prefs) {
        Actions(
            trash = { list ->
                if (list.isNotEmpty()) {
                    val sender = MediaRepository.trashRequest(context, list.map { it.uri }, true)
                    if (sender != null) {
                        consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
                    } else {
                        val consent = MediaRepository.deleteDirect(context, list.map { it.uri })
                        if (consent != null) {
                            consentLauncher.launch(IntentSenderRequest.Builder(consent).build())
                        } else {
                            selectedIds = emptySet(); refreshTick++
                            showGlassToast("Moved to trash")
                        }
                    }
                }
            },
            deletePermanently = { list ->
                if (list.isNotEmpty()) {
                    val sender = MediaRepository.deleteRequest(context, list.map { it.uri })
                    if (sender != null) {
                        consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
                    } else {
                        val consent = MediaRepository.deleteDirect(context, list.map { it.uri })
                        if (consent != null) {
                            consentLauncher.launch(IntentSenderRequest.Builder(consent).build())
                        } else {
                            selectedIds = emptySet(); refreshTick++
                        }
                    }
                }
            },
            restore = { list ->
                if (list.isNotEmpty()) {
                    val sender = MediaRepository.trashRequest(context, list.map { it.uri }, false)
                    if (sender != null) {
                        consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
                    }
                }
            },
            share = { list ->
                if (list.isNotEmpty()) {
                    scope.launch {
                        val intent = withContext(Dispatchers.IO) {
                            MediaRepository.shareIntent(context, list, prefs.convertHeif)
                        }
                        if (intent != null) {
                            context.startActivity(Intent.createChooser(intent, "Share"))
                        }
                    }
                }
            },
            toast = { msg -> showGlassToast(msg) },
            refresh = { refreshTick++ },
        )
    }

    // Derived albums
    val deviceAlbums = remember(items) {
        items.groupBy { it.bucketId }
            .map { (bucketId, list) ->
                Album(bucketId.toString(), list.first().bucketName, list)
            }
            .sortedByDescending { it.count }
    }
    fun virtualAlbum(id: String): Album = when (id) {
        "all" -> Album("all", "All photos", items, true)
        "camera" -> Album("camera", "Camera", items.filter { it.isCamera }, true)
        "screenshots" -> Album("screenshots", "Screenshots", items.filter { it.isScreenshot }, true)
        "videos" -> Album("videos", "Videos", items.filter { it.isVideo }, true)
        "favorites" -> Album("favorites", "Favorites", items.filter { it.id in prefs.favorites }, true)
        "selfies" -> Album("selfies", "Selfies", items.filter { it.isSelfie }, true)
        "onthisday" -> Album("onthisday", "On this day", onThisDayItems(items), true)
        else -> deviceAlbums.firstOrNull { it.id == id } ?: Album(id, "Album", emptyList())
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        when (val r = route) {
            is Route.Viewer -> {
                val viewerItems = r.itemIds.mapNotNull { id ->
                    items.firstOrNull { it.id == id } ?: trashed.firstOrNull { it.id == id }
                }
                if (viewerItems.isEmpty()) {
                    LaunchedEffect(Unit) { goBack() }
                } else {
                    ViewerScreen(
                        items = viewerItems,
                        startIndex = r.index.coerceIn(0, viewerItems.lastIndex),
                        slideshow = r.slideshow,
                        prefs = prefs,
                        actions = actions,
                        onBack = { goBack() },
                        onEdit = { navigateTo(Route.Editor(it.id)) },
                    )
                }
            }
            is Route.Editor -> {
                val item = items.firstOrNull { it.id == r.itemId }
                if (item == null) {
                    LaunchedEffect(Unit) { goBack() }
                } else {
                    EditorScreen(item, prefs, actions, onBack = { goBack() })
                }
            }
            is Route.Collage -> CollageScreen(items, prefs, actions, onBack = { goBack() })
            is Route.FreeUp -> FreeUpScreen(items, prefs, actions,
                onBack = { goBack() },
                onOpenAlbum = { navigateTo(Route.AlbumDetail(it, "Screenshots")) })
            is Route.Settings -> SettingsScreen(prefs, actions,
                deviceAlbums = deviceAlbums,
                onBack = { goBack() },
                onOpenHidden = { navigateTo(Route.AllAlbums) },
                updateChecking = updateChecking,
                onCheckForUpdates = { checkForUpdatesManually() })
            is Route.Trash -> TrashScreen(trashed, prefs, actions,
                onBack = { goBack() })
            is Route.AllAlbums -> AllAlbumsScreen(deviceAlbums, prefs, actions,
                onBack = { goBack() },
                onOpen = { navigateTo(Route.AlbumDetail(it.id, it.name)) })
            is Route.AlbumDetail -> {
                val album = virtualAlbum(r.albumId)
                AlbumDetailScreen(
                    album = album, prefs = prefs, actions = actions,
                    selectedIds = selectedIds,
                    onSelectionChange = { selectedIds = it },
                    onBack = { selectedIds = emptySet(); goBack() },
                    onOpenViewer = { list, index ->
                        navigateTo(Route.Viewer(list.map { it.id }, index))
                    },
                    onSlideshow = { list ->
                        if (list.isNotEmpty()) navigateTo(Route.Viewer(list.map { it.id }, 0, true))
                    },
                )
            }
            is Route.Tabs -> {
                if (!permissionGranted) {
                    PermissionScreen(
                        onAllow = { requestPermission() },
                        onOpenSettings = {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null),
                                )
                            )
                        },
                    )
                } else {
                    TabsScaffold(
                        tab = tab, onTab = { tab = it; selectedIds = emptySet() },
                        items = items, trashedCount = trashed.size,
                        deviceAlbums = deviceAlbums,
                        virtualAlbum = ::virtualAlbum,
                        prefs = prefs, actions = actions,
                        loading = loading, loadError = loadError, limited = limited,
                        onManageAccess = { requestPermission() },
                        selectedIds = selectedIds,
                        onSelectionChange = { selectedIds = it },
                        navigate = { navigateTo(it) },
                    )
                }
            }
        }
        glassToast?.let { msg ->
            GlassPanel(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp, start = DesignTokens.Space.Lg, end = DesignTokens.Space.Lg),
                shape = RoundedCornerShape(DesignTokens.Radius.Pill),
            ) {
                Text(msg, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = DesignTokens.Space.Md,
                        vertical = DesignTokens.Space.Sm))
            }
        }
        pendingUpdate?.let { info ->
            UpdateCard(
                info = info,
                currentVersion = Updater.currentVersion(context),
                onLater = {
                    prefs.updateRemindAfter(System.currentTimeMillis() + 24L * 60 * 60 * 1000)
                    pendingUpdate = null
                },
                onSkip = {
                    prefs.updateSkipVersion(info.version)
                    pendingUpdate = null
                },
                onClose = { pendingUpdate = null },
            )
        }
    }
}

fun onThisDayItems(items: List<MediaItem>): List<MediaItem> {
    val now = Calendar.getInstance()
    return items.filter { item ->
        if (item.sortTimeMs <= 0) return@filter false
        val c = Calendar.getInstance().apply { timeInMillis = item.sortTimeMs }
        c.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
            c.get(Calendar.DAY_OF_MONTH) == now.get(Calendar.DAY_OF_MONTH) &&
            c.get(Calendar.YEAR) < now.get(Calendar.YEAR)
    }
}

@Composable
private fun PermissionScreen(onAllow: () -> Unit, onOpenSettings: () -> Unit) {
    val colors = LocalLumaColors.current
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(DesignTokens.Space.Xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyState(
            icon = Icons.Filled.PhotoLibrary,
            title = "Your photos, in liquid glass",
            message = "Luma Gallery needs access to your photos and videos to show your library. " +
                "Everything stays on your phone — no account, no upload.",
        )
        GlassButton(null, "Allow access", onAllow, primary = true)
        Spacer(Modifier.height(DesignTokens.Space.Md))
        Text(
            "Open app settings", color = colors.accent,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(DesignTokens.Space.Sm),
        )
        // Tappable settings link
        Box(
            Modifier.fillMaxWidth().height(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlassButton(null, "App settings", onOpenSettings)
        }
    }
}

/**
 * In-content card used by every tab screen in this file (v0.2.1 fix).
 * GlassCard (ui/elements/GlassElements.kt, outside this scope) rendered a
 * sharp opaque WHITE BAND exactly over its content bounds on Bishal's
 * phone — visible on pinned cards, SettingRow cards and "Other albums".
 * Its surface is translucent (CardAlpha 0.66) with shadow(clip = false)
 * inside the layerBackdrop-recorded content layer; that combination
 * composites the content bounds as an opaque white rect on this device.
 * Workaround here: opaque semantic surface, clipped shadow, outline
 * border — clean grouped-card look in light and dark, no band. The real
 * fix belongs in GlassElements.GlassCard (same change) so Settings/Tools
 * cards are fixed too; reported to parent.
 */
@Composable
private fun CleanCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalLumaColors.current
    val shape = RoundedCornerShape(DesignTokens.Radius.Card)
    var m = modifier
        .shadow(2.dp, shape)
        .clip(shape)
        .background(colors.surface, shape)
        .border(1.dp, colors.outline, shape)
    if (onClick != null) m = m.clickable(role = Role.Button, onClick = onClick)
    Box(m) { content() }
}

/** Bottom content padding that always clears the floating nav bar. */
@Composable
private fun bottomNavClearance(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
        DesignTokens.Space.BottomBarClearance

@Composable
private fun TabsScaffold(
    tab: Int,
    onTab: (Int) -> Unit,
    items: List<MediaItem>,
    trashedCount: Int,
    deviceAlbums: List<Album>,
    virtualAlbum: (String) -> Album,
    prefs: Prefs,
    actions: Actions,
    loading: Boolean,
    loadError: String?,
    limited: Boolean,
    onManageAccess: () -> Unit,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit,
    navigate: (Route) -> Unit,
) {
    val colors = LocalLumaColors.current
    val background = colors.background
    val backdrop = rememberLayerBackdrop {
        drawRect(background)
        drawContent()
    }
    val tabs = listOf(
        TabItem("Photos", Icons.Filled.Photo),
        TabItem("Albums", Icons.Filled.PhotoAlbum),
        TabItem("Search", Icons.Filled.Search),
        TabItem("More", Icons.Filled.MoreHoriz),
    )

    Box(Modifier.fillMaxSize()) {
        // Recorded content layer ONLY (glass bars are siblings above it).
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop).background(colors.background)) {
            when {
                loading && items.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = colors.accent)
                            Spacer(Modifier.height(DesignTokens.Space.Md))
                            Text("Loading your library…", color = colors.onSurfaceMuted)
                        }
                    }
                }
                loadError != null && items.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            Icons.Filled.PhotoLibrary, "Could not load photos",
                            loadError, actionLabel = "Try again", onAction = actions.refresh,
                        )
                    }
                }
                else -> when (tab) {
                    0 -> PhotosTab(items, prefs, actions, limited, onManageAccess,
                        selectedIds, onSelectionChange, navigate)
                    1 -> AlbumsTab(deviceAlbums, virtualAlbum, prefs, actions, trashedCount, navigate)
                    2 -> SearchTab(items, prefs, actions, selectedIds, onSelectionChange, navigate)
                    else -> MoreTab(items, virtualAlbum, prefs, actions, trashedCount, navigate)
                }
            }
        }

        // Scroll-edge scrims (v0.5.1 ghost-header fix): every tab with a
        // glass top bar gets the near-opaque strip (was Albums-only, so
        // Photos/More date headers ghosted through the bar), and the
        // floating bottom nav gets one too (album names / grid rows no
        // longer read through the nav). Search has no title bar — its
        // field is content — so it keeps a status-bar-only strip.
        if (tab == 2) {
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            Box(
                Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .height(statusTop)
                    .background(colors.background.copy(alpha = 0.94f)),
            )
        } else {
            TopChromeScrim(Modifier.align(Alignment.TopCenter))
        }
        BottomChromeScrim(Modifier.align(Alignment.BottomCenter))

        // Glass chrome (outside the recorded layer)
        Column(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .statusBarsPadding(),
        ) {
            if (selectedIds.isNotEmpty() && (tab == 0 || tab == 2)) {
                SelectionBar(
                    count = selectedIds.size,
                    onClose = { onSelectionChange(emptySet()) },
                    onShare = { actions.share(items.filter { it.id in selectedIds }) },
                    onFavorite = {
                        prefs.updateFavorites(selectedIds, true)
                        actions.toast("Added to Favorites")
                        onSelectionChange(emptySet())
                    },
                    onDelete = { actions.trash(items.filter { it.id in selectedIds }) },
                    backdrop = backdrop,
                )
            } else if (tab != 2) {
                // Search tab (v0.2.1): ONE search field only — the old
                // "Search" title bar duplicated the field below it, so it
                // is gone. Overflow actions stay on the other tabs; the
                // selection bar above still appears while selecting.
                TabTopBar(tab, backdrop, navigate, onTab)
            }
        }

        Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
            GlassBottomBar(backdrop, tabs, tab, onTab)
        }
    }
}

@Composable
private fun TabTopBar(
    tab: Int,
    backdrop: com.kyant.backdrop.Backdrop,
    navigate: (Route) -> Unit,
    onTab: (Int) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val title = when (tab) {
        0 -> "Photos"; 1 -> "Albums"; 2 -> "Search"; else -> "More"
    }
    GlassTopBar(
        backdrop = backdrop, title = title,
        actions = {
            if (tab == 0) {
                BarIconButton(Icons.Filled.Search, "Search") { onTab(2) }
            }
            Box {
                BarIconButton(Icons.Filled.MoreVert, "More options") { menuOpen = true }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Free up space") },
                        leadingIcon = { Icon(Icons.Filled.Storage, null) },
                        onClick = { menuOpen = false; navigate(Route.FreeUp) },
                    )
                    DropdownMenuItem(
                        text = { Text("Recently deleted") },
                        leadingIcon = { Icon(Icons.Filled.Delete, null) },
                        onClick = { menuOpen = false; navigate(Route.Trash) },
                    )
                    DropdownMenuItem(
                        text = { Text("Collage") },
                        leadingIcon = { Icon(Icons.Filled.GridView, null) },
                        onClick = { menuOpen = false; navigate(Route.Collage) },
                    )
                    DropdownMenuItem(
                        text = { Text("Settings") },
                        leadingIcon = { Icon(Icons.Filled.Settings, null) },
                        onClick = { menuOpen = false; navigate(Route.Settings) },
                    )
                }
            }
        },
    )
}

@Composable
fun SelectionBar(
    count: Int,
    onClose: () -> Unit,
    onShare: () -> Unit,
    onFavorite: () -> Unit,
    onDelete: () -> Unit,
    backdrop: com.kyant.backdrop.Backdrop?,
    onSelectAll: (() -> Unit)? = null,
) {
    GlassTopBar(
        backdrop = backdrop,
        title = "$count selected",
        navigation = { BarIconButton(Icons.Filled.Close, "Close selection", onClick = onClose) },
        actions = {
            if (onSelectAll != null) {
                BarIconButton(Icons.Filled.Check, "Select all", onClick = onSelectAll)
            }
            BarIconButton(Icons.Filled.Share, "Share selected", onClick = onShare)
            BarIconButton(Icons.Filled.FavoriteBorder, "Favorite selected", onClick = onFavorite)
            BarIconButton(Icons.Filled.Delete, "Delete selected", onClick = onDelete)
        },
    )
}

// ---------------- Photos tab ----------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhotosTab(
    items: List<MediaItem>,
    prefs: Prefs,
    actions: Actions,
    limited: Boolean,
    onManageAccess: () -> Unit,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit,
    navigate: (Route) -> Unit,
) {
    val colors = LocalLumaColors.current
    var sortSheet by remember { mutableStateOf(false) }

    val filtered = remember(items, prefs.filterMode, prefs.sortMode) {
        val base = when (prefs.filterMode) {
            "photos" -> items.filter { !it.isVideo }
            "videos" -> items.filter { it.isVideo }
            "screenshots" -> items.filter { it.isScreenshot }
            else -> items
        }
        when (prefs.sortMode) {
            "oldest" -> base.sortedBy { it.sortTimeMs }
            "name" -> base.sortedBy { it.name.lowercase() }
            "size" -> base.sortedByDescending { it.sizeBytes }
            else -> base.sortedByDescending { it.sortTimeMs }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.statusBarsPadding().height(DesignTokens.Space.TopBarClearance))
        if (limited) {
            CleanCard(
                Modifier.fillMaxWidth()
                    .padding(horizontal = DesignTokens.Space.ScreenPadding),
            ) {
                Row(
                    Modifier.padding(DesignTokens.Space.Md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Limited access", style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface)
                        Text("Only selected photos are shown.",
                            style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
                    }
                    GlassButton(null, "Manage", onManageAccess)
                }
            }
            Spacer(Modifier.height(DesignTokens.Space.Sm))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = DesignTokens.Space.ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                BarIconButton(Icons.AutoMirrored.Filled.Sort, "Sort and grid") { sortSheet = true }
            }
            items(listOf(
                "all" to "All", "photos" to "Photos",
                "videos" to "Videos", "screenshots" to "Screenshots",
            )) { (key, label) ->
                FilterChip(label, prefs.filterMode == key, { prefs.updateFilter(key) })
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))

        if (filtered.isEmpty()) {
            EmptyState(
                Icons.Filled.PhotoLibrary, "No photos here",
                "Photos and videos on this phone will appear here.",
            )
        } else {
            TimelineGrid(
                items = filtered, prefs = prefs,
                selectedIds = selectedIds, onSelectionChange = onSelectionChange,
                onOpen = { list, index -> navigate(Route.Viewer(list.map { it.id }, index)) },
                groupByDay = prefs.sortMode == "newest" || prefs.sortMode == "oldest",
            )
        }
    }

    if (sortSheet) {
        ModalBottomSheet(onDismissRequest = { sortSheet = false }) {
            SortSheetContent(prefs) { sortSheet = false }
        }
    }
}

@Composable
fun SortSheetContent(prefs: Prefs, onDone: () -> Unit) {
    val colors = LocalLumaColors.current
    Column(Modifier.padding(DesignTokens.Space.Lg).navigationBarsPadding()) {
        Text("Sort & grid", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
        Spacer(Modifier.height(DesignTokens.Space.Md))
        listOf(
            "newest" to "Newest first", "oldest" to "Oldest first",
            "name" to "Name A–Z", "size" to "Largest first",
        ).forEach { (key, label) ->
            Row(
                Modifier.fillMaxWidth().height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, Modifier.weight(1f), color = colors.onSurface,
                    style = MaterialTheme.typography.bodyLarge)
                if (prefs.sortMode == key) {
                    Icon(Icons.Filled.Check, null, tint = colors.accent)
                } else {
                    Box(Modifier.size(48.dp)) {
                        BarIconButton(Icons.Filled.Add, "Sort by $label") { prefs.updateSort(key) }
                    }
                }
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Md))
        Text("Grid columns: ${prefs.gridColumns}", color = colors.onSurface,
            style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassButton(null, "−", { prefs.updateColumns(prefs.gridColumns - 1) })
            Spacer(Modifier.width(DesignTokens.Space.Sm))
            GlassButton(null, "+", { prefs.updateColumns(prefs.gridColumns + 1) })
            Spacer(Modifier.weight(1f))
            GlassButton(null, "Done", onDone, primary = true)
        }
        Spacer(Modifier.height(DesignTokens.Space.Lg))
    }
}

// ---------------- Grid ----------------

/**
 * Pure pinch-grid math (unit-tested standalone, v0.4.1).
 *
 * Cell size for a FRACTIONAL column count: at columnsFloat = 3.5 the cell
 * is exactly the width a 3.5-column grid would have, and ceil(3.5) = 4
 * columns are laid out, so the 4th column is half-visible at the right
 * edge — the grid always fills the full width, like Samsung/Google
 * Photos. At an integer value the sizes sum to availableSize exactly.
 * Cell size is continuous across integer crossings (no size jump), and
 * LazyVerticalGrid placement guarantees cells never overlap.
 */
internal fun fractionalCellSizes(
    availableSize: Int,
    spacing: Int,
    columnsFloat: Float,
): List<Int> {
    val cf = columnsFloat.coerceIn(2f, 12f)
    val cols = kotlin.math.ceil(cf - 0.0001f).toInt().coerceIn(2, 12)
    if (cf == cols.toFloat()) {
        // Settled integer: distribute the remainder like GridCells.Fixed
        // so sizes + spacing sum to availableSize exactly (no 1px clip).
        val usable = availableSize - spacing * (cols - 1)
        val base = usable / cols
        val rem = usable % cols
        return List(cols) { if (it < rem) base + 1 else base }
    }
    // Overflow is exactly (cols - cf) of a cell: the last column is
    // partially visible by that fraction. Ceil fills the width fully.
    val cell = kotlin.math.ceil((availableSize - spacing * (cols - 1)) / cf)
        .toInt().coerceAtLeast(1)
    return List(cols) { cell }
}

/** GridCells driven by the continuous pinch value; see [fractionalCellSizes]. */
private class FractionalColumns(private val columnsFloat: Float) : GridCells {
    override fun androidx.compose.ui.unit.Density.calculateCrossAxisCellSizes(
        availableSize: Int,
        spacing: Int,
    ): List<Int> = fractionalCellSizes(availableSize, spacing, columnsFloat)

    override fun equals(other: Any?): Boolean =
        other is FractionalColumns && other.columnsFloat == columnsFloat

    override fun hashCode(): Int = columnsFloat.hashCode()
}

/**
 * Timeline grid with pinch zoom (v0.4.1 root-cause rework).
 *
 * Why v0.2.1-v0.4.0 broke on the phone: the pinch preview was a
 * graphicsLayer scale = settledColumns / columnsFloat applied to the
 * WHOLE grid viewport. Pinching in from 3 to 12 columns scaled the
 * entire screen of photos to 0.25x — a tiny cluster in the centre with
 * huge blank margins (Bishal's video); pinching out scaled past 1x and
 * cropped. Scaling the viewport is not zooming the cells.
 *
 * Now there is NO transform at all. The continuous pinch value feeds
 * [FractionalColumns], so the actual cell size grows/shrinks smoothly
 * and the grid always fills the full width (a partial column slides in
 * at the edge mid-pinch, exactly like Samsung Gallery). Headers,
 * grouping and thumbnail decode size stay frozen at [settledColumns]
 * during the gesture (no flicker/regroup/re-decode), stable keys and
 * no animateItem() mean no overlap. The lazy state keeps the first
 * visible item anchored while cell size changes; on release the value
 * animates to the nearest integer, then grouping/prefs update once and
 * scroll re-anchors to the same photo. Single-finger scroll, tap and
 * long-press are untouched: only two-finger moves are consumed.
 * Used by Photos, Search, Album detail and Trash — one component.
 */
@Composable
fun TimelineGrid(
    items: List<MediaItem>,
    prefs: Prefs,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit,
    onOpen: (List<MediaItem>, Int) -> Unit,
    groupByDay: Boolean = true,
    bottomPadding: Dp = DesignTokens.Space.BottomBarClearance,
    // Column preference for THIS grid (v0.5.1): Photos/Search use the
    // Photos count; Album detail/Favorites/Trash pass the separate album
    // count (default 3) so a 12-column Photos pinch never carries over.
    columnsValue: Int = prefs.gridColumns,
    onColumnsChange: (Int) -> Unit = { prefs.updateColumns(it) },
) {
    val colors = LocalLumaColors.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()

    // Settled column count: drives header grouping + thumbnail size.
    // Changes only once per settle, never mid-pinch.
    var settledColumns by remember {
        mutableIntStateOf(columnsValue.coerceIn(2, 12))
    }
    // Continuous pinch value; read in composition so FractionalColumns
    // relayouts visible cells at the new size each move frame.
    var columnsFloat by remember {
        mutableFloatStateOf(columnsValue.coerceIn(2, 12).toFloat())
    }
    var pinching by remember { mutableStateOf(false) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    // Photo to re-anchor to after the one regroup at settle.
    var pendingAnchorId by remember { mutableStateOf<Long?>(null) }
    var pendingAnchorOffset by remember { mutableIntStateOf(0) }

    val grouped = remember(items, groupByDay, settledColumns) {
        when {
            !groupByDay -> listOf("" to items)
            settledColumns >= 8 -> items.groupBy { yearLabel(it.sortTimeMs) }
                .entries.map { it.key to it.value }
            settledColumns >= 6 -> items.groupBy { monthLabel(it.sortTimeMs) }
                .entries.map { it.key to it.value }
            else -> items.groupBy { dayLabel(it.sortTimeMs) }
                .entries.map { it.key to it.value }
        }
    }
    val indexById = remember(items) { items.mapIndexed { i, it -> it.id to i }.toMap() }
    val thumbPx = when {
        settledColumns <= 2 -> 640
        settledColumns <= 4 -> 384
        settledColumns <= 6 -> 256
        else -> 192
    }

    // After regrouping at settle, scroll back to the same photo that was
    // first visible before the regroup (flat index incl. headers).
    LaunchedEffect(grouped) {
        val anchorId = pendingAnchorId ?: return@LaunchedEffect
        pendingAnchorId = null
        var flat = 0
        var target = -1
        for ((label, groupItems) in grouped) {
            if (label.isNotEmpty()) flat++
            val pos = groupItems.indexOfFirst { it.id == anchorId }
            if (pos >= 0) { target = flat + pos; break }
            flat += groupItems.size
        }
        if (target >= 0) {
            runCatching { gridState.scrollToItem(target, pendingAnchorOffset) }
        }
    }

    fun settleTo(target: Int, persist: Boolean) {
        val clamped = target.coerceIn(2, 12)
        settleJob?.cancel()
        settleJob = scope.launch {
            // Capture anchor photo from the CURRENT grouping before the
            // regroup changes flat indices.
            if (clamped != settledColumns) {
                var flat = 0
                val first = gridState.firstVisibleItemIndex
                pendingAnchorOffset = gridState.firstVisibleItemScrollOffset
                outer@ for ((label, groupItems) in grouped) {
                    if (label.isNotEmpty()) {
                        if (flat == first) {
                            pendingAnchorId = groupItems.firstOrNull()?.id
                            break@outer
                        }
                        flat++
                    }
                    if (first < flat + groupItems.size) {
                        pendingAnchorId =
                            groupItems.getOrNull(first - flat)?.id
                        break@outer
                    }
                    flat += groupItems.size
                }
            }
            // Snap-animate the continuous value; cell size follows frame
            // by frame, full width throughout.
            animate(
                initialValue = columnsFloat,
                targetValue = clamped.toFloat(),
                animationSpec = tween(
                    durationMillis = 200,
                    easing = FastOutSlowInEasing,
                ),
            ) { value, _ -> columnsFloat = value }
            columnsFloat = clamped.toFloat()
            settledColumns = clamped
            if (persist) onColumnsChange(clamped)
        }
    }

    // External changes (Settings slider, sort-sheet +/-) animate the same
    // smooth way. Guarded so our own persist at settle is a no-op.
    LaunchedEffect(columnsValue) {
        val target = columnsValue.coerceIn(2, 12)
        if (!pinching && settleJob?.isActive != true && target != settledColumns) {
            settleTo(target, persist = false)
        }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyVerticalGrid(
        columns = FractionalColumns(columnsFloat),
        state = gridState,
        contentPadding = PaddingValues(bottom = bottomPadding + navBottom),
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.GridGap),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.Space.GridGap),
        modifier = Modifier.fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {
                // Two-finger pinch only: single-finger scroll/tap/long-press
                // are never consumed.
                awaitPointerEventScope {
                    var lastDistance = 0f
                    var wasPinching = false
                    var lastHapticColumn = settledColumns
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.size >= 2) {
                            val distance =
                                (pressed[0].position - pressed[1].position).getDistance()
                            if (!wasPinching) {
                                wasPinching = true
                                pinching = true
                                settleJob?.cancel()
                                lastHapticColumn =
                                    columnsFloat.roundToInt().coerceIn(2, 12)
                            } else if (lastDistance > 0f && distance > 0f) {
                                // Pinch out (distance grows) -> fewer, bigger
                                // columns; pinch in -> more, smaller.
                                columnsFloat = (columnsFloat * (lastDistance / distance))
                                    .coerceIn(2f, 12f)
                                val nearest = columnsFloat.roundToInt().coerceIn(2, 12)
                                if (nearest != lastHapticColumn) {
                                    lastHapticColumn = nearest
                                    haptics.performHapticFeedback(
                                        androidx.compose.ui.hapticfeedback
                                            .HapticFeedbackType.TextHandleMove,
                                    )
                                }
                            }
                            lastDistance = distance
                            pressed.forEach { it.consume() }
                        } else if (wasPinching) {
                            wasPinching = false
                            pinching = false
                            lastDistance = 0f
                            settleTo(
                                columnsFloat.roundToInt().coerceIn(2, 12),
                                persist = true,
                            )
                        }
                    }
                }
            },
    ) {
        grouped.forEach { (label, groupItems) ->
            if (label.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "header_$label") {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        modifier = Modifier.padding(
                            start = DesignTokens.Space.ScreenPadding,
                            top = DesignTokens.Space.Md, bottom = DesignTokens.Space.Xs,
                        ),
                    )
                }
            }
            // Stable keys, deliberately NO animateItem(): placement
            // animation across a column-count change overlaps cells.
            // Continuous cell size already provides the motion.
            items(groupItems, key = { it.id }) { item ->
                MediaCell(
                    item = item,
                    thumbPx = thumbPx,
                    selected = item.id in selectedIds,
                    selectionMode = selectedIds.isNotEmpty(),
                    favorite = item.id in prefs.favorites,
                    onClick = {
                        if (selectedIds.isNotEmpty()) {
                            onSelectionChange(
                                if (item.id in selectedIds) selectedIds - item.id
                                else selectedIds + item.id
                            )
                        } else {
                            onOpen(items, indexById[item.id] ?: 0)
                        }
                    },
                    onLongClick = { onSelectionChange(selectedIds + item.id) },
                )
            }
        }
    }
}

private fun yearLabel(ms: Long): String =
    if (ms <= 0) "Unknown date"
    else java.util.Calendar.getInstance().apply { timeInMillis = ms }
        .get(java.util.Calendar.YEAR).toString()

private fun monthLabel(ms: Long): String =
    if (ms <= 0) "Unknown date"
    else SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(java.util.Date(ms))

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaCell(
    item: MediaItem,
    thumbPx: Int = 384,
    modifier: Modifier = Modifier,
    selected: Boolean,
    selectionMode: Boolean,
    favorite: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(DesignTokens.Radius.Thumb))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        MediaThumbnail(item, Modifier.fillMaxSize(), sizePx = thumbPx)
        if (selected) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
        }
        if (item.isVideo) {
            Row(
                Modifier.align(Alignment.BottomStart)
                    .padding(DesignTokens.Space.Xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(16.dp))
                DurationBadge(formatDuration(item.durationMs))
            }
        }
        if (favorite && !selectionMode) {
            Icon(
                Icons.Filled.Favorite, contentDescription = "Favorite",
                tint = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd)
                    .padding(DesignTokens.Space.Xxs).size(18.dp),
            )
        }
        if (selectionMode) {
            SelectionBadge(
                selected,
                Modifier.align(Alignment.TopEnd).padding(DesignTokens.Space.Xs),
            )
        }
    }
}

// ---------------- Albums tab ----------------

@Composable
private fun AlbumsTab(
    deviceAlbums: List<Album>,
    virtualAlbum: (String) -> Album,
    prefs: Prefs,
    actions: Actions,
    trashedCount: Int,
    navigate: (Route) -> Unit,
) {
    val colors = LocalLumaColors.current
    val visibleAlbums = deviceAlbums.filter { it.id !in prefs.hiddenAlbums }
    val pinned = buildList {
        if (prefs.pinnedAll) add(Triple("all", Icons.Filled.PhotoLibrary, virtualAlbum("all")))
        if (prefs.pinnedCamera) add(Triple("camera", Icons.Filled.CameraAlt, virtualAlbum("camera")))
        if (prefs.pinnedScreenshots) add(Triple("screenshots", Icons.Filled.Screenshot, virtualAlbum("screenshots")))
        if (prefs.pinnedVideos) add(Triple("videos", Icons.Filled.VideoLibrary, virtualAlbum("videos")))
        if (prefs.pinnedFavorites) add(Triple("favorites", Icons.Filled.Favorite, virtualAlbum("favorites")))
    }
    val onThisDay = if (prefs.onThisDay) virtualAlbum("onthisday") else null

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() +
                        DesignTokens.Space.TopBarClearance,
            bottom = bottomNavClearance(),
        ),
    ) {
        item { SectionHeader("Pinned", actionLabel = "Customize") { navigate(Route.Settings) } }
        item {
            Column(
                Modifier.padding(horizontal = DesignTokens.Space.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm),
            ) {
                pinned.chunked(2).forEach { rowItems ->
                    Row(
                        Modifier.height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm),
                    ) {
                        rowItems.forEach { (key, icon, album) ->
                            PinnedCard(album, icon, Modifier.weight(1f).fillMaxHeight()) {
                                navigate(Route.AlbumDetail(key, album.name))
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (pinned.isEmpty()) {
                    Text("No pinned folders. Tap Customize to add some.",
                        color = colors.onSurfaceMuted,
                        modifier = Modifier.padding(DesignTokens.Space.Sm))
                }
            }
        }

        if (onThisDay != null && onThisDay.count > 0) {
            item { SectionHeader("On this day") }
            item {
                CleanCard(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = DesignTokens.Space.ScreenPadding),
                    onClick = { navigate(Route.AlbumDetail("onthisday", "On this day")) },
                ) {
                    Row(Modifier.padding(DesignTokens.Space.Md),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (onThisDay.cover != null) {
                            AlbumCoverThumbnail(onThisDay.coverCandidates, Modifier.size(56.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.Sm)), sizePx = 256)
                        } else {
                            Box(
                                Modifier.size(56.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.Sm))
                                    .background(colors.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, null, tint = colors.accent)
                            }
                        }
                        Spacer(Modifier.width(DesignTokens.Space.Sm))
                        Column(Modifier.weight(1f)) {
                            Text("Memories from this date",
                                style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("${onThisDay.count} photos from past years",
                                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("Albums", actionLabel = "See all") { navigate(Route.AllAlbums) }
        }
        item {
            val shown = visibleAlbums.take(9)
            Column(
                Modifier.padding(horizontal = DesignTokens.Space.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.Space.Md),
            ) {
                shown.chunked(3).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm),
                        verticalAlignment = Alignment.Top,
                    ) {
                        rowItems.forEach { album ->
                            AlbumCard(album, Modifier.weight(1f)) {
                                navigate(Route.AlbumDetail(album.id, album.name))
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (visibleAlbums.size > 9) {
                    CleanCard(Modifier.fillMaxWidth(), onClick = { navigate(Route.AllAlbums) }) {
                        Row(Modifier.padding(DesignTokens.Space.Md),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Folder, null, tint = colors.accent)
                            Spacer(Modifier.width(DesignTokens.Space.Sm))
                            Text("Other albums (${visibleAlbums.size - 9} more)",
                                color = colors.onSurface,
                                style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                if (visibleAlbums.isEmpty()) {
                    Text("No albums found on this phone.",
                        color = colors.onSurfaceMuted,
                        modifier = Modifier.padding(DesignTokens.Space.Sm))
                }
            }
        }

        item { SectionHeader("Creativity") }
        item {
            CleanCard(
                Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.ScreenPadding),
            ) {
                SettingRow(Icons.Filled.GridView, "Collage",
                    subtitle = "Combine 2–6 photos into one image",
                    onClick = { navigate(Route.Collage) })
            }
        }

        item { SectionHeader("More") }
        item {
            CleanCard(
                Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.ScreenPadding),
            ) {
                Column {
                    SettingRow(Icons.Filled.Delete, "Recently deleted",
                        subtitle = "$trashedCount items",
                        onClick = { navigate(Route.Trash) })
                    SettingRow(Icons.Filled.Favorite, "Selfies",
                        subtitle = "${virtualAlbum("selfies").count} items",
                        onClick = { navigate(Route.AlbumDetail("selfies", "Selfies")) })
                }
            }
        }
        item {
            Spacer(Modifier.height(DesignTokens.Space.Lg))
            Box(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.ScreenPadding)) {
                GlassButton(null, "Customize", { navigate(Route.Settings) },
                    Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun PinnedCard(album: Album, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LocalLumaColors.current
    // CleanCard (opaque), not GlassCard: no white band. Height is a
    // minimum so a two-line name grows the card instead of clipping.
    CleanCard(modifier.heightIn(min = DesignTokens.Size.PinnedCardHeight), onClick = onClick) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (album.cover != null) {
                AlbumCoverThumbnail(
                    album.coverCandidates,
                    Modifier.size(48.dp).clip(RoundedCornerShape(DesignTokens.Radius.Sm)),
                    sizePx = 256,
                )
            } else {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(DesignTokens.Radius.Sm))
                        .background(colors.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, null, tint = colors.accent)
                }
            }
            Spacer(Modifier.width(DesignTokens.Space.Xs))
            // weight(1f) + smaller name + up to 2 lines: "Screenshots"
            // always shows in full (was truncated to "Screens..." at
            // titleMedium with a 56dp cover and an unweighted column).
            Column(Modifier.weight(1f)) {
                Text(
                    album.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 13.sp, lineHeight = 16.sp,
                    ),
                    color = colors.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = colors.onSurfaceMuted,
                        modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${album.count}",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                        color = colors.onSurfaceMuted, maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlbumCard(album: Album, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LocalLumaColors.current
    // NOTE: no clip on the whole column. The old
    // clip(RoundedCornerShape(AlbumCover)) wrapped cover + name + count,
    // and with no explicit lineHeight the count glyphs were sliced at
    // the top on Bishal's phone ("120" -> "'20"). Only the cover clips
    // now; name reserves a fixed two-line block and the count gets an
    // explicit lineHeight, so counts are fully visible and aligned.
    Column(
        modifier.combinedClickable(onClick = onClick, onLongClick = {}),
    ) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f)
                .clip(RoundedCornerShape(DesignTokens.Radius.AlbumCover))
                .background(colors.surface),
        ) {
            val cover = album.cover
            if (cover != null) {
                // Cover tries the first 12 items until one loads a real
                // photo/frame (v0.5.1); play badge marks video albums.
                AlbumCoverThumbnail(album.coverCandidates, Modifier.fillMaxSize(), sizePx = 384)
                if (cover.isVideo) {
                    Box(
                        Modifier.align(Alignment.BottomStart)
                            .padding(DesignTokens.Space.Xs)
                            .size(26.dp)
                            .clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow, contentDescription = "Video album",
                            tint = Color.White, modifier = Modifier.size(16.dp),
                        )
                    }
                }
            } else {
                // Empty album: clean placeholder, not a blank rectangle.
                Box(
                    Modifier.fillMaxSize()
                        .background(colors.accent.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Folder, contentDescription = null,
                        tint = colors.onSurfaceMuted,
                        modifier = Modifier.fillMaxSize(0.34f),
                    )
                }
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Xs))
        Text(
            album.name,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 18.sp),
            color = colors.onSurface,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.heightIn(min = 36.dp),
        )
        Text(
            "${album.count}",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
            color = colors.onSurfaceMuted,
            maxLines = 1,
            modifier = Modifier.padding(top = 1.dp),
        )
    }
}

// ---------------- Search tab ----------------

@Composable
private fun SearchTab(
    items: List<MediaItem>,
    prefs: Prefs,
    actions: Actions,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit,
    navigate: (Route) -> Unit,
) {
    val colors = LocalLumaColors.current
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("all") }
    // One Back = one step: clear active search before leaving the tab.
    BackHandler(enabled = query.isNotEmpty() || typeFilter != "all") {
        query = ""
        typeFilter = "all"
    }

    val results = remember(items, query, typeFilter) {
        val q = query.trim().lowercase()
        items.filter { item ->
            val typeOk = when (typeFilter) {
                "photos" -> !item.isVideo
                "videos" -> item.isVideo
                "screenshots" -> item.isScreenshot
                else -> true
            }
            if (!typeOk) return@filter false
            if (q.isEmpty()) return@filter true
            val dateText = SimpleDateFormat("d MMMM yyyy MMM", Locale.getDefault())
                .format(java.util.Date(item.sortTimeMs)).lowercase()
            item.name.lowercase().contains(q) ||
                item.bucketName.lowercase().contains(q) ||
                dateText.contains(q) ||
                (q == "video" && item.isVideo) ||
                (q == "photo" && !item.isVideo) ||
                (q == "screenshot" && item.isScreenshot)
        }
    }

    Column(Modifier.fillMaxSize()) {
        // No title bar on this tab: field sits right under the status bar.
        Spacer(Modifier.statusBarsPadding().height(DesignTokens.Space.Sm))
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search name, album, date…") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    BarIconButton(Icons.Filled.Close, "Clear search") { query = "" }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(DesignTokens.Radius.Pill),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = colors.glassSurface.copy(alpha = DesignTokens.Glass.ChipAlpha),
                focusedContainerColor = colors.glassSurface.copy(alpha = DesignTokens.Glass.PanelAlpha),
                unfocusedBorderColor = colors.glassBorder,
                focusedBorderColor = colors.accent,
            ),
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = DesignTokens.Space.ScreenPadding),
        )
        Spacer(Modifier.height(DesignTokens.Space.Sm))
        LazyRow(
            contentPadding = PaddingValues(horizontal = DesignTokens.Space.ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs),
        ) {
            items(listOf(
                "all" to "All", "photos" to "Photos",
                "videos" to "Videos", "screenshots" to "Screenshots",
            )) { (key, label) ->
                FilterChip(label, typeFilter == key, { typeFilter = key })
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
        Text(
            "${results.size} results",
            style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted,
            modifier = Modifier.padding(horizontal = DesignTokens.Space.ScreenPadding),
        )
        Spacer(Modifier.height(DesignTokens.Space.Xs))
        if (results.isEmpty()) {
            EmptyState(Icons.Filled.Search, "No results",
                "Try a file name, album name, or a date like \"24 December\".")
        } else {
            TimelineGrid(
                items = results, prefs = prefs,
                selectedIds = selectedIds, onSelectionChange = onSelectionChange,
                onOpen = { list, index -> navigate(Route.Viewer(list.map { it.id }, index)) },
                groupByDay = false,
            )
        }
    }
}

// ---------------- More tab ----------------

@Composable
private fun MoreTab(
    items: List<MediaItem>,
    virtualAlbum: (String) -> Album,
    prefs: Prefs,
    actions: Actions,
    trashedCount: Int,
    navigate: (Route) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() +
                        DesignTokens.Space.TopBarClearance,
            bottom = bottomNavClearance(),
        ),
    ) {
        item { SectionHeader("Creativity") }
        item {
            CleanCard(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.ScreenPadding)) {
                Column {
                    SettingRow(Icons.Filled.GridView, "Collage",
                        subtitle = "Combine 2–6 photos",
                        onClick = { navigate(Route.Collage) })
                    SettingRow(Icons.Filled.Slideshow, "Slideshow",
                        subtitle = "Play all photos, ${prefs.slideshowSeconds}s each",
                        onClick = {
                            if (items.isNotEmpty()) {
                                navigate(Route.Viewer(items.map { it.id }, 0, true))
                            } else actions.toast("No photos to play")
                        })
                }
            }
        }
        item {
            CollapsibleSection("Library", summary = "Favorites · Screenshots · Videos", initiallyExpanded = true) {
            CleanCard(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.ScreenPadding)) {
                Column {
                    SettingRow(Icons.Filled.Favorite, "Favorites",
                        subtitle = "${virtualAlbum("favorites").count} items",
                        onClick = { navigate(Route.AlbumDetail("favorites", "Favorites")) })
                    SettingRow(Icons.Filled.Screenshot, "Screenshots",
                        subtitle = "${virtualAlbum("screenshots").count} items",
                        onClick = { navigate(Route.AlbumDetail("screenshots", "Screenshots")) })
                    SettingRow(Icons.Filled.VideoLibrary, "Videos",
                        subtitle = "${virtualAlbum("videos").count} items",
                        onClick = { navigate(Route.AlbumDetail("videos", "Videos")) })
                    SettingRow(Icons.Filled.Delete, "Recently deleted",
                        subtitle = "$trashedCount items",
                        onClick = { navigate(Route.Trash) })
                    SettingRow(Icons.Filled.VisibilityOff, "Hidden albums",
                        subtitle = "${prefs.hiddenAlbums.size} hidden",
                        onClick = { navigate(Route.AllAlbums) })
                }
            }
            }
        }
        item { SectionHeader("Tools") }
        item {
            CleanCard(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.ScreenPadding)) {
                Column {
                    SettingRow(Icons.Filled.Storage, "Free up space",
                        subtitle = "Large files, duplicates, screenshots",
                        onClick = { navigate(Route.FreeUp) })
                    SettingRow(Icons.Filled.Tune, "Customize",
                        subtitle = "Glass, accent, grid, pinned folders",
                        onClick = { navigate(Route.Settings) })
                    SettingRow(Icons.Filled.Settings, "Settings",
                        onClick = { navigate(Route.Settings) })
                }
            }
        }
    }
}

// ---------------- Album detail / all albums / trash ----------------

@Composable
fun AlbumDetailScreen(
    album: Album,
    prefs: Prefs,
    actions: Actions,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit,
    onBack: () -> Unit,
    onOpenViewer: (List<MediaItem>, Int) -> Unit,
    onSlideshow: (List<MediaItem>) -> Unit,
) {
    val colors = LocalLumaColors.current
    val background = colors.background
    val backdrop = rememberLayerBackdrop { drawRect(background); drawContent() }
    var menuOpen by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Column(Modifier.fillMaxSize()) {
                Spacer(Modifier.statusBarsPadding().height(DesignTokens.Space.TopBarClearance))
                if (album.items.isEmpty()) {
                    EmptyState(
                        Icons.Filled.PhotoAlbum, "Nothing here yet",
                        "This folder is empty on your phone.",
                    )
                } else {
                    TimelineGrid(
                        items = album.items, prefs = prefs,
                        selectedIds = selectedIds, onSelectionChange = onSelectionChange,
                        onOpen = onOpenViewer,
                        bottomPadding = DesignTokens.Space.BottomBarClearance,
                        columnsValue = prefs.albumGridColumns,
                        onColumnsChange = { prefs.updateAlbumColumns(it) },
                    )
                }
            }
        }
        TopChromeScrim(Modifier.align(Alignment.TopCenter))
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()) {
            if (selectedIds.isNotEmpty()) {
                SelectionBar(
                    count = selectedIds.size,
                    onClose = { onSelectionChange(emptySet()) },
                    onShare = { actions.share(album.items.filter { it.id in selectedIds }) },
                    onFavorite = {
                        prefs.updateFavorites(selectedIds, true)
                        actions.toast("Added to Favorites")
                        onSelectionChange(emptySet())
                    },
                    onDelete = { actions.trash(album.items.filter { it.id in selectedIds }) },
                    backdrop = backdrop,
                    onSelectAll = { onSelectionChange(album.items.map { it.id }.toSet()) },
                )
            } else {
                GlassTopBar(
                    backdrop = backdrop,
                    title = album.name,
                    subtitle = "${album.count} items",
                    navigation = {
                        BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack)
                    },
                    actions = {
                        BarIconButton(Icons.Filled.Slideshow, "Slideshow") {
                            onSlideshow(album.items)
                        }
                        Box {
                            BarIconButton(Icons.Filled.MoreVert, "Album options") { menuOpen = true }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                if (!album.isVirtual) {
                                    val hidden = album.id in prefs.hiddenAlbums
                                    DropdownMenuItem(
                                        text = { Text(if (hidden) "Unhide album" else "Hide album") },
                                        leadingIcon = { Icon(Icons.Filled.VisibilityOff, null) },
                                        onClick = {
                                            menuOpen = false
                                            prefs.updateAlbumHidden(album.id, !hidden)
                                            actions.toast(
                                                if (hidden) "Album is visible again"
                                                else "Album hidden. Find it in Hidden albums."
                                            )
                                            onBack()
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Select all") },
                                    leadingIcon = { Icon(Icons.Filled.Check, null) },
                                    onClick = {
                                        menuOpen = false
                                        onSelectionChange(album.items.map { it.id }.toSet())
                                    },
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun AllAlbumsScreen(
    deviceAlbums: List<Album>,
    prefs: Prefs,
    actions: Actions,
    onBack: () -> Unit,
    onOpen: (Album) -> Unit,
) {
    val colors = LocalLumaColors.current
    val background = colors.background
    val backdrop = rememberLayerBackdrop { drawRect(background); drawContent() }
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() +
                        DesignTokens.Space.TopBarClearance,
                    bottom = bottomNavClearance(),
                    start = DesignTokens.Space.ScreenPadding,
                    end = DesignTokens.Space.ScreenPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm),
            ) {
                if (deviceAlbums.isEmpty()) {
                    item {
                        EmptyState(Icons.Filled.Folder, "No albums",
                            "No photo or video folders were found.")
                    }
                }
                items(deviceAlbums, key = { it.id }) { album ->
                    val hidden = album.id in prefs.hiddenAlbums
                    CleanCard(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.padding(DesignTokens.Space.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (album.cover != null) {
                                AlbumCoverThumbnail(album.coverCandidates, Modifier.size(56.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.Sm)),
                                    sizePx = 256)
                            } else {
                                Box(
                                    Modifier.size(56.dp)
                                        .clip(RoundedCornerShape(DesignTokens.Radius.Sm))
                                        .background(colors.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Folder, null, tint = colors.accent)
                                }
                            }
                            Spacer(Modifier.width(DesignTokens.Space.Sm))
                            Column(Modifier.weight(1f)) {
                                Text(album.name, style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${album.count} items" + if (hidden) " · Hidden" else "",
                                    style = MaterialTheme.typography.bodySmall
                                        .copy(lineHeight = 16.sp),
                                    color = colors.onSurfaceMuted, maxLines = 1,
                                )
                            }
                            GlassButton(null, "Open", { onOpen(album) })
                            Spacer(Modifier.width(DesignTokens.Space.Xs))
                            BarIconButton(
                                Icons.Filled.VisibilityOff,
                                if (hidden) "Unhide album" else "Hide album",
                            ) {
                                prefs.updateAlbumHidden(album.id, !hidden)
                                actions.toast(if (hidden) "Album unhidden" else "Album hidden")
                            }
                        }
                    }
                }
            }
        }
        TopChromeScrim(Modifier.align(Alignment.TopCenter))
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()) {
            GlassTopBar(
                backdrop = backdrop, title = "All albums",
                subtitle = "Hidden albums stay listed here",
                navigation = { BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack) },
            )
        }
    }
}

@Composable
fun TrashScreen(
    trashed: List<MediaItem>,
    prefs: Prefs,
    actions: Actions,
    onBack: () -> Unit,
) {
    val colors = LocalLumaColors.current
    val background = colors.background
    val backdrop = rememberLayerBackdrop { drawRect(background); drawContent() }
    var selected by remember { mutableStateOf<Set<Long>>(emptySet()) }
    BackHandler(enabled = selected.isNotEmpty()) { selected = emptySet() }
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(Modifier.fillMaxSize().layerBackdrop(backdrop)) {
            Column(Modifier.fillMaxSize()) {
                Spacer(Modifier.statusBarsPadding().height(DesignTokens.Space.TopBarClearance))
                Text(
                    "Items in trash are deleted automatically by Android after 30 days.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted,
                    modifier = Modifier.padding(horizontal = DesignTokens.Space.ScreenPadding),
                )
                Spacer(Modifier.height(DesignTokens.Space.Sm))
                if (trashed.isEmpty()) {
                    EmptyState(Icons.Filled.Delete, "Trash is empty",
                        "Deleted photos and videos will appear here so you can restore them.")
                } else {
                    TimelineGrid(
                        items = trashed, prefs = prefs,
                        selectedIds = selected, onSelectionChange = { selected = it },
                        onOpen = { _, _ -> actions.toast("Select items to restore or delete") },
                        groupByDay = false, bottomPadding = DesignTokens.Space.BottomBarClearance,
                        columnsValue = prefs.albumGridColumns,
                        onColumnsChange = { prefs.updateAlbumColumns(it) },
                    )
                }
            }
        }
        TopChromeScrim(Modifier.align(Alignment.TopCenter))
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().statusBarsPadding()) {
            if (selected.isNotEmpty()) {
                GlassTopBar(
                    backdrop = backdrop, title = "${selected.size} selected",
                    navigation = {
                        BarIconButton(Icons.Filled.Close, "Close selection") { selected = emptySet() }
                    },
                    actions = {
                        BarIconButton(Icons.Filled.RestartAlt, "Restore selected") {
                            actions.restore(trashed.filter { it.id in selected })
                        }
                        BarIconButton(Icons.Filled.Delete, "Delete forever") {
                            actions.deletePermanently(trashed.filter { it.id in selected })
                        }
                    },
                )
            } else {
                GlassTopBar(
                    backdrop = backdrop, title = "Recently deleted",
                    subtitle = "${trashed.size} items",
                    navigation = { BarIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack) },
                    actions = {
                        if (trashed.isNotEmpty()) {
                            BarIconButton(Icons.Filled.Check, "Select all") {
                                selected = trashed.map { it.id }.toSet()
                            }
                        }
                    },
                )
            }
        }
    }
}
