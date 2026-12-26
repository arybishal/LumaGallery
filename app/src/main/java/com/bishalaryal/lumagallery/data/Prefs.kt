package com.bishalaryal.lumagallery.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** All persisted user customization + favorites + hidden albums. */
class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("luma_gallery", Context.MODE_PRIVATE)

    var themeMode by mutableStateOf(sp.getString("theme", "system") ?: "system")
        private set
    var accentIndex by mutableIntStateOf(sp.getInt("accent", 0))
        private set
    var glassEnabled by mutableStateOf(sp.getBoolean("glass", true))
        private set
    var glassIntensity by mutableFloatStateOf(sp.getFloat("glass_intensity", 1f))
        private set
    var gridColumns by mutableIntStateOf(sp.getInt("columns", 3))
        private set
    // Album/Favorites detail grid has its OWN column count (v0.5.1):
    // pinching Photos to 12 must not make a 2-item Favorites microscopic.
    var albumGridColumns by mutableIntStateOf(sp.getInt("album_columns", 3))
        private set
    var sortMode by mutableStateOf(sp.getString("sort", "newest") ?: "newest")
        private set
    var filterMode by mutableStateOf(sp.getString("filter", "all") ?: "all")
        private set
    var convertHeif by mutableStateOf(sp.getBoolean("heif", true))
        private set
    var onThisDay by mutableStateOf(sp.getBoolean("on_this_day", true))
        private set
    var slideshowSeconds by mutableIntStateOf(sp.getInt("slideshow_sec", 3))
        private set

    // Pinned customization: which pinned cards show
    var pinnedAll by mutableStateOf(sp.getBoolean("pin_all", true)); private set
    var pinnedCamera by mutableStateOf(sp.getBoolean("pin_camera", true)); private set
    var pinnedScreenshots by mutableStateOf(sp.getBoolean("pin_screenshots", true)); private set
    var pinnedVideos by mutableStateOf(sp.getBoolean("pin_videos", true)); private set
    var pinnedFavorites by mutableStateOf(sp.getBoolean("pin_favorites", true)); private set

    // In-app updater (GitHub Releases, v0.1.2)
    var updateCheckOnOpen by mutableStateOf(sp.getBoolean("update_check_on_open", true))
        private set
    var updateSkippedVersion by mutableStateOf(sp.getString("update_skipped", "") ?: "")
        private set
    var updateRemindAfter by mutableLongStateOf(sp.getLong("update_remind_after", 0L))
        private set
    var updateLastCheckedAt by mutableLongStateOf(sp.getLong("update_last_checked", 0L))
        private set
    var updateLastResult by mutableStateOf(sp.getString("update_last_result", "") ?: "")
        private set

    var favorites by mutableStateOf(
        sp.getStringSet("favorites", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet()
            ?: emptySet()
    )
        private set
    var filterFavorites by mutableStateOf(
        sp.getStringSet("filter_favorites", emptySet())?.toSet() ?: emptySet()
    )
        private set
    var hiddenAlbums by mutableStateOf(
        sp.getStringSet("hidden_albums", emptySet())?.toSet() ?: emptySet()
    )
        private set

    private fun put(block: SharedPreferences.Editor.() -> Unit) {
        sp.edit().apply(block).apply()
    }

    fun updateTheme(v: String) { themeMode = v; put { putString("theme", v) } }
    fun updateAccent(v: Int) { accentIndex = v; put { putInt("accent", v) } }
    fun updateGlass(v: Boolean) { glassEnabled = v; put { putBoolean("glass", v) } }
    fun updateGlassIntensity(v: Float) { glassIntensity = v; put { putFloat("glass_intensity", v) } }
    fun updateColumns(v: Int) { gridColumns = v.coerceIn(2, 12); put { putInt("columns", gridColumns) } }
    fun updateAlbumColumns(v: Int) { albumGridColumns = v.coerceIn(2, 12); put { putInt("album_columns", albumGridColumns) } }
    fun updateSort(v: String) { sortMode = v; put { putString("sort", v) } }
    fun updateFilter(v: String) { filterMode = v; put { putString("filter", v) } }
    fun updateConvertHeif(v: Boolean) { convertHeif = v; put { putBoolean("heif", v) } }
    fun updateOnThisDay(v: Boolean) { onThisDay = v; put { putBoolean("on_this_day", v) } }
    fun updateSlideshowSeconds(v: Int) { slideshowSeconds = v; put { putInt("slideshow_sec", v) } }

    fun updateCheckOnOpen(v: Boolean) { updateCheckOnOpen = v; put { putBoolean("update_check_on_open", v) } }
    fun updateSkipVersion(v: String) { updateSkippedVersion = v; put { putString("update_skipped", v) } }
    fun updateRemindAfter(ts: Long) { updateRemindAfter = ts; put { putLong("update_remind_after", ts) } }
    fun updateRecordCheck(result: String) {
        updateLastCheckedAt = System.currentTimeMillis()
        updateLastResult = result
        put {
            putLong("update_last_checked", updateLastCheckedAt)
            putString("update_last_result", result)
        }
    }

    fun updatePinned(key: String, v: Boolean) {
        when (key) {
            "all" -> pinnedAll = v
            "camera" -> pinnedCamera = v
            "screenshots" -> pinnedScreenshots = v
            "videos" -> pinnedVideos = v
            "favorites" -> pinnedFavorites = v
        }
        put { putBoolean("pin_$key", v) }
    }

    fun toggleFavorite(id: Long) {
        favorites = if (id in favorites) favorites - id else favorites + id
        put { putStringSet("favorites", favorites.map { it.toString() }.toSet()) }
    }

    fun updateFavorites(ids: Collection<Long>, favorite: Boolean) {
        favorites = if (favorite) favorites + ids else favorites - ids.toSet()
        put { putStringSet("favorites", favorites.map { it.toString() }.toSet()) }
    }

    fun toggleFilterFavorite(name: String) {
        filterFavorites = if (name in filterFavorites) filterFavorites - name
            else filterFavorites + name
        put { putStringSet("filter_favorites", filterFavorites) }
    }

    fun updateAlbumHidden(albumId: String, hidden: Boolean) {
        hiddenAlbums = if (hidden) hiddenAlbums + albumId else hiddenAlbums - albumId
        put { putStringSet("hidden_albums", hiddenAlbums) }
    }
}
