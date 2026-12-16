package com.nixalonely.nixaxpro

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.widget.*

class KeymapActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("nixa", MODE_PRIVATE) }
    private lateinit var canvas: FrameLayout
    private val keys = listOf("W", "A", "S", "D", "SPACE", "SHIFT", "E", "Q", "R", "F")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9,13,25)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16,16,16,16)
            setBackgroundColor(Color.rgb(9,13,25))
        }
        root.addView(TextView(this).apply {
            text = "NIXA XPRO  /  KEY MAPPING"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(0,10,0,16)
        })
        root.addView(TextView(this).apply {
            text = "Pilih tombol lalu geser ke posisi kontrol game."
            setTextColor(Color.LTGRAY)
        })
        canvas = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(25,34,53))
        }
        root.addView(canvas, LinearLayout.LayoutParams(-1,0,1f).apply {
            topMargin = 14; bottomMargin = 14
        })
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val save = Button(this).apply {
            text = "SIMPAN"
            setOnClickListener { Toast.makeText(this@KeymapActivity,"Layout tersimpan",Toast.LENGTH_SHORT).show(); finish() }
        }
        val add = Button(this).apply {
            text = "TAMBAH TOMBOL"
            setOnClickListener { addKey() }
        }
        row.addView(add, LinearLayout.LayoutParams(0,58,1f))
        row.addView(save, LinearLayout.LayoutParams(0,58,1f))
        root.addView(row)
        setContentView(root)
        keys.take(4).forEach { addKey(it) }
    }

    private fun addKey() {
        val existing = keys.filter { prefs.getFloat("key_${it}_x", -1f) < 0f }
        val next = existing.firstOrNull() ?: "BTN${canvas.childCount+1}"
        addKey(next)
    }

    private fun addKey(key: String) {
        val b = TextView(this).apply {
            text = key
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(42,105,220))
            elevation = 8f
            val savedX = prefs.getFloat("key_${key}_x", -1f)
            val savedY = prefs.getFloat("key_${key}_y", -1f)
            setOnTouchListener { v, e ->
                val lp = v.layoutParams as FrameLayout.LayoutParams
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> true
                    MotionEvent.ACTION_MOVE -> {
                        lp.leftMargin = (e.rawX - v.width/2).toInt().coerceIn(0, canvas.width-v.width)
                        lp.topMargin = (e.rawY - v.height/2).toInt().coerceIn(0, canvas.height-v.height)
                        v.layoutParams = lp
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        prefs.edit()
                            .putFloat("key_${key}_x", lp.leftMargin.toFloat()/canvas.width.coerceAtLeast(1))
                            .putFloat("key_${key}_y", lp.topMargin.toFloat()/canvas.height.coerceAtLeast(1))
                            .apply()
                        true
                    }
                    else -> true
                }
            }
        }
        val lp = FrameLayout.LayoutParams(62,62)
        if (savedPosition(key) != null) {
            val p = savedPosition(key)!!
            lp.leftMargin = (p.first*canvas.width).toInt()
            lp.topMargin = (p.second*canvas.height).toInt()
        } else {
            lp.leftMargin = (canvas.childCount%4)*75
            lp.topMargin = (canvas.childCount/4)*75
        }
        canvas.addView(b, lp)
    }

    private fun savedPosition(key: String): Pair<Float,Float>? {
        val x = prefs.getFloat("key_${key}_x",-1f)
        val y = prefs.getFloat("key_${key}_y",-1f)
        return if (x < 0 || y < 0) null else Pair(x,y)
    }
}
