package com.chakma.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

class ChakmaKeyboardService : InputMethodService() {

    private lateinit var translator: Translator
    private lateinit var keysContainer: LinearLayout
    private lateinit var autoBtn: Button
    private var page = 0
    private var autoMode = false

    private val pages: List<List<List<String>>> = listOf(
        listOf(
            "ক খ গ ঘ ঙ চ ছ জ ঝ ঞ",
            "ট ঠ ড ঢ ণ ত থ দ ধ ন",
            "প ফ ব ভ ম য র ল শ ষ",
            "স হ ড় ঢ় য় ৎ ং ঃ ঁ ্"
        ).map { it.split(" ") },
        listOf(
            "অ আ ই ঈ উ ঊ ঋ এ ঐ ও ঔ",
            "া ি ী ু ূ ৃ ে ৈ ো ৌ",
            "১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯ ০",
            "। , ? ! . - ' \" ( )"
        ).map { it.split(" ") },
        listOf(
            "q w e r t y u i o p",
            "a s d f g h j k l",
            "z x c v b n m",
            "1 2 3 4 5 6 7 8 9 0"
        ).map { it.split(" ") }
    )

    override fun onCreate() {
        super.onCreate()
        translator = Translator.fromAssets(this)
    }

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#ECEFF1"))
            setPadding(dp(3), dp(3), dp(3), dp(3))
        }

        val toolbar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        autoBtn = key("স্বয়ংক্রিয়: বন্ধ", 2f, "#CFD8DC") {
            autoMode = !autoMode
            refreshAutoBtn()
        }
        val convertBtn = key("বাংলা → চাকমা", 2f, "#2E7D32") { convertAll() }
        convertBtn.setTextColor(Color.WHITE)
        toolbar.addView(autoBtn)
        toolbar.addView(convertBtn)
        root.addView(toolbar)

        keysContainer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(keysContainer)

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key("⌨", 1.2f, "#CFD8DC") {
            page = (page + 1) % pages.size
            renderKeys()
        })
        bottom.addView(key("স্পেস", 4f, "#FFFFFF") { type(" ") })
        bottom.addView(key("⌫", 1.3f, "#CFD8DC") {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        })
        bottom.addView(key("↵", 1.3f, "#CFD8DC") {
            if (autoMode) convertAll()
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        })
        root.addView(bottom)

        renderKeys()
        refreshAutoBtn()
        return root
    }

    private fun renderKeys() {
        keysContainer.removeAllViews()
        for (row in pages[page]) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (k in row) {
                val c = k.first()
                val combining = k.length == 1 &&
                    (c.category == CharCategory.NON_SPACING_MARK ||
                        c.category == CharCategory.COMBINING_SPACING_MARK)
                val label = if (combining) "◌$k" else k
                line.addView(key(label, 1f, "#FFFFFF") { type(k) })
            }
            keysContainer.addView(line)
        }
    }

    private fun refreshAutoBtn() {
        autoBtn.text = if (autoMode) "স্বয়ংক্রিয়: চালু" else "স্বয়ংক্রিয়: বন্ধ"
        autoBtn.background = bg(if (autoMode) "#A5D6A7" else "#CFD8DC")
    }

    private fun type(s: String) {
        currentInputConnection?.commitText(s, 1)
        if (autoMode && s.length == 1 && s[0] in "।?!") convertAll()
    }

    private fun convertAll() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(1000, 0)?.toString() ?: return
        if (before.isEmpty()) return
        val out = translator.translate(before)
        if (out == before) return
        ic.beginBatchEdit()
        ic.deleteSurroundingText(before.length, 0)
        ic.commitText(out, 1)
        ic.endBatchEdit()
    }

    private fun key(label: String, weight: Float, color: String, onClick: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 17f
            isAllCaps = false
            typeface = Typeface.DEFAULT
            setTextColor(Color.BLACK)
            background = bg(color)
            minHeight = 0
            minimumHeight = 0
            setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, dp(48), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener { onClick() }
        }

    private fun bg(color: String) = GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = dp(6).toFloat()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
