// Modified from RKRAJAKeyboard_zip/app/src/main/java/RKKeyboardView.
// RKRAJA's row/button construction remains the base for the enhanced layout.
package com.rishi.keyboard;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

public class RKKeyboardView extends LinearLayout {
    private static final int PANEL = Color.rgb(38, 49, 58);
    private static final int KEY = Color.rgb(91, 102, 112);
    private static final int KEY_TEXT = Color.WHITE;
    private static final int CYAN = Color.rgb(0, 224, 232);
    private static final int GREEN = Color.rgb(0, 255, 90);
    private final RKKeyboardService service;
    private boolean shifted = true;

    public RKKeyboardView(Context context) {
        super(context);
        service = (RKKeyboardService) context;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setBackgroundColor(PANEL);
        setPadding(dp(5), dp(5), dp(5), dp(4));

        addHeader(context);
        addNames(context);
        addFeatureBar(context);
        addEmojiBar(context);

        if (AppSettings.getBoolean(context, "number_row", false)) {
            addRow(new String[]{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"}, 10);
        }
        addRow(new String[]{"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"}, 10);
        addRow(new String[]{"A", "S", "D", "F", "G", "H", "J", "K", "L"}, 9);
        addBottomLetterRow();
        addBottomActionRow(context);
    }

    private void addHeader(Context context) {
        LinearLayout row = createRow(context);
        addIconButton(row, "▣", v -> service.pasteClipboard(), 1);
        TextView title = new TextView(context);
        String header = AppSettings.getString(context, "header_name", "");
        if (header.trim().isEmpty()) header = AppSettings.getString(context, "set_name", "RISHIKESH");
        if (header.trim().isEmpty()) header = "RISHIKESH";
        title.setText(header.toUpperCase());
        title.setTextColor(GREEN);
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        row.addView(title, new LinearLayout.LayoutParams(0, dp(52), 1));
        addIconButton(row, "⚙", v -> openSettings(), 1);
        addView(row, new LinearLayout.LayoutParams(-1, dp(56)));
    }

    private void addNames(Context context) {
        List<String> names = AppSettings.getNames(context);
        String first = names.size() > 0 ? names.get(0) : "";
        String second = names.size() > 1 ? names.get(1) : "";
        addNameLine(context, "HERE NAME 1: " + first);
        addNameLine(context, "HERE NAME 2: " + second);
    }

    private void addNameLine(Context context, String text) {
        TextView line = new TextView(context);
        line.setText(text);
        line.setTextColor(Color.WHITE);
        line.setTextSize(15);
        line.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        line.setGravity(Gravity.CENTER);
        addView(line, new LinearLayout.LayoutParams(-1, dp(31)));
    }

    private void addFeatureBar(Context context) {
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = createRow(context);
        addFeature(row, "FONT OFF", v -> {}, 1);
        addFeature(row, "NORMAL", v -> {}, 1);
        addFeature(row, "PASTE", v -> service.pasteClipboard(), 1);
        addFeature(row, "AUTO TXT", v -> service.autoTypeTxt(), 1);
        addFeature(row, "TAG ALL", v -> service.tagAll(), 1);
        scroll.addView(row, new HorizontalScrollView.LayoutParams(-2, dp(55)));
        addView(scroll, new LinearLayout.LayoutParams(-1, dp(58)));
    }

    private void addEmojiBar(Context context) {
        LinearLayout row = createRow(context);
        String[] emojis = {"😂", "🙄", "🤣", "💀", "😊", "👥", "❤️", "👍", "👋"};
        for (String emoji : emojis) {
            final String value = emoji;
            addButton(row, value, v -> service.typeText(value), 1, false, Color.TRANSPARENT, 24, 40);
        }
        addView(row, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    // RKRAJA's original addRow() behavior, extended with the current key sizing.
    private void addRow(String[] keys, int count) {
        LinearLayout row = createRow(getContext());
        for (String key : keys) {
            final String value = key;
            addButton(row, value, v -> service.typeText(shifted ? value : value.toLowerCase()), 1, false, KEY, 22, 48);
        }
        addView(row, new LinearLayout.LayoutParams(-1, dp(57)));
    }

    private void addBottomLetterRow() {
        LinearLayout row = createRow(getContext());
        addButton(row, "⇧", v -> shifted = !shifted, 1, false, KEY, 22, 48);
        String[] keys = {"Z", "X", "C", "V", "B", "N", "M"};
        for (String key : keys) {
            final String value = key;
            addButton(row, value, v -> service.typeText(shifted ? value : value.toLowerCase()), 1, false, KEY, 22, 48);
        }
        addButton(row, "⌫", v -> service.deleteOne(), 2, false, KEY, 22, 48);
        addView(row, new LinearLayout.LayoutParams(-1, dp(57)));
    }

    private void addBottomActionRow(Context context) {
        LinearLayout row = createRow(context);
        addButton(row, "?123", v -> {}, 2, false, KEY, 18, 48);
        addButton(row, "😊", v -> service.typeText("😊"), 1, false, KEY, 22, 48);
        addButton(row, "✂", v -> service.pasteClipboard(), 1, false, KEY, 22, 48);
        addButton(row, "SPACE", v -> service.typeText(" "), 5, false, KEY, 18, 48);
        addButton(row, "↵", v -> service.typeText("\n"), 2, false, KEY, 22, 48);
        addView(row, new LinearLayout.LayoutParams(-1, dp(57)));
    }

    private void addFeature(LinearLayout row, String text, OnClickListener click, int weight) {
        addButton(row, text, click, weight, true, CYAN, 13, 44);
    }

    private void addIconButton(LinearLayout row, String text, OnClickListener click, int weight) {
        addButton(row, text, click, weight, false, Color.TRANSPARENT, 28, 48);
    }

    private void addButton(LinearLayout row, String text, OnClickListener click, int weight, boolean compact, int color, int textSize, int height) {
        Button button = new Button(getContext());
        button.setText(text);
        button.setTextColor(color == CYAN ? Color.BLACK : KEY_TEXT);
        button.setTextSize(textSize);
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
        background.setCornerRadius(dp(compact ? 13 : 8));
        button.setBackground(background);
        button.setContentDescription(text);
        button.setOnClickListener(click);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(height), weight);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(button, params);
    }

    private LinearLayout createRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private void openSettings() {
        Intent intent = new Intent(service, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        service.startActivity(intent);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
