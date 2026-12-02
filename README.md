# Telefon Bakım Merkezi

Türkçe arayüzlü, reklamsız ve çevrimdışı çalışan Android cihaz tanılama ve sistem bilgisi uygulaması.

**Mevcut uygulama sürümü: 0.1.2**

Uygulama; cihazın donanım ve sistem durumunu görüntülemek, temel ekran/sensör kontrolleri yapmak ve performans ölçümleri almak için hazırlanmıştır. Root veya Shizuku istemez. İnternet bağlantısı olmadan çalışır.

## Uygulamadaki bölümler

| Bölüm | Ne işe yarar? |
|---|---|
| **Canlı İzleme** | CPU kullanımı, RAM doluluk oranı, batarya seviyesi ve sıcaklığı gibi erişilebilen değerleri canlı olarak yeniler. |
| **Cihaz** | Telefonun üreticisini, modelini, Android sürümünü ve yapı bilgilerini gösterir. |
| **İşlemci** | SoC/işlemci adını, mimariyi ve çekirdek sayısını görüntüler. Erişilebilen işlemci sıcaklığını da gösterebilir. |
| **Bellek** | Toplam, kullanılan ve kullanılabilir RAM miktarını; bellek doluluk göstergesiyle birlikte sunar. |
| **Depolama** | Dahili depolamanın toplam, kullanılan ve boş alanını gösterir. Alan kullanımına göre bilgilendirme yapar. |
| **Ekran** | Ekran çözünürlüğü, DPI ve yoğunluk bilgilerini gösterir. Renk ve dokunmatik testleri içerir. |
| **Batarya** | Şarj yüzdesi ve durumu, sıcaklık, voltaj, teknoloji, güç kaynağı ve Android'in sağladığı diğer pil bilgilerini gösterir. Cihaz izin veriyorsa pil kapasitesi/sağlık tahmini ve şarj döngüsü bilgilerini de okuyabilir. |
| **Sistem Durumu** | Android termal durumunu, erişilebilen sıcaklık bilgisini, CPU kullanımını ve güç tasarrufu modunu gösterir. |
| **Sensörler** | Telefonda Android tarafından tanınan sensörleri listeler. Desteklenen sensörler için canlı değer testi sunar. |
| **Performans** | İşlemci, RAM ve geçici dosya yazma işlemlerinden oluşan yerel testler yapar; sonuçları ve son test geçmişini gösterir. Puanlar cihazlar arası kesin kıyaslama değildir. |
| **Sistem Raporu** | Cihaz ve sistem hakkında erişilebilen bilgileri tek bir metin raporunda toplar ve paylaşmaya imkân verir. |

## Veri doğruluğu ve gizlilik

- Uygulama donanım bilgilerini Android'in ve cihaz üreticisinin sunduğu arayüzlerden okur.
- Android veya üretici tarafından erişime kapatılan değerler tahmin edilmez; erişilemiyorsa bu açıkça belirtilir.
- GPU yükü, pil sağlığı yüzdesi veya şarj döngüsü gibi bilgiler her telefonda erişilebilir olmayabilir.
- Canlı izleme uygulama ekrandayken çalışır; uygulama arka plana geçtiğinde gereksiz ölçümler durdurulur.
- Uygulama root veya Shizuku gerektirmez.

## Teknik bilgiler

- **Dil:** Java
- **Minimum Android:** Android 8.0 (API 26)
- **Derleme hedefi:** Android SDK 35
- **Uygulama kimliği:** `com.telefonbakim.merkezi`
- **Sürüm:** `0.1.2`

## APK oluşturma ve indirme

GitHub Actions, `.github/workflows/android-apk.yml` iş akışıyla `main` dalına gönderilen değişikliklerde APK derler.

1. GitHub deposunda **Actions** sekmesini aç.
2. **Telefon Bakim Merkezi - Android APK** iş akışını seç.
3. Son başarılı çalıştırmayı aç.
4. **Artifacts** bölümünden sürüm numarası yazan ZIP paketini indir.
5. ZIP içindeki `app-debug.apk` dosyasını Android telefona kur.

Derleme ve APK imza doğrulaması GitHub Actions üzerinde yapılır. Bu kontroller gerçek telefonda uygulama testi yerine geçmez; farklı cihazlarda ayrıca denenmelidir.

## Son doğrulanan derleme

- **Uygulama sürümü:** 0.1.2
- **GitHub Actions çalıştırması:** [#107](https://github.com/tunch3438/TelefonBakimMerkezi/actions/runs/46874323705)
- **Durum:** Başarılı
- **Kontroller:** Lint, APK derleme, APK dosyası doğrulama ve artifact yayımlama adımları başarılı.
- **Artifact:** `Telefon-Bakim-Merkezi-Sistem-Bilgisi-0.1.2`
- **Paket boyutu:** 2.208.507 bayt (yaklaşık 2,11 MiB)
- **SHA-256:** `e9dc79e4ece3d3d68b39994faefd2ca9bbfe8c1a8ef74bc0fa263ec0b3541770`
- **Artifact son kullanma tarihi:** 16 Aralık 2026 (UTC)

## 0.1.2 sürümündeki değişiklik

- **Yenileme davranışı düzeltildi:** Bilgileri yenile düğmesine basıldığında önceki bölümün seçili rengi temizlenir.
- Kaydırma konumu ve yatay bölüm menüsü başlangıca döndürülür.
- Bölüm sabitleme durumu ve dönüş konumu sıfırlanır.
- Diğer bölümlerin tasarımı ve mevcut işlevleri korunur.

**Derleme durumu:** Bu kaynak güncellemesi GitHub Actions üzerinde yeni APK derlemesini tetikler. APK ve imza doğrulaması başarılı olmadan bu sürüm doğrulanmış kabul edilmemelidir.
