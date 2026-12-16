package com.nixalonely.nixaxpro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class KeymapActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 22)
            setBackgroundColor(0xFF080808.toInt())
        }
        val title = TextView(this).apply {
            text = "EDIT KEYMAP"
            textSize = 24f
            setTextColor(-1)
            gravity = Gravity.CENTER
        }
        root.addView(title)
        val note = TextView(this).apply {
            text = "Atur titik sentuh dalam koordinat layar (0–100%). Contoh: tombol W untuk maju."
            textSize = 13f
            setTextColor(0xFFBBBBBB.toInt())
            setPadding(0, 16, 0, 16)
        }
        root.addView(note)
        val keyInput = EditText(this).apply {
            hint = "Tombol keyboard (contoh: W)"
            setSingleLine()
            setTextColor(-1)
            setHintTextColor(0xFF888888.toInt())
        }
        root.addView(keyInput)
        val xInput = EditText(this).apply {
            hint = "Posisi X (0 sampai 100)"
            inputType = 2
            setTextColor(-1)
            setHintTextColor(0xFF888888.toInt())
        }
        root.addView(xInput)
        val yInput = EditText(this).apply {
            hint = "Posisi Y (0 sampai 100)"
            inputType = 2
            setTextColor(-1)
            setHintTextColor(0xFF888888.toInt())
        }
        root.addView(yInput)
        val save = Button(this).apply {
            text = "SIMPAN PEMETAAN"
            setOnClickListener {
                val key = keyInput.text.toString().trim().uppercase()
                val x = xInput.text.toString().toFloatOrNull()
                val y = yInput.text.toString().toFloatOrNull()
                if (key.isEmpty() || x == null || y == null || x !in 0f..100f || y !in 0f..100f) {
                    AlertDialog.Builder(this@KeymapActivity)
                        .setMessage("Isi tombol dan koordinat X/Y antara 0–100.")
                        .setPositiveButton("OK", null).show()
                } else {
                    prefs.edit().putFloat("key_${key}_x", x / 100f)
                        .putFloat("key_${key}_y", y / 100f).apply()
                    AlertDialog.Builder(this@KeymapActivity)
                        .setMessage("Pemetaan $key disimpan pada X=$x%, Y=$y%.")
                        .setPositiveButton("OK", null).show()
                }
            }
        }
        root.addView(save)
        val back = Button(this).apply {
            text = "KEMBALI"
            setOnClickListener { finish() }
        }
        root.addView(back)
        setContentView(root)
    }
}
