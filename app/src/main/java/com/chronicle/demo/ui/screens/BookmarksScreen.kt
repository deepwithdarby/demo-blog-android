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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import java.util.Locale

@Composable
fun BookmarksScreen(
    posts: List<BlogPost>,
    onBack: (() -> Unit)? = null,
    onPostClick: (BlogPost) -> Unit,
    onRemoveBookmark: (String) -> Unit
) {
    VintagePaperBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            if (onBack != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = NewspaperColors.InkDark
                        )
                    }
                    Text(
                        text = "SAVED DISPATCHES",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        color = NewspaperColors.InkDark
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
                DoubleRuleDivider(modifier = Modifier.padding(horizontal = 16.dp))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "SAVED CLIPPINGS",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 2.sp,
                        color = NewspaperColors.InkDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    DoubleRuleDivider()
                }
            }

            if (posts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Your reading clipping folder is empty.",
                        fontFamily = EbGaramondFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        color = NewspaperColors.InkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap the bookmark icon on any article to keep it here for offline reading.",
                        fontFamily = EbGaramondFamily,
                        fontSize = 15.sp,
                        color = NewspaperColors.InkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(posts, key = { _, p -> p.id }) { idx, post ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPostClick(post) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = post.title.uppercase(Locale.US),
                                    fontFamily = OswaldFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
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
                            IconButton(onClick = { onRemoveBookmark(post.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkRemove,
                                    contentDescription = "Remove bookmark",
                                    tint = NewspaperColors.Accent
                                )
                            }
                        }
                        if (idx < posts.lastIndex) {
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
