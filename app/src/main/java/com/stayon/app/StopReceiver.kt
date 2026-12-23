package com.stayon.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class StopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        context.stopService(Intent(context, ScreenAwakeService::class.java))
        context.getSharedPreferences("stayon", Context.MODE_PRIVATE)
            .edit().putBoolean("active", false).apply()
    }
}
