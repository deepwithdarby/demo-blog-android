package com.chronicle.demo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.gestures.rememberTransformableState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.chronicle.demo.data.RichContentParser
import com.chronicle.demo.model.ContentBlock
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import com.chronicle.demo.ui.theme.PlayfairDisplayFamily
import com.chronicle.demo.ui.theme.vintageNewspaperPhotoFilter
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

@Composable
fun RichArticleContent(
    htmlContent: String,
    fontSize: ReaderFontSize,
    vintagePhotos: Boolean,
    modifier: Modifier = Modifier
) {
    val blocks = remember(htmlContent) { RichContentParser.parseToBlocks(htmlContent) }
    var zoomedImageUrl by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is ContentBlock.Heading -> {
                    Text(
                        text = block.text.uppercase(),
                        fontFamily = OswaldFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = when (block.level) {
                            1 -> 24.sp
                            2 -> 21.sp
                            else -> 18.sp
                        },
                        lineHeight = when (block.level) {
                            1 -> 29.sp
                            2 -> 26.sp
                            else -> 23.sp
                        },
                        letterSpacing = 0.7.sp,
                        color = NewspaperColors.InkDark,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                is ContentBlock.Paragraph -> {
                    val annotated = remember(block.html) { htmlToAnnotatedString(block.html) }
                    if (block.isFirstBodyParagraph && annotated.text.isNotEmpty() && annotated.text[0].isLetter()) {
                        DropCapParagraph(
                            annotated = annotated,
                            fontSize = fontSize
                        )
                    } else {
                        LinkedEditorialText(
                            annotated = annotated,
                            style = TextStyle(
                                fontFamily = EbGaramondFamily,
                                fontSize = fontSize.bodySp.sp,
                                lineHeight = fontSize.lineHeightSp.sp,
                                color = NewspaperColors.Ink
                            )
                        )
                    }
                }

                is ContentBlock.BlockQuote -> {
                    val annotated = remember(block.html) { htmlToAnnotatedString(block.html) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NewspaperColors.PaperAlt.copy(alpha = 0.65f))
                            .padding(vertical = 10.dp, horizontal = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(48.dp)
                                .background(NewspaperColors.Accent)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LinkedEditorialText(
                            annotated = annotated,
                            style = TextStyle(
                                fontFamily = PlayfairDisplayFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = (fontSize.bodySp - 0.5f).sp,
                                lineHeight = (fontSize.lineHeightSp - 1f).sp,
                                color = NewspaperColors.InkDark
                            )
                        )
                    }
                }

                is ContentBlock.BulletList -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        block.items.forEachIndexed { idx, itemHtml ->
                            val annotated = remember(itemHtml) { htmlToAnnotatedString(itemHtml) }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = if (block.ordered) "${idx + 1}." else "•",
                                    fontFamily = EbGaramondFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = fontSize.bodySp.sp,
                                    color = NewspaperColors.Accent,
                                    modifier = Modifier.width(22.dp)
                                )
                                LinkedEditorialText(
                                    annotated = annotated,
                                    style = TextStyle(
                                        fontFamily = EbGaramondFamily,
                                        fontSize = fontSize.bodySp.sp,
                                        lineHeight = fontSize.lineHeightSp.sp,
                                        color = NewspaperColors.Ink
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                is ContentBlock.ImageBlock -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FramedNewspaperImage(
                            url = block.url,
                            contentDescription = block.caption,
                            vintageFilter = vintagePhotos,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { zoomedImageUrl = block.url }
                        )
                        if (!block.caption.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = block.caption,
                                fontFamily = EbGaramondFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp,
                                color = NewspaperColors.InkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is ContentBlock.CodeBlock -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NewspaperColors.RuleLight, RectangleShape)
                            .background(NewspaperColors.PaperAlt)
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = block.code,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = NewspaperColors.InkDark
                        )
                    }
                }

                ContentBlock.Divider -> {
                    DoubleRuleDivider(
                        color = NewspaperColors.RuleLight,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }

    zoomedImageUrl?.let { imgUrl ->
        ZoomableImageDialog(
            imageUrl = imgUrl,
            initialVintage = vintagePhotos,
            onDismiss = { zoomedImageUrl = null }
        )
    }
}

@Composable
private fun DropCapParagraph(
    annotated: AnnotatedString,
    fontSize: ReaderFontSize
) {
    val firstChar = annotated.text.first().toString()
    val rest = annotated.subSequence(1, annotated.length)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = firstChar,
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (fontSize.bodySp * 2.55f).sp,
            lineHeight = (fontSize.bodySp * 2.25f).sp,
            color = NewspaperColors.InkDark,
            modifier = Modifier.padding(end = 6.dp, top = 0.dp)
        )
        LinkedEditorialText(
            annotated = rest,
            style = TextStyle(
                fontFamily = EbGaramondFamily,
                fontSize = fontSize.bodySp.sp,
                lineHeight = fontSize.lineHeightSp.sp,
                color = NewspaperColors.Ink
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Suppress("DEPRECATION")
@Composable
private fun LinkedEditorialText(
    annotated: AnnotatedString,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    ClickableText(
        text = annotated,
        style = style,
        modifier = modifier,
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "URL", start = offset, end = offset)
                .firstOrNull()
                ?.let { runCatching { uriHandler.openUri(it.item) } }
        }
    )
}

@Composable
private fun ZoomableImageDialog(
    imageUrl: String,
    initialVintage: Boolean,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showVintage by remember { mutableStateOf(initialVintage) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (scale * zoomChange).coerceIn(1f, 4f)
        scale = nextScale
        offset = if (nextScale > 1f) offset + panChange else Offset.Zero
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xEE161310))
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Full screen image",
                colorFilter = if (showVintage) vintageNewspaperPhotoFilter() else null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
                    .padding(12.dp)
                    .transformable(state = transformState)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showVintage) "VIEW ORIGINAL COLOR" else "VIEW VINTAGE PRINT",
                    fontFamily = OswaldFamily,
                    fontSize = 11.5.sp,
                    letterSpacing = 1.4.sp,
                    color = NewspaperColors.PaperBg,
                    modifier = Modifier
                        .border(1.dp, NewspaperColors.PaperBg.copy(alpha = 0.7f), RectangleShape)
                        .clickable { showVintage = !showVintage }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                        tint = NewspaperColors.PaperBg
                    )
                }
            }
        }
    }
}

