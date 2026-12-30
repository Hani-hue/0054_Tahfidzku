# Tahfidzku - Aplikasi Manajemen dan Pencatatan Progress Hafalan Santri Pesantren

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20(Material%203)-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Backend](https://img.shields.io/badge/Backend-Node.js%20%7C%20Express.js-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)
[![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20Sequelize-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20StateFlow-FF6F00)](https://developer.android.com/topic/architecture)

**Tahfidzku** adalah aplikasi mobile Android berbasis klien-server yang dirancang khusus untuk pondok pesantren tahfidz guna mengelola, mencatat, dan memantau progres setoran hafalan Al-Qur'an santri secara terstruktur, digital, dan transparan.

> 📦 **Informasi Repositori GitHub Resmi (PAM 2026):**
> - **Mobile Repository:** `0054_Tahfidzku` (Status: **PUBLIC** — memuat seluruh 32+ commit riwayat progress mingguan)
> - **API Repository:** `0054_API_Tahfidzku` (Status: **PUBLIC** — repositori terpisah khusus server REST API Node.js Express + MySQL)

---
## 🛠️ Tech Stack & Arsitektur

### 1. Frontend (Android Client)
- **Bahasa Pemrograman:** Kotlin 2.0.21
- **UI Toolkit:** Jetpack Compose + Material Design 3 Islami (`Emerald Green`, `Sage Green`, `Gold Accent`)
- **Navigasi:** Jetpack Navigation Compose
- **State Management:** MVVM (`ViewModel`, `StateFlow`, `asStateFlow()`)
- **Networking:** Retrofit 2.11.0 + OkHttp 4.12.0 + Gson Converter
- **Session & Token Storage:** Jetpack Preferences DataStore
- **Penyimpanan Berkas:** Native Android `PdfDocument`, FileOutputStream, FileProvider, CSV Writer/Parser
- **Dependency Injection:** Container-based Manual Dependency Injection (`AppContainer`)

### 2. Backend (REST API Server)
- **Runtime:** Node.js v20+ / v22+
- **Web Framework:** Express.js 4.21.2
- **Basis Data:** MySQL 8.0 / MariaDB
- **ORM:** Sequelize 6.37.5
- **Autentikasi & Keamanan:** `jsonwebtoken` (JWT), `bcryptjs`, `cors`, `dotenv`

---

## 👥 Matriks Hak Akses Peran (Role-Based Access Control)

| Fitur Utama | Admin Pesantren | Ustadz Pembina | Santri | Wali Santri |
|---|:---:|:---:|:---:|:---:|
| **Dashboard Statistik Pesantren** | Penuh | — | — | — |
| **Kelola Data Santri (CRUDS + CSV)** | Penuh | Lihat (Halaqahnya) | — | — |
| **Kelola Data Ustadz (CRUDS)** | Penuh | Profil Sendiri | — | — |
| **Kelola Kelompok Halaqah (CRUDS)** | Penuh | Lihat (Binaannya) | — | — |
| **Kelola Kode Undangan Wali** | Buat & Pantau | — | — | Klaim Token |
| **Pencatatan Setoran (CRUDS)** | Monitoring | Input & Nilai | Riwayat Pribadi | Riwayat Anak |
| **Presensi Kehadiran Halaqah (CRUDS)** | Monitoring | Input Batch Presensi | Riwayat Pribadi | Riwayat Anak |
| **Target Hafalan (CRUDS)** | Tetapkan & Hapus | Tetapkan & Evaluasi | Pantau Target | Pantau Target |
| **Peta Hafalan 30 Juz Al-Qur'an** | Akses Semua | Akses Santri Halaqah | Peta Interaktif | Peta Interaktif |
| **Ekspor PDF Rapor & Bagikan Share** | Unduh & Kelola | Unduh & Kelola | Unduh Sendiri | Unduh & Bagikan |

---
---

## 📅 Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **Tahfidzku** berdasarkan riwayat *git commit* aktual pada repositori utama (`0054_Tahfidzku`):

### 📅 Minggu 1 (23 Nov 2026 – 26 Nov 2026)
- **Inisialisasi & Setup Proyek** (`eace114`, `4412ff1`, `bc7e562`, `6f5bb72`): Inisialisasi repositori, README panduan PAM 2026, dokumen SRS v1.1, konfigurasi Gradle/`libs.versions.toml`, `AndroidManifest`, `FileProvider`, serta tema Material 3 bernuansa Islami pesantren.
- **Pondasi Backend REST API & Database MySQL** (`4df23e7`, `87e1230`, `233f442`, `ab2af19`, `9241185`, `e873606`): Pembuatan skema MySQL dan model relasional Sequelize, data referensi 114 surah Al-Qur'an, seeder awal, middleware JWT & RBAC, controller/routing CRUDS seluruh entitas, server Express.js, audit log, DDL SQL, serta otomatisasi pembuatan database `tahfidzku_db`.
- **Lapisan Data, Jaringan & Pondasi Android** (`7adb723`, `3595982`, `8137d90`, `2abfd03`, `d1dd4be`, `115b031`, `62e6336`): Pembuatan DTO/model, `TokenDataStore`, `FileStorageManager`, `RetrofitClient`, `AuthInterceptor`, `TokenAuthenticator`, repository layer & `AppContainer` DI, komponen UI reusable (`StatusBadge`, `TopAppBar`, `BottomNavBar`), serta seluruh ViewModel dengan `StateFlow` dan `PenyediaViewModel`.
- **Autentikasi & Antarmuka Seluruh Role** (`14ecc29`, `9995d50`, `823483f`, `a8a8743`, `76d27a7`, `30533b4`, `f0a1dae`, `26189cc`, `79ad2ed`, `e66df94`): Implementasi layar autentikasi, Admin (Dashboard, Santri + impor CSV, Ustadz, Halaqah, Kode Undangan, Laporan), Ustadz (Dashboard, Input Setoran 4 langkah, Riwayat, Presensi Batch, Progress Halaqah), Santri (Home, Peta 30 Juz, Riwayat, Target), Wali Santri (Multi-anak, Riwayat, Tambah Anak via kode undangan), Berkas Laporan Lokal (PDF/CSV/Share Sheet), serta `NavHost` Navigation Compose.
- **Pengujian & Dokumentasi Awal** (`631743e`, `09b7332`, `840b47a`, `eac198c`, `efc94ca`, `ab70f9e`): Unit test validasi setoran/ayat/predikat, persentase target hafalan, RBAC/routing/kode undangan, test suite backend, dokumentasi REST API, panduan pengguna, dan README kepatuhan rubrik PAM 2026.
- **Perbaikan & Penyempurnaan Fitur** (`b35366a`, `b93a054`, `9119281`, `c9cfad5`, `7fefb06`, `81a15d7`, `eec6d38`, `fb82130`, `49554df`): Sinkronisasi field model & UI, kompatibilitas `AarMetadata`, adaptive launcher icon, penyesuaian `BASE_URL` perangkat fisik, `DatePickerDialog` & validasi form, target juz halaqah, tab rekap kehadiran ustadz, perbaikan model `LaporanSantri`, serta pembaruan SRS v1.1 dan penamaan repositori resmi.

### 📅 Minggu 2 (4 Des 2026)
- **Penyesuaian Antarmuka Dashboard Admin** (`097d77a`): Penyederhanaan label `StatCard` dari *"Total Santri"* menjadi *"Santri"* pada `AdminDashboardScreen.kt`.

### 📅 Minggu 3 (24 Des 2026)
- **Fitur & Skema Backend** (`bb07f85`): Penambahan sesi kehadiran sholat wajib, impor CSV ustadz, endpoint akun wali, dan pembaruan seeder 40 santri.
- **Keamanan & Akurasi Backend** (`356c14d`, `14d7d4b`): Implementasi helper RBAC terpusat (`accessControl.js`), penyimpanan atomik *refresh token* pada registrasi wali, pemisahan *JWT secret* ke `.env`, serta perbaikan perhitungan jumlah ayat dan progres hafalan lintas surah lebih dari dua surah.
- **Pembaruan Dokumentasi Repositori** (`a211ec0`): Pembaruan isi `README.md` langsung melalui repositori GitHub.

📅 Minggu 4 (27 Des 2026)
- Penguatan Backend, Unit Test & Dokumentasi (01fa905, aa0c2c2): Pengetatan RBAC endpoint ustadz, validasi panjang sandi impor CSV ustadz (min. 8 karakter), transaksi penghapusan ustadz, validasi masa berlaku kode undangan, serta penyelarasan dokumentasi API (port 5000, format JSON), SRS, dan regex unit test auth.
- Pondasi Mode Gelap / Terang (Dark Mode) (fe69bc9, f55df6a, 4727532, 3fc8272): Penambahan palet warna gelap bernuansa pesantren (Color.kt), aktivasi DarkColorScheme dan status bar adaptif (Theme.kt), penyimpanan preferensi tema persisten di TokenDataStore.kt, serta penghubungan state tema ke TahfidzkuTheme di MainActivity.kt.
Komponen UI Global Adaptif (6e31e3a, 6f9b803, d52462b): Penerapan warna adaptif mode gelap dan penyesuaian kontras pada AppBottomNavBar.kt, StateViews.kt, dan StatusBadge.kt.
- Layar Autentikasi, Switch Tema & Berkas (b744c7d, 5736728, 144ad8e, bf82026, 1ade56e): Penambahan switch Mode Gelap/Terang di ProfilScreen.kt, penghapusan tombol/dialog Konfigurasi Server API di LoginScreen.kt, serta penerapan warna adaptif mode gelap pada seluruh layar autentikasi dan BerkasLaporanScreen.kt.
- Penerapan Mode Gelap Layar Admin (3d45fc7, b4afab4, bb0b81a, 5769f7b, 7d3b5bb, 672a767, 60060a5, 36ba00a, c95ef09): Penerapan warna adaptif MaterialTheme.colorScheme pada seluruh halaman Admin (Dashboard, Laporan, Form & Kelola Santri/Ustadz/Halaqah, Kode Undangan).
- Penerapan Mode Gelap Layar Ustadz (a4eb2da, d27d6ff, f44018f, 84a8ac9, ef66fc8): Penerapan warna adaptif mode gelap pada InputSetoranScreen.kt, KehadiranHalaqahScreen.kt, ProgressHalaqahScreen.kt, RiwayatSetoranScreen.kt, dan UstadzHomeScreen.kt.
- Penerapan Mode Gelap Layar Santri & Wali (b0b39a4, 4b46501, 6002be9, df82582, 26160f3, 6b52ddb, b3733a5): Penerapan warna adaptif mode gelap pada seluruh halaman Santri (PetaHafalanScreen, RiwayatSetoranSantriScreen, SantriHomeScreen, TargetSantriScreen) dan Wali Santri (RiwayatAnakScreen, TambahAnakScreen, WaliHomeScreen).

## 🚀 Panduan Cepat Menjalankan Sistem

### 1. Menjalankan Backend API
```bash
# 1. Masuk ke direktori backend
cd backend

# 2. Instalasi modul
npm install

# 3. Salin file lingkungan dan sesuaikan password MySQL Anda
cp .env.example .env

# 4. Inisialisasi skema tabel & data seeder bawaan (114 Surah & akun demo)
node seed.js

# 5. Jalankan server API
node server.js
```
Server berjalan di: `http://localhost:3000` (Endpoint health check: `http://localhost:3000/api/health`).

### ## Akun Demo (Default Seeder)

| Role | Username / NIS | Password | Keterangan |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin1234` | Ustadz Pengelola (Admin) |
| **Ustadz** | `ustadz_ahmad` | `ustadz1234` | Ustadz Ahmad Fauzi (Halaqah Al-Fatihah) |
| **Ustadz** | `ustadz_hidayat` | `ustadz1234` | Ustadz Hidayatullah, Lc (Halaqah Al-Ikhlas) |
| **Santri** | `2026001` – `2026020` | `santri1234` | 20 santri sudah tergabung halaqah (contoh: `2026001` Muhammad Rizky) |
| **Santri** | `2026021` – `2026040` | `santri1234` | 20 santri belum tergabung halaqah |
| **Wali Santri** | `wali_budi` | `wali1234` | Budi Santoso (tertaut ke santri `2026001` Muhammad Rizky) |

> **Kode Undangan Aktif (Uji Registrasi / Tambah Anak Wali):** `WALI-RZK2026` (untuk santri `2026002` — Aisyah Nur Rahma).

### 3. Menjalankan Android Client
1. Buka folder ini di **Android Studio**.
2. Biarkan Gradle melakukan sinkronisasi file.
3. Jalankan di **Android Emulator** (URL default `http://10.0.2.2:3000/api/` sudah langsung terhubung ke localhost backend).
4. Tekan **Run App (Shift + F10)**.

---

## 📂 Struktur Direktori Proyek

```
Tester Proyek Akhir/
├── backend/
│   ├── config/database.js          # Konfigurasi koneksi MySQL Sequelize
│   ├── controllers/                # 12 REST API Controller lengkap
│   ├── data/surahData.js           # Dataset lengkap 114 Surah Al-Qur'an
│   ├── middleware/auth.js          # JWT & Role Based Access Control (RBAC)
│   ├── models/                     # 12 Entitas model relasional Sequelize
│   ├── routes/                     # Routing modular Express.js
│   ├── test/auth.test.js           # Unit test aturan bisnis backend
│   ├── database_tahfidzku.sql      # DDL Skrip SQL MySQL murni
│   ├── package.json                # Dependensi backend Express.js
│   ├── seed.js                     # Skrip migrasi & seeder awal
│   └── server.js                   # Entry point Express API server
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml     # Deklarasi izin internet & FileProvider
│   │   ├── res/                    # Ikon, strings, XML file paths, theme
│   │   └── java/com/tahfidzku/app/
│   │       ├── data/
│   │       │   ├── local/          # TokenDataStore & FileStorageManager
│   │       │   ├── model/          # Data model & DTOs
│   │       │   ├── remote/         # Retrofit, AuthInterceptor, Authenticator
│   │       │   └── repository/     # Repository layer & AppContainer DI
│   │       ├── ui/
│   │       │   ├── components/     # TopBar, BottomNav, Badges, StateViews
│   │       │   ├── navigation/     # Screen routes & TahfidzkuNavHost
│   │       │   ├── screens/        # Layar Admin, Ustadz, Santri, Wali, Berkas, Auth
│   │       │   ├── theme/          # Material 3 Color, Type, Shape
│   │       │   └── viewmodel/      # ViewModels (MVVM + StateFlow)
│   │       ├── MainActivity.kt     # Single Activity Compose entry point
│   │       └── TahfidzkuApp.kt     # Application class pembawa AppContainer
│   └── src/test/                   # Unit test Kotlin (Setoran, Target, Auth)
├── DOKUMENTASI_API.md              # Spesifikasi lengkap seluruh endpoint API
├── PANDUAN_PENGGUNA.md             # Buku manual operasional untuk 4 peran
└── README.md                       # Panduan utama proyek PAM 2026
```
