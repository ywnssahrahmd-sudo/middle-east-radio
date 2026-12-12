package iq.shaghl.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection

/**
 * Single light scheme (user's confirmation, Dec 12 2026): flat #F2F3F5
 * background, white surfaces with a #E1E3E6 hairline, dark ink text, yellow
 * primary with dark ink on it. There is no dark mode any more, so darkTheme is
 * kept only so existing call sites compile.
 */
private val ShaghlScheme = lightColorScheme(
    primary = ShaghlColors.Primary,
    onPrimary = ShaghlColors.OnPrimary,
    primaryContainer = ShaghlColors.PrimaryContainer,
    onPrimaryContainer = ShaghlColors.OnPrimaryContainer,
    secondary = ShaghlColors.PrimaryDark,
    onSecondary = Color.White,
    secondaryContainer = ShaghlColors.PrimaryContainer,
    onSecondaryContainer = ShaghlColors.OnPrimaryContainer,
    tertiary = ShaghlColors.Red,
    onTertiary = Color.White,
    error = ShaghlColors.Red,
    onError = Color.White,
    background = ShaghlColors.Bg,
    onBackground = ShaghlColors.TextPrimary,
    surface = ShaghlColors.Surface,
    onSurface = ShaghlColors.TextPrimary,
    surfaceVariant = ShaghlColors.Bg,
    onSurfaceVariant = ShaghlColors.TextSecondary,
    outline = ShaghlColors.Hairline,
    outlineVariant = ShaghlColors.Hairline,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = ShaghlColors.Bg,
)

/** Flat background brush: no gradient any more. */
val ShaghlBackgroundBrush: Brush
    get() = Brush.verticalGradient(listOf(ShaghlColors.Bg, ShaghlColors.Bg))

/** Kept for call sites that still name the old gradient stops. */
val ShaghlBackgroundStops = listOf(0.0f to ShaghlColors.Bg, 1.0f to ShaghlColors.Bg)

/**
 * The single theme entry for every screen: light scheme, Hagrid typography,
 * and the RTL/LTR direction of the given language.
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

/** Full-screen flat background host. */
@Composable
fun ShaghlBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.fillMaxSize().background(ShaghlColors.Bg)) { content() }
}
