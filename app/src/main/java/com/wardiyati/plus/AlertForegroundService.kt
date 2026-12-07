package com.wardiyati.plus

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat

class AlertForegroundService : Service() {
  companion object {
    const val ACTION_PLAY_SALAWAT = "play_salawat"
  }

  private var player: MediaPlayer? = null
  private var wl: PowerManager.WakeLock? = null

  override fun onBind(i: Intent?): IBinder? = null

  private fun buildServiceNotification(): Notification {
    return NotificationCompat.Builder(this, "wardiyati_foreground")
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle("الورديات بلس")
      .setContentText("التنبيهات شغالة في الخلفية")
      .setOngoing(true)
      .build()
  }

  private fun startInForeground(isMediaPlayback: Boolean) {
    val notif = buildServiceNotification()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      val type = if (isMediaPlayback) {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
      } else {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
      }
      startForeground(1, notif, type)
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val type = if (isMediaPlayback) {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
      } else {
        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
      }
      startForeground(1, notif, type)
    } else {
      startForeground(1, notif)
    }
  }

  override fun onCreate() {
    super.onCreate()
    startInForeground(false)
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == "STOP") {
      releaseMediaAndLock()
      stopSelf()
      return START_NOT_STICKY
    }
    if (intent?.action == ACTION_PLAY_SALAWAT) {
      startInForeground(true)
      if (!SilentStore.isSilent(this)) {
        playSalawat()
      }
    } else {
      startInForeground(false)
    }
    return START_STICKY
  }

  private fun playSalawat() {
    try {
      val pm = getSystemService(PowerManager::class.java)
      wl?.let { if (it.isHeld) it.release() }
      wl = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Wardiyati:Salawat")?.apply {
        acquire(20000L)
      }
      player?.release()
      player = MediaPlayer.create(this, R.raw.salawat)?.apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        setOnCompletionListener { mp ->
          try {
            mp.release()
          } catch (_: Exception) {
          }
          if (player === mp) player = null
          releaseWakeLockSafe()
        }
        setOnErrorListener { mp, _, _ ->
          try {
            mp.release()
          } catch (_: Exception) {
          }
          if (player === mp) player = null
          releaseWakeLockSafe()
          true
        }
        start()
      }
    } catch (_: Exception) {
      releaseWakeLockSafe()
    }
  }

  private fun releaseWakeLockSafe() {
    try {
      wl?.let { if (it.isHeld) it.release() }
      wl = null
    } catch (_: Exception) {
    }
  }

  private fun releaseMediaAndLock() {
    try {
      player?.stop()
    } catch (_: Exception) {
    }
    try {
      player?.release()
    } catch (_: Exception) {
    }
    player = null
    releaseWakeLockSafe()
  }

  override fun onDestroy() {
    releaseMediaAndLock()
    super.onDestroy()
  }
}
