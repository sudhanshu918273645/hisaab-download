package com.hisaab.app.core.util

import android.content.Context

/**
 * Tiny mirror of the language choice so `attachBaseContext` can apply the locale before the
 * database is open. The authoritative value still lives in `app_settings`; this is only the
 * bootstrap copy.
 */
object LanguagePreference {
    private const val PREFS = "hisaab_bootstrap"
    private const val KEY_LANGUAGE = "language"

    fun get(context: Context): String {
        val stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        if (stored == "hi" || stored == "en") return stored
        // Owner decision: the app opens in English even on a Hindi-device locale.
        // Hindi stays available only when chosen explicitly in onboarding.
        return "en"
    }

    fun set(context: Context, language: String) {
        require(language == "hi" || language == "en") { "Unsupported language: $language" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language)
            .apply()
    }
}
