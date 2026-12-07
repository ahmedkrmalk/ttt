package com.wardiyati.plus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AlarmActivity : AppCompatActivity() {
  private var player: MediaPlayer? = null
  private val stopReceiver = object : BroadcastReceiver() {
    override fun onReceive(c: Context?, i: Intent?) {
      stopAlert()
      finish()
    }
  }

  override fun onStart() {
    super.onStart()
    val filter = IntentFilter("com.wardiyati.plus.STOP_ALARM_ACTIVITY")
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      registerReceiver(stopReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("DEPRECATION")
      registerReceiver(stopReceiver, filter)
    }
  }

  override fun onStop() {
    try {
      unregisterReceiver(stopReceiver)
    } catch (_: Exception) {
    }
    super.onStop()
  }

  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
    }
    val title = intent.getStringExtra("title") ?: ""
    val kind = intent.getStringExtra("kind") ?: ""
    val mode = intent.getStringExtra("mode") ?: "both"

    val layout = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(48, 96, 48, 48)
    }
    layout.addView(TextView(this).apply {
      text = title
      textSize = 24f
    })
    layout.addView(Button(this).apply {
      text = "إيقاف"
      setOnClickListener {
        stopAlert()
        finish()
      }
    })
    setContentView(layout)

    if (kind == "adhan" && (mode == "both" || mode == "sound")) {
      try {
        player = MediaPlayer.create(this, R.raw.adhan)?.apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          start()
        }
      } catch (_: Exception) {
      }
    }

    if (mode == "both" || mode == "vibrate") {
      try {
        val pattern = longArrayOf(0, 300, 200, 300, 200, 500)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vm = getSystemService(VibratorManager::class.java)
          vm?.defaultVibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
          @Suppress("DEPRECATION")
          val vib = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib?.vibrate(VibrationEffect.createWaveform(pattern, -1))
          } else {
            @Suppress("DEPRECATION")
            vib?.vibrate(pattern, -1)
          }
        }
      } catch (_: Exception) {
      }
    }
  }

  private fun stopAlert() {
    try {
      player?.stop()
      player?.release()
      player = null
    } catch (_: Exception) {
    }
  }

  override fun onDestroy() {
    stopAlert()
    super.onDestroy()
  }
}
