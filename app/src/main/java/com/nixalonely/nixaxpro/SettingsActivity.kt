package com.nixalonely.nixaxpro

import android.app.Activity
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFF080808.toInt())
        }
        val title = TextView(this).apply {
            text = "PENGATURAN"
            textSize = 24f
            setTextColor(-1)
        }
        root.addView(title)
        val label = TextView(this).apply {
            text = "Sensitivitas mouse: ${prefs.getInt("sensitivity", 50)}%"
            textSize = 16f
            setTextColor(-1)
            setPadding(0, 24, 0, 8)
        }
        root.addView(label)
        val seek = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("sensitivity", 50)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, value: Int, user: Boolean) {
                    label.text = "Sensitivitas mouse: $value%"
                    prefs.edit().putInt("sensitivity", value).apply()
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        root.addView(seek)
        val access = Button(this).apply {
            text = "BUKA PENGATURAN AKSESIBILITAS"
            setOnClickListener { startActivity(android.content.Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        root.addView(access)
        val back = Button(this).apply {
            text = "KEMBALI"
            setOnClickListener { finish() }
        }
        root.addView(back)
        setContentView(root)
    }
}
