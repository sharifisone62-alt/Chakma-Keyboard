package com.chakma.keyboard

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        layout.addView(TextView(this).apply {
            textSize = 18f
            text = "চাকমা কিবোর্ড চালু করার ধাপ:\n\n" +
                "১. নিচের প্রথম বোতামে চেপে \"Chakma Keyboard\" চালু করুন।\n" +
                "২. দ্বিতীয় বোতামে চেপে এটিকে বর্তমান কিবোর্ড বানান।\n" +
                "৩. যেকোনো অ্যাপে বাংলা লিখে \"বাংলা → চাকমা\" চাপুন।"
        })
        layout.addView(Button(this).apply {
            text = "১. কিবোর্ড চালু করুন"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "২. কিবোর্ড বেছে নিন"
            setOnClickListener {
                (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        })
        setContentView(layout)
    }
}
