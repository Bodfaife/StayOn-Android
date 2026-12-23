package com.stayon.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

object ScreenTimeoutController {
    fun restore(context: Context) {
        val prefs = context.getSharedPreferences("stayon", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("timeout_saved", false)) return

        if (Settings.System.canWrite(context)) {
            val original = prefs.getInt("original_timeout", 30000)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_OFF_TIMEOUT,
                original
            )
        }
        prefs.edit().putBoolean("timeout_saved", false).apply()
    }
}

class StopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        context.stopService(Intent(context, ScreenAwakeService::class.java))
        ScreenTimeoutController.restore(context)
        context.getSharedPreferences("stayon", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("active", false)
            .putBoolean("pending_enable", false)
            .apply()
    }
}
