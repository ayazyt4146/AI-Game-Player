# AI Game Player

Android için Türkçe oyun arkadaşı uygulamasının ilk derlenebilir test iskeleti.

## Bu sürümde
- Android ana ekranı
- Kullanıcı izniyle diğer uygulamaların üzerinde kayan AI balonu
- Bildirimden durdurma
- Demo bilgilendirme metni

## Henüz bulunmayanlar
Bu depo, yüklenen v1.1 ZIP'indeki tüm özellikleri henüz içermiyor. Gerçek AI/backend bağlantısı, Play Store ve YouTube kaynak analizi, MediaProjection ekran paylaşımı, sesli sohbet ve oyuna otomatik kontrol bu başlangıç sürümünde yoktur. Balondaki sohbet de henüz gerçek AI değildir.

## APK oluşturma
GitHub Actions sekmesinde **Android APK** iş akışını aç. **Run workflow** ile başlat. Başarılı derlemeden sonra iş akışı sayfasındaki **Artifacts** bölümünden `AI-Game-Player-debug-APK` dosyasını indir.

Ayrıca `main` dalına her push yapıldığında otomatik derleme çalışır.

## Yerel derleme
Android Studio'da projeyi aç; JDK 17 ve Android SDK 35 kullan. Terminalde:

```bash
gradle :app:assembleDebug
```

APK yolu: `app/build/outputs/apk/debug/app-debug.apk`.

## İzinler
Kayan balon için Android ayarlarından AI Game Player'a **Diğer uygulamaların üzerinde göster** izni verilmelidir. Balonun açık olduğunu kalıcı bildirim gösterir; bildirimdeki Durdur düğmesi servisi kapatır.
