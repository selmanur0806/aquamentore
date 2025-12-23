package com.example.aquamentor;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class GirisActivity extends AppCompatActivity {

    private EditText editTextGirisKullaniciAdi;
    private EditText editTextGirisSifre;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_giris);

        // Arayüz elemanlarını Java koduna bağlama
        editTextGirisKullaniciAdi = findViewById(R.id.editTextGirisKullaniciAdi);
        if (editTextGirisKullaniciAdi == null) {
            // Eğer XML'de id farklıysa hata almamak için kontrol
            editTextGirisKullaniciAdi = findViewById(R.id.editTextGirisKullaniciAdi);
        }

        editTextGirisSifre = findViewById(R.id.editTextGirisSifre);
        Button btnKayitOlGecis = findViewById(R.id.btnKayitOlGecis);

        // Veritabanı başlatma
        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("KullaniciVerileri", Context.MODE_PRIVATE);

        // Kayıt Ol butonuna tıklandığında KayitActivity'e geçiş yap
        if (btnKayitOlGecis != null) {
            btnKayitOlGecis.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(GirisActivity.this, KayitActivity.class);
                    startActivity(intent);
                }
            });
        }
    }

    // Giriş Yap butonuna tıklandığında çalışır
    public void girisYap(View view) {
        String girilenKullaniciAdi = editTextGirisKullaniciAdi.getText().toString().trim();
        String girilenSifre = editTextGirisSifre.getText().toString().trim();

        // Alanların boş kontrolü
        if (TextUtils.isEmpty(girilenKullaniciAdi) || TextUtils.isEmpty(girilenSifre)) {
            Toast.makeText(this, "Lütfen kullanıcı adı ve şifreyi giriniz.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Doğrulama Kontrolü (SQLite üzerinden)
        if (dbHelper.checkUser(girilenKullaniciAdi, girilenSifre)) {
            // Giriş Başarılı
            Toast.makeText(this, "Giriş başarılı!", Toast.LENGTH_SHORT).show();

            // Oturum bilgilerini kaydet
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("OturumAcik", true);
            editor.putString("KullaniciAdi", girilenKullaniciAdi);
            editor.apply();

            // Kullanıcının kilosunu kontrol et
            int mevcutKilo = dbHelper.getKullaniciKilosu();

            // SharedPreferences'ta kayıt tamamlanmış mı kontrolü (Daha güvenli)
            boolean profilTamam = sharedPreferences.getBoolean("KayitTamamlandi", false);

            if (mevcutKilo <= 0 || !profilTamam) {
                // Kilo henüz girilmemişse, kullanıcıyı profil tamamlama ekranına yönlendir
                Toast.makeText(this, "Lütfen biyometrik verilerinizi tamamlayın.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(GirisActivity.this, GuncelleActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } else {
                // Kilo zaten varsa, direkt ana su takip ekranına geçiş yap
                Intent intent = new Intent(GirisActivity.this, DrawerActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
            finish();

        } else {
            // Giriş Başarısız
            Toast.makeText(this, "Kullanıcı adı veya şifre hatalı.", Toast.LENGTH_LONG).show();
        }
    }

    // Üye Ol butonunun XML'deki onClick'i için gerekli metot
    public void kayitSayfasinaGit(View view) {
        Intent intent = new Intent(GirisActivity.this, KayitActivity.class);
        startActivity(intent);
    }

    // Şifremi Unuttum butonuna tıklandığında çalışır
    public void sifremiUnuttumSayfasinaGit(View view) {
        Intent intent = new Intent(GirisActivity.this, SifremiUnuttumActivity.class);
        startActivity(intent);
    }
}