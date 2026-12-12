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
 * Two-family setup (user's instruction, Dec 12 2026). Screens never pick a
 * family by hand: they render text through [ShaghlText], which looks at what
 * the string actually contains and picks the family.
 *
 * - Hagrid Text (Medium + Bold): Latin text, digits and prices. These are the
 *   "Hagrid Text Arabic" cuts, so they carry Arabic glyphs too, but the app
 *   does not rely on that: anything containing Arabic goes to Almarai.
 * - Almarai Regular only: every Arabic string. Hierarchy in Arabic comes from
 *   size, colour and spacing, not from weight, so bold Arabic requests resolve
 *   to the regular cut instead of a synthetic bold.
 *
 * Both families cover Latin, so no string can ever land on a missing glyph.
 * Almarai and Hagrid are TRIAL files from Zetafonts/Google Fonts; Hagrid must
 * not ship in a Play release build until he licenses it.
 */
object ShaghlTypography {

    /** Arabic: one weight only, declared at every weight so nothing fakes bold. */
    val Arabic = FontFamily(
        Font(R.font.almarai_regular, FontWeight.Light),
        Font(R.font.almarai_regular, FontWeight.Normal),
        Font(R.font.almarai_regular, FontWeight.Medium),
        Font(R.font.almarai_regular, FontWeight.SemiBold),
        Font(R.font.almarai_regular, FontWeight.Bold),
        Font(R.font.almarai_regular, FontWeight.Black),
    )

    /** Latin, digits and prices: Medium for body, Bold for headings and buttons. */
    val Latin = FontFamily(
        Font(R.font.hagrid_medium, FontWeight.Normal),
        Font(R.font.hagrid_medium, FontWeight.Medium),
        Font(R.font.hagrid_bold, FontWeight.SemiBold),
        Font(R.font.hagrid_bold, FontWeight.Bold),
        Font(R.font.hagrid_bold, FontWeight.Black),
    )

    /** Legacy names kept so existing call sites compile. */
    val Almarai = Arabic
    val PlexArabic = Arabic
    val KufiDisplay = Arabic

    /** True when the string needs the Arabic cut (Arabic block or its presentation forms). */
    fun isArabic(text: String): Boolean = text.any { ch ->
        val c = ch.code
        c in 0x0600..0x06FF || c in 0x0750..0x077F || c in 0xFB50..0xFDFF || c in 0xFE70..0xFEFF
    }

    /** The family a given string renders in. Arabic anywhere in it wins. */
    fun familyFor(text: String): FontFamily = if (isArabic(text)) Arabic else Latin

    private val base = Typography()

    /**
     * Material 3 roles stay on the Arabic family by default: the app's screens
     * are Arabic-first. Latin-only content gets Hagrid through [ShaghlText].
     */
    val ShaghlType = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
        titleMedium = base.titleMedium.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp),
        titleSmall = base.titleSmall.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        bodyLarge = base.bodyLarge.copy(fontFamily = Arabic, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = Arabic, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
        bodySmall = base.bodySmall.copy(fontFamily = Arabic, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
        labelLarge = base.labelLarge.copy(fontFamily = Arabic, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = base.labelMedium.copy(fontFamily = Arabic, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = base.labelSmall.copy(fontFamily = Arabic, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    )

    /** Bottom bar label; the selected tab applies Bold (Arabic resolves to Regular). */
    val BottomBarLabel = TextStyle(
        fontFamily = Arabic,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
}

/**
 * The one text entry point for the two-family setup: picks Almarai or Hagrid
 * from the string itself, so a price or a Latin name renders in Hagrid while
 * any Arabic string, and any string that mixes Arabic in, renders in Almarai.
 */
@Composable
fun ShaghlText(
    text: String,
    modifier: Modifier = Modifier,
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
            fontFamily = ShaghlTypography.familyFor(text),
            fontWeight = fontWeight ?: style.fontWeight,
        ),
    )
}
