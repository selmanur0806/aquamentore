package com.example.aquamentor;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ProgressBar;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class DrawerActivity extends AppCompatActivity {

    private DrawerLayout drawer;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private DatabaseHelper dbHelper;
    private ProgressBar waterProgressBar;
    private SharedPreferences sharedPreferences;
    private TextView suMiktariText;
    private TextView textViewHosgeldin;
    private TextView textViewMentorMesaj;
    private ImageView imageViewGemi;

    private TextView textViewVucutSuYuzdesi;

    private FrameLayout konfetiAlani;
    private RelativeLayout anaLayout;
    private Switch switchGeceModu;
    private List<TextView> yildizListesi = new ArrayList<>();

    private int mevcutSuMiktari = 0;
    private int GUNLUK_HEDEF = 2500;
    private final int EKLENECEK_MIKTAR = 250;
    private int mevcutBardakMiktari = EKLENECEK_MIKTAR;

    private ObjectAnimator shipRotateAnimator;

    private final String[] suBilgileri = {
            "Su içmek metabolizmanı %30 hızlandırır!",
            "Beyninin %75'i sudur. Odaklanmak için su iç!",
            "Su içmek cildini parlatır ve tazeler.",
            "Yemekten önce su içmek kilo kontrolüne yardımcı olur.",
            "Susuz kalmak yorgun hissetmene neden olur.",
            "Su, eklemlerin için doğal bir yağlayıcıdır.",
            "Vücudundaki toksinleri atmak için su en iyi dostundur!",
            "Su içmek baş ağrılarını doğal yolla azaltabilir.",
            "Su, kalp sağlığını korumaya yardımcı olur.",
            "Kaslarının %75'i sudur, onları susuz bırakma!"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drawer);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("KullaniciVerileri", Context.MODE_PRIVATE);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawer = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        waterProgressBar = findViewById(R.id.waterProgressBar);
        suMiktariText = findViewById(R.id.textViewSuMiktari);
        textViewHosgeldin = findViewById(R.id.textViewHosgeldin);
        textViewMentorMesaj = findViewById(R.id.textViewMentorMesaj);
        imageViewGemi = findViewById(R.id.imageViewGemi);
        textViewVucutSuYuzdesi = findViewById(R.id.textViewVucutSuYuzdesi);

        konfetiAlani = findViewById(R.id.konfetiAlani);
        anaLayout = findViewById(R.id.anaLayout);
        switchGeceModu = findViewById(R.id.switchGeceModu);

        verileriYukle();

        if (switchGeceModu != null) {
            switchGeceModu.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) geceyiBaslat();
                else gunduzuGetir();
            });
        }

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_gallery || id == R.id.nav_guncelle) {
                startActivity(new Intent(DrawerActivity.this, GuncelleActivity.class));
            } else if (id == R.id.nav_logout) {
                cikisYapVeOturumuKapat();
            }
            drawer.closeDrawer(GravityCompat.START);
            return true;
        });

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_sort_by_size);
        toolbar.setNavigationOnClickListener(v -> {
            if (drawer.isDrawerOpen(GravityCompat.START)) drawer.closeDrawer(GravityCompat.START);
            else drawer.openDrawer(GravityCompat.START);
        });

        guncelleEkrani();
    }

    private void geceyiBaslat() {
        if (anaLayout == null) return;
        anaLayout.setBackgroundColor(Color.parseColor("#1A237E"));
        textViewHosgeldin.setTextColor(Color.WHITE);
        if (textViewVucutSuYuzdesi != null) textViewVucutSuYuzdesi.setTextColor(Color.WHITE);
        if (switchGeceModu != null) switchGeceModu.setTextColor(Color.WHITE);

        Random random = new Random();
        for (int i = 0; i < 40; i++) {
            TextView yildiz = new TextView(this);
            yildiz.setText("✦");
            yildiz.setTextColor(Color.WHITE);
            yildiz.setTextSize(random.nextInt(8) + 4);
            yildiz.setX(random.nextInt(getResources().getDisplayMetrics().widthPixels));
            yildiz.setY(random.nextInt(400));
            anaLayout.addView(yildiz);
            yildizListesi.add(yildiz);

            ObjectAnimator blink = ObjectAnimator.ofFloat(yildiz, "alpha", 0.1f, 1.0f);
            blink.setDuration(1500 + random.nextInt(1500));
            blink.setRepeatCount(ObjectAnimator.INFINITE);
            blink.setRepeatMode(ObjectAnimator.REVERSE);
            blink.start();
        }
    }

    private void gunduzuGetir() {
        if (anaLayout == null) return;
        anaLayout.setBackgroundColor(Color.parseColor("#F5F5F5"));
        textViewHosgeldin.setTextColor(Color.parseColor("#FF9800"));
        if (textViewVucutSuYuzdesi != null) textViewVucutSuYuzdesi.setTextColor(Color.parseColor("#0288D1"));
        if (switchGeceModu != null) switchGeceModu.setTextColor(Color.parseColor("#666666"));

        for (TextView yildiz : yildizListesi) anaLayout.removeView(yildiz);
        yildizListesi.clear();
    }

    public void addWater(View view) {
        mevcutSuMiktari += mevcutBardakMiktari;
        dbHelper.logWaterConsumption(mevcutSuMiktari);
        guncelleEkrani();

        if (waterProgressBar != null) {
            waterProgressBar.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).withEndAction(() ->
                    waterProgressBar.animate().scaleX(1f).scaleY(1f).setDuration(150).start()).start();
        }

        if (textViewMentorMesaj != null) {
            textViewMentorMesaj.setText(suBilgileri[new Random().nextInt(suBilgileri.length)]);
        }

        if (mevcutSuMiktari >= GUNLUK_HEDEF) {
            Toast.makeText(this, "Hedefe ulaştın Selma! 🌟", Toast.LENGTH_SHORT).show();
            konfetiPatlat();
        }
    }

    private void konfetiPatlat() {
        if (konfetiAlani == null) return;
        Random random = new Random();
        int[] renkler = {0xFFFFD700, 0xFFFF69B4, 0xFF00FF00, 0xFF00BFFF, 0xFFFF4500, 0xFF9370DB};

        for (int i = 0; i < 100; i++) {
            ImageView konfeti = new ImageView(this);
            konfeti.setImageResource(R.drawable.konfeti_parcasi);
            konfeti.setColorFilter(renkler[random.nextInt(renkler.length)]);
            konfeti.setLayoutParams(new FrameLayout.LayoutParams(15, 15));
            konfeti.setX(random.nextFloat() * (konfetiAlani.getWidth() > 0 ? konfetiAlani.getWidth() : 1000));
            konfeti.setY(-(random.nextFloat() * 800 + 100));
            konfetiAlani.addView(konfeti);
            konfeti.animate().translationY(konfetiAlani.getHeight() + 200).rotation(random.nextFloat() * 1000)
                    .setDuration(2000 + random.nextInt(3000)).setInterpolator(new DecelerateInterpolator(0.5f))
                    .withEndAction(() -> konfetiAlani.removeView(konfeti)).start();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        verileriYukle();
        guncelleEkrani();
    }

    private void verileriYukle() {
        GUNLUK_HEDEF = dbHelper.getDailyTarget();
        mevcutSuMiktari = dbHelper.getDailyConsumedWater();
        mevcutBardakMiktari = sharedPreferences.getInt("BardakMiktari", EKLENECEK_MIKTAR);

        String kullaniciAdi = sharedPreferences.getString("KullaniciAdi", "Misafir");
        if (textViewHosgeldin != null) textViewHosgeldin.setText("Hoş Geldiniz, " + kullaniciAdi + "!");

        TextView textViewTarih = findViewById(R.id.textViewTarih);
        if (textViewTarih != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM EEEE", new Locale("tr", "TR"));
            textViewTarih.setText("Bugün: " + sdf.format(new Date()));
        }
    }

    public void undoWater(View view) {
        if (mevcutSuMiktari >= mevcutBardakMiktari) {
            mevcutSuMiktari -= mevcutBardakMiktari;
            dbHelper.logWaterConsumption(mevcutSuMiktari);
            guncelleEkrani();
        }
    }

    private void guncelleEkrani() {
        if (suMiktariText != null) suMiktariText.setText(mevcutSuMiktari + " / " + GUNLUK_HEDEF + " ml");

        double yuzdeProg = (double) mevcutSuMiktari / GUNLUK_HEDEF;
        int progressDegeri = (int) (yuzdeProg * 100);
        if (progressDegeri > 100) progressDegeri = 100;

        // ✅ Scope hatasını çözen final değişken
        final int finalProgress = progressDegeri;

        ObjectAnimator animation = ObjectAnimator.ofInt(waterProgressBar, "progress", waterProgressBar.getProgress(), finalProgress);
        animation.setDuration(1000).setInterpolator(new DecelerateInterpolator());
        animation.start();

        int kilo = sharedPreferences.getInt("KullaniciKilo", 70);
        int yas = sharedPreferences.getInt("KullaniciYas", 25);
        if (kilo <= 0) kilo = 70;

        double yasBazliOran;
        if (yas < 18) yasBazliOran = 0.70;
        else if (yas < 60) yasBazliOran = 0.60;
        else yasBazliOran = 0.50;

        double icilenLitre = (double) mevcutSuMiktari / 1000.0;
        double bazalSu = (double) kilo * yasBazliOran;
        double toplamVucutSuyu = bazalSu + icilenLitre;
        double toplamKutle = (double) kilo + icilenLitre;
        double yeniYuzde = (toplamVucutSuyu / toplamKutle) * 100.0;

        if (textViewVucutSuYuzdesi != null) {
            String yuzdeMetni = String.format(Locale.US, "%.1f", yeniYuzde);
            textViewVucutSuYuzdesi.setText("Şu an vücudunun %" + yuzdeMetni + "'i su, harikasın!");
        }

        if (imageViewGemi != null) {
            waterProgressBar.post(() -> {
                // ✅ finalProgress kullanarak kırmızılığı bitirdik
                float translationY = -( (float) finalProgress / 100 * waterProgressBar.getHeight() );
                imageViewGemi.animate().translationY(translationY).setDuration(1200).setInterpolator(new DecelerateInterpolator()).start();

                if (mevcutSuMiktari > 0) {
                    if (shipRotateAnimator == null || !shipRotateAnimator.isRunning()) {
                        shipRotateAnimator = ObjectAnimator.ofFloat(imageViewGemi, "rotation", -8f, 8f);
                        shipRotateAnimator.setDuration(1200);
                        shipRotateAnimator.setRepeatCount(ObjectAnimator.INFINITE);
                        shipRotateAnimator.setRepeatMode(ObjectAnimator.REVERSE);
                        shipRotateAnimator.start();
                    }
                } else {
                    if (shipRotateAnimator != null) shipRotateAnimator.cancel();
                    imageViewGemi.animate().rotation(0f).setDuration(500).start();
                }
            });
        }

        Button btnSuEkle = findViewById(R.id.buttonSuEkle);
        if (btnSuEkle != null) btnSuEkle.setText("+" + mevcutBardakMiktari + " ml Su Ekle");
    }

    private void cikisYapVeOturumuKapat() {
        sharedPreferences.edit().putBoolean("KayitTamamlandi", false).apply();
        startActivity(new Intent(DrawerActivity.this, GirisActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }
}