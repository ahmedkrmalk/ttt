package com.wardiyati.plus

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
  private lateinit var web: WebView

  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    web = WebView(this)
    setContentView(web)
    web.settings.apply {
      javaScriptEnabled = true
      domStorageEnabled = true
      databaseEnabled = true
      mediaPlaybackRequiresUserGesture = false
      allowFileAccess = true
      allowContentAccess = true
    }
    web.webViewClient = WebViewClient()
    web.addJavascriptInterface(NativeBridge(), "WardiyatiNative")
    web.loadUrl("file:///android_asset/index.html")
    AlarmScheduler.scheduleAll(this)
  }

  inner class NativeBridge {
    @JavascriptInterface
    fun scheduleEvents(json: String): String {
      AlarmScheduler.saveEvents(this@MainActivity, json)
      AlarmScheduler.scheduleAll(this@MainActivity)
      return "scheduled"
    }

    @JavascriptInterface
    fun showNotification(msg: String, mode: String) {
      if (msg.contains("صل") && msg.contains("النبي")) return
      Notifier.post(this@MainActivity, "native_" + System.currentTimeMillis(), msg, "normal", mode)
    }

    @JavascriptInterface
    fun setSilent(v: Boolean) {
      SilentStore.setSilent(this@MainActivity, v)
      if (v) {
        try {
          stopService(Intent(this@MainActivity, AlertForegroundService::class.java))
        } catch (_: Exception) {
        }
        try {
          getSystemService(NotificationManager::class.java)?.cancelAll()
        } catch (_: Exception) {
        }
      }
    }

    @JavascriptInterface
    fun cancelAllAlerts() {
      AlarmScheduler.cancelAll(this@MainActivity)
    }

    @JavascriptInterface
    fun stopAlert() {
      try {
        stopService(Intent(this@MainActivity, AlertForegroundService::class.java))
      } catch (_: Exception) {
      }
      try {
        getSystemService(NotificationManager::class.java)?.cancelAll()
      } catch (_: Exception) {
      }
      try {
        val stopIntent = Intent("com.wardiyati.plus.STOP_ALARM_ACTIVITY").apply {
          setPackage(packageName)
        }
        sendBroadcast(stopIntent)
      } catch (_: Exception) {
      }
    }

    @JavascriptInterface
    fun openAlarmSettings() {
      try {
        startActivity(
          Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:$packageName")
          }
        )
      } catch (_: Exception) {
      }
    }

    @JavascriptInterface
    fun onAppReady() {
      AlarmScheduler.scheduleAll(this@MainActivity)
    }
  }

  override fun onResume() {
    super.onResume()
    AlarmScheduler.scheduleAll(this)
  }
}
