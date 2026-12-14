// Modified from RKRAJAKeyboard_zip/app/src/main/java/RKKeyboardService.
// RKRAJA's InputMethodService/typeText core is preserved and extended below.
package com.rishi.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.inputmethodservice.InputMethodService;

import java.util.ArrayList;
import java.util.List;

public class RKKeyboardService extends InputMethodService {
    @Override public View onCreateInputView() {
        return new RKKeyboardView(this);
    }

    public void typeText(String text) {
        InputConnection inputConnection = getCurrentInputConnection();
        if (inputConnection != null && text != null) inputConnection.commitText(text, 1);
    }

    public void deleteOne() {
        InputConnection inputConnection = getCurrentInputConnection();
        if (inputConnection != null) inputConnection.deleteSurroundingText(1, 0);
    }

    public void pasteClipboard() {
        if (!AppSettings.getBoolean(this, "paste_enabled", false)) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null && clipboard.hasPrimaryClip()) {
            ClipData clip = clipboard.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                typeText(String.valueOf(clip.getItemAt(0).coerceToText(this)));
            }
        }
    }

    public void autoTypeTxt() {
        if (!AppSettings.getBoolean(this, "auto_typing", true)) return;

        List<String> importedNames = AppSettings.getNames(this);
        if (importedNames.isEmpty()) {
            String setName = AppSettings.getString(this, "set_name", "").trim();
            String message = AppSettings.getString(this, "txt_message", "").trim();
            String line = AutoTypeComposer.composeLine(
                    AppSettings.getString(this, "prefix_code", "@"),
                    setName,
                    AppSettings.getString(this, "header_name", ""),
                    message,
                    !setName.isEmpty() && AppSettings.getBoolean(this, "name_before_txt", true),
                    AppSettings.getBoolean(this, "header_before_line", true));
            if (!line.isEmpty()) typeText(line + "\n");
            return;
        }

        String prefix = AppSettings.getString(this, "prefix_code", "@");
        String header = AppSettings.getString(this, "header_name", "");
        String message = AppSettings.getString(this, "txt_message", "");
        boolean includeName = AppSettings.getBoolean(this, "name_before_txt", true);
        boolean includeHeader = AppSettings.getBoolean(this, "header_before_line", true);
        String speed = AppSettings.getString(this, "auto_speed", "Medium");
        long speedInterval = speed.equals("Fast") ? 350L : speed.equals("Slow") ? 1200L : 700L;
        long interval = Math.max(speedInterval,
                Math.max(10000L, AppSettings.getInt(this, "txt_reply_delay", 10) * 1000L));
        Handler handler = new Handler(Looper.getMainLooper());

        for (int i = 0; i < importedNames.size(); i++) {
            final String name = importedNames.get(i);
            final String output = AutoTypeComposer.composeLine(
                    prefix, name, header, message, includeName, includeHeader);
            final long delay = interval * i;
            handler.postDelayed(() -> {
                if (!output.isEmpty()) typeText(output + "\n");
            }, delay);
        }
    }

    public void tagAll() {
        List<String> names = new ArrayList<>(AppSettings.getNames(this));
        if (names.isEmpty()) {
            String setName = AppSettings.getString(this, "set_name", "").trim();
            if (!setName.isEmpty()) names.add(setName);
        }
        String output = AutoTypeComposer.joinTags(
                AppSettings.getString(this, "prefix_code", "@"), names);
        if (output.isEmpty()) return;
        int delay = Math.max(3, Math.min(5, AppSettings.getInt(this, "tag_delay", 3)));
        new Handler(Looper.getMainLooper()).postDelayed(() -> typeText(output), delay * 1000L);
    }
}
