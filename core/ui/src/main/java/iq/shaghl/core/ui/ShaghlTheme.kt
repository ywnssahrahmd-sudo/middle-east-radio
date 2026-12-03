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
    // M3 default container roles are lavender; menus, dialogs, sheets and the refresh
    // indicator read these, so pin them to the app's light blue.
    surfaceContainerLowest = androidx.compose.ui.graphics.Color.White,
    surfaceContainerLow = androidx.compose.ui.graphics.Color(0xFFF0F7FC),
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFFE8F4FB),
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFFE8F4FB),
    surfaceContainerHighest = ShaghlColors.LightSelectedPill,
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
    surfaceContainerLowest = ShaghlColors.DarkBackground,
    surfaceContainerLow = ShaghlColors.DarkSurface,
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFF14283A),
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF14283A),
    surfaceContainerHighest = ShaghlColors.DarkSelectedPill,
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
