package com.ardeme.aibot.ui

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ardeme.aibot.R
import com.ardeme.aibot.capture.ScreenCaptureService
import com.ardeme.aibot.input.ShizukuInputController
import com.ardeme.aibot.orchestrator.BotLoopService
import rikka.shizuku.Shizuku

/**
 * Minimal control panel: connect Shizuku, grant screen-capture, start/stop
 * the Stage 1-8 loop. No overlay/floating window in this scaffold — start
 * everything here, then switch to MLBB's custom lobby / vs-AI match; the
 * foreground services keep running in the background.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var inputController: ShizukuInputController

    private val shizukuPermissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        inputController = ShizukuInputController(this)

        findViewById<Button>(R.id.btnConnectShizuku).setOnClickListener {
            if (!inputController.isShizukuAvailable()) {
                statusText.text = getString(R.string.status_shizuku_not_running)
            } else if (!inputController.hasPermission()) {
                inputController.requestPermission(REQUEST_CODE_SHIZUKU)
            } else {
                inputController.bind()
                refreshStatus()
            }
        }

        findViewById<Button>(R.id.btnStartCapture).setOnClickListener {
            val manager = getSystemService(MediaProjectionManager::class.java)
            startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_CODE_CAPTURE)
        }

        findViewById<Button>(R.id.btnStartBot).setOnClickListener {
            startService(Intent(this, BotLoopService::class.java))
            refreshStatus()
        }

        findViewById<Button>(R.id.btnStopBot).setOnClickListener {
            stopService(Intent(this, BotLoopService::class.java))
            stopService(Intent(this, ScreenCaptureService::class.java))
            refreshStatus()
        }

        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        refreshStatus()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_CAPTURE && resultCode == Activity.RESULT_OK && data != null) {
            ScreenCaptureService.start(this, resultCode, data)
            refreshStatus()
        }
    }

    private fun refreshStatus() {
        val shizukuState = when {
            !inputController.isShizukuAvailable() -> getString(R.string.status_shizuku_not_running)
            !inputController.hasPermission() -> getString(R.string.status_shizuku_no_permission)
            else -> getString(R.string.status_shizuku_ready)
        }
        statusText.text = shizukuState
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
    }

    companion object {
        private const val REQUEST_CODE_SHIZUKU = 100
        private const val REQUEST_CODE_CAPTURE = 200
    }
}
