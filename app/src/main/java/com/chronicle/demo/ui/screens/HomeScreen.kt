package com.chronicle.demo.ui.screens

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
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
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import com.chronicle.demo.ui.theme.PlayfairDisplayFamily
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: BlogUiState,
    bookmarkedIds: Set<String>,
    vintagePhotos: Boolean,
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
                        kicker = uiState.siteMetadata.kicker,
                        onTitleClick = onRefresh
                    )
                }

                item(key = "masthead_rule") {
                    DoubleRuleDivider(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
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
                    if (uiState.featuredPosts.isNotEmpty()) {
                        item(key = "featured_carousel") {
                            FeaturedCarousel(
                                posts = uiState.featuredPosts,
                                vintagePhotos = vintagePhotos,
                                onPostClick = onPostClick
                            )
                        }
                    }

                    item(key = "section_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = "LATEST DISPATCHES",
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

                    itemsIndexed(
                        items = uiState.posts,
                        key = { _, post -> post.id }
                    ) { index, post ->
                        ArticleListCard(
                            post = post,
                            isBookmarked = post.id in bookmarkedIds,
                            vintagePhotos = vintagePhotos,
                            onClick = { onPostClick(post) },
                            onToggleBookmark = { onToggleBookmark(post.id) }
                        )
                        if (index < uiState.posts.lastIndex) {
                            HorizontalDivider(
                                color = NewspaperColors.RuleLight,
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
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
            .padding(top = 18.dp, bottom = 6.dp),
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
                        .padding(horizontal = 16.dp)
                ) {
                    if (!post.thumbnailUrl.isNullOrBlank()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            FramedNewspaperImage(
                                url = post.thumbnailUrl,
                                contentDescription = post.title,
                                vintageFilter = vintagePhotos,
                                height = 225.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 6.dp)
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .background(NewspaperColors.PaperAlt)
                                    .border(1.2.dp, NewspaperColors.RuleColor, RectangleShape)
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "FEATURED",
                                    fontFamily = OswaldFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.6.sp,
                                    color = NewspaperColors.InkDark
                                )
                                Text(
                                    text = "POST ${page + 1}/${posts.size}",
                                    fontFamily = OswaldFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    letterSpacing = 1.4.sp,
                                    color = NewspaperColors.Accent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    } else {
                        Text(
                            text = "FEATURED POST ${page + 1}/${posts.size}",
                            fontFamily = OswaldFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            color = NewspaperColors.Accent,
                            modifier = Modifier
                                .background(NewspaperColors.PaperAlt)
                                .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Text(
                        text = "BY ${post.author.uppercase(Locale.US)}  ·  ${post.publishedDisplay}  ·  ${post.readTimeMinutes} MIN READ",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        color = NewspaperColors.InkMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = post.title.uppercase(Locale.US),
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        letterSpacing = 0.5.sp,
                        color = NewspaperColors.InkDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = post.snippet,
                        fontFamily = EbGaramondFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 17.sp,
                        lineHeight = 23.sp,
                        color = NewspaperColors.Ink,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (posts.size > 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 112.dp)
                        .size(30.dp)
                        .background(NewspaperColors.PaperBg.copy(alpha = 0.9f))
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
                        .align(Alignment.TopEnd)
                        .padding(end = 10.dp, top = 112.dp)
                        .size(30.dp)
                        .background(NewspaperColors.PaperBg.copy(alpha = 0.9f))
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
            Spacer(modifier = Modifier.height(12.dp))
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
fun DropCapSnippet(
    text: String,
    modifier: Modifier = Modifier
) {
    val clean = text.trim()
    if (clean.isNotEmpty() && clean[0].isLetter()) {
        Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                text = clean[0].uppercaseChar().toString(),
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 42.sp,
                lineHeight = 36.sp,
                color = NewspaperColors.InkDark,
                modifier = Modifier.padding(end = 6.dp, top = 1.dp)
            )
            Text(
                text = clean.substring(1),
                fontFamily = EbGaramondFamily,
                fontSize = 16.5.sp,
                lineHeight = 22.5.sp,
                color = NewspaperColors.Ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Text(
            text = clean,
            fontFamily = EbGaramondFamily,
            fontSize = 16.5.sp,
            lineHeight = 22.5.sp,
            color = NewspaperColors.Ink,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
    }
}

@Composable
fun ArticleListCard(
    post: BlogPost,
    isBookmarked: Boolean,
    vintagePhotos: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val context = LocalContext.current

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

        Spacer(modifier = Modifier.height(4.dp))

        // Author byline — matches website's "By Satyaprakash mohanty · Date"
        Text(
            text = "BY ${post.author.uppercase(Locale.US)}  ·  ${post.readTimeMinutes} MIN READ",
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            letterSpacing = 1.1.sp,
            color = NewspaperColors.InkMuted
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

        // Drop-cap first letter matching website's .post-snippet::first-letter
        DropCapSnippet(text = post.snippet)

        Spacer(modifier = Modifier.height(12.dp))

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
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Classic bordered Share button matching .newspaper-share-toggle
                Row(
                    modifier = Modifier
                        .background(NewspaperColors.PaperAlt)
                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        .clickable {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, post.title)
                                putExtra(Intent.EXTRA_TEXT, "${post.title}\n\n${post.permalink}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Dispatch"))
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = NewspaperColors.InkDark,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SHARE",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        color = NewspaperColors.InkDark
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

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
}
