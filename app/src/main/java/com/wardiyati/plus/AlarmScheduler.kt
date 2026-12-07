package com.wardiyati.plus

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import java.util.Calendar

object AlarmScheduler {
  const val PREF = "wardiyati_native"
  const val KEY_EVENTS = "events_json"

  fun saveEvents(ctx: Context, json: String) {
    ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_EVENTS, json)
      .apply()
  }

  fun loadEvents(ctx: Context): List<AlertEvent> {
    val raw = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
      .getString(KEY_EVENTS, "[]") ?: "[]"
    return parseEvents(raw)
  }

  fun scheduleAll(ctx: Context) {
    val am = ctx.getSystemService(AlarmManager::class.java) ?: return
    val now = System.currentTimeMillis()
    for (ev in loadEvents(ctx)) {
      if (ev.at <= now) continue
      val pi = pending(ctx, ev)
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms()) {
          am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi)
        } else {
          am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi)
        }
      } catch (_: SecurityException) {
        try {
          am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi)
        } catch (_: Exception) {
        }
      }
    }
    try {
      ContextCompat.startForegroundService(ctx, Intent(ctx, AlertForegroundService::class.java))
    } catch (_: Exception) {
    }
  }

  fun cancelAll(ctx: Context) {
    val am = ctx.getSystemService(AlarmManager::class.java)
    for (ev in loadEvents(ctx)) {
      try {
        am?.cancel(pending(ctx, ev))
      } catch (_: Exception) {
      }
    }
    try {
      ctx.getSystemService(NotificationManager::class.java)?.cancelAll()
    } catch (_: Exception) {
    }
  }

  fun scheduleOne(ctx: Context, ev: AlertEvent) {
    val am = ctx.getSystemService(AlarmManager::class.java) ?: return
    val pi = pending(ctx, ev)
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms()) {
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi)
      } else {
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi)
      }
    } catch (_: SecurityException) {
      try {
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ev.at, pi)
      } catch (_: Exception) {
      }
    }
  }

  private fun pending(ctx: Context, ev: AlertEvent): PendingIntent {
    val intent = Intent(ctx, AlarmReceiver::class.java).apply {
      action = "com.wardiyati.plus.ALARM"
      putExtra("id", ev.id)
      putExtra("title", ev.title)
      putExtra("kind", ev.kind)
      putExtra("repeatMs", ev.repeatMs)
      putExtra("mode", ev.mode)
      putExtra("windowIndex", ev.windowIndex)
      putExtra("windows", ev.windows?.toString())
      putExtra("wall", ev.wall?.toString())
    }
    return PendingIntent.getBroadcast(
      ctx,
      ev.id.hashCode(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }

  fun nextSalawatAfter(ctx: Context, ev: AlertEvent, now: Long): AlertEvent? {
    val windows = ev.windows
    if (windows != null && windows.length() > 0 && ev.repeatMs > 0L) {
      for (i in 0 until windows.length()) {
        val w = windows.getJSONObject(i)
        val s = w.optLong("start")
        val e = w.optLong("end")
        if (now < e) {
          val first = if (now < s) s else s + ((now - s) / ev.repeatMs + 1) * ev.repeatMs
          if (first < e) return ev.copy(at = first, windowIndex = i)
        }
      }
      return null
    }
    if (ev.repeatMs <= 0L) return null
    val cal = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val anchor = cal.timeInMillis
    return ev.copy(at = anchor + ((now - anchor) / ev.repeatMs + 1) * ev.repeatMs)
  }
}
