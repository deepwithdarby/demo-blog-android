package com.chronicle.demo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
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
                    Text(
                        text = "TOPICS & SECTIONS",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 2.sp,
                        color = NewspaperColors.InkDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Browse dispatches organized by editorial label.",
                        fontFamily = EbGaramondFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.sp,
                        color = NewspaperColors.InkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    DoubleRuleDivider()
                    Spacer(modifier = Modifier.height(8.dp))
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
                } else {
                    itemsIndexed(uiState.categories, key = { _, c -> c.name }) { idx, cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTopic = cat.name }
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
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
                                    fontSize = 14.sp,
                                    color = NewspaperColors.InkMuted
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = NewspaperColors.InkMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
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
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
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
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPostClick(post) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${post.publishedDisplay} · ${post.readTimeMinutes} MIN READ",
                                fontFamily = OswaldFamily,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                color = NewspaperColors.InkMuted
                            )
                            IconButton(
                                onClick = { onToggleBookmark(post.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (post.id in bookmarkedIds) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (post.id in bookmarkedIds) NewspaperColors.Accent else NewspaperColors.InkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = post.title.uppercase(Locale.US),
                            fontFamily = OswaldFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            color = NewspaperColors.InkDark
                        )
                        if (!post.thumbnailUrl.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            FramedNewspaperImage(
                                url = post.thumbnailUrl,
                                contentDescription = post.title,
                                vintageFilter = vintagePhotos,
                                height = 155.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = post.snippet,
                            fontFamily = EbGaramondFamily,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = NewspaperColors.Ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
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
