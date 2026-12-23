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

## 📖 Apa itu LALAMPAH?

**LALAMPAH** (*Layanan Lacak Mobilitas Pangangkutan Harian*) — yang juga terinspirasi dari kata bahasa Sunda *"lalampah"* (perjalanan/bepergian) — adalah ekosistem platform transportasi publik cerdas (*smart mobility*) yang dirancang untuk layanan angkutan umum perkotaan Kota Bandung dan Bandung Raya, mencakup **Trans Metro Bandung (TMB)**, **Trans Metro Pasundan (TMP)**, dan **Perum DAMRI**.

Platform ini hadir untuk menjawab tantangan utama pengguna maupun pengelola transportasi publik di lapangan: mulai dari ketidakpastian posisi dan waktu kedatangan bus di halte, kemudahan transaksi non-tunai di dalam armada, hingga kebutuhan pemantauan operasional armada secara real-time oleh Dinas Perhubungan (Dishub), operator, petugas halte, dan pengemudi.

Dalam satu ekosistem terintegrasi, **LALAMPAH** menghubungkan tiga bagian utama:
- **Pusat Kendali & Portal Web (`Lalampah-Web`):** Menyediakan peta pemantauan telemetri GPS secara langsung, manajemen koridor dan titik halte berbasis GIS, dashboard khusus untuk 5 peran pengguna, serta REST API sebagai penghubung seluruh layanan.
- **Aplikasi Penumpang (`LalampahApps`):** Memudahkan warga memantau pergerakan bus terdekat di peta, mencari rute antar-halte, membayar ongkos via QRIS onboard, dan menyimpan tiket digital aktif (termasuk integrasi transit bebas biaya 2 jam).
- **Layar Kabin Bus (`LalampahUI`):** Head Unit di dalam bus yang menampilkan QRIS pembayaran dinamis, informasi halte berikutnya beserta jarak dan estimasi waktu tiba, serta pengumuman suara otomatis di kabin.

---

## 🔗 Ekosistem Lalampah

