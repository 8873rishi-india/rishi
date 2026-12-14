// Modified from RKRAJAKeyboard_zip/app/src/main/java/com/rkraja/keyboard/MainActivity.java.
// The original activity entry point is retained and expanded with Ra-keyboard settings.
package com.rishi.keyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_TXT = 44;
    private TextView fileStatus;
    private EditText setName;
    private EditText headerName;
    private EditText prefixCode;
    private EditText txtMessage;
    private Spinner delaySpinner;
    private Spinner txtDelaySpinner;
    private List<String> names = new ArrayList<>();
    private final int blue = Color.rgb(35, 62, 255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 28);
        return layout;
    }

    private TextView title(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(blue);
        view.setTextSize(size);
        view.setPadding(0, 16, 0, 12);
        return view;
    }

    private Switch toggle(String label, String key, boolean fallback, LinearLayout root) {
        Switch toggle = new Switch(this);
        toggle.setText(label);
        toggle.setTextColor(blue);
        toggle.setTextSize(18);
        toggle.setChecked(AppSettings.getBoolean(this, key, fallback));
        toggle.setPadding(0, 12, 0, 12);
        toggle.setOnCheckedChangeListener((button, checked) -> AppSettings.putBoolean(this, key, checked));
        root.addView(toggle);
        return toggle;
    }

    private Button action(String text, View.OnClickListener click, LinearLayout root) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(blue);
        button.setOnClickListener(click);
        root.addView(button, new LinearLayout.LayoutParams(-1, 58));
        return button;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = column();
        TextView heading = title("Ra-keyboard", 28);
        heading.setTextColor(Color.WHITE);
        heading.setBackgroundColor(Color.BLACK);
        heading.setGravity(Gravity.CENTER);
        root.addView(heading, new LinearLayout.LayoutParams(-1, 78));

        toggle("🔢  Number Row ON / OFF", "number_row", true, root);
        toggle("⌨️  Auto Typing ON / OFF", "auto_typing", true, root);
        toggle("📋  Paste ON / OFF", "paste_enabled", false, root);
        action("⌨️  AUTO TYPING SPEED", v -> cycleSpeed("auto_speed"), root);
        action("📋  PASTE SPEED", v -> cycleSpeed("paste_speed"), root);
        action("📄  IMPORT TXT FILE", v -> pickTxt(), root);
        action("📂  CHECK TXT FILE", v -> showNames(), root);
        action("🗑  REMOVE TXT FILE", v -> {
            names.clear();
            AppSettings.putNames(this, names);
            updateImportStatus();
        }, root);

        setName = field("SET NAME", "set_name", "", root);
        prefixCode = field("PREFIX CODE", "prefix_code", "@", root);
        headerName = field("HEADER NAME", "header_name", "", root);
        txtMessage = field("TXT MESSAGE", "txt_message", "", root);
        action("SAVE SET NAME", v -> saveAllFields(), root);

        toggle("📝  Show Header Above Keyboard", "show_header", true, root);
        toggle("📌  Header Before TXT Line", "header_before_line", true, root);
        toggle("🏷️  Name Before TXT Line", "name_before_txt", true, root);

        TextView txtDelayLabel = title("TXT REPLY DELAY (EACH PERSON)", 17);
        root.addView(txtDelayLabel);
        txtDelaySpinner = new Spinner(this);
        String[] txtDelays = {"10 seconds", "12 seconds", "15 seconds", "20 seconds", "25 seconds"};
        txtDelaySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, txtDelays));
        int savedTxtDelay = AppSettings.getInt(this, "txt_reply_delay", 10);
        int txtPos = savedTxtDelay <= 10 ? 0 : savedTxtDelay <= 12 ? 1 : savedTxtDelay <= 15 ? 2 : savedTxtDelay <= 20 ? 3 : 4;
        txtDelaySpinner.setSelection(txtPos);
        txtDelaySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> parent) {}
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int[] seconds = {10, 12, 15, 20, 25};
                AppSettings.putInt(MainActivity.this, "txt_reply_delay", seconds[position]);
            }
        });
        root.addView(txtDelaySpinner);

        TextView delayLabel = title("@ TAG REPLY DELAY", 17);
        root.addView(delayLabel);
        delaySpinner = new Spinner(this);
        String[] delays = {"3 seconds", "4 seconds", "5 seconds"};
        delaySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, delays));
        delaySpinner.setSelection(Math.max(0, Math.min(2, AppSettings.getInt(this, "tag_delay", 3) - 3)));
        delaySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onNothingSelected(AdapterView<?> parent) {}
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                AppSettings.putInt(MainActivity.this, "tag_delay", position + 3);
            }
        });
        root.addView(delaySpinner);

        fileStatus = new TextView(this);
        fileStatus.setTextColor(Color.DKGRAY);
        fileStatus.setTextSize(14);
        fileStatus.setPadding(0, 16, 0, 16);
        root.addView(fileStatus);
        updateImportStatus();

        action("▶  RUN BUILT-IN RA-KEYBOARD WORKFLOW", v -> {
            showNames();
            fileStatus.setText("Select persons in the keyboard and press TAG ALL to send after the selected delay");
        }, root);
        scroll.addView(root);
        setContentView(scroll);
    }

    private EditText field(String label, String key, String fallback, LinearLayout root) {
        TextView labelView = title(label, 15);
        root.addView(labelView);
        EditText edit = new EditText(this);
        edit.setText(AppSettings.getString(this, key, fallback));
        edit.setHint("Tap here and type");
        edit.setTextColor(Color.DKGRAY);
        edit.setHintTextColor(Color.GRAY);
        edit.setTextSize(18);
        edit.setSingleLine(true);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
        edit.setFocusable(true);
        edit.setFocusableInTouchMode(true);
        edit.setClickable(true);
        // No InputFilter is installed: @ and other prefix/header characters are accepted.
        edit.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                AppSettings.putString(MainActivity.this, key, s == null ? "" : s.toString());
            }
            public void afterTextChanged(Editable s) {}
        });
        edit.setOnClickListener(v -> {
            edit.requestFocus();
            InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.showSoftInput(edit, InputMethodManager.SHOW_IMPLICIT);
        });
        root.addView(edit, new LinearLayout.LayoutParams(-1, 64));
        return edit;
    }

    private void saveAllFields() {
        saveField("set_name", setName);
        saveField("prefix_code", prefixCode);
        saveField("header_name", headerName);
        saveField("txt_message", txtMessage);
        if (fileStatus != null) fileStatus.setText("Settings saved");
    }

    private void saveField(String key, EditText field) {
        if (field != null) AppSettings.putString(this, key, field.getText().toString());
    }

    private void cycleSpeed(String key) {
        String current = AppSettings.getString(this, key, "Medium");
        String next = current.equals("Slow") ? "Medium" : current.equals("Medium") ? "Fast" : "Slow";
        AppSettings.putString(this, key, next);
        if (fileStatus != null) fileStatus.setText(key + ": " + next);
    }

    private void pickTxt() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("text/plain");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_TXT);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_TXT || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        List<String> imported = new ArrayList<>();
        try (InputStream input = getContentResolver().openInputStream(uri);
             BufferedReader reader = input == null ? null : new BufferedReader(new InputStreamReader(input))) {
            if (reader != null) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String name = line.trim();
                    if (!name.isEmpty()) imported.add(name);
                }
            }
            names = imported;
            AppSettings.putNames(this, names);
            updateImportStatus();
        } catch (Exception error) {
            names.clear();
            AppSettings.putNames(this, names);
            if (fileStatus != null) fileStatus.setText("Could not read TXT file");
        }
    }

    private void updateImportStatus() {
        if (fileStatus == null) return;
        fileStatus.setText(names.isEmpty() ? "No TXT names imported" : names.size() + " person names imported");
    }

    private void showNames() {
        names = AppSettings.getNames(this);
        if (fileStatus == null) return;
        fileStatus.setText(names.isEmpty()
                ? "No TXT names imported"
                : names.size() + " names: " + TextUtils.join(", ", names));
    }
}
