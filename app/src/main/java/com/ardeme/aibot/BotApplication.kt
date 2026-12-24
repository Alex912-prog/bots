package com.ardeme.aibot

import android.app.Application
import rikka.shizuku.Shizuku

class BotApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Pre-warm the binder listener so ShizukuInputController.isShizukuAvailable()
        // is accurate as soon as MainActivity queries it.
        Shizuku.pingBinder()
    }
}
