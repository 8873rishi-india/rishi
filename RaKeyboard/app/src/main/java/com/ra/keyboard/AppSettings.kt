package com.ra.keyboard

import android.content.Context

/**
 * Keyboard settings (switches, delays, prefix, header...) and the list of person names
 * imported from a .txt file (one name per line).
 */
object AppSettings {
    private const val PREFS = "ra_settings"
    private const val NAMES_KEY = "person_names"

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getBoolean(c: Context, key: String, fallback: Boolean): Boolean = prefs(c).getBoolean(key, fallback)
    fun putBoolean(c: Context, key: String, value: Boolean) = prefs(c).edit().putBoolean(key, value).apply()

    fun getString(c: Context, key: String, fallback: String): String = prefs(c).getString(key, fallback) ?: fallback
    fun putString(c: Context, key: String, value: String) = prefs(c).edit().putString(key, value).apply()

    fun getInt(c: Context, key: String, fallback: Int): Int = prefs(c).getInt(key, fallback)
    fun putInt(c: Context, key: String, value: Int) = prefs(c).edit().putInt(key, value).apply()

    fun getNames(c: Context): List<String> {
        val raw = getString(c, NAMES_KEY, "")
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun putNames(c: Context, names: List<String>) = putString(c, NAMES_KEY, names.joinToString("\n"))
}
