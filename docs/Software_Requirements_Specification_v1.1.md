# Software Requirements Specification (SRS)
## Sistem Informasi Manajemen & Pencatatan Progres Hafalan Santri (Tahfidzku)

---

| Dokumen | Nilai |
| :--- | :--- |
| **Document ID** | `SRS-TAHFIDZKU-V1.1` |
| **Version Number** | `1.1 (Final Rubrik PAM 2026)` |
| **Issue Date** | 26 November 2026 |
| **Classification** | Public / Academic Final Project |
| **Penyusun (Author)** | Isna Habibah Ramadhani |
| **Institusi** | Program Studi Teknik Informatika, Universitas Muhammadiyah Yogyakarta |

---

### Copyright Notice
© 2026 Tahfidzku — Isna Habibah Ramadhani. All Rights Reserved.  
Informasi yang terkandung dalam dokumen ini disusun untuk pemenuhan Proyek Akhir Praktikum Pengembangan Aplikasi Mobile (PAM) 2026. Seluruh hak cipta dilindungi undang-undang. Tidak ada bagian dari dokumen ini yang boleh direproduksi, disimpan dalam sistem pengambilan data, atau ditransmisikan dalam bentuk apa pun tanpa izin tertulis dari penyusun.

---

### Riwayat Revisi (Revision History)

| Tanggal | Versi | Deskripsi Perubahan | Penulis |
| :--- | :---: | :--- | :--- |
| 21/11/2026 | 0.1 | Draft awal spesifikasi kebutuhan dan ruang lingkup sistem. | Isna Habibah R. |
| 23/11/2026 | 0.2 | Penyelarasan skema registrasi mandiri akun wali santri via kode undangan dan mekanisme otentikasi JWT. | Isna Habibah R. |
| 24/11/2026 | 1.0 | Finalisasi arsitektur 12 entitas relasional MySQL, spesifikasi REST API, implementasi 100% Jetpack Compose Material 3, dan rubrik PAM 2026. | Isna Habibah R. |
| 26/11/2026 | 1.1 | Penyempurnaan penuh (Full-Fledged SRS): integrasi 6 modul CRUDS lengkap, matriks RBAC 4 peran (Admin, Ustadz, Santri, Wali), antarmuka eksternal, kebutuhan non-fungsional, dan model analisis. | Isna Habibah R. |

---

### Tanda Tangan Persetujuan (Sign Off)

| Prepared By | Acknowledged By |
| :--- | :--- |
| **Isna Habibah Ramadhani** | **Tim Dosen Pengampu & Asisten** |
| Lead Developer & System Analyst | Dosen Pembimbing PAM 2026 |
| Tahfidzku Project Team | Prodi Teknik Informatika UMY |
| Tanggal: 26 November 2026 | Tanggal: 26 November 2026 |

---

## Daftar Isi
- [1. Introduction](#1-introduction)
  - [1.1 Purpose](#11-purpose)
  - [1.2 Document Conventions](#12-document-conventions)
  - [1.3 Intended Audience and Reading Suggestions](#13-intended-audience-and-reading-suggestions)
  - [1.4 Project Scope](#14-project-scope)
  - [1.5 References](#15-references)
  - [1.6 Acronyms and Abbreviations](#16-acronyms-and-abbreviations)
- [2. Overall Description](#2-overall-description)
  - [2.1 Product Perspective](#21-product-perspective)
  - [2.2 Product Features](#22-product-features)
  - [2.3 User Classes and Characteristics](#23-user-classes-and-characteristics)
  - [2.4 Operating Environment](#24-operating-environment)
  - [2.5 Design and Implementation Constraints](#25-design-and-implementation-constraints)
  - [2.6 User Documentation](#26-user-documentation)
  - [2.7 Assumptions and Dependencies](#27-assumptions-and-dependencies)
- [3. System Features](#3-system-features)
  - [3.1 Fitur 1: Autentikasi Pengguna dan Manajemen Sesi](#31-fitur-1-autentikasi-pengguna-dan-manajemen-sesi)
  - [3.2 Fitur 2: Manajemen Master Data Santri & Impor CSV (CRUDS #1)](#32-fitur-2-manajemen-master-data-santri--impor-csv-cruds-1)
  - [3.3 Fitur 3: Manajemen Master Data Ustadz Pembina (CRUDS #2)](#33-fitur-3-manajemen-master-data-ustadz-pembina-cruds-2)
  - [3.4 Fitur 4: Manajemen Kelompok Halaqah (CRUDS #3)](#34-fitur-4-manajemen-kelompok-halaqah-cruds-3)
  - [3.5 Fitur 5: Pencatatan Setoran Hafalan Al-Qur'an (Wizard 4 Langkah) (CRUDS #4)](#35-fitur-5-pencatatan-setoran-hafalan-al-quran-wizard-4-langkah-cruds-4)
  - [3.6 Fitur 6: Manajemen Target Hafalan Santri & Halaqah (CRUDS #5)](#36-fitur-6-manajemen-target-hafalan-santri--halaqah-cruds-5)
  - [3.7 Fitur 7: Presensi Kehadiran Santri Halaqah (CRUDS #6)](#37-fitur-7-presensi-kehadiran-santri-halaqah-cruds-6)
  - [3.8 Fitur 8: Visualisasi Peta Hafalan 30 Juz & Monitoring Capaian](#38-fitur-8-visualisasi-peta-hafalan-30-juz--monitoring-capaian)
  - [3.9 Fitur 9: Registrasi Mandiri Wali Santri & Taut Anak via Kode Undangan](#39-fitur-9-registrasi-mandiri-wali-santri--taut-anak-via-kode-undangan)
  - [3.10 Fitur 10: Pelaporan, Ekspor PDF Rapor & Manajemen Berkas Lokal](#310-fitur-10-pelaporan-ekspor-pdf-rapor--manajemen-berkas-lokal)
- [4. External Interface Requirements](#4-external-interface-requirements)
  - [4.1 User Interfaces](#41-user-interfaces)
  - [4.2 Hardware Interfaces](#42-hardware-interfaces)
  - [4.3 Software Interfaces](#43-software-interfaces)
  - [4.4 Communications Interfaces](#44-communications-interfaces)
- [5. Other Nonfunctional Requirements](#5-other-nonfunctional-requirements)
  - [5.1 Performance Requirements](#51-performance-requirements)
  - [5.2 Safety Requirements](#52-safety-requirements)
  - [5.3 Security Requirements](#53-security-requirements)
  - [5.4 Software Quality Attributes](#54-software-quality-attributes)
- [6. Other Requirements](#6-other-requirements)
  - [6.1 Database Requirements](#61-database-requirements)
  - [6.2 Aturan Bisnis & Logika Domain Kepesantrenan](#62-aturan-bisnis--logika-domain-kepesantrenan)
- [Appendix A: Glossary](#appendix-a-glossary)
- [Appendix B: Analysis Models](#appendix-b-analysis-models)
- [Appendix C: Issues List](#appendix-c-issues-list)

---

## 1. Introduction

### 1.1 Purpose
Dokumen *Software Requirements Specification* (SRS) ini merumuskan secara menyeluruh spesifikasi kebutuhan fungsional dan non-fungsional dari aplikasi **Tahfidzku** Versi 1.1. Tahfidzku adalah aplikasi mobile Android berbasis klien-server yang dibangun khusus untuk pondok pesantren tahfidz guna mengelola, mencatat, dan memantau progres hafalan Al-Qur'an santri secara transparan dan digital. 

Dokumen ini ditujukan sebagai acuan definitif bagi tim pengembang perangkat lunak, arsitek sistem, database administrator, penjamin mutu (*quality assurance*), serta tim evaluator akademik dalam memvalidasi kepatuhan implementasi sistem terhadap rubrik penilaian Proyek Akhir Praktikum Pengembangan Aplikasi Mobile (PAM) 2026.

Sesuai ketentuan pengumpulan tugas akhir PAM 2026, sistem ini didistribusikan ke dalam **dua repositori Git publik terpisah** pada GitHub:
1. **Mobile Repository:** `0054_Tahfidzku` (Visibilitas: **PUBLIC**)
2. **API Repository:** `0054_API_Tahfidzku` (Visibilitas: **PUBLIC**)

### 1.2 Document Conventions
1. **Identifikasi Kebutuhan:**
   - `REQ-F-xx`: Kebutuhan Fungsional (*Functional Requirement*), di mana `xx` merepresentasikan nomor urut kebutuhan dua digit (misal: `REQ-F-01`).
   - `REQ-NF-xx`: Kebutuhan Non-Fungsional (*Non-Functional Requirement*), di mana `xx` merepresentasikan nomor urut kebutuhan dua digit (misal: `REQ-NF-01`).
2. **Tingkat Kepentingan Kebutuhan (Prioritas):**
   - **Tinggi (High / Mandatory):** Fitur esensial yang wajib tersedia untuk kelayakan operasional sistem dan kelulusan rubrik PAM 2026.
   - **Sedang (Medium / Desirable):** Fitur pendukung tata kelola yang memperkaya pengalaman operasional pengguna.
   - **Rendah (Low / Optional):** Fitur pemanis antarmuka atau fungsi tambahan yang dapat dikembangkan lebih lanjut.
3. **Konvensi Bahasa:**
   - Kata **"harus"** menandakan ketentuan wajib (*mandatory requirement*).
   - Kata **"dapat"** menandakan ketentuan opsional/fleksibel (*optional requirement*).
   - Istilah teknis (seperti *access token*, *refresh token*, *payload*, *endpoint*, *composable*, *state*) dipertahankan sesuai konvensi industri rekayasa perangkat lunak.

### 1.3 Intended Audience and Reading Suggestions
1. **Dosen Pembimbing dan Tim Asisten Penguji:**
   - Disarankan membaca Bagian 1, 2, dan 3 untuk mengevaluasi pemenuhan rubrik kompetensi PAM 2026 (UI 100% Jetpack Compose, arsitektur MVVM, REST API kustom, database server MySQL, RBAC, dan fitur CRUDS).
2. **Pengembang Android (Frontend Developer):**
   - Disarankan membaca Bagian 2.5, Bagian 3, Bagian 4.1, 4.3, dan 4.4 untuk memahami struktur navigasi Compose, konsumsi API Retrofit, StateFlow ViewModel, dan integrasi berkas lokal.
3. **Pengembang Backend & Database Administrator:**
   - Disarankan membaca Bagian 3, Bagian 4.4, Bagian 5.3, Bagian 6, serta Appendix B untuk memastikan keselarasan skema database MySQL 13 entitas, endpoint REST API Express.js, dan mekanisme autentikasi JWT.
4. **Penguji Perangkat Lunak (Software Tester / QA):**
   - Disarankan membaca Bagian 3 (sekuens stimulus-respons) dan Bagian 5 untuk merancang skenario pengujian fungsional (*test cases*) dan pengujian beban/keamanan.

### 1.4 Project Scope
Aplikasi **Tahfidzku** mencakup ruang lingkup fungsional dan operasional berikut:
1. **Ruang Lingkup Termasuk (In-Scope):**
   - **Sistem Autentikasi Multi-Peran (RBAC):** Mendukung 4 peran pengguna: Administrator Pesantren, Ustadz Pembimbing Halaqah, Santri, dan Wali Santri dengan otentikasi ganda JWT (*Access Token* 15 menit & *Refresh Token* 7 hari).
   - **Tata Kelola Master Data Pesantren:** 6 modul CRUDS lengkap: (1) Santri (dengan impor berkas CSV massal), (2) Ustadz Pembina, (3) Halaqah Belajar, (4) Setoran Hafalan, (5) Target Capaian, dan (6) Presensi Kehadiran.
   - **Pencatatan Setoran Hafalan Terstandarisasi:** Formulir multi-langkah (*wizard 4 langkah*) untuk setoran Ziyadah (hafalan baru) dan Muraja'ah (pengulangan), validasi 114 Surah dan rentang ayat, evaluasi aspek tajwid/kelancaran/makhraj, serta kalkulasi otomatis skor dan predikat mutu (*Mumtaz, Jayyid Jiddan, Jayyid, Maqbul, Rosib*).
   - **Presensi Kehadiran Terintegrasi:** Pencatatan absensi batch/tunggal santri pada tiap sesi halaqah (Hadir, Sakit, Izin, Alpa).
   - **Pemantauan Capaian & Peta Hafalan 30 Juz:** Visualisasi grid peta 30 Juz Al-Qur'an secara interaktif yang memetakan status juz tuntas/berjalan/belum dimulai, evaluasi target periodik santri, dan papan peringkat halaqah.
   - **Konektivitas Wali Santri:** Registrasi mandiri wali menggunakan kode undangan unik (OTP relasional) untuk menautkan satu atau banyak anak santri secara aman.
   - **Manajemen Berkas Lokal & Rapor PDF:** Pembuatan dokumen resmi Rapor Tahfidz berformat PDF secara native di Android (`PdfDocument`), ekspor data setoran ke format CSV, penyimpanan di memori internal privat perangkat, serta integrasi *Android Share Sheet* (WhatsApp, Email, Drive).
2. **Ruang Lingkup di Luar Sistem Versi 1.1 (Out-of-Scope):**
   - Gerbang pembayaran elektronik (*Payment Gateway*) SPP atau iuran pesantren.
   - Pengiriman *Push Notification* berbasis cloud (FCM / Google Play Services).
   - Pendaftaran publik tanpa verifikasi kode undangan santri bagi wali.
   - Perekaman audio setoran secara langsung (*voice streaming*) ke cloud storage.
   - Pengelolaan multi-pesantren (*multi-tenant architecture*) dalam satu database bersama.

### 1.5 References
1. *Pedoman Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026*, Program Studi Teknik Informatika, Fakultas Teknik, Universitas Muhammadiyah Yogyakarta, 2026.
2. IEEE Std 830-1998, *IEEE Recommended Practice for Software Requirements Specifications*, IEEE Computer Society, 1998.
3. Google Developers, *Jetpack Compose Architecture and State in Compose Documentation*, developer.android.com/jetpack/compose, 2026.
4. Google Developers, *Navigation Compose and ViewModels with StateFlow*, developer.android.com/guide/navigation, 2026.
5. Express.js Foundation, *Express.js 4.x API Reference and Middleware Architecture*, expressjs.com, 2026.
6. Sequelize Team, *Sequelize v6 ORM Documentation for MySQL*, sequelize.org, 2026.
7. IETF RFC 7519, *JSON Web Token (JWT)*, datatracker.ietf.org/doc/html/rfc7519, 2015.

### 1.6 Acronyms and Abbreviations

| Istilah / Singkatan | Kepanjangan / Definisi |
| :--- | :--- |
| **SRS** | *Software Requirements Specification* |
| **PAM** | Pengembangan Aplikasi Mobile |
| **REST** | *Representational State Transfer* |
| **API** | *Application Programming Interface* |
| **JWT** | *JSON Web Token* |
| **RBAC** | *Role-Based Access Control* |
| **MVVM** | *Model-View-ViewModel* |
| **CRUDS** | *Create, Read, Update, Delete, Search* |
| **DTO** | *Data Transfer Object* |
| **ORM** | *Object-Relational Mapping* (Sequelize) |
| **DBMS** | *Database Management System* (MySQL 8.0) |
| **ACID** | *Atomicity, Consistency, Isolation, Durability* |
| **OTP** | *One-Time Password / One-Time Token* |
| **PDF** | *Portable Document Format* |
| **CSV** | *Comma-Separated Values* |
| **NIS / NISN** | Nomor Induk Santri / Nomor Induk Siswa Nasional |
| **NIP** | Nomor Induk Pegawai / Ustadz |

---

## 2. Overall Description

### 2.1 Product Perspective
Tahfidzku adalah sistem perangkat lunak mandiri (*standalone client-server*) yang mengadopsi arsitektur tiga tingkat (*Three-Tier Architecture*):

```
+-------------------------------------------------------------+
|                LAPIS KLIEN (PRESENTATION TIER)              |
|        Aplikasi Mobile Android (Kotlin 2.0 + 100% Compose)  |
|         - UI Material Design 3 Islami                       |
|         - Arsitektur MVVM murni (ViewModel + StateFlow)     |
|         - Retrofit Client + OkHttp Authenticator            |
|         - Jetpack Preferences DataStore (Token Management)  |
|         - Native PdfDocument & Android Share Sheet          |
+------------------------------+------------------------------+
                               |
                               | Protokol HTTP/HTTPS
                               | Format Data: JSON (RFC 8259)
                               | Autentikasi: Bearer JWT
                               v
+-------------------------------------------------------------+
|              LAPIS LOGIKA BISNIS (APPLICATION TIER)          |
|              REST API Server (Node.js + Express.js)         |
|         - Router Modular & Controller Terstandarisasi       |
|         - Middleware: Auth JWT & RBAC Guard                 |
|         - Proteksi Brute Force (Lockout 5x Gagal)           |
|         - Kalkulator Skor Hafalan & Validator Ayat Al-Quran |
|         - Parser & Validator Impor CSV                      |
+------------------------------+------------------------------+
                               |
                               | Protokol MySQL Native
                               | Dialek SQL / Sequelize ORM 6.x
                               | Pool Koneksi Transaksional ACID
                               v
+-------------------------------------------------------------+
|                LAPIS BASIS DATA (DATA TIER)                 |
|               MySQL Server 8.0 / MariaDB                    |
|         - 13 Entitas Relasional Ternormalisasi (3NF)        |
|         - Storage Engine: InnoDB (Mendukung FK & Index)     |
|         - Charset & Collation: utf8mb4 / utf8mb4_unicode_ci |
|         - Data Master Referensi 114 Surah Al-Qur'an         |
+-------------------------------------------------------------+
```

Aplikasi mobile Android bertindak sebagai klien *stateless*. Data utama tidak disimpan pada basis data lokal di perangkat smartphone (sesuai larangan penggunaan Room pada rubrik penilaian PAM 2026), melainkan disinkronisasikan langsung ke server MySQL melalui antarmuka REST API. Penyimpanan lokal di smartphone difokuskan untuk:
1. Penyimpanan token sesi (*Access Token* & *Refresh Token*) terenkripsi pada Jetpack Preferences DataStore.
2. Penyimpanan berkas unduhan laporan Rapor Tahfidz (PDF) dan berkas ekspor data (CSV) pada direktori privat aplikasi (`getExternalFilesDir`).

Sistem ini didistribusikan dalam arsitektur **multi-repositori terpisah (*Decoupled Multi-Repository Architecture*)** pada GitHub:
- **Repositori Klien Mobile (`0054_Tahfidzku` - Public):** Memuat seluruh kode antarmuka Jetpack Compose, arsitektur MVVM, DTO, navigasi aplikasi, Retrofit client, unit test Android, dan berkas dokumentasi SRS/rapor.
- **Repositori Backend API (`0054_API_Tahfidzku` - Public):** Memuat seluruh kode server REST API Node.js Express.js, skema relasional 13 entitas Sequelize, skrip seeder 114 surah dan akun demo, middleware JWT/RBAC, serta unit test backend.

### 2.2 Product Features
Sistem menyediakan kelompok fitur fungsional utama sebagai berikut:

```mermaid
mindmap
  root((Tahfidzku))
    Autentikasi & Akun
      Login JWT & Refresh Token
      Proteksi Lockout 5x Gagal
      Registrasi Mandiri Wali
      Ganti Kata Sandi & Profil
    Master Data Pesantren
      CRUDS Santri & Impor CSV
      CRUDS Ustadz & Penugasan
      CRUDS Halaqah & Jadwal
      Kode Undangan Relasi Wali
    Setoran & Penilaian
      Wizard 4 Langkah
      Validasi 114 Surah & Ayat
      Skor Otomatis 3 Aspek
      Predikat & Catatan Tajwid
      Riwayat & Koreksi Setoran
    Presensi & Monitoring
      Presensi Batch Halaqah
      DatePicker Sesi
      Peta 30 Juz Interaktif
      Peringkat Capaian Halaqah
      Target Hafalan Periodik
    Laporan & Berkas Lokal
      Cetak Rapor Tahfidz PDF
      Ekspor Data Hafalan CSV
      Manajemen File Lokal
      Android Share Sheet
```

### 2.3 User Classes and Characteristics

| Kelas Pengguna | Karakteristik & Hak Akses | Frekuensi Pemakaian | Hak Istimewa (*Privilege*) |
| :--- | :--- | :--- | :--- |
| **Admin Pesantren** | Pengelola sistem akademik dan tata usaha pondok pesantren. Memiliki keahlian teknis menengah. | Sangat Sering (Harian) | **Akses Penuh:** Mengelola master data Santri, Ustadz, Halaqah, generate kode undangan wali, memantau seluruh setoran, mengelola target global, serta mencetak laporan pesantren. |
| **Ustadz Pembina** | Guru tahfidz penyimak setoran di halaqah. Terbiasa menggunakan smartphone untuk pencatatan cepat. | Sangat Sering (Tiap Sesi Halaqah) | **Akses Operasional:** Mencatat setoran santri binaan via wizard 4 langkah, memberikan evaluasi tajwid/makhraj, menginput presensi sesi halaqah, serta mengevaluasi target hafalan santri. |
| **Santri** | Murid pondok pesantren penghafal Al-Qur'an. Memiliki literasi aplikasi mobile dasar. | Sering (Harian/Mingguan) | **Akses Mandiri:** Memantau kemajuan pribadi, visualisasi peta interaktif 30 juz, memeriksa riwayat nilai setoran, melihat target hafalan, serta mengunduh rapor tahfidz mandiri. |
| **Wali Santri** | Orang tua atau wali dari santri. Mengutamakan kemudahan navigasi dan transparansi data anak. | Berkala (Mingguan/Bulanan) | **Akses Pemantauan:** Registrasi mandiri via kode undangan, menautkan satu atau banyak anak (*multi-anak*), memantau riwayat hafalan dan presensi anak, serta mengunduh dan membagikan rapor PDF. |

### 2.4 Operating Environment
1. **Perangkat Klien (Smartphone Android):**
   - **Arsitektur Perangkat:** ARMv7, ARM64-v8a, x86, x86_64.
   - **Sistem Operasi Minimal:** Android 8.0 Oreo (API Level 26).
   - **Sistem Operasi Target & Uji:** Android 14 / 15 / 16 (API Level 34–36).
   - **Memori RAM:** Minimum 2 GB (Disarankan 3 GB atau lebih tinggi).
   - **Ruang Penyimpanan Bebas:** Minimum 100 MB untuk instalasi aplikasi dan berkas cache laporan PDF/CSV.
   - **Resolusi Layar:** Minimum 720 x 1280 piksel (orientasi potret).
2. **Server Aplikasi (Backend Server):**
   - **Runtime:** Node.js versi 18.x LTS, 20.x LTS, atau 22.x LTS.
   - **Web Framework:** Express.js 4.21.2.
   - **Sistem Operasi Host:** Windows 10/11, Ubuntu Server 20.04/22.04 LTS, atau macOS.
   - **Konektivitas Jaringan:** Terhubung ke port `3000` (atau port kustom melalui `.env`).
3. **Server Basis Data (DBMS):**
   - **Mesin Basis Data:** MySQL Community Server 8.0.x atau MariaDB 10.4+.
   - **Konektivitas:** Port TCP `3306`.
   - **Penyimpanan:** Engine InnoDB dengan dukungan transaksi penuh (ACID).

### 2.5 Design and Implementation Constraints
1. **Kepatuhan Rubrik PAM 2026:**
   - **Framework UI:** Wajib 100% menggunakan **Jetpack Compose** dengan pustaka Material 3 (`androidx.compose.material3`). Penggunaan file XML layout dan Fragment dilarang keras.
   - **Pola Arsitektur:** Wajib menerapkan arsitektur **MVVM** (*Model-View-ViewModel*) murni yang dipadukan dengan reactive state management menggunakan `StateFlow` dan Repository Pattern.
   - **Penyimpanan Basis Data:** Wajib menggunakan server basis data relasional mandiri (**MySQL Server**). Pustaka database lokal SQLite/Room dilarang keras.
   - **Layanan Backend:** Wajib menyediakan server **REST API kustom** (Node.js Express) dan dilarang bergantung pada platform Backend-as-a-Service (BaaS) seperti Firebase Firestore atau Supabase.
2. **Keamanan & Penyimpanan Sesi:**
   - Token otentikasi wajib menggunakan standar JWT (*JSON Web Token*) dengan arsitektur token ganda (*Access Token* berumur pendek 15 menit dan *Refresh Token* 7 hari).
   - Penyimpanan token di sisi Android wajib menggunakan pustaka modern **Jetpack Preferences DataStore** (tidak menggunakan SharedPreferences legacy).
   - Kata sandi pengguna wajib dienkripsi searah menggunakan algoritma **bcrypt** dengan faktor biaya komputasi minimal 10 *salt rounds*.
3. **Penyimpanan Berkas Laporan:**
   - Berkas Rapor PDF wajib dihasilkan secara native menggunakan pustaka Android SDK `android.graphics.pdf.PdfDocument`.
   - Berkas PDF dan CSV wajib disimpan dalam direktori aman aplikasi (*app-specific internal/external storage*) dan diekspos ke aplikasi eksternal melalui `androidx.core.content.FileProvider`.
4. **Ketentuan Repositori GitHub & Pengumpulan Rubrik PAM 2026:**
   - Seluruh kode sumber wajib dipisahkan ke dalam **dua repositori Git terpisah** di GitHub:
     - Repositori Mobile: `0054_Tahfidzku`.
     - Repositori Backend API: `0054_API_Tahfidzku`.
   - Kedua repositori wajib diatur dengan visibilitas **PUBLIC** di GitHub (repositori *Private* tidak dinilai oleh dosen/asisten).

### 2.6 User Documentation
Sistem dilengkapi dengan paket dokumentasi pengguna dan teknis yang komprehensif:
1. `README.md`: Panduan ringkas inisialisasi proyek, pemetaan rubrik PAM 2026, rekap 32 commit git, dan prosedur instalasi.
2. `PANDUAN_PENGGUNA.md`: Buku petunjuk operasional terperinci untuk 4 peran pengguna (Admin, Ustadz, Santri, dan Wali Santri) beserta instruksi menjalankan backend dan emulator.
3. `DOKUMENTASI_API.md`: Spesifikasi antarmuka seluruh rute REST API, metode HTTP, format header otorisasi, skema permintaan JSON, dan format respons JSON.
4. `docs/diagrams/`: Dokumen visual teknis yang mencakup Use Case Diagram, Activity Diagram, Entity Relationship Diagram (ERD), dan Database Schema Dictionary.

### 2.7 Assumptions and Dependencies
1. **Asumsi:**
   - Perangkat smartphone klien memiliki koneksi internet aktif atau terhubung pada jaringan lokal (Wi-Fi/LAN) yang sama dengan server REST API.
   - Seluruh data 114 Surah Al-Qur'an (nama surah latin, nama arab, jumlah ayat, dan juz awal) telah terisi secara akurat saat migrasi awal (*database seeding*).
   - Pengguna ustadz memiliki integritas akademis dalam menguji kelancaran, makhraj, dan tajwid santri saat sesi setoran.
2. **Ketergantungan (Dependencies):**
   - Ketergantungan pada pustaka Android: Retrofit 2.11.0, OkHttp 4.12.0, Navigation Compose 2.8.5, Material 3 1.3.1.
   - Ketergantungan pada modul Node.js: `express 4.21.2`, `sequelize 6.37.5`, `mysql2 3.11.0`, `jsonwebtoken 9.0.2`, `bcryptjs 2.4.3`.
   - Keberlangsungan servis daemon MySQL Server 8.0 pada host backend.

---

## 3. System Features

Berikut adalah rincian kebutuhan fungsional sistem yang dikelompokkan ke dalam 10 fitur sistem utama:

### 3.1 Fitur 1: Autentikasi Pengguna dan Manajemen Sesi
- **3.1.1 Deskripsi dan Prioritas:**
  Menyediakan mekanisme login terpusat berbasis username/NIS dan password, penerbitan token otentikasi ganda (JWT Access Token 15 menit dan Refresh Token 7 hari), pergantian kata sandi wajib saat login pertama kali, perlindungan pembekuan akun saat 5 kali berturut-turut salah kata sandi, pembaharuan token otomatis di latar belakang, serta mekanisme logout yang mencabut token di database.  
  *Prioritas: Tinggi (Mandatory).*
- **3.1.2 Stimulus / Response Sequences:**
  1. Pengguna membuka aplikasi -> Sistem menampilkan SplashScreen lalu mengarahkan ke LoginScreen.
  2. Pengguna memasukkan username dan password lalu menekan tombol "Masuk".
  3. Aplikasi mengirimkan permintaan `POST /api/auth/login`.
  4. Server memverifikasi identitas pengguna, status keaktifan akun, dan status pembekuan akun.
  5. Jika kredensial salah: server meningkatkan pencacah `percobaan_gagal`. Jika mencapai 5 kali, akun dibekukan selama 15 menit dan sistem menampilkan pesan galat.
  6. Jika kredensial valid: server mengembalikan payload data pengguna, JWT Access Token, dan Refresh Token.
  7. Aplikasi menyimpan token ke Preferences DataStore.
  8. Jika atribut `wajib_ganti_sandi` bernilai `true`, aplikasi mengarahkan ke layar GantiPasswordScreen. Jika `false`, aplikasi mengarahkan ke Dashboard sesuai peran (Admin/Ustadz/Santri/Wali).
  9. Pengguna menekan tombol "Keluar" -> Aplikasi mengirimkan `POST /api/auth/logout`, menghapus token di database dan DataStore, lalu kembali ke LoginScreen.
- **3.1.3 Functional Requirements:**
  - `REQ-F-01`: Sistem harus memvalidasi kombinasi username dan kata sandi pengguna dengan algoritma bcrypt.
  - `REQ-F-02`: Sistem harus menghasilkan JWT Access Token (berlaku 15 menit) dan Refresh Token (berlaku 7 hari) saat login berhasil.
  - `REQ-F-03`: Sistem harus membekukan akun pengguna selama 15 menit secara otomatis apabila terdeteksi 5 kali kegagalan login berturut-turut.
  - `REQ-F-04`: Sistem harus mewajibkan pengguna baru mengganti kata sandi bawaan pada saat login perdana.
  - `REQ-F-05`: Aplikasi Android harus memperbarui Access Token secara otomatis melalui `TokenAuthenticator` OkHttp saat menerima respon HTTP 401 Unauthorized tanpa mengganggu interaksi pengguna.
  - `REQ-F-06`: Sistem harus menyediakan fitur ganti kata sandi mandiri yang memverifikasi kata sandi lama terlebih dahulu.
  - `REQ-F-07`: Sistem harus mencabut Refresh Token di basis data dan membersihkan sesi lokal pada DataStore saat pengguna melakukan logout.

### 3.2 Fitur 2: Manajemen Master Data Santri & Impor CSV (CRUDS #1)
- **3.2.1 Deskripsi dan Prioritas:**
  Menyediakan tata kelola data santri secara penuh oleh Administrator (Tambah, Lihat Detail, Perbarui, Hapus, Cari, Filter per Halaqah) serta fitur impor massal data santri berbasis berkas CSV. Setiap penambahan santri secara otomatis membuat akun login dengan role `SANTRI` dan NIS sebagai username default.  
  *Prioritas: Tinggi (Mandatory).*
- **3.2.2 Stimulus / Response Sequences:**
  1. Admin membuka menu "Data Santri" -> Sistem menampilkan daftar seluruh santri dengan fitur pencarian real-time dan penyaringan halaqah.
  2. Admin menekan tombol "Tambah Santri", mengisi formulir (NIS, Nama Lengkap, Tanggal Lahir, Angkatan, Halaqah, Nama & Kontak Wali), lalu menekan "Simpan".
  3. Aplikasi memvalidasi keunikan NIS lalu mengirim permintaan `POST /api/santri`.
  4. Server membuat record pada tabel `santri` dan record akun pada tabel `pengguna`, lalu mengembalikan status berhasil.
  5. Admin memilih berkas CSV dari penyimpanan perangkat untuk fitur impor massal -> Aplikasi mengirim berkas ke `POST /api/santri/impor-csv`.
  6. Server memproses baris-baris data CSV, memvalidasi integritas data, memasukkan entitas baru, dan melaporkan ringkasan jumlah baris yang berhasil diimpor.
  7. Admin dapat mengedit data santri (`PUT /api/santri/:id`) atau menghapus santri (`DELETE /api/santri/:id`) dengan konfirmasi dialog modal.
- **3.2.3 Functional Requirements:**
  - `REQ-F-08`: Sistem harus memungkinkan Admin membuat data santri baru dan secara otomatis menginisialisasi akun pengguna ber-role `SANTRI`.
  - `REQ-F-09`: Sistem harus menyediakan fasilitas pencarian santri berdasarkan nama lengkap atau NIS secara instan (*live search*).
  - `REQ-F-10`: Sistem harus menyediakan filter penyaringan data santri berdasarkan kelompok halaqah atau tahun angkatan.
  - `REQ-F-11`: Sistem harus memungkinkan Admin memperbarui informasi biodata, nomor kontak, dan penempatan halaqah santri.
  - `REQ-F-12`: Sistem harus memungkinkan Admin menghapus data santri beserta data akun terkait secara kaskade yang aman.
  - `REQ-F-13`: Sistem harus mendukung impor massal data santri dari berkas format CSV dengan validasi format kolom (NIS, Nama, Tanggal Lahir, Angkatan).

### 3.3 Fitur 3: Manajemen Master Data Ustadz Pembina (CRUDS #2)
- **3.3.1 Deskripsi dan Prioritas:**
  Menyediakan modul pengelolaan data para ustadz pembina halaqah oleh Administrator, mencakup pembuatan profil, pembuatan akun login otomatis ber-role `USTADZ`, pembaruan informasi kontak, penghapusan ustadz, dan pemetaan ke kelompok halaqah.  
  *Prioritas: Sedang (Desirable).*
- **3.3.2 Stimulus / Response Sequences:**
  1. Admin membuka menu "Data Ustadz" -> Sistem menampilkan daftar ustadz terdaftar beserta jumlah halaqah binaannya.
  2. Admin menekan tombol "Tambah Ustadz", mengisi NIP/Username, Nama Lengkap, Gelar, dan Kontak WhatsApp.
  3. Aplikasi mengirimkan `POST /api/ustadz`.
  4. Server membuat data ustadz dan akun `pengguna` terkait dengan role `USTADZ`.
  5. Admin dapat memperbarui nomor kontak atau informasi ustadz via `PUT /api/ustadz/:id`.
  6. Admin dapat menghapus data ustadz via `DELETE /api/ustadz/:id`.
- **3.3.3 Functional Requirements:**
  - `REQ-F-14`: Sistem harus memungkinkan Admin menambah data ustadz baru serta membuatkan akun login sistem secara otomatis.
  - `REQ-F-15`: Sistem harus menampilkan daftar seluruh ustadz pembina lengkap dengan informasi kontak dan riwayat kelompok halaqah.
  - `REQ-F-16`: Sistem harus menyediakan pencarian ustadz berdasarkan nama lengkap atau NIP.
  - `REQ-F-17`: Sistem harus memungkinkan Admin mengubah data profil dan nomor kontak ustadz.
  - `REQ-F-18`: Sistem harus memungkinkan Admin menghapus data ustadz dengan pengalihan (*set null*) pada halaqah binaannya agar tidak merusak relasi kelompok belajar.

### 3.4 Fitur 4: Manajemen Kelompok Halaqah (CRUDS #3)
- **3.4.1 Deskripsi dan Prioritas:**
  Menyediakan tata kelola kelompok belajar tahfidz (Halaqah) oleh Administrator, meliputi penetapan nama halaqah, penunjukan ustadz pembimbing, penjadwalan sesi (Subuh, Ashar, atau Maghrib), penetapan target juz kelompok, serta pemantauan daftar santri di dalam halaqah tersebut.  
  *Prioritas: Sedang (Desirable).*
- **3.4.2 Stimulus / Response Sequences:**
  1. Admin membuka menu "Kelola Halaqah" -> Sistem menampilkan daftar seluruh halaqah beserta nama ustadz pembina dan jumlah santri.
  2. Admin membuat halaqah baru dengan menginput nama, memilih ustadz pembina, jadwal sesi, target juz kelompok, dan tenggat waktu target.
  3. Aplikasi mengirim `POST /api/halaqah`.
  4. Admin membuka detail halaqah untuk melihat seluruh anggota santri dan riwayat hafalan terkini kelompok.
  5. Admin dapat memperbarui jadwal atau ustadz pembina melalui `PUT /api/halaqah/:id`.
  6. Admin dapat menghapus halaqah melalui `DELETE /api/halaqah/:id`.
- **3.4.3 Functional Requirements:**
  - `REQ-F-19`: Sistem harus memungkinkan Admin membuat kelompok halaqah baru dengan atribut nama, ustadz pembina, tahun ajaran, dan waktu sesi halaqah.
  - `REQ-F-20`: Sistem harus menyajikan daftar halaqah beserta rekapitulasi jumlah santri yang tergabung di dalamnya.
  - `REQ-F-21`: Sistem harus menyediakan fitur pencarian halaqah berdasarkan nama kelompok atau nama ustadz pembina.
  - `REQ-F-22`: Sistem harus memungkinkan pengubahan informasi halaqah, target juz halaqah, dan pergantian ustadz pembina.
  - `REQ-F-23`: Sistem harus mendukung penghapusan halaqah dengan pelepasan relasi santri (*set null*) tanpa menghapus entitas santri itu sendiri.

### 3.5 Fitur 5: Pencatatan Setoran Hafalan Al-Qur'an (Wizard 4 Langkah) (CRUDS #4)
- **3.5.1 Deskripsi dan Prioritas:**
  Menyediakan formulir terpandu multi-langkah (*4-Step Wizard*) bagi Ustadz untuk mencatat setoran hafalan santri (Ziyadah/hafalan baru, Sabqi/hafalan kemarin, Manzil/muroja'ah juz lama), memvalidasi nomor surah dan rentang ayat secara ketat berdasarkan dataset referensi 114 Surah, menginput skor tiga aspek (Kelancaran, Tajwid, Makhraj), mengkalkulasi skor rata-rata secara otomatis, dan menentukan predikat kelulusan (*Mumtaz, Jayyid Jiddan, Jayyid, Maqbul, Rosib*).  
  *Prioritas: Tinggi (Mandatory).*
- **3.5.2 Stimulus / Response Sequences:**
  1. Ustadz membuka menu "Input Setoran" di beranda halaqah.
  2. **Langkah 1 (Pilih Santri):** Ustadz memilih santri dari daftar santri halaqah binaannya.
  3. **Langkah 2 (Pilih Surah & Jenis):** Ustadz memilih jenis setoran (Ziyadah/Sabqi/Manzil) dan memilih Surah dari daftar 114 Surah Al-Qur'an (mengambil data dari `/api/surah`).
  4. **Langkah 3 (Rentang Ayat):** Ustadz memasukkan Ayat Awal dan Ayat Akhir. Sistem secara reaktif memvalidasi agar ayat awal >= 1 dan ayat akhir <= total ayat surah tersebut serta ayat akhir >= ayat awal.
  5. **Langkah 4 (Penilaian Mutu):** Ustadz menginput nilai (0–100) untuk Kelancaran, Tajwid, dan Makhraj serta catatan tajwid/kesalahan. Sistem secara otomatis menghitung nilai rata-rata dan menetapkan predikat kelulusan (status LULUS jika nilai >= 60, status ULANG jika nilai < 60).
  6. Ustadz meninjau ringkasan lalu menekan "Simpan Setoran".
  7. Aplikasi mengirimkan `POST /api/setoran`. Server menyimpan data setoran ke MySQL.
  8. Ustadz dan Admin dapat melihat riwayat, mengedit catatan (`PUT /api/setoran/:id`), atau menghapus setoran yang keliru (`DELETE /api/setoran/:id` - *soft delete*).
- **3.5.3 Functional Requirements:**
  - `REQ-F-24`: Sistem harus menyediakan antarmuka formulir bertahap 4 langkah (*Wizard Component*) untuk memudahkan ustadz saat menyimak setoran santri.
  - `REQ-F-25`: Sistem harus mengintegrasikan data referensi 114 Surah Al-Qur'an lengkap dengan batas maksimal ayat masing-masing surah.
  - `REQ-F-26`: Sistem harus memvalidasi input rentang ayat agar tidak melebihi batas ayat surah yang dipilih dan memastikan ayat akhir tidak lebih kecil dari ayat awal.
  - `REQ-F-27`: Sistem harus mengkalkulasi skor akhir secara otomatis dari nilai kelancaran, nilai tajwid, dan nilai makhraj.
  - `REQ-F-28`: Sistem harus menetapkan predikat mutu (*Mumtaz, Jayyid Jiddan, Jayyid, Maqbul, Rosib*) dan status kelulusan (LULUS / ULANG) berdasarkan formula standar tahfidz.
  - `REQ-F-29`: Sistem harus menyediakan fitur pencarian dan penyaringan riwayat setoran berdasarkan santri, rentang tanggal, jenis setoran, dan status kelulusan.
  - `REQ-F-30`: Sistem harus memungkinkan Ustadz atau Admin merevisi catatan setoran atau melakukan pembatalan (*soft delete*) riwayat setoran.

### 3.6 Fitur 6: Manajemen Target Hafalan Santri & Halaqah (CRUDS #5)
- **3.6.1 Deskripsi dan Prioritas:**
  Menyediakan modul pengelolaan target capaian hafalan santri (per individu) atau kelompok halaqah, menetapkan tenggat waktu (*deadline*), menghitung persentase capaian target berdasarkan akumulasi ayat/halaman setoran yang lulus, dan menampilkan indikator status (Tercapai / Dalam Proses / Melewati Tenggat).  
  *Prioritas: Sedang (Desirable).*
- **3.6.2 Stimulus / Response Sequences:**
  1. Ustadz atau Admin membuka menu "Target Hafalan", memilih santri, menginput nama target (misal: "Target Juz 30"), jumlah target halaman/ayat, tanggal mulai, dan tanggal target selesai.
  2. Aplikasi mengirimkan `POST /api/target`.
  3. Server menyimpan data target ke tabel `target`.
  4. Santri dan Wali dapat melihat progress bar persentase target pada layar beranda masing-masing.
  5. Pengguna dengan hak akses dapat memperbarui batas target (`PUT /api/target/:id`) atau menghapus target (`DELETE /api/target/:id`).
- **3.6.3 Functional Requirements:**
  - `REQ-F-31`: Sistem harus memungkinkan Ustadz dan Admin menetapkan target hafalan baru untuk santri secara individual maupun per halaqah.
  - `REQ-F-32`: Sistem harus menghitung akumulasi capaian dan persentase penyelesaian target secara otomatis berdasarkan riwayat setoran yang berstatus LULUS.
  - `REQ-F-33`: Sistem harus menampilkan indikator status target (*Belum Mulai, Berjalan, Tercapai, Terlambat*) berdasarkan tanggal tenggat waktu.
  - `REQ-F-34`: Sistem harus menyediakan filter pencarian target berdasarkan nama santri dan status capaian.
  - `REQ-F-35`: Sistem harus memungkinkan pembaruan kuota target atau penghapusan target hafalan oleh pembuat target.

### 3.7 Fitur 7: Presensi Kehadiran Santri Halaqah (CRUDS #6)
- **3.7.1 Deskripsi dan Prioritas:**
  Menyediakan modul pencatatan absensi kehadiran santri per sesi halaqah oleh Ustadz pembina, mendukung pengisian presensi secara massal (*batch input*) maupun tunggal dengan status Hadir, Izin, Sakit, atau Alpa, serta dilengkapi komponen pemilihan tanggal (*DatePicker*).  
  *Prioritas: Sedang (Desirable).*
- **3.7.2 Stimulus / Response Sequences:**
  1. Ustadz membuka menu "Presensi Halaqah".
  2. Ustadz memilih tanggal sesi melalui komponen dialog DatePicker (default: hari ini).
  3. Sistem memuat daftar seluruh santri di halaqah tersebut dengan status default "Hadir".
  4. Ustadz dapat mengubah status santri tertentu menjadi Sakit, Izin, atau Alpa, serta menambahkan keterangan singkat.
  5. Ustadz menekan tombol "Simpan Presensi Batch" -> Aplikasi mengirimkan `POST /api/kehadiran` dengan payload array kehadiran.
  6. Server menyimpan atau memperbarui data absensi hari tersebut di tabel `kehadiran`.
  7. Santri dan Wali Santri dapat melihat rekapitulasi persentase kehadiran dan riwayat absensi pada profil mereka.
- **3.7.3 Functional Requirements:**
  - `REQ-F-36`: Sistem harus menyediakan formulir presensi santri massal (*batch attendance*) untuk satu sesi halaqah.
  - `REQ-F-37`: Sistem harus mendukung 4 kategori status kehadiran: Hadir, Sakit, Izin, dan Alpa.
  - `REQ-F-38`: Sistem harus menyediakan antarmuka pemilih tanggal (*DatePicker*) untuk mencatat presensi sesi lampau atau hari ini.
  - `REQ-F-39`: Sistem harus menyediakan fasilitas pencarian dan filter riwayat kehadiran per santri atau rentang waktu tertentu.
  - `REQ-F-40`: Sistem harus memungkinkan koreksi status kehadiran perorangan (`PUT /api/kehadiran/:id`) oleh Ustadz pembina.

### 3.8 Fitur 8: Visualisasi Peta Hafalan 30 Juz & Monitoring Capaian
- **3.8.1 Deskripsi dan Prioritas:**
  Menyediakan visualisasi grafis interaktif berupa matriks grid 30 Juz Al-Qur'an yang menampilkan status penguasaan hafalan santri (Tuntas / Berjalan / Belum Dimulai) dengan indikator warna tematik, rincian surah yang telah disetorkan di tiap juz, serta menampilkan papan peringkat kemajuan hafalan di lingkungan halaqah.  
  *Prioritas: Sedang (Desirable).*
- **3.8.2 Stimulus / Response Sequences:**
  1. Santri, Wali, Ustadz, atau Admin membuka tab "Peta Hafalan".
  2. Aplikasi memanggil `GET /api/progress/santri/:id`.
  3. Server mengagregasi seluruh setoran Ziyadah yang LULUS dan menghitung pemetaan ke 30 juz Al-Qur'an.
  4. Aplikasi merender 30 kotak representasi Juz dengan warna diferensiasi (Hijau = Tuntas, Emas = Berjalan, Abu-abu = Belum Dimulai).
  5. Pengguna mengetuk salah satu kotak Juz -> Sistem menampilkan *BottomSheet* atau dialog rincian surah dan ayat yang telah disetorkan pada juz tersebut.
- **3.8.3 Functional Requirements:**
  - `REQ-F-41`: Sistem harus menyediakan visualisasi grid interaktif 30 Juz Al-Qur'an untuk memetakan capaian santri.
  - `REQ-F-42`: Sistem harus mengelompokkan status juz ke dalam tiga kondisi visual: Tuntas (100%), Sedang Ditempuh (>0%), dan Belum Dimulai (0%).
  - `REQ-F-43`: Sistem harus menampilkan rincian surah, nomor ayat, tanggal setoran, dan skor ketika salah satu kotak juz dipilih pengguna.
  - `REQ-F-44`: Sistem harus menyajikan statistik ringkasan total juz tuntas, total halaman, dan rata-rata skor kelulusan santri.

### 3.9 Fitur 9: Registrasi Mandiri Wali Santri & Taut Anak via Kode Undangan
- **3.9.1 Deskripsi dan Prioritas:**
  Menyediakan mekanisme pendaftaran akun mandiri bagi calon wali santri melalui aplikasi dengan verifikasi kode undangan unik (*Invitation Token*) yang diterbitkan oleh Admin pesantren. Fitur ini memungkinkan satu akun wali menautkan lebih dari satu santri (*multi-anak*) secara aman.  
  *Prioritas: Sedang (Desirable).*
- **3.9.2 Stimulus / Response Sequences:**
  1. Admin menerbitkan kode undangan untuk santri tertentu melalui menu "Kode Undangan" (`POST /api/kode-undangan/generate/:santriId`). Server menghasilkan kode unik alfanumerik 6–8 karakter dengan masa berlaku 7 hari.
  2. Calon wali santri membuka aplikasi pada layar login lalu memilih "Daftar Akun Wali".
  3. Calon wali mengisi formulir: Nama Lengkap, Nomor HP/WhatsApp, Username, Password, dan memasukkan Kode Undangan yang diterima dari pesantren.
  4. Aplikasi mengirimkan `POST /api/auth/register-wali`.
  5. Server memvalidasi kode undangan (memastikan status masih AKTIF dan belum kedaluwarsa). Jika valid, server membuat akun wali, membuat relasi di tabel `wali_santri`, dan mengubah status kode undangan menjadi TERPAKAI.
  6. Wali yang sudah memiliki akun dapat menambahkan anak kedua/ketiga di dalam menu profil dengan mengklaim kode undangan baru via `POST /api/kode-undangan/klaim`.
- **3.9.3 Functional Requirements:**
  - `REQ-F-45`: Sistem harus memungkinkan Admin menerbitkan kode undangan relasi wali yang unik dengan masa berlaku tertentu.
  - `REQ-F-46`: Sistem harus menyediakan formulir registrasi mandiri akun Wali Santri yang mewajibkan validasi kode undangan aktif.
  - `REQ-F-47`: Sistem harus mengubah status kode undangan menjadi TERPAKAI secara otomatis setelah berhasil diklaim untuk mencegah penggunaan ganda.
  - `REQ-F-48`: Sistem harus mendukung penautan banyak anak santri ke dalam satu akun wali santri (*one-to-many relationship*).

### 3.10 Fitur 10: Pelaporan, Ekspor PDF Rapor & Manajemen Berkas Lokal
- **3.10.1 Deskripsi dan Prioritas:**
  Menyediakan fasilitas pembuatan dokumen resmi Rapor Tahfidz berformat PDF secara lokal di perangkat Android menggunakan pustaka native `PdfDocument`, ekspor data rekapitulasi setoran ke format CSV, antarmuka manajemen berkas lokal (melihat daftar berkas tersimpan di memori perangkat, membuka berkas, menghapus berkas), serta integrasi *Android Share Sheet* untuk mendistribusikan laporan ke WhatsApp, Google Drive, atau Email.  
  *Prioritas: Tinggi (Mandatory).*
- **3.10.2 Stimulus / Response Sequences:**
  1. Pengguna (Admin, Ustadz, Santri, atau Wali) membuka menu laporan atau profil santri lalu menekan "Unduh Rapor PDF".
  2. Aplikasi mengambil data agregat komprehensif dari endpoint `GET /api/laporan/rapor/:santriId`.
  3. Komponen `PdfRaporGenerator` di Android menyusun tata letak halaman resmi (Kop Pesantren, Identitas Santri, Rekapitulasi Hafalan 30 Juz, Riwayat Setoran Terkini, Catatan Evaluasi Ustadz, dan Kolom Tanda Tangan).
  4. Aplikasi menyimpan berkas `.pdf` ke direktori privat `getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)`.
  5. Pengguna membuka layar "Manajemen Berkas" -> Sistem menampilkan seluruh berkas PDF dan CSV lokal beserta ukuran dan tanggal pembuatan.
  6. Pengguna menekan tombol "Bagikan" -> Aplikasi membungkus URI berkas menggunakan `FileProvider` dan memicu dialog `Intent.ACTION_SEND` (*Android Share Sheet*).
  7. Pengguna dapat memilih WhatsApp atau Gmail untuk mengirimkan rapor kepada pihak berkepentingan.
- **3.10.3 Functional Requirements:**
  - `REQ-F-49`: Aplikasi Android harus mampu menghasilkan dokumen Rapor Tahfidz berformat PDF secara native tanpa pustaka berbayar pihak ketiga.
  - `REQ-F-50`: Sistem harus menyediakan fasilitas ekspor rekapitulasi riwayat setoran hafalan ke dalam format berkas CSV.
  - `REQ-F-51`: Aplikasi Android harus menyimpan seluruh berkas unduhan laporan pada direktori privat aplikasi guna menjamin keamanan berkas.
  - `REQ-F-52`: Aplikasi Android harus menyediakan antarmuka khusus Manajemen Berkas Lokal untuk melihat, membuka, dan menghapus berkas PDF/CSV yang tersimpan.
  - `REQ-F-53`: Aplikasi Android harus mengintegrasikan `FileProvider` untuk mengekspos URI berkas secara aman ke aplikasi pihak ketiga.
  - `REQ-F-54`: Aplikasi Android harus menyediakan fitur berbagi dokumen (*Share*) yang memicu *Android Share Sheet* ke platform perpesanan atau penyimpanan cloud.

---

## 4. External Interface Requirements

### 4.1 User Interfaces
1. **Desain & Tema Antarmuka:**
   - Dibangun 100% menggunakan **Jetpack Compose** dengan panduan Material Design 3 (Material You).
   - Skema warna Islami Pesantren:
     - Warna Utama (*Primary*): Hijau Zamrud (*Emerald Green* `#006C4C`).
     - Warna Sekunder (*Secondary*): Hijau Salvia (*Sage Green* `#4C6659`).
     - Warna Aksen (*Tertiary / Accent*): Emas Islami (*Islamic Gold* `#BFA054`).
     - Latar Belakang (*Background*): Abu-abu Lembut (*Soft Neutral* `#FBFDF8`).
2. **Komponen Antarmuka Terstandarisasi:**
   - `TopAppBar`: Menampilkan judul layar, tombol navigasi kembali, tombol profil, dan pintasan layar Berkas.
   - `BottomNavigationBar`: Bilah navigasi bawah dinamis dengan 4–5 tab menu utama yang berganti secara kontekstual sesuai peran pengguna yang sedang login.
   - `StatusBadge`: Label warna semantik untuk status kelulusan (Hijau untuk LULUS, Merah untuk ULANG) dan status kehadiran (Hadir, Sakit, Izin, Alpa).
   - `FilterChip` & `SearchBar`: Komponen pencarian cepat dan penyaringan data halaqah/kategori secara instan.
   - `EmptyStateView` & `ErrorStateView`: Tampilan informatif yang ramah ketika data kosong atau terjadi kendala jaringan, dilengkapi tombol coba lagi (*Retry*).
3. **Hierarki Layar (Screens) Berdasarkan Peran:**
   - **Autentikasi:** `SplashScreen`, `LoginScreen`, `RegisterWaliScreen`, `GantiPasswordScreen`, `ProfilScreen`.
   - **Admin:** `AdminDashboardScreen`, `KelolaSantriScreen`, `FormSantriScreen`, `KelolaUstadzScreen`, `KelolaHalaqahScreen`, `KodeUndanganScreen`, `AdminLaporanScreen`.
   - **Ustadz:** `UstadzHomeScreen`, `InputSetoranScreen` (Wizard 4 Langkah), `RiwayatSetoranScreen`, `KehadiranHalaqahScreen`, `ProgressHalaqahScreen`.
   - **Santri:** `SantriHomeScreen`, `PetaHafalanScreen`, `RiwayatSetoranSantriScreen`, `TargetSantriScreen`.
   - **Wali Santri:** `WaliHomeScreen` (Pemilih Multi-Anak), `RiwayatAnakScreen`, `TambahAnakScreen`.
   - **Umum / Utilitas:** `BerkasLaporanScreen` (Pengelola Berkas Lokal PDF & CSV).

### 4.2 Hardware Interfaces
1. **Layar Sentuh (Touchscreen):**
   - Mendukung gestur multisentuh standar (ketukan, sapuan vertikal untuk *pull-to-refresh*, sapuan horizontal, serta *pinch-to-zoom* pada pratinjau dokumen).
2. **Penyimpanan Internal / Eksternal (Flash Storage):**
   - Menggunakan media penyimpanan lokal smartphone untuk menyimpan cache berkas laporan PDF, CSV, dan basis data preferensi DataStore dengan alokasi ruang minimal 50 MB.
3. **Antarmuka Jaringan (Wi-Fi & Cellular Data):**
   - Menggunakan adaptor Wi-Fi 802.11 b/g/n/ac atau modem seluler 4G/5G untuk komunikasi data paket TCP/IP ke server backend.

### 4.3 Software Interfaces
1. **Sistem Operasi Android:**
   - Android SDK versi 26 (Android 8.0 Oreo) hingga SDK versi 36 (Android 16).
2. **Pustaka Jaringan & Serialisasi:**
   - Square Retrofit versi 2.11.0 sebagai HTTP client interface.
   - Square OkHttp versi 4.12.0 sebagai engine transportasi HTTP, logging interceptor, dan token authenticator.
   - Google Gson Converter versi 2.11.0 untuk serialisasi dan deserialisasi data format JSON.
3. **Manajemen Sesi Lokal:**
   - AndroidX DataStore Preferences versi 1.1.1 untuk persistensi token sesi terenkripsi.
4. **Pustaka Berkas & Sistem Dokumen:**
   - Android Graphics Native `android.graphics.pdf.PdfDocument` untuk pembuatan berkas PDF.
   - AndroidX Core `FileProvider` untuk pembagian berkas aman dengan URI `content://com.tahfidzku.app.fileprovider/...`.
5. **Perangkat Lunak Backend Server:**
   - Node.js runtime v18/v20/v22 LTS.
   - Framework Express.js versi 4.21.2.
   - ORM Sequelize versi 6.37.5 untuk abstraksi kueri basis data.
   - Mesin basis data MySQL Community Server versi 8.0.x / MariaDB 10.4+.

### 4.4 Communications Interfaces
1. **Protokol Jaringan:**
   - Protokol HTTP/1.1 atau HTTPS untuk transfer data antara aplikasi mobile dan backend REST API.
   - Port komunikasi default: port `5000` (pengembangan) atau port `80`/`443` (produksi).
2. **Format Pesan & Header:**
   - Pertukaran data wajib menggunakan format standar **JSON** (*JavaScript Object Notation*, RFC 8259) dengan header `Content-Type: application/json`.
   - Header otorisasi wajib menyertakan skema Bearer Token:
     ```http
     Authorization: Bearer <access_token>
     ```
3. **Konvensi Struktur Respon API Terpadu:**
   ```json
   {
     "sukses": true,
     "pesan": "Operasi berhasil dieksekusi",
     "data": { ... }
   }
   ```
4. **Antarmuka Pembagian Berkas (Inter-Process Communication):**
   - Menggunakan Android Intent dengan aksi `android.intent.action.SEND` dan tipe MIME `application/pdf` atau `text/csv` yang menyertakan flag `FLAG_GRANT_READ_URI_PERMISSION`.

---

## 5. Other Nonfunctional Requirements

### 5.1 Performance Requirements
- `REQ-NF-01`: **Waktu Respon API:** Waktu tanggap (*response time*) rata-rata untuk setiap pemanggilan endpoint REST API pada jaringan lokal tidak boleh melebihi 1,0 detik untuk operasi pembacaan (GET) dan 1,5 detik untuk operasi penulisan (POST/PUT/DELETE).
- `REQ-NF-02`: **Kelancaran Render UI:** Antarmuka Jetpack Compose harus berjalan stabil dengan tingkat bingkai rata-rata 60 frame per detik (fps) tanpa mengalami hambatan visual (*UI jank*).
- `REQ-NF-03`: **Waktu Pembuatan PDF Rapor:** Komponen pembuat rapor PDF lokal di Android harus mampu menghasilkan berkas PDF 2 halaman dalam waktu kurang dari 2,5 detik pada perangkat dengan spesifikasi minimum.
- `REQ-NF-04`: **Ukuran Berkas Instalasi (APK):** Ukuran berkas APK hasil kompilasi release tidak boleh melebihi 25 Megabyte (MB) guna mempermudah pengunduhan oleh pengguna.
- `REQ-NF-05`: **Konsumsi Memori RAM:** Aplikasi Android tidak boleh mengonsumsi memori aktif (RAM) melebihi 150 MB selama pemakaian normal.

### 5.2 Safety Requirements
- `REQ-NF-06`: **Integritas Transaksi Basis Data:** Operasi yang melibatkan banyak tabel (seperti pendaftaran santri beserta akun login atau pencatatan setoran massal) harus dibungkus dalam transaksi basis data berstandar ACID pada Sequelize guna mencegah inkonsistensi data (*partial writes*).
- `REQ-NF-07`: **Pencegahan Kehilangan Data Setoran:** Data riwayat setoran yang dihapus oleh ustadz/admin wajib menggunakan mekanisme *soft delete* (mengisi kolom `dihapus_pada`) agar data historis tetap dapat dipulihkan (*audit trail*) jika terjadi kesalahan operasional.
- `REQ-NF-08`: **Isolasi Berkas Lokal:** Dokumen rapor PDF dan berkas ekspor CSV harus disimpan pada direktori privat aplikasi (`context.getExternalFilesDir`) sehingga tidak dapat dimodifikasi secara ilegal oleh aplikasi pihak ketiga tanpa melalui *FileProvider*.

### 5.3 Security Requirements
- `REQ-NF-09`: **Enkripsi Kata Sandi:** Seluruh kata sandi pengguna wajib dienkripsi searah (*irreversible hash*) menggunakan pustaka `bcrypt` dengan faktor *salt rounds* minimal 10 sebelum disimpan ke dalam basis data.
- `REQ-NF-10`: **Umur Kedaluwarsa Token:** Access Token JWT wajib memiliki masa berlaku maksimal 15 menit, sedangkan Refresh Token memiliki masa berlaku maksimal 7 hari.
- `REQ-NF-11`: **Penyimpanan Hash Refresh Token:** Nilai Refresh Token yang disimpan di basis data wajib di-hash menggunakan algoritma SHA-256 untuk mencegah penyalahgunaan token jika basis data mengalami kebocoran.
- `REQ-NF-12`: **Proteksi Brute-Force Login:** Sistem harus secara otomatis membekukan akun pengguna selama 15 menit apabila terjadi 5 kali kegagalan autentikasi berturut-turut pada akun yang sama.
- `REQ-NF-13`: **Kontrol Akses Berbasis Peran (RBAC):** Seluruh endpoint REST API di sisi backend wajib dilindungi oleh middleware verifikasi JWT dan middleware verifikasi peran (`authorizeRole`) guna mencegah eskalasi hak akses (*privilege escalation*).
- `REQ-NF-14`: **Pencegahan Injeksi SQL:** Seluruh interaksi dengan basis data MySQL wajib menggunakan fitur *parameterized query* dan *ORM mapping* Sequelize guna mengeliminasi ancaman serangan injeksi SQL (*SQL Injection*).
- `REQ-NF-15`: **Sanitasi Data Masukan:** Seluruh input form dari klien wajib divalidasi dan disanitasi di sisi backend menggunakan pustaka `express-validator` sebelum diproses ke lapisan basis data.

### 5.4 Software Quality Attributes
- `REQ-NF-16`: **Usability (Kemudahan Penggunaan):** Antarmuka aplikasi harus dirancang intuitif dengan ukuran target sentuh minimal 48dp sesuai standar Material Design 3, mendukung teks bahasa Indonesia yang jelas, serta menyediakan pesan kesalahan inline yang mudah dipahami.
- `REQ-NF-17`: **Reliability (Keandalan):** Sistem harus mampu menangani kondisi jaringan terputus atau server offline secara elegan (*graceful degradation*) dengan menampilkan dialog kesalahan informatif dan tombol muat ulang (*retry button*) tanpa menyebabkan aplikasi tertutup paksa (*crash*).
- `REQ-NF-18`: **Maintainability (Kemudahan Pemeliharaan):** Kode sumber aplikasi Android wajib mengikuti pola arsitektur MVVM berlapis (*data, domain, ui*) dengan prinsip *Single Responsibility Principle* (SRP) dan *Clean Architecture*, serta backend modular berbasis *Router-Controller-Service*.
- `REQ-NF-19`: **Portability (Portabilitas):** Aplikasi Android harus dapat berjalan dengan fungsionalitas dan tampilan yang konsisten pada seluruh perangkat Android mulai dari versi 8.0 (API 26) hingga versi 16 (API 36) dengan variasi ukuran layar smartphone 4,7 inci hingga 6,8 inci.
- `REQ-NF-20`: **Testability (Kemudahan Pengujian):** Komponen logika bisnis, kalkulasi nilai setoran, konversi juz, dan repository data harus dapat diuji secara independen menggunakan unit test (*JUnit 4* di Android dan *Jest* di backend).

---

## 6. Other Requirements

### 6.1 Database Requirements
1. **Spesifikasi Mesin & Karakter:**
   - Mesin basis data: **MySQL Server 8.0** / MariaDB 10.4+.
   - Format penyimpanan: Engine **InnoDB** (mendukung relasi Foreign Key, penguncian baris, dan transaksi ACID).
   - Character Set: `utf8mb4` dengan Collation `utf8mb4_unicode_ci` guna mendukung penyimpanan teks Arab surah Al-Qur'an dan karakter khusus.
2. **Kepatuhan Normalisasi:**
   - Skema basis data terdiri dari **13 entitas relasional** yang telah dinormalisasi hingga bentuk normal ketiga (3NF) guna mencegah anomali insersi, pembaruan, dan penghapusan data:
     1. `pengguna` (Otentikasi & Akun Pengguna)
     2. `ustadz` (Profil Ustadz Pembimbing)
     3. `halaqah` (Kelompok Belajar & Target Sesi)
     4. `santri` (Biodata Santri & Penempatan Halaqah)
     5. `wali` (Profil Orang Tua / Wali)
     6. `wali_santri` (Tabel Asosiatif Many-to-Many Relasi Wali dan Santri)
     7. `kode_undangan` (Token Registrasi Mandiri Relasi Anak)
     8. `refresh_token` (Token Sesi JWT Aktif)
     9. `surah` (Data Master Referensi 114 Surah Al-Qur'an)
     10. `setoran` (Pencatatan Setoran Hafalan & Nilai Tiga Aspek)
     11. `target` (Sasaran Target Hafalan Santri / Halaqah)
     12. `kehadiran` (Presensi Sesi Belajar Halaqah)
     13. `log_aktivitas` (Catatan Riwayat Audit Jejak Operasional Sistem)

### 6.2 Aturan Bisnis & Logika Domain Kepesantrenan
1. **Kategori Setoran Hafalan:**
   - **Ziyadah:** Setoran hafalan baru yang belum pernah disetorkan sebelumnya. Menambah progres capaian 30 Juz santri.
   - **Sabqi:** Setoran muroja'ah hafalan baru yang baru saja dihafal beberapa hari terakhir guna memperkuat ingatan.
   - **Manzil:** Setoran muroja'ah hafalan juz-juz lama yang sudah tuntas guna menjaga kemutqinan hafalan secara berkesinambungan.
2. **Rumus Perhitungan Skor & Predikat Mutu:**
   Nilai akhir setoran dihitung berdasarkan bobot rata-rata dari tiga komponen penilaian:
   $$\text{Nilai Akhir} = \frac{\text{Nilai Kelancaran} + \text{Nilai Tajwid} + \text{Nilai Makhraj}}{3}$$
   Kriteria predikat mutu hafalan ditetapkan sebagai berikut:
   - Nilai $\ge 90$: **Mumtaz** (*Istimewa*) $\rightarrow$ Status: **LULUS**
   - $80 \le \text{Nilai} < 90$: **Jayyid Jiddan** (*Sangat Baik*) $\rightarrow$ Status: **LULUS**
   - $70 \le \text{Nilai} < 80$: **Jayyid** (*Baik*) $\rightarrow$ Status: **LULUS**
   - $60 \le \text{Nilai} < 70$: **Maqbul** (*Cukup*) $\rightarrow$ Status: **LULUS**
   - Nilai $< 60$: **Rosib** (*Mengulang*) $\rightarrow$ Status: **ULANG**
3. **Aturan Validasi Surah & Rentang Ayat:**
   - Nomor Surah wajib berada dalam rentang integer 1 sampai 114.
   - Nilai Ayat Awal wajib $\ge 1$.
   - Nilai Ayat Akhir wajib $\le$ jumlah total ayat pada surah yang bersangkutan (misal: Surah Al-Baqarah maksimal 286 ayat, Surah Al-Fatihah maksimal 7 ayat).
   - Nilai Ayat Akhir wajib $\ge$ Ayat Awal.
4. **Aturan Presensi Kehadiran:**
   - Satu santri hanya boleh memiliki satu rekaman kehadiran pada satu tanggal dan satu sesi halaqah yang sama (*unique constraint composite*: `santri_id` + `halaqah_id` + `tanggal`).

---

## Appendix A: Glossary

| Istilah | Makna / Penjelasan Kontekstual |
| :--- | :--- |
| **Tahfidz** | Kegiatan menghafal Al-Qur'an secara tartil dan berurutan sesuai kaidah tajwid. |
| **Santri** | Murid/peserta didik penghafal Al-Qur'an di pondok pesantren yang hafalannya dipantau. |
| **Ustadz** | Guru pembimbing dan penyimak hafalan yang memegang tanggung jawab bimbingan pada halaqah. |
| **Wali Santri** | Orang tua atau wali resmi santri yang memiliki akun pemantauan kemajuan anak. |
| **Halaqah** | Kelompok belajar Al-Qur'an melingkar yang terdiri atas sejumlah santri di bawah asuhan seorang ustadz. |
| **Setoran** | Kegiatan santri memperdengarkan hafalan ayat Al-Qur'an secara lisan di hadapan ustadz pembina. |
| **Ziyadah** | Setoran ayat-ayat Al-Qur'an yang baru pertama kali dihafalkan oleh santri. |
| **Muroja'ah / Muraja'ah** | Mengulang kembali hafalan ayat/surah yang telah dihafal agar tetap terjaga dan mutqin. |
| **Sabqi** | Hafalan baru yang disetorkan kembali dalam rentang beberapa hari terakhir sebelum melangkah ke hafalan baru berikutnya. |
| **Manzil** | Putaran berkala untuk mengulang hafalan juz-juz lampau secara menyeluruh. |
| **Mutqin** | Tingkat penguasaan hafalan yang sangat kuat, lancar, dan minim kesalahan. |
| **Tajwid** | Kaidah dan hukum cara membaca Al-Qur'an dengan benar sesuai makhraj dan sifat huruf. |
| **Makhraj** | Tempat keluarnya huruf hijaiyah dari organ bicara (tenggorokan, lidah, bibir, rongga mulut). |
| **Juz** | Satu dari tiga puluh bagian utama dalam pembagian mushaf Al-Qur'an. |
| **Surah** | Bab atau bagian dalam Al-Qur'an yang terdiri dari sejumlah ayat (total 114 surah). |
| **Ayat** | Unit terkecil berupa baris kalimat dalam sebuah surah Al-Qur'an. |
| **Mumtaz** | Predikat nilai setoran istimewa (skor 90 - 100). |
| **Jayyid Jiddan** | Predikat nilai setoran sangat baik (skor 80 - 89). |
| **Jayyid** | Predikat nilai setoran baik (skor 70 - 79). |
| **Maqbul** | Predikat nilai setoran cukup (skor 60 - 69). |
| **Rosib** | Predikat nilai setoran tidak tuntas / gagal sehingga wajib mengulang (skor < 60). |
| **Seed / Seeder** | Skrip pembuat data awal (inisialisasi 114 surah dan akun demo) pada database. |
| **JWT** | *JSON Web Token*, format token standar industri untuk pertukaran klaim otentikasi aman. |
| **Refresh Token** | Token khusus berumur panjang untuk memperbarui access token tanpa mengharuskan pengguna login ulang. |
| **Access Token** | Kunci token berumur pendek (15 menit) yang disertakan pada header permintaan HTTP ke endpoint terproteksi. |
| **CRUDS** | Singkatan operasi lengkap pengelolaan data: *Create, Read, Update, Delete, Search*. |
| **MVVM** | Pola arsitektur perangkat lunak yang memisahkan logika data (*Model*), antarmuka (*View*), dan penyaji data reaktif (*ViewModel*). |
| **StateFlow** | Pengelola state reaktif berbasis coroutine di Kotlin untuk menyalurkan pembaruan data asinkron ke Jetpack Compose. |
| **FileProvider** | Komponen khusus Android untuk berbagi berkas lokal secara aman dengan aplikasi pihak ketiga menggunakan URI konten terisolasi. |

---

## Appendix B: Analysis Models

Sistem Tahfidzku didukung oleh seperangkat model analisis visual dan perancangan terstruktur yang telah didokumentasikan secara terpisah pada direktori `docs/diagrams/`:

1. **Use Case Diagram (`docs/diagrams/use_case_diagram.md`):**
   - Mendefinisikan **4 Aktor Utama** (Admin, Ustadz, Santri, Wali) serta **1 Aktor Generalisasi** (Pengguna Terautentikasi).
   - Memetakan **32 Use Cases Terperinci** yang terbagi dalam 5 sub-sistem (Autentikasi & Akun, Master Data, Setoran Hafalan, Presensi, dan Monitoring/Pelaporan).
2. **Activity Diagram (`docs/diagrams/activity_diagram.md`):**
   - Memodelkan 7 alur kerja dinamis menggunakan notasi swimlane (*Pengguna, Android Client, REST API Server, MySQL Database*):
     - AD-01: Alur Login, Pembekuan Akun 5x Gagal, dan Pengalihan Wajib Ganti Sandi.
     - AD-02: Alur Tata Kelola Data Santri dan Impor Berkas CSV.
     - AD-03: Alur Pencatatan Setoran Hafalan (Wizard 4 Langkah) dan Kalkulasi Nilai.
     - AD-04: Alur Pencatatan Presensi Kehadiran Batch Halaqah.
     - AD-05: Alur Registrasi Mandiri Wali Santri & Klaim Kode Undangan Anak.
     - AD-06: Alur Visualisasi Peta 30 Juz & Ekspor Rapor PDF / CSV Berbagi Berkas.
     - AD-07: Alur Penetapan dan Evaluasi Target Hafalan Santri.
3. **Entity Relationship Diagram (ERD) (`docs/diagrams/erd.md`):**
   - Memodelkan hubungan konseptual dan logikal antarentitas menggunakan notasi Crow's Foot.
   - Menggambarkan 13 entitas ternormalisasi, kardinalitas 1:1, 1:N, dan N:M (melalui tabel perantara `wali_santri`).
4. **Database Schema & Data Dictionary (`docs/diagrams/database_schema.md`):**
   - Menyajikan kamus data terperinci untuk seluruh 13 tabel basis data MySQL (`pengguna`, `ustadz`, `halaqah`, `santri`, `wali`, `wali_santri`, `kode_undangan`, `refresh_token`, `surah`, `setoran`, `target`, `kehadiran`, `log_aktivitas`), tipe data presisi, aturan nullability, default value, dan konstrain integritas referensial.

---

## Appendix C: Issues List

Berikut adalah daftar isu teknis yang teridentifikasi beserta strategi mitigasi yang telah diimplementasikan dalam Tahfidzku v1.1 dan rencana pengembangannya di masa mendatang:

| ID Isu | Kategori Isu | Deskripsi Masalah | Solusi & Mitigasi Aktual pada v1.1 | Rencana Pengembangan Lanjutan (v2.0) |
| :---: | :--- | :--- | :--- | :--- |
| **ISS-01** | Konektivitas Jaringan | Perangkat emulator Android tidak dapat mengakses localhost PC secara langsung melalui `127.0.0.1`. | Diterapkan IP alias standar emulator Android `http://10.0.2.2:3000/api/` pada `RetrofitClient.kt` serta dokumentasi konfigurasi IP LAN untuk perangkat fisik. | Penyediaan fitur *Dynamic Server URL Configuration* langsung dari layar pengaturan aplikasi. |
| **ISS-02** | Kedaluwarsa Sesi JWT | Access token berumur pendek (15 menit) dapat menyebabkan permintaan API terputus saat pengguna sedang beraktivitas. | Diterapkan `TokenAuthenticator` pada OkHttp client yang secara otomatis memanggil endpoint `/api/auth/refresh-token` saat menerima HTTP 401 dan mengulang request secara transparan. | Implementasi enkripsi simetris tambahan untuk penyimpanan Refresh Token pada Android Keystore. |
| **ISS-03** | Validasi Rentang Ayat Al-Qur'an | Potensi kesalahan input nomor ayat melebihi jumlah ayat surah bersangkutan (misal: menginput ayat 300 pada Al-Baqarah). | Tabel `surah` menyediakan referensi 114 surah beserta kolom `jumlah_ayat`. Client Compose dan Backend Controller memvalidasi agar `ayat_akhir <= jumlah_ayat`. | Penambahan fitur pemilih surah dan ayat interaktif berbasis *Wheel Picker* atau slider visual. |
| **ISS-04** | Pembagian Berkas Laporan | Android 10+ memberlakukan *Scoped Storage* ketat yang melarang akses langsung berkas antar-aplikasi via path absolut. | Berkas PDF disimpan di direktori privat `getExternalFilesDir`, kemudian diekspos melalui `androidx.core.content.FileProvider` dengan izin akses sementara (`FLAG_GRANT_READ_URI_PERMISSION`). | Penyediaan integrasi langsung dengan Google Drive SDK untuk pencadangan otomatis dokumen raport. |
| **ISS-05** | Kesalahan Penilaian Setoran | Kemungkinan ustadz salah mencatat nilai atau ayat saat sesi setoran berlangsung cepat. | Diterapkan fitur edit riwayat setoran (`PUT /api/setoran/:id`) dan fitur pembatalan setoran berbasis *Soft Delete* agar jejak data tidak musnah seketika. | Penambahan fitur lampiran rekaman suara setoran (*audio recording playback*) untuk verifikasi silang ustadz kepala. |

---
**AKHIR DOKUMEN SPESIFIKASI KEBUTUHAN PERANGKAT LUNAK (SRS v1.1)**
