package com.ra.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView

class RaKeyboardService : InputMethodService() {

    private enum class Mode { LETTERS, SYMBOLS }

    private var mode = Mode.LETTERS
    private var shift = false
    private var capsLock = false
    private var dark = true
    private var lastShiftTap = 0L

    private lateinit var root: LinearLayout
    private lateinit var stripScroll: HorizontalScrollView
    private lateinit var strip: LinearLayout
    private val handler = Handler(Looper.getMainLooper())

    private val letterRows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    private val symbolRows = listOf("1234567890", "@#\$%&-+()/", "*\"':;!?")
    private val domains = listOf("gmail.com", "yahoo.com", "outlook.com", "hotmail.com", "icloud.com", "proton.me")

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(6), dp(4), dp(6))
        }
        render()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        mode = Mode.LETTERS
        shift = false
        capsLock = false
        if (::root.isInitialized) render()
    }

    // ---------------------------------------------------------------- UI

    private fun render() {
        root.removeAllViews()
        root.setBackgroundColor(if (dark) Color.parseColor("#1E1E24") else Color.parseColor("#E8E8EE"))

        root.addView(nameHeader())

        stripScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            visibility = View.GONE
        }
        strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        stripScroll.addView(strip)
        root.addView(stripScroll)

        val rows = if (mode == Mode.LETTERS) letterRows else symbolRows

        root.addView(keyRow(rows[0].map { charKey(it) }))
        root.addView(keyRow(rows[1].map { charKey(it) }, sidePadding = if (mode == Mode.LETTERS) 0.5f else 0f))

        val third = mutableListOf<View>()
        if (mode == Mode.LETTERS) {
            third += actionKey(if (capsLock) "⇪" else "⇧", 1.5f, highlight = shift || capsLock) { onShift() }
        }
        third += rows[2].map { charKey(it) }
        third += repeatingKey("⌫", 1.5f) { backspace() }
        root.addView(keyRow(third))

        val bottom = listOf(
            actionKey(if (mode == Mode.LETTERS) "?123" else "ABC", 1.3f) {
                mode = if (mode == Mode.LETTERS) Mode.SYMBOLS else Mode.LETTERS
                render()
            },
            actionKey(if (dark) "☀" else "☾", 1f) { dark = !dark; render() },
            charKeyText(",", 0.8f),
            actionKey("@", 1f, highlight = true) { commit("@") },
            actionKey("Ra", 3f) { onSpace() },
            charKeyText(".", 0.8f),
            actionKey("↵", 1.3f) { onEnter() }
        )
        root.addView(keyRow(bottom))

        refreshStrip()
    }

    /** Top header: the first two saved @names (NAME 1 / NAME 2). Tap one to type its text. */
    private fun nameHeader(): View {
        val saved = ShortcutStore.load(this).entries.toList()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, dp(2), 0, dp(4))
        }
        for (i in 0..1) {
            val entry = saved.getOrNull(i)
            val shownName = if (entry != null) "@" + ShortcutStore.displayName(this, entry.key) else ""
            box.addView(TextView(this).apply {
                text = if (entry != null) "NAME ${i + 1}: $shownName" else "HERE NAME ${i + 1}:"
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(if (dark) Color.WHITE else Color.parseColor("#1E1E24"))
                setPadding(dp(8), dp(4), dp(8), dp(4))
                if (entry != null) setOnClickListener { commit(shownName + "\n" + entry.value) }
            })
        }
        return box
    }

    // ------------------------------------------------- @ suggestion strip

    /** Looks at the text before the cursor and shows the right chips for an "@..." token. */
    private fun refreshStrip() {
        if (!::strip.isInitialized) return
        strip.removeAllViews()

        val before = currentInputConnection?.getTextBeforeCursor(60, 0)?.toString() ?: ""
        val m = Regex("(\\S*)@(\\w*)$").find(before)
        if (m == null) {
            stripScroll.visibility = View.GONE
            return
        }

        val word = m.groupValues[1]
        val typed = m.groupValues[2]
        val token = "@$typed"
        val chips = mutableListOf<Pair<String, () -> Unit>>()

        if (word.isNotEmpty()) {
            // looks like an email: name@...  -> domain suggestions
            domains.filter { it.startsWith(typed, ignoreCase = true) }.forEach { d ->
                chips += d to { replaceToken(token, "@$d") }
            }
        } else {
            // @ at start of a word -> shortcuts (+ text tools when nothing typed yet)
            ShortcutStore.load(this).filter { it.key.startsWith(typed, ignoreCase = true) }.forEach { (k, v) ->
                chips += "@$k" to { replaceToken(token, v) }
            }
            if (typed.isEmpty()) {
                chips += toolChips(token)
            }
        }

        if (chips.isEmpty()) {
            stripScroll.visibility = View.GONE
            return
        }
        chips.forEach { (label, action) -> strip.addView(chip(label, action)) }
        stripScroll.visibility = View.VISIBLE
    }

    private fun toolChips(token: String): List<Pair<String, () -> Unit>> {
        fun tool(label: String, action: () -> Unit) = label to {
            currentInputConnection?.deleteSurroundingText(token.length, 0)
            action()
            refreshStrip()
        }
        return listOf(
            tool("Copy") { copyText() },
            tool("Paste") { pasteText() },
            tool("Cut") { copyText(); val (_, sel) = target(); replaceTarget("", sel) },
            tool("Select all") { currentInputConnection?.performContextMenuAction(android.R.id.selectAll) },
            tool("UPPER") { transform { it.uppercase() } },
            tool("lower") { transform { it.lowercase() } },
            tool("Title Case") { transform { s ->
                s.split(" ").joinToString(" ") { w -> w.lowercase().replaceFirstChar { c -> c.uppercase() } }
            } },
            tool("Clear") { val (_, sel) = target(); replaceTarget("", sel) }
        )
    }

    private fun chip(label: String, onClick: () -> Unit): TextView {
        val bg = GradientDrawable().apply {
            cornerRadius = dp(16).toFloat()
            setColor(if (dark) Color.parseColor("#3A3A55") else Color.parseColor("#D6D2F5"))
        }
        return TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(if (dark) Color.WHITE else Color.parseColor("#1E1E24"))
            setPadding(dp(14), dp(6), dp(14), dp(6))
            background = bg
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(3), dp(2), dp(3), dp(6)) }
            setOnClickListener { onClick() }
        }
    }

    private fun replaceToken(token: String, replacement: String) {
        currentInputConnection?.deleteSurroundingText(token.length, 0)
        commit(replacement)
    }

    // ----------------------------------------------------- text helpers

    /** Returns (text, isSelection): the selected text, or the whole field if nothing is selected. */
    private fun target(): Pair<String, Boolean> {
        val ic = currentInputConnection ?: return "" to false
        val sel = ic.getSelectedText(0)
        if (!sel.isNullOrEmpty()) return sel.toString() to true
        val b = ic.getTextBeforeCursor(100000, 0) ?: ""
        val a = ic.getTextAfterCursor(100000, 0) ?: ""
        return (b.toString() + a.toString()) to false
    }

    private fun replaceTarget(newText: String, isSelection: Boolean) {
        val ic = currentInputConnection ?: return
        if (!isSelection) {
            val b = ic.getTextBeforeCursor(100000, 0)?.length ?: 0
            val a = ic.getTextAfterCursor(100000, 0)?.length ?: 0
            ic.deleteSurroundingText(b, a)
        }
        ic.commitText(newText, 1)
    }

    private fun transform(f: (String) -> String) {
        val (text, sel) = target()
        if (text.isNotEmpty()) replaceTarget(f(text), sel)
    }

    private fun copyText() {
        val (text, _) = target()
        if (text.isEmpty()) return
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Ra Keyboard", text))
    }

    private fun pasteText() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()
        if (!text.isNullOrEmpty()) currentInputConnection?.commitText(text, 1)
    }

    // ------------------------------------------------------- key actions

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
        refreshStrip()
    }

    private fun backspace() {
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        handler.postDelayed({ refreshStrip() }, 30)
    }

    /** Space key: if the text ends with an "@name" that matches a shortcut, expand it. */
    private fun onSpace() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(60, 0)?.toString() ?: ""
        val m = Regex("(?:^|\\s)@(\\w+)$").find(before)
        if (m != null) {
            val name = m.groupValues[1].lowercase()
            val value = ShortcutStore.load(this)[name]
            if (value != null) {
                ic.deleteSurroundingText(name.length + 1, 0)
                commit("$value ")
                return
            }
        }
        commit(" ")
    }

    private fun onShift() {
        val now = System.currentTimeMillis()
        if (now - lastShiftTap < 400) {
            capsLock = !capsLock
            shift = capsLock
        } else {
            shift = !shift
            if (!shift) capsLock = false
        }
        lastShiftTap = now
        render()
    }

    private fun onEnter() {
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        if (action != null && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            currentInputConnection?.performEditorAction(action)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
        handler.postDelayed({ refreshStrip() }, 30)
    }

    // ------------------------------------------------------- key views

    private fun charKey(c: Char): View = charKeyText(c.toString(), 1f)

    private fun charKeyText(label: String, weight: Float): View {
        val shown = if (mode == Mode.LETTERS && (shift || capsLock)) label.uppercase() else label
        return makeKey(shown, weight, false).apply {
            setOnClickListener {
                if (shift && !capsLock) {
                    shift = false
                    commit(shown)
                    render()
                } else {
                    commit(shown)
                }
            }
        }
    }

    private fun actionKey(label: String, weight: Float, highlight: Boolean = false, onClick: () -> Unit): View =
        makeKey(label, weight, true, highlight).apply { setOnClickListener { onClick() } }

    private fun repeatingKey(label: String, weight: Float, action: () -> Unit): View {
        val key = makeKey(label, weight, true)
        val repeater = object : Runnable {
            override fun run() {
                action()
                handler.postDelayed(this, 60)
            }
        }
        key.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    action()
                    handler.postDelayed(repeater, 400)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    handler.removeCallbacks(repeater)
                }
            }
            true
        }
        return key
    }

    private fun makeKey(label: String, weight: Float, special: Boolean, highlight: Boolean = false): TextView {
        val normal = when {
            highlight -> Color.parseColor("#6C5CE7")
            special -> if (dark) Color.parseColor("#3A3A44") else Color.parseColor("#C9C9D4")
            else -> if (dark) Color.parseColor("#2C2C34") else Color.parseColor("#FFFFFF")
        }
        val pressed = Color.parseColor("#8E7CFF")

        fun shape(color: Int) = GradientDrawable().apply {
            cornerRadius = dp(8).toFloat()
            setColor(color)
        }

        val states = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), shape(pressed))
            addState(intArrayOf(), shape(normal))
        }

        return TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (special) 16f else 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (dark || highlight) Color.WHITE else Color.parseColor("#1E1E24"))
            background = states
            layoutParams = LinearLayout.LayoutParams(0, dp(48), weight).apply {
                setMargins(dp(3), dp(4), dp(3), dp(4))
            }
        }
    }

    private fun keyRow(keys: List<View>, sidePadding: Float = 0f): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            if (sidePadding > 0f) addView(spacer(sidePadding))
            keys.forEach { addView(it) }
            if (sidePadding > 0f) addView(spacer(sidePadding))
        }

    private fun spacer(weight: Float) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(0, 1, weight)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
