package com.rkraja.keyboard;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

public class RKKeyboardView extends LinearLayout {
    private final RKKeyboardService service;
    public RKKeyboardView(Context context) { super(context); service = (RKKeyboardService) context; setOrientation(VERTICAL); setGravity(Gravity.CENTER); setBackgroundColor(Color.BLACK); if (AppSettings.getBoolean(context, "number_row", true)) addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"}); addRow(new String[]{"Q","W","E","R","T","Y","U","I","O","P"}); addRow(new String[]{"A","S","D","F","G","H","J","K","L"}); addRow(new String[]{"Z","X","C","V","B","N","M"}); LinearLayout actions = new LinearLayout(context); actions.setGravity(Gravity.CENTER); addButton(actions, "⌫", v -> service.deleteOne(), 1); addButton(actions, "SPACE", v -> service.typeText(" "), 3); addButton(actions, "PASTE", v -> service.pasteClipboard(), 2); addButton(actions, "AUTO TXT", v -> service.autoTypeTxt(), 2); addButton(actions, "TAG ALL", v -> service.tagAll(), 2); addView(actions); }
    private void addRow(String[] keys) { LinearLayout row = new LinearLayout(getContext()); row.setGravity(Gravity.CENTER); for (String key : keys) addButton(row, key, v -> service.typeText(key), 1); addView(row); }
    private void addButton(LinearLayout row, String text, OnClickListener click, int weight) { Button b = new Button(getContext()); b.setText(text); b.setTextColor(Color.BLACK); b.setTextSize(13); b.setAllCaps(false); b.setGravity(Gravity.CENTER); b.setPadding(2, 0, 2, 0); GradientDrawable keyBackground = new GradientDrawable(); keyBackground.setColor(Color.rgb(220, 220, 220)); keyBackground.setCornerRadius(12); b.setBackground(keyBackground); b.setOnClickListener(click); LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 58, weight); params.setMargins(3, 3, 3, 3); row.addView(b, params); }
}