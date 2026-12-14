package com.rishi.keyboard;

import android.content.Context;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.List;

public final class AppSettings {
    private AppSettings() {}

    private static TinyDB db(Context context) {
        return new TinyDB(context.getApplicationContext());
    }

    public static boolean getBoolean(Context context, String key, boolean fallback) {
        return db(context).getBoolean(key, fallback);
    }

    public static void putBoolean(Context context, String key, boolean value) {
        db(context).putBoolean(key, value);
    }

    public static String getString(Context context, String key, String fallback) {
        return db(context).getString(key, fallback);
    }

    public static void putString(Context context, String key, String value) {
        db(context).putString(key, value == null ? "" : value);
    }

    public static int getInt(Context context, String key, int fallback) {
        return db(context).getInt(key, fallback);
    }

    public static void putInt(Context context, String key, int value) {
        db(context).putInt(key, value);
    }

    public static List<String> getNames(Context context) {
        String raw = getString(context, "person_names", "");
        List<String> result = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return result;
        for (String line : raw.split("\\r?\\n")) {
            String name = line.trim();
            if (!name.isEmpty()) result.add(name);
        }
        return result;
    }

    public static void putNames(Context context, List<String> names) {
        List<String> clean = new ArrayList<>();
        if (names != null) {
            for (String name : names) {
                if (name != null && !name.trim().isEmpty()) clean.add(name.trim());
            }
        }
        putString(context, "person_names", TextUtils.join("\n", clean));
    }
}
