package com.example.aquamentor;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME_OUT = 2000; // 2 saniye bekleme süresi

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // SharedPreferences'ı başlat
        SharedPreferences sharedPreferences = getSharedPreferences("KullaniciVerileri", Context.MODE_PRIVATE);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

                // Kullanıcının şu anda OTURUMU AÇIK mı kontrol et
                boolean isSessionActive = sharedPreferences.getBoolean("OturumAcik", false);

                Intent i;

                if (isSessionActive) {
                    // Oturum zaten açıksa (Kullanıcı daha önce giriş yapmışsa), direkt Ana Menüye git
                    i = new Intent(SplashActivity.this, DrawerActivity.class);
                } else {
                    // Oturum kapalıysa veya uygulama ilk kez açılıyorsa, KESİNLİKLE Giriş ekranına git
                    // Giriş ekranının altında zaten "Hesabın yok mu? Kayıt Ol" butonu var.
                    i = new Intent(SplashActivity.this, GirisActivity.class);
                }

                startActivity(i);
                finish();
            }
        }, SPLASH_TIME_OUT);
    }
}