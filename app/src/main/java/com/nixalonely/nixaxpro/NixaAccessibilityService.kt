package com.nixalonely.nixaxpro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class NixaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.repeatCount > 0) return false
        val key = KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_")
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val x = prefs.getFloat("key_${key}_x", -1f)
        val y = prefs.getFloat("key_${key}_y", -1f)
        if (x < 0f || y < 0f) return false
        if (event.action == KeyEvent.ACTION_DOWN) {
            val dm = resources.displayMetrics
            val path = Path().apply { moveTo(x*dm.widthPixels, y*dm.heightPixels) }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path,0,70))
                .build()
            dispatchGesture(gesture,null,null)
            return true
        }
        return false
    }
}
