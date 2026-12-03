package iq.shaghl.shaghl.dev

import android.content.Context
import iq.shaghl.core.ui.ShaghlLanguage

/** The chosen app language, saved locally so it survives a restart. Arabic when nothing is saved. */
object LanguagePrefs {
    private const val FILE = "shaghl_prefs"
    private const val KEY = "language"

    fun load(context: Context): ShaghlLanguage {
        val code = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
        return ShaghlLanguage.entries.firstOrNull { it.code == code } ?: ShaghlLanguage.Arabic
    }

    fun save(context: Context, language: ShaghlLanguage) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, language.code).apply()
    }
}
