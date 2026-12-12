package iq.shaghl.core.ui

import androidx.compose.ui.graphics.Color

/**
 * Palette, light theme (user's confirmation, Dec 12 2026).
 *
 * Flat #F2F3F5 background everywhere, no gradient. Dark ink text: #151515
 * primary, #5A5F66 secondary. Yellow #F0B429 is the primary colour with dark
 * ink #151515 on top; green #34A853 and red #EA4335 stay secondary accents.
 * Cards and fields are white with a #E1E3E6 hairline, no shadows.
 *
 * Contrast on #F2F3F5: #151515 is 15.8:1, #5A5F66 is 5.6:1, both clear the
 * body threshold. On white: #151515 16.9:1, #5A5F66 6.0:1. Yellow #F0B429 with
 * #151515 ink is 10.7:1.
 */
object ShaghlColors {
    // Background and surfaces
    val Bg = Color(0xFFF2F3F5)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceRaised = Color(0xFFFFFFFF)
    val Hairline = Color(0xFFE1E3E6)
    val Divider = Color(0xFFEDEFF2)

    // Text
    val TextPrimary = Color(0xFF151515)
    val TextSecondary = Color(0xFF5A5F66)
    val TextMuted = Color(0xFF7A8088)
    val Ink = Color(0xFF151515)

    // Primary accent
    val Primary = Color(0xFFF0B429)
    val OnPrimary = Color(0xFF151515)
    val Yellow = Color(0xFFF0B429)
    val YellowDark = Color(0xFFD99C14)
    val Blue = Color(0xFFF0B429)
    val BlueDark = Color(0xFFD99C14)
    val LogoBlue = Color(0xFFF0B429)

    // Secondary accents
    val Green = Color(0xFF34A853)
    val VerificationGreen = Color(0xFF34A853)
    val Red = Color(0xFFEA4335)
    val RedDark = Color(0xFFC62828)
    val BadgeRed = Color(0xFFEA4335)
    val OnSecondaryAccent = Color(0xFF151515)

    // Bottom bar: white capsule, yellow selected pill, dark ink
    val BarBackground = Color(0xFFFFFFFF)
    val BarBorder = Color(0xFFE1E3E6)
    val BarSelectedPill = Color(0xFFF0B429)
    val BarSelectedContent = Color(0xFF151515)
    val BarUnselectedContent = Color(0xFF5A5F66)

    // Chips
    val ChipBg = Color(0xFFFFF3D6)
    val ChipText = Color(0xFF7A5600)

    // Legacy names kept so every existing call site compiles.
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
    val LightSkeleton = Color(0xFFE9EBEE)
    val LightSelectedPill = ChipBg
    val DarkBackground = Bg
    val DarkSurface = Surface
    val DarkText = TextPrimary
    val DarkTextMuted = TextSecondary
    val DarkOutline = Hairline
    val DarkSeparator = Hairline
    val DarkSkeleton = Color(0xFFE9EBEE)
    val DarkSelectedPill = ChipBg
    val LightChipBg = ChipBg
    val LightChipText = ChipText
    val DarkChipBg = ChipBg
    val DarkChipText = ChipText
}
