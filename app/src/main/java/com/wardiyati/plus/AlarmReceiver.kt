package com.wardiyati.plus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
  override fun onReceive(ctx: Context, intent: Intent?) {
    if (SilentStore.isSilent(ctx)) return
    val kind = intent?.getStringExtra("kind") ?: "normal"
    val title = intent?.getStringExtra("title") ?: ""
    val id = intent?.getStringExtra("id") ?: ""
    val repeatMs = intent?.getLongExtra("repeatMs", 0L) ?: 0L
    val mode = intent?.getStringExtra("mode") ?: "both"

    if (kind == "salawat") {
      val svc = Intent(ctx, AlertForegroundService::class.java).apply {
        action = AlertForegroundService.ACTION_PLAY_SALAWAT
      }
      try {
        ContextCompat.startForegroundService(ctx, svc)
      } catch (_: Exception) {
        try {
          ctx.startService(svc)
        } catch (_: Exception) {
        }
      }
      if (repeatMs > 0L) {
        val stored = AlarmScheduler.loadEvents(ctx).firstOrNull { it.id == id }
        if (stored != null) {
          val next = AlarmScheduler.nextSalawatAfter(ctx, stored, System.currentTimeMillis())
          if (next != null) {
            AlarmScheduler.scheduleOne(ctx, next)
          }
        }
      }
      return
    }

    val a = Intent(ctx, AlarmActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
      putExtra("title", title)
      putExtra("kind", kind)
      putExtra("mode", mode)
    }
    try {
      ctx.startActivity(a)
    } catch (_: Exception) {
    }
    Notifier.post(ctx, id, title, kind, mode)
  }
}
