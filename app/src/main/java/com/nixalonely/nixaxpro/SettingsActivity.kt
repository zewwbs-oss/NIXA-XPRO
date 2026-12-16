package com.nixalonely.nixaxpro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val p = getSharedPreferences("nixa", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20,24,20,20)
            setBackgroundColor(Color.rgb(9,13,25))
        }
        root.addView(TextView(this).apply {
            text = "MOUSE SETTINGS"
            textSize = 23f
            setTextColor(Color.WHITE)
        })
        fun slider(label: String, key: String) {
            root.addView(TextView(this).apply {
                text = label
                setTextColor(Color.LTGRAY)
                textSize = 14f
            })
            val seek = SeekBar(this).apply {
                max = 200
                progress = p.getInt(key,100)
                setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, v: Int, user: Boolean) {
                        if(user) p.edit().putInt(key,v).apply()
                    }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            }
            root.addView(seek)
        }
        slider("Horizontal Sensitivity","sensitivity_x")
        slider("Vertical Sensitivity","sensitivity_y")
        root.addView(TextView(this).apply {
            text = "Pengaturan sensitivitas disimpan sebagai profil. Efek pada mouse-look bergantung pada dukungan input game."
            setTextColor(Color.GRAY)
            textSize = 12f
        })
        setContentView(root)
    }
}