private fun htmlToAnnotatedString(html: String): AnnotatedString {
    val doc = Jsoup.parseBodyFragment(html)
    return buildAnnotatedString {
        fun walk(node: Node) {
            when (node) {
                is TextNode -> {
                    append(node.wholeText.replace("\u00A0", " "))
                }
                is Element -> {
                    when (node.tagName().lowercase()) {
                        "br" -> append("\n")
                        "strong", "b" -> {
                            pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = NewspaperColors.InkDark))
                            node.childNodes().forEach(::walk)
                            pop()
                        }
                        "em", "i" -> {
                            pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                            node.childNodes().forEach(::walk)
                            pop()
                        }
                        "u" -> {
                            pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                            node.childNodes().forEach(::walk)
                            pop()
                        }
                        "s", "strike", "del" -> {
                            pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                            node.childNodes().forEach(::walk)
                            pop()
                        }
                        "code" -> {
                            pushStyle(
                                SpanStyle(
                                    fontFamily = FontFamily.Monospace,
                                    background = NewspaperColors.PaperAlt,
                                    fontSize = 14.sp
                                )
                            )
                            node.childNodes().forEach(::walk)
                            pop()
                        }
                        "a" -> {
                            val href = node.attr("href").trim()
                            if (href.startsWith("http://") || href.startsWith("https://")) {
                                pushStringAnnotation(tag = "URL", annotation = href)
                                pushStyle(
                                    SpanStyle(
                                        color = NewspaperColors.Accent,
                                        textDecoration = TextDecoration.Underline
                                    )
                                )
                                node.childNodes().forEach(::walk)
                                pop()
                                pop()
                            } else {
                                node.childNodes().forEach(::walk)
                            }
                        }
                        else -> node.childNodes().forEach(::walk)
                    }
                }
            }
        }
        doc.body().childNodes().forEach(::walk)
    }
}
