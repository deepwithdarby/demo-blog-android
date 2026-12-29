package com.chronicle.demo.data

import android.content.Context
import android.content.SharedPreferences
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.model.SortOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("demo_blog_prefs", Context.MODE_PRIVATE)

    private val _bookmarkedIds = MutableStateFlow(
        prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet()
    )
    val bookmarkedIds: StateFlow<Set<String>> = _bookmarkedIds.asStateFlow()

    private val _vintagePhotos = MutableStateFlow(prefs.getBoolean(KEY_VINTAGE_PHOTOS, true))
    val vintagePhotos: StateFlow<Boolean> = _vintagePhotos.asStateFlow()

    private val _darkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, false))
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    private val _isGridView = MutableStateFlow(prefs.getBoolean(KEY_IS_GRID_VIEW, true))
    val isGridView: StateFlow<Boolean> = _isGridView.asStateFlow()

    private val _sortOrder = MutableStateFlow(
        runCatching {
            SortOrder.valueOf(prefs.getString(KEY_SORT_ORDER, SortOrder.NEWEST.name) ?: SortOrder.NEWEST.name)
        }.getOrDefault(SortOrder.NEWEST)
    )
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _fontSize = MutableStateFlow(
        runCatching {
            ReaderFontSize.valueOf(prefs.getString(KEY_FONT_SIZE, ReaderFontSize.MEDIUM.name) ?: ReaderFontSize.MEDIUM.name)
        }.getOrDefault(ReaderFontSize.MEDIUM)
    )
    val fontSize: StateFlow<ReaderFontSize> = _fontSize.asStateFlow()

    fun toggleBookmark(postId: String) {
        val updated = _bookmarkedIds.value.toMutableSet()
        if (!updated.add(postId)) updated.remove(postId)
        prefs.edit().putStringSet(KEY_BOOKMARKS, updated).apply()
        _bookmarkedIds.value = updated.toSet()
    }

    fun setVintagePhotos(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VINTAGE_PHOTOS, enabled).apply()
        _vintagePhotos.value = enabled
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _darkMode.value = enabled
    }

    fun setGridView(isGrid: Boolean) {
        prefs.edit().putBoolean(KEY_IS_GRID_VIEW, isGrid).apply()
        _isGridView.value = isGrid
    }

    fun setSortOrder(order: SortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, order.name).apply()
        _sortOrder.value = order
    }

    fun setFontSize(size: ReaderFontSize) {
        prefs.edit().putString(KEY_FONT_SIZE, size.name).apply()
        _fontSize.value = size
    }

    fun getLastKnownPostId(): String? = prefs.getString(KEY_LAST_POST_ID, null)

    fun setLastKnownPostId(id: String) {
        prefs.edit().putString(KEY_LAST_POST_ID, id).apply()
    }

    companion object {
        private const val KEY_BOOKMARKS = "bookmarked_ids"
        private const val KEY_VINTAGE_PHOTOS = "vintage_photos"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_IS_GRID_VIEW = "is_grid_view"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_FONT_SIZE = "reader_font_size"
        private const val KEY_LAST_POST_ID = "last_known_post_id"
    }
}
