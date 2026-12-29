package com.chronicle.demo.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import java.util.Locale

@Composable
fun SearchScreen(
    uiState: BlogUiState,
    bookmarkedIds: Set<String>,
    onPostClick: (BlogPost) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val trimmed = query.trim().lowercase(Locale.US)
    val results = remember(uiState.posts, trimmed) {
        if (trimmed.isEmpty()) uiState.posts
        else uiState.posts.filter { p ->
            p.title.lowercase(Locale.US).contains(trimmed) ||
                p.snippet.lowercase(Locale.US).contains(trimmed) ||
                p.author.lowercase(Locale.US).contains(trimmed) ||
                p.labels.any { it.lowercase(Locale.US).contains(trimmed) }
        }
    }

    VintagePaperBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "SEARCH ARCHIVE",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "Search headlines, topics, or author…",
                            fontFamily = EbGaramondFamily,
                            fontStyle = FontStyle.Italic,
                            color = NewspaperColors.InkMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = NewspaperColors.InkMuted
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear",
                                    tint = NewspaperColors.InkDark
                                )
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = EbGaramondFamily,
                        fontSize = 17.sp,
                        color = NewspaperColors.InkDark
                    ),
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
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (trimmed.isEmpty()) "ALL DISPATCHES (${results.size})"
                    else "MATCHING RESULTS (${results.size})",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.5.sp,
                    letterSpacing = 1.6.sp,
                    color = NewspaperColors.InkMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                DoubleRuleDivider()
            }

            if (results.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No dispatches matched \"$query\".",
                        fontFamily = EbGaramondFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 17.sp,
                        color = NewspaperColors.InkMuted
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(results, key = { _, p -> p.id }) { idx, post ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPostClick(post) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = post.labels.firstOrNull()?.uppercase(Locale.US) ?: "DISPATCH",
                                    fontFamily = OswaldFamily,
                                    fontSize = 10.5.sp,
                                    letterSpacing = 1.6.sp,
                                    color = NewspaperColors.Accent
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = post.title.uppercase(Locale.US),
                                    fontFamily = OswaldFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    lineHeight = 22.sp,
                                    color = NewspaperColors.InkDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = post.snippet,
                                    fontFamily = EbGaramondFamily,
                                    fontSize = 15.sp,
                                    color = NewspaperColors.Ink,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "By ${post.author} · ${post.publishedDisplay} · ${post.readTimeMinutes} min read",
                                    fontFamily = EbGaramondFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 12.5.sp,
                                    color = NewspaperColors.InkMuted
                                )
                            }
                            IconButton(
                                onClick = { onToggleBookmark(post.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (post.id in bookmarkedIds) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (post.id in bookmarkedIds) NewspaperColors.Accent else NewspaperColors.InkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (idx < results.lastIndex) {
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
}
