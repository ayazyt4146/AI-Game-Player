# AI Game Player

Türkçe Android oyun yardımcısı ve Groq API anahtarını sunucuda tutan örnek backend.

## Android uygulaması
- Backend adresi ve Google Play oyun bağlantısı ayarları
- /health sunucu bağlantı testi
- /chat üzerinden gerçek Groq sohbeti
- Sürüklenebilir kayan AI balonu, bildirimden durdurma
- API anahtarı APK içine gömülmez

## Groq backend kurulumu
Python 3.10+ gerekir. backend_example klasöründe:
```bash
pip install -r requirements.txt
# Linux/macOS
export GROQ_API_KEY="GROQ_API_ANAHTARIN"
# Windows PowerShell: $env:GROQ_API_KEY="GROQ_API_ANAHTARIN"
uvicorn server:app --host 0.0.0.0 --port 8000
```
Üretimde HTTPS arkasında barındır ve Android uygulamasına HTTPS adresini gir. Modeli GROQ_MODEL ortam değişkeniyle değiştirebilirsin.

## Sınırlar
Play Store linki AI'ya bağlam olarak iletilir; bu örnek sayfa içeriğini kazımaz. YouTube videoları kendiliğinden izlenmez. Bu sürüm ekran yakalama, canlı görüntü analizi veya otomatik dokunma içermez; her oyunu otomatik oynayamaz. Bunlar ayrı izinler, entegrasyonlar ve oyun bazlı destek gerektirir. Anti-cheat atlatılmaz.

## APK
GitHub Actions > Android APK > başarılı çalışmanın Artifacts bölümünden AI-Game-Player-debug-APK.

## Güvenlik
Groq anahtarını yalnızca sunucuda GROQ_API_KEY ortam değişkeninde tut. Sızdıysa Groq panelinden iptal edip yenisini oluştur.
