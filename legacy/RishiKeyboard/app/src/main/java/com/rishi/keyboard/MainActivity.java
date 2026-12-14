package com.rishi.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_TXT = 44;
    private TextView fileStatus;
    private EditText setName, headerName, prefixCode;
    private Spinner delaySpinner;
    private Spinner txtDelaySpinner;
    private List<String> names = new ArrayList<>();
    private int blue = Color.rgb(35, 62, 255);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
    }

    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(28, 24, 28, 28); return l; }
    private TextView title(String text, int size) { TextView t = new TextView(this); t.setText(text); t.setTextColor(blue); t.setTextSize(size); t.setPadding(0, 16, 0, 12); return t; }
    private Switch toggle(String label, String key, boolean fallback, LinearLayout root) { Switch s = new Switch(this); s.setText(label); s.setTextColor(blue); s.setTextSize(18); s.setChecked(AppSettings.getBoolean(this, key, fallback)); s.setPadding(0, 12, 0, 12); s.setOnCheckedChangeListener((button, checked) -> AppSettings.putBoolean(this, key, checked)); root.addView(s); return s; }
    private Button action(String text, View.OnClickListener click, LinearLayout root) { Button b = new Button(this); b.setText(text); b.setTextColor(blue); b.setOnClickListener(click); root.addView(b, new LinearLayout.LayoutParams(-1, 58)); return b; }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this); LinearLayout root = column();
        TextView heading = title("Ra-keyboard", 28); heading.setTextColor(Color.WHITE); heading.setBackgroundColor(Color.BLACK); heading.setGravity(Gravity.CENTER); root.addView(heading, new LinearLayout.LayoutParams(-1, 78));
        toggle("🔢  Number Row ON / OFF", "number_row", true, root);
        toggle("⌨️  Auto Typing ON / OFF", "auto_typing", true, root);
        toggle("📋  Paste ON / OFF", "paste_enabled", false, root);
        action("⌨️  AUTO TYPING SPEED", v -> cycleSpeed("auto_speed"), root);
        action("📋  PASTE SPEED", v -> cycleSpeed("paste_speed"), root);
        action("📄  IMPORT TXT FILE", v -> pickTxt(), root);
        action("📂  CHECK TXT FILE", v -> showNames(), root);
        action("🗑  REMOVE TXT FILE", v -> { names.clear(); AppSettings.putNames(this, names); fileStatus.setText("TXT file removed"); }, root);
        setName = field("SET NAME", AppSettings.getString(this, "set_name", ""), root); setName.setOnFocusChangeListener((v, has) -> { if (!has) saveSetName(); });
        action("SAVE SET NAME", v -> saveSetName(), root);
        prefixCode = field("PREFIX CODE", AppSettings.getString(this, "prefix_code", "@"), root); prefixCode.setOnFocusChangeListener((v, has) -> { if (!has) AppSettings.putString(this, "prefix_code", prefixCode.getText().toString()); });
        headerName = field("HEADER NAME", AppSettings.getString(this, "header_name", ""), root); headerName.setOnFocusChangeListener((v, has) -> { if (!has) AppSettings.putString(this, "header_name", headerName.getText().toString()); });
        toggle("📝  Show Header Above Keyboard", "show_header", true, root);
        toggle("📌  Header Before TXT Line", "header_before_line", true, root);
        toggle("🏷️  Name Before TXT Line", "name_before_txt", true, root);
        TextView txtDelayLabel = title("TXT REPLY DELAY (EACH PERSON)", 17); root.addView(txtDelayLabel);
        txtDelaySpinner = new Spinner(this); String[] txtDelays = {"10 seconds", "12 seconds", "15 seconds", "20 seconds", "25 seconds"}; txtDelaySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, txtDelays)); int savedTxtDelay = AppSettings.getInt(this, "txt_reply_delay", 10); int txtPos = savedTxtDelay <= 10 ? 0 : savedTxtDelay <= 12 ? 1 : savedTxtDelay <= 15 ? 2 : savedTxtDelay <= 20 ? 3 : 4; txtDelaySpinner.setSelection(txtPos); txtDelaySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() { public void onNothingSelected(android.widget.AdapterView<?> p) {} public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) { int[] seconds = {10, 12, 15, 20, 25}; AppSettings.putInt(MainActivity.this, "txt_reply_delay", seconds[pos]); }}); root.addView(txtDelaySpinner);
        TextView delayLabel = title("@ TAG REPLY DELAY", 17); root.addView(delayLabel);
        delaySpinner = new Spinner(this); String[] delays = {"3 seconds", "4 seconds", "5 seconds"}; delaySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, delays)); delaySpinner.setSelection(Math.max(0, Math.min(2, AppSettings.getInt(this, "tag_delay", 3) - 3))); delaySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() { public void onNothingSelected(android.widget.AdapterView<?> p) {} public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) { AppSettings.putInt(MainActivity.this, "tag_delay", pos + 3); }}); root.addView(delaySpinner);
        fileStatus = new TextView(this); fileStatus.setTextColor(Color.DKGRAY); fileStatus.setTextSize(14); fileStatus.setPadding(0, 16, 0, 16); root.addView(fileStatus);
        action("▶  RUN BUILT-IN RA-KEYBOARD WORKFLOW", v -> { showNames(); fileStatus.setText("Select persons in the keyboard and press TAG ALL to send after the selected delay"); }, root);
        scroll.addView(root); setContentView(scroll);
    }
    private EditText field(String label, String value, LinearLayout root) { TextView l = title(label, 15); root.addView(l); EditText e = new EditText(this); e.setText(value); e.setHint("Tap here and type"); e.setTextColor(Color.DKGRAY); e.setHintTextColor(Color.GRAY); e.setTextSize(18); e.setSingleLine(true); e.setFocusable(true); e.setFocusableInTouchMode(true); e.setClickable(true); e.setSelectAllOnFocus(false); e.setOnClickListener(v -> { e.requestFocus(); InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE); if (keyboard != null) keyboard.showSoftInput(e, InputMethodManager.SHOW_IMPLICIT); }); root.addView(e, new LinearLayout.LayoutParams(-1, 64)); return e; }
    private void saveSetName() { if (setName == null) return; String value = setName.getText().toString().trim(); AppSettings.putString(this, "set_name", value); if (fileStatus != null) fileStatus.setText(value.isEmpty() ? "Set name cleared" : "Set name saved: " + value); setName.clearFocus(); }
    private void cycleSpeed(String key) { String current = AppSettings.getString(this, key, "Medium"); String next = current.equals("Slow") ? "Medium" : current.equals("Medium") ? "Fast" : "Slow"; AppSettings.putString(this, key, next); fileStatus.setText(key + ": " + next); }
    private void pickTxt() { Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("text/plain"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(i, PICK_TXT); }
    @Override protected void onActivityResult(int request, int result, Intent data) { super.onActivityResult(request, result, data); if (request != PICK_TXT || result != RESULT_OK || data == null) return; try { InputStream in = getContentResolver().openInputStream(data.getData()); BufferedReader r = new BufferedReader(new InputStreamReader(in)); names.clear(); String line; while ((line = r.readLine()) != null) if (!line.trim().isEmpty()) names.add(line.trim()); r.close(); AppSettings.putNames(this, names); fileStatus.setText(names.size() + " person names imported"); } catch (Exception e) { fileStatus.setText("Could not read TXT file"); } }
    private void showNames() { names = AppSettings.getNames(this); fileStatus.setText(names.isEmpty() ? "No TXT names imported" : names.size() + " names: " + TextUtils.join(", ", names)); }
}