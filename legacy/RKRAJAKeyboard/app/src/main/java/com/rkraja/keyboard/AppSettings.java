package com.rkraja.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class AppSettings {
    private static final String PREFS = "rkraja_settings";
    private AppSettings() {}
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }
    public static boolean getBoolean(Context c, String key, boolean fallback) { return prefs(c).getBoolean(key, fallback); }
    public static void putBoolean(Context c, String key, boolean value) { prefs(c).edit().putBoolean(key, value).apply(); }
    public static String getString(Context c, String key, String fallback) { return prefs(c).getString(key, fallback); }
    public static void putString(Context c, String key, String value) { prefs(c).edit().putString(key, value).apply(); }
    public static int getInt(Context c, String key, int fallback) { return prefs(c).getInt(key, fallback); }
    public static void putInt(Context c, String key, int value) { prefs(c).edit().putInt(key, value).apply(); }
    public static List<String> getNames(Context c) {
        String raw = getString(c, "person_names", "");
        if (raw.trim().isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split("\\n")));
    }
    public static void putNames(Context c, List<String> names) { putString(c, "person_names", TextUtils.join("\n", names)); }
}