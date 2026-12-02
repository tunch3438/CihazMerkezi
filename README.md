# Telefon Bakım Merkezi

Türkçe arayüzlü, reklamsız ve çevrimdışı çalışan Android sistem bilgisi uygulaması.

## Sürüm 0.1.0

Uygulama yalnızca cihaz ve sistem bilgilerini görüntüler. Root, Shizuku veya internet bağlantısı istemez. Donanım bölümleri ana ekrandan ayrılmadan, kartların altında açılır/kapanır; aynı anda tek bölüm açık tutulur.

### Görüntülenen bilgiler

- **Cihaz:** üretici, model, Android sürümü ve yapı numarası.
- **İşlemci:** Android'in bildirdiği SoC adı, işlemci mimarisi ve çekirdek sayısı.
- **Bellek:** toplam ve kullanılabilir RAM.
- **Depolama:** dahili depolamanın toplam ve kullanılabilir alanı.
- **Ekran:** çözünürlük ve yenileme hızı.
- **Batarya:** şarj seviyesi, şarj durumu, Android'in bildirdiği pil durumu, sıcaklık, voltaj, teknoloji, erişilebilen anlık akım ve üretici izin verirse kapasite / tahmini sağlık / döngü sayısı.
- **Sistem:** erişilebilen termal durum, SoC sıcaklığı, yaklaşık anlık CPU kullanımı ve OpenGL üzerinden grafik işlemcisi bilgisi.
- **Sensörler:** cihazın Android'e bildirdiği sensörlerin listesi.

Android'in veya üreticinin uygulamalara açmadığı değerler tahmin edilmez; erişilemeyen bilgiler açıkça belirtilir. Pil kapasitesi ve sağlık tahmini yalnızca sistem dosyaları erişime açıksa gösterilir.

## Teknik bilgiler

- Dil: Java
- Minimum Android: Android 8.0 (API 26)
- Derleme hedefi: Android SDK 35
- Uygulama kimliği: `com.telefonbakim.merkezi`
- Sürüm: `0.1.0`

## APK oluşturma

GitHub Actions, `.github/workflows/android-apk.yml` iş akışıyla bu dalda APK üretir.

1. GitHub deposunda **Actions** sekmesini aç.
2. **Android APK** iş akışını seç.
3. **Run workflow** ile derlemeyi başlat.
4. İşlem tamamlanınca **Artifacts** bölümünden `Telefon-Bakim-Merkezi-sistem-bilgisi-0.1.0` paketini indir.
5. ZIP içindeki `app-debug.apk` dosyasını Android telefona kur.

APK, gerçek telefonda ayrıca test edilmelidir. Gösterilen bazı donanım bilgileri cihaz üreticisinin Android'e sağladığı verilere bağlıdır.
