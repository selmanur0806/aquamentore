package com.example.aquamentor;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

public class KayitActivity extends AppCompatActivity {

    private EditText editTextKullaniciAdi;
    private EditText editTextEmail;
    private EditText editTextSifre;
    private EditText editTextSifreTekrar;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kayit);

        // Arayüz elemanlarını bağlıyoruz
        editTextKullaniciAdi = findViewById(R.id.editTextKullaniciAdi);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextSifre = findViewById(R.id.editTextSifre);
        editTextSifreTekrar = findViewById(R.id.editTextSifreTekrar);

        sharedPreferences = getSharedPreferences("KullaniciVerileri", Context.MODE_PRIVATE);
        dbHelper = new DatabaseHelper(this);
    }

    public void kayitVeGecis(View view) {
        String kullaniciAdi = editTextKullaniciAdi.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String sifre = editTextSifre.getText().toString().trim();
        String sifreTekrar = editTextSifreTekrar.getText().toString().trim();

        // Alanların boş olup olmadığını kontrol et
        if (TextUtils.isEmpty(kullaniciAdi) || TextUtils.isEmpty(email) || TextUtils.isEmpty(sifre) || TextUtils.isEmpty(sifreTekrar)) {
            Toast.makeText(this, "Lütfen tüm alanları doldurunuz!", Toast.LENGTH_LONG).show();
            return;
        }

        // Şifrelerin uyuşup uyuşmadığını kontrol et
        if (!sifre.equals(sifreTekrar)) {
            Toast.makeText(this, "Şifreleriniz eşleşmiyor!", Toast.LENGTH_LONG).show();
            return;
        }

        // VERİ KAYIT: Kilo: 0.0, Hedef: 0, Aktivite: "Az" (Girişten sonra doldurulacak)
        boolean basarili = dbHelper.saveUserRegistration(kullaniciAdi, sifre, email, 0.0, 0, "Az");

        if (basarili) {
            Toast.makeText(this, "Hesabınız oluşturuldu! Şimdi giriş yapın.", Toast.LENGTH_LONG).show();

            // UYGULAMADAN ATMA SORUNUNU ÇÖZEN KISIM:
            // Kayıt bitince otomatik Giriş sayfasına yönlendiriyoruz
            Intent intent = new Intent(KayitActivity.this, GirisActivity.class);

            // Temizlik: Kayıt sayfasını geri yığınından temizle
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(intent);
            finish(); // Kayıt ekranını kapat
        } else {
            Toast.makeText(this, "Kayıt sırasında bir hata oluştu.", Toast.LENGTH_SHORT).show();
        }
    }
}