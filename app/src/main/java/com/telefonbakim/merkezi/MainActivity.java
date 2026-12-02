package com.telefonbakim.merkezi;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.FrameLayout;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.opengl.GLES20;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import androidx.core.view.WindowCompat;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(7,13,29), PANEL=Color.rgb(17,29,50);
    private static final int WHITE=Color.rgb(241,247,255), MUTED=Color.rgb(151,172,201);
    private static final int TEAL=Color.rgb(45,224,199), BLUE=Color.rgb(63,145,255);
    private FrameLayout host;
    private ScrollView homeScroll;
    private LinearLayout page;
    private TextView cpuValue;
    private int pageIndex=0;
    private LinearLayout activeDetail;
    private TextView activeArrow;
    private String activeSection=null;
    private final Map<String,LinearLayout> sectionDetails=new HashMap<>();
    private final Map<String,TextView> sectionArrows=new HashMap<>();
    private final Map<String,View> sectionCards=new HashMap<>();
    private int previousScrollY=0;
    private String pinnedSection=null;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        WindowCompat.setDecorFitsSystemWindows(getWindow(),true);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        host=new FrameLayout(this);
        host.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(10,20,43),BG,Color.rgb(12,25,47)}));
        setContentView(host);
        showHome(false);
    }

    private void showHome(boolean animate) {
        pageIndex=0;
        LinearLayout screen=screen();
        ScrollView scroll=new ScrollView(this);
        homeScroll=scroll;
        scroll.setFillViewport(true);
        screen.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout body=column();
        body.setPadding(dp(18),dp(15),dp(18),dp(22));
        scroll.addView(body);

        LinearLayout top=new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView logo=text("✦",27,TEAL,true);
        top.addView(logo,params(dp(38),dp(38),0,0,dp(10),0));
        LinearLayout brand=column();
        brand.addView(text("TELEFON BAKIM MERKEZİ",11,WHITE,true));
        brand.addView(text("AKILLI SİSTEM PANELİ",9,MUTED,false));
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView live=text("●  CANLI  ↻",10,TEAL,true);
        live.setPadding(dp(10),dp(7),dp(10),dp(7));
        live.setBackground(rounded(Color.rgb(15,43,57),Color.rgb(37,92,99),14));
        live.setContentDescription("Cihaz bilgilerini yenile");
        live.setOnClickListener(v->showHome(true));
        top.addView(live);
        body.addView(top,params(-1,-2,0,0,0,dp(22)));

        LinearLayout hero=column();
        hero.setPadding(dp(19),dp(19),dp(19),dp(18));
        hero.setBackground(gradient(new int[]{Color.rgb(20,57,83),Color.rgb(17,35,65)},TEAL,22));
        body.addView(hero,params(-1,-2,0,0,0,dp(18)));
        hero.addView(text("CİHAZININ DURUMU",10,Color.rgb(166,220,225),true));
        hero.addView(text(Build.MODEL==null?"Android cihaz":Build.MODEL,25,WHITE,true),params(-1,-2,0,0,0,dp(5)));
        hero.addView(text(Build.MANUFACTURER+"  •  Android "+Build.VERSION.RELEASE,11,MUTED,false));
        LinearLayout heroStats=new LinearLayout(this);
        heroStats.setGravity(Gravity.CENTER_VERTICAL);
        heroStats.setOrientation(LinearLayout.HORIZONTAL);
        hero.addView(heroStats,params(-1,-2,dp(18),0,0,0));
        int battery=batteryPercent();
        GaugeView batteryGauge=new GaugeView(this,battery,TEAL,"PİL");
        heroStats.addView(batteryGauge,new LinearLayout.LayoutParams(dp(94),dp(94)));
        LinearLayout heroInfo=column();
        heroInfo.setPadding(dp(15),0,0,0);
        heroStats.addView(heroInfo,new LinearLayout.LayoutParams(0,-2,1));
        heroInfo.addView(text(battery<0?"Pil bilgisi yok":battery+"%",29,WHITE,true));
        heroInfo.addView(text(batteryStatus(),11,Color.rgb(188,211,226),false),params(-1,-2,dp(3),0,0,dp(8)));
        heroInfo.addView(text("Sistem bilgileri cihazdan okunur",10,MUTED,false));

        body.addView(text("GENEL BAKIŞ",10,MUTED,true),params(-1,-2,0,dp(2),0,dp(10)));
        LinearLayout row1=new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        body.addView(row1,params(-1,-2,0,0,0,dp(10)));
        addMetric(row1,"BELLEK",availableRamShort(),"Kullanılabilir RAM","◫",BLUE,()->toggleSection("BELLEK"));
        addMetric(row1,"DEPOLAMA",storageFreeShort(),"Boş dahili alan","▤",TEAL,()->toggleSection("DEPOLAMA"));
        LinearLayout row2=new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        body.addView(row2,params(-1,-2,0,0,0,dp(18)));
        addMetric(row2,"İŞLEMCİ",cpuSummary(),"CPU durumu","⌁",Color.rgb(173,133,255),()->toggleSection("İŞLEMCİ"));
        addMetric(row2,"EKRAN",screenRefresh(),"Yenileme hızı","▣",Color.rgb(255,177,94),()->toggleSection("EKRAN"));

        body.addView(text("DONANIM VE SİSTEM",10,MUTED,true),params(-1,-2,0,0,0,dp(10)));
        addNavigationCard(body,"Batarya","Şarj, sıcaklık ve pil durumu","ϟ",TEAL,"BATARYA");
        addNavigationCard(body,"İşlemci","SoC, mimari ve çekirdek bilgileri","⌁",Color.rgb(173,133,255),"İŞLEMCİ");
        addNavigationCard(body,"Bellek","RAM kullanım bilgileri","▤",BLUE,"BELLEK");
        addNavigationCard(body,"Depolama","Dahili alan kullanım bilgileri","▤",TEAL,"DEPOLAMA");
        addNavigationCard(body,"Ekran","Çözünürlük ve yenileme hızı","▣",Color.rgb(255,177,94),"EKRAN");
        addNavigationCard(body,"Sistem durumu","Termal durum ve CPU kullanımı","◉",TEAL,"SİSTEM");
        addNavigationCard(body,"Sensörler","Cihazdaki algılanan sensörler","⌖",BLUE,"SENSÖRLER");
        TextView footer=text("ÇEVRİMDIŞI  •  REKLAMSIZ  •  ROOT GEREKTİRMEZ",9,MUTED,true);
        footer.setGravity(Gravity.CENTER);
        body.addView(footer,params(-1,-2,dp(15),0,0,dp(10)));
        swap(screen,animate);
    }

    private void addDetailContent(LinearLayout body,String s) {
        if("BATARYA".equals(s)) {
            int p=batteryPercent();
            LinearLayout hero=column();hero.setGravity(Gravity.CENTER);hero.setPadding(dp(20),dp(24),dp(20),dp(24));
            hero.setBackground(gradient(new int[]{Color.rgb(19,55,67),PANEL},TEAL,22));
            body.addView(hero,params(-1,-2,0,0,0,dp(14)));
            hero.addView(new GaugeView(this,p,TEAL,"PİL"),params(dp(160),dp(160),0,0,0,dp(10)));
            hero.addView(text(p<0?"Erişilemiyor":p+"% dolu",25,WHITE,true));
            hero.addView(text(batteryStatus(),12,MUTED,false));
            Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(b==null){info(body,"Batarya","Bilgiye erişilemiyor");return;}
            int temp=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
            int volt=b.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
            info(body,"Şarj durumu",batteryStatus());
            info(body,"Android pil durumu",batteryHealth(b.getIntExtra(BatteryManager.EXTRA_HEALTH,-1)));
            info(body,"Batarya sıcaklığı",temp>=0?String.format(Locale.getDefault(),"%.1f °C",temp/10f):"Erişilemiyor");
            info(body,"Voltaj",volt>0?volt+" mV":"Erişilemiyor");
            String tech=b.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
            info(body,"Batarya teknolojisi",tech==null?"Erişilemiyor":tech);
            BatteryManager bm=(BatteryManager)getSystemService(BATTERY_SERVICE);
            if(bm!=null && Build.VERSION.SDK_INT>=21){int c=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);info(body,"Anlık akım",c==Integer.MIN_VALUE?"Erişilemiyor":String.format(Locale.getDefault(),"%.0f mA",Math.abs(c)/1000f));}
            long full=readSysfsValue("/sys/class/power_supply/battery/charge_full","/sys/class/power_supply/Battery/charge_full");
            long design=readSysfsValue("/sys/class/power_supply/battery/charge_full_design","/sys/class/power_supply/Battery/charge_full_design");
            if(full>0) info(body,"Tam dolum kapasitesi",String.format(Locale.getDefault(),"%.0f mAh",full/1000f));
            else {long energy=readSysfsValue("/sys/class/power_supply/battery/energy_full");info(body,"Tam dolum kapasitesi",energy>0?String.format(Locale.getDefault(),"%.2f Wh",energy/1000000f):"Üretici tarafından erişime açılmamış");}
            if(design>0) info(body,"Tasarım kapasitesi",String.format(Locale.getDefault(),"%.0f mAh",design/1000f));
            else {long energy=readSysfsValue("/sys/class/power_supply/battery/energy_full_design");info(body,"Tasarım kapasitesi",energy>0?String.format(Locale.getDefault(),"%.2f Wh",energy/1000000f):"Üretici tarafından erişime açılmamış");}
            info(body,"Tahmini pil sağlığı",full>0&&design>0?String.format(Locale.getDefault(),"%.1f%%",Math.min(100d,100d*full/design)):"Kapasite verisi erişilebilir değil");
            long cycles=readSysfsValue("/sys/class/power_supply/battery/cycle_count","/sys/class/power_supply/Battery/cycle_count");
            info(body,"Şarj döngüsü",cycles>=0?String.valueOf(cycles):"Üretici tarafından erişime açılmamış");
        } else if("BELLEK".equals(s) || "DEPOLAMA".equals(s)) {
            boolean ram="BELLEK".equals(s);
            String total=ram?totalRam():storageTotal();
            String free=ram?availableRam():storageFree();
            long t=ram?ramTotalBytes():storageTotalBytes();
            long f=ram?ramFreeBytes():storageFreeBytes();
            int used=t>0?(int)Math.max(0,Math.min(100,100*(t-f)/(double)t)):0;
            LinearLayout hero=column();hero.setGravity(Gravity.CENTER);hero.setPadding(dp(20),dp(22),dp(20),dp(22));
            hero.setBackground(gradient(new int[]{Color.rgb(18,48,78),PANEL},BLUE,22));
            body.addView(hero,params(-1,-2,0,0,0,dp(14)));
            hero.addView(new GaugeView(this,used,BLUE,ram?"RAM":"DOLU"),params(dp(150),dp(150),0,0,0,dp(10)));
            hero.addView(text(used+"% kullanılıyor",22,WHITE,true));
            info(body,"Toplam kapasite",total);info(body,ram?"Kullanılabilir RAM":"Boş alan",free);
            info(body,"Kullanılan",formatBytes(Math.max(0,t-f)));
        } else if("İŞLEMCİ".equals(s)) {
            info(body,"İşlemci / SoC",socName());
            info(body,"Donanım kodu",Build.HARDWARE);
            info(body,"İşlemci mimarisi",Build.SUPPORTED_ABIS.length>0?Build.SUPPORTED_ABIS[0]:"Bilinmiyor");
            info(body,"Desteklenen ABI'ler",join(Build.SUPPORTED_ABIS));
            info(body,"Çekirdek sayısı",String.valueOf(Runtime.getRuntime().availableProcessors()));
            addCpuInfo(body);
        } else if("EKRAN".equals(s)) {
            info(body,"Çözünürlük",screenResolution());
            info(body,"Yenileme hızı",screenRefresh());
            info(body,"Yoğunluk",String.format(Locale.getDefault(),"%.0f dpi",getResources().getDisplayMetrics().densityDpi));
            info(body,"Ölçek",String.format(Locale.getDefault(),"%.2f",getResources().getDisplayMetrics().density));
        } else if("SİSTEM".equals(s)) {
            if(Build.VERSION.SDK_INT>=29){PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);if(pm!=null){int x=pm.getCurrentThermalStatus();String[] n={"Normal","Hafif","Orta","Ciddi","Kritik","Acil","Kapatma"};info(body,"Termal durum",x>=0&&x<n.length?n[x]:"Bilinmiyor");}}
            addCpuInfo(body);
            info(body,"İşlemci / SoC sıcaklığı",readSocTemperature());
            info(body,"Android sürümü",Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")");
            info(body,"Yapı numarası",Build.DISPLAY);
            info(body,"GPU / grafik işlemcisi",gpuInfo());
        } else if("SENSÖRLER".equals(s)) {
            SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);
            List<Sensor> list=sm==null?java.util.Collections.emptyList():sm.getSensorList(Sensor.TYPE_ALL);
            info(body,"Algılanan sensör sayısı",String.valueOf(list.size()));
            for(Sensor sensor:list) info(body,sensor.getName(),sensor.getVendor()+" • "+sensor.getStringType());
        }
    }

    private void addMetric(LinearLayout row,String label,String value,String sub,String symbol,int accent,Runnable action) {
        LinearLayout card=column();card.setPadding(dp(13),dp(13),dp(13),dp(13));
        card.setBackground(gradient(new int[]{Color.rgb(22,37,62),PANEL},accent,18));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(125),1);lp.rightMargin=dp(6);lp.leftMargin=dp(2);
        row.addView(card,lp);
        TextView icon=text(symbol,22,accent,true);card.addView(icon);
        card.addView(text(label,9,MUTED,true),params(-1,-2,dp(7),0,0,0));
        card.addView(text(value,19,WHITE,true),params(-1,-2,dp(3),0,0,0));
        card.addView(text(sub,9,MUTED,false),params(-1,-2,dp(2),0,0,0));
        card.setOnClickListener(v->action.run());card.setClickable(true);
        card.setForeground(ripple());
        animateIn(card,row.getChildCount()-1);
    }

    private void addNavigationCard(LinearLayout parent,String title,String desc,String symbol,int accent,String section) {
        LinearLayout wrapper=column();
        sectionCards.put(section,wrapper);
        parent.addView(wrapper,params(-1,-2,0,0,0,dp(9)));
        LinearLayout card=new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14),dp(13),dp(14),dp(13));
        card.setBackground(rounded(PANEL,Color.rgb(37,58,86),17));
        wrapper.addView(card,params(-1,-2,0,0,0,0));
        TextView ico=text(symbol,23,accent,true);
        ico.setGravity(Gravity.CENTER);
        card.addView(ico,params(dp(42),dp(42),0,0,dp(12),0));
        LinearLayout labels=column();
        labels.addView(text(title,14,WHITE,true));
        labels.addView(text(desc,10,MUTED,false));
        card.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=text("⌄",22,MUTED,true);
        card.addView(arrow);
        LinearLayout detail=column();
        sectionDetails.put(section,detail);
        sectionArrows.put(section,arrow);
        detail.setVisibility(View.GONE);
        detail.setAlpha(0f);
        detail.setPadding(dp(10),dp(12),dp(10),dp(4));
        detail.setBackground(rounded(Color.rgb(12,23,42),Color.rgb(35,55,82),16));
        LinearLayout.LayoutParams detailParams=params(-1,-2,dp(7),0,0,0);
        wrapper.addView(detail,detailParams);
        card.setOnClickListener(v->toggleSection(section));
        card.setForeground(ripple());
        animateIn(wrapper,parent.getChildCount()-1);
    }

    private void toggleSection(String section) {
        LinearLayout detail=sectionDetails.get(section);
        TextView arrow=sectionArrows.get(section);
        if(detail==null) return;
        if(activeDetail==detail){
            detail.animate().cancel();
            detail.animate().alpha(0f).translationY(-dp(8)).setDuration(170).withEndAction(()->{
                if(activeDetail!=detail) detail.setVisibility(View.GONE);
                detail.setTranslationY(0);
            }).start();
            if(arrow!=null) arrow.setText("⌄");
            activeDetail=null;
            activeArrow=null;
            activeSection=null;
            final int restoreY=previousScrollY;
            pinnedSection=null;
            if(homeScroll!=null) homeScroll.post(()->homeScroll.smoothScrollTo(0,restoreY));
            return;
        }
        if(activeDetail!=null){
            activeDetail.animate().cancel();
            activeDetail.setVisibility(View.GONE);
            activeDetail.setAlpha(0f);
            activeDetail.setTranslationY(0);
            if(activeArrow!=null) activeArrow.setText("⌄");
        }
        detail.animate().cancel();
        if(pinnedSection==null && homeScroll!=null) previousScrollY=homeScroll.getScrollY();
        activeDetail=detail;
        activeArrow=arrow;
        activeSection=section;
        pinnedSection=section;
        detail.removeAllViews();
        addDetailContent(detail,section);
        detail.setVisibility(View.VISIBLE);
        detail.setAlpha(0f);
        detail.setTranslationY(dp(12));
        detail.animate().alpha(1f).translationY(0).setDuration(240)
                .setInterpolator(new DecelerateInterpolator()).start();
        if(arrow!=null) arrow.setText("⌃");
        scrollSelectedSectionToTop(section);
    }

    private void scrollSelectedSectionToTop(String section) {
        final ScrollView target=homeScroll;
        final View selected=sectionCards.get(section);
        if(target==null || selected==null) return;
        target.post(()->{
            int destination=selected.getTop();
            target.smoothScrollTo(0,Math.max(0,destination-dp(6)));
        });
    }

    private void addCpuInfo(LinearLayout parent) {
        LinearLayout card=column();
        card.setPadding(dp(15),dp(12),dp(15),dp(12));
        card.setBackground(rounded(PANEL,Color.rgb(35,55,82),15));
        parent.addView(card,params(-1,-2,0,0,0,dp(8)));
        card.addView(text("Anlık CPU kullanımı",10,MUTED,false));
        TextView value=text("Ölçülüyor…",14,WHITE,true);
        card.addView(value,params(-1,-2,dp(4),0,0,0));
        animateIn(card,parent.getChildCount()-1);
        new Thread(()->{String result=measureCpu();runOnUiThread(()->value.setText(result));},"cpu-sample").start();
    }

    private void info(LinearLayout parent,String label,String value) {
        LinearLayout card=column();card.setPadding(dp(15),dp(12),dp(15),dp(12));
        card.setBackground(rounded(PANEL,Color.rgb(35,55,82),15));
        parent.addView(card,params(-1,-2,0,0,0,dp(8)));
        card.addView(text(label,10,MUTED,false));
        card.addView(text(value==null||value.isEmpty()?"Bilinmiyor":value,14,WHITE,true),params(-1,-2,dp(4),0,0,0));
        animateIn(card,parent.getChildCount()-1);
    }

    private LinearLayout screen(){LinearLayout l=column();l.setBackgroundColor(Color.TRANSPARENT);return l;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void swap(View next,boolean animate){
        if(host.getChildCount()>0)host.removeAllViews();
        host.addView(next,new FrameLayout.LayoutParams(-1,-1));
        if(animate){next.setAlpha(0f);next.setTranslationX(dp(22));next.animate().alpha(1f).translationX(0).setDuration(260).setInterpolator(new DecelerateInterpolator()).start();}
    }
    private void animateIn(View v,int index){v.setAlpha(0f);v.setTranslationY(dp(12));v.animate().alpha(1f).translationY(0).setStartDelay(Math.min(index*35,210)).setDuration(300).setInterpolator(new DecelerateInterpolator()).start();}
    private GradientDrawable rounded(int c,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
    private GradientDrawable gradient(int[] colors,int stroke,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
    private android.graphics.drawable.Drawable ripple(){android.util.TypedValue v=new android.util.TypedValue();if(getTheme().resolveAttribute(android.R.attr.selectableItemBackground,v,true)&&v.resourceId!=0){android.graphics.drawable.Drawable d=getDrawable(v.resourceId);if(d!=null)return d;}return new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s==null?"Bilinmiyor":s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout.LayoutParams params(int w,int h,int top,int left,int right,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.topMargin=top;p.leftMargin=left;p.rightMargin=right;p.bottomMargin=bottom;return p;}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}

    private class GaugeView extends View {
        private final Paint p=new Paint(3);private final RectF oval=new RectF();private float progress;private final int color;private final String label;private final boolean unavailable;
        GaugeView(android.content.Context c,int value,int color,String label){super(c);this.color=color;this.label=label;this.unavailable=value<0;setLayerType(View.LAYER_TYPE_SOFTWARE,null);float end=Math.max(0,Math.min(100,value));progress=0;android.animation.ValueAnimator a=android.animation.ValueAnimator.ofFloat(0,end);a.setDuration(850);a.setInterpolator(new DecelerateInterpolator());a.addUpdateListener(v->{progress=(float)v.getAnimatedValue();invalidate();});a.start();}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f;float r=Math.min(cx,cy)*.76f;oval.set(cx-r,cy-r,cx+r,cy+r);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(8));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(Color.rgb(43,62,85));c.drawArc(oval,135,270,false,p);p.setColor(color);c.drawArc(oval,135,270*progress/100f,false,p);p.setStyle(Paint.Style.FILL);p.setColor(WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));p.setTextSize(dp(22));c.drawText(unavailable?"—":String.format(Locale.getDefault(),"%.0f%%",progress),cx,cy+dp(7),p);p.setTextSize(dp(8));p.setColor(MUTED);c.drawText(label,cx,cy+dp(23),p);}
    }

    private int batteryPercent(){Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(b==null)return -1;int l=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),s=b.getIntExtra(BatteryManager.EXTRA_SCALE,-1);return l>=0&&s>0?l*100/s:-1;}
    private String batteryStatus(){Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(b==null)return "Erişilemiyor";int x=b.getIntExtra(BatteryManager.EXTRA_STATUS,-1);return x==BatteryManager.BATTERY_STATUS_CHARGING?"Şarj oluyor":x==BatteryManager.BATTERY_STATUS_FULL?"Tam dolu":x==BatteryManager.BATTERY_STATUS_DISCHARGING?"Deşarj oluyor":x==BatteryManager.BATTERY_STATUS_NOT_CHARGING?"Şarj olmuyor":"Beklemede";}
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
                String type = "";
                try {
                    BufferedReader tr = new BufferedReader(new FileReader(new java.io.File(zone,"type")));
                    type = tr.readLine();
                    tr.close();
                } catch (Exception ignored) { }
                if (type == null) continue;
                String lower = type.toLowerCase(Locale.ROOT);
                if (!(lower.contains("cpu") || lower.contains("soc") || lower.contains("ap") ||
                        lower.contains("cluster") || lower.contains("tsens"))) continue;
                long raw = readSysfsValue(new java.io.File(zone,"temp").getAbsolutePath());
                if (raw <= 0) continue;
                double celsius = raw > 1000 ? raw / 1000d : raw;
                if (celsius > 0 && celsius < 130) hottest = Math.max(hottest,celsius);
            }
            return hottest > 0 ? String.format(Locale.getDefault(),"%.1f °C",hottest) :
                    "Üretici tarafından erişime açılmamış";
        } catch (Exception e) {
            return "Erişilemiyor";
        }
    }

    private String batteryHealth(int h){switch(h){case BatteryManager.BATTERY_HEALTH_GOOD:return "İyi";case BatteryManager.BATTERY_HEALTH_OVERHEAT:return "Aşırı sıcak";case BatteryManager.BATTERY_HEALTH_DEAD:return "Ömrünü tamamlamış";case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:return "Aşırı voltaj";case BatteryManager.BATTERY_HEALTH_COLD:return "Çok soğuk";case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:return "Belirtilmemiş hata";default:return "Bilinmiyor";}}
    private String socName(){if(Build.VERSION.SDK_INT>=31){String s=Build.SOC_MODEL;if(s!=null&&!s.isEmpty()&&!"unknown".equalsIgnoreCase(s))return s;}return Build.HARDWARE==null?"Bilinmiyor":Build.HARDWARE;}
    private long ramTotalBytes(){ActivityManager a=(ActivityManager)getSystemService(ACTIVITY_SERVICE);if(a==null)return 0;ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();a.getMemoryInfo(m);return m.totalMem;}
    private long ramFreeBytes(){ActivityManager a=(ActivityManager)getSystemService(ACTIVITY_SERVICE);if(a==null)return 0;ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();a.getMemoryInfo(m);return m.availMem;}
    private String totalRam(){return formatBytes(ramTotalBytes());} private String availableRam(){return formatBytes(ramFreeBytes());}
    private String availableRamShort(){return shortBytes(ramFreeBytes());}
    private long storageTotalBytes(){try{return new StatFs(Environment.getDataDirectory().getAbsolutePath()).getTotalBytes();}catch(Exception e){return 0;}}
    private long storageFreeBytes(){try{return new StatFs(Environment.getDataDirectory().getAbsolutePath()).getAvailableBytes();}catch(Exception e){return 0;}}
    private String storageTotal(){return formatBytes(storageTotalBytes());}private String storageFree(){return formatBytes(storageFreeBytes());}
    private String storageFreeShort(){return shortBytes(storageFreeBytes());}
    private String formatBytes(long n){return n<=0?"Erişilemiyor":String.format(Locale.getDefault(),"%.2f GB",n/1073741824d);}
    private String shortBytes(long n){return n<=0?"—":String.format(Locale.getDefault(),"%.1f GB",n/1073741824d);}
    private String cpuSummary(){return Runtime.getRuntime().availableProcessors()+" çekirdek";}
    private String screenResolution(){DisplayMetrics m=new DisplayMetrics();((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);return m.widthPixels+" × "+m.heightPixels+" piksel";}
    private String screenRefresh(){float f=getWindowManager().getDefaultDisplay().getRefreshRate();return String.format(Locale.getDefault(),"%.0f Hz",f);}
    private String join(String[] a){StringBuilder b=new StringBuilder();for(String s:a){if(b.length()>0)b.append(", ");b.append(s);}return b.toString();}
    private String measureCpu(){try{long[] a=readCpu();Thread.sleep(250);long[] b=readCpu();long total=0;for(int i=0;i<8;i++)total+=b[i]-a[i];long idle=(b[3]-a[3])+(b[4]-a[4]);return total<=0?"Erişilemiyor":String.format(Locale.getDefault(),"%.1f%%",100d*(total-idle)/total);}catch(Exception e){return "Erişilemiyor";}}
    private long[] readCpu()throws Exception{BufferedReader r=new BufferedReader(new FileReader("/proc/stat"));String line=r.readLine();r.close();String[] p=line.trim().split("\\s+");long[] a=new long[8];for(int i=0;i<8&&i+1<p.length;i++)a[i]=Long.parseLong(p[i+1]);return a;}
}
