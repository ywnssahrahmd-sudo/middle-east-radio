package iq.shaghl.core.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography for Shaghl — the HAKAM design-system type ramp applied app-wide
 * (user's choice, phase 2d), replacing the earlier Rubik-heading v62 scale.
 *
 * Body/labels: IBM Plex Sans Arabic Medium (covers Arabic, Latin and Sorani).
 * Display/headings: Noto Kufi Arabic variable font (600/700/900 via variation).
 * Both bundled so they work offline. Nothing under 12sp, nothing Light/Thin.
 */
object ShaghlTypography {

    val PlexArabic = FontFamily(
        Font(R.font.plex_arabic_regular, FontWeight.Normal),
        Font(R.font.plex_arabic_medium, FontWeight.Medium),
        Font(R.font.plex_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.plex_arabic_bold, FontWeight.Bold),
    )

    @OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
    val KufiDisplay = FontFamily(
        Font(R.font.noto_kufi_arabic, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
        Font(R.font.noto_kufi_arabic, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
        Font(R.font.noto_kufi_arabic, FontWeight.Black, variationSettings = FontVariation.Settings(FontVariation.weight(900))),
    )

    private val base = Typography()

    /** HAKAM 0.8.3 type scale, verbatim (families renamed). */
    val ShaghlType = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = KufiDisplay, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = KufiDisplay, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = KufiDisplay, fontWeight = FontWeight.SemiBold),
        headlineLarge = base.headlineLarge.copy(fontFamily = KufiDisplay, fontWeight = FontWeight.SemiBold),
        headlineMedium = base.headlineMedium.copy(fontFamily = KufiDisplay, fontWeight = FontWeight.SemiBold),
        headlineSmall = base.headlineSmall.copy(fontFamily = KufiDisplay, fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontFamily = PlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
        titleMedium = base.titleMedium.copy(fontFamily = PlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
        titleSmall = base.titleSmall.copy(fontFamily = PlexArabic, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = PlexArabic, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = PlexArabic, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 21.sp),
        bodySmall = base.bodySmall.copy(fontFamily = PlexArabic, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp),
        labelLarge = base.labelLarge.copy(fontFamily = PlexArabic, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = base.labelMedium.copy(fontFamily = PlexArabic, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = base.labelSmall.copy(fontFamily = PlexArabic, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    )

    /** Bottom bar label: HAKAM's labelSmall metrics (12sp/16); the bar applies Medium. */
    val BottomBarLabel = TextStyle(
        fontFamily = PlexArabic,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}
