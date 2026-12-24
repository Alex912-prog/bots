package com.ardeme.aibot.input

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.util.concurrent.atomic.AtomicReference

/**
 * Stage 1 (touch half) + used by every later stage.
 *
 * Wraps Shizuku's user-service binding so the rest of the app can call
 * simple tap/swipe/drag methods without knowing anything about Binder,
 * AIDL, or Shizuku's permission model.
 *
 * Setup required on the phone (no root):
 *  1. Install the Shizuku app.
 *  2. Start Shizuku via wireless debugging (Android 11+) or once via adb.
 *  3. Launch this app and tap "Connect Shizuku" — it will ask for the
 *     Shizuku permission once.
 */
class ShizukuInputController(private val context: Context) {

    private val serviceRef = AtomicReference<IUserService?>(null)

    private val userServiceArgs = Shizuku.UserServiceArgs(
        ComponentName(context.packageName, UserService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("input")
        .debuggable(false)
        .version(1)

    private val connection = object : android.content.ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: android.os.IBinder?) {
            serviceRef.set(IUserService.Stub.asInterface(binder))
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            serviceRef.set(null)
        }
    }

    fun isShizukuAvailable(): Boolean = Shizuku.pingBinder()

    fun hasPermission(): Boolean {
        if (!isShizukuAvailable()) return false
        return Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }

    fun requestPermission(requestCode: Int) {
        if (isShizukuAvailable() && !hasPermission()) {
            Shizuku.requestPermission(requestCode)
        }
    }

    fun bind() {
        if (!hasPermission()) return
        Shizuku.bindUserService(userServiceArgs, connection)
    }

    fun unbind() {
        Shizuku.unbindUserService(userServiceArgs, connection, true)
        serviceRef.set(null)
    }

    fun isReady(): Boolean = serviceRef.get() != null

    fun tap(x: Int, y: Int) {
        serviceRef.get()?.tap(x, y)
    }

    fun swipe(x1: Int, y1: Int, x2: Int, y2: Int, durationMs: Int = 150) {
        serviceRef.get()?.swipe(x1, y1, x2, y2, durationMs)
    }

    fun dragPath(points: List<Pair<Int, Int>>, stepDelayMs: Int = 40) {
        if (points.size < 2) return
        val xs = points.map { it.first }.toIntArray()
        val ys = points.map { it.second }.toIntArray()
        serviceRef.get()?.dragPath(xs, ys, stepDelayMs)
    }

    fun keyEvent(keyCode: Int) {
        serviceRef.get()?.keyEvent(keyCode)
    }
}
