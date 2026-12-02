# Telefon Bakım Merkezi

Türkçe arayüzlü, reklamsız Android cihaz bakım uygulaması.

## Özellikler

- Kurulu uygulamaları listeleme ve uygulama adına göre arama.
- Her uygulama satırında seçim kutusu ve tekli **Temizle** işlemi.
- Bir uygulama seçildiğinde o satırın tekli temizleme düğmesini gizleme.
- Seçim varsa ekran altında **Seçilenleri Temizle** düğmesini gösterme.
- Koyu lacivert arayüz, turkuaz/mavi vurgular ve kart tasarımı.
- Cihaz analizi: pil seviyesi, Android'in bildirdiği pil durumu, sıcaklık, voltaj, şarj durumu, depolama, RAM, termal durum ve cihaz bilgisi.
- Kullanıcının seçtiği klasörlerde 50 MB üzerindeki büyük dosyaları bulma; dosyaları otomatik silmeme.

## Önbellek temizliği ve Shizuku

Android, sıradan uygulamaların başka uygulamaların özel önbelleğini doğrudan silmesine izin vermez. Bu proje, kullanıcının açık izniyle Shizuku üzerinden şu komutu çalıştırmayı dener:

`pm clear --cache-only PAKET_ADI`

Bu komut yalnızca önbelleği hedefler; uygulama verilerini, hesapları ve ayarları silmek için `pm clear PAKET_ADI` kullanılmaz. Bazı Android sürümleri veya üretici yazılımları komutu reddedebilir. Başarısız işlemler başarılı gibi gösterilmez.

Shizuku kurulumu: https://shizuku.rikka.app/download/

1. Shizuku'yu telefona kur.
2. Geliştirici seçeneklerinden Kablosuz hata ayıklama'yı aç.
3. Shizuku uygulamasında eşleştirme ve başlatma adımlarını tamamla.
4. Telefon Bakım Merkezi temizlik izni istediğinde Shizuku erişimine izin ver.

## APK oluşturma

Depoda `.github/workflows/android-apk.yml` iş akışı bulunur. GitHub Actions, Java 17, Android SDK 35 ve Gradle 8.7 kullanarak debug APK üretir.

1. GitHub deposunda **Actions** sekmesini aç.
2. **Android APK** iş akışını seç.
3. **Run workflow** düğmesine bas.
4. İşlem tamamlanınca çalışmanın **Artifacts** bölümünden `Telefon-Bakim-Merkezi-debug-apk` dosyasını indir.
5. İndirilen ZIP içindeki `app-debug.apk` dosyasını telefona kur.

## Bilinen sınırlar

- Batarya kapasite sağlığı yüzdesi her cihazda üçüncü taraf uygulamalara açılmaz. Uygulama desteklenmeyen bir değeri tahmin etmez.
- Büyük dosya taraması, Android'in klasör seçicisiyle kullanıcının izin verdiği klasörlerle sınırlıdır.
- Shizuku yeniden başlatma sonrasında tekrar başlatılmak isteyebilir.
- Shizuku yardımcı servisi, Shizuku'nun kullanıcı servisi yaşam döngüsüyle yönetilir; önbellek komutları 60 saniyelik zaman aşımıyla korunur.
- Android 15 ve üzerindeki kenardan kenara ekran yerleşimi için sistem çubuklarının güvenli alanları uygulanır.
- Her APK derlemesinde paket kimliği, imza ve SHA-256 özeti CI üzerinde doğrulanır.
- GitHub Actions üzerinden debug APK derlemesi 2 Aralık 2026 tarihinde başarıyla doğrulandı.
- APK henüz gerçek telefona kurulup test edilmedi; Shizuku ile önbellek temizliği ve cihaz verilerinin doğruluğu A57 üzerinde ayrıca sınanmalıdır.
