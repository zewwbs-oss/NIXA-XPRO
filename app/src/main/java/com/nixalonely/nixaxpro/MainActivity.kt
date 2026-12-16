package com.nixalonely.nixaxpro

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 13, 20)
    private val panel = Color.rgb(22, 28, 40)
    private val blue = Color.rgb(35, 125, 255)
    private val muted = Color.rgb(155, 166, 185)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildHome()
    }

    private fun buildHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        root.addView(text("NIXA XPRO", 30, Color.WHITE, true))
        root.addView(text("BY NIXALONELY", 11, blue, true))
        root.addView(space(28))

        root.addView(section("KEYMAPPER CONTROL"))

        val status = if (Settings.Secure.getInt(
                contentResolver,
                Settings.Secure.ACCESSIBILITY_ENABLED, 0
            ) == 1
        ) "ACCESSIBILITY: CHECK SETTINGS"
        else "ACCESSIBILITY: NOT CHECKED"

        root.addView(card(status, muted))
        root.addView(space(18))

        addMenu(root, "SELECT GAME", "Pilih game yang ingin digunakan") {
            showInstalledGames()
        }

        addMenu(root, "KEY MAPPING", "Atur tombol keyboard dan posisi kontrol") {
            startActivity(Intent(this, KeymapActivity::class.java))
        }

        addMenu(root, "CONTROL PROFILE", "Lihat profil kontrol tersimpan") {
            showProfiles()
        }

        addMenu(root, "MOUSE SETTINGS", "Atur sensitivitas mouse") {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        addMenu(root, "ACTIVATION", "Buka pengaturan aksesibilitas Android") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        root.addView(space(28))
        root.addView(text(
            "Connect your mouse and keyboard using OTG.",
            12, muted, false
        ))
        root.addView(space(8))
        root.addView(text(
            "NIXA XPRO  •  BY NIXALONELY",
            10, muted, true
        ))

        setContentView(scroll)
    }

    private fun section(value: String): TextView =
        text(value, 13, blue, true).apply {
            setPadding(0, 0, 0, 12)
        }

    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean
    ) = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        gravity = Gravity.CENTER
        if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
    }

    private fun card(value: String, color: Int) =
        TextView(this).apply {
            text = value
            textSize = 12f
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(14, 16, 14, 16)
            setBackgroundColor(panel)
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    private fun addMenu(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 15, 18, 15)
            setBackgroundColor(panel)
            setOnClickListener { action() }
        }

        item.addView(text(title, 15, Color.WHITE, true))
        item.addView(space(5))
        item.addView(text(subtitle, 11, muted, false))

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 12
        }

        parent.addView(item, params)
    }

    private fun showInstalledGames() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val labels = apps.map {
            pm.getApplicationLabel(it).toString()
        }.toTypedArray()

        if (labels.isEmpty()) {
            AlertDialog.Builder(this)
                .setMessage("Tidak ada aplikasi yang dapat dijalankan.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("SELECT GAME")
            .setItems(labels) { _, which ->
                val app = apps[which]
                getSharedPreferences("nixa", MODE_PRIVATE)
                    .edit()
                    .putString("selected_game", app.packageName)
                    .putString("selected_game_name", labels[which])
                    .apply()

                AlertDialog.Builder(this)
                    .setMessage("${labels[which]} dipilih. Profil game tersimpan.")
                    .setPositiveButton("OK", null)
                    .show()
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun showProfiles() {
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val game = prefs.getString("selected_game_name", "Belum ada game")
        val profile = prefs.getString("profile_name", "Default")

        AlertDialog.Builder(this)
            .setTitle("CONTROL PROFILE")
            .setMessage("Game: $game\nProfil: $profile")
            .setPositiveButton("OK", null)
            .show()
    }
}
