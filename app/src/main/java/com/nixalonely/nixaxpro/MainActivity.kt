package com.nixalonely.nixaxpro

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var usbStatus: TextView
    private var waitingForOverlayPermission = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildHome()
    }

    override fun onResume() {
        super.onResume()
        updateUsbStatus()
        if (waitingForOverlayPermission && Settings.canDrawOverlays(this)) {
            waitingForOverlayPermission = false
            val intent = Intent(this, FpsOverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
            else startService(intent)
        }
    }

    private fun buildHome() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(0xFF080808.toInt())
        }

        val brand = TextView(this).apply {
            text = "NIXA XPRO"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            letterSpacing = 0.12f
        }
        page.addView(brand, matchWrap())

        val byline = TextView(this).apply {
            text = "BY NIXALONELY"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFFAAAAAA.toInt())
            letterSpacing = 0.18f
        }
        page.addView(byline, matchWrap())

        usbStatus = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFFCCCCCC.toInt())
            setPadding(0, 24, 0, 24)
            gravity = Gravity.CENTER
        }
        page.addView(usbStatus, matchWrap())

        addMenuButton(page, "TAMBAH / PILIH GAME") { showInstalledGames() }
        addMenuButton(page, "GAME GRAPHICS CONTROL") {
            startActivity(Intent(this, GraphicsActivity::class.java))
        }
        addMenuButton(page, "FPS MONITOR • PC GAMING") { enableFpsOverlay() }
        addMenuButton(page, "MATIKAN FPS MONITOR") {
            stopService(Intent(this, FpsOverlayService::class.java))
            AlertDialog.Builder(this).setMessage("FPS Monitor dimatikan.")
                .setPositiveButton("OK", null).show()
        }
        addMenuButton(page, "EDIT KEYMAP") {
            startActivity(Intent(this, KeymapActivity::class.java))
        }
        addMenuButton(page, "PROFIL KEYMAP") { showProfiles() }
        addMenuButton(page, "PENGATURAN") {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        addMenuButton(page, "AKTIFKAN AKSESIBILITAS") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        val hint = TextView(this).apply {
            text = "Sambungkan mouse/keyboard melalui OTG. Izin Android akan diminta bila diperlukan."
            textSize = 12f
            setTextColor(0xFF777777.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 0)
        }
        page.addView(hint, matchWrap())
        setContentView(page)
        updateUsbStatus()
    }

    private fun addMenuButton(parent: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF242424.toInt())
            setOnClickListener { action() }
        }
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 58
        ).apply { topMargin = 10 }
        parent.addView(button, lp)
    }

    private fun enableFpsOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("Izin Overlay Dibutuhkan")
                .setMessage("Izinkan NIXA XPRO tampil di atas game agar FPS Monitor dapat muncul di kanan bawah.")
                .setPositiveButton("BUKA IZIN") { _, _ ->
                    waitingForOverlayPermission = true
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
                .setNegativeButton("BATAL", null)
                .show()
            return
        }
        val intent = Intent(this, FpsOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
        AlertDialog.Builder(this).setTitle("FPS Monitor")
            .setMessage("Overlay PC Gaming di kanan bawah telah dimulai. FPS game asli hanya dapat ditampilkan jika perangkat/game menyediakan datanya.")
            .setPositiveButton("OK", null).show()
    }

    private fun updateUsbStatus() {
        val manager = getSystemService(Context.USB_SERVICE) as UsbManager
        val devices = manager.deviceList.values
        usbStatus.text = if (devices.isEmpty()) {
            "MOUSE: BELUM TERDETEKSI     •     KEYBOARD: BELUM TERDETEKSI"
        } else {
            "PERANGKAT USB TERDETEKSI: ${devices.size}\n" +
                devices.joinToString("\n") { "${it.manufacturerName ?: "USB"} ${it.productName ?: "Device"}" }
        }
    }

    private fun showInstalledGames() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
        val labels = apps.map { pm.getApplicationLabel(it).toString() }.toTypedArray()
        if (labels.isEmpty()) {
            AlertDialog.Builder(this).setMessage("Tidak ada aplikasi yang dapat dijalankan.")
                .setPositiveButton("OK", null).show()
            return
        }
        AlertDialog.Builder(this).setTitle("Pilih Game")
            .setItems(labels) { _, which ->
                val app = apps[which]
                val launch = pm.getLaunchIntentForPackage(app.packageName)
                if (launch != null) startActivity(launch)
            }.setNegativeButton("Tutup", null).show()
    }

    private fun showProfiles() {
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val profile = prefs.getString("profile_name", "Default")
        AlertDialog.Builder(this).setTitle("Profil Keymap")
            .setMessage("Profil aktif: $profile\nBuka Edit Keymap untuk mengatur koordinat tombol.")
            .setPositiveButton("OK", null).show()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
