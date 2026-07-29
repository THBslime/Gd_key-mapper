package com.example.gdkeymapper

import android.os.Bundle
import android.view.KeyEvent
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MappingEditorActivity : AppCompatActivity() {
    private lateinit var prefs: MappingPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mapping_editor)
        prefs = MappingPrefs(this)

        val consumeSwitch = findViewById<Switch>(R.id.switch_consume)
        consumeSwitch.isChecked = prefs.consumeMappedKeys()
        consumeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.setConsumeMappedKeys(isChecked)
        }

        val txtList = findViewById<TextView>(R.id.text_mappings)
        val btnRefresh = findViewById<Button>(R.id.btn_refresh)
        val btnClear = findViewById<Button>(R.id.btn_clear)

        fun refresh() {
            val sb = StringBuilder()
            // display handful of common keycodes and their mapping
            val keys = listOf(KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_Z, KeyEvent.KEYCODE_X,
                KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_ENTER)
            keys.forEach {
                val m = prefs.getMappingsForKey(it)
                sb.append("Key $it -> ${m?.joinToString("; ") ?: "none"}\n")
            }
            txtList.text = sb.toString()
        }

        btnRefresh.setOnClickListener { refresh() }
        btnClear.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear defaults")
                .setMessage("Clear placeholder mappings for common keys?")
                .setPositiveButton("Yes") { _, _ ->
                    val keys = listOf(KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_Z, KeyEvent.KEYCODE_X,
                        KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_ENTER)
                    keys.forEach { prefs.removeBindingForKey(it) }
                    refresh()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        refresh()
    }
}
