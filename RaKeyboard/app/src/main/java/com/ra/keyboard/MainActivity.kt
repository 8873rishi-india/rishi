package com.ra.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class MainActivity : AppCompatActivity() {

    private lateinit var list: LinearLayout
    private lateinit var status: TextView

    /** .txt file with one person name per line -> used by AUTO TXT / TAG ALL / NAME 1-2 lines. */
    private val pickNames = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@registerForActivityResult
        try {
            val names = contentResolver.openInputStream(uri)?.bufferedReader()?.use { r ->
                r.readLines().map { it.trim() }.filter { it.isNotEmpty() }
            } ?: emptyList()
            AppSettings.putNames(this, names)
            status.text = "${names.size} person names imported"
        } catch (e: Exception) {
            status.text = "Could not read TXT file"
        }
    }
    private lateinit var etName: EditText
    private lateinit var etValue: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnCancel: Button

    /** Key of the shortcut being edited, or null when adding a new one. */
    private var editingKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnEnable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        findViewById<Button>(R.id.btnChoose).setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        list = findViewById(R.id.listShortcuts)
        etName = findViewById(R.id.etName)
        etValue = findViewById(R.id.etValue)
        btnAdd = findViewById(R.id.btnAdd)
        btnCancel = findViewById(R.id.btnCancel)

        // .txt file chunkar uska text shortcut ke text mein bharna; naam file ke naam se suggest hota hai
        val pickTxt = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            try {
                val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                if (text.isBlank()) {
                    Toast.makeText(this, "File khali hai", Toast.LENGTH_SHORT).show()
                    return@registerForActivityResult
                }
                etValue.setText(text.take(20000))
                if (etName.text.isNullOrBlank()) {
                    contentResolver.query(uri, null, null, null, null)?.use { c ->
                        val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (i >= 0 && c.moveToFirst()) {
                            etName.setText(c.getString(i).substringBeforeLast('.'))
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this, "File padh nahi payi", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btnImport).setOnClickListener {
            pickTxt.launch(arrayOf("text/plain"))
        }

        btnAdd.setOnClickListener { saveShortcut() }
        btnCancel.setOnClickListener { stopEditing() }

        buildSettings(findViewById(R.id.settingsContainer))
        refreshList()
    }

    // ------------------------------------------------------------ keyboard settings

    private fun settingsTitle(text: String, size: Float = 16f) = TextView(this).apply {
        this.text = text
        textSize = size
        setPadding(0, dp(12), 0, dp(4))
    }

    private fun switchRow(root: LinearLayout, label: String, key: String, fallback: Boolean) {
        root.addView(SwitchCompat(this).apply {
            text = label
            textSize = 16f
            isChecked = AppSettings.getBoolean(this@MainActivity, key, fallback)
            setPadding(0, dp(8), 0, dp(8))
            setOnCheckedChangeListener { _, checked -> AppSettings.putBoolean(this@MainActivity, key, checked) }
        })
    }

    private fun buttonRow(root: LinearLayout, label: String, onClick: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            setOnClickListener { onClick() }
        })
    }

    private fun fieldRow(root: LinearLayout, label: String, key: String, fallback: String): EditText {
        root.addView(settingsTitle(label, 14f))
        val field = EditText(this).apply {
            setText(AppSettings.getString(this@MainActivity, key, fallback))
            hint = "Yahan type karein"
            setSingleLine(true)
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
                override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    AppSettings.putString(this@MainActivity, key, s?.toString() ?: "")
                }
            })
        }
        root.addView(field)
        return field
    }

    private fun spinnerRow(root: LinearLayout, label: String, key: String, values: List<Int>, fallback: Int) {
        root.addView(settingsTitle(label))
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            values.map { if (it == 1) "1 second" else "$it seconds" }
        )
        val saved = AppSettings.getInt(this, key, fallback)
        spinner.setSelection(values.indexOf(saved).takeIf { it >= 0 } ?: values.indexOf(fallback))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                AppSettings.putInt(this@MainActivity, key, values[pos])
            }
        }
        root.addView(spinner)
    }

    private fun cycleSpeed(key: String, name: String) {
        val next = when (AppSettings.getString(this, key, "Medium")) {
            "Slow" -> "Medium"
            "Medium" -> "Fast"
            else -> "Slow"
        }
        AppSettings.putString(this, key, next)
        status.text = "$name: $next"
    }

    private fun showNames() {
        val names = AppSettings.getNames(this)
        status.text = if (names.isEmpty()) "No TXT names imported" else "${names.size} names: ${names.joinToString(", ")}"
    }

    private fun buildSettings(root: LinearLayout) {
        root.addView(settingsTitle("Keyboard settings", 18f).apply { setTypeface(typeface, android.graphics.Typeface.BOLD) })

        switchRow(root, "🔢  Number Row ON / OFF", "number_row", true)
        switchRow(root, "⌨️  Auto Typing ON / OFF", "auto_typing", true)
        switchRow(root, "📋  Paste ON / OFF", "paste_enabled", false)

        buttonRow(root, "⌨️  AUTO TYPING SPEED") { cycleSpeed("auto_speed", "Auto typing speed") }
        buttonRow(root, "📋  PASTE SPEED") { cycleSpeed("paste_speed", "Paste speed") }
        buttonRow(root, "📄  IMPORT TXT FILE (names)") { pickNames.launch(arrayOf("text/plain")) }
        buttonRow(root, "📂  CHECK TXT FILE") { showNames() }
        buttonRow(root, "🗑  REMOVE TXT FILE") {
            AppSettings.putNames(this, emptyList())
            status.text = "TXT file removed"
        }

        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(status)

        fieldRow(root, "SET NAME", "set_name", "")
        buttonRow(root, "SAVE SET NAME") {
            val value = AppSettings.getString(this, "set_name", "").trim()
            AppSettings.putString(this, "set_name", value)
            status.text = if (value.isEmpty()) "Set name cleared" else "Set name saved: $value"
        }
        fieldRow(root, "PREFIX CODE", "prefix_code", "@")
        fieldRow(root, "HEADER NAME", "header_name", "")

        switchRow(root, "📝  Show Header Above Keyboard", "show_header", true)
        switchRow(root, "📌  Header Before TXT Line", "header_before_line", true)
        switchRow(root, "🏷️  Name Before TXT Line", "name_before_txt", true)

        spinnerRow(root, "TXT REPLY DELAY (EACH PERSON)", "txt_reply_delay", listOf(1, 2, 3, 5, 10), 3)
        spinnerRow(root, "@ TAG REPLY DELAY", "tag_delay", listOf(3, 4, 5), 3)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    /** Adds a new shortcut, or saves the changes when one is being edited. */
    private fun saveShortcut() {
        val rawName = etName.text.toString().trim().removePrefix("@")
        val name = ShortcutStore.normalizeName(rawName)
        val value = etValue.text.toString()
        if (name.isEmpty() || value.isEmpty()) {
            Toast.makeText(this, "Naam aur text dono bharein", Toast.LENGTH_SHORT).show()
            return
        }

        val old = ShortcutStore.load(this)
        val oldKey = editingKey
        val map: LinkedHashMap<String, String>

        if (oldKey != null && oldKey != name && old.containsKey(name)) {
            Toast.makeText(this, "Is naam ka shortcut pehle se hai", Toast.LENGTH_SHORT).show()
            return
        }

        if (oldKey != null && old.containsKey(oldKey)) {
            // same position mein rakhte hain taaki NAME 1 / NAME 2 ka order na badle
            map = LinkedHashMap()
            old.forEach { (k, v) ->
                if (k == oldKey) map[name] = value else map[k] = v
            }
        } else {
            map = old
            map[name] = value
        }

        ShortcutStore.save(this, map)
        ShortcutStore.setDisplayName(this, name, rawName)
        Toast.makeText(this, "Save ho gaya", Toast.LENGTH_SHORT).show()
        stopEditing()
    }

    private fun startEditing(key: String, value: String) {
        editingKey = key
        etName.setText(ShortcutStore.displayName(this, key))
        etValue.setText(value)
        btnAdd.text = getString(R.string.shortcut_save)
        btnCancel.visibility = View.VISIBLE
        etValue.requestFocus()
    }

    private fun stopEditing() {
        editingKey = null
        etName.text.clear()
        etValue.text.clear()
        btnAdd.text = getString(R.string.shortcut_add)
        btnCancel.visibility = View.GONE
        refreshList()
    }

    private fun refreshList() {
        list.removeAllViews()
        val map = ShortcutStore.load(this)
        map.forEach { (key, value) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            val preview = if (value.length > 60) value.take(60) + "…" else value
            val label = TextView(this).apply {
                text = "@" + ShortcutStore.displayName(this@MainActivity, key) + "  →  " + preview.replace("\n", " ")
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            val edit = Button(this).apply {
                text = getString(R.string.shortcut_edit)
                setOnClickListener { startEditing(key, value) }
            }
            val del = Button(this).apply {
                text = "✕"
                setOnClickListener {
                    val m = ShortcutStore.load(this@MainActivity)
                    m.remove(key)
                    ShortcutStore.save(this@MainActivity, m)
                    if (editingKey == key) stopEditing() else refreshList()
                }
            }
            row.addView(label)
            row.addView(edit)
            row.addView(del)
            list.addView(row)
        }
    }
}
