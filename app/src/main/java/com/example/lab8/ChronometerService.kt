package com.example.lab8

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock

class ChronometerService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var startTime = 0L

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) {
                return
            }
            val elapsed = SystemClock.elapsedRealtime() - startTime
            elapsedMs = elapsed
            sendTick(elapsed)
            handler.postDelayed(this, TICK_INTERVAL_MS)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startTimer()
            ACTION_STOP -> stopTimer()
            else -> startTimer()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(tickRunnable)
        isRunning = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startTimer() {
        if (isRunning) {
            return
        }
        isRunning = true
        elapsedMs = 0L
        startTime = SystemClock.elapsedRealtime()
        sendTick(0L)
        handler.post(tickRunnable)
    }

    private fun stopTimer() {
        if (!isRunning) {
            elapsedMs = 0L
            sendTick(0L)
            stopSelf()
            return
        }
        isRunning = false
        handler.removeCallbacks(tickRunnable)
        elapsedMs = 0L
        sendTick(0L)
        stopSelf()
    }

    private fun sendTick(elapsed: Long) {
        val broadcast = Intent(ACTION_TICK).apply {
            putExtra(EXTRA_ELAPSED, elapsed)
        }
        sendBroadcast(broadcast)
    }

    companion object {
        const val ACTION_START = "com.example.lab8.action.START"
        const val ACTION_STOP = "com.example.lab8.action.STOP"
        const val ACTION_TICK = "com.example.lab8.action.TICK"
        const val EXTRA_ELAPSED = "com.example.lab8.extra.ELAPSED"
        private const val TICK_INTERVAL_MS = 1_000L

        @Volatile
        var isRunning: Boolean = false

        @Volatile
        var elapsedMs: Long = 0L
    }
}
