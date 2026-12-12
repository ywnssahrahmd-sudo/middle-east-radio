package iq.shaghl.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection

/**
 * Single colour scheme, Dec 12 2026: the app is dark only. The approved mock
 * replaced the light theme, so there is no light/dark switch any more and
 * darkTheme is kept only so existing call sites still compile.
 *
 * Background is the vertical gradient BgTop to BgBottom; primary is the yellow
 * accent with dark ink on top.
 */
private val ShaghlScheme = darkColorScheme(
    primary = ShaghlColors.Primary,
    onPrimary = ShaghlColors.OnPrimary,
    primaryContainer = ShaghlColors.ChipBg,
    onPrimaryContainer = ShaghlColors.Primary,
    secondary = ShaghlColors.Green,
    onSecondary = ShaghlColors.OnSecondaryAccent,
    secondaryContainer = ShaghlColors.ChipBg,
    onSecondaryContainer = ShaghlColors.Primary,
    tertiary = ShaghlColors.Red,
    onTertiary = Color(0xFF151515),
    error = ShaghlColors.Red,
    onError = Color(0xFF151515),
    background = ShaghlColors.BgBottom,
    onBackground = ShaghlColors.TextPrimary,
    surface = ShaghlColors.Surface,
    onSurface = ShaghlColors.TextPrimary,
    surfaceVariant = ShaghlColors.SurfaceRaised,
    onSurfaceVariant = ShaghlColors.TextSecondary,
    outline = ShaghlColors.Hairline,
    outlineVariant = ShaghlColors.Divider,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = ShaghlColors.BgBottom,
    surfaceContainerLow = ShaghlColors.Surface,
    surfaceContainer = ShaghlColors.Surface,
    surfaceContainerHigh = ShaghlColors.SurfaceRaised,
    surfaceContainerHighest = ShaghlColors.SurfaceRaised,
)

/**
 * Vertical background gradient used by every screen (user's "تدرج فاخر مقترح",
 * Dec 12 2026): four stops, #08090B, #202226, #383B40, #777B82, top to bottom.
 *
 * The stops are not evenly spaced: the lightest band is compressed into the
 * bottom fifth so list content and body text stay on the dark two thirds, where
 * near-white text keeps its contrast. The light end is left to the strip behind
 * the floating capsule bar and the banner slot.
 */
val ShaghlBackgroundStops = listOf(
    0.00f to Color(0xFF08090B),
    0.50f to Color(0xFF202226),
    0.80f to Color(0xFF383B40),
    1.00f to Color(0xFF777B82),
)

val ShaghlBackgroundBrush: Brush
    get() = Brush.verticalGradient(colorStops = ShaghlBackgroundStops.toTypedArray())

/**
 * The single theme entry for every Shaghl screen: dark scheme, Hagrid
 * typography, and the RTL/LTR direction of the given language.
 */
@Composable
fun ShaghlTheme(
    language: ShaghlLanguage = ShaghlLanguage.Arabic,
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
        MaterialTheme(
            colorScheme = ShaghlScheme,
            typography = ShaghlTypography.ShaghlType,
            content = content,
        )
    }
}

/** Full-screen gradient host: every screen's root goes inside this. */
@Composable
fun ShaghlBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.fillMaxSize().background(ShaghlBackgroundBrush)) { content() }
}
