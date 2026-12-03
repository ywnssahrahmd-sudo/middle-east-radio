package iq.shaghl.core.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography for Shaghl, matching shipped Flutter v62 exactly.
 *
 * Headings: Rubik (700/600/500). Body: IBM Plex Sans Arabic (covers Arabic,
 * Latin and Sorani). Both families are bundled so they work offline.
 *
 * Sizes are the plain Material 3 baseline: the Flutter "+15%" rule never took
 * effect in shipped builds (null sizes were never multiplied), and the plain
 * look is what the approved renders show. A single [TEXT_SCALE] switch flips
 * the whole app to the x1.15 look if the user picks it.
 */
object ShaghlTypography {

    /** Flip to 1.15f for the larger-text look; 1.0f matches shipped v62. */
    const val TEXT_SCALE = 1.0f

    val Rubik = FontFamily(
        Font(R.font.rubik_medium, FontWeight.Medium),
        Font(R.font.rubik_semibold, FontWeight.SemiBold),
        Font(R.font.rubik_bold, FontWeight.Bold),
    )

    val PlexArabic = FontFamily(
        Font(R.font.plex_arabic_regular, FontWeight.Normal),
        Font(R.font.plex_arabic_medium, FontWeight.Medium),
        Font(R.font.plex_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.plex_arabic_bold, FontWeight.Bold),
    )

    private fun heading(weight: FontWeight, sp: Float, lineMultiplier: Float) = TextStyle(
        fontFamily = Rubik,
        fontWeight = weight,
        fontSize = (sp * TEXT_SCALE).sp,
        lineHeight = (sp * lineMultiplier * TEXT_SCALE).sp,
    )

    private fun body(weight: FontWeight, sp: Float, lineMultiplier: Float) = TextStyle(
        fontFamily = PlexArabic,
        fontWeight = weight,
        fontSize = (sp * TEXT_SCALE).sp,
        lineHeight = (sp * lineMultiplier * TEXT_SCALE).sp,
    )

    /** Resolved sizes from the shipped v62 theme dump. */
    val ShaghlType = Typography(
        displayLarge = heading(FontWeight.Bold, 57f, 1.12f),
        displayMedium = heading(FontWeight.Bold, 45f, 1.16f),
        displaySmall = heading(FontWeight.Bold, 36f, 1.22f),
        headlineLarge = heading(FontWeight.Bold, 32f, 1.25f),
        headlineMedium = heading(FontWeight.Bold, 28f, 1.29f),
        headlineSmall = heading(FontWeight.SemiBold, 24f, 1.33f),
        titleLarge = heading(FontWeight.SemiBold, 22f, 1.27f),
        titleMedium = heading(FontWeight.SemiBold, 16f, 1.5f),
        titleSmall = heading(FontWeight.Medium, 14f, 1.43f),
        bodyLarge = body(FontWeight.Medium, 16f, 1.5f),
        bodyMedium = body(FontWeight.Medium, 14f, 1.43f),
        bodySmall = body(FontWeight.Medium, 12f, 1.33f),
        labelLarge = body(FontWeight.SemiBold, 14f, 1.43f),
        labelMedium = body(FontWeight.SemiBold, 12f, 1.33f),
        labelSmall = body(FontWeight.SemiBold, 11f, 1.45f),
    )

    /** Bottom bar label: 11sp, regular weight, single line. */
    val BottomBarLabel = TextStyle(
        fontFamily = PlexArabic,
        fontWeight = FontWeight.Normal,
        fontSize = (11f * TEXT_SCALE).sp,
        lineHeight = (14f * TEXT_SCALE).sp,
    )
}
