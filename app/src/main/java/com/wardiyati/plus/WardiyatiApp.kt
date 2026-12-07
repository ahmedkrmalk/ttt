package com.wardiyati.plus
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
class WardiyatiApp: Application(){
  override fun onCreate(){ super.onCreate()
    val nm=getSystemService(NotificationManager::class.java)
    // Salawat has NO channel / NO notification by design (sound only).
    nm.createNotificationChannel(NotificationChannel("wardiyati_alerts","تنبيهات الورديات",NotificationManager.IMPORTANCE_HIGH).apply{ enableVibration(true) })
    nm.createNotificationChannel(NotificationChannel("wardiyati_foreground","خدمة الخلفية",NotificationManager.IMPORTANCE_LOW))
  }
}
