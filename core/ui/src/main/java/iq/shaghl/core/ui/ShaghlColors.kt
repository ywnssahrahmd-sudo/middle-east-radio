package iq.shaghl.core.ui

import androidx.compose.ui.graphics.Color

/**
 * Palette, blue (user's latest word, Dec 12 2026). Replaces the yellow scheme.
 *
 * Background #F5F6F8, cards #FFFFFF, borders #E5E8EC. Primary #0F6FA8 (the
 * deeper blue the user picked on Dec 12 2026) with the main CTAs on a #0F6FA8
 * to #08405F gradient; secondary buttons #E6F4FC. Text #202124 primary and
 * #777E87 secondary. Active icons and the selected bottom bar pill #0F6FA8
 * with white ink. Green and red are status colours only.
 *
 * Contrast (measured): #202124 on #F5F6F8 14.9:1, on white 16.9:1. White on
 * #0F6FA8 5.45:1, on the gradient end #08405F 11.0:1, and #0F6FA8 on the app
 * background 5.0:1, so price figures clear the body threshold. #777E87 on #F5F6F8 is
 * 3.79:1, so secondary text ships as #6B727B (4.50:1 on the app background,
 * 4.86:1 on white) to clear the body threshold.
 */
object ShaghlColors {
    // Surfaces
    val Bg = Color(0xFFF5F6F8)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceRaised = Color(0xFFFFFFFF)
    val Hairline = Color(0xFFE5E8EC)
    val Divider = Color(0xFFEDEFF2)

    // Text
    val TextPrimary = Color(0xFF202124)
    val TextSecondary = Color(0xFF6B727B) // #777E87 fails 4.5:1 on the app background
    val TextSecondarySpec = Color(0xFF777E87) // the exact value he gave, kept for reference
    val TextMuted = Color(0xFF6B727B)
    val Ink = Color(0xFF202124)

    // Primary blue
    val Primary = Color(0xFF0F6FA8)
    val PrimaryDark = Color(0xFF08405F)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFE6F4FC)
    val OnPrimaryContainer = Color(0xFF202124)

    // Status
    val Green = Color(0xFF34A853)
    val VerificationGreen = Color(0xFF34A853)
    val Red = Color(0xFFEA4335)
    val RedDark = Color(0xFFC62828)
    val BadgeRed = Color(0xFFEA4335)
    val OnSecondaryAccent = Color(0xFFFFFFFF)

    // Bottom bar
    val BarBackground = Color(0xFFFFFFFF)
    val BarBorder = Color(0xFFE5E8EC)
    val BarSelectedPill = Color(0xFF0F6FA8)
    val BarSelectedContent = Color(0xFFFFFFFF)
    val BarUnselectedContent = Color(0xFF6B727B)

    // Chips
    val ChipBg = Color(0xFFE6F4FC)
    val ChipText = Color(0xFF075B91)

    // Legacy names kept so existing call sites compile.
    val Yellow = Primary
    val YellowDark = PrimaryDark
    val Blue = Primary
    val BlueDark = PrimaryDark
    val LogoBlue = Primary
    val BgTop = Bg
    val BgMid1 = Bg
    val BgMid2 = Bg
    val BgBottom = Bg
    val LightBackground = Bg
    val LightSurface = Surface
    val LightText = TextPrimary
    val LightTextMuted = TextSecondary
    val LightOutline = Hairline
    val LightSeparator = Hairline
    val LightSkeleton = Color(0xFFEDEFF2)
    val LightSelectedPill = ChipBg
    val DarkBackground = Bg
    val DarkSurface = Surface
    val DarkText = TextPrimary
    val DarkTextMuted = TextSecondary
    val DarkOutline = Hairline
    val DarkSeparator = Hairline
    val DarkSkeleton = Color(0xFFEDEFF2)
    val DarkSelectedPill = ChipBg
    val LightChipBg = ChipBg
    val LightChipText = ChipText
    val DarkChipBg = ChipBg
    val DarkChipText = ChipText
}
