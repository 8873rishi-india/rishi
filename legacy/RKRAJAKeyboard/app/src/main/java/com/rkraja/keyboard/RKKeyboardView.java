package com.rkraja.keyboard;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

public class RKKeyboardView extends LinearLayout {
    private static final int BACKGROUND = Color.rgb(20, 24, 30);
    private static final int KEY_COLOR = Color.rgb(246, 248, 250);
    private static final int KEY_TEXT = Color.rgb(20, 24, 30);
    private static final int ACTION_COLOR = Color.rgb(55, 126, 220);
    private static final int ACTION_TEXT = Color.WHITE;

    private final RKKeyboardService service;

    public RKKeyboardView(Context context) {
        super(context);
        service = (RKKeyboardService) context;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(BACKGROUND);
        setPadding(dp(5), dp(6), dp(5), dp(6));

        if (AppSettings.getBoolean(context, "number_row", true)) {
            addKeyRow(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"});
        }
        addKeyRow(new String[]{"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"});
        addKeyRow(new String[]{"A", "S", "D", "F", "G", "H", "J", "K", "L"});
        addKeyRow(new String[]{"Z", "X", "C", "V", "B", "N", "M"});

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        addAction(actions, "DEL", v -> service.deleteOne(), 1);
        addAction(actions, "SPACE", v -> service.typeText(" "), 3);
        addAction(actions, "PASTE", v -> service.pasteClipboard(), 2);
        addAction(actions, "AUTO TXT", v -> service.autoTypeTxt(), 2);
        addAction(actions, "TAG ALL", v -> service.tagAll(), 2);
        addView(actions, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private void addKeyRow(String[] keys) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        for (String key : keys) {
            final String value = key;
            addButton(row, value, v -> service.typeText(value), 1, false);
        }
        addView(row, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private void addAction(LinearLayout row, String text, OnClickListener click, int weight) {
        addButton(row, text, click, weight, true);
    }

    private void addButton(LinearLayout row, String text, OnClickListener click, int weight, boolean action) {
        Button button = new Button(getContext());
        button.setText(text);
        button.setTextColor(action ? ACTION_TEXT : KEY_TEXT);
        button.setTextSize(action ? 11 : 18);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setIncludeFontPadding(false);
        button.setAllCaps(false);
        button.setPadding(dp(2), 0, dp(2), 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            button.setStateListAnimator(null);
        }

        GradientDrawable background = new GradientDrawable();
        background.setColor(action ? ACTION_COLOR : KEY_COLOR);
        background.setCornerRadius(dp(action ? 10 : 9));
        button.setBackground(background);
        button.setContentDescription(text);
        button.setOnClickListener(click);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(44), weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(button, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
