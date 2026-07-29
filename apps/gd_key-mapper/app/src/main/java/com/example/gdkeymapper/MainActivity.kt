package com.example.gdkeymapper

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // keep UI minimal — create programmatically or use a simple layout
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btn_enable_accessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Enable 'GD Key Mapper Service' in Accessibility", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btn_request_overlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(intent)
            } else {
                Toast.makeText(this, "Overlay permission already granted", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btn_calibrate_jump).setOnClickListener {
            val i = Intent(this, CalibrationActivity::class.java)
            i.putExtra(CalibrationActivity.EXTRA_ACTION_KEY, "jump")
            startActivity(i)
        }

        // open a page where user can edit mappings (not fully built here)
        findViewById<Button>(R.id.btn_mappings).setOnClickListener {
            startActivity(Intent(this, MappingEditorActivity::class.java))
        }
    }
}