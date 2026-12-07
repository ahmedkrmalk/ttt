package com.wardiyati.plus
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
object Notifier{
  fun post(ctx:Context,id:String,title:String,kind:String,mode:String){
    if(kind=="salawat") return // NEVER notify for salawat
    if(SilentStore.isSilent(ctx)) return // SILENT: no notifications at all
    val nm=ctx.getSystemService(NotificationManager::class.java)
    val open=PendingIntent.getActivity(ctx, 1001, Intent(ctx,MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val full=PendingIntent.getActivity(ctx,1002,Intent(ctx,AlarmActivity::class.java).apply{putExtra("title",title);putExtra("kind",kind);putExtra("mode",mode)},PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    // STOP ACTION: "إيقاف التنبيه" button INSIDE the notification itself
    val stop=PendingIntent.getBroadcast(ctx, 1003, Intent(ctx,StopAlertReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val b=NotificationCompat.Builder(ctx,"wardiyati_alerts").setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("الورديات بلس").setContentText(title).setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_ALARM).setAutoCancel(true).setContentIntent(open).setFullScreenIntent(full,true)
      .addAction(android.R.drawable.ic_media_pause, "إيقاف التنبيه", stop)
    if(mode=="both"||mode=="sound") b.setSound(android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI)
    if(mode=="both"||mode=="vibrate") b.setVibrate(longArrayOf(250,150,250,150,400))
    nm.notify(id.hashCode(), b.build())
  }
}
