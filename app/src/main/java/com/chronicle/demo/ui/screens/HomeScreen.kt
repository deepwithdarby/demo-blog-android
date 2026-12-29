package com.chronicle.demo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.FramedNewspaperImage
import com.chronicle.demo.ui.components.NewspaperFooter
import com.chronicle.demo.ui.components.NewspaperMasthead
import com.chronicle.demo.ui.components.NewspaperNavBar
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: BlogUiState,
    bookmarkedIds: Set<String>,
    vintagePhotos: Boolean,
    onMenuClick: () -> Unit,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onPostClick: (BlogPost) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRefresh: () -> Unit
) {
    VintagePaperBackground {
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "masthead") {
                    NewspaperMasthead(
                        blogTitle = uiState.blogTitle,
                        onTitleClick = {
                            onCategorySelected(null)
                            if (uiState.isSearchOpen) onSearchToggle()
                        }
                    )
                }

                item(key = "navbar") {
                    NewspaperNavBar(
                        onMenuClick = onMenuClick,
                        onSearchClick = onSearchToggle
                    )
                }

                item(key = "search") {
                    AnimatedVisibility(visible = uiState.isSearchOpen) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = {
                                    Text(
                                        text = "Search dispatches, topics, or author…",
                                        fontFamily = EbGaramondFamily,
                                        fontStyle = FontStyle.Italic,
                                        color = NewspaperColors.InkMuted
                                    )
                                },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = EbGaramondFamily,
                                    fontSize = 17.sp,
                                    color = NewspaperColors.InkDark
                                ),
                                trailingIcon = {
                                    IconButton(onClick = {
                                        if (uiState.searchQuery.isNotEmpty()) onSearchQueryChange("")
                                        else onSearchToggle()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Clear search",
                                            tint = NewspaperColors.InkDark
                                        )
                                    }
                                },
                                shape = RectangleShape,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NewspaperColors.RuleColor,
                                    unfocusedBorderColor = NewspaperColors.RuleLight,
                                    focusedContainerColor = NewspaperColors.PaperAlt,
                                    unfocusedContainerColor = NewspaperColors.PaperAlt,
                                    cursorColor = NewspaperColors.Accent
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    item(key = "error") {
                        Text(
                            text = uiState.errorMessage,
                            fontFamily = EbGaramondFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp,
                            color = NewspaperColors.Accent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .border(1.dp, NewspaperColors.Accent.copy(alpha = 0.5f), RectangleShape)
                                .background(NewspaperColors.PaperAlt)
                                .padding(10.dp)
                        )
                    }
                }

                if (uiState.isLoadingInitial) {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = NewspaperColors.InkDark,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "FETCHING LATEST EDITION…",
                                    fontFamily = OswaldFamily,
                                    fontSize = 12.sp,
                                    letterSpacing = 2.sp,
                                    color = NewspaperColors.InkMuted
                                )
                            }
                        }
                    }
                } else {
                    // Featured Carousel (FP label posts) — shown when browsing front page
                    if (uiState.selectedCategory == null && uiState.searchQuery.isBlank() && uiState.featuredPosts.isNotEmpty()) {
                        item(key = "featured_carousel") {
                            FeaturedCarousel(
                                posts = uiState.featuredPosts,
                                vintagePhotos = vintagePhotos,
                                onPostClick = onPostClick
                            )
                        }
                    }

                    // Category filter bar
                    if (uiState.categories.isNotEmpty()) {
                        item(key = "categories") {
                            CategoryFilterBar(
                                selectedCategory = uiState.selectedCategory,
                                categories = uiState.categories.map { it.name },
                                onSelect = onCategorySelected
                            )
                        }
                    }

                    // Section header
                    item(key = "section_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            val sectionTitle = when {
                                uiState.searchQuery.isNotBlank() -> "SEARCH RESULTS (${uiState.filteredPosts.size})"
                                uiState.selectedCategory != null -> "SECTION: ${uiState.selectedCategory.uppercase(Locale.US)}"
                                else -> "LATEST DISPATCHES"
                            }
                            Text(
                                text = sectionTitle,
                                fontFamily = OswaldFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 1.8.sp,
                                color = NewspaperColors.InkDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            DoubleRuleDivider()
                        }
                    }

                    if (uiState.filteredPosts.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = "No articles match your current filter.",
                                fontFamily = EbGaramondFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 17.sp,
                                color = NewspaperColors.InkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp, horizontal = 24.dp)
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = uiState.filteredPosts,
                            key = { _, post -> post.id }
                        ) { index, post ->
                            ArticleListCard(
                                post = post,
                                isBookmarked = post.id in bookmarkedIds,
                                vintagePhotos = vintagePhotos,
                                onClick = { onPostClick(post) },
                                onToggleBookmark = { onToggleBookmark(post.id) }
                            )
                            if (index < uiState.filteredPosts.lastIndex) {
                                HorizontalDivider(
                                    color = NewspaperColors.RuleLight,
                                    thickness = 0.8.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "footer") {
                    NewspaperFooter(
                        blogTitle = uiState.blogTitle,
                        lastSyncedLabel = uiState.lastSyncedLabel,
                        onSyncClick = onRefresh
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedCarousel(
    posts: List<BlogPost>,
    vintagePhotos: Boolean,
    onPostClick: (BlogPost) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { posts.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val post = posts[page]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPostClick(post) }
                        .padding(horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = post.title.uppercase(Locale.US),
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        lineHeight = 31.sp,
                        letterSpacing = 0.8.sp,
                        color = NewspaperColors.InkDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = post.snippet,
                        fontFamily = EbGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.5.sp,
                        lineHeight = 21.sp,
                        color = NewspaperColors.InkDark,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (!post.thumbnailUrl.isNullOrBlank()) {
                        FramedNewspaperImage(
                            url = post.thumbnailUrl,
                            contentDescription = post.title,
                            vintageFilter = vintagePhotos,
                            height = 240.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${post.author} · ${post.publishedDisplay} · ${post.readTimeMinutes} MIN READ",
                        fontFamily = EbGaramondFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.5.sp,
                        color = NewspaperColors.InkMuted
                    )
                }
            }

            if (posts.size > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp, top = 60.dp)
                        .size(30.dp)
                        .background(NewspaperColors.PaperBg.copy(alpha = 0.88f))
                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        .clickable {
                            scope.launch {
                                val prev = if (pagerState.currentPage == 0) posts.lastIndex else pagerState.currentPage - 1
                                pagerState.animateScrollToPage(prev)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronLeft,
                        contentDescription = "Previous",
                        tint = NewspaperColors.InkDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp, top = 60.dp)
                        .size(30.dp)
                        .background(NewspaperColors.PaperBg.copy(alpha = 0.88f))
                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        .clickable {
                            scope.launch {
                                val next = (pagerState.currentPage + 1) % posts.size
                                pagerState.animateScrollToPage(next)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Next",
                        tint = NewspaperColors.InkDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (posts.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(posts.size) { i ->
                    val active = pagerState.currentPage == i
                    Box(
                        modifier = Modifier
                            .size(if (active) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) NewspaperColors.InkDark else NewspaperColors.RuleLight)
                            .clickable { scope.launch { pagerState.animateScrollToPage(i) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterBar(
    selectedCategory: String?,
    categories: List<String>,
    onSelect: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CategoryChip(
            label = "ALL",
            selected = selectedCategory == null,
            onClick = { onSelect(null) }
        )
        categories.forEach { cat ->
            CategoryChip(
                label = cat.uppercase(Locale.US),
                selected = selectedCategory.equals(cat, ignoreCase = true),
                onClick = { onSelect(cat) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = label,
        fontFamily = OswaldFamily,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        fontSize = 11.5.sp,
        letterSpacing = 1.4.sp,
        color = if (selected) NewspaperColors.PaperBg else NewspaperColors.InkDark,
        modifier = Modifier
            .background(if (selected) NewspaperColors.InkDark else NewspaperColors.PaperAlt)
            .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
private fun ArticleListCard(
    post: BlogPost,
    isBookmarked: Boolean,
    vintagePhotos: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = post.labels.firstOrNull()?.uppercase(Locale.US) ?: "DISPATCH",
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                color = NewspaperColors.Accent
            )
            Text(
                text = post.publishedDisplay,
                fontFamily = EbGaramondFamily,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                color = NewspaperColors.InkMuted
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = post.title.uppercase(Locale.US),
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            lineHeight = 25.sp,
            letterSpacing = 0.4.sp,
            color = NewspaperColors.InkDark
        )

        if (!post.thumbnailUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            FramedNewspaperImage(
                url = post.thumbnailUrl,
                contentDescription = post.title,
                vintageFilter = vintagePhotos,
                height = 175.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = post.snippet,
            fontFamily = EbGaramondFamily,
            fontSize = 16.5.sp,
            lineHeight = 23.sp,
            color = NewspaperColors.Ink,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "READ DISPATCH",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    letterSpacing = 1.4.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = NewspaperColors.InkDark,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${post.readTimeMinutes} min read",
                    fontFamily = EbGaramondFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp,
                    color = NewspaperColors.InkMuted
                )
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark",
                    tint = if (isBookmarked) NewspaperColors.Accent else NewspaperColors.InkMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
