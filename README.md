# 📱 Cihaz Merkezi

<p align="center">
  <strong>Android cihazını tanı. Donanımını izle. Sistemini test et.</strong>
  <br />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android" />
  <img src="https://img.shields.io/badge/Language-Java-orange?logo=openjdk&logoColor=white" alt="Java" />
  <img src="https://img.shields.io/badge/Min%20SDK-26-blue" alt="Minimum Android API 26" />
  <img src="https://img.shields.io/badge/Version-0.1.12-16A6A1" alt="Version 0.1.12" />
  <img src="https://img.shields.io/badge/Ads-None-brightgreen" alt="No ads" />
</p>

**Cihaz Merkezi**, telefonun donanım ve sistem bilgilerini tek ekranda incelemek, erişilebilen değerleri canlı takip etmek ve temel kontroller yapmak için geliştirilen hafif bir Android uygulamasıdır.

> Projenin önceki adı **Telefon Bakım Merkezi** idi. Uygulamanın amacı önbellek temizlemek veya sistem dosyalarına müdahale etmek değil; cihazı tanımak, izlemek ve test etmektir.

---

## 📌 İçindekiler

- [✨ Öne çıkan özellikler](#-öne-çıkan-özellikler)
- [🧭 Uygulama bölümleri](#-uygulama-bölümleri)
- [📊 Performans testleri](#-performans-testleri)
- [🔒 Gizlilik ve veri doğruluğu](#-gizlilik-ve-veri-doğruluğu)
- [⚙️ Teknik bilgiler](#️-teknik-bilgiler)
- [📥 APK indirme ve kurulum](#-apk-indirme-ve-kurulum)
- [🛠️ Geliştirme ve derleme](#️-geliştirme-ve-derleme)
- [🗺️ Geliştirme durumu](#️-geliştirme-durumu)
- [📋 Sürüm geçmişi](#-sürüm-geçmişi)

---

## ✨ Öne çıkan özellikler

| Özellik | Açıklama |
|---|---|
| 📴 Çevrimdışı kullanım | Temel uygulama işlevleri internet bağlantısı olmadan çalışır. |
| 🚫 Reklamsız deneyim | Uygulamada reklam gösterimi bulunmaz. |
| 📡 Canlı sistem takibi | Uygulama ekrandayken erişilebilen sistem değerlerini yeniler. |
| 🧪 Donanım kontrolleri | Ekran, sensör ve performans testleri sunar. |
| 📄 Paylaşılabilir rapor | Cihaz hakkında erişilebilen bilgileri tek bir raporda toplar. |
| 🌙 Tek ekranda bölümler | Bilgiler aynı sayfa üzerinde bölümlere ayrılmıştır. |

## 🧭 Uygulama bölümleri

### 📡 Canlı İzleme
- CPU kullanımını ve RAM doluluk oranını takip eder.
- Batarya seviyesini ve erişilebilen sıcaklık değerlerini gösterir.
- Canlı takip, gereksiz kaynak tüketimini önlemek için uygulama arka plana geçtiğinde durdurulur.

### 📱 Cihaz
- Üretici ve model bilgisi
- Android sürümü
- Yapı ve cihaz tanımlama bilgileri

### 🧠 İşlemci
- İşlemci / SoC adı
- İşlemci mimarisi
- Çekirdek sayısı
- Erişilebilen işlemci sıcaklığı

### 💾 Bellek
- Toplam RAM
- Kullanılan RAM
- Kullanılabilir RAM
- Bellek doluluk göstergesi

### 🗄️ Depolama
- Toplam dahili depolama
- Kullanılan alan
- Boş alan
- Depolama doluluk göstergesi

### 🖥️ Ekran
- Ekran çözünürlüğü
- DPI ve ekran yoğunluğu
- Etkin ekran yenileme hızı (Hz)
- Renk ve dokunmatik testleri

### 🔋 Batarya
- Şarj yüzdesi ve şarj durumu
- Sıcaklık ve voltaj
- Pil teknolojisi ve güç kaynağı
- Android'in sunduğu sağlık ve kapasite bilgileri
- Cihaz destekliyorsa şarj döngüsü ve kapasiteye dayalı sağlık tahmini

### 🌡️ Sistem Durumu
- Android termal durumu
- Erişilebilen sıcaklık bilgileri
- CPU kullanımı
- Güç tasarrufu modu

### 🧭 Sensörler
- Android tarafından tanınan sensörlerin listesi
- Desteklenen sensörler için canlı değer görüntüleme

### 🧪 Performans
- CPU işlem testi
- RAM testi
- Geçici dosya yazma işlemiyle depolama testi
- Son test sonuçları ve test geçmişi

### 📄 Sistem Raporu
- Cihaz ve sistem bilgilerini tek metinde birleştirir.
- Rapor, desteklenen Android paylaşım menüsü üzerinden başka uygulamalara gönderilebilir.

---

## 📊 Performans testleri

Performans testleri cihaz üzerinde yerel olarak çalışır. Sonuçlar; cihaz modeli, Android sürümü, sıcaklık, güç tasarrufu ayarları ve arka plandaki işlemlerden etkilenebilir.

- CPU, RAM ve depolama ölçümleri ayrı ayrı sunulur.
- RAM ve depolama hızları MiB/sn birimiyle gösterilir.
- Test tamamlanmazsa eksik sonuç geçerli test olarak kaydedilmez.
- Puanlar kesin donanım kıyaslaması veya laboratuvar ölçümü değildir.

## 🔒 Gizlilik ve veri doğruluğu

- Uygulama, donanım ve sistem bilgilerini Android'in ve cihaz üreticisinin sunduğu arayüzlerden okur.
- Erişime kapalı bilgiler tahmin edilerek üretilmez.
- Bazı sıcaklık, GPU, pil sağlığı ve şarj döngüsü verileri telefon üreticisine veya Android sürümüne bağlı olarak kullanılamayabilir.
- OpenGL grafik işleyici bilgisi, GPU kullanım yüzdesi olarak sunulmaz. GPU yükü ölçülemiyorsa bu durum açıkça belirtilir.
- Pil kapasitesinden hesaplanan sağlık değeri tahmindir; resmî servis veya laboratuvar testi değildir.
- Canlı izleme ve devam eden testler uygulama arka plana geçtiğinde durdurulur.

## ⚙️ Teknik bilgiler

| Bilgi | Değer |
|---|---|
| Uygulama adı | Cihaz Merkezi |
| Güncel sürüm | **0.1.12** |
| Android minimum sürümü | Android 8.0 (API 26) |
| Derleme SDK'sı | Android SDK 35 |
| Programlama dili | Java |
| Uygulama kimliği | `com.telefonbakim.merkezi` |
| Derleme sistemi | Gradle 8.7 |
| Java sürümü | 17 |
| Varsayılan dal | `main` |

> Not: Uygulama adı değiştirilmiş olsa da mevcut Android uygulama kimliği geriye dönük uyumluluk için korunmuştur.

## 📥 APK indirme ve kurulum

En güncel APK, GitHub Actions başarılı bir derleme tamamladığında **Artifacts** bölümünde yayımlanır.

1. [Actions sayfasını aç](https://github.com/tunch3438/CihazMerkezi/actions).
2. En son başarılı **Cihaz Merkezi - Android APK** çalıştırmasını seç.
3. Sayfadaki **Artifacts** bölümüne ilerle.
4. Sürüm numarasını içeren ZIP paketini indir.
5. ZIP dosyasını aç ve içindeki `app-debug.apk` dosyasını Android cihazına aktar.
6. APK dosyasını açarak Android'in kurulum adımlarını takip et.

<sub>Android, dosya yöneticisi veya tarayıcı için “bilinmeyen uygulamaları yükleme” izni isteyebilir. Yalnızca bu projenin resmî GitHub deposundan indirdiğin APK'yı kur.</sub>

### Son doğrulanmış derleme

| Kontrol | Sonuç |
|---|---|
| Sürüm | 0.1.12 |
| GitHub Actions çalıştırması | [#133](https://github.com/tunch3438/CihazMerkezi/actions/runs/46899825336) |
| Lint ve APK derleme | Başarılı |
| APK dosyası doğrulama | Başarılı |
| Artifact yükleme | Başarılı |
| Artifact adı | `Cihaz-Merkezi-Sistem-Bilgisi-0.1.12` |

**Önemli:** Otomatik derleme ve dosya doğrulaması, uygulamanın her Android cihazında fiziksel olarak test edildiği anlamına gelmez. Bu sürüm için gerçek cihaz üzerinde kullanım testi henüz yapılmadı.

## 🛠️ Geliştirme ve derleme

- Geliştirme işlemleri `main` dalı üzerinden yürütülür.
- Uygulama/kod değişiklikleri GitHub Actions APK iş akışını tetikler.
- Yalnızca README gibi dokümantasyon değişiklikleri APK sürümünü artırmaz ve yeni APK derlemesi başlatmaz.
- Her yeni uygulama sürümünde `versionCode`, `versionName` ve APK artifact adı birlikte güncellenir.
- Derleme; lint, APK oluşturma, dosya doğrulama ve artifact yükleme adımlarından geçer.

## 🗺️ Geliştirme durumu

### Tamamlanan iyileştirmeler
- [x] Bölüm seçimi ve kaydırma davranışının düzenlenmesi
- [x] Yenileme işleminde bölüm ve sabitleme durumunun sıfırlanması
- [x] CPU/SoC sıcaklık değerlerinin birim ve makul aralık kontrolü
- [x] GPU işleyici bilgisinin GPU kullanım yüzdesinden ayrılması
- [x] Sistem raporunda GPU bilgisinin yüklenme durumunun ele alınması
- [x] Performans testlerinin CPU, RAM ve depolama olarak ayrılması
- [x] Eksik performans testlerinin başarılı sonuç gibi kaydedilmesinin önlenmesi
- [x] Uygulama arka plana geçtiğinde canlı sorguların ve testlerin durdurulması
- [x] Ekran yenileme hızının gösterilmesi
- [x] Uygulama adının Cihaz Merkezi olarak güncellenmesi

## 📋 Sürüm geçmişi

### 0.1.12 — CPU sıcaklık bölgesi filtrelemesi
- CPU sıcaklığı okunurken yalnızca tür adında açıkça CPU, SoC veya AP olarak tanımlanan termal bölgeler dikkate alınır.
- Genel "cluster" ve "tsens" etiketleri tek başına CPU sıcaklığı kabul edilmez; GPU veya başka bileşen sıcaklıklarının CPU olarak gösterilme riski azaltılır.

### 0.1.11 — GPU bilgi yükleme düzeltmesi
- Sistem raporu paylaşımı GPU bilgisi beklerken ekranın GPU bilgi alanı referansının kaybolması düzeltildi.
- Uygulama arka plandan döndüğünde GPU bilgisi yüklemesi kaldığı yerden yeniden başlatılabilir.

### 0.1.10 — Uygulama adının yenilenmesi
- Görünen uygulama adı **Cihaz Merkezi** olarak değiştirildi.
- Başlatıcı etiketi, ana ekran başlığı, alt bilgi ve sistem raporu yeni adla eşitlendi.
- Uygulama simgesi korundu.

### 0.1.9 — Donanım ve pil bilgileri
- Yenileme sonrasında işlemci platformu bilgisinin kaybolması düzeltildi.
- Tamamlanmayan performans testlerinin geçerli sonuç olarak kaydedilmesi engellendi.
- Özel uyarlanabilir uygulama simgesi eklendi.
- Android'in sunduğu pil sağlık, kapasite, şarj döngüsü ve akım bilgileri eklendi.
- Android 15/16 ekran uyumluluğu iyileştirildi.

### 0.1.8 — Sistem takibi ve ekran bilgileri
- Uygulama arka plandayken gereksiz canlı sorgular durduruldu.
- GPU alanının açıklaması ve sistem raporu düzenlendi.
- Etkin ekran yenileme hızı gösterilmeye başlandı.
- Yenileme sonrasında bölüm seçimi ve kaydırma davranışı düzeltildi.

---

<p align="center">
  <strong>📱 Cihaz Merkezi</strong>
  <br />
  <sub>Cihazını daha yakından tanı.</sub>
  <br />
  <a href="https://github.com/tunch3438/CihazMerkezi">GitHub deposu</a> · <a href="https://github.com/tunch3438/CihazMerkezi/actions">APK indirme</a>
</p>
