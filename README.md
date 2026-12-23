<p align="center">
  <img src="app/src/main/res/drawable/logo_lalampah_horizontal.png" alt="Logo Lalampah" width="520" />
</p>

<h1 align="center">LALAMPAH UI — Head Unit & Onboard Display Kabin Bus</h1>

<p align="center">
  <strong>Layanan Lacak Mobilitas Pangangkutan Harian</strong><br/>
  Aplikasi antarmuka khusus <strong>Head Unit Android / MID (Multi-Information Display)</strong> di kabin armada bus Kota Bandung (<strong>Trans Metro Bandung / TMB</strong>, <strong>Trans Metro Pasundan / TMP</strong>, dan <strong>Perum DAMRI</strong>).
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Landscape%20Kiosk-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Audio-TTS%20%2B%20Sunda%20Chime-F59E0B?style=flat-square" alt="TTS + Chime" />
  <img src="https://img.shields.io/badge/Mode-Dedicated%20Launcher-1EA75A?style=flat-square" alt="Kiosk Mode" />
</p>

> [!NOTE]
> **Status Prototipe:** Sistem ini masih bersifat prototipe karena masih memerlukan pengembangan lanjutan serta penyesuaian teknis dan operasional agar selaras dengan kondisi terkini di lapangan (seperti integrasi perangkat keras armada/head unit, validasi data koridor dan titik halte secara langsung, serta integrasi sistem pembayaran dan kebijakan operasional mitra terkait). Jika Anda tertarik untuk pengembangan lebih lanjut, kolaborasi, atau implementasi, silakan hubungi melalui Instagram [@ikhsanoctav](https://instagram.com/ikhsanoctav).

---

## 🔗 Ekosistem Lalampah

| Komponen | Peran dalam Ekosistem | Repositori |
| :--- | :--- | :--- |
| **Lalampah-Web** | Portal publik, dashboard multi-role (5 peran), peta GIS telemetri, & REST API backend | [ikhsanoctav/Lalampah-Web](https://github.com/ikhsanoctav/Lalampah-Web) |
| **LalampahApps** | Aplikasi Android penumpang untuk tracking bus, scan QRIS onboard, & tiket digital | [ikhsanoctav/LalampahApps](https://github.com/ikhsanoctav/LalampahApps) |
| **LalampahUI** *(Repo ini)* | Aplikasi Head Unit / Display Kabin Bus untuk QRIS dinamis, info halte, & pengumuman suara | [ikhsanoctav/LalampahUI](https://github.com/ikhsanoctav/LalampahUI) |

---

## ✨ Fitur Utama

### 1. Dynamic Onboard QRIS (`QrisSection`, `QrCodeGenerator`)
- Menampilkan QR Code dinamis resmi armada bus secara otomatis dengan format:
  ```text
  LALAMPAH-BUS:{bus_id}:{plate_number}:{route_code}:{origin}:{destination}:{fare}
  ```
- Dirancang dengan kontras tinggi agar mudah dipindai kamera aplikasi **LalampahApps** dari kursi maupun pintu masuk, lengkap dengan info tarif flat **Rp 5.000** dan kebijakan **Transit 2 Jam Bebas Biaya (Rp 0)**.

### 2. Indikator Halte Berikutnya (`NextStopIndicator`, `GeoUtils`)
- Menampilkan nama halte tujuan selanjutnya, jarak meter (*Haversine distance*), estimasi waktu tiba (ETA), dan progres rute.

### 3. Pengumuman Suara Otomatis (`TransitAnnouncementManager`)
- Terintegrasi dengan speaker kabin menggunakan **Android Text-To-Speech (TTS) Bahasa Indonesia** dan jingle khas Sunda (*Angklung, Degung, Es Lilin, Halo-Halo Bandung, Manuk Dadali*):
  - **Mendekati Halte (< 300 m)** dan **Tiba di Halte** secara otomatis.
  - **Konfirmasi Pembayaran Berhasil** saat penumpang selesai scan QRIS (`PaymentSuccessModal`).

### 4. Mode Kiosk & Auto-Boot (`BootReceiver`)
- Terdaftar untuk *auto-boot* (`RECEIVE_BOOT_COMPLETED`), mendukung mode **Home Launcher Kiosk** (`HOME` intent), layar *immersive* tanpa bilah navigasi, dan *keep screen on* selama bus beroperasi.

---

## 🚀 Cara Install & Jalankan

### 1. Kompilasi APK
```powershell
.\gradlew.bat assembleDebug
```
File APK akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

### 2. Install ke Head Unit / Emulator via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 3. (Opsional) Jadikan Default Kiosk Launcher
```bash
adb shell cmd package set-home-activity com.lalampah.display/.MainActivity
```

### 4. Koneksi ke Backend `Lalampah-Web`
- **Emulator:** `http://10.0.2.2:8000/api/v1/`
- **Head Unit / Perangkat Fisik:** Sesuaikan IP host pada `DisplaySyncRepository.baseUrl` atau melalui dialog simulasi di layar.
