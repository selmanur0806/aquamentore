package com.example.aquamentor;

import android.content.Context;
import android.content.Intent; // Eklendi
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class GuncelleActivity extends AppCompatActivity {

    private EditText editTextYeniKilo, editTextYeniBoy, editTextYeniYas;
    private RadioGroup radioGroupAktivite;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private TextView textViewGuncelleBaslik;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guncelle);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("KullaniciVerileri", Context.MODE_PRIVATE);

        textViewGuncelleBaslik = findViewById(R.id.textViewGuncelleBaslik);
        editTextYeniKilo = findViewById(R.id.editTextYeniKilo);
        editTextYeniBoy = findViewById(R.id.editTextYeniBoy);
        editTextYeniYas = findViewById(R.id.editTextYeniYas);
        radioGroupAktivite = findViewById(R.id.radioGroupAktiviteGuncelle);

        String kullaniciAdi = sharedPreferences.getString("KullaniciAdi", "Kullanıcı");
        if (textViewGuncelleBaslik != null) {
            textViewGuncelleBaslik.setText("Selam " + kullaniciAdi + ", Profilini Tamamla");
        }

        try {
            int eskiKilo = sharedPreferences.getInt("KullaniciKilo", 0);
            int eskiBoy = sharedPreferences.getInt("KullaniciBoy", 0);
            int eskiYas = sharedPreferences.getInt("KullaniciYas", 0);

            if (eskiKilo > 0) editTextYeniKilo.setText(String.valueOf(eskiKilo));
            if (eskiBoy > 0) editTextYeniBoy.setText(String.valueOf(eskiBoy));
            if (eskiYas > 0) editTextYeniYas.setText(String.valueOf(eskiYas));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void profilGuncelleAction(View view) {
        try {
            String kiloStr = editTextYeniKilo.getText().toString().trim();
            String boyStr = editTextYeniBoy.getText().toString().trim();
            String yasStr = editTextYeniYas.getText().toString().trim();

            if (kiloStr.isEmpty() || boyStr.isEmpty() || yasStr.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                return;
            }

            int yeniKilo = Integer.parseInt(kiloStr);
            int yeniBoy = Integer.parseInt(boyStr);
            int yeniYas = Integer.parseInt(yasStr);

            int selectedId = radioGroupAktivite.getCheckedRadioButtonId();
            String aktiviteDurumu = "Az (Hareketsiz)";
            if (selectedId != -1) {
                RadioButton selectedRadio = findViewById(selectedId);
                if (selectedRadio != null) {
                    aktiviteDurumu = selectedRadio.getText().toString();
                }
            }

            // 1. SharedPreferences Kaydı
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("KullaniciKilo", yeniKilo);
            editor.putInt("KullaniciBoy", yeniBoy);
            editor.putInt("KullaniciYas", yeniYas);
            editor.putString("KullaniciAktivite", aktiviteDurumu);
            editor.putBoolean("KayitTamamlandi", true);
            editor.apply();

            // 2. Veritabanı Kaydı
            if (dbHelper != null) {
                dbHelper.updateFullBioProfile(yeniKilo, yeniBoy, yeniYas, aktiviteDurumu);
            }

            Toast.makeText(this, "Biyometrik verileriniz entegre edildi! 🚀", Toast.LENGTH_SHORT).show();

            // 🔥 ÇÖZÜM BURADA: finish() yerine Intent ile DrawerActivity'e yönlendiriyoruz
            Intent intent = new Intent(GuncelleActivity.this, DrawerActivity.class);
            // Stack'i temizleyerek tertemiz bir geçiş yapıyoruz
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Lütfen sadece sayı giriniz!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Bir hata oluştu: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}