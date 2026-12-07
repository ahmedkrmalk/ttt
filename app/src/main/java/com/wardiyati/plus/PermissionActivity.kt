package com.wardiyati.plus
import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Permissions: NO attached message, requested ONCE on first install only.
 * - No explanatory text, no Toasts, no dialogs of our own — only the system permission screens.
 * - On first launch we run the 3 steps one by one. After that run, we set
 *   "perm_requested_once" and NEVER show this screen again (even if the user denied something).
 *   Re-installing the app resets it (fresh install = first launch again).
 */
class PermissionActivity: AppCompatActivity(){
  private var step = 0
  private lateinit var progress: TextView
  private lateinit var btn: Button
  private fun prefs() = getSharedPreferences("wardiyati_perm", Context.MODE_PRIVATE)
  private fun alreadyRequested() = prefs().getBoolean("perm_requested_once", false)
  private fun markRequested() = prefs().edit().putBoolean("perm_requested_once", true).apply()

  private val notifLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()){
    step = 1; showStep()
  }
  private val exactAlarmLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
    val am = getSystemService(AlarmManager::class.java)
    if(Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()){ step = 2; showStep() }
    // else: stay on this step — user must grant it, we do NOT auto-skip.
  }
  private val batteryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
    val pm = getSystemService(PowerManager::class.java)
    if(pm.isIgnoringBatteryOptimizations(packageName)) goMain()
    // else: stay on this step.
  }

  override fun onCreate(b:Bundle?){
    super.onCreate(b)
    // ONCE ONLY: if we already asked on first install, go straight in — no screen, no message.
    if(alreadyRequested()){ goMain(); return }
    val layout = LinearLayout(this).apply{ orientation = LinearLayout.VERTICAL; setPadding(48,96,48,48) }
    progress = TextView(this).apply{ text = "1 / 3"; textSize = 18f }
    btn = Button(this).apply{ text = "متابعة"; setOnClickListener{ doStep() } }
    layout.addView(progress); layout.addView(btn)
    setContentView(layout)
    showStep()
  }
  private fun showStep(){
    when(step){
      0 -> { progress.text = "1 / 3"; btn.text = "متابعة" }
      1 -> { progress.text = "2 / 3"; btn.text = "متابعة" }
      2 -> { progress.text = "3 / 3"; btn.text = "متابعة" }
    }
  }
  private fun doStep(){
    // Mark as requested the FIRST time we ask anything — this screen will never show again.
    markRequested()
    when(step){
      0 -> {
        if(Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED){
          notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else { step = 1; showStep() }
      }
      1 -> {
        if(Build.VERSION.SDK_INT >= 31){
          val am = getSystemService(AlarmManager::class.java)
          if(!am.canScheduleExactAlarms()){
            exactAlarmLauncher.launch(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{ data = Uri.parse("package:$packageName") })
            return
          }
        }
        step = 2; showStep()
      }
      2 -> {
        val pm = getSystemService(PowerManager::class.java)
        if(!pm.isIgnoringBatteryOptimizations(packageName)){
          batteryLauncher.launch(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply{ data = Uri.parse("package:$packageName") })
          return
        }
        goMain()
      }
    }
  }
  private fun goMain(){ startActivity(Intent(this, MainActivity::class.java)); finish() }
}
