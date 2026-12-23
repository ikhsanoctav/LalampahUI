<p align="center">
  <img src="app/src/main/res/drawable/logo_lalampah_horizontal.png" alt="Logo Lalampah" width="520" />
</p>

# LALAMPAH ONBOARD TRANSIT DISPLAY (HEAD UNIT EDITION)
## Sistem Layanan Informasi Penumpang & Display Kabin Angkutan Umum Kota Bandung

**LALAMPAH** (*Layanan Lacak Mobilitas Pangangkutan Harian*) adalah ekosistem transportasi umum terpadu Kota Bandung (**Trans Metro Bandung / TMB**, **Trans Metro Pasundan / TMP**, dan **DAMRI**). **LalampahUI** merupakan aplikasi antarmuka khusus **Head Unit Android / MID (Multi-Information Display)** yang terpasang di kabin armada bus dengan orientasi **Landscape (Horizontal)** dan mode **Kiosk / Dedicated Launcher** permanen yang terhubung ke speaker kabin serta backend **Lalampah-Web**.

> [!NOTE]
> **Status Prototipe:** Sistem ini masih bersifat prototipe karena masih memerlukan pengembangan lanjutan serta penyesuaian teknis dan operasional agar selaras dengan kondisi terkini di lapangan (seperti integrasi perangkat keras armada/head unit, validasi data koridor dan titik halte secara langsung, serta integrasi sistem pembayaran dan kebijakan operasional mitra terkait). Jika Anda tertarik untuk pengembangan lebih lanjut, kolaborasi, atau implementasi, silakan hubungi melalui Instagram [@ikhsanoctav](https://instagram.com/ikhsanoctav).

---

## 🚀 Fitur Utama

### 1. 💳 Dynamic Onboard QRIS
- Menampilkan QR Code dinamis resmi armada bus secara otomatis:
  ```text
  LALAMPAH-BUS:{bus_id}:{plate_number}:{route_code}:{origin}:{destination}:{fare}
  ```
- Didesain dengan latar putih beresolusi tinggi (*optical high-contrast*) serta bingkai berdenyut halus (*subtle pulse*) agar sangat mudah dipindai kamera HP penumpang dari jarak kursi maupun pintu masuk.
- Dilengkapi info tarif flat Rp 5.000 dan penegasan kebijakan **Transit 2 Jam Bebas Biaya (Rp 0)**.

### 2. 📍 Indikator Halte Depan (Next Stop Indicator)
- Menampilkan nama halte pemberhentian selanjutnya dengan tipografi besar dan jelas:
  - Jarak meter (*Haversine distance*) menuju halte.
  - Estimasi waktu kedatangan (ETA) dalam menit.
  - Urutan halte berikutnya (*upcoming stops progression line*).

### 3. 🔊 Voice Announcement (Speaker Kabin Transum)
- Terintegrasi langsung dengan audio amplifier kabin kendaraan.
- Menggunakan **Android Text-To-Speech (TTS) Bahasa Indonesia** dan jingle bel ganda (*Ding-Dong chime*):
  - **Mendekati Halte (< 300 meter):** *"Pemberhentian selanjutnya: Halte Alun-Alun Bandung. Bagi penumpang yang akan turun, persiapkan diri dan barang bawaan Anda."*
  - **Tiba di Halte (0 meter):** *"Saat ini kita tiba di Halte Alun-Alun Bandung..."*
  - **Saat Pembayaran Berhasil:** *"Pembayaran tiket berhasil. Selamat menikmati perjalanan bersama Lalampah."*

### 4. 👥 Indikator Jumlah & Kapasitas Penumpang
- Menampilkan rasio penumpang terkini terhadap kapasitas bus (`current_passengers / capacity`).
- Bar indikator visual dinamis dengan kode warna standar Dishub:
  - 🟢 **Hijau (< 60%):** Kabin Longgar.
  - 🟡 **Kuning (60% - 85%):** Kapasitas Sedang.
  - 🔴 **Merah (> 85%):** Kabin Padat / Kursi Penuh.
- Status sisa kursi kosong di kabin.

### 5. 👤 Identitas Pengemudi & Status Armada
- Nama supir bertugas (*shift driver*), nomor lambung/pelat nomor polisi (`D 7812 AB`).
- Nama koridor rute (`TMB-01 Cibiru - Elang`).
- Jam digital real-time (WIB) & indikator telematika GPS.

### 6. 🔔 Popup Notifikasi Pembayaran Berhasil
- Muncul secara real-time saat penumpang melakukan transaksi via aplikasi Lalampah Mobile.
- Animasi centang hijau, menampilkan nama penumpang, nomor tiket, nominal tarif, serta penambahan otomatis muatan kabin (+1).
- Otomatis tertutup dalam tempo 4 detik agar tidak mengganggu navigasi halte.

### 7. 🛠️ Toolbar Kontrol Simulasi & Demo (Bawah Layar)
Tombol tersembunyi di pojok kanan bawah untuk pengujian cepat di meja kerja / tanpa perlu bus berjalan:
- **Tes Bayar QRIS (+1):** Mensimulasikan pembayaran penumpang, popup, suara speaker, dan penambahan muatan.
- **Tes Speaker (<300m):** Menguji suara jingle bel dan pengumuman halte depan ke speaker.
- **Tiba di Halte:** Menguji audio saat bus sampai di shelter.
- **Halte Selanjutnya:** Melompat ke halte berikutnya di koridor.
- **Atur Penumpang (+ / -):** Menambah/mengurangi muatan penumpang secara manual.

---

## 📱 Kiosk Mode & Head Unit Integration

Aplikasi ini telah dikonfigurasi sebagai **Head Unit Dedicated Launcher**:
1. **Auto-Start saat Kontak ACC On:**
   - Terdaftar di `AndroidManifest.xml` dengan penerima `RECEIVE_BOOT_COMPLETED` dan `QUICKBOOT_POWERON`. Begitu kelistrikan bus aktif, sistem langsung memuat aplikasi.
2. **Kiosk Launcher Category:**
   - Memiliki filter `<category android:name="android.intent.category.HOME" />`, sehingga dapat dipilih sebagai Home Launcher permanen di Head Unit.
3. **Immersive Sticky Mode:**
   - Bilah navigasi Android (*Back, Home, Recent*) dan status bar disembunyikan secara permanen (`View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY` / `WindowInsetsController`).
4. **Keep Screen On:**
   - Layar tidak akan pernah terkunci (*never sleep*) selama kendaraan beroperasi.

---

## 🛠️ Cara Install & Jalankan

### 1. Install ke Perangkat Head Unit / Android Emulator
Pastikan perangkat terhubung via USB / Wi-Fi ADB:
```bash
adb install -r D:/PROJECT/LalampahUI/app/build/outputs/apk/debug/app-debug.apk
```

### 2. Jadikan Default Launcher (Kiosk Mode)
Jalankan perintah ini melalui ADB untuk mengunci Head Unit ke aplikasi Lalampah Display:
```bash
adb shell cmd package set-home-activity com.lalampah.display/.MainActivity
```

### 3. Kompilasi Ulang Source Code
```bash
cd D:/PROJECT/LalampahUI
.\gradlew.bat assembleDebug
```
Lokasi file APK hasil kompilasi:
`D:\PROJECT\LalampahUI\app\build\outputs\apk\debug\app-debug.apk`

---

## 🌐 Koneksi ke Backend `lalampah-web`
Secara default, repository mengarah ke endpoint lokal:
- Emulator: `http://10.0.2.2:8000/api/v1/`
- Head Unit / Wi-Fi Real: Ubah IP host melalui `DisplaySyncRepository.baseUrl` atau melalui dialog simulasi di layar.

---

## 🔗 Ekosistem Lalampah

1. **[Lalampah-Web](https://github.com/ikhsanoctav/Lalampah-Web)** — Portal web publik, dashboard operasional multi-role (Superadmin Dishub, Operator Armada, Petugas Halte, Pengemudi, Penumpang), dan REST API backend (Laravel + React).
2. **[LalampahApps](https://github.com/ikhsanoctav/LalampahApps)** — Aplikasi mobile Android untuk penumpang komuter.
3. **[LalampahUI](https://github.com/ikhsanoctav/LalampahUI)** *(Repositori ini)* — Aplikasi Head Unit / Display Kabin Bus untuk QRIS dinamis, indikator halte berikutnya, dan pengumuman suara otomatis.
