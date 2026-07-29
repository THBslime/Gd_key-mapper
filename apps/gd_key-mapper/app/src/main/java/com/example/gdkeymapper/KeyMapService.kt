package com.example.gdkeymapper

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class KeyMapService : AccessibilityService() {

    private val prefs by lazy { MappingPrefs(this) } // small wrapper around SharedPreferences
    private val handler = Handler(mainLooper)

    override fun onServiceConnected() {
        super.onServiceConnected()
        // request key event filtering
        val info = serviceInfo
        info.flags = info.flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // not used
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        // Only act on key down
        if (event.action != KeyEvent.ACTION_DOWN) return false

        val keycode = event.keyCode

        // fetch mapping for this key
        val map = prefs.getMappingsForKey(keycode) ?: return false

        // Example mapping object: action name, x,y coords, duration
        map.forEach { binding ->
            when (binding.actionType) {
                MappingPrefs.ACTION_TAP -> performTap(binding.x, binding.y)
                MappingPrefs.ACTION_LONG -> performLongPress(binding.x, binding.y, binding.duration)
            }
        }

        // If configured to consume events, return true (prevents game from receiving)
        return prefs.consumeMappedKeys()
    }

    private fun performTap(x: Int, y: Int) {
        val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 30))
            .build()
        dispatchGesture(gesture, null, null)
    }

    private fun performLongPress(x: Int, y: Int, durationMs: Long) {
        val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {}
}