package com.nixalonely.nixaxpro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Starter input service. It deliberately does not inject gestures yet:
 * key-to-touch mapping requires a calibrated game-specific profile and
 * must be tested with the target Android version/device.
 */
class NixaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* No event data collected. */ }

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return false
        val prefs = getSharedPreferences("nixa", MODE_PRIVATE)
        val key = KeyEvent.keyCodeToString(event.keyCode)
            .removePrefix("KEYCODE_")
        val x = prefs.getFloat("key_${key}_x", -1f)
        val y = prefs.getFloat("key_${key}_y", -1f)
        if (x < 0f || y < 0f) return false

        // Placeholder: dispatchGesture needs calibrated pixel coordinates and
        // game-specific press/release behavior. Avoid sending unsafe blind taps.
        return false
    }
}
