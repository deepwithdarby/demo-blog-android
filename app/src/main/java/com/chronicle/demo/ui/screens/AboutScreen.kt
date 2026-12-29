package com.chronicle.demo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.components.RichArticleContent
import com.chronicle.demo.ui.components.VintagePaperBackground
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import java.util.Locale

@Composable
fun AboutScreen(
    uiState: BlogUiState,
    fontSize: ReaderFontSize,
    vintagePhotos: Boolean,
    onRefresh: () -> Unit
) {
    VintagePaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            if (uiState.pages.isEmpty()) {
                Text(
                    text = "ABOUT",
                    fontFamily = OswaldFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 2.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Welcome to ${uiState.blogTitle}. This native edition automatically displays all pages published on your Blogger site.",
                    fontFamily = EbGaramondFamily,
                    fontSize = fontSize.bodySp.sp,
                    lineHeight = fontSize.lineHeightSp.sp,
                    color = NewspaperColors.Ink
                )
            } else {
                uiState.pages.forEachIndexed { idx, page ->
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

                    if (idx < uiState.pages.lastIndex) {
                        Spacer(modifier = Modifier.height(26.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            DoubleRuleDivider()
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "EDITION INFO",
                fontFamily = OswaldFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.8.sp,
                color = NewspaperColors.Accent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${uiState.lastSyncedLabel} · Updates automatically whenever you publish or edit posts and pages on Blogger.",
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
