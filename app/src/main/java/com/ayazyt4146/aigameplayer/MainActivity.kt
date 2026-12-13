package com.ayazyt4146.aigameplayer

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("aigp", MODE_PRIVATE) }
    private lateinit var groqKeyInput: EditText
    private lateinit var gameInput: EditText
    private lateinit var chatInput: EditText
    private lateinit var output: TextView
    private lateinit var status: TextView
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(value: String) = TextView(this).apply { text=value; textSize=15f; setTextColor(Color.rgb(45,42,58)); setPadding(0,dp(12),0,dp(5)) }
    private fun edit(h: String, value: String = "") = EditText(this).apply {
        hint=h; setText(value); textSize=15f; isSingleLine=true; setPadding(dp(12),dp(10),dp(12),dp(10))
        background=android.graphics.drawable.GradientDrawable().apply { setColor(Color.WHITE); cornerRadius=dp(12).toFloat(); setStroke(dp(1),Color.rgb(220,216,235)) }
    }
    private fun button(t: String, action: () -> Unit) = Button(this).apply { text=t; setOnClickListener { action() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(18),dp(20),dp(28)); setBackgroundColor(Color.rgb(246,244,251)) }
        val scroll=ScrollView(this).apply { addView(root) }
        root.addView(TextView(this).apply { text="🎮 AI Game Player"; textSize=28f; gravity=Gravity.CENTER; setTextColor(Color.rgb(74,52,160)); setPadding(0,dp(8),0,dp(4)) })
        root.addView(TextView(this).apply { text="Oyun arkadaşını bağla, oyununu tanıt ve oynarken yardım al."; textSize=14f; gravity=Gravity.CENTER; setTextColor(Color.DKGRAY); setPadding(0,0,0,dp(12)) })
        root.addView(label("Groq API Key"))
        groqKeyInput=edit("gsk_... anahtarını buraya gir",prefs.getString("groq_key","") ?: "").apply { inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD }
        root.addView(groqKeyInput)
        root.addView(label("Google Play oyun bağlantısı"))
        gameInput=edit("https://play.google.com/store/apps/details?id=...",prefs.getString("game","") ?: ""); root.addView(gameInput)
        root.addView(button("Groq API Key kaydet") { saveSettings(); say("Groq anahtarı bu cihazda kaydedildi.") })
        root.addView(button("Groq bağlantısını test et") { saveSettings(); testGroq() })
        status=TextView(this).apply { text="Groq: henüz test edilmedi"; textSize=14f; setTextColor(Color.GRAY); setPadding(0,dp(6),0,dp(6)) }; root.addView(status)
        root.addView(label("Oyun arkadaşını aç"))
        root.addView(button("Kayan AI balonunu başlat") { startBubble() })
        root.addView(button("Kayan balonu durdur") { stopService(Intent(this, FloatingService::class.java)); say("Balon durduruldu.") })
        root.addView(label("AI ile sohbet"))
        output=TextView(this).apply { text="Groq bağlantısını kurduktan sonra oyun hakkında soru sorabilirsin."; textSize=15f; setTextColor(Color.rgb(45,42,58)); setPadding(dp(12),dp(12),dp(12),dp(12)); background=android.graphics.drawable.GradientDrawable().apply { setColor(Color.WHITE); cornerRadius=dp(12).toFloat() } }; root.addView(output)
        chatInput=edit("Örn. Bu oyunda ilk görevim ne?"); chatInput.isSingleLine=false; chatInput.minLines=2; root.addView(chatInput)
        root.addView(button("AI'ya gönder") { sendChat() })
        root.addView(TextView(this).apply { text="Groq API Key doğrudan bu cihazdan Groq'a gönderilir; ayrı AI sunucusu gerekmez. Anahtarı paylaşma: uygulama verilerini inceleyebilen biri anahtara erişebilir. Oyun bağlantısı yalnızca bağlamdır; videolar otomatik izlenmez, ekran henüz analiz edilmez ve her oyun otomatik kontrol edilemez."; textSize=12f; setTextColor(Color.GRAY); setPadding(0,dp(16),0,0) })
        setContentView(scroll)
    }
    private fun saveSettings() { prefs.edit().putString("groq_key",groqKeyInput.text.toString().trim()).putString("game",gameInput.text.toString().trim()).apply() }
    private fun groqKey()=prefs.getString("groq_key","")?.trim() ?: ""
    private fun testGroq() {
        if (!groqKey().startsWith("gsk_")) { status.text="Geçerli Groq API Key gir (gsk_ ile başlar)."; return }
        status.text="Groq bağlantısı deneniyor…"
        thread {
            val messages=org.json.JSONArray().put(JSONObject().put("role","user").put("content","Sadece OK yaz."))
            val body=JSONObject().put("model","llama-3.3-70b-versatile").put("messages",messages).put("max_tokens",8).toString()
            val r=request("https://api.groq.com/openai/v1/chat/completions","POST",body,groqKey())
            runOnUiThread { status.text=if(r.first in 200..299) "✓ Groq bağlantısı başarılı." else "Groq bağlantı hatası (${r.first}): ${r.second.take(240)}" }
        }
    }
    private fun sendChat() {
        saveSettings(); val q=chatInput.text.toString().trim()
        if(q.isEmpty()) { say("Önce bir soru yaz."); return }
        if(!groqKey().startsWith("gsk_")) { say("Önce Groq API Key gir ve kaydet."); return }
        chatInput.setText(""); output.text="AI düşünüyor…"
        val game=gameInput.text.toString().trim()
        val system="Sen AI Game Player adlı Türkçe oyun yardımcısısın. Uygulanabilir ve dürüst taktikler ver. Bilmediğin ayrıntıları uydurma; emin değilsen bunu söyle. Oyun bağlantısı yalnızca bağlamdır; bağlantıyı açtığını, videoyu izlediğini veya ekranı gördüğünü iddia etme. Hile veya anti-cheat atlatma önerme. Türkçe yanıt ver."
        val userText="Oyun bağlantısı/bağlamı: ${game.ifBlank { "Kullanıcı oyun bağlantısı eklemedi." }}\n\nKullanıcının mesajı: $q"
        val messages=org.json.JSONArray().put(JSONObject().put("role","system").put("content",system)).put(JSONObject().put("role","user").put("content",userText))
        val body=JSONObject().put("model","llama-3.3-70b-versatile").put("messages",messages).put("temperature",0.6).put("max_tokens",900).toString()
        thread {
            val r=request("https://api.groq.com/openai/v1/chat/completions","POST",body,groqKey())
            runOnUiThread { output.text=if(r.first in 200..299) try { JSONObject(r.second).getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","Yanıt boş.") } catch(_:Exception) { r.second } else "Groq hatası (${r.first}): ${r.second}" }
        }
    }
    private fun request(address:String,method:String,body:String?,apiKey:String?=null):Pair<Int,String> {
        var c:HttpURLConnection?=null
        return try {
            c=(URL(address).openConnection() as HttpURLConnection).apply {
                requestMethod=method; connectTimeout=12000; readTimeout=45000; setRequestProperty("Accept","application/json")
                if(apiKey!=null) setRequestProperty("Authorization","Bearer $apiKey")
                if(body!=null) { doOutput=true; setRequestProperty("Content-Type","application/json; charset=utf-8"); outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) } }
            }
            val code=c.responseCode; val stream=if(code in 200..399)c.inputStream else c.errorStream
            code to (stream?.bufferedReader()?.use{it.readText()} ?: "")
        } catch(e:Exception) { -1 to (e.message ?: "Bağlantı hatası") } finally { c?.disconnect() }
    }
    private fun startBubble() {
        if(!Settings.canDrawOverlays(this)) { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:$packageName"))); Toast.makeText(this,"İzin verip geri dön, sonra balonu başlat.",Toast.LENGTH_LONG).show(); return }
        val i=Intent(this,FloatingService::class.java); if(Build.VERSION.SDK_INT>=26) startForegroundService(i) else startService(i); say("Kayan AI balonu başlatıldı.")
    }
    private fun say(m:String)=Toast.makeText(this,m,Toast.LENGTH_LONG).show()
}
