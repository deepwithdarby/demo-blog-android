package com.chronicle.demo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chronicle.demo.data.BloggerFeedRepository
import com.chronicle.demo.data.PreferencesStore
import com.chronicle.demo.model.ArchiveGroup
import com.chronicle.demo.model.BlogPage
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.model.CategoryCardItem
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.model.SiteMetadata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BlogUiState(
    val blogTitle: String = "Demo",
    val blogSubtitle: String = "",
    val posts: List<BlogPost> = emptyList(),
    val pages: List<BlogPage> = emptyList(),
    val siteMetadata: SiteMetadata = SiteMetadata(),
    val isLoadingInitial: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val syncedAtMillis: Long = 0L
) {
    val featuredPosts: List<BlogPost>
        get() {
            val fp = posts.filter { it.isFeatured }
            return if (fp.isNotEmpty()) fp else posts.take(2)
        }

    // Resolves custom category thumbnail from Blogger Layout LinkList3,
    // falling back to the latest post's image in that category (exact website behavior!)
    val categories: List<CategoryCardItem>
        get() {
            val counts = linkedMapOf<String, Int>()
            val latestThumbs = linkedMapOf<String, String>()
            posts.forEach { post ->
                post.labels.forEach { label ->
                    counts[label] = (counts[label] ?: 0) + 1
                    if (latestThumbs[label] == null && !post.thumbnailUrl.isNullOrBlank()) {
                        latestThumbs[label] = post.thumbnailUrl
                    }
                }
            }
            return counts.entries
                .sortedByDescending { it.value }
                .map { (name, count) ->
                    val customUrl = siteMetadata.customCategoryThumbs[name.trim().lowercase(Locale.US)]
                    CategoryCardItem(
                        name = name,
                        count = count,
                        thumbnailUrl = customUrl ?: latestThumbs[name]
                    )
                }
        }

    val archives: List<ArchiveGroup>
        get() {
            val counts = linkedMapOf<String, Int>()
            posts.forEach { post ->
                if (post.monthYearDisplay.isNotBlank()) {
                    counts[post.monthYearDisplay] = (counts[post.monthYearDisplay] ?: 0) + 1
                }
            }
            return counts.entries.map { ArchiveGroup(it.key, it.value) }
        }

    val lastSyncedLabel: String
        get() {
            if (syncedAtMillis <= 0L) return "Waiting for first live sync…"
            val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.US)
            return "Last synced: ${fmt.format(Date(syncedAtMillis))}"
        }
}

class BlogViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BloggerFeedRepository(application)
    private val prefs = PreferencesStore(application)

    private val _uiState = MutableStateFlow(BlogUiState())
    val uiState: StateFlow<BlogUiState> = _uiState.asStateFlow()

    val bookmarkedIds: StateFlow<Set<String>> = prefs.bookmarkedIds
    val vintagePhotos: StateFlow<Boolean> = prefs.vintagePhotos
    val fontSize: StateFlow<ReaderFontSize> = prefs.fontSize

    init {
        val cached = repository.loadCachedSnapshot()
        if (cached != null) {
            _uiState.update {
                it.copy(
                    blogTitle = cached.blogTitle,
                    blogSubtitle = cached.blogSubtitle,
                    posts = cached.posts,
                    pages = cached.pages,
                    siteMetadata = cached.siteMetadata,
                    syncedAtMillis = cached.syncedAtMillis,
                    isLoadingInitial = false
                )
            }
        }
        refresh(isUserInitiated = false)
    }

    fun refreshIfStale() {
        val ageMs = System.currentTimeMillis() - _uiState.value.syncedAtMillis
        if (ageMs > 2 * 60 * 1000L && !_uiState.value.isRefreshing) {
            refresh(isUserInitiated = false)
        }
    }

    fun refresh(isUserInitiated: Boolean = true) {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    errorMessage = if (isUserInitiated) null else it.errorMessage
                )
            }
            val result = repository.fetchFreshSnapshot()
            result.onSuccess { snapshot ->
                snapshot.posts.firstOrNull()?.let { prefs.setLastKnownPostId(it.id) }
                _uiState.update {
                    it.copy(
                        blogTitle = snapshot.blogTitle,
                        blogSubtitle = snapshot.blogSubtitle,
                        posts = snapshot.posts,
                        pages = snapshot.pages,
                        siteMetadata = snapshot.siteMetadata,
                        syncedAtMillis = snapshot.syncedAtMillis,
                        isLoadingInitial = false,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingInitial = false,
                        isRefreshing = false,
                        errorMessage = if (it.posts.isEmpty()) {
                            "Unable to reach Blogger right now. Check your connection and try again."
                        } else {
                            "Showing saved edition (offline: ${err.message ?: "sync failed"})"
                        }
                    )
                }
            }
        }
    }

    fun toggleBookmark(postId: String) = prefs.toggleBookmark(postId)
    fun setVintagePhotos(enabled: Boolean) = prefs.setVintagePhotos(enabled)
    fun setFontSize(size: ReaderFontSize) = prefs.setFontSize(size)

    fun findPostById(id: String): BlogPost? = _uiState.value.posts.firstOrNull { it.id == id }
    fun findPageById(id: String): BlogPage? = _uiState.value.pages.firstOrNull { it.id == id }
}
