package com.example.lab8

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.lab8.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var player: MediaPlayer? = null
    private var receiverRegistered = false

    private val tickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val elapsedMs = intent.getLongExtra(ChronometerService.EXTRA_ELAPSED, 0L)
            updateChronometer(elapsedMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.mp3Status.text = getString(R.string.mp3_status_stopped)
        binding.chronoTime.text = getString(R.string.chrono_time_default)

        binding.playButton.setOnClickListener {
            val currentPlayer = ensurePlayer()
            if (!currentPlayer.isPlaying) {
                currentPlayer.start()
                binding.mp3Status.text = getString(R.string.mp3_status_playing)
            }
        }

        binding.pauseButton.setOnClickListener {
            val currentPlayer = player
            if (currentPlayer?.isPlaying == true) {
                currentPlayer.pause()
                binding.mp3Status.text = getString(R.string.mp3_status_paused)
            }
        }

        binding.stopButton.setOnClickListener {
            stopPlayer()
        }

        binding.startServiceButton.setOnClickListener {
            val wasRunning = ChronometerService.isRunning
            val intent = Intent(this, ChronometerService::class.java).apply {
                action = ChronometerService.ACTION_START
            }
            startService(intent)
            if (!wasRunning) {
                updateChronometer(0L)
            }
        }

        binding.stopServiceButton.setOnClickListener {
            val intent = Intent(this, ChronometerService::class.java).apply {
                action = ChronometerService.ACTION_STOP
            }
            startService(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter(ChronometerService.ACTION_TICK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(tickReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(tickReceiver, filter)
        }
        receiverRegistered = true
        updateChronometer(ChronometerService.elapsedMs)
    }

    override fun onStop() {
        if (receiverRegistered) {
            unregisterReceiver(tickReceiver)
            receiverRegistered = false
        }
        super.onStop()
    }

    override fun onDestroy() {
        stopPlayer()
        super.onDestroy()
    }

    private fun ensurePlayer(): MediaPlayer {
        val existing = player
        if (existing != null) {
            return existing
        }
        val created = MediaPlayer.create(this, R.raw.sample)
        created.setOnCompletionListener {
            stopPlayer()
        }
        player = created
        return created
    }

    private fun stopPlayer() {
        player?.run {
            stop()
            release()
        }
        player = null
        binding.mp3Status.text = getString(R.string.mp3_status_stopped)
    }

    private fun updateChronometer(elapsedMs: Long) {
        val totalSeconds = elapsedMs / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val formatted = if (hours > 0) {
            String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        }
        binding.chronoTime.text = formatted
    }
}
