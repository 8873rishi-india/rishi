package com.ra.keyboard

import android.content.Context
import org.json.JSONObject

/** Stores @shortcuts (name -> expanded text) in SharedPreferences. */
object ShortcutStore {
    private const val PREFS = "ra_prefs"
    private const val KEY = "shortcuts"

    fun load(ctx: Context): LinkedHashMap<String, String> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        val map = LinkedHashMap<String, String>()
        if (raw == null) {
            map["ra"] = "Ra Keyboard se likha gaya"
            return map
        }
        try {
            val obj = JSONObject(raw)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.getString(k)
            }
        } catch (e: Exception) {
            // corrupted data: fall back to empty
        }
        return map
    }

    fun save(ctx: Context, map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, obj.toString()).apply()
    }

    private const val NAMES_KEY = "display_names"

    /** The name exactly as the person typed it (capitals etc.); falls back to the @key. */
    fun displayName(ctx: Context, key: String): String {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(NAMES_KEY, null)
        return try {
            if (raw == null) key else JSONObject(raw).optString(key, key)
        } catch (e: Exception) {
            key
        }
    }

    fun setDisplayName(ctx: Context, key: String, display: String) {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val obj = try {
            JSONObject(prefs.getString(NAMES_KEY, null) ?: "{}")
        } catch (e: Exception) {
            JSONObject()
        }
        obj.put(key, display)
        prefs.edit().putString(NAMES_KEY, obj.toString()).apply()
    }

    fun normalizeName(name: String): String =
        name.trim().removePrefix("@").lowercase().filter { it.isLetterOrDigit() || it == '_' }
}
