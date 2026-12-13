package com.rkraja.keyboard;

import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.InputConnection;
import java.util.List;

public class RKKeyboardService extends InputMethodService {
    @Override public View onCreateInputView() { return new RKKeyboardView(this); }
    public void typeText(String text) { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.commitText(text, 1); }
    public void deleteOne() { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.deleteSurroundingText(1, 0); }
    public void tagAll() {
        List<String> names = AppSettings.getNames(this); if (names.isEmpty()) { typeText("@" + AppSettings.getString(this, "set_name", "person") + " "); return; }
        String prefix = AppSettings.getString(this, "prefix_code", "@"); StringBuilder tags = new StringBuilder();
        for (String name : names) tags.append(prefix).append(name).append(" ");
        final String output = tags.toString(); int delay = AppSettings.getInt(this, "tag_delay", 3);
        new Handler(Looper.getMainLooper()).postDelayed(() -> typeText(output), delay * 1000L);
    }
}