package com.rkraja.keyboard;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;

public class RKKeyboardView extends LinearLayout {
    private static final int PANEL_COLOR = Color.rgb(224, 227, 231);
    private static final int KEY_COLOR = Color.rgb(255, 255, 255);
    private static final int KEY_TEXT = Color.rgb(32, 33, 36);
    private static final int TOOL_COLOR = Color.rgb(95, 99, 104);
    private static final int TOOL_TEXT = Color.WHITE;
    private static final int ENTER_COLOR = Color.rgb(66, 133, 244);

    private final RKKeyboardService service;

    public RKKeyboardView(Context context) {
        super(context);
        service = (RKKeyboardService) context;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(PANEL_COLOR);
        setPadding(dp(4), dp(4), dp(4), dp(4));

        addQuickActions(context);
        if (AppSettings.getBoolean(context, "number_row", true)) {
            addKeyRow(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"});
        }
        addKeyRow(new String[]{"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"});
        addKeyRow(new String[]{"A", "S", "D", "F", "G", "H", "J", "K", "L"});
        addBottomLetterRow();
        addBottomActions(context);
    }

    private void addQuickActions(Context context) {
        LinearLayout row = createRow(context);
        addButton(row, "PASTE", v -> service.pasteClipboard(), 2, true, TOOL_COLOR);
        addButton(row, "AUTO TXT", v -> service.autoTypeTxt(), 3, true, TOOL_COLOR);
        addButton(row, "TAG ALL", v -> service.tagAll(), 3, true, TOOL_COLOR);
        addView(row, new LinearLayout.LayoutParams(-1, dp(38)));
    }

    private void addKeyRow(String[] keys) {
        LinearLayout row = createRow(getContext());
        for (String key : keys) {
            final String value = key;
            addButton(row, value, v -> service.typeText(value), 1, false, KEY_COLOR);
        }
        addView(row, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private void addBottomLetterRow() {
        LinearLayout row = createRow(getContext());
        addButton(row, "Z", v -> service.typeText("Z"), 1, false, KEY_COLOR);
        addButton(row, "X", v -> service.typeText("X"), 1, false, KEY_COLOR);
        addButton(row, "C", v -> service.typeText("C"), 1, false, KEY_COLOR);
        addButton(row, "V", v -> service.typeText("V"), 1, false, KEY_COLOR);
        addButton(row, "B", v -> service.typeText("B"), 1, false, KEY_COLOR);
        addButton(row, "N", v -> service.typeText("N"), 1, false, KEY_COLOR);
        addButton(row, "M", v -> service.typeText("M"), 1, false, KEY_COLOR);
        addButton(row, "DEL", v -> service.deleteOne(), 2, true, TOOL_COLOR);
        addView(row, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private void addBottomActions(Context context) {
        LinearLayout row = createRow(context);
        addButton(row, ",", v -> service.typeText(","), 1, false, KEY_COLOR);
        addButton(row, "SPACE", v -> service.typeText(" "), 4, false, KEY_COLOR);
        addButton(row, ".", v -> service.typeText("."), 1, false, KEY_COLOR);
        addButton(row, "ENTER", v -> service.typeText("\n"), 2, true, ENTER_COLOR);
        addView(row, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private LinearLayout createRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private void addButton(LinearLayout row, String text, OnClickListener click, int weight, boolean compact, int color) {
        Button button = new Button(getContext());
        button.setText(text);
        button.setTextColor(color == KEY_COLOR ? KEY_TEXT : TOOL_TEXT);
        button.setTextSize(compact ? 10 : 18);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setIncludeFontPadding(false);
        button.setAllCaps(false);
        button.setPadding(dp(1), 0, dp(1), 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) button.setStateListAnimator(null);

        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(compact ? 8 : 7));
        button.setBackground(background);
        button.setContentDescription(text);
        button.setOnClickListener(click);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(40), weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(button, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
