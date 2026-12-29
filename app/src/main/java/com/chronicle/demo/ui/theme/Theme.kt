package com.chronicle.demo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chronicle.demo.R

// Exact palette extracted from https://cjcjchchccu.blogspot.com/
object NewspaperColors {
    val PaperBg = Color(0xFFECE4D2)
    val PaperAlt = Color(0xFFF4EEDF)
    val Ink = Color(0xFF24201C)
    val InkDark = Color(0xFF161310)
    val InkMuted = Color(0xFF575046)
    val RuleColor = Color(0xFF2C2722)
    val RuleLight = Color(0xFF9E9382)
    val Accent = Color(0xFF6B4423)
    val MastheadInk = Color(0xFF1A1714)
}

// Exact Google Fonts bundled offline in res/font/
val CinzelFamily = FontFamily(
    Font(R.font.cinzel_semibold, FontWeight.SemiBold),
    Font(R.font.cinzel_bold, FontWeight.Bold)
)

val OswaldFamily = FontFamily(
    Font(R.font.oswald_regular, FontWeight.Normal),
    Font(R.font.oswald_medium, FontWeight.Medium),
    Font(R.font.oswald_bold, FontWeight.Bold)
)

val EbGaramondFamily = FontFamily(
    Font(R.font.eb_garamond_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.eb_garamond_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.eb_garamond_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.eb_garamond_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.eb_garamond_bold_italic, FontWeight.Bold, FontStyle.Italic)
)

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.playfair_display_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.playfair_display_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.playfair_display_bold_italic, FontWeight.Bold, FontStyle.Italic)
)

// Matches CSS: filter: grayscale(100%) contrast(1.08) sepia(18%);
fun vintageNewspaperPhotoFilter(): ColorFilter {
    val grayscale = ColorMatrix().apply { setToSaturation(0f) }
    val contrast = 1.08f
    val translate = (-0.5f * contrast + 0.5f) * 255f
    val contrastSepia = ColorMatrix(
        floatArrayOf(
            contrast * 1.04f, 0f, 0f, 0f, translate + 6f,
            0f, contrast * 1.00f, 0f, 0f, translate + 2f,
            0f, 0f, contrast * 0.88f, 0f, translate - 6f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    grayscale.timesAssign(contrastSepia)
    return ColorFilter.colorMatrix(grayscale)
}

private val NewspaperColorScheme = lightColorScheme(
    primary = NewspaperColors.InkDark,
    onPrimary = NewspaperColors.PaperBg,
    secondary = NewspaperColors.Accent,
    onSecondary = NewspaperColors.PaperAlt,
    background = NewspaperColors.PaperBg,
    onBackground = NewspaperColors.Ink,
    surface = NewspaperColors.PaperAlt,
    onSurface = NewspaperColors.Ink,
    surfaceVariant = NewspaperColors.PaperBg,
    onSurfaceVariant = NewspaperColors.InkMuted,
    outline = NewspaperColors.RuleColor,
    outlineVariant = NewspaperColors.RuleLight
)

private val NewspaperTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CinzelFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 44.sp,
        color = NewspaperColors.MastheadInk
    ),
    headlineLarge = TextStyle(
        fontFamily = OswaldFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.6.sp,
        color = NewspaperColors.InkDark
    ),
    headlineMedium = TextStyle(
        fontFamily = OswaldFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.5.sp,
        color = NewspaperColors.InkDark
    ),
    titleLarge = TextStyle(
        fontFamily = PlayfairDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        color = NewspaperColors.InkDark
    ),
    bodyLarge = TextStyle(
        fontFamily = EbGaramondFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 27.sp,
        color = NewspaperColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = EbGaramondFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        color = NewspaperColors.Ink
    ),
    labelMedium = TextStyle(
        fontFamily = OswaldFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 1.6.sp,
        color = NewspaperColors.InkMuted
    )
)

@Composable
fun DemoBlogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NewspaperColorScheme,
        typography = NewspaperTypography,
        content = content
    )
}
