package com.chronicle.demo.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.chronicle.demo.ui.theme.CinzelFamily
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import com.chronicle.demo.ui.theme.PlayfairDisplayFamily
import com.chronicle.demo.ui.theme.vintageNewspaperPhotoFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun VintagePaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bg = NewspaperColors.PaperBg
    val isDark = NewspaperColors.isDark
    val speckles = remember {
        val rng = Random(42)
        List(180) {
            Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat() * 0.03f + 0.008f)
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0x18FFFFFF), Color(0x28000000))
                    } else {
                        listOf(Color(0x59FFFCF4), Color(0x40C4B69A))
                    },
                    center = Offset(size.width / 2f, size.height / 3f),
                    radius = maxOf(size.width, size.height) * 0.85f
                )
            )
            speckles.forEach { (fx, fy, alpha) ->
                drawCircle(
                    color = (if (isDark) Color(0xFFE8DFCF) else Color(0xFF3E342A)).copy(alpha = alpha),
                    radius = 1.6f,
                    center = Offset(fx * size.width, fy * size.height)
                )
            }
        }
        content()
    }
}

@Composable
fun DoubleRuleDivider(
    modifier: Modifier = Modifier,
    color: Color = NewspaperColors.RuleColor,
    gap: Dp = 2.5.dp
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = color)
        Spacer(modifier = Modifier.height(gap))
        HorizontalDivider(thickness = 1.dp, color = color)
    }
}

@Composable
fun NewspaperMasthead(
    blogTitle: String,
    kicker: String = "THE DAILY CHRONICLE & JOURNAL",
    editionVol: String = "VOL. CXXIV, NO. 4",
    onTitleClick: (() -> Unit)? = null
) {
    val today = remember {
        SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US).format(Date()).uppercase(Locale.US)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 10.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = kicker,
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            letterSpacing = 2.4.sp,
            color = NewspaperColors.InkDark,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = blogTitle.uppercase(Locale.US),
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 46.sp,
            lineHeight = 48.sp,
            letterSpacing = (-0.5).sp,
            color = NewspaperColors.MastheadInk,
            textAlign = TextAlign.Center,
            modifier = if (onTitleClick != null) Modifier.clickable(onClick = onTitleClick) else Modifier
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = editionVol,
            fontFamily = EbGaramondFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            letterSpacing = 1.8.sp,
            color = NewspaperColors.InkMuted,
            textAlign = TextAlign.Center
        )
        Text(
            text = today,
            fontFamily = EbGaramondFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            letterSpacing = 1.6.sp,
            color = NewspaperColors.Ink,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun NewspaperNavBar(
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        DoubleRuleDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                    .clickable(onClick = onMenuClick)
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = "Menu",
                    tint = NewspaperColors.InkDark,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MENU",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.5.sp,
                    letterSpacing = 1.8.sp,
                    color = NewspaperColors.InkDark
                )
            }

            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = NewspaperColors.InkDark,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        DoubleRuleDivider()
    }
}

// Tightly hugs the image's exact aspect ratio (matches CSS: width: fit-content; max-width: 100%; margin: 0 auto)
// Zero cropping AND zero empty left/right pillarbox bars for portrait, square, or landscape photos!
@Composable
fun FramedNewspaperImage(
    url: String,
    contentDescription: String?,
    vintageFilter: Boolean,
    modifier: Modifier = Modifier,
    height: Dp? = null,
    maxHeight: Dp = 440.dp,
    onClick: (() -> Unit)? = null
) {
    val filter = remember(vintageFilter) {
        if (vintageFilter) vintageNewspaperPhotoFilter() else null
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .wrapContentSize()
                .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                .padding(4.dp)
                .background(NewspaperColors.PaperAlt)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                colorFilter = filter,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .wrapContentWidth()
                    .then(
                        if (height != null) Modifier.height(height)
                        else Modifier.wrapContentHeight().heightIn(max = maxHeight)
                    )
            )
        }
    }
}

@Composable
fun NewspaperFooter(
    blogTitle: String,
    editorialNoteTitle: String = "EDITORIAL NOTE",
    editorialNoteBody: String = "",
    lastSyncedLabel: String,
    onSyncClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 32.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DoubleRuleDivider()
        if (editorialNoteBody.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NewspaperColors.PaperAlt)
                    .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = editorialNoteTitle.uppercase(Locale.US),
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    letterSpacing = 1.8.sp,
                    color = NewspaperColors.Accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = editorialNoteBody,
                    fontFamily = PlayfairDisplayFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.5.sp,
                    lineHeight = 20.sp,
                    color = NewspaperColors.InkDark,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = blogTitle.uppercase(Locale.US),
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = 1.4.sp,
            color = NewspaperColors.InkDark
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "THE DAILY CHRONICLE & JOURNAL · LIVE BLOGGER EDITION",
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            letterSpacing = 1.8.sp,
            color = NewspaperColors.InkMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = lastSyncedLabel,
            fontFamily = EbGaramondFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            color = NewspaperColors.InkMuted
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "SYNC LATEST EDITION",
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 1.6.sp,
            color = NewspaperColors.Accent,
            modifier = Modifier
                .border(1.dp, NewspaperColors.Accent, RectangleShape)
                .clickable(onClick = onSyncClick)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}
