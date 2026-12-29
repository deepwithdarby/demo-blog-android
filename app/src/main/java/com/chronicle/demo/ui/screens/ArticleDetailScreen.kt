package com.chronicle.demo.ui.screens

import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.FramedNewspaperImage
import com.chronicle.demo.ui.components.RichArticleContent
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArticleDetailScreen(
    post: BlogPost,
    relatedPosts: List<BlogPost>,
    isBookmarked: Boolean,
    fontSize: ReaderFontSize,
    vintagePhotos: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onRelatedClick: (BlogPost) -> Unit
) {
    val context = LocalContext.current
    VintagePaperBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                        text = post.labels.firstOrNull()?.uppercase(Locale.US) ?: "DISPATCH",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        letterSpacing = 2.sp,
                        color = NewspaperColors.InkDark
                    )
                    Row {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isBookmarked) NewspaperColors.Accent else NewspaperColors.InkDark
                            )
                        }
                        IconButton(onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, post.title)
                                putExtra(Intent.EXTRA_TEXT, "${post.title}\n\n${post.permalink}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Dispatch"))
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share",
                                tint = NewspaperColors.InkDark
                            )
                        }
                    }
                }
                DoubleRuleDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text(
                    text = post.title.uppercase(Locale.US),
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 29.sp,
                    lineHeight = 34.sp,
                    letterSpacing = 0.5.sp,
                    color = NewspaperColors.InkDark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "By ${post.author}  ·  ${post.publishedDisplay}  ·  ${post.readTimeMinutes} min read",
                    fontFamily = EbGaramondFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.5.sp,
                    color = NewspaperColors.InkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(18.dp))

                RichArticleContent(
                    htmlContent = post.htmlContent,
                    fontSize = fontSize,
                    vintagePhotos = vintagePhotos
                )

                // Tags placed at the bottom of the post (per user feedback)
                if (post.labels.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(22.dp))
                    HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "TAGS",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = NewspaperColors.InkMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        post.labels.forEach { label ->
                            Text(
                                text = label.uppercase(Locale.US),
                                fontFamily = OswaldFamily,
                                fontSize = 11.sp,
                                letterSpacing = 1.4.sp,
                                color = NewspaperColors.Accent,
                                modifier = Modifier
                                    .border(0.9.dp, NewspaperColors.Accent.copy(alpha = 0.7f), RectangleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (relatedPosts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(28.dp))
                    DoubleRuleDivider()
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "RELATED DISPATCHES",
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.8.sp,
                        color = NewspaperColors.InkDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    relatedPosts.forEachIndexed { idx, rel ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onRelatedClick(rel) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!rel.thumbnailUrl.isNullOrBlank()) {
                                FramedNewspaperImage(
                                    url = rel.thumbnailUrl,
                                    contentDescription = rel.title,
                                    vintageFilter = vintagePhotos,
                                    modifier = Modifier.width(86.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rel.title.uppercase(Locale.US),
                                    fontFamily = OswaldFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    color = NewspaperColors.InkDark
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${rel.author} · ${rel.publishedDisplay}",
                                    fontFamily = EbGaramondFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.sp,
                                    color = NewspaperColors.InkMuted
                                )
                            }
                        }
                        if (idx < relatedPosts.lastIndex) {
                            HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.6.dp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
