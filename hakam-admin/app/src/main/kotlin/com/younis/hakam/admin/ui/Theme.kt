package com.younis.hakam.admin.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

object Brand {
    val Bg = Color(0xFF0A0A0B)
    val Surface = Color(0xFF141518)
    val Surface2 = Color(0xFF1C1E22)
    val Stroke = Color(0xFF2A2D33)
    val Green = Color(0xFF00C853)
    val Gold = Color(0xFFFFC83D)
    val GoldDeep = Color(0xFFE6A817)
    val Text = Color(0xFFF4F5F7)
    val Muted = Color(0xFFB7BCC5)
    val Error = Color(0xFFFF5A5F)
}

private val scheme = darkColorScheme(
    primary = Brand.Green,
    onPrimary = Color.Black,
    secondary = Brand.Gold,
    onSecondary = Color.Black,
    background = Brand.Bg,
    onBackground = Brand.Text,
    surface = Brand.Surface,
    onSurface = Brand.Text,
    surfaceVariant = Brand.Surface2,
    onSurfaceVariant = Brand.Muted,
    error = Brand.Error,
    outline = Brand.Stroke,
)

private val typography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    bodySmall = TextStyle(fontSize = 12.5.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun HakamAdminTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            content()
        }
    }
}
