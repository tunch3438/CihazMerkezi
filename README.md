# Cihaz Merkezi

Türkçe arayüzlü, reklamsız ve çevrimdışı çalışan Android cihaz tanılama ve sistem bilgisi uygulaması. Önceki adı Telefon Bakım Merkezi idi.

**Mevcut uygulama sürümü: 0.1.10**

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

## Geliştirme kontrol listesi

Bu liste, sonraki iyileştirmelerde sırayı ve kapsamı korumak için tutulur.

- [x] **Yenileme davranışı:** Yenilemede bölüm seçiminin rengini, dikey kaydırma konumunu, yatay menü konumunu ve sabitleme dönüş konumunu sıfırla.
- [x] **Sıcaklık doğruluğu:** CPU/SoC termal bölgeleri tam terimlerle seçilir; miliderece ve derece Celsius biçimleri ayrı doğrulanır, belirsiz veya makul aralık dışı değerler gösterilmez. Gerçek cihaz testi bekliyor.
- [x] **Sistem raporu:** GPU bilgisi henüz yükleniyorsa rapor paylaşımı bekletilir; sorgu tamamlandığında rapor açılır, bilgi alınamazsa sonuç açıkça rapora yazılır.
- [x] **Performans testi:** CPU, RAM ve depolama ayrı ölçülür; RAM ve depolama hızları MiB/sn olarak doğru etiketlenir; açıklanmayan birleşik puan kaldırılır. Kısa test sınırları ve ölçüm yöntemi arayüzde açıklanır.
- [x] **Ekran:** Etkin ekran yenileme hızı (Hz) ekran bölümüne ve paylaşılan sistem raporuna eklendi. Adaptif ekranlarda değer kullanım sırasında değişebilir.
- [x] **GPU bilgisi:** Grafik işleyici (OpenGL) bilgisi GPU kullanım yüzdesinden ayrıldı; bu uygulamada GPU yükünün ölçülmediği ekranda ve sistem raporunda açıkça belirtiliyor.
- [x] **Arka plan işlemleri:** Activity arka plana geçince canlı izleme, performans testi, GPU ve CPU sorguları iptal/sonuç geçersizleştirme ile durdurulur; geri dönünce gerekli izleme ve GPU sorgusu yeniden başlar.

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
- **Uygulama adı:** `Cihaz Merkezi`  
- **Sürüm:** `0.1.10`

## APK oluşturma ve indirme

GitHub Actions, `.github/workflows/android-apk.yml` iş akışıyla yalnızca `main` dalına gönderilen uygulama/kod değişikliklerinde otomatik APK derler. README değişiklikleri yeni derleme başlatmaz.

1. GitHub deposunda **Actions** sekmesini aç.
2. **Cihaz Merkezi - Android APK** iş akışını seç.
3. Son başarılı çalıştırmayı aç.
4. **Artifacts** bölümünden sürüm numarası yazan ZIP paketini indir.
5. ZIP içindeki `app-debug.apk` dosyasını Android telefona kur.

Derleme ve APK imza doğrulaması GitHub Actions üzerinde yapılır. Bu kontroller gerçek telefonda uygulama testi yerine geçmez; farklı cihazlarda ayrıca denenmelidir.

## 0.1.10 sürümündeki değişiklik
- **Uygulama adı:** Kullanım amacı bakım/temizlikten cihaz tanılama ve sistem bilgisine kaydığı için uygulamanın görünen adı **Cihaz Merkezi** olarak değiştirildi. Başlatıcı etiketi, ana ekran başlığı, alt bilgi ve paylaşılan sistem raporu yeni adla eşitlendi.

## 0.1.9 sürümündeki değişiklik
- **Donanım platformu:** Yenileme sonrasında işlemci bölümündeki donanım platformu bilgisinin kaybolması düzeltildi.
- **Performans testi güvenilirliği:** CPU, RAM ve depolama ölçümlerinin tamamı geçerli değilse kısmi sonuçlar geçmişe kaydedilmez; kullanıcıya testin tamamlanmadığı bildirilir ve yeniden deneme sunulur.
- **Uygulama simgesi:** Android uyumlu özel uyarlanabilir başlatıcı simgesi eklendi.
- **Pil raporu:** Android'in sunduğu pil sağlık durumu, tasarım/tam şarj kapasitesi, kapasiteden hesaplanan tahmini sağlık, şarj döngüsü ve anlık akım bilgileri eklendi. Tahminin resmî servis testi olmadığı açıklanır.
- **Canlı pil göstergesi:** Pil seviyesi ilerleme göstergesiyle canlı izlenir; düşük seviyelerde renk uyarısı verir ve bölüm göstergesiyle eşzamanlı güncellenir.
- **Android 15/16 ekran uyumluluğu:** Kenardan kenara ekran düzeni ve sistem çubukları/ekran kesikleri için pencere boşlukları düzenlendi.

## 0.1.8 sürümündeki değişiklik
- **Arka plan işlemleri:** Uygulama görünür değilken canlı sistem takibi durur; devam eden performans testi kesilir ve yarım sonuç geçmişe yazılmaz. GPU/CPU sorgularının eski sonuçları ekrana işlenmez; uygulamaya dönünce gerekli sorgular yeniden başlatılır.
- **GPU bilgisi:** GPU alanı “Grafik işleyici (OpenGL)” olarak adlandırıldı. Renderer ve OpenGL ES sürümünün GPU kullanım yüzdesi olmadığı, bazı cihazlarda yazılım renderer gösterebileceği açıklandı. GPU yükü ölçülmüyorsa sistem raporunda da bu şekilde belirtilir.
- **Ekran yenileme hızı:** Etkin yenileme hızı (Hz) ekran bölümünde ve dışa aktarılan sistem raporunda gösterilir. Adaptif yenileme nedeniyle değer kullanım sırasında değişebilir.

- **Yenileme davranışı düzeltildi:** Bilgileri yenile düğmesine basıldığında önceki bölümün seçili rengi temizlenir.
- Kaydırma konumu ve yatay bölüm menüsü başlangıca döndürülür.
- Bölüm sabitleme durumu ve dönüş konumu sıfırlanır.
- Diğer bölümlerin tasarımı ve mevcut işlevleri korunur.

**Derleme durumu:** 0.1.9 sürümü `main` dalında GitHub Actions çalıştırması **#123** ile 2 Aralık 2026 tarihinde başarıyla derlendi ve doğrulandı. Lint, APK derleme, APK dosyası kontrolü ve imza doğrulaması adımlarının tamamı başarılıdır. APK, çalıştırmanın **Artifacts** bölümünde `Cihaz-Merkezi-Sistem-Bilgisi-0.1.10` adıyla bulunur. Artifact 16 Aralık 2026 tarihine kadar indirilebilir. Bu doğrulama gerçek cihaz üzerinde test yapıldığı anlamına gelmez.
