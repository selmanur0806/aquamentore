package com.example.aquamentor;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class SifremiUnuttumActivity extends AppCompatActivity {

    private EditText editTextUnuttumKullaniciAdi;
    private EditText editTextUnuttumEmailDogrulama;
    private TextView textViewKurtarilanSifre;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sifremi_unuttum);

        editTextUnuttumKullaniciAdi = findViewById(R.id.editTextUnuttumKullaniciAdi);
        editTextUnuttumEmailDogrulama = findViewById(R.id.editTextUnuttumEmailDogrulama);
        textViewKurtarilanSifre = findViewById(R.id.textViewKurtarilanSifre);

        dbHelper = new DatabaseHelper(this);
    }

    public void sifreyiGoster(View view) {
        String girilenKullaniciAdi = editTextUnuttumKullaniciAdi.getText().toString().trim();
        String girilenEmailParcasi = editTextUnuttumEmailDogrulama.getText().toString().trim();

        if (TextUtils.isEmpty(girilenKullaniciAdi) || TextUtils.isEmpty(girilenEmailParcasi)) {
            Toast.makeText(this, "Lütfen tüm alanları doldurunuz.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ DatabaseHelper içindeki metot ile tam uyumlu çağrı
        String sifre = dbHelper.getPasswordIfValid(girilenKullaniciAdi, girilenEmailParcasi);

        if (sifre != null) {
            textViewKurtarilanSifre.setText("Şifreniz: " + sifre);
            textViewKurtarilanSifre.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Güvenlik kontrolü başarılı!", Toast.LENGTH_LONG).show();
        } else {
            textViewKurtarilanSifre.setText("Hata: Bilgiler eşleşmiyor.");
            Toast.makeText(this, "Kayıtlı hesap bulunamadı veya bilgiler yanlış.", Toast.LENGTH_LONG).show();
        }
    }
}