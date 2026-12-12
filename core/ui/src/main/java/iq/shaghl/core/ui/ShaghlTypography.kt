package iq.shaghl.core.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Almarai everywhere (user's instruction, Dec 12 2026). One family for every
 * Material 3 role; no other family is used anywhere in the app.
 *
 * Almarai ships Regular, Bold and ExtraBold only, so the weight mapping is:
 * Light / Normal / Medium -> almarai_regular, SemiBold / Bold -> almarai_bold,
 * Black -> almarai_extrabold.
 *
 * Ramp: headings and titles Bold, body Normal (16/15/13sp), labelLarge Bold,
 * labelMedium and labelSmall Normal, with labelSmall Bold only for the selected
 * bottom-bar tab.
 */
object ShaghlTypography {

    val Almarai = FontFamily(
        Font(R.font.almarai_regular, FontWeight.Light),
        Font(R.font.almarai_regular, FontWeight.Normal),
        Font(R.font.almarai_regular, FontWeight.Medium),
        Font(R.font.almarai_bold, FontWeight.SemiBold),
        Font(R.font.almarai_bold, FontWeight.Bold),
        Font(R.font.almarai_extrabold, FontWeight.Black),
    )

    /** Kept so call sites that still name the old families compile. */
    val PlexArabic = Almarai
    val KufiDisplay = Almarai

    private val base = Typography()

    val ShaghlType = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
        titleMedium = base.titleMedium.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp),
        titleSmall = base.titleSmall.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = Almarai, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = Almarai, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
        bodySmall = base.bodySmall.copy(fontFamily = Almarai, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
        labelLarge = base.labelLarge.copy(fontFamily = Almarai, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = base.labelMedium.copy(fontFamily = Almarai, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = base.labelSmall.copy(fontFamily = Almarai, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    )

    /** Bottom bar label; the selected tab applies Bold. */
    val BottomBarLabel = TextStyle(
        fontFamily = Almarai,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}
