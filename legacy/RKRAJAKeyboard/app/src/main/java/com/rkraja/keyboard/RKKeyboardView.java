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
    private final RKKeyboardService service;

    public RKKeyboardView(Context context) {
        super(context);
        service = (RKKeyboardService) context;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(Color.BLACK);
        setPadding(dp(4), dp(5), dp(4), dp(5));

        if (AppSettings.getBoolean(context, "number_row", true)) {
            addKeyRow(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"});
        }
        addKeyRow(new String[]{"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"});
        addKeyRow(new String[]{"A", "S", "D", "F", "G", "H", "J", "K", "L"});
        addKeyRow(new String[]{"Z", "X", "C", "V", "B", "N", "M"});

        LinearLayout featureRow = createRow(context);
        addButton(featureRow, "PASTE", v -> service.pasteClipboard(), 2, true, Color.rgb(70, 70, 70));
        addButton(featureRow, "AUTO TXT", v -> service.autoTypeTxt(), 3, true, Color.rgb(70, 70, 70));
        addButton(featureRow, "TAG ALL", v -> service.tagAll(), 3, true, Color.rgb(70, 70, 70));
        addView(featureRow, new LinearLayout.LayoutParams(-1, dp(48)));

        LinearLayout bottomRow = createRow(context);
        addButton(bottomRow, "DEL", v -> service.deleteOne(), 2, true, Color.rgb(70, 70, 70));
        addButton(bottomRow, "SPACE", v -> service.typeText(" "), 5, false, Color.WHITE);
        addButton(bottomRow, "ENTER", v -> service.typeText("\n"), 2, true, Color.rgb(70, 110, 190));
        addView(bottomRow, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private void addKeyRow(String[] keys) {
        LinearLayout row = createRow(getContext());
        for (String key : keys) {
            final String value = key;
            addButton(row, value, v -> service.typeText(value), 1, false, Color.WHITE);
        }
        addView(row, new LinearLayout.LayoutParams(-1, dp(52)));
    }

    private LinearLayout createRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private void addButton(LinearLayout row, String text, OnClickListener click, int weight, boolean compact, int backgroundColor) {
        Button button = new Button(getContext());
        button.setText(text);
        button.setTextColor(backgroundColor == Color.WHITE ? Color.BLACK : Color.WHITE);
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
        background.setColor(backgroundColor);
        background.setCornerRadius(dp(compact ? 8 : 7));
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
