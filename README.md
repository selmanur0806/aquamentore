# 🌊 AquaMentor - Akıllı Hidrasyon ve Biyometrik Veri Entegrasyonu

AquaMentor, kullanıcıların günlük su tüketimlerini takip etmelerine yardımcı olan, ancak standart uygulamalardan farklı olarak **kişiselleştirilmiş biyometrik algoritmalar** kullanan bir Android sağlık uygulamasıdır.

## 🚀 Proje Hakkında
Bu proje, modern mobil uygulama geliştirme tekniklerini sağlık verileriyle birleştirir. Kullanıcıların boy, yaş, kilo ve aktivite seviyelerine göre dinamik bir su içme hedefi belirler ve vücut su yüzdesini anlık olarak hesaplar.

### ✨ Temel Özellikler
* **Biyometrik Veri Entegrasyonu:** Kullanıcının yaşına ve kilosuna göre değişen bazal su oranı hesaplaması.
* **Dinamik Hedef Belirleme:** Aktivite seviyesine göre (Az, Orta, Çok) otomatik su hedefi güncelleme.
* **Görsel Geri Bildirim:** Su seviyesiyle birlikte yükselen animasyonlu gemi ve ilerleme çubuğu.
* **Veri Kalıcılığı:** SQLite veritabanı ile tüketim geçmişinin saklanması.
* **Kullanıcı Deneyimi:** Gece/Gündüz modu, konfeti animasyonları ve şifre kurtarma desteği.

## 🛠 Kullanılan Teknolojiler
* **Dil:** Java
* **Veritabanı:** SQLite (Local Storage)
* **UI/UX:** XML, ObjectAnimator, Material Design
* **Depolama:** SharedPreferences (Oturum ve Biyometrik Tercihler)

## 📸 Uygulama Görselleri
> *Buraya uygulamanın ekran görüntülerini (screenshot) ekleyebilirsiniz.*

## 📈 Hesaplama Algoritması
Uygulama, bilimsel hidrasyon standartlarını temel alır:
- **18 Yaş Altı:** %70 Bazal Su Oranı
- **18-60 Yaş:** %60 Bazal Su Oranı
- **60+ Yaş:** %50 Bazal Su Oranı
*İçilen her 250ml su, vücut kitle endeksine göre bu oranı dinamik olarak yukarı taşır.*



---
*Teslim Tarihi: 24.12.2025*
