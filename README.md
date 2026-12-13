# AI Game Player

Türkçe Android oyun yardımcısı. Groq API Key'i doğrudan uygulamaya girerek kullanabilirsin; bu kullanım için ayrı bir AI sunucusu kurman gerekmez.

## Groq API Key ile başlama
1. Groq Console üzerinden bir API Key oluştur.
2. Uygulamada **Groq API Key** alanına anahtarını gir.
3. **Groq API Key kaydet** düğmesine bas.
4. **Groq bağlantısını test et** ile bağlantıyı doğrula.
5. Oyun bağlantını ekleyip AI ile sohbet et.

Uygulama Groq'un OpenAI uyumlu Chat Completions API'sine `https://api.groq.com/openai/v1/chat/completions` üzerinden bağlanır. Varsayılan model: `llama-3.3-70b-versatile`.

## Güvenlik notu
Bu doğrudan istemci bağlantısıdır. API anahtarı uygulamanın yerel ayarlarında saklanır ve cihazdan çıkarılabilir; APK'yı başkalarıyla paylaşacağın bir dağıtımda kişisel anahtarını kullanma. Anahtarını kimseyle paylaşma; sızarsa Groq Console'dan iptal edip yenisini oluştur. Daha güvenli, çok kullanıcılı dağıtım için anahtarı sunucu tarafında tutan bir proxy gerekir.

## Uygulamanın mevcut sınırları
- Google Play bağlantısı modele yalnızca metin bağlamı olarak iletilir; sayfa içeriği otomatik indirilmez.
- YouTube videoları otomatik izlenmez.
- Ekran yakalama, canlı görüntü analizi ve otomatik oyun kontrolü henüz bu sürümde yoktur.
- Her oyunu otomatik oynayabileceği garanti edilmez; oyun bazlı destek gerekir.

## APK
GitHub Actions > Android APK > başarılı çalışmanın Artifacts bölümünden `AI-Game-Player-debug-APK`.
