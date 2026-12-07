package com.wardiyati.plus
import android.content.BroadcastReceiver; import android.content.Context; import android.content.Intent
class BootReceiver: BroadcastReceiver(){ override fun onReceive(ctx:Context,i:Intent?){ AlarmScheduler.scheduleAll(ctx) } }
