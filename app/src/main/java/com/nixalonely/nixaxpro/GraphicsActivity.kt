package com.nixalonely.nixaxpro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class GraphicsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("nixa_graphics", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFF080808.toInt())
        }
        root.addView(TextView(this).apply {
            text = "GAME GRAPHICS PROFILE"; textSize = 23f
            gravity = Gravity.CENTER; setTextColor(-1)
        })
        root.addView(TextView(this).apply {
            text = "Simpan rekomendasi grafik per game. Tanpa root, NIXA XPRO tidak dapat memaksa semua game mengubah grafik internal."
            textSize = 13f; setTextColor(0xFFBBBBBB.toInt()); setPadding(0, 14, 0, 18)
        })
        val game = android.widget.EditText(this).apply {
            hint = "Nama game (contoh: Mobile Legends)"; setSingleLine()
            setTextColor(-1); setHintTextColor(0xFF888888.toInt())
            setText(prefs.getString("game_name", "") ?: "")
        }
        root.addView(game)
        val presets = arrayOf("Smooth / FPS", "Balanced", "HD", "Ultra HD", "Custom")
        val presetButton = Button(this).apply {
            text = "Pilih preset grafik"
            setOnClickListener {
                AlertDialog.Builder(this@GraphicsActivity).setTitle("Pilih preset")
                    .setItems(presets) { _, which ->
                        prefs.edit().putInt("preset", which).apply()
                        text = "Preset: ${presets[which]}"
                        applyPreset(which)
                    }.show()
            }
        }
        root.addView(presetButton)
        addSlider(root, "Target FPS", "target_fps", 30, 120, 60, " FPS")
        addSlider(root, "Resolusi (skala)", "resolution", 1, 3, 2, " / 3")
        addSlider(root, "Kualitas tekstur", "texture", 1, 3, 2, " / 3")
        addSlider(root, "Efek / bayangan", "effects", 0, 3, 1, " / 3")
        root.addView(Button(this).apply {
            text = "SIMPAN PROFIL"
            setOnClickListener {
                prefs.edit().putString("game_name", game.text.toString().trim()).apply()
                AlertDialog.Builder(this@GraphicsActivity)
                    .setMessage("Profil tersimpan. Terapkan pengaturan yang didukung melalui menu grafik di dalam game.")
                    .setPositiveButton("OK", null).show()
            }
        })
        root.addView(Button(this).apply { text = "KEMBALI"; setOnClickListener { finish() } })
        setContentView(root)
    }

    private fun addSlider(parent: LinearLayout, label: String, key: String, min: Int, max: Int, fallback: Int, suffix: String) {
        val value = prefs.getInt(key, fallback).coerceIn(min, max)
        val text = TextView(this).apply {
            this.text = "$label: $value$suffix"; textSize = 15f
            setTextColor(-1); setPadding(0, 15, 0, 2)
        }
        parent.addView(text)
        parent.addView(SeekBar(this).apply {
            this.max = max - min; progress = value - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val current = progress + min
                    text.text = "$label: $current$suffix"
                    prefs.edit().putInt(key, current).apply()
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        })
    }

    private fun applyPreset(which: Int) {
        val values = when (which) {
            0 -> intArrayOf(90, 1, 1, 0)
            1 -> intArrayOf(60, 2, 2, 1)
            2 -> intArrayOf(60, 3, 3, 2)
            3 -> intArrayOf(30, 3, 3, 3)
            else -> return
        }
        prefs.edit().putInt("target_fps", values[0]).putInt("resolution", values[1])
            .putInt("texture", values[2]).putInt("effects", values[3]).apply()
    }
}
