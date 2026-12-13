package com.ayazyt4146.aigameplayer

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private val type get() = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val channel = "aigp"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(channel, "AI Game Player", NotificationManager.IMPORTANCE_LOW))
        }
        val stop = PendingIntent.getService(this, 1, Intent(this, FloatingService::class.java).setAction("STOP"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val nb = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channel) else Notification.Builder(this)
        val notification = nb.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("AI Game Player").setContentText("Kayan oyun arkadaşı açık").addAction(0, "Durdur", stop).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(10, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(10, notification)
        showBubble()
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") stopSelf()
        return START_NOT_STICKY
    }
    private fun showBubble() {
        val v = TextView(this).apply {
            text = "AI"; textSize = 17f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.rgb(105,75,220)) }
            setOnClickListener { showChat() }
        }
        val p = WindowManager.LayoutParams(dp(58), dp(58), type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START; x = dp(12); y = dp(180)
        }
        var sx=0f; var sy=0f; var ox=0; var oy=0
        v.setOnTouchListener { _, e ->
            when(e.action) {
                MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=p.x; oy=p.y; true }
                MotionEvent.ACTION_MOVE -> { p.x=ox+(e.rawX-sx).toInt(); p.y=oy+(e.rawY-sy).toInt(); wm.updateViewLayout(v,p); true }
                else -> false
            }
        }
        wm.addView(v,p); bubble=v
    }
    private fun showChat() {
        val input = EditText(this).apply { hint = "Oyunda neye yardım edeyim?" }
        AlertDialog.Builder(this).setTitle("AI Game Player — Demo")
            .setMessage("Bu test sürümünde gerçek AI bağlantısı henüz ekli değil. Demo cevapları: Önce oyundaki hedefi ve görev ipuçlarını kontrol et!")
            .setView(input).setPositiveButton("Gönder") { _, _ ->
                Toast.makeText(this, "Demo: Gerçek AI sunucusu sonraki sürümde bağlanacak.", Toast.LENGTH_LONG).show()
            }.setNegativeButton("Kapat", null).show()
    }
    override fun onDestroy() {
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble=null
        super.onDestroy()
    }
}