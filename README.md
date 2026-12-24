# Tahfidzku - Aplikasi Manajemen dan Pencatatan Progress Hafalan Santri Pesantren

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20(Material%203)-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Backend](https://img.shields.io/badge/Backend-Node.js%20%7C%20Express.js-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)
[![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20Sequelize-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20StateFlow-FF6F00)](https://developer.android.com/topic/architecture)

**Tahfidzku** adalah aplikasi mobile Android berbasis klien-server yang dirancang khusus untuk pondok pesantren tahfidz guna mengelola, mencatat, dan memantau progres setoran hafalan Al-Qur'an santri secara terstruktur, digital, dan transparan.

Proyek ini dibangun selaras 100% dengan **Software Requirements Specification (SRS) Versi 1.1** dan memenuhi seluruh kriteria kelulusan **Pedoman Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026**.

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

## 📅 Log Kemajuan Proyek Mingguan (32 Git Commits)

Berikut adalah rekapitulasi 32 commit Git yang merepresentasikan alur pengerjaan selama 16 minggu perkuliahan:

| Minggu | Hash | Pesan Commit & Deskripsi Pekerjaan |
|---|---|---|
| **M1** | `eace114` | `docs: inisialisasi repositori, README panduan proyek PAM 2026, dan dokumen SRS v1.1` |
| **M2** | `4df23e7` | `feat(backend): inisialisasi skema MySQL, konfigurasi Sequelize, dan model 12 entitas relasional` |
| **M2** | `87e1230` | `feat(backend): implementasi data referensi 114 surah Al-Qur'an dan skrip seeder awal` |
| **M3** | `233f442` | `feat(backend): implementasi middleware JWT auth dan kontrol otorisasi berbasis peran (RBAC)` |
| **M4** | `ab2af19` | `feat(backend): implementasi controller dan routing REST API CRUDS untuk seluruh entitas SRS v1.1` |
| **M5** | `9241185` | `feat(backend): implementasi server Express.js, audit log, dan skrip DDL SQL database_tahfidzku` |
| **M6** | `4412ff1` | `feat(android): konfigurasi Gradle build, libs.versions.toml, dan wrapper project Tahfidzku` |
| **M6** | `bc7e562` | `feat(android): penyiapan AndroidManifest, resources, strings, themes, dan FileProvider` |
| **M7** | `6f5bb72` | `feat(android): implementasi tema Material 3 warna islami pesantren dan tipografi` |
| **M7** | `7adb723` | `feat(android): implementasi data model dan DTO untuk seluruh entitas REST API` |
| **M8** | `3595982` | `feat(android): implementasi DataStore untuk token management sesi JWT dan FileStorageManager` |
| **M8** | `8137d90` | `feat(android): implementasi Retrofit API service, AuthInterceptor, dan TokenAuthenticator` |
| **M9** | `2abfd03` | `feat(android): implementasi repository layer dan AppContainer dependency injection` |
| **M9** | `d1dd4be` | `feat(android): implementasi reusable UI components, StatusBadge, TopAppBar, dan BottomNavBar` |
| **M10** | `115b031` | `feat(android): implementasi ViewModel layer (Auth, Santri, Ustadz, Halaqah, Setoran) dengan StateFlow` |
| **M10** | `62e6336` | `feat(android): implementasi ViewModel layer (Kehadiran, Target, Progress, Laporan, Berkas) dan PenyediaViewModel Factory` |
| **M11** | `14ecc29` | `feat(android): implementasi layar autentikasi (SplashScreen, LoginScreen, RegisterWaliScreen, GantiPasswordScreen, ProfilScreen)` |
| **M11** | `9995d50` | `feat(android): implementasi layar Admin (AdminDashboardScreen, KelolaSantriScreen, FormSantriScreen dengan impor CSV)` |
| **M12** | `823483f` | `feat(android): implementasi layar Admin (KelolaUstadzScreen, KelolaHalaqahScreen, KodeUndanganScreen, AdminLaporanScreen)` |
| **M12** | `a8a8743` | `feat(android): implementasi layar Ustadz (UstadzHomeScreen, InputSetoranScreen 4-step wizard, RiwayatSetoranScreen)` |
| **M13** | `76d27a7` | `feat(android): implementasi layar Ustadz (KehadiranHalaqahScreen presensi batch, ProgressHalaqahScreen monitoring)` |
| **M13** | `30533b4` | `feat(android): implementasi layar Santri (SantriHomeScreen ringkasan, PetaHafalanScreen 30 juz, RiwayatSetoranSantriScreen, TargetSantriScreen)` |
| **M14** | `f0a1dae` | `feat(android): implementasi layar Wali Santri (WaliHomeScreen multi-anak, RiwayatAnakScreen, TambahAnakScreen kode undangan)` |
| **M14** | `26189cc` | `feat(android): implementasi layar BerkasLaporanScreen untuk manajemen file lokal (PDF/CSV/Share Sheet)` |
| **M15** | `79ad2ed` | `feat(android): implementasi NavHost Navigation Compose multi-halaman dengan route arguments dan dynamic start destination` |
| **M15** | `e66df94` | `feat(android): inisialisasi TahfidzkuApp Application container dan MainActivity entry point Jetpack Compose` |
| **M15** | `631743e` | `test(android): implementasi unit test logika validasi setoran, rentang ayat, dan predikat kelulusan` |
| **M16** | `09b7332` | `test(android): implementasi unit test perhitungan persentase target hafalan dan evaluasi status` |
| **M16** | `840b47a` | `test(android): implementasi unit test RBAC authorization, routing berbasis peran, dan validasi kode undangan` |
| **M16** | `eac198c` | `test(backend): implementasi test suite verifikasi aturan bisnis, kalkulasi juz, dan skor predikat` |
| **M16** | `efc94ca` | `docs: penambahan dokumentasi lengkap REST API endpoints dan buku panduan pengguna seluruh peran` |
| **M16** | `HEAD` | `docs: penyelesaian README final, matriks kepatuhan rubrik PAM 2026, dan panduan pengujian` |

---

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

### 2. Akun Demo untuk Pengujian Cepat
- **Admin Pesantren:** `admin` / `admin123`
- **Ustadz Pembina:** `ustadz.hasan` / `ustadz123`
- **Santri:** `santri.ahmad` / `santri123`
- **Wali Santri:** `wali.budi` / `wali123`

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
