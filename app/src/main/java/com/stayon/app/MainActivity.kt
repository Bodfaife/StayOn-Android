package com.stayon.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.LinearLayout
import android.view.Gravity
import android.view.ViewGroup
import android.graphics.Color
import android.graphics.Typeface
import android.content.Context

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: Button
    private val prefs by lazy { getSharedPreferences("stayon", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    override fun onResume() {
        super.onResume()
        if (prefs.getBoolean("pending_enable", false) && Settings.System.canWrite(this)) {
            prefs.edit().putBoolean("pending_enable", false).apply()
            enableStayOn()
        }
        updateUi()
    }

    private fun render() {
        window.statusBarColor = Color.rgb(10, 15, 13)
        window.navigationBarColor = Color.rgb(10, 15, 13)
        val bg = Color.rgb(10, 15, 13)
        val mint = Color.rgb(124, 255, 160)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 36, 32, 36)
            setBackgroundColor(bg)
        }
        val brand = TextView(this).apply {
            text = "StayOn"
            textSize = 34f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Your screen. Always awake."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 42)
        }
        status = TextView(this).apply {
            textSize = 18f
            setTextColor(mint)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
        toggle = Button(this).apply {
            textSize = 17f
            isAllCaps = false
            setOnClickListener { toggleService() }
        }
        val note = TextView(this).apply {
            text = "When enabled, StayOn temporarily sets your screen timeout to its maximum and keeps the display awake. Your previous timeout is restored when you turn StayOn off."
            textSize = 13f
            setTextColor(Color.rgb(170, 180, 174))
            gravity = Gravity.CENTER
            setPadding(8, 30, 8, 0)
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, -2))
        root.addView(subtitle, LinearLayout.LayoutParams(-1, -2))
        root.addView(status, LinearLayout.LayoutParams(-1, -2))
        root.addView(toggle, LinearLayout.LayoutParams(-1, 58))
        root.addView(note, LinearLayout.LayoutParams(-1, -2))
        setContentView(root, ViewGroup.LayoutParams(-1, -1))
        updateUi()
    }

    private fun toggleService() {
        if (prefs.getBoolean("active", false)) {
            disableStayOn()
            return
        }

        if (!Settings.System.canWrite(this)) {
            prefs.edit().putBoolean("pending_enable", true).apply()
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }
        enableStayOn()
    }

    private fun enableStayOn() {
        if (!Settings.System.canWrite(this)) {
            updateUi()
            return
        }
        if (!prefs.getBoolean("timeout_saved", false)) {
            val original = Settings.System.getInt(
                contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                30000
            )
            prefs.edit()
                .putInt("original_timeout", original)
                .putBoolean("timeout_saved", true)
                .apply()
        }

        val changed = Settings.System.putInt(
            contentResolver,
            Settings.System.SCREEN_OFF_TIMEOUT,
            Int.MAX_VALUE
        )
        if (!changed) {
            status.text = "COULDN'T CHANGE SCREEN TIMEOUT"
            return
        }

        startForegroundService(Intent(this, ScreenAwakeService::class.java))
        prefs.edit().putBoolean("active", true).apply()
        updateUi()
    }

    private fun disableStayOn() {
        stopService(Intent(this, ScreenAwakeService::class.java))
        ScreenTimeoutController.restore(this)
        prefs.edit()
            .putBoolean("active", false)
            .putBoolean("pending_enable", false)
            .apply()
        updateUi()
    }

    private fun updateUi() {
        if (!::status.isInitialized || !::toggle.isInitialized) return
        val active = prefs.getBoolean("active", false)
        status.text = if (active) "SCREEN AWAKE IS ON" else "SCREEN AWAKE IS OFF"
        toggle.text = if (active) "Turn screen awake OFF" else "Keep screen awake ON"
    }
}
