package com.rishi.keyboard;

import android.inputmethodservice.InputMethodService;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputConnection;
import java.util.List;

public class RKKeyboardService extends InputMethodService {
    @Override public View onCreateInputView() { return new RKKeyboardView(this); }
    public void typeText(String text) { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.commitText(text, 1); }
    public void deleteOne() { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.deleteSurroundingText(1, 0); }
    public void pasteClipboard() {
        if (!AppSettings.getBoolean(this, "paste_enabled", false)) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null && clipboard.hasPrimaryClip()) {
            ClipData clip = clipboard.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) typeText(String.valueOf(clip.getItemAt(0).coerceToText(this)));
        }
    }
    public void autoTypeTxt() {
        if (!AppSettings.getBoolean(this, "auto_typing", true)) return;
        List<String> names = AppSettings.getNames(this);
        if (names.isEmpty()) { typeText(AppSettings.getString(this, "set_name", "person")); return; }
        String prefix = AppSettings.getString(this, "prefix_code", "@");
        String header = AppSettings.getString(this, "header_name", "");
        boolean nameBefore = AppSettings.getBoolean(this, "name_before_txt", true);
        boolean headerBefore = AppSettings.getBoolean(this, "header_before_line", true);
        boolean showHeader = AppSettings.getBoolean(this, "show_header", true);
        String speed = AppSettings.getString(this, "auto_speed", "Medium");
        long speedInterval = speed.equals("Fast") ? 350L : speed.equals("Slow") ? 1200L : 700L;
        long interval = Math.max(speedInterval, Math.max(10000L, AppSettings.getInt(this, "txt_reply_delay", 10) * 1000L));
        Handler handler = new Handler(Looper.getMainLooper());
        for (int i = 0; i < names.size(); i++) {
            final String name = names.get(i);
            final boolean first = i == 0;
            handler.postDelayed(() -> {
                if (first && showHeader && !header.isEmpty()) typeText(header + "\n");
                if (headerBefore && !header.isEmpty() && !first) typeText(header + "\n");
                typeText((nameBefore ? prefix : "") + name + "\n");
            }, interval * i);
        }
    }
    public void tagAll() {
        List<String> names = AppSettings.getNames(this); if (names.isEmpty()) { typeText("@" + AppSettings.getString(this, "set_name", "person") + " "); return; }
        String prefix = AppSettings.getString(this, "prefix_code", "@"); StringBuilder tags = new StringBuilder();
        for (String name : names) tags.append(prefix).append(name).append(" ");
        final String output = tags.toString(); int delay = AppSettings.getInt(this, "tag_delay", 3);
        new Handler(Looper.getMainLooper()).postDelayed(() -> typeText(output), delay * 1000L);
    }
}