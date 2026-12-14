package com.ra.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var list: LinearLayout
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

        refreshList()
    }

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
