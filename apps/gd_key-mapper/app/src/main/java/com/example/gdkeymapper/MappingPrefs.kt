package com.example.gdkeymapper

import android.content.Context
import android.content.SharedPreferences
import android.view.KeyEvent

class MappingPrefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("mappings", Context.MODE_PRIVATE)

    data class Binding(val actionType: Int, val x: Int, val y: Int, val duration: Long = 30L)

    companion object {
        const val ACTION_TAP = 1
        const val ACTION_LONG = 2
    }

    // Save one binding for a keycode (for simplicity allow multiple bindings by index, but here we save a single binding)
    fun saveBindingForKey(keycode: Int, binding: Binding) {
        val value = "${binding.actionType},${binding.x},${binding.y},${binding.duration}"
        prefs.edit().putString("key_$keycode", value).apply()
    }

    // Remove binding
    fun removeBindingForKey(keycode: Int) {
        prefs.edit().remove("key_$keycode").apply()
    }

    // Return a list (0 or 1) of bindings for a keycode
    fun getMappingsForKey(keycode: Int): List<Binding>? {
        val s = prefs.getString("key_$keycode", null) ?: return null
        val parts = s.split(",")
        if (parts.size < 3) return null
        val action = parts[0].toIntOrNull() ?: return null
        val x = parts[1].toIntOrNull() ?: return null
        val y = parts[2].toIntOrNull() ?: return null
        val dur = if (parts.size >= 4) parts[3].toLongOrNull() ?: 30L else 30L
        return listOf(Binding(action, x, y, dur))
    }

    fun consumeMappedKeys(): Boolean {
        return prefs.getBoolean("consume_keys", true)
    }

    fun setConsumeMappedKeys(value: Boolean) {
        prefs.edit().putBoolean("consume_keys", value).apply()
    }

    // convenience: default bindings for common PC jump keys (these are placeholders — you should calibrate)
    fun ensureDefaultPlaceholders(screenWidth: Int, screenHeight: Int) {
        // If no mapping for space, add placeholder center-bottom tap
        if (getMappingsForKey(KeyEvent.KEYCODE_SPACE) == null) {
            val x = screenWidth / 2
            val y = (screenHeight * 0.85).toInt()
            saveBindingForKey(KeyEvent.KEYCODE_SPACE, Binding(ACTION_TAP, x, y))
        }
        val keys = listOf(
            KeyEvent.KEYCODE_Z, KeyEvent.KEYCODE_X, KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_SHIFT_LEFT,
            KeyEvent.KEYCODE_SHIFT_RIGHT
        )
        keys.forEach { k ->
            if (getMappingsForKey(k) == null) {
                val x = screenWidth / 2
                val y = (screenHeight * 0.85).toInt()
                saveBindingForKey(k, Binding(ACTION_TAP, x, y))
            }
        }
    }
}
