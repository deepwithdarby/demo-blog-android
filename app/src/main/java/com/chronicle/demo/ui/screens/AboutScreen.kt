package com.chronicle.demo.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.BlogPost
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

private const val CONTACT_EMAIL = "satyaprakashmohanty756156@gmail.com"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
    uiState: BlogUiState,
    fontSize: ReaderFontSize,
    vintagePhotos: Boolean,
    onPostClick: (BlogPost) -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val meta = uiState.siteMetadata

    var expandedArchiveMonth by remember { mutableStateOf<String?>(null) }

    // Contact form state
    var contactName by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }
    var contactMessage by remember { mutableStateOf("") }
    var contactFeedback by remember { mutableStateOf<String?>(null) }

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

            // Dynamic Blogger static pages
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

            // Editorial Note box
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

            // Author & Publisher Card with real Author Photo!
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
                            modifier = Modifier.width(84.dp)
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
                                modifier = Modifier.clickable {
                                    runCatching { uriHandler.openUri(meta.authorProfileUrl) }
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Clickable Monthly Archives — expands to show posts from that month!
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
                    val expanded = expandedArchiveMonth == arch.monthYear
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedArchiveMonth = if (expanded) null else arch.monthYear
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = if (expanded) "Collapse" else "Expand",
                                    tint = NewspaperColors.Accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = arch.monthYear,
                                    fontFamily = EbGaramondFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.5.sp,
                                    color = NewspaperColors.InkDark
                                )
                            }
                            Text(
                                text = arch.count.toString(),
                                fontFamily = OswaldFamily,
                                fontSize = 12.sp,
                                color = NewspaperColors.InkDark,
                                modifier = Modifier
                                    .border(0.8.dp, NewspaperColors.RuleLight, RectangleShape)
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, bottom = 8.dp)
                                    .background(NewspaperColors.PaperAlt)
                                    .border(0.8.dp, NewspaperColors.RuleLight, RectangleShape)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                arch.posts.forEachIndexed { pIdx, post ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPostClick(post) }
                                            .padding(vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = post.title,
                                            fontFamily = OswaldFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.5.sp,
                                            color = NewspaperColors.InkDark
                                        )
                                        Text(
                                            text = "${post.publishedDisplay} · ${post.readTimeMinutes} min read",
                                            fontFamily = EbGaramondFamily,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 12.5.sp,
                                            color = NewspaperColors.InkMuted
                                        )
                                    }
                                    if (pIdx < arch.posts.lastIndex) {
                                        HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.5.dp)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.5.dp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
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
                Spacer(modifier = Modifier.height(26.dp))
            }

            // Contact Form (emails satyaprakashmohanty756156@gmail.com)
            Text(
                text = "CONTACT THE EDITOR",
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 2.sp,
                color = NewspaperColors.InkDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Have feedback, a question, or a story tip? Send a note directly to $CONTACT_EMAIL.",
                fontFamily = EbGaramondFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 14.5.sp,
                color = NewspaperColors.InkMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NewspaperColors.RuleColor,
                unfocusedBorderColor = NewspaperColors.RuleLight,
                focusedContainerColor = NewspaperColors.PaperAlt,
                unfocusedContainerColor = NewspaperColors.PaperAlt,
                cursorColor = NewspaperColors.Accent,
                focusedTextColor = NewspaperColors.InkDark,
                unfocusedTextColor = NewspaperColors.InkDark
            )

            OutlinedTextField(
                value = contactName,
                onValueChange = { contactName = it; contactFeedback = null },
                label = { Text("Your Name", fontFamily = EbGaramondFamily, color = NewspaperColors.InkMuted) },
                singleLine = true,
                textStyle = TextStyle(fontFamily = EbGaramondFamily, fontSize = 16.sp),
                shape = RectangleShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = contactEmail,
                onValueChange = { contactEmail = it; contactFeedback = null },
                label = { Text("Your Email", fontFamily = EbGaramondFamily, color = NewspaperColors.InkMuted) },
                singleLine = true,
                textStyle = TextStyle(fontFamily = EbGaramondFamily, fontSize = 16.sp),
                shape = RectangleShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = contactMessage,
                onValueChange = { contactMessage = it; contactFeedback = null },
                label = { Text("Message", fontFamily = EbGaramondFamily, color = NewspaperColors.InkMuted) },
                minLines = 3,
                maxLines = 6,
                textStyle = TextStyle(fontFamily = EbGaramondFamily, fontSize = 16.sp),
                shape = RectangleShape,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            if (contactFeedback != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = contactFeedback!!,
                    fontFamily = EbGaramondFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    color = NewspaperColors.Accent
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "SEND MESSAGE",
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 1.6.sp,
                color = NewspaperColors.PaperBg,
                modifier = Modifier
                    .background(NewspaperColors.Accent)
                    .clickable {
                        if (contactName.isBlank() || contactMessage.isBlank()) {
                            contactFeedback = "Please enter your name and message first."
                        } else {
                            val subject = "Message from ${contactName.trim()} (${uiState.blogTitle} App)"
                            val body = buildString {
                                appendLine("Name: ${contactName.trim()}")
                                if (contactEmail.isNotBlank()) appendLine("Email: ${contactEmail.trim()}")
                                appendLine()
                                append(contactMessage.trim())
                            }
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$CONTACT_EMAIL")
                                putExtra(Intent.EXTRA_SUBJECT, subject)
                                putExtra(Intent.EXTRA_TEXT, body)
                            }
                            val started = runCatching {
                                context.startActivity(Intent.createChooser(intent, "Send Message"))
                            }.isSuccess
                            contactFeedback = if (started) {
                                "Opening your email app…"
                            } else {
                                "No email app found. You can write to $CONTACT_EMAIL."
                            }
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))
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
