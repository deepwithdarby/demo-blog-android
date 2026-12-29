package com.chronicle.demo.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.FramedNewspaperImage
import com.chronicle.demo.ui.components.RichArticleContent
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import com.chronicle.demo.ui.theme.PlayfairDisplayFamily
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    uiState: BlogUiState,
    fontSize: ReaderFontSize,
    vintagePhotos: Boolean,
    onRefresh: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val meta = uiState.siteMetadata

    VintagePaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            // Welcome widget from Blogger left sidebar
            if (meta.welcomeBody.isNotBlank()) {
                Text(
                    text = meta.welcomeTitle.ifBlank { "WELCOME" }.uppercase(Locale.US),
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                DropCapSnippet(text = meta.welcomeBody)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Dynamic Blogger static pages (e.g., About, Privacy Policy, Contact)
            uiState.pages.forEach { page ->
                Text(
                    text = page.title.uppercase(Locale.US),
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                RichArticleContent(
                    htmlContent = page.htmlContent,
                    fontSize = fontSize,
                    vintagePhotos = vintagePhotos
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Editorial Note widget from Blogger right sidebar
            if (meta.editorialNoteBody.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NewspaperColors.PaperAlt)
                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        .padding(14.dp)
                ) {
                    Text(
                        text = meta.editorialNoteTitle.uppercase(Locale.US),
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        letterSpacing = 1.8.sp,
                        color = NewspaperColors.Accent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = meta.editorialNoteBody,
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = 15.5.sp,
                        lineHeight = 22.sp,
                        color = NewspaperColors.InkDark
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Author Card (with real Blogger Profile photo & name!)
            if (meta.authorName.isNotBlank() || !meta.authorPhotoUrl.isNullOrBlank()) {
                Text(
                    text = "AUTHOR & PUBLISHER",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NewspaperColors.PaperAlt)
                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!meta.authorPhotoUrl.isNullOrBlank()) {
                        FramedNewspaperImage(
                            url = meta.authorPhotoUrl,
                            contentDescription = meta.authorName,
                            vintageFilter = vintagePhotos,
                            height = 72.dp,
                            modifier = Modifier.width(72.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = meta.authorName.ifBlank { "Editorial Desk" },
                            fontFamily = OswaldFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = NewspaperColors.InkDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.posts.size} published dispatches",
                            fontFamily = EbGaramondFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.5.sp,
                            color = NewspaperColors.InkMuted
                        )
                        if (!meta.authorProfileUrl.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "VIEW BLOGGER PROFILE",
                                fontFamily = OswaldFamily,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                color = NewspaperColors.Accent,
                                modifier = Modifier
                                    .clickable {
                                        runCatching { uriHandler.openUri(meta.authorProfileUrl) }
                                    }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Monthly Archives widget
            if (uiState.archives.isNotEmpty()) {
                Text(
                    text = "ARCHIVES",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))
                uiState.archives.forEach { arch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = arch.monthYear,
                            fontFamily = EbGaramondFamily,
                            fontSize = 16.5.sp,
                            color = NewspaperColors.InkDark
                        )
                        Text(
                            text = arch.count.toString(),
                            fontFamily = OswaldFamily,
                            fontSize = 12.sp,
                            color = NewspaperColors.InkMuted,
                            modifier = Modifier
                                .border(0.8.dp, NewspaperColors.RuleLight, RectangleShape)
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Follow & Connect social links
            if (meta.socialLinks.isNotEmpty()) {
                Text(
                    text = "FOLLOW & CONNECT",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    meta.socialLinks.forEach { social ->
                        Text(
                            text = social.name.uppercase(Locale.US),
                            fontFamily = OswaldFamily,
                            fontSize = 11.5.sp,
                            letterSpacing = 1.2.sp,
                            color = NewspaperColors.InkDark,
                            modifier = Modifier
                                .background(NewspaperColors.PaperAlt)
                                .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                                .clickable { runCatching { uriHandler.openUri(social.url) } }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            DoubleRuleDivider()
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${uiState.lastSyncedLabel} · Updates automatically whenever you publish or edit posts, pages, or layout widgets on Blogger.",
                fontFamily = EbGaramondFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 14.5.sp,
                color = NewspaperColors.InkMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SYNC LATEST EDITION",
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                letterSpacing = 1.4.sp,
                color = NewspaperColors.PaperBg,
                modifier = Modifier
                    .background(NewspaperColors.InkDark)
                    .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                    .clickable(onClick = onRefresh)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            )
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
