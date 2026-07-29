package com.example.gdkeymapper

import android.content.Intent
import android.graphics.PixelFormat
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CalibrationActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ACTION_KEY = "action_key" // optional human label
        const val EXTRA_TARGET_KEYCODE = "target_keycode" // int keycode to bind (if absent, defaults to SPACE)
    }

    private lateinit var wm: WindowManager
    private lateinit var overlay: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        // create a full-screen transparent overlay that captures the next touch
        overlay = object : View(this) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                if (event.action == MotionEvent.ACTION_DOWN) {
                    val x = event.rawX.toInt()
                    val y = event.rawY.toInt()

                    val keycode = intent.getIntExtra(EXTRA_TARGET_KEYCODE, android.view.KeyEvent.KEYCODE_SPACE)
                    val prefs = MappingPrefs(this@CalibrationActivity)
                    // store single tap binding for the requested keycode
                    prefs.saveBindingForKey(keycode, MappingPrefs.Binding(MappingPrefs.ACTION_TAP, x, y, 30L))

                    // feedback and close
                    AlertDialog.Builder(this@CalibrationActivity)
                        .setTitle("Saved")
                        .setMessage("Saved binding for keycode $keycode at ($x,$y).")
                        .setPositiveButton("OK") { _, _ -> finish() }
                        .setOnDismissListener { finish() }
                        .show()
                }
                return true
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(overlay, params)

        setContentView(R.layout.activity_calibration)
        findViewById<TextView>(R.id.text_instructions).text = "Tap the in-game button now. Overlay will capture coordinates."
        findViewById<Button>(R.id.btn_cancel).setOnClickListener { finish() }
    }

    override fun onDestroy() {
        try { wm.removeView(overlay) } catch (e: Throwable) {}
        super.onDestroy()
    }
}
