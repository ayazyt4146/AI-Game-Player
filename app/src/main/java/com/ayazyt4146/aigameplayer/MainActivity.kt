package com.ayazyt4146.aigameplayer

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(22), dp(24), dp(22), dp(24))
            setBackgroundColor(Color.rgb(245, 243, 252))
        }
        root.addView(TextView(this).apply {
            text = "🎮 AI Game Player"
            textSize = 27f; setTextColor(Color.rgb(55, 42, 120)); gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Oyun oynarken yanında duran AI oyun arkadaşın.\n\nBu ilk test sürümünde kayan balon ve demo sohbet bulunur."
            textSize = 16f; gravity = Gravity.CENTER; setPadding(0, dp(18), 0, dp(22))
        })
        root.addView(Button(this).apply {
            text = "Kayan AI balonunu başlat"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    Toast.makeText(this@MainActivity, "İzin verip uygulamaya geri dön.", Toast.LENGTH_LONG).show()
                } else {
                    val i = Intent(this@MainActivity, FloatingService::class.java)
                    if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
                    Toast.makeText(this@MainActivity, "AI balonu başlatıldı.", Toast.LENGTH_SHORT).show()
                }
            }
        })
        root.addView(Button(this).apply {
            text = "Balonu durdur"
            setOnClickListener { stopService(Intent(this@MainActivity, FloatingService::class.java)) }
        })
        setContentView(root)
    }
}