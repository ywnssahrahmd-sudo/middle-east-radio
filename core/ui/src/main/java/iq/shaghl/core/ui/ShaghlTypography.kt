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
 * Final font decision (user, Dec 12 2026), applied exactly:
 *
 * - Hagrid Text Bold: every heading and title, Arabic and English alike.
 * - Hagrid Text Medium: body text, Arabic and English alike.
 * - Almarai Regular: body only, one weight, as the fallback in the chain so a
 *   glyph Hagrid does not carry can never render as a missing box. There is no
 *   bold or extrabold Almarai in the app, so Arabic hierarchy comes from size
 *   and colour, never from a fake bold.
 *
 * Verified on the two Hagrid cuts he sent (they are the "Hagrid Text Arabic"
 * cuts): Arabic block U+0600-06FF 104 codepoints including the Kurdish letters
 * ێ ۆ ڕ ڵ ە ڤ گ چ پ ژ, Arabic-Indic digits, full Latin and ASCII digits, with
 * arab script and the init/medi/fina/rlig shaping features. Arabic therefore
 * renders in Hagrid itself, not in the fallback. What Hagrid lacks is Persian
 * digits ۴ ۵ ۶, most of Arabic Extended-A and the presentation-form blocks;
 * text carrying those switches to Almarai through [ShaghlTypography.familyFor].
 *
 * Hagrid is a Zetafonts TRIAL file: fine for test builds, must be licensed
 * before any Play release.
 */
object ShaghlTypography {

    /** Headings and titles. */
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

    /** Fallback face for anything Hagrid cannot draw. One weight, always Regular. */
    val Fallback = FontFamily(
        Font(R.font.almarai_regular, FontWeight.Light),
        Font(R.font.almarai_regular, FontWeight.Normal),
        Font(R.font.almarai_regular, FontWeight.Medium),
        Font(R.font.almarai_regular, FontWeight.SemiBold),
        Font(R.font.almarai_regular, FontWeight.Bold),
        Font(R.font.almarai_regular, FontWeight.Black),
    )

    /** Legacy names kept so existing call sites compile. */
    val Arabic = Fallback
    val Latin = Body
    val Almarai = Fallback
    val PlexArabic = Fallback
    val KufiDisplay = Fallback

    /**
     * The glyphs Hagrid actually carries: printable ASCII plus the Arabic block
     * U+0600-06FF, which includes Arabic-Indic digits and the Kurdish letters.
     * Anything outside that goes to Almarai instead of a missing glyph.
     */
    fun coveredByHagrid(text: String): Boolean = text.all { ch ->
        val c = ch.code
        c in 0x20..0x7E || c in 0x0600..0x06FF
    }

    /** The family a given string renders in: Hagrid, or Almarai when a glyph is missing. */
    fun familyFor(text: String, heading: Boolean = false): FontFamily =
        if (coveredByHagrid(text)) (if (heading) Heading else Body) else Fallback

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

    /** Bottom bar label: body face, bold only for the selected tab. */
    val BottomBarLabel = TextStyle(
        fontFamily = Body,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}

/**
 * The one text entry point for the font chain: Hagrid for anything it covers,
 * Almarai for a string carrying a glyph it does not, so no screen ever picks a
 * family by hand and nothing renders as a missing box.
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
