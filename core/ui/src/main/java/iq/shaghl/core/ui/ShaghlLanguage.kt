package iq.shaghl.core.ui

import androidx.compose.ui.unit.LayoutDirection

/** App languages. Arabic is the default, Sorani Kurdish and English supported. */
enum class ShaghlLanguage(
    val code: String,
    val nativeName: String,
    val layoutDirection: LayoutDirection,
) {
    Arabic("ar", "العربية", LayoutDirection.Rtl),
    Kurdish("ckb", "کوردی", LayoutDirection.Rtl),
    English("en", "English", LayoutDirection.Ltr),
}
