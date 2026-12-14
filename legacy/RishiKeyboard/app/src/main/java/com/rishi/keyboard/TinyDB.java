package com.rishi.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Small, dependency-free TinyDB-style wrapper used by the app settings.
 * It keeps the existing preference file so users do not lose saved values
 * when upgrading from the earlier build.
 */
public final class TinyDB {
    private final SharedPreferences preferences;

    public TinyDB(Context context) {
        preferences = context.getSharedPreferences("rishi_settings", Context.MODE_PRIVATE);
    }

    public String getString(String key, String defaultValue) {
        return preferences.getString(key, defaultValue);
    }

    public void putString(String key, String value) {
        preferences.edit().putString(key, value == null ? "" : value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return preferences.getBoolean(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return preferences.getInt(key, defaultValue);
    }

    public void putInt(String key, int value) {
        preferences.edit().putInt(key, value).apply();
    }

    public void remove(String key) {
        preferences.edit().remove(key).apply();
    }
}
