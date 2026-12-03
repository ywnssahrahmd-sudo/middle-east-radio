package iq.shaghl.core.ui

import androidx.compose.ui.graphics.Color

/**
 * Shaghl brand palette, exact values from the shipped Flutter v62 theme
 * (DESIGN_SPEC_v62.md, commit b13c105). Style: flat, no elevation, no shadows,
 * no surface tint.
 */
object ShaghlColors {
    // Brand
    val Blue = Color(0xFF0880BF)
    val BlueDark = Color(0xFF6BB3D9)
    val LogoBlue = Color(0xFF0880BF) // adaptive icon background and flat logo

    // Accents
    val Yellow = Color(0xFF977D11)
    val YellowDark = Color(0xFFE6BD19)
    val Red = Color(0xFFEA4E45)
    val RedDark = Color(0xFFEF7771)
    val BadgeRed = Color(0xFFE5483F)       // unread-count badge
    val VerificationGreen = Color(0xFF16A34A) // verification badge ONLY

    // Light theme
    val LightBackground = Color(0xFFF2F2F7) // scaffold, iOS grouped
    val LightSurface = Color(0xFFFFFFFF)    // cards
    val LightText = Color(0xFF181C20)
    val LightTextMuted = Color(0xFF42474E)
    val LightOutline = Color(0xFF72787E)
    val LightSeparator = Color(0xFFD1D1D6)  // borders, 0.5dp dividers
    val LightSkeleton = Color(0xFFE5E5EA)   // shimmer base / chips
    val LightSelectedPill = Color(0xFFE3F1F9) // secondaryContainer: selected pill, tinted buttons

    // Dark theme
    val DarkBackground = Color(0xFF000000)
    val DarkSurface = Color(0xFF1C1C1E)
    val DarkText = Color(0xFFE0E2E8)
    val DarkTextMuted = Color(0xFFC2C7CE)
    val DarkOutline = Color(0xFF8C9198)
    val DarkSeparator = Color(0xFF38383A)
    val DarkSkeleton = Color(0xFF2C2C2E)
    val DarkSelectedPill = Color(0xFF0D2F44)

    // Chip (red tint)
    val LightChipBg = Color(0xFFFBEAE8)
    val LightChipText = Color(0xFFC21626)
    val DarkChipBg = Color(0xFF3A1A18)
    val DarkChipText = Color(0xFFEF7771)
}
