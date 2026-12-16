package com.nixalonely.nixaxpro

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 13, 25)
    private val panel = Color.rgb(20, 29, 49)
    private val blue = Color.rgb(48, 125, 255)
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        build()
    }

    private fun build() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 28)
            setBackgroundColor(bg)
        }
        scroll.addView(root)
        setContentView(scroll)

        text("NIXA XPRO", 29f, Color.WHITE, true)
        text("BY NIXALONELY  •  GAMING CONTROL", 11f, blue, true)
        space(24)
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val game = prefs.getString("selected_game_name", "Belum ada game dipilih")
        text("GAME TERPILIH", 11f, Color.LTGRAY, true)
        text(game ?: "Belum ada game dipilih", 18f, Color.WHITE, true)
        space(12)
        button("PILIH GAME", true) { chooseGame() }
        space(20)
        text("CONTROL CENTER", 13f, blue, true)
        button("KEY MAPPING EDITOR", true) {
            startActivity(Intent(this, KeymapActivity::class.java))
        }
        button("CONTROL PROFILE & TEXTURE", false) {
            startActivity(Intent(this, GraphicsActivity::class.java))
        }
        button("MOUSE SETTINGS", false) {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        button("AKTIFKAN ACCESSIBILITY", false) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        space(20)
        text("STATUS", 13f, blue, true)
        text("Mode: No Root", 14f, Color.WHITE, false)
        text("Layanan keymapping membutuhkan Accessibility aktif.", 12f, Color.LTGRAY, false)
        text("NIXA XPRO • VERSION 1.0", 10f, Color.GRAY, false)
    }

    private fun chooseGame() {
        val launchable = packageManager.getInstalledApplications(0)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        val names = launchable.map { packageManager.getApplicationLabel(it).toString() }
        if (names.isEmpty()) return
        AlertDialog.Builder(this)
            .setTitle("Pilih Game")
            .setItems(names.toTypedArray()) { _, which ->
                val app = launchable[which]
                getSharedPreferences("nixa", MODE_PRIVATE).edit()
                    .putString("selected_game", app.packageName)
                    .putString("selected_game_name", names[which]).apply()
                build()
            }.show()
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) {
        root.addView(TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, 1)
            setPadding(2, 7, 2, 7)
        })
    }

    private fun button(value: String, primary: Boolean, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = value
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(if (primary) blue else panel))
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, 58).apply { bottomMargin = 9 })
    }

    private fun space(h: Int) {
        root.addView(View(this), LinearLayout.LayoutParams(1, h))
    }
}