| Komponen | Peran dalam Ekosistem | Repositori |
| :--- | :--- | :--- |
| **Lalampah-Web** | Portal publik, dashboard multi-role (5 peran), peta GIS telemetri, & REST API backend | [ikhsanoctav/Lalampah-Web](https://github.com/ikhsanoctav/Lalampah-Web) |
| **LalampahApps** | Aplikasi Android penumpang untuk tracking bus, scan QRIS onboard, & tiket digital | [ikhsanoctav/LalampahApps](https://github.com/ikhsanoctav/LalampahApps) |
| **LalampahUI** *(Repo ini)* | Aplikasi Head Unit / Display Kabin Bus untuk QRIS dinamis, info halte, & pengumuman suara | [ikhsanoctav/LalampahUI](https://github.com/ikhsanoctav/LalampahUI) |

---

## 🔄 Peran Head Unit dalam Ekosistem

**LalampahUI** berjalan secara permanen di layar dashboard/kabin bus (orientasi *Landscape*) sebagai pusat informasi penumpang dan terminal pembayaran onboard:
1. Mengambil data rute, daftar halte, status pengemudi, dan riwayat transaksi bus dari **Lalampah-Web**.
2. Menghitung jarak posisi bus terhadap halte berikutnya (*Haversine distance*) dan memutar pengumuman suara otomatis di speaker kabin saat bus mendekati atau tiba di halte.
3. Menampilkan QR Code dinamis unik milik bus agar penumpang dapat langsung melakukan pembayaran lewat aplikasi **LalampahApps**, lalu memunculkan notifikasi konfirmasi pembayaran di layar kabin secara real-time.

---

## ✨ Fitur Utama

### 1. Dynamic Onboard QRIS (`QrisSection`, `QrCodeGenerator`)
- Menghasilkan QR Code dinamis resmi armada bus secara otomatis dengan payload:
  ```text
  LALAMPAH-BUS:{bus_id}:{plate_number}:{route_code}:{origin}:{destination}:{fare}
  ```
- Didesain dengan kontras tinggi (*optical high-contrast*) agar mudah dipindai kamera aplikasi **LalampahApps** dari kursi maupun pintu masuk.
- Menampilkan informasi tarif flat **Rp 5.000** serta penegasan kebijakan **Transit 2 Jam Bebas Biaya (Rp 0)**.

### 2. Indikator Halte Berikutnya (`NextStopIndicator`, `GeoUtils`)
- Menampilkan nama halte tujuan selanjutnya secara besar dan mudah dibaca oleh seluruh penumpang kabin.
- Menghitung jarak ke halte berikutnya dalam meter menggunakan rumus **Haversine** (`GeoUtils`), estimasi waktu tiba (**ETA** dalam menit), dan garis progres halte berikutnya.

### 3. Pengumuman Suara Kabin Otomatis (`TransitAnnouncementManager`)
- Terintegrasi dengan speaker kabin kendaraan menggunakan **Android Text-To-Speech (TTS) Bahasa Indonesia** serta jingle bel khas budaya Sunda (`chime_angklung`, `chime_degung`, `chime_es_lilin`, `chime_halo_halo_bandung`, `chime_manuk_dadali`, `sunda_payment_chime`, `sunda_shift_chime`, `sunda_transit_chime`):
  - **Mendekati Halte (< 300 m):** *"Pemberhentian selanjutnya: Halte ..."*
  - **Tiba di Halte:** Pengumuman kedatangan halte secara otomatis.
  - **Pembayaran Berhasil:** Jingle konfirmasi + ucapan terima kasih saat penumpang selesai scan QRIS (`PaymentSuccessModal`).

### 4. Monitoring Okupansi, Shift Pengemudi & Transaksi Kabin
- **Driver Header & Shift Modal (`DriverHeaderBar`, `DriverShiftModal`):** Informasi pengemudi bertugas, nomor polisi bus, koridor aktif, dan pergantian shift dinas.
- **Okupansi Penumpang (`PassengerOccupancyBar`):** Indikator jumlah kursi terisi secara langsung.
- **Daftar Transaksi Onboard (`OnboardTransactionList`):** Log pembayaran QRIS/aplikasi terbaru di dalam bus.
- **Kontrol Simulasi (`SimulationControlsBar`):** Panel simulasi pergerakan halte/bus dan pengujian pembayaran untuk keperluan demo & pengujian di lapangan.

### 5. Mode Kiosk & Auto-Boot (`BootReceiver`)
- Terdaftar di `AndroidManifest.xml` dengan `RECEIVE_BOOT_COMPLETED` dan `QUICKBOOT_POWERON` agar otomatis terbuka saat kelistrikan bus dinyalakan.
- Mendukung kategori **Home Launcher Kiosk** (`android.intent.category.HOME`), mode layar penuh *immersive* (menyembunyikan navigation bar & status bar), serta *keep screen on* selama operasional.

---

## 📂 Struktur Direktori

```text
LalampahUI/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml                  # BootReceiver & Kiosk HOME launcher config
│   │   ├── java/com/lalampah/display/
│   │   │   ├── LalampahDisplayApp.kt            # Application class
│   │   │   ├── MainActivity.kt                  # Landscape immersive kiosk activity
│   │   │   ├── data/
│   │   │   │   ├── api/                         # DisplayApiService & DisplaySyncRepository
│   │   │   │   ├── audio/                       # TransitAnnouncementManager (TTS + Chimes)
│   │   │   │   └── model/                       # DisplayModels & DummyTransitData
│   │   │   ├── receiver/
│   │   │   │   └── BootReceiver.kt              # Auto-start saat perangkat menyala
│   │   │   ├── ui/
│   │   │   │   ├── DisplayMainScreen.kt         # Layar utama dashboard kabin
│   │   │   │   ├── components/                  # QrisSection, NextStopIndicator, Modals, dll.
│   │   │   │   └── theme/                       # Color.kt, Theme.kt, Type.kt
│   │   │   └── utils/                           # GeoUtils (Haversine) & QrCodeGenerator
│   │   └── res/raw/                             # File audio chime khas Sunda (.wav)
│   └── build.gradle.kts
└── gradlew / gradlew.bat
```

---

## 🚀 Cara Install & Jalankan

### 1. Kompilasi APK
```powershell
.\gradlew.bat assembleDebug
```
File APK hasil build akan berada di `app/build/outputs/apk/debug/app-debug.apk`.

### 2. Install ke Head Unit / Android Emulator via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 3. (Opsional) Jadikan Default Kiosk Launcher
```bash
adb shell cmd package set-home-activity com.lalampah.display/.MainActivity
```

### 4. Konfigurasi Koneksi ke Backend `Lalampah-Web`
- **Emulator Android:** Secara default mengarah ke `http://10.0.2.2:8000/api/v1/`.
- **Head Unit / Perangkat Fisik:** Sesuaikan alamat IP server melalui `DisplaySyncRepository.baseUrl` atau dialog pengaturan/simulasi di layar.
