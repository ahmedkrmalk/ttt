package com.wardiyati.plus
import android.content.Context
object SilentStore{
  private fun prefs(c:Context) = c.getSharedPreferences("wardiyati_native", Context.MODE_PRIVATE)
  fun isSilent(c:Context) = prefs(c).getBoolean("silent", false)
  fun setSilent(c:Context, v:Boolean) = prefs(c).edit().putBoolean("silent", v).apply()
}
