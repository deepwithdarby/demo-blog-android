package com.chronicle.demo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

data class EditorialPalette(
    val paperBg: Color,
    val paperAlt: Color,
    val ink: Color,
    val inkDark: Color,
    val inkMuted: Color,
    val ruleColor: Color,
    val ruleLight: Color,
    val accent: Color,
    val mastheadInk: Color,
    val isDark: Boolean
)

val LightEditorialPalette = EditorialPalette(
    paperBg = Color(0xFFECE4D2),
    paperAlt = Color(0xFFF4EEDF),
    ink = Color(0xFF24201C),
    inkDark = Color(0xFF161310),
    inkMuted = Color(0xFF575046),
    ruleColor = Color(0xFF2C2722),
    ruleLight = Color(0xFF9E9382),
    accent = Color(0xFF6B4423),
    mastheadInk = Color(0xFF1A1714),
    isDark = false
)

val DarkEditorialPalette = EditorialPalette(
    paperBg = Color(0xFF181512),
    paperAlt = Color(0xFF231F1B),
    ink = Color(0xFFE6DCCB),
    inkDark = Color(0xFFF5EFE3),
    inkMuted = Color(0xFFAFA492),
    ruleColor = Color(0xFF706556),
    ruleLight = Color(0xFF403930),
    accent = Color(0xFFD0985E),
    mastheadInk = Color(0xFFF5EFE3),
    isDark = true
)

val LocalEditorialPalette = compositionLocalOf { LightEditorialPalette }

// Observable holder so existing references to NewspaperColors.* reactively update when dark mode toggles!
object NewspaperColors {
    private var current by mutableStateOf(LightEditorialPalette)

    fun apply(darkMode: Boolean) {
        current = if (darkMode) DarkEditorialPalette else LightEditorialPalette
    }

    val isDark: Boolean get() = current.isDark
    val PaperBg: Color get() = current.paperBg
    val PaperAlt: Color get() = current.paperAlt
    val Ink: Color get() = current.ink
    val InkDark: Color get() = current.inkDark
    val InkMuted: Color get() = current.inkMuted
    val RuleColor: Color get() = current.ruleColor
    val RuleLight: Color get() = current.ruleLight
    val Accent: Color get() = current.accent
    val MastheadInk: Color get() = current.mastheadInk
}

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

@Composable
fun DemoBlogTheme(
    darkMode: Boolean = false,
    content: @Composable () -> Unit
) {
    NewspaperColors.apply(darkMode)
    val palette = if (darkMode) DarkEditorialPalette else LightEditorialPalette
    val colorScheme = if (darkMode) {
        darkColorScheme(
            primary = palette.inkDark,
            onPrimary = palette.paperBg,
            secondary = palette.accent,
            onSecondary = palette.paperBg,
            background = palette.paperBg,
            onBackground = palette.ink,
            surface = palette.paperAlt,
            onSurface = palette.ink,
            surfaceVariant = palette.paperBg,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.ruleColor,
            outlineVariant = palette.ruleLight
        )
    } else {
        lightColorScheme(
            primary = palette.inkDark,
            onPrimary = palette.paperBg,
            secondary = palette.accent,
            onSecondary = palette.paperAlt,
            background = palette.paperBg,
            onBackground = palette.ink,
            surface = palette.paperAlt,
            onSurface = palette.ink,
            surfaceVariant = palette.paperBg,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.ruleColor,
            outlineVariant = palette.ruleLight
        )
    }

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 42.sp,
            lineHeight = 44.sp,
            color = palette.mastheadInk
        ),
        headlineLarge = TextStyle(
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.6.sp,
            color = palette.inkDark
        ),
        bodyLarge = TextStyle(
            fontFamily = EbGaramondFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            lineHeight = 27.sp,
            color = palette.ink
        )
    )

    CompositionLocalProvider(LocalEditorialPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
