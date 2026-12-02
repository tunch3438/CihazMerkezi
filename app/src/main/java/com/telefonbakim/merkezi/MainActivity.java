package com.telefonbakim.merkezi;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.database.Cursor;
import android.provider.DocumentsContract;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.ComponentName;
import android.os.IBinder;
import rikka.shizuku.Shizuku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 13, 29), panel = Color.rgb(18, 30, 52), muted = Color.rgb(157, 177, 205), white = Color.rgb(242, 248, 255), teal = Color.rgb(45, 224, 199), blue = Color.rgb(56, 139, 255), violet = Color.rgb(130, 105, 255);
    private LinearLayout root, content, appList;
    private final Set<String> selected = new HashSet<>();
    private final List<ApplicationInfo> apps = new ArrayList<>();
    private final List<String> bulkQueue = new ArrayList<>();
    private ICacheService cacheService;
    private boolean serviceBound = false;
    private AlertDialog progressDialog;
    private int clearedCount = 0;
    private int failedCount = 0;
    private static final int SHIZUKU_PERMISSION_REQUEST = 4217;
    private final Shizuku.OnRequestPermissionResultListener permissionListener = (requestCode, grantResult) -> {
        if (requestCode == SHIZUKU_PERMISSION_REQUEST) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) bindCacheService();
            else toast("Shizuku izni verilmedi. Önbellek temizlenmedi.");
        }
    };
    private final android.content.ServiceConnection userServiceConnection = new android.content.ServiceConnection() {
        @Override public void onServiceConnected(ComponentName componentName, IBinder binder) {
            cacheService = ICacheService.Stub.asInterface(binder);
            serviceBound = true;
            runCacheQueue();
        }
        @Override public void onServiceDisconnected(ComponentName componentName) {
            cacheService = null;
            serviceBound = false;
        }
    };
    private EditText search;
    private TextView selectedInfo;
    private Button bulkButton;
    private static final int REQUEST_STORAGE_TREE = 7312;
    private TextView largeFilesResult;
    private final List<FileEntry> largeFiles = new ArrayList<>();
    private int scannedDocuments = 0;
    private static final class FileEntry {
        final String name; final long size;
        FileEntry(String name,long size){this.name=name;this.size=size;}
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        configureSystemBars();
        Shizuku.addRequestPermissionResultListener(permissionListener);
        buildShell(); loadApps(); showCleaning();
    }

    @Override protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        if (serviceBound) {
            try { Shizuku.unbindUserService(userServiceArgs(), userServiceConnection, true); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }


    private void configureSystemBars() {
        final int systemBarColor = Color.rgb(7, 13, 29);
        if (Build.VERSION.SDK_INT >= 35) {
            // Android 15 enforces edge-to-edge for targetSdk 35; keep content clear of system bars.
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                view.setPadding(dp(16), top + dp(14), dp(16), bottom + dp(10));
                return insets;
            });
        } else {
            setLegacySystemBarColors(systemBarColor);
        }
    }

    @SuppressWarnings("deprecation")
    private void setLegacySystemBarColors(int color) {
        getWindow().setStatusBarColor(color);
        getWindow().setNavigationBarColor(color);
    }

    private void buildShell() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(16), dp(14), dp(16), dp(10));
        GradientDrawable backdrop = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Color.rgb(10,20,43), bg, Color.rgb(12,25,47)}); root.setBackground(backdrop);
        setContentView(root);
        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL); hero.setPadding(dp(17),dp(16),dp(17),dp(16)); hero.setBackground(glowCard()); hero.setElevation(dp(8));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2); hp.bottomMargin=dp(14); root.addView(hero,hp);
        TextView eyebrow = text("SMART DEVICE CARE  •  01", 10, teal, true); hero.addView(eyebrow);
        TextView title = text("Telefon Bakım\nMerkezi", 27, white, true); title.setLineSpacing(dp(1),1f); title.setPadding(0,dp(5),0,0); hero.addView(title);
        TextView sub = text("Cihazını tanı. Gereksiz yüklerden arındır.", 12, muted, false); sub.setPadding(0,dp(6),0,0); hero.addView(sub);
        LinearLayout nav = new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL); nav.setPadding(dp(4),dp(4),dp(4),dp(4)); nav.setBackground(round(Color.rgb(17,31,54),16));
        Button clean = button("✦  Temizlik"); clean.setOnClickListener(v -> { showCleaning(); });
        Button analysis = button("◉  Cihaz Analizi"); analysis.setOnClickListener(v -> { showAnalysis(); });
        nav.addView(clean, new LinearLayout.LayoutParams(0, dp(48), 1)); nav.addView(analysis, new LinearLayout.LayoutParams(0, dp(48), 1)); root.addView(nav);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,0,1); sp.topMargin=dp(12); root.addView(scroll,sp);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); scroll.addView(content);
        bulkButton = button("Seçilenleri Temizle");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,dp(50)); bp.topMargin=dp(8); bp.bottomMargin=dp(4);
        root.addView(bulkButton,bp); bulkButton.setVisibility(View.GONE);
        bulkButton.setOnClickListener(v -> bulkClearNotice());
        TextView foot = text("Telefon Bakım Merkezi • İlk sürüm", 11, muted, false); foot.setGravity(Gravity.CENTER); foot.setPadding(0,dp(4),0,0); root.addView(foot);
    }

    private void showCleaning() {
        content.removeAllViews();
        content.addView(sectionTitle("Önbellek temizliği"));
        LinearLayout intro = new LinearLayout(this); intro.setOrientation(LinearLayout.VERTICAL); intro.setPadding(dp(14),dp(13),dp(14),dp(13)); intro.setBackground(roundStroke(Color.rgb(15,39,58),14,Color.rgb(33,104,117))); intro.setElevation(dp(3));
        intro.addView(text("CİHAZINI HAFİFLET",10,teal,true));
        TextView introText=text("Uygulamalarını seç veya tek tek temizle. Kişisel verilerin korunur.",13,white,false); introText.setPadding(0,dp(5),0,0); intro.addView(introText);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2); ip.bottomMargin=dp(12); content.addView(intro,ip);
        search = new EditText(this); search.setSingleLine(true); search.setHint("Uygulama ara…"); search.setTextColor(white); search.setHintTextColor(muted); search.setPadding(dp(14),0,dp(14),0); search.setBackground(roundStroke(Color.rgb(19,32,54),14,Color.rgb(47,75,111))); search.setElevation(dp(2));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1,dp(48)); ep.topMargin=dp(12); ep.bottomMargin=dp(10); content.addView(search,ep);
        selectedInfo = text("✓  Seçilen: 0",14,teal,true); selectedInfo.setPadding(dp(3),dp(5),0,dp(8));
        content.addView(selectedInfo);
        appList = new LinearLayout(this); appList.setOrientation(LinearLayout.VERTICAL); content.addView(appList);
        search.addTextChangedListener(new android.text.TextWatcher(){ public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){ renderApps(s.toString()); } public void afterTextChanged(android.text.Editable e){} });
        renderApps("");
    }

    @SuppressWarnings("deprecation") // Android 8-12 uyumluluğu için eski PackageManager imzası korunur.
    private void loadApps() {
        apps.clear(); PackageManager pm=getPackageManager();
        try { apps.addAll(pm.getInstalledApplications(PackageManager.GET_META_DATA)); } catch(Exception ignored) {}
        final String own=getPackageName();
        for(int i=apps.size()-1;i>=0;i--) if(apps.get(i).packageName.equals(own)) apps.remove(i);
        Collections.sort(apps, new Comparator<ApplicationInfo>() { public int compare(ApplicationInfo a, ApplicationInfo b){ return pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString()); }});
    }

    private void renderApps(String filter) {
        if(appList==null) return; appList.removeAllViews(); PackageManager pm=getPackageManager(); String q=filter.toLowerCase(Locale.ROOT); int count=0;
        for(ApplicationInfo ai:apps) {
            String name=pm.getApplicationLabel(ai).toString(); if(!name.toLowerCase(Locale.ROOT).contains(q)) continue; count++;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(10),dp(8),dp(8),dp(8)); row.setBackground(roundStroke(Color.rgb(17,29,49),14,Color.rgb(39,61,91))); row.setElevation(dp(2));
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(64)); rp.bottomMargin=dp(7); appList.addView(row,rp);
            ImageView icon=new ImageView(this); try{icon.setImageDrawable(pm.getApplicationIcon(ai));}catch(Exception ignored){} row.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(38)));
            TextView label=text(name,15,white,true); label.setMaxLines(2); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.leftMargin=dp(10); row.addView(label,lp);
            CheckBox cb=new CheckBox(this); cb.setButtonTintList(android.content.res.ColorStateList.valueOf(teal)); cb.setChecked(selected.contains(ai.packageName)); row.addView(cb);
            Button one=button("Temizle"); one.setTextSize(11); one.setPadding(dp(8),0,dp(8),0);
            if(cb.isChecked()) one.setVisibility(View.GONE); row.addView(one,new LinearLayout.LayoutParams(-2,dp(38)));
            cb.setOnCheckedChangeListener((b,checked)->{ if(checked) selected.add(ai.packageName); else selected.remove(ai.packageName); one.setVisibility(checked?View.GONE:View.VISIBLE); updateSelected(); });
            one.setOnClickListener(v->openAppSettings(ai.packageName,name));
            row.setOnClickListener(v->cb.setChecked(!cb.isChecked()));
        }
        if(count==0) appList.addView(text("Uygulama bulunamadı.",14,muted,false)); updateSelected();
    }

    private void updateSelected(){
        boolean hasSelection = !selected.isEmpty();
        if(selectedInfo!=null){
            selectedInfo.setText("Seçilen: "+selected.size());
            selectedInfo.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
        }
        if(bulkButton!=null) bulkButton.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
    }

    private void openAppSettings(String pkg,String name) {
        new AlertDialog.Builder(this).setTitle(name + " önbelleği")
            .setMessage("Yalnızca bu uygulamanın önbelleği temizlenecek. Uygulama verileri, hesaplar ve ayarlar korunur. İşlem için Shizuku yetkisi gerekir.")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Önbelleği temizle", (d,w) -> {
                bulkQueue.clear();
                bulkQueue.add(pkg);
                clearedCount = 0; failedCount = 0;
                ensureShizukuReady();
            }).show();
    }

    private void bulkClearNotice(){
        if(selected.isEmpty()){ toast("Önce uygulama seç."); return; }
        bulkQueue.clear();
        for (ApplicationInfo app : apps) if (selected.contains(app.packageName)) bulkQueue.add(app.packageName);
        clearedCount = 0; failedCount = 0;
        new AlertDialog.Builder(this).setTitle("Toplu önbellek temizleme")
            .setMessage(bulkQueue.size()+" uygulamanın yalnızca önbelleği temizlenecek. Uygulama verilerine, hesaplara ve ayarlara dokunulmayacak. Bunun için Shizuku'nun Kablosuz hata ayıklama üzerinden başlatılmış ve izin verilmiş olması gerekir.")
            .setNegativeButton("İptal",null).setPositiveButton("Devam et",(d,w)->ensureShizukuReady()).show();
    }

    private void ensureShizukuReady(){
        if (!Shizuku.pingBinder()) {
            boolean installed = getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api") != null;
            new AlertDialog.Builder(this).setTitle("Shizuku gerekli")
                .setMessage(installed
                    ? "Shizuku şu anda çalışmıyor. Geliştirici seçeneklerinden Kablosuz hata ayıklama'yı aç. Shizuku uygulamasında eşleştirme ve başlatma adımlarını tamamla. Sonra buraya dönüp temizlemeyi yeniden başlat."
                    : "Gerçek önbellek temizliği için önce resmî Shizuku uygulamasını kurmalısın. Ardından Geliştirici seçenekleri > Kablosuz hata ayıklama'yı açıp Shizuku'nun eşleştirme ve başlatma adımlarını tamamla.")
                .setNegativeButton("Şimdi değil",null)
                .setPositiveButton(installed ? "Shizuku'yu aç" : "Shizuku'yu indir",(d,w)->{
                    try {
                        Intent i = installed ? getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api") : new Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/download/"));
                        if (i != null) startActivity(i);
                    } catch(Exception e){ toast("Shizuku açılamadı."); }
                }).show();
            return;
        }
        if (Shizuku.isPreV11()) { toast("Bu Shizuku sürümü desteklenmiyor. Güncel Shizuku kullan."); return; }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST);
            return;
        }
        bindCacheService();
    }

    private Shizuku.UserServiceArgs userServiceArgs(){
        return new Shizuku.UserServiceArgs(new ComponentName(getPackageName(), CacheUserService.class.getName()))
            .daemon(false).tag("telefon-bakim-cache-service").version(1);
    }

    private void bindCacheService(){
        try {
            if (cacheService != null) { runCacheQueue(); return; }
            showProgress("Shizuku bağlantısı kuruluyor…");
            Shizuku.bindUserService(userServiceArgs(), userServiceConnection);
        } catch(Exception e){
            dismissProgress();
            toast("Shizuku bağlantısı kurulamadı: "+e.getMessage());
        }
    }

    private void runCacheQueue(){
        if (cacheService == null) { dismissProgress(); toast("Temizlik servisi hazır değil."); return; }
        showProgress("Önbellek temizleniyor…");
        new Thread(() -> {
            int ok = 0, fail = 0;
            for (String pkg : new ArrayList<>(bulkQueue)) {
                try {
                    String result = cacheService.clearCache(pkg);
                    if (result != null && result.startsWith("OK:")) ok++; else fail++;
                } catch(Exception e){ fail++; }
                final int done = ok + fail;
                final int successNow = ok;
                final int failureNow = fail;
                runOnUiThread(() -> updateProgress(done, bulkQueue.size(), successNow, failureNow));
            }
            clearedCount = ok; failedCount = fail;
            runOnUiThread(() -> {
                dismissProgress();
                String message = "İşlem bitti.\nBaşarılı: " + clearedCount + "\nBaşarısız: " + failedCount;
                if (failedCount > 0) message += "\nBazı uygulamalarda Android izin veya üretici kısıtlaması olabilir.";
                new AlertDialog.Builder(this).setTitle("Temizlik sonucu").setMessage(message).setPositiveButton("Tamam",null).show();
            });
        }).start();
    }

    private void showProgress(String message){
        dismissProgress();
        progressDialog = new AlertDialog.Builder(this).setTitle("Telefon Bakım Merkezi").setMessage(message).setCancelable(false).create();
        progressDialog.show();
    }
    private void updateProgress(int done,int total,int ok,int fail){
        if(progressDialog!=null && progressDialog.isShowing()) progressDialog.setMessage("İşleniyor: "+done+" / "+total+"\nBaşarılı: "+ok+" • Başarısız: "+fail);
    }
    private void dismissProgress(){ if(progressDialog!=null){ try{progressDialog.dismiss();}catch(Exception ignored){} progressDialog=null; } }

    private void showAnalysis(){
        if (bulkButton != null) bulkButton.setVisibility(View.GONE);
        content.removeAllViews(); content.addView(sectionTitle("Cihaz analizi"));
        LinearLayout intro = new LinearLayout(this); intro.setOrientation(LinearLayout.VERTICAL); intro.setPadding(dp(15),dp(14),dp(15),dp(14)); intro.setBackground(glowCard());
        intro.addView(text("SİSTEM DURUMU",10,teal,true)); TextView introText=text("Telefonunun önemli değerleri tek ekranda.",14,white,false); introText.setPadding(0,dp(5),0,0); intro.addView(introText); LinearLayout.LayoutParams ai=new LinearLayout.LayoutParams(-1,-2); ai.bottomMargin=dp(8); content.addView(intro,ai);
        BatteryManager bm=(BatteryManager)getSystemService(BATTERY_SERVICE);
        int pct=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        addMetric("Batarya seviyesi", pct>=0?pct+"%":"Bilgi alınamadı", "Bu değer mevcut doluluk oranıdır; batarya sağlık yüzdesi değildir.");
        Intent battery = registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int health = battery.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN);
            String healthText;
            switch (health) {
                case BatteryManager.BATTERY_HEALTH_GOOD: healthText="İyi"; break;
                case BatteryManager.BATTERY_HEALTH_OVERHEAT: healthText="Aşırı sıcak"; break;
                case BatteryManager.BATTERY_HEALTH_DEAD: healthText="Pil ömrü tükenmiş olarak bildiriliyor"; break;
                case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE: healthText="Aşırı voltaj"; break;
                case BatteryManager.BATTERY_HEALTH_COLD: healthText="Çok soğuk"; break;
                case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE: healthText="Sistem hata bildiriyor"; break;
                default: healthText="Bilinmiyor / desteklenmiyor";
            }
            addMetric("Batarya durumu", healthText, "Android'in bildirdiği genel durum; yüzde olarak kapasite sağlığı değildir.");
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            addMetric("Batarya sıcaklığı", temp >= 0 ? String.format(Locale.getDefault(), "%.1f °C", temp / 10.0) : "Bilgi alınamadı", "Telefonun pil sıcaklık sensöründen gelen değer.");
            int voltage = battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
            addMetric("Batarya voltajı", voltage > 0 ? String.format(Locale.getDefault(), "%.3f V", voltage / 1000.0) : "Bilgi alınamadı", "Anlık ölçüm; tek başına sağlık göstergesi değildir.");
            int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            String statusText = status == BatteryManager.BATTERY_STATUS_CHARGING ? "Şarj oluyor" : status == BatteryManager.BATTERY_STATUS_FULL ? "Dolu" : status == BatteryManager.BATTERY_STATUS_DISCHARGING ? "Şarjdan tüketiliyor" : status == BatteryManager.BATTERY_STATUS_NOT_CHARGING ? "Şarj olmuyor" : "Bilinmiyor";
            addMetric("Şarj durumu", statusText, "");
        }
        if(Build.VERSION.SDK_INT>=21){ long charge=bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER); addMetric("Anlık şarj sayacı",charge>0?String.format(Locale.getDefault(),"%.0f mAh",charge/1000.0):"Desteklenmiyor","Bu, o anki kalan şarj miktarı tahminidir; batarya kapasite sağlığı değildir."); }
        try { StatFs fs=new StatFs(Environment.getDataDirectory().getPath()); long total=fs.getTotalBytes(), free=fs.getAvailableBytes(), used=total-free; addStorageMetric(used,total,free); } catch(Exception e){ addMetric("Dahili depolama","Bilgi alınamadı",""); }
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE); ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi); addMetric("RAM",formatBytes(mi.availMem)+" boş",formatBytes(mi.totalMem)+" toplam");
        if(Build.VERSION.SDK_INT>=29){ try { int status=getSystemService(android.os.PowerManager.class).getCurrentThermalStatus(); String[] levels={"Normal","Hafif","Orta","Ciddi","Kritik","Acil","Kapanma riski"}; addMetric("Cihaz termal durumu",levels[Math.max(0,Math.min(status,levels.length-1))],"Bu bir sıcaklık değeri değil, Android'in termal durum sınıfıdır."); }catch(Exception e){ addMetric("Termal durum","Desteklenmiyor",""); }}
        addMetric("Yüklü uygulama sayısı", String.valueOf(apps.size()), "Listelenen kurulu uygulama sayısı.");
        addMetric("Cihaz",Build.MANUFACTURER+" "+Build.MODEL,"Android "+Build.VERSION.RELEASE+" • API "+Build.VERSION.SDK_INT);
        addLargeFileScanner();
        TextView note=text("Not: Batarya sağlığı yüzdesi ve ayrıntılı sıcaklık sensörleri her telefonda üçüncü taraf uygulamalara açılmaz. Desteklenmeyen değerleri tahmin etmeyeceğiz.",12,muted,false); note.setPadding(dp(4),dp(12),dp(4),dp(12)); content.addView(note);
    }

    private void addLargeFileScanner(){
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(15),dp(14),dp(15),dp(14)); card.setBackground(roundStroke(Color.rgb(17,30,51),16,Color.rgb(44,83,125))); card.setElevation(dp(4));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(12); content.addView(card,p);
        card.addView(text("BÜYÜK DOSYALAR",11,teal,true)); TextView desc=text("Depolamada yer kaplayan büyük dosyaları bul. Hangi klasörün taranacağını sen seç.",13,muted,false); desc.setPadding(0,dp(5),0,dp(10)); card.addView(desc);
        Button scan=button("⌕  Büyük dosyaları tara"); card.addView(scan,new LinearLayout.LayoutParams(-1,dp(46)));
        largeFilesResult=text("Henüz tarama yapılmadı.",12,muted,false); largeFilesResult.setPadding(0,dp(10),0,0); card.addView(largeFilesResult);
        scan.setOnClickListener(v->{ Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE); pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION); startActivityForResult(pick,REQUEST_STORAGE_TREE); });
    }

    @SuppressWarnings("deprecation") // ACTION_OPEN_DOCUMENT_TREE sonucu eski ve geniş Android sürüm aralığıyla uyumlu işlenir.
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=REQUEST_STORAGE_TREE || resultCode!=RESULT_OK || data==null || data.getData()==null) return;
        Uri tree=data.getData();
        try { getContentResolver().takePersistableUriPermission(tree,Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch(Exception ignored) {}
        largeFiles.clear(); scannedDocuments=0;
        if(largeFilesResult!=null) largeFilesResult.setText("Klasör taranıyor…");
        new Thread(()->{
            try {
                String rootId=DocumentsContract.getTreeDocumentId(tree);
                scanTree(tree,rootId,0);
                Collections.sort(largeFiles,(a,b)->Long.compare(b.size,a.size));
                runOnUiThread(()->showLargeFileResults());
            } catch(Exception e){ runOnUiThread(()->{ if(largeFilesResult!=null) largeFilesResult.setText("Tarama yapılamadı: "+e.getMessage()); }); }
        }).start();
    }

    private void scanTree(Uri tree,String parentId,int depth){
        if(depth>12 || scannedDocuments>=10000) return;
        Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,parentId);
        String[] projection={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_SIZE,DocumentsContract.Document.COLUMN_MIME_TYPE};
        try(Cursor c=getContentResolver().query(children,projection,null,null,null)){
            if(c==null) return;
            int idCol=c.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID), nameCol=c.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME), sizeCol=c.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE), mimeCol=c.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE);
            while(c.moveToNext() && scannedDocuments<10000){
                scannedDocuments++; String id=c.getString(idCol), name=c.getString(nameCol), mime=c.getString(mimeCol);
                if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){ scanTree(tree,id,depth+1); }
                else if(sizeCol>=0 && !c.isNull(sizeCol)){ long size=c.getLong(sizeCol); if(size>=50L*1024L*1024L) largeFiles.add(new FileEntry(name==null?"Adsız dosya":name,size)); }
            }
        } catch(Exception ignored) {}
    }

    private void showLargeFileResults(){
        if(largeFilesResult==null) return;
        if(largeFiles.isEmpty()){ largeFilesResult.setText("50 MB üzeri dosya bulunamadı. "+scannedDocuments+" öğe tarandı."); return; }
        StringBuilder out=new StringBuilder("En büyük dosyalar  •  ").append(largeFiles.size()).append(" bulundu\n");
        int limit=Math.min(largeFiles.size(),15);
        for(int i=0;i<limit;i++){ FileEntry f=largeFiles.get(i); out.append("\n").append(i+1).append(". ").append(f.name).append("\n   ").append(formatBytes(f.size)); }
        out.append("\n\nToplam taranan öğe: ").append(scannedDocuments).append(". Dosyalar silinmedi.");
        largeFilesResult.setText(out.toString());
    }

    private void addMetric(String title,String value,String detail){
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(15),dp(13),dp(15),dp(13)); card.setBackground(roundStroke(Color.rgb(17,30,51),15,Color.rgb(37,58,88))); card.setElevation(dp(3));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(9); content.addView(card,p);
        card.addView(text(title.toUpperCase(Locale.ROOT),11,teal,true)); TextView val=text(value,20,white,true); val.setPadding(0,dp(5),0,dp(2)); card.addView(val); if(detail!=null&&!detail.isEmpty()) card.addView(text(detail,11,muted,false));
    }
    private void addStorageMetric(long used,long total,long free){
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(15),dp(14),dp(15),dp(14)); card.setBackground(glowCard()); card.setElevation(dp(5)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(9); content.addView(card,p);
        card.addView(text("DAHİLİ DEPOLAMA",11,teal,true)); TextView val=text(formatBytes(used)+" kullanılıyor",22,white,true); val.setPadding(0,dp(5),0,dp(2)); card.addView(val);
        TextView detail=text(formatBytes(free)+" boş  •  "+formatBytes(total)+" toplam",12,muted,false); card.addView(detail);
        android.widget.ProgressBar bar=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); bar.setMax(1000); bar.setProgress((int)Math.max(0,Math.min(1000,(total>0?(used*1000.0/total):0))));
        if(Build.VERSION.SDK_INT>=21){ bar.setProgressTintList(android.content.res.ColorStateList.valueOf(teal)); bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(37,57,82))); }
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(9)); bp.topMargin=dp(12); card.addView(bar,bp);
    }
    private TextView sectionTitle(String s){ TextView t=text(s,21,white,true); t.setPadding(dp(2),dp(2),0,dp(9)); return t; }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setTextSize(13); b.setTextColor(white); b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT,Typeface.BOLD); b.setBackground(gradient(new int[]{Color.rgb(19,178,171),Color.rgb(42,125,244)},14)); b.setElevation(dp(5)); if(Build.VERSION.SDK_INT>=21)b.setStateListAnimator(null); return b; }
    private GradientDrawable round(int color,int radius){ GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private GradientDrawable roundStroke(int color,int radius,int stroke){ GradientDrawable d=round(color,radius); d.setStroke(dp(1),stroke); return d; }
    private GradientDrawable gradient(int[] colors,int radius){ GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,colors); d.setCornerRadius(dp(radius)); return d; }
    private GradientDrawable glowCard(){ GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(18,58,83),Color.rgb(23,42,76),Color.rgb(37,39,82)}); d.setCornerRadius(dp(18)); d.setStroke(dp(1),Color.rgb(48,112,145)); return d; }
    private int dp(int x){ return (int)(x*getResources().getDisplayMetrics().density+0.5f); }
    private String formatBytes(long b){
        if (b <= 0) return "0 B";
        if (b < 1024) return b + " B";
        int exp = (int)(Math.log(b) / Math.log(1024));
        exp = Math.max(1, Math.min(exp, 6));
        String unit = "KMGTPE".substring(exp-1, exp) + "B";
        return String.format(Locale.getDefault(), "%.1f %s", b / Math.pow(1024, exp), unit);
    }
    private void toast(String s){ android.widget.Toast.makeText(this,s,android.widget.Toast.LENGTH_LONG).show(); }
}
