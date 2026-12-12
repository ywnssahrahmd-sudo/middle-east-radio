package iq.shaghl.core.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp

/**
 * Fonts, final (user, Dec 12 2026): Hagrid Text only, two faces.
 *
 * - Hagrid Text Bold: every heading, title and button label, Arabic and English.
 * - Hagrid Text Medium: body text, Arabic and English.
 *
 * The cuts he sent are the "Hagrid Text Arabic" cuts and they carry the Arabic
 * script with init/medi/fina/rlig shaping plus the Kurdish letters, so Arabic
 * renders in Hagrid itself. Nothing else is bundled: if a glyph is genuinely
 * missing, the platform falls back to the system font on its own. No Almarai,
 * no Cairo, no other family anywhere in the app.
 *
 * Hagrid is a Zetafonts TRIAL file: fine for test builds, must be licensed
 * before any Play release.
 */
object ShaghlTypography {

    /** Headings, titles and button labels. */
    val Heading = FontFamily(
        Font(R.font.hagrid_bold, FontWeight.Normal),
        Font(R.font.hagrid_bold, FontWeight.Medium),
        Font(R.font.hagrid_bold, FontWeight.SemiBold),
        Font(R.font.hagrid_bold, FontWeight.Bold),
        Font(R.font.hagrid_bold, FontWeight.Black),
    )

    /** Body text. */
    val Body = FontFamily(
        Font(R.font.hagrid_medium, FontWeight.Light),
        Font(R.font.hagrid_medium, FontWeight.Normal),
        Font(R.font.hagrid_medium, FontWeight.Medium),
        Font(R.font.hagrid_bold, FontWeight.SemiBold),
        Font(R.font.hagrid_bold, FontWeight.Bold),
    )

    /** Legacy names kept so existing call sites compile; all resolve to Hagrid. */
    val Arabic = Body
    val Latin = Body
    val Almarai = Body
    val PlexArabic = Body
    val KufiDisplay = Body

    /** The family a given string renders in. Only two exist now. */
    fun familyFor(text: String, heading: Boolean = false): FontFamily = if (heading) Heading else Body

    private val base = Typography()

    /** M3 roles: headings on Hagrid Bold, body on Hagrid Medium. */
    val ShaghlType = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = Heading, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = Heading, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = Heading, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = Heading, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = Heading, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = Heading, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = Heading, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
        titleMedium = base.titleMedium.copy(fontFamily = Heading, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp),
        titleSmall = base.titleSmall.copy(fontFamily = Heading, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
        bodySmall = base.bodySmall.copy(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
        labelLarge = base.labelLarge.copy(fontFamily = Heading, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = base.labelMedium.copy(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = base.labelSmall.copy(fontFamily = Body, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    )

    /**
     * Bottom bar label. 4bo: explicit 11sp/14 line box with font padding off, so
     * the taller Hagrid metrics cannot push the label past the lens edge.
     */
    @OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
    val BottomBarLabel = TextStyle(
        fontFamily = Body,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
    )
}

/**
 * The one text entry point: Hagrid Bold for headings, Hagrid Medium for body.
 * A glyph Hagrid lacks falls to the platform font, never to another bundled face.
 */
@Composable
fun ShaghlText(
    text: String,
    modifier: Modifier = Modifier,
    heading: Boolean = false,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign,
        style = style.copy(
            fontFamily = ShaghlTypography.familyFor(text, heading),
            fontWeight = fontWeight ?: style.fontWeight,
        ),
    )
}
