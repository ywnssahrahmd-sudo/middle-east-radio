package iq.shaghl.core.ui

import androidx.compose.ui.graphics.Color

/**
 * Palette, Dec 12 2026 dark conversion (user's approved mock).
 *
 * Dark app: vertical gradient #262626 (top) to #151515 (bottom) on every screen.
 * Primary accent is yellow #F0B429; green #34A853 and red #EA4335 are secondary
 * accents only. Text and icons are near-white. Cards are flat with a hairline
 * border: no shadows, no elevation, no surface tint.
 *
 * The Light* names are kept so existing call sites still compile; they now carry
 * the dark values. New code should use the semantic tokens.
 */
object ShaghlColors {
    val Yellow = Color(0xFFF0B429)
    val YellowDark = Color(0xFFFFD24D)
    val Primary = Color(0xFFF0B429)
    val OnPrimary = Color(0xFF151515)
    val Blue = Color(0xFFF0B429)
    val BlueDark = Color(0xFFFFD24D)
    val LogoBlue = Color(0xFFF0B429)

    val Green = Color(0xFF34A853)
    val VerificationGreen = Color(0xFF34A853)
    val Red = Color(0xFFEA4335)
    val RedDark = Color(0xFFFF6B5E)
    val BadgeRed = Color(0xFFEA4335)
    val OnSecondaryAccent = Color(0xFF151515)

    // Dec 12 2026 "تدرج فاخر": four stops, see ShaghlBackgroundStops in ShaghlTheme.kt.
    val BgTop = Color(0xFF08090B)
    val BgMid1 = Color(0xFF202226)
    val BgMid2 = Color(0xFF383B40)
    val BgBottom = Color(0xFF777B82)
    val Surface = Color(0xFF1E1E1E)
    val SurfaceRaised = Color(0xFF232323)
    val Hairline = Color(0xFF3A3A3A)
    val Divider = Color(0xFF2E2E2E)

    val TextPrimary = Color(0xFFF2F2F2)
    val TextSecondary = Color(0xFFBDBDBD)
    val TextMuted = Color(0xFF9E9E9E)
    val Ink = Color(0xFF151515)

    val BarBackground = Color(0xFF1C1C1C)
    val BarBorder = Color(0xFF3A3A3A)
    val BarSelectedPill = Color(0xFFF0B429)
    val BarSelectedContent = Color(0xFF151515)
    val BarUnselectedContent = Color(0xFFBDBDBD)

    val LightBackground = BgBottom
    val LightSurface = Surface
    val LightText = TextPrimary
    val LightTextMuted = TextSecondary
    val LightOutline = Hairline
    val LightSeparator = Hairline
    val LightSkeleton = Color(0xFF2C2C2C)
    val LightSelectedPill = Color(0xFF3A2F12)

    val DarkBackground = BgBottom
    val DarkSurface = Surface
    val DarkText = TextPrimary
    val DarkTextMuted = TextSecondary
    val DarkOutline = Hairline
    val DarkSeparator = Hairline
    val DarkSkeleton = Color(0xFF2C2C2C)
    val DarkSelectedPill = Color(0xFF3A2F12)

    val ChipBg = Color(0xFF3A2F12)
    val ChipText = Color(0xFFF0B429)
    val LightChipBg = ChipBg
    val LightChipText = ChipText
    val DarkChipBg = ChipBg
    val DarkChipText = ChipText
}
