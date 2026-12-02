package com.telefonbakim.merkezi;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.os.Handler;
import android.os.Looper;
import android.content.res.ColorStateList;
import android.widget.ProgressBar;
import android.os.PowerManager;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import android.opengl.GLES20;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(7,13,29), PANEL = Color.rgb(18,30,52);
    private final int MUTED = Color.rgb(157,177,205), WHITE = Color.rgb(242,248,255);
    private final int TEAL = Color.rgb(45,224,199), BLUE = Color.rgb(56,139,255);
    private LinearLayout root, content;
    private ScrollView scroll;
    private HorizontalScrollView navigationScroll;
    private final Map<String, TextView> navigationChips = new LinkedHashMap<>();
    private final Map<String, View> sectionTargets = new LinkedHashMap<>();
    private String pinnedSection = null;
    private int returnScrollY = 0;
    private TextView cpuUsageValue, liveCpuText, liveRamText, liveBatteryText, liveBatteryStateText, liveBatteryTempText, liveTempText;
    private ProgressBar liveCpuBar, liveRamBar, liveBatteryBar, batterySectionBar;
    private final Handler liveHandler = new Handler(Looper.getMainLooper());
    private volatile boolean liveMonitoring = false;
    private volatile boolean liveUpdateInFlight = false;
    private volatile int liveGeneration = 0;
    private volatile boolean activityStarted = false;
    private volatile Thread liveUpdateThread, benchmarkThread, gpuInfoThread, cpuRefreshThread;
    private volatile int gpuRequestGeneration = 0;
    private Button benchmarkButton;
    private TextView gpuInfoTarget;
    private String cachedSocTemperature = "Ölçülüyor…";
    private long lastSocTemperatureRead = 0;
    private volatile String cachedGpuInfo = "Ölçülüyor…";
    private volatile boolean gpuInfoLoading = false;
    private boolean reportSharePending = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            getWindow().setStatusBarContrastEnforced(false);
            getWindow().setNavigationBarContrastEnforced(false);
        }
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);
        buildUi();
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(12));
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(dp(16) + bars.left, dp(14) + bars.top,
                    dp(16) + bars.right, dp(12) + bars.bottom);
            return windowInsets;
        });
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(10,20,43), BG, Color.rgb(12,25,47)}));
        setContentView(root);
        ViewCompat.requestApplyInsets(root);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18),dp(17),dp(18),dp(17));
        hero.setBackground(card(Color.rgb(18,37,62), TEAL));
        root.addView(hero, params(-1,-2,0,0,dp(14),0));
        TextView eyebrow = text("CİHAZ MERKEZİ  •  SİSTEM",10,TEAL,true);
        hero.addView(eyebrow);
        TextView title = text("Sistem Bilgisi",27,WHITE,true);
        title.setPadding(0,dp(7),0,0);
        hero.addView(title);
        TextView subtitle = text("Cihazının donanım ve sistem durumunu görüntüle.",12,MUTED,false);
        subtitle.setPadding(0,dp(5),0,0);
        hero.addView(subtitle);

        addSectionNavigation();
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setSmoothScrollingEnabled(true);
        scroll.setVerticalScrollBarEnabled(false);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);

        addLiveMonitorSection();
        addSection("CİHAZ", "Model", Build.MANUFACTURER + " " + Build.MODEL,
                "Üretici", Build.MANUFACTURER,
                "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                "Yapı numarası", Build.DISPLAY);
        addSection("İŞLEMCİ", "İşlemci / SoC modeli", socName(),
                "Donanım platformu", Build.HARDWARE == null || Build.HARDWARE.isEmpty() ? "Erişilemiyor" : Build.HARDWARE,
                "İşlemci mimarisi", Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "Bilinmiyor",
                "Çekirdek sayısı", String.valueOf(Runtime.getRuntime().availableProcessors()));
        addMemoryPanel();
        addStoragePanel();
        addScreenPanel();
        addBatterySection();
        addThermalSection();
        addSensorsSection();
        addPerformancePanel();
        addReportPanel();

        Button refresh = new Button(this);
        refresh.setText("Bilgileri yenile");
        refresh.setAllCaps(false);
        refresh.setTextColor(Color.rgb(7,20,35));
        refresh.setTextSize(15);
        refresh.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        refresh.setBackground(card(TEAL,TEAL));
        refresh.setOnClickListener(v -> {
            content.removeAllViews();
            sectionTargets.clear();
            pinnedSection = null;
            returnScrollY = 0;
            updateNavigationSelection(null);
            buildContentAgain();
            scroll.post(() -> scroll.scrollTo(0, 0));
            if (navigationScroll != null) navigationScroll.scrollTo(0, 0);
            refreshCpuUsage();
        });
        root.addView(refresh,params(-1,dp(50),0,dp(12),0,0));
        TextView foot = text("Cihaz Merkezi • Çevrimdışı",10,MUTED,false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0,dp(8),0,0);
        root.addView(foot);
    }

    private void buildContentAgain() {
        sectionTargets.clear();
        pinnedSection = null;
        addLiveMonitorSection();
        addSection("CİHAZ", "Model", Build.MANUFACTURER + " " + Build.MODEL,
                "Üretici", Build.MANUFACTURER,
                "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")",
                "Yapı numarası", Build.DISPLAY);
        addSection("İŞLEMCİ", "İşlemci / SoC", socName(),
                "Donanım platformu", Build.HARDWARE == null || Build.HARDWARE.isEmpty() ? "Erişilemiyor" : Build.HARDWARE,
                "İşlemci mimarisi", Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "Bilinmiyor",
                "Çekirdek sayısı", String.valueOf(Runtime.getRuntime().availableProcessors()));
        addMemoryPanel();
        addStoragePanel();
        addScreenPanel();
        addBatterySection();
        addThermalSection();
        addSensorsSection();
        addPerformancePanel();
        addReportPanel();
    }

    private void addReportPanel() {
        LinearLayout panel = panel("SİSTEM RAPORU");
        addDescription(panel, "Cihazındaki temel sistem bilgilerini tek bir raporda toplar; raporu başka bir uygulamayla paylaşabilirsin.");
        addRow(panel, "Rapor içeriği", "Cihaz, Android, işlemci, RAM, depolama, ekran, batarya ve sensör bilgileri.");
        Button share = new Button(this);
        share.setText("Sistem raporunu paylaş");
        share.setAllCaps(false);
        share.setOnClickListener(v -> shareSystemReport());
        panel.addView(share, params(-1, dp(46), dp(8), 0, 0, 0));
    }

    private void shareSystemReport() {
        if ("Ölçülüyor…".equals(cachedGpuInfo)) {
            reportSharePending = true;
            android.widget.Toast.makeText(this,
                    "Grafik bilgisi tamamlanınca rapor paylaşımı açılacak.",
                    android.widget.Toast.LENGTH_SHORT).show();
            loadGpuInfoAsync(null);
            return;
        }
        shareSystemReportNow();
    }

    private void shareSystemReportNow() {
        StringBuilder report = new StringBuilder();
        report.append("CİHAZ MERKEZİ - SİSTEM RAPORU\n\n");
        report.append("Cihaz: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
        report.append("Android: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        report.append("İşlemci / SoC: ").append(socName()).append("\n");
        report.append("Donanım platformu: ").append(Build.HARDWARE == null || Build.HARDWARE.isEmpty() ? "Erişilemiyor" : Build.HARDWARE).append("\n");
        report.append("Mimari: ").append(Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "Bilinmiyor").append("\n");
        report.append("Çekirdek: ").append(Runtime.getRuntime().availableProcessors()).append("\n");
        report.append("Toplam RAM: ").append(totalRam()).append("\n");
        report.append("Kullanılabilir RAM: ").append(availableRam()).append("\n");
        report.append("Dahili depolama: ").append(storageTotal()).append("\n");
        report.append("Boş depolama: ").append(storageFree()).append("\n");
        report.append("Ekran: ").append(screenResolution()).append("\n");
        float reportRefreshRate = getWindowManager().getDefaultDisplay().getRefreshRate();
        report.append("Ekran yenileme hızı: ").append(reportRefreshRate > 0f
                ? String.format(Locale.getDefault(), "%.1f Hz", reportRefreshRate) : "Erişilemiyor").append("\n");
        report.append("Grafik işleyici (OpenGL): ").append(cachedGpuInfo).append("\n");
        report.append("GPU kullanım oranı: ").append("Bu cihazda uygulamaya açık bir ölçüm arayüzü bulunmadığından ölçülmüyor.").append("\n");
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            report.append("Batarya: ").append(level >= 0 && scale > 0 ? (level * 100 / scale) + "%" : "Erişilemiyor").append("\n");
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            report.append("Batarya sıcaklığı: ").append(temp >= 0 ? String.format(Locale.getDefault(), "%.1f °C", temp / 10f) : "Erişilemiyor").append("\n");
            int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            report.append("Şarj durumu: ").append(status == BatteryManager.BATTERY_STATUS_CHARGING ? "Şarj oluyor" : status == BatteryManager.BATTERY_STATUS_FULL ? "Dolu" : status == BatteryManager.BATTERY_STATUS_DISCHARGING ? "Deşarj oluyor" : status == BatteryManager.BATTERY_STATUS_NOT_CHARGING ? "Şarj olmuyor" : "Bilinmiyor").append("\n");
            int plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
            report.append("Güç kaynağı: ").append(plugged == BatteryManager.BATTERY_PLUGGED_USB ? "USB" : plugged == BatteryManager.BATTERY_PLUGGED_AC ? "Adaptör" : Build.VERSION.SDK_INT >= 17 && plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS ? "Kablosuz" : plugged == 0 ? "Harici güç bağlı değil" : "Diğer").append("\n");
            int voltage = battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
            report.append("Batarya voltajı: ").append(voltage > 0 ? voltage + " mV" : "Erişilemiyor").append("\n");
            report.append("Android pil durumu: ").append(batteryHealth(battery.getIntExtra(BatteryManager.EXTRA_HEALTH, -1))).append("\n");
            BatteryManager batteryManager = (BatteryManager) getSystemService(BATTERY_SERVICE);
            if (batteryManager != null && Build.VERSION.SDK_INT >= 21) {
                int current = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
                report.append("Anlık batarya akımı: ").append(current == Integer.MIN_VALUE ? "Erişilemiyor"
                        : String.format(Locale.getDefault(), "%.0f mA • %s", Math.abs(current) / 1000f,
                        current > 0 ? "Şarj" : current < 0 ? "Deşarj" : "Akım yok")).append("\n");
            }
        }
        long reportFull = readSysfsValue("/sys/class/power_supply/battery/charge_full",
                "/sys/class/power_supply/Battery/charge_full");
        long reportDesign = readSysfsValue("/sys/class/power_supply/battery/charge_full_design",
                "/sys/class/power_supply/Battery/charge_full_design");
        long reportFullEnergy = readSysfsValue("/sys/class/power_supply/battery/energy_full");
        long reportDesignEnergy = readSysfsValue("/sys/class/power_supply/battery/energy_full_design");
        report.append("Tam dolum kapasitesi: ").append(reportFull > 0
                ? String.format(Locale.getDefault(), "%.0f mAh", reportFull / 1000f)
                : reportFullEnergy > 0 ? String.format(Locale.getDefault(), "%.2f Wh", reportFullEnergy / 1000000f)
                : "Üretici tarafından erişime açılmamış").append("\n");
        report.append("Tasarım kapasitesi: ").append(reportDesign > 0
                ? String.format(Locale.getDefault(), "%.0f mAh", reportDesign / 1000f)
                : reportDesignEnergy > 0 ? String.format(Locale.getDefault(), "%.2f Wh", reportDesignEnergy / 1000000f)
                : "Üretici tarafından erişime açılmamış").append("\n");
        if (reportFull > 0 && reportDesign > 0) {
            report.append("Tahmini pil sağlığı: ").append(String.format(Locale.getDefault(), "%.1f%%",
                    Math.min(100d, 100d * reportFull / reportDesign))).append("\n");
        } else report.append("Tahmini pil sağlığı: Kapasite verisi erişilebilir değil\n");
        long reportCycles = readSysfsValue("/sys/class/power_supply/battery/cycle_count",
                "/sys/class/power_supply/Battery/cycle_count");
        report.append("Şarj döngüsü: ").append(reportCycles >= 0 ? String.valueOf(reportCycles)
                : "Üretici tarafından erişime açılmamış").append("\n");
        report.append("Not: Pil sağlığı kapasite verilerinden tahmin edilir; resmî servis testi değildir.\n");
        SensorManager sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        report.append("Sensör sayısı: ").append(sm == null ? "Erişilemiyor" : sm.getSensorList(Sensor.TYPE_ALL).size()).append("\n");
        report.append("İşlemci sıcaklığı: ").append(readSocTemperature()).append("\n");
        report.append("\nNot: Bazı değerler cihaz üreticisi tarafından uygulamalara açılmadığında erişilemeyebilir.");
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Cihaz Merkezi - Sistem Raporu");
        send.putExtra(Intent.EXTRA_TEXT, report.toString());
        startActivity(Intent.createChooser(send, "Sistem raporunu paylaş"));
    }

    private TextView cpuBenchText, ramBenchText, diskBenchText, benchmarkNoteText, historyBenchText;

    private void addPerformancePanel() {
        LinearLayout panel = panel("PERFORMANS");
        addDescription(panel, "CPU hesaplama, RAM yazma ve uygulama önbelleğine dosya yazıp senkronize etme testlerini ayrı ayrı ölçer. Sonuçlar yaklaşık yerel ölçümlerdir; cihazlar arası kesin kıyas değildir.");
        cpuBenchText = text("Henüz test yapılmadı", 12, WHITE, true);
        addRowView(panel, "CPU testi", cpuBenchText);
        ramBenchText = text("Henüz test yapılmadı", 12, WHITE, true);
        addRowView(panel, "RAM yazma testi", ramBenchText);
        diskBenchText = text("Henüz test yapılmadı", 12, WHITE, true);
        addRowView(panel, "Depolama yazma testi", diskBenchText);
        benchmarkNoteText = text("Toplam puan kullanılmıyor; üç ölçüm ayrı değerlendirilir.", 11, TEAL, true);
        addRowView(panel, "Değerlendirme", benchmarkNoteText);
        historyBenchText = text(loadBenchmarkHistory(), 10, MUTED, false);
        addRowView(panel, "Son test geçmişi", historyBenchText);
        Button run = new Button(this);
        benchmarkButton = run;
        run.setText("Performans testini başlat");
        run.setAllCaps(false);
        run.setOnClickListener(v -> runBenchmarks(run));
        panel.addView(run, params(-1, dp(46), dp(8), 0, 0, 0));
        TextView note = text("CPU: 0,9 saniyelik asal sayı hesabı (asal sayı/sn). RAM: 8 MiB belleğe yazma (MiB/sn). Depolama: önbelleğe 2 MiB yazıp diske senkronize etme (MiB/sn). Testler kısa ve sınırlıdır; sonuçlar sıcaklık, arka plan yükü ve depolama önbelleğinden etkilenebilir.", 10, MUTED, false);
        note.setPadding(0, dp(8), 0, 0);
        panel.addView(note);
    }

    private void runBenchmarks(Button button) {
        if (!activityStarted) return;
        if (benchmarkThread != null && benchmarkThread.isAlive()) {
            android.widget.Toast.makeText(this, "Önceki test henüz durduruluyor. Birkaç saniye sonra tekrar dene.", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        benchmarkButton = button;
        button.setEnabled(false);
        button.setText("Test çalışıyor…");
        Thread worker = new Thread(() -> {
            double cpuRate = 0d, ramSpeed = 0d, diskSpeed = -1d;
            File temp = new File(getCacheDir(), "tbm-benchmark.tmp");
            try {
                long cpuStart = System.nanoTime(), cpuEndTarget = cpuStart + 900_000_000L;
                int primes = 0, number = 2;
                while (System.nanoTime() < cpuEndTarget) {
                    if (Thread.currentThread().isInterrupted() || !activityStarted) return;
                    if (isPrime(number)) primes++;
                    number++;
                }
                cpuRate = primes / Math.max(0.000001d, (System.nanoTime() - cpuStart) / 1_000_000_000d);
                if (Thread.currentThread().isInterrupted() || !activityStarted) return;
                byte[] memory = new byte[8 * 1024 * 1024];
                long ramStart = System.nanoTime();
                for (int i = 0; i < memory.length; i++) {
                    if ((i & 65535) == 0 && (Thread.currentThread().isInterrupted() || !activityStarted)) return;
                    memory[i] = (byte) (i & 0xff);
                }
                ramSpeed = (memory.length / (1024d * 1024d)) /
                        Math.max(0.000001d, (System.nanoTime() - ramStart) / 1_000_000_000d);
                if (Thread.currentThread().isInterrupted() || !activityStarted) return;
                byte[] chunk = new byte[65536];
                long diskStart = System.nanoTime();
                try (FileOutputStream fileOut = new FileOutputStream(temp);
                     BufferedOutputStream out = new BufferedOutputStream(fileOut)) {
                    for (int i = 0; i < 32; i++) {
                        if (Thread.currentThread().isInterrupted() || !activityStarted) return;
                        out.write(chunk);
                    }
                    out.flush();
                    fileOut.getFD().sync();
                    diskSpeed = 2d / Math.max(0.000001d, (System.nanoTime() - diskStart) / 1_000_000_000d);
                }
            } catch (Exception ignored) {
                // Durdurulan veya başarısız ölçüm geçmişe kaydedilmez.
            } finally {
                if (temp.exists() && !temp.delete()) temp.deleteOnExit();
            }
            if (Thread.currentThread().isInterrupted() || !activityStarted) return;
            final double c = cpuRate, r = ramSpeed, d = diskSpeed;
            String cpuResult = c > 0d && Double.isFinite(c)
                    ? String.format(Locale.getDefault(), "%.0f asal sayı/sn", c) : "Test tamamlanamadı";
            String ramResult = r > 0d && Double.isFinite(r)
                    ? String.format(Locale.getDefault(), "%.1f MiB/sn", r) : "Test tamamlanamadı";
            String diskResult = d > 0d && Double.isFinite(d)
                    ? String.format(Locale.getDefault(), "%.1f MiB/sn", d) : "Test tamamlanamadı";

            // Üç ölçümün tamamı başarılı değilse kısmi sonuç geçmişe eklenmez.
            boolean benchmarkSucceeded = c > 0d && Double.isFinite(c)
                    && r > 0d && Double.isFinite(r)
                    && d > 0d && Double.isFinite(d);
            if (!benchmarkSucceeded) {
                if (benchmarkThread == Thread.currentThread()) benchmarkThread = null;
                runOnUiThread(() -> {
                    if (!activityStarted || isFinishing() || isDestroyed()) return;
                    if (cpuBenchText != null) cpuBenchText.setText(cpuResult);
                    if (ramBenchText != null) ramBenchText.setText(ramResult);
                    if (diskBenchText != null) diskBenchText.setText(diskResult);
                    if (benchmarkNoteText != null) benchmarkNoteText.setText(
                            "Test tamamlanamadı • Eksik ölçüm geçmişe kaydedilmedi.");
                    button.setEnabled(true);
                    button.setText("Performans testini tekrar çalıştır");
                });
                return;
            }

            String old = loadBenchmarkHistory();
            String entry = new java.text.SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(new java.util.Date())
                    + " • CPU " + cpuResult + " • RAM " + ramResult + " • Depolama " + diskResult;
            String[] rows = (entry + (old.isEmpty() ? "" : "\n" + old)).split("\n");
            StringBuilder kept = new StringBuilder();
            for (int i = 0; i < Math.min(5, rows.length); i++) {
                if (i > 0) kept.append("\n");
                kept.append(rows[i]);
            }
            synchronized (this) {
                if (!activityStarted || Thread.currentThread().isInterrupted()) return;
                getSharedPreferences("benchmark", MODE_PRIVATE).edit().putString("history", kept.toString()).apply();
            }
            if (benchmarkThread == Thread.currentThread()) benchmarkThread = null;
            runOnUiThread(() -> {
                if (!activityStarted || isFinishing() || isDestroyed()) return;
                if (cpuBenchText != null) cpuBenchText.setText(cpuResult);
                if (ramBenchText != null) ramBenchText.setText(ramResult);
                if (diskBenchText != null) diskBenchText.setText(diskResult);
                if (benchmarkNoteText != null) benchmarkNoteText.setText("Toplam puan yok • CPU, RAM ve depolama ayrı ölçülür.");
                if (historyBenchText != null) historyBenchText.setText(kept.toString());
                button.setEnabled(true);
                button.setText("Performans testini tekrar çalıştır");
            });
        }, "TBM-Benchmark");
        benchmarkThread = worker;
        worker.start();
    }

    private boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) if (n % i == 0) return false;
        return true;
    }

    private String loadBenchmarkHistory() {
        return getSharedPreferences("benchmark", MODE_PRIVATE).getString("history", "Henüz test geçmişi yok.");
    }

    private void addScreenPanel() {
        LinearLayout panel = panel("EKRAN");
        addDescription(panel, "Ekran çözünürlüğünü, piksel yoğunluğunu ve yönünü gösterir; renk ve dokunmatik testleriyle ekranı kontrol etmene yardımcı olur.");
        addRow(panel, "Çözünürlük", screenResolution());
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        addRow(panel, "Piksel yoğunluğu", metrics.densityDpi + " dpi");
        addRow(panel, "Ekran ölçeği", String.format(Locale.getDefault(), "%.2fx", metrics.density));
        float refreshRate = getWindowManager().getDefaultDisplay().getRefreshRate();
        addRow(panel, "Yenileme hızı", refreshRate > 0f
                ? String.format(Locale.getDefault(), "%.1f Hz", refreshRate) : "Erişilemiyor");
        addRow(panel, "Yön", getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE ? "Yatay" : "Dikey");
        Button color = new Button(this); color.setText("Renk testi"); color.setAllCaps(false);
        color.setOnClickListener(v -> showColorTest());
        panel.addView(color, params(-1, dp(44), dp(8), 0, 0, dp(6)));
        Button touch = new Button(this); touch.setText("Dokunmatik testini başlat"); touch.setAllCaps(false);
        touch.setOnClickListener(v -> showTouchTest());
        panel.addView(touch, params(-1, dp(44), 0, 0, 0, 0));
    }

    private void showColorTest() {
        ColorTestView view = new ColorTestView(this);
        new AlertDialog.Builder(this).setTitle("Ekran renk testi")
                .setMessage("Renkleri değiştirmek için test alanına dokun.")
                .setView(view).setPositiveButton("Kapat", null).show();
    }

    private void showTouchTest() {
        TouchTestView view = new TouchTestView(this);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Dokunmatik test")
                .setMessage("Ekranın farklı noktalarına dokun. Temizle düğmesi işaretleri siler; pencere açık kalır.")
                .setView(view).setPositiveButton("Temizle", null)
                .setNegativeButton("Kapat", null).create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> view.clearPoints()));
        dialog.show();
    }

    private class ColorTestView extends View {
        private final int[] colors = {Color.WHITE, Color.BLACK, Color.RED, Color.GREEN, Color.BLUE, Color.GRAY, Color.CYAN, Color.MAGENTA, Color.YELLOW};
        private int index = 0;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ColorTestView(Context context) { super(context); setMinimumHeight(dp(260)); setOnTouchListener((v, event) -> { if (event.getAction() == MotionEvent.ACTION_UP) { index = (index + 1) % colors.length; invalidate(); } return true; }); }
        @Override protected void onDraw(Canvas canvas) { super.onDraw(canvas); canvas.drawColor(colors[index]); paint.setColor(index == 0 || index == 8 ? Color.BLACK : Color.WHITE); paint.setTextSize(dp(15)); canvas.drawText("Renk " + (index + 1) + " / " + colors.length + " • dokunarak değiştir", dp(12), dp(28), paint); }
    }

    private class TouchTestView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final java.util.ArrayList<float[]> points = new java.util.ArrayList<>();
        TouchTestView(Context context) { super(context); setMinimumHeight(dp(300)); setBackgroundColor(Color.rgb(245,248,252)); }
        @Override public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE || event.getAction() == MotionEvent.ACTION_POINTER_DOWN) {
                for (int i = 0; i < event.getPointerCount() && points.size() < 3000; i++) {
                    points.add(new float[]{event.getX(i), event.getY(i)});
                }
                invalidate(); return true;
            }
            return true;
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas); paint.setColor(Color.rgb(215,224,235)); paint.setStrokeWidth(dp(1));
            for (int x = dp(30); x < getWidth(); x += dp(30)) canvas.drawLine(x, 0, x, getHeight(), paint);
            for (int y = dp(30); y < getHeight(); y += dp(30)) canvas.drawLine(0, y, getWidth(), y, paint);
            paint.setColor(Color.rgb(20,150,135)); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2));
            for (float[] p : points) canvas.drawCircle(p[0], p[1], dp(9), paint); paint.setStyle(Paint.Style.FILL);
        }
        void clearPoints() { points.clear(); invalidate(); }
    }
    private void addMemoryPanel() {
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(info);
        addCapacityPanel("BELLEK", info.totalMem, info.availMem, "RAM");
        LinearLayout panel = sectionTargets.get("BELLEK") instanceof LinearLayout ?
                (LinearLayout) sectionTargets.get("BELLEK") : null;
        if (panel != null) addRow(panel, "Bellek uyarısı", info.lowMemory ? "Sistem düşük bellek bildiriyor" : "Normal");
    }

    private void addStoragePanel() {
        try {
            StatFs stats = new StatFs(Environment.getDataDirectory().getAbsolutePath());
            addCapacityPanel("DEPOLAMA", stats.getTotalBytes(), stats.getAvailableBytes(), "Dahili depolama");
            LinearLayout panel = sectionTargets.get("DEPOLAMA") instanceof LinearLayout ?
                    (LinearLayout) sectionTargets.get("DEPOLAMA") : null;
            if (panel != null) {
                long total = stats.getTotalBytes();
                long available = stats.getAvailableBytes();
                int usedPercent = total > 0 ? (int)(100L * (total - available) / total) : 0;
                addRow(panel, "Depolama durumu", usedPercent >= 95 ? "Kritik derecede dolu" :
                        usedPercent >= 85 ? "Alan azalıyor" : "Normal");
            }
        } catch (Exception e) {
            LinearLayout panel = panel("DEPOLAMA");
            addRow(panel, "Dahili depolama", "Erişilemiyor");
        }
    }

    private void addCapacityPanel(String heading, long total, long available, String label) {
        LinearLayout panel = panel(heading);
        addDescription(panel, "Cihazın " + ("RAM".equals(label) ? "bellek kapasitesini ve kullanımını" : "dahili depolama kapasitesini ve boş alanını") + " gösterir; doluluk çubuğu alanın ne kadarının kullanıldığını belirtir.");
        if (total <= 0 || available < 0) { addRow(panel, label, "Erişilemiyor"); return; }
        long used = Math.max(0, total - available);
        int percent = (int) Math.max(0, Math.min(100, Math.round(100d * used / total)));
        addRow(panel, "Toplam " + label, formatBytes(total));
        addRow(panel, "Kullanılan alan", formatBytes(used));
        addRow(panel, "Kullanılabilir alan", formatBytes(available));
        TextView percentText = text(percent + "% dolu", 13, TEAL, true);
        percentText.setPadding(0, dp(5), 0, dp(4));
        panel.addView(percentText);
        ProgressBar bar = liveBar();
        bar.setProgress(percent, true);
        panel.addView(bar, new LinearLayout.LayoutParams(-1, dp(8)));
    }
    private void addLiveMonitorSection() {
        LinearLayout panel = panel("CANLI İZLEME");
        addDescription(panel, "İşlemci, RAM ve batarya gibi temel değerleri yaklaşık iki saniyede bir yenileyerek cihazın anlık durumunu gösterir.");
        liveCpuText = text("Ölçülüyor…", 15, TEAL, true);
        liveCpuBar = liveBar();
        addLiveMetric(panel, "İşlemci kullanımı", liveCpuText, liveCpuBar);
        liveRamText = text("Ölçülüyor…", 15, TEAL, true);
        liveRamBar = liveBar();
        addLiveMetric(panel, "Kullanılan RAM", liveRamText, liveRamBar);
        liveBatteryText = text("Ölçülüyor…", 15, TEAL, true);
        liveBatteryBar = liveBar();
        addLiveMetric(panel, "Batarya seviyesi", liveBatteryText, liveBatteryBar);
        liveBatteryStateText = text("Ölçülüyor…", 13, WHITE, true);
        addLiveMetric(panel, "Şarj durumu", liveBatteryStateText, null);
        liveBatteryTempText = text("Ölçülüyor…", 13, WHITE, true);
        addLiveMetric(panel, "Batarya sıcaklığı", liveBatteryTempText, null);
        liveTempText = text("Ölçülüyor…", 15, TEAL, true);
        addLiveMetric(panel, "İşlemci / SoC sıcaklığı", liveTempText, null);
        TextView note = text("Değerler yaklaşık 2 saniyede bir yenilenir. GPU yükü Android tarafından her cihazda uygulamalara açılmadığı için burada gösterilmez.", 10, MUTED, false);
        note.setPadding(0, dp(8), 0, 0);
        panel.addView(note);
    }

    private ProgressBar liveBar() {
        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgressTintList(ColorStateList.valueOf(TEAL));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.rgb(39, 57, 79)));
        bar.setIndeterminate(false);
        return bar;
    }

    private void addLiveMetric(LinearLayout panel, String label, TextView value, ProgressBar bar) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(0, dp(5), 0, dp(9));
        block.addView(text(label, 11, MUTED, false));
        value.setPadding(0, dp(2), 0, dp(3));
        block.addView(value);
        if (bar != null) block.addView(bar, new LinearLayout.LayoutParams(-1, dp(7)));
        panel.addView(block);
    }

    private void startLiveMonitoring() {
        if (!activityStarted || isFinishing()) return;
        liveMonitoring = true;
        liveHandler.removeCallbacks(liveUpdateTask);
        liveHandler.post(liveUpdateTask);
    }

    private final Runnable liveUpdateTask = new Runnable() {
        @Override public void run() {
            if (!liveMonitoring || isFinishing() || liveUpdateInFlight) return;
            liveUpdateInFlight = true;
            final int requestGeneration = liveGeneration;
            Thread worker = new Thread(() -> {
                String cpu = "Erişilemiyor";
                int ramPercent = -1, batteryPercent = -1, batteryStatus = -1, batteryTemp = -1;
                long usedRam = 0, totalRam = 0;
                String temperature = cachedSocTemperature;
                try {
                    cpu = measureCpu();
                    ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                    ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
                    if (am != null) {
                        am.getMemoryInfo(memory);
                        ramPercent = memory.totalMem > 0 ? (int) Math.round(100d * (memory.totalMem - memory.availMem) / memory.totalMem) : -1;
                        usedRam = Math.max(0, memory.totalMem - memory.availMem);
                        totalRam = memory.totalMem;
                    }
                    Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                    if (battery != null) {
                        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                        if (level >= 0 && scale > 0) batteryPercent = level * 100 / scale;
                        batteryStatus = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                        batteryTemp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
                    }
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastSocTemperatureRead >= 5000) {
                        cachedSocTemperature = readSocTemperature();
                        lastSocTemperatureRead = now;
                    }
                    temperature = cachedSocTemperature;
                } catch (Exception ignored) { }
                final String cpuValue = cpu;
                final int ram = ramPercent, batteryLevel = batteryPercent;
                final int chargeStatus = batteryStatus, chargeTemp = batteryTemp;
                final long used = usedRam, total = totalRam;
                final String tempValue = temperature;
                if (!activityStarted || !liveMonitoring || requestGeneration != liveGeneration || Thread.currentThread().isInterrupted()) {
                    liveUpdateInFlight = false;
                    return;
                }
                runOnUiThread(() -> {
                    try {
                        if (activityStarted && liveMonitoring && requestGeneration == liveGeneration && !isFinishing() && !isDestroyed() && liveCpuText != null) {
                            liveCpuText.setText(cpuValue);
                            int cpuPercent = parsePercent(cpuValue);
                            if (cpuPercent >= 0) liveCpuBar.setProgress(cpuPercent, true);
                            liveRamText.setText(ram >= 0 ? ram + "% • " + formatBytes(used) + " / " + formatBytes(total) : "Erişilemiyor");
                            if (ram >= 0) liveRamBar.setProgress(ram, true);
                            liveBatteryText.setText(batteryLevel >= 0 ? batteryLevel + "%" : "Erişilemiyor");
                            if (batteryLevel >= 0 && liveBatteryBar != null) {
                                liveBatteryBar.setProgress(batteryLevel, true);
                                int batteryColor = batteryLevel <= 15 ? Color.rgb(255, 91, 105)
                                        : batteryLevel <= 30 ? Color.rgb(255, 183, 77) : TEAL;
                                liveBatteryBar.setProgressTintList(ColorStateList.valueOf(batteryColor));
                                liveBatteryText.setTextColor(batteryColor);
                                if (batterySectionBar != null) {
                                    batterySectionBar.setProgress(batteryLevel, true);
                                    batterySectionBar.setProgressTintList(ColorStateList.valueOf(batteryColor));
                                }
                            }
                            liveBatteryStateText.setText(chargeStatus == BatteryManager.BATTERY_STATUS_CHARGING ? "Şarj oluyor" : chargeStatus == BatteryManager.BATTERY_STATUS_FULL ? "Dolu" : chargeStatus == BatteryManager.BATTERY_STATUS_DISCHARGING ? "Deşarj oluyor" : chargeStatus == BatteryManager.BATTERY_STATUS_NOT_CHARGING ? "Şarj olmuyor" : "Bilinmiyor");
                            liveBatteryTempText.setText(chargeTemp >= 0 ? String.format(Locale.getDefault(), "%.1f °C", chargeTemp / 10f) : "Erişilemiyor");
                            liveTempText.setText(tempValue);
                            if (cpuUsageValue != null) cpuUsageValue.setText(cpuValue);
                        }
                    } finally {
                        liveUpdateInFlight = false;
                        if (activityStarted && liveMonitoring && requestGeneration == liveGeneration && !isFinishing() && !isDestroyed()) liveHandler.postDelayed(liveUpdateTask, 2000);
                    }
                });
            }, "TBM-Live-Monitor");
            liveUpdateThread = worker;
            worker.start();
        }
    };

    private int parsePercent(String value) {
        try { return Math.max(0, Math.min(100, Math.round(Float.parseFloat(value.replace("%", "").replace(",", "."))))); }
        catch (Exception e) { return -1; }
    }

    @Override protected void onStart() {
        super.onStart();
        synchronized (this) { activityStarted = true; }
        if (liveCpuText != null) startLiveMonitoring();
        if (gpuInfoTarget != null && "Ölçülüyor…".equals(cachedGpuInfo)) loadGpuInfoAsync(gpuInfoTarget);
    }

    @Override protected void onStop() {
        synchronized (this) { activityStarted = false; }
        liveMonitoring = false;
        liveGeneration++;
        liveHandler.removeCallbacks(liveUpdateTask);
        Thread live = liveUpdateThread;
        if (live != null) live.interrupt();
        liveUpdateInFlight = false;
        Thread benchmark = benchmarkThread;
        if (benchmark != null) benchmark.interrupt();
        if (benchmarkButton != null) {
            benchmarkButton.setEnabled(true);
            benchmarkButton.setText("Test durduruldu • Tekrar başlat");
        }
        gpuRequestGeneration++;
        gpuInfoLoading = false;
        reportSharePending = false;
        Thread gpu = gpuInfoThread;
        if (gpu != null) gpu.interrupt();
        Thread cpu = cpuRefreshThread;
        if (cpu != null) cpu.interrupt();
        super.onStop();
    }

    @Override protected void onDestroy() {
        synchronized (this) { activityStarted = false; }
        liveMonitoring = false;
        liveGeneration++;
        gpuRequestGeneration++;
        reportSharePending = false;
        liveHandler.removeCallbacksAndMessages(null);
        Thread[] workers = {liveUpdateThread, benchmarkThread, gpuInfoThread, cpuRefreshThread};
        for (Thread worker : workers) if (worker != null) worker.interrupt();
        super.onDestroy();
    }
    private void addSection(String name, String... pairs) {
        LinearLayout panel = panel(name);
        addDescription(panel, sectionDescription(name));
        for (int i=0;i+1<pairs.length;i+=2) addRow(panel,pairs[i],pairs[i+1]);
    }

    private void addBatterySection() {
        LinearLayout panel = panel("BATARYA");
        addDescription(panel, "Şarj seviyesini, sıcaklığı, güç kaynağını ve cihazın erişime açtığı pil kapasitesi bilgilerini gösterir. Pil sağlığı değeri erişilebilen kapasite verilerinden tahmin edilir.");
        Intent battery = registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) {
            addRow(panel,"Batarya bilgisi","Erişilemiyor");
            return;
        }
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE,-1);
        int batteryPercent = level >= 0 && scale > 0 ? Math.max(0, Math.min(100, level * 100 / scale)) : -1;
        addRow(panel,"Şarj seviyesi",batteryPercent >= 0 ? batteryPercent + "%" : "Erişilemiyor");
        if (batteryPercent >= 0) {
            batterySectionBar = liveBar();
            batterySectionBar.setProgress(batteryPercent, true);
            int batteryColor = batteryPercent <= 15 ? Color.rgb(255, 91, 105)
                    : batteryPercent <= 30 ? Color.rgb(255, 183, 77) : TEAL;
            batterySectionBar.setProgressTintList(ColorStateList.valueOf(batteryColor));
            panel.addView(batterySectionBar, new LinearLayout.LayoutParams(-1, dp(8)));
        }
        int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
        String state = status==BatteryManager.BATTERY_STATUS_CHARGING ? "Şarj oluyor" :
                status==BatteryManager.BATTERY_STATUS_FULL ? "Dolu" :
                status==BatteryManager.BATTERY_STATUS_DISCHARGING ? "Deşarj oluyor" :
                status==BatteryManager.BATTERY_STATUS_NOT_CHARGING ? "Şarj olmuyor" : "Bilinmiyor";
        addRow(panel,"Şarj durumu",state);
        int plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        String powerSource = plugged == BatteryManager.BATTERY_PLUGGED_USB ? "USB" :
                plugged == BatteryManager.BATTERY_PLUGGED_AC ? "Adaptör" :
                Build.VERSION.SDK_INT >= 17 && plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS ? "Kablosuz" :
                plugged == 0 ? "Harici güç bağlı değil" : "Diğer";
        addRow(panel,"Güç kaynağı",powerSource);
        int health = battery.getIntExtra(BatteryManager.EXTRA_HEALTH,-1);
        addRow(panel,"Android pil durumu",batteryHealth(health));
        int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
        addRow(panel,"Batarya sıcaklığı",temp >= 0 ? String.format(Locale.getDefault(),"%.1f °C",temp/10f) : "Erişilemiyor");
        int voltage = battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
        addRow(panel,"Voltaj",voltage > 0 ? String.format(Locale.getDefault(),"%.0f mV", (float)voltage) : "Erişilemiyor");
        String tech = battery.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
        addRow(panel,"Batarya teknolojisi",tech == null || tech.isEmpty() ? "Erişilemiyor" : tech);
        BatteryManager bm=(BatteryManager)getSystemService(BATTERY_SERVICE);
        if (bm != null && Build.VERSION.SDK_INT >= 21) {
            int current = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
            String currentText = current == Integer.MIN_VALUE ? "Erişilemiyor" :
                    String.format(Locale.getDefault(), "%.0f mA • %s", Math.abs(current) / 1000f,
                            current > 0 ? "Bataryaya doğru (şarj)" : current < 0 ? "Bataryadan dışarı (deşarj)" : "Akım yok");
            addRow(panel,"Anlık akım",currentText);
        }
        long full = readSysfsValue(
                "/sys/class/power_supply/battery/charge_full",
                "/sys/class/power_supply/Battery/charge_full");
        long design = readSysfsValue(
                "/sys/class/power_supply/battery/charge_full_design",
                "/sys/class/power_supply/Battery/charge_full_design");
        if (full > 0) addRow(panel,"Tam dolum kapasitesi",String.format(Locale.getDefault(),"%.0f mAh",full/1000f));
        else {
            long energyFull = readSysfsValue("/sys/class/power_supply/battery/energy_full");
            if (energyFull > 0) addRow(panel,"Tam dolum enerjisi",String.format(Locale.getDefault(),"%.2f Wh",energyFull/1000000f));
            else addRow(panel,"Tam dolum kapasitesi","Üretici tarafından erişime açılmamış");
        }
        if (design > 0) addRow(panel,"Tasarım kapasitesi",String.format(Locale.getDefault(),"%.0f mAh",design/1000f));
        else {
            long energyDesign = readSysfsValue("/sys/class/power_supply/battery/energy_full_design");
            if (energyDesign > 0) addRow(panel,"Tasarım enerjisi",String.format(Locale.getDefault(),"%.2f Wh",energyDesign/1000000f));
            else addRow(panel,"Tasarım kapasitesi","Üretici tarafından erişime açılmamış");
        }
        if (full > 0 && design > 0) {
            double healthPercent = Math.min(100d,100d*full/design);
            addRow(panel,"Tahmini pil sağlığı",String.format(Locale.getDefault(),"%.1f%%",healthPercent));
        } else addRow(panel,"Tahmini pil sağlığı","Kapasite verisi erişilebilir değil");
        long cycles = readSysfsValue(
                "/sys/class/power_supply/battery/cycle_count",
                "/sys/class/power_supply/Battery/cycle_count");
        addRow(panel,"Şarj döngüsü",cycles >= 0 ? (cycles > 0 ? String.valueOf(cycles) : "0") : "Üretici tarafından erişime açılmamış");
        TextView healthNote = text("Pil sağlığı, yalnızca üreticinin erişime açtığı tam dolum ve tasarım kapasitesi karşılaştırılarak tahmin edilir; Android'in resmî sağlık değerlendirmesi değildir.", 10, MUTED, false);
        healthNote.setPadding(0, dp(7), 0, 0);
        panel.addView(healthNote);
    }

    private long readSysfsValue(String... paths) {
        for (String path : paths) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(path));
                String line = reader.readLine();
                reader.close();
                if (line != null) return Long.parseLong(line.trim());
            } catch (Exception ignored) { }
        }
        return -1;
    }

    private void loadGpuInfoAsync(TextView target) {
        if (target != null) gpuInfoTarget = target;
        if (!activityStarted || isFinishing() || isDestroyed()) return;
        if (!"Ölçülüyor…".equals(cachedGpuInfo)) {
            if (target != null) target.setText(cachedGpuInfo);
            return;
        }
        if (gpuInfoLoading) return;
        gpuInfoLoading = true;
        final int requestGeneration = gpuRequestGeneration;
        Thread worker = new Thread(() -> {
            String result = gpuInfo();
            synchronized (this) {
                if (Thread.currentThread().isInterrupted() || !activityStarted || requestGeneration != gpuRequestGeneration) return;
                cachedGpuInfo = result;
                gpuInfoLoading = false;
            }
            if (gpuInfoThread == Thread.currentThread()) gpuInfoThread = null;
            runOnUiThread(() -> {
                if (!activityStarted || isFinishing() || isDestroyed() || requestGeneration != gpuRequestGeneration) return;
                if (target != null) target.setText(result);
                if (reportSharePending) {
                    reportSharePending = false;
                    shareSystemReportNow();
                }
            });
        }, "TBM-GPU-Info");
        gpuInfoThread = worker;
        worker.start();
    }

    private String gpuInfo() {
        EGL10 egl = null;
        EGLDisplay display = null;
        EGLContext context = null;
        EGLSurface surface = null;
        try {
            egl = (EGL10) EGLContext.getEGL();
            display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY);
            int[] version = new int[2];
            if (display == EGL10.EGL_NO_DISPLAY || !egl.eglInitialize(display,version))
                return "Grafik bilgisi alınamadı";
            int[] configAttrs = {EGL10.EGL_RENDERABLE_TYPE,4,EGL10.EGL_NONE};
            EGLConfig[] configs = new EGLConfig[1];
            int[] count = new int[1];
            if (!egl.eglChooseConfig(display,configAttrs,configs,1,count) || count[0] == 0)
                return "OpenGL ES bilgisi alınamadı";
            int[] contextAttrs = {0x3098,2,EGL10.EGL_NONE};
            context = egl.eglCreateContext(display,configs[0],EGL10.EGL_NO_CONTEXT,contextAttrs);
            int[] surfaceAttrs = {EGL10.EGL_WIDTH,1,EGL10.EGL_HEIGHT,1,EGL10.EGL_NONE};
            surface = egl.eglCreatePbufferSurface(display,configs[0],surfaceAttrs);
            if (context == EGL10.EGL_NO_CONTEXT || surface == EGL10.EGL_NO_SURFACE ||
                    !egl.eglMakeCurrent(display,surface,surface,context))
                return "Grafik bilgisi alınamadı";
            String renderer = GLES20.glGetString(GLES20.GL_RENDERER);
            String versionText = GLES20.glGetString(GLES20.GL_VERSION);
            if (renderer == null || renderer.trim().isEmpty()) return "Üretici tarafından erişime açılmamış";
            return versionText == null ? renderer : renderer + " • " + versionText;
        } catch (Exception e) {
            return "Erişilemiyor";
        } finally {
            if (egl != null && display != null && display != EGL10.EGL_NO_DISPLAY) {
                try {
                    egl.eglMakeCurrent(display,EGL10.EGL_NO_SURFACE,EGL10.EGL_NO_SURFACE,EGL10.EGL_NO_CONTEXT);
                    if (surface != null && surface != EGL10.EGL_NO_SURFACE) egl.eglDestroySurface(display,surface);
                    if (context != null && context != EGL10.EGL_NO_CONTEXT) egl.eglDestroyContext(display,context);
                    egl.eglTerminate(display);
                } catch (Exception ignored) { }
            }
        }
    }

    private String readSocTemperature() {
        try {
            java.io.File thermal = new java.io.File("/sys/class/thermal");
            java.io.File[] zones = thermal.listFiles();
            if (zones == null) return "Üretici tarafından erişime açılmamış";

            double hottest = -1;
            for (java.io.File zone : zones) {
                if (!zone.getName().startsWith("thermal_zone")) continue;

                String type;
                try (BufferedReader reader = new BufferedReader(
                        new FileReader(new java.io.File(zone, "type")))) {
                    type = reader.readLine();
                } catch (Exception ignored) {
                    continue;
                }

                if (!isCpuThermalZone(type)) continue;

                long raw = readSysfsValue(new java.io.File(zone, "temp").getAbsolutePath());
                double celsius = thermalValueToCelsius(raw);
                if (celsius >= 10d && celsius <= 125d) {
                    hottest = Math.max(hottest, celsius);
                }
            }

            return hottest >= 10d
                    ? String.format(Locale.getDefault(), "%.1f °C", hottest)
                    : "Üretici tarafından erişime açılmamış";
        } catch (Exception e) {
            return "Erişilemiyor";
        }
    }

    private boolean isCpuThermalZone(String type) {
        if (type == null || type.trim().isEmpty()) return false;

        // Ayraçları boşluğa çevirip tam terim eşleştir; "capacitance" gibi adlar seçilmez.
        String normalized = type.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
        if (normalized.isEmpty()) return false;

        // Yalnızca açıkça CPU/SoC/AP olarak tanımlanan bölgeleri kabul et.
        // "cluster" ve "tsens" tek başına GPU veya başka bileşenleri de gösterebilir.
        for (String token : normalized.split("\\s+")) {
            if ("cpu".equals(token) || "soc".equals(token) || "ap".equals(token)) {
                return true;
            }
        }
        return false;
    }

    private double thermalValueToCelsius(long raw) {
        if (raw >= 1000L && raw <= 125000L) {
            // Linux thermal sysfs arayüzünde yaygın biçim: miliderece Celsius.
            return raw / 1000d;
        }
        if (raw >= 10L && raw <= 125L) {
            // Bazı üreticiler doğrudan derece Celsius döndürür.
            return (double) raw;
        }
        // Birimi güvenle belirlenemeyen veya makul aralık dışındaki değerleri reddet.
        return -1d;
    }

    private String batteryHealth(int h) {
        switch(h) {
            case BatteryManager.BATTERY_HEALTH_GOOD: return "İyi";
            case BatteryManager.BATTERY_HEALTH_OVERHEAT: return "Aşırı sıcak";
            case BatteryManager.BATTERY_HEALTH_DEAD: return "Ömrünü tamamlamış";
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: return "Aşırı voltaj";
            case BatteryManager.BATTERY_HEALTH_COLD: return "Çok soğuk";
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE: return "Belirtilmemiş hata";
            default: return "Bilinmiyor";
        }
    }

    private void addThermalSection() {
        LinearLayout panel=panel("SİSTEM DURUMU");
        addDescription(panel, "Cihazın ısıl durumunu, işlemci sıcaklığını, güç tasarrufu ayarını ve erişilebilen grafik bilgilerini gösterir.");
        if (Build.VERSION.SDK_INT >= 29) {
            PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);
            if (pm != null) {
                int t=pm.getCurrentThermalStatus();
                String[] names={"Normal","Hafif","Orta","Ciddi","Kritik","Acil","Kapatma"};
                addRow(panel,"Termal durum",t>=0 && t<names.length ? names[t] : "Bilinmiyor");
            }
        } else addRow(panel,"Termal durum","Bu Android sürümünde sunulmuyor");
        addRow(panel,"İşlemci / SoC sıcaklığı",readSocTemperature());
        PowerManager powerManager=(PowerManager)getSystemService(POWER_SERVICE);
        if (powerManager != null) {
            addRow(panel,"Güç tasarrufu modu",powerManager.isPowerSaveMode() ? "Açık" : "Kapalı");
        }
        cpuUsageValue=text("Ölçülüyor…",13,TEAL,true);
        addRowView(panel,"Anlık CPU kullanımı",cpuUsageValue);
        TextView gpuValue = text(cachedGpuInfo, 12, WHITE, true);
        addRowView(panel, "Grafik işleyici (OpenGL)", gpuValue);
        TextView gpuNote = text("Bu bilgi grafik sürücüsünün bildirdiği renderer ve OpenGL ES sürümüdür; GPU kullanım yüzdesi değildir. Bazı cihazlarda yazılım renderer bilgisi dönebilir. GPU yükü bu uygulamada ölçülmez.", 10, MUTED, false);
        gpuNote.setPadding(0, dp(6), 0, 0);
        panel.addView(gpuNote);
        loadGpuInfoAsync(gpuValue);
    }

    private void addSensorsSection() {
        LinearLayout panel=panel("SENSÖRLER");
        addDescription(panel, "Telefonunda bulunan sensörleri listeler. Canlı test ile ivmeölçer, jiroskop, yakınlık ve diğer desteklenen sensörlerin tepkisini kontrol edebilirsin.");
        SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);
        if(sm==null){addRow(panel,"Sensörler","Erişilemiyor");return;}
        List<Sensor> sensors=sm.getSensorList(Sensor.TYPE_ALL);
        addRow(panel,"Algılanan sensör sayısı",String.valueOf(sensors.size()));
        StringBuilder names=new StringBuilder();
        for(Sensor s:sensors) {
            if(names.length()>0) names.append(" • ");
            names.append(s.getName());
        }
        addRow(panel,"Sensör listesi",names.length()==0 ? "Sensör bulunamadı" : names.toString());
        Button test = new Button(this); test.setText("Sensörleri canlı test et"); test.setAllCaps(false);
        test.setOnClickListener(v -> showSensorTests());
        panel.addView(test, params(-1, dp(44), dp(8), 0, 0, 0));
    }

    private void showSensorTests() {
        SensorManager manager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (manager == null) return;
        int[] types = {Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE, Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_LIGHT, Sensor.TYPE_PROXIMITY, Sensor.TYPE_PRESSURE, Sensor.TYPE_ROTATION_VECTOR};
        String[] labels = {"İvmeölçer", "Jiroskop", "Manyetik alan", "Işık", "Yakınlık", "Basınç", "Dönüş vektörü"};
        LinearLayout list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        Map<Sensor, TextView> outputs = new LinkedHashMap<>();
        for (int i = 0; i < types.length; i++) {
            Sensor sensor = manager.getDefaultSensor(types[i]);
            TextView value = text(labels[i] + ": " + (sensor == null ? "Bu sensör cihazda yok" : "Veri bekleniyor…"), 12, WHITE, true);
            value.setPadding(dp(8), dp(9), dp(8), dp(9)); list.addView(value);
            if (sensor != null) outputs.put(sensor, value);
        }
        ScrollView container = new ScrollView(this); container.addView(list);
        SensorEventListener listener = new SensorEventListener() {
            @Override public void onSensorChanged(SensorEvent event) {
                TextView target = outputs.get(event.sensor); if (target == null) return;
                StringBuilder value = new StringBuilder();
                for (int i = 0; i < event.values.length; i++) { if (i > 0) value.append("  •  "); value.append(String.format(Locale.getDefault(), "%.2f", event.values[i])); }
                String unit = sensorUnit(event.sensor.getType());
                target.setText(event.sensor.getName() + ": " + value + (unit.isEmpty() ? "" : " " + unit));
            }
            @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }
        };
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Canlı sensör testi")
                .setMessage("Telefonu hareket ettir veya sensörlerin önünü kapat. Değerler geldikçe güncellenir.")
                .setView(container).setPositiveButton("Kapat", null).create();
        dialog.setOnDismissListener(d -> manager.unregisterListener(listener)); dialog.show();
        for (Sensor sensor : outputs.keySet()) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI);
    }

    private String sensorUnit(int type) {
        switch (type) {
            case Sensor.TYPE_ACCELEROMETER: return "m/s²";
            case Sensor.TYPE_GYROSCOPE: return "rad/s";
            case Sensor.TYPE_MAGNETIC_FIELD: return "µT";
            case Sensor.TYPE_LIGHT: return "lux";
            case Sensor.TYPE_PROXIMITY: return "cm";
            case Sensor.TYPE_PRESSURE: return "hPa";
            default: return "";
        }
    }

    private void addSectionNavigation() {
        navigationChips.clear();
        navigationScroll = new HorizontalScrollView(this);
        navigationScroll.setHorizontalScrollBarEnabled(false);
        navigationScroll.setFillViewport(false);
        LinearLayout.LayoutParams navParams = params(-1, dp(48), 0, 0, 0, dp(10));
        root.addView(navigationScroll, navParams);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        navigationScroll.addView(chips, new HorizontalScrollView.LayoutParams(-2, -1));
        String[][] items = {
                {"Canlı", "CANLI İZLEME"}, {"Cihaz", "CİHAZ"}, {"İşlemci", "İŞLEMCİ"}, {"Bellek", "BELLEK"},
                {"Depolama", "DEPOLAMA"}, {"Ekran", "EKRAN"}, {"Batarya", "BATARYA"},
                {"Sistem", "SİSTEM DURUMU"}, {"Sensörler", "SENSÖRLER"}, {"Performans", "PERFORMANS"}, {"Rapor", "SİSTEM RAPORU"}
        };
        for (String[] item : items) {
            TextView chip = text(item[0], 12, WHITE, true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(14), 0, dp(14), 0);
            chip.setBackground(card(Color.rgb(23, 43, 68), Color.rgb(48, 77, 110)));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, dp(38));
            cp.rightMargin = dp(8);
            chips.addView(chip, cp);
            navigationChips.put(item[1], chip);
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setOnClickListener(v -> {
                chip.animate().cancel();
                chip.setScaleX(0.96f);
                chip.setScaleY(0.96f);
                chip.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
                scrollToSection(item[1]);
            });
        }
    }

    private void scrollToSection(String heading) {
        View target = sectionTargets.get(heading);
        if (target == null || scroll == null) return;
        if (heading.equals(pinnedSection)) {
            pinnedSection = null;
            updateNavigationSelection(null);
            scroll.smoothScrollTo(0, returnScrollY);
            return;
        }
        if (pinnedSection == null) returnScrollY = scroll.getScrollY();
        pinnedSection = heading;
        updateNavigationSelection(heading);
        target.post(() -> {
            int[] location = new int[2];
            target.getLocationInWindow(location);
            int[] scrollLocation = new int[2];
            scroll.getLocationInWindow(scrollLocation);
            int destination = Math.max(0, scroll.getScrollY() + location[1] - scrollLocation[1] - dp(8));
            scroll.smoothScrollTo(0, destination);
            TextView selected = navigationChips.get(heading);
            if (selected != null && navigationScroll != null) {
                int horizontalTarget = Math.max(0, selected.getLeft() - (navigationScroll.getWidth() - selected.getWidth()) / 2);
                navigationScroll.smoothScrollTo(horizontalTarget, 0);
            }
        });
    }

    private void updateNavigationSelection(String selectedHeading) {
        for (Map.Entry<String, TextView> entry : navigationChips.entrySet()) {
            boolean selected = entry.getKey().equals(selectedHeading);
            TextView chip = entry.getValue();
            chip.setTextColor(selected ? Color.rgb(7, 20, 35) : WHITE);
            chip.setBackground(card(selected ? TEAL : Color.rgb(23, 43, 68),
                    selected ? TEAL : Color.rgb(48, 77, 110)));
        }
    }

    private void addDescription(LinearLayout panel, String description) {
        TextView detail = text(description, 11, MUTED, false);
        detail.setLineSpacing(dp(2), 1.0f);
        detail.setPadding(0, 0, 0, dp(9));
        panel.addView(detail);
    }

    private String sectionDescription(String name) {
        switch (name) {
            case "CİHAZ": return "Telefonunun modelini, üreticisini ve Android sürümünü gösterir.";
            case "İŞLEMCİ": return "Cihazın işlemci (SoC) modelini, desteklenen mimariyi ve kullanılabilir işlemci çekirdeği sayısını gösterir.";
            default: return "Bu bölüm, cihazına ait ilgili sistem bilgilerini görüntüler.";
        }
    }

    private LinearLayout panel(String heading) {
        LinearLayout box=new LinearLayout(this);
        sectionTargets.put(heading, box);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14),dp(13),dp(14),dp(12));
        box.setBackground(card(PANEL,Color.rgb(39,65,98)));
        content.addView(box,params(-1,-2,0,0,0,dp(11)));
        TextView h=text(heading,10,TEAL,true);
        h.setPadding(0,0,0,dp(7));
        box.addView(h);
        return box;
    }

    private void addRow(LinearLayout box,String label,String value) {
        TextView v=text(value,13,WHITE,true);
        addRowView(box,label,v);
    }

    private void addRowView(LinearLayout box,String label,TextView value) {
        LinearLayout row=new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0,dp(5),0,dp(6));
        TextView l=text(label,11,MUTED,false);
        row.addView(l);
        value.setPadding(0,dp(2),0,0);
        row.addView(value);
        box.addView(row);
    }

    private String socName() {
        if (Build.VERSION.SDK_INT >= 31) {
            String soc = Build.SOC_MODEL;
            if (soc != null && !soc.isEmpty() && !"unknown".equalsIgnoreCase(soc)) return soc;
        }
        return "Üretici tarafından bildirilmedi";
    }

    private String totalRam() {
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
        if(am==null)return "Erişilemiyor";
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        return formatBytes(mi.totalMem);
    }
    private String availableRam() {
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
        if(am==null)return "Erişilemiyor";
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        return formatBytes(mi.availMem);
    }
    private String storageTotal() {
        try { StatFs s=new StatFs(Environment.getDataDirectory().getAbsolutePath());return formatBytes(s.getTotalBytes()); }
        catch(Exception e){return "Erişilemiyor";}
    }
    private String storageFree() {
        try { StatFs s=new StatFs(Environment.getDataDirectory().getAbsolutePath());return formatBytes(s.getAvailableBytes()); }
        catch(Exception e){return "Erişilemiyor";}
    }
    private String screenResolution() {
        DisplayMetrics m=new DisplayMetrics();
        ((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
        return m.widthPixels+" × "+m.heightPixels+" piksel";
    }
    private String screenRefresh() {
        float f=getWindowManager().getDefaultDisplay().getRefreshRate();
        return String.format(Locale.getDefault(),"%.0f Hz",f);
    }
    private String formatBytes(long n) {
        if(n<=0)return "Erişilemiyor";
        double gb=n/(1024d*1024d*1024d);
        return String.format(Locale.getDefault(),"%.2f GB",gb);
    }
    private void refreshCpuUsage() {
        final TextView target=cpuUsageValue;
        if(target==null || !activityStarted)return;
        Thread old = cpuRefreshThread;
        if(old != null && old.isAlive()) old.interrupt();
        Thread worker = new Thread(() -> {
            String result=measureCpu();
            if (Thread.currentThread().isInterrupted() || !activityStarted) return;
            runOnUiThread(() -> {
                if(activityStarted && !isFinishing() && !isDestroyed() && target==cpuUsageValue) target.setText(result);
                if (cpuRefreshThread == Thread.currentThread()) cpuRefreshThread = null;
            });
        }, "TBM-CPU-Refresh");
        cpuRefreshThread=worker;
        worker.start();
    }
    private String measureCpu() {
        try {
            long[] a=readCpu();Thread.sleep(350);long[] b=readCpu();
            long total=(b[0]-a[0])+(b[1]-a[1])+(b[2]-a[2])+(b[3]-a[3])+(b[4]-a[4])+(b[5]-a[5])+(b[6]-a[6])+(b[7]-a[7]);
            long idle=(b[3]-a[3])+(b[4]-a[4]);
            if(total<=0)return "Erişilemiyor";
            return String.format(Locale.getDefault(),"%.1f%%",100d*(total-idle)/total);
        } catch(Exception e){return "Erişilemiyor";}
    }
    private long[] readCpu() throws Exception {
        BufferedReader r=new BufferedReader(new FileReader("/proc/stat"));
        String line=r.readLine();r.close();
        String[] p=line.trim().split("\\s+");long[] v=new long[8];
        for(int i=0;i<8 && i+1<p.length;i++)v[i]=Long.parseLong(p[i+1]);
        return v;
    }
    private TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private GradientDrawable card(int color,int stroke) {
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));
        d.setStroke(dp(1),stroke);return d;
    }
    private LinearLayout.LayoutParams params(int w,int h,int top,int left,int right,int bottom) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);
        p.topMargin=top;p.leftMargin=left;p.rightMargin=right;p.bottomMargin=bottom;return p;
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
}