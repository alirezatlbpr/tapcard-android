package com.tapcard.app.data

import android.content.Context
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Local persistence for TapCard v3 (SharedPreferences + JSON). */
class TapCardStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun loadLang(): String = prefs.getString(KEY_LANG, "fa") ?: "fa"

    fun saveLang(code: String) {
        prefs.edit().putString(KEY_LANG, code).apply()
    }

    fun loadTheme(): String = prefs.getString(KEY_THEME, "dark") ?: "dark"

    fun saveTheme(mode: String) {
        prefs.edit().putString(KEY_THEME, mode).apply()
    }

    /** Returns null when no library has been stored yet (first launch). */
    fun loadShortcuts(): List<Shortcut>? {
        val raw = prefs.getString(KEY_SHORTCUTS, null) ?: return null
        return runCatching { json.decodeFromString<List<Shortcut>>(raw) }.getOrNull()
    }

    fun saveShortcuts(list: List<Shortcut>) {
        prefs.edit().putString(KEY_SHORTCUTS, json.encodeToString(list)).apply()
    }

    fun loadSocial(): SocialState {
        val raw = prefs.getString(KEY_SOCIAL, null) ?: return SocialState()
        return runCatching { json.decodeFromString<SocialState>(raw) }.getOrNull() ?: SocialState()
    }

    fun saveSocial(state: SocialState) {
        prefs.edit().putString(KEY_SOCIAL, json.encodeToString(state)).apply()
    }

    private companion object {
        const val PREFS_NAME = "tapcard_v3"
        const val KEY_LANG = "lang"
        const val KEY_THEME = "theme"
        const val KEY_SHORTCUTS = "shortcuts"
        const val KEY_SOCIAL = "social"
    }
}
