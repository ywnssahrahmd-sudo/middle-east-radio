package iq.shaghl.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection

private val LightScheme = lightColorScheme(
    primary = ShaghlColors.Blue,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = ShaghlColors.Yellow,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = ShaghlColors.Red,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    error = ShaghlColors.Red,
    background = ShaghlColors.LightBackground,
    onBackground = ShaghlColors.LightText,
    surface = ShaghlColors.LightSurface,
    onSurface = ShaghlColors.LightText,
    surfaceVariant = ShaghlColors.LightSkeleton,
    onSurfaceVariant = ShaghlColors.LightTextMuted,
    secondaryContainer = ShaghlColors.LightSelectedPill,
    onSecondaryContainer = ShaghlColors.Blue,
    primaryContainer = ShaghlColors.LightSelectedPill,
    onPrimaryContainer = ShaghlColors.Blue,
    outline = ShaghlColors.LightOutline,
    outlineVariant = ShaghlColors.LightSeparator,
    surfaceTint = androidx.compose.ui.graphics.Color.Transparent, // flat: no tint
)

private val DarkScheme = darkColorScheme(
    primary = ShaghlColors.BlueDark,
    onPrimary = androidx.compose.ui.graphics.Color(0xFF00344D),
    secondary = ShaghlColors.YellowDark,
    onSecondary = androidx.compose.ui.graphics.Color(0xFF352C06),
    tertiary = ShaghlColors.RedDark,
    onTertiary = ShaghlColors.DarkBackground,
    error = ShaghlColors.RedDark,
    background = ShaghlColors.DarkBackground,
    onBackground = ShaghlColors.DarkText,
    surface = ShaghlColors.DarkSurface,
    onSurface = ShaghlColors.DarkText,
    surfaceVariant = ShaghlColors.DarkSkeleton,
    onSurfaceVariant = ShaghlColors.DarkTextMuted,
    secondaryContainer = ShaghlColors.DarkSelectedPill,
    onSecondaryContainer = ShaghlColors.BlueDark,
    primaryContainer = ShaghlColors.DarkSelectedPill,
    onPrimaryContainer = ShaghlColors.BlueDark,
    outline = ShaghlColors.DarkOutline,
    outlineVariant = ShaghlColors.DarkSeparator,
    surfaceTint = androidx.compose.ui.graphics.Color.Transparent,
)

/**
 * The single theme entry for every Shaghl screen. Applies the exact v62
 * palette, Rubik/Plex typography at shipped sizes, and the RTL/LTR direction
 * of [language].
 */
@Composable
fun ShaghlTheme(
    language: ShaghlLanguage = ShaghlLanguage.Arabic,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides language.layoutDirection) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = ShaghlTypography.ShaghlType,
            content = content,
        )
    }
}
