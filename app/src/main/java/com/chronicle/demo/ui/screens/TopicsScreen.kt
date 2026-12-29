package com.chronicle.demo.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.model.CategoryCardItem
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.FramedNewspaperImage
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import java.util.Locale

@Composable
fun TopicsScreen(
    uiState: BlogUiState,
    bookmarkedIds: Set<String>,
    vintagePhotos: Boolean,
    isGridView: Boolean,
    onToggleGridView: (Boolean) -> Unit,
    onPostClick: (BlogPost) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    var selectedTopic by remember { mutableStateOf<String?>(null) }

    VintagePaperBackground {
        if (selectedTopic == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TOPICS & SECTIONS",
                                fontFamily = OswaldFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                letterSpacing = 2.sp,
                                color = NewspaperColors.InkDark
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Browse dispatches by editorial label.",
                                fontFamily = EbGaramondFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.5.sp,
                                color = NewspaperColors.InkMuted
                            )
                        }

                        // Grid / List Toggle
                        Row(
                            modifier = Modifier.border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(if (isGridView) NewspaperColors.InkDark else NewspaperColors.PaperAlt)
                                    .clickable { onToggleGridView(true) }
                                    .padding(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GridView,
                                    contentDescription = "Grid view",
                                    tint = if (isGridView) NewspaperColors.PaperBg else NewspaperColors.InkDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(if (!isGridView) NewspaperColors.InkDark else NewspaperColors.PaperAlt)
                                    .clickable { onToggleGridView(false) }
                                    .padding(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ViewList,
                                    contentDescription = "List view",
                                    tint = if (!isGridView) NewspaperColors.PaperBg else NewspaperColors.InkDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    DoubleRuleDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (uiState.categories.isEmpty()) {
                    item {
                        Text(
                            text = "No topics found yet.",
                            fontFamily = EbGaramondFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 16.sp,
                            color = NewspaperColors.InkMuted,
                            modifier = Modifier.padding(vertical = 32.dp)
                        )
                    }
                } else if (isGridView) {
                    val rows = uiState.categories.chunked(2)
                    itemsIndexed(rows) { _, pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { cat ->
                                TopicGridCard(
                                    cat = cat,
                                    vintagePhotos = vintagePhotos,
                                    modifier = Modifier.weight(1f),
                                    onClick = { selectedTopic = cat.name }
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    itemsIndexed(uiState.categories, key = { _, c -> c.name }) { idx, cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTopic = cat.name }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!cat.thumbnailUrl.isNullOrBlank()) {
                                FramedNewspaperImage(
                                    url = cat.thumbnailUrl,
                                    contentDescription = cat.name,
                                    vintageFilter = vintagePhotos,
                                    modifier = Modifier.width(68.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(width = 68.dp, height = 56.dp)
                                        .background(NewspaperColors.PaperAlt)
                                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat.name.take(2).uppercase(Locale.US),
                                        fontFamily = OswaldFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = NewspaperColors.InkMuted
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name.uppercase(Locale.US),
                                    fontFamily = OswaldFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    letterSpacing = 0.8.sp,
                                    color = NewspaperColors.InkDark
                                )
                                Text(
                                    text = "${cat.count} ${if (cat.count == 1) "dispatch" else "dispatches"}",
                                    fontFamily = EbGaramondFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.5.sp,
                                    color = NewspaperColors.InkMuted
                                )
                            }
                            Text(
                                text = cat.count.toString(),
                                fontFamily = OswaldFamily,
                                fontSize = 13.sp,
                                color = NewspaperColors.InkDark,
                                modifier = Modifier
                                    .background(NewspaperColors.PaperAlt)
                                    .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = NewspaperColors.InkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (idx < uiState.categories.lastIndex) {
                            HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.7.dp)
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        } else {
            val topicPosts = uiState.posts.filter { p ->
                p.labels.any { it.equals(selectedTopic, ignoreCase = true) }
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { selectedTopic = null }
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to topics",
                                tint = NewspaperColors.Accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ALL TOPICS",
                                fontFamily = OswaldFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                letterSpacing = 1.4.sp,
                                color = NewspaperColors.Accent
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = selectedTopic!!.uppercase(Locale.US),
                            fontFamily = OswaldFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            letterSpacing = 0.8.sp,
                            color = NewspaperColors.InkDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        DoubleRuleDivider()
                    }
                }

                itemsIndexed(topicPosts, key = { _, p -> p.id }) { idx, post ->
                    if (isGridView) {
                        ArticleListCard(
                            post = post,
                            isBookmarked = post.id in bookmarkedIds,
                            vintagePhotos = vintagePhotos,
                            onClick = { onPostClick(post) },
                            onToggleBookmark = { onToggleBookmark(post.id) }
                        )
                    } else {
                        ArticleCompactRow(
                            post = post,
                            isBookmarked = post.id in bookmarkedIds,
                            vintagePhotos = vintagePhotos,
                            onClick = { onPostClick(post) },
                            onToggleBookmark = { onToggleBookmark(post.id) }
                        )
                    }
                    if (idx < topicPosts.lastIndex) {
                        HorizontalDivider(
                            color = NewspaperColors.RuleLight,
                            thickness = 0.7.dp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicGridCard(
    cat: CategoryCardItem,
    vintagePhotos: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(NewspaperColors.PaperAlt)
            .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!cat.thumbnailUrl.isNullOrBlank()) {
            FramedNewspaperImage(
                url = cat.thumbnailUrl,
                contentDescription = cat.name,
                vintageFilter = vintagePhotos,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(NewspaperColors.PaperBg)
                    .border(0.8.dp, NewspaperColors.RuleLight, RectangleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cat.name.take(2).uppercase(Locale.US),
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = NewspaperColors.InkMuted
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = cat.name.uppercase(Locale.US),
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.5.sp,
            letterSpacing = 0.8.sp,
            color = NewspaperColors.InkDark,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${cat.count} ${if (cat.count == 1) "dispatch" else "dispatches"}",
            fontFamily = EbGaramondFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            color = NewspaperColors.InkMuted,
            textAlign = TextAlign.Center
        )
    }
}
