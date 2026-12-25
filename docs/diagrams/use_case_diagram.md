# Dokumentasi Use Case Diagram - Sistem TahfidzKu

**Project:** TahfidzKu - Aplikasi Manajemen & Pencatatan Setoran Hafalan Al-Qur'an Santri  
**Arsitektur:** Android Jetpack Compose (MVVM) + REST API (Node.js Express) + MySQL Database  
**Penyusun:** Senior System Analyst & Database Designer  
**Status:** Berdasarkan Implementasi Kode Sumber Aktual (Source Code & Database)

---

## 1. Deskripsi Sistem & Batasan Sistem (System Boundary)

TahfidzKu adalah sistem informasi terintegrasi untuk pengelolaan setoran hafalan Al-Qur'an (tahfidz) di lingkungan pesantren/lembaga tahfidz. Batasan sistem mencakup autentikasi multi-peran, manajemen master data pesantren, pencatatan setoran (Ziyadah, Sabqi, Manzil), validasi surah & ayat, kalkulasi nilai dan predikat otomatis, pencatatan presensi kehadiran halaqah, monitoring target hafalan, visualisasi peta capaian 30 juz, serta pelaporan dan rapor lokal (PDF & CSV).

---

## 2. Identifikasi Aktor

Berdasarkan analisis terhadap implementasi middleware (`backend/middleware/auth.js`), database (`pengguna.role`), dan navigasi aplikasi (`TahfidzkuNavHost.kt`), sistem mengidentifikasi **4 Aktor Utama** serta **1 Aktor Generalisasi**:

| Aktor | Deskripsi Peran & Tanggung Jawab |
| :--- | :--- |
| **Pengguna (Base User)** | Aktor dasar terautentikasi (mencakup seluruh peran). Memiliki akses ke fungsionalitas umum seperti login, logout, ganti kata sandi, dan kelola profil. |
| **Admin** | Administrator pengelola lembaga/pesantren. Memiliki otoritas penuh atas master data (Santri, Ustadz, Halaqah), manajemen akun, pengaturan target hafalan, pembuatan kode undangan registrasi wali, dan rekapitulasi laporan/rapor global. |
| **Ustadz** | Ustadz penyimak/pembimbing halaqah. Bertanggung jawab atas pencatatan setoran baru (Ziyadah) dan muroja'ah (Sabqi & Manzil), penilaian kelancaran/tajwid/makhraj, presensi sesi halaqah, evaluasi target juz halaqah, dan pemantauan santri binaan. |
| **Santri** | Penghafal Al-Qur'an. Memiliki hak akses mandiri untuk melihat capaian metrik hafalan, visualisasi peta 30 juz pribadi, riwayat setoran, target hafalan, peringkat di halaqah, serta mengunduh rapor PDF sendiri. |
| **Wali Santri** | Orang tua/wali santri. Memiliki hak akses khusus untuk mendaftarkan akun secara mandiri via kode undangan unik, menghubungkan beberapa anak (santri), memantau riwayat setoran, capaian 30 juz, dan kehadiran anak-anaknya. |

---

## 3. Use Case Diagram

### 3.1 Diagram Use Case Keseluruhan (System Level)

```mermaid
flowchart TB
    %% Aktor
    subgraph Aktor ["Aktor Sistem"]
        direction TB
        User["Pengguna (Base User)"]
        Admin["Admin"]
        Ustadz["Ustadz"]
        Santri["Santri"]
        Wali["Wali Santri"]
        
        Admin -.->|Generalisasi| User
        Ustadz -.->|Generalisasi| User
        Santri -.->|Generalisasi| User
        Wali -.->|Generalisasi| User
    end

    %% Batasan Sistem TahfidzKu
    subgraph SystemBoundary ["Batasan Sistem: Aplikasi TahfidzKu"]
        direction TB

        %% Sub-sistem Autentikasi & Akun
        subgraph SubAuth ["1. Modul Autentikasi & Akun"]
            UC_Login(["UC-01: Login & Autentikasi JWT"])
            UC_Logout(["UC-02: Logout Sesi"])
            UC_GantiPassword(["UC-03: Ganti Kata Sandi"])
            UC_Profil(["UC-04: Lihat Profil Pengguna"])
            UC_WajibSandi(["UC-05: Ganti Sandi Wajib (Perdana)"])
            UC_KunciAkun(["UC-06: Kunci Akun Otomatis"])
            UC_RegisterWali(["UC-07: Registrasi Mandiri Akun Wali"])
            UC_ResetPassword(["UC-08: Reset Kata Sandi Pengguna"])
            UC_UpdateStatus(["UC-09: Ubah Status Akun (Aktif/Nonaktif)"])
        end

        %% Sub-sistem Master Data (Admin)
        subgraph SubMaster ["2. Modul Master Data (Admin)"]
            UC_KelolaSantri(["UC-10: Kelola Data Santri (CRUD)"])
            UC_ImportSantri(["UC-11: Impor Data Santri via CSV"])
            UC_KelolaUstadz(["UC-12: Kelola Data Ustadz (CRUD)"])
            UC_KelolaHalaqah(["UC-13: Kelola Data Halaqah & Target Juz"])
            UC_AssignSantri(["UC-14: Penempatan Santri ke Halaqah"])
            UC_KelolaUndangan(["UC-15: Kelola Kode Undangan Wali"])
        end

        %% Sub-sistem Setoran & Penilaian
        subgraph SubSetoran ["3. Modul Setoran Hafalan & Penilaian"]
            UC_SetoranZiyadah(["UC-16: Catat Setoran Baru (Ziyadah)"])
            UC_SetoranMurojaah(["UC-17: Catat Setoran Muroja'ah (Sabqi/Manzil)"])
            UC_KalkulasiNilai(["UC-18: Kalkulasi Nilai & Predikat Otomatis"])
            UC_ValidasiAyat(["UC-19: Validasi Rentang Surah & Ayat"])
            UC_RiwayatSetoran(["UC-20: Lihat Riwayat Setoran"])
            UC_EditHapusSetoran(["UC-21: Ubah / Hapus Setoran (Soft Delete)"])
        end

        %% Sub-sistem Presensi & Kehadiran
        subgraph SubKehadiran ["4. Modul Presensi Kehadiran"]
            UC_InputPresensi(["UC-22: Input Presensi Sesi Halaqah"])
            UC_PilihTanggal(["UC-23: Pilih Tanggal Sesi (DatePicker)"])
            UC_RekapKehadiran(["UC-24: Lihat Rekapitulasi Kehadiran"])
        end

        %% Sub-sistem Monitoring & Laporan
        subgraph SubMonitoring ["5. Modul Monitoring, Progres & Rapor"]
            UC_TargetHafalan(["UC-25: Kelola Target Hafalan (Santri/Halaqah)"])
            UC_ProgresHalaqah(["UC-26: Pantau Rekap Progres Halaqah"])
            UC_AlertPerhatian(["UC-27: Peringatan Santri Belum Setor > 7 Hari"])
            UC_Peta30Juz(["UC-28: Lihat Visualisasi Peta 30 Juz"])
            UC_PeringkatHalaqah(["UC-29: Pantau Peringkat Santri Se-Halaqah"])
            UC_EksporRapor(["UC-30: Ekspor Rapor PDF & CSV"])
            UC_KelolaBerkas(["UC-31: Kelola Berkas Laporan Lokal (Buka/Share)"])
            UC_TambahAnak(["UC-32: Tambah Tautan Santri (Anak) Baru"])
        end
    end

    %% Hubungan Aktor ke Use Case
    User --- UC_Login
    User --- UC_Logout
    User --- UC_GantiPassword
    User --- UC_Profil

    Admin --- UC_ResetPassword
    Admin --- UC_UpdateStatus
    Admin --- UC_KelolaSantri
    Admin --- UC_KelolaUstadz
    Admin --- UC_KelolaHalaqah
    Admin --- UC_AssignSantri
    Admin --- UC_KelolaUndangan
    Admin --- UC_TargetHafalan
    Admin --- UC_EksporRapor
    Admin --- UC_KelolaBerkas

    Ustadz --- UC_SetoranZiyadah
    Ustadz --- UC_SetoranMurojaah
    Ustadz --- UC_RiwayatSetoran
    Ustadz --- UC_EditHapusSetoran
    Ustadz --- UC_InputPresensi
    Ustadz --- UC_RekapKehadiran
    Ustadz --- UC_ProgresHalaqah
    Ustadz --- UC_Peta30Juz
    Ustadz --- UC_TargetHafalan

    Santri --- UC_Peta30Juz
    Santri --- UC_RiwayatSetoran
    Santri --- UC_PeringkatHalaqah
    Santri --- UC_EksporRapor
    Santri --- UC_KelolaBerkas

    Wali --- UC_RegisterWali
    Wali --- UC_TambahAnak
    Wali --- UC_Peta30Juz
    Wali --- UC_RiwayatSetoran
    Wali --- UC_RekapKehadiran

    %% Hubungan Include (Wajib dijalankan)
    UC_Login -.->|<<include>>| UC_Profil
    UC_SetoranZiyadah -.->|<<include>>| UC_ValidasiAyat
    UC_SetoranZiyadah -.->|<<include>>| UC_KalkulasiNilai
    UC_SetoranMurojaah -.->|<<include>>| UC_ValidasiAyat
    UC_SetoranMurojaah -.->|<<include>>| UC_KalkulasiNilai
    UC_InputPresensi -.->|<<include>>| UC_PilihTanggal
    UC_RegisterWali -.->|<<include>>| UC_KelolaUndangan
    UC_TambahAnak -.->|<<include>>| UC_KelolaUndangan

    %% Hubungan Extend (Kondisional / Opsional)
    UC_WajibSandi -.->|<<extend>>| UC_Login
    UC_KunciAkun -.->|<<extend>>| UC_Login
    UC_ImportSantri -.->|<<extend>>| UC_KelolaSantri
    UC_AlertPerhatian -.->|<<extend>>| UC_ProgresHalaqah
```

### 3.2 Diagram Use Case (Format PlantUML)

Salin kode di bawah ini ke editor PlantUML (misal: [PlantText](https://www.planttext.com/) atau ekstensi PlantUML di VS Code / Android Studio):

```plantuml
@startuml
!theme plain
skinparam packageStyle rectangle
skinparam shadowing false
skinparam monochrome false
skinparam defaultFontName Arial
skinparam defaultFontSize 12
skinparam arrowColor #2C3E50
skinparam actorStyle awesome

skinparam actor {
    BackgroundColor #E8F5E9
    BorderColor #2E7D32
}

skinparam usecase {
    BackgroundColor #FFFFFF
    BorderColor #1E88E5
    ArrowColor #2C3E50
}

left to right direction

' --- Definisi Aktor ---
actor "Pengguna\n(Base User)" as User
actor "Admin" as Admin
actor "Ustadz" as Ustadz
actor "Santri" as Santri
actor "Wali Santri" as Wali

' --- Relasi Generalisasi Aktor ---
Admin --|> User
Ustadz --|> User
Santri --|> User
Wali --|> User

' --- Batasan Sistem Aplikasi TahfidzKu ---
rectangle "Batasan Sistem: Aplikasi TahfidzKu" {

    package "1. Autentikasi & Akun" {
        usecase "UC-01: Login & Autentikasi JWT" as UC_Login
        usecase "UC-02: Logout Sesi" as UC_Logout
        usecase "UC-03: Ganti Kata Sandi" as UC_GantiPassword
        usecase "UC-04: Lihat Profil Pengguna" as UC_Profil
        usecase "UC-05: Ganti Sandi Wajib\n(Login Perdana)" as UC_WajibSandi
        usecase "UC-06: Kunci Akun Otomatis\n(5x Gagal Sandi)" as UC_KunciAkun
        usecase "UC-07: Registrasi Mandiri\nAkun Wali" as UC_RegisterWali
        usecase "UC-08: Reset Kata Sandi\nPengguna" as UC_ResetPassword
        usecase "UC-09: Ubah Status Akun\n(Aktif/Nonaktif)" as UC_UpdateStatus
    }

    package "2. Master Data (Admin)" {
        usecase "UC-10: Kelola Data Santri\n(CRUD)" as UC_KelolaSantri
        usecase "UC-11: Impor Data Santri\nvia CSV" as UC_ImportSantri
        usecase "UC-12: Kelola Data Ustadz\n(CRUD)" as UC_KelolaUstadz
        usecase "UC-13: Kelola Halaqah\n& Target Juz" as UC_KelolaHalaqah
        usecase "UC-14: Penempatan Santri\nke Halaqah" as UC_AssignSantri
        usecase "UC-15: Kelola Kode Undangan\nWali (OTP)" as UC_KelolaUndangan
    }

    package "3. Setoran & Penilaian" {
        usecase "UC-16: Catat Setoran Baru\n(Ziyadah)" as UC_SetoranZiyadah
        usecase "UC-17: Catat Setoran Muroja'ah\n(Sabqi / Manzil)" as UC_SetoranMurojaah
        usecase "UC-18: Kalkulasi Nilai &\nPredikat Otomatis" as UC_KalkulasiNilai
        usecase "UC-19: Validasi Rentang\nSurah & Ayat" as UC_ValidasiAyat
        usecase "UC-20: Lihat Riwayat Setoran" as UC_RiwayatSetoran
        usecase "UC-21: Ubah / Hapus Setoran\n(Soft Delete)" as UC_EditHapusSetoran
    }

    package "4. Presensi Kehadiran" {
        usecase "UC-22: Input Presensi Sesi\nHalaqah (Batch)" as UC_InputPresensi
        usecase "UC-23: Pilih Tanggal Sesi\n(DatePicker)" as UC_PilihTanggal
        usecase "UC-24: Lihat Rekapitulasi\nKehadiran" as UC_RekapKehadiran
    }

    package "5. Monitoring, Progres & Rapor" {
        usecase "UC-25: Kelola Target Hafalan\n(Santri/Halaqah)" as UC_TargetHafalan
        usecase "UC-26: Pantau Rekap Progres\nHalaqah" as UC_ProgresHalaqah
        usecase "UC-27: Peringatan Belum Setor\n> 7 Hari (Alert)" as UC_AlertPerhatian
        usecase "UC-28: Lihat Visualisasi\nPeta 30 Juz" as UC_Peta30Juz
        usecase "UC-29: Pantau Peringkat Santri\nSe-Halaqah (Leaderboard)" as UC_PeringkatHalaqah
        usecase "UC-30: Ekspor Rapor\nPDF & CSV" as UC_EksporRapor
        usecase "UC-31: Kelola Berkas Laporan\nLokal (Share)" as UC_KelolaBerkas
        usecase "UC-32: Tambah Tautan Santri Baru\n(Multi-Anak)" as UC_TambahAnak
    }
}

' --- Relasi Aktor ke Use Case ---
' Pengguna (Base User)
User -- UC_Login
User -- UC_Logout
User -- UC_GantiPassword
User -- UC_Profil

' Admin
Admin -- UC_ResetPassword
Admin -- UC_UpdateStatus
Admin -- UC_KelolaSantri
Admin -- UC_KelolaUstadz
Admin -- UC_KelolaHalaqah
Admin -- UC_AssignSantri
Admin -- UC_KelolaUndangan
Admin -- UC_TargetHafalan
Admin -- UC_EksporRapor
Admin -- UC_KelolaBerkas

' Ustadz
Ustadz -- UC_SetoranZiyadah
Ustadz -- UC_SetoranMurojaah
Ustadz -- UC_RiwayatSetoran
Ustadz -- UC_EditHapusSetoran
Ustadz -- UC_InputPresensi
Ustadz -- UC_RekapKehadiran
Ustadz -- UC_ProgresHalaqah
Ustadz -- UC_Peta30Juz
Ustadz -- UC_TargetHafalan

' Santri
Santri -- UC_Peta30Juz
Santri -- UC_RiwayatSetoran
Santri -- UC_PeringkatHalaqah
Santri -- UC_EksporRapor
Santri -- UC_KelolaBerkas

' Wali Santri
Wali -- UC_RegisterWali
Wali -- UC_TambahAnak
Wali -- UC_Peta30Juz
Wali -- UC_RiwayatSetoran
Wali -- UC_RekapKehadiran

' --- Relasi <<include>> (Wajib Dijalankan) ---
UC_Login .> UC_Profil : <<include>>
UC_SetoranZiyadah .> UC_ValidasiAyat : <<include>>
UC_SetoranZiyadah .> UC_KalkulasiNilai : <<include>>
UC_SetoranMurojaah .> UC_ValidasiAyat : <<include>>
UC_SetoranMurojaah .> UC_KalkulasiNilai : <<include>>
UC_InputPresensi .> UC_PilihTanggal : <<include>>
UC_RegisterWali .> UC_KelolaUndangan : <<include>>
UC_TambahAnak .> UC_KelolaUndangan : <<include>>

' --- Relasi <<extend>> (Kondisional / Opsional) ---
UC_WajibSandi .> UC_Login : <<extend>>
UC_KunciAkun .> UC_Login : <<extend>>
UC_ImportSantri .> UC_KelolaSantri : <<extend>>
UC_AlertPerhatian .> UC_ProgresHalaqah : <<extend>>

@enduml
```

---

## 4. Matriks Hak Akses Peran (Role-Based Access Control)

Tabel berikut memetakan relasi hak akses aktual pada sistem TahfidzKu (`C` = Create, `R` = Read, `U` = Update, `D` = Delete):

| ID | Modul / Fitur Use Case | Admin | Ustadz | Santri | Wali Santri | Keterangan Endpoint / Layar |
| :---: | :--- | :---: | :---: | :---: | :---: | :--- |
| **UC-01** | Autentikasi (Login JWT) | CRUD | CRUD | CRUD | CRUD | `POST /api/auth/login` |
| **UC-03** | Ganti Kata Sandi | U | U | U | U | `PUT /api/auth/password` |
| **UC-07** | Registrasi Akun Wali via Kode | - | - | - | C | `POST /api/auth/register-wali` |
| **UC-08** | Reset Kata Sandi Pengguna | U | - | - | - | `POST /api/pengguna/:id/reset-sandi` |
| **UC-10** | Kelola Data Santri | CRUD | R | - | - | `GET, POST, PUT, DELETE /api/santri` |
| **UC-11** | Impor Santri via CSV | C | - | - | - | `POST /api/santri/import-csv` |
| **UC-12** | Kelola Data Ustadz | CRUD | - | - | - | `GET, POST, PUT, DELETE /api/ustadz` |
| **UC-13** | Kelola Halaqah & Target Juz | CRUD | R | - | - | `GET, POST, PUT, DELETE /api/halaqah` |
| **UC-14** | Assign Santri ke Halaqah | U | - | - | - | `POST /api/halaqah/:id/assign-santri` |
| **UC-15** | Generate & Cabut Kode Undangan | CRUD | - | - | - | `GET, POST, DELETE /api/kode-undangan` |
| **UC-16** | Catat Setoran Baru (Ziyadah) | C | C | - | - | `POST /api/setoran` (jenis: ZIYADAH) |
| **UC-17** | Catat Setoran Muroja'ah | C | C | - | - | `POST /api/setoran` (jenis: SABQI/MANZIL) |
| **UC-20** | Riwayat Setoran | R (Semua) | R (Halaqah) | R (Pribadi) | R (Anak) | `GET /api/setoran` (Filter Peran) |
| **UC-21** | Ubah/Hapus Setoran | UD | UD | - | - | `PUT, DELETE /api/setoran/:id` |
| **UC-22** | Input Presensi Sesi Halaqah | C | C | - | - | `POST /api/kehadiran/batch` |
| **UC-24** | Rekapitulasi Kehadiran | R | R | - | R (Anak) | `GET /api/kehadiran/rekap` |
| **UC-25** | Kelola Target Hafalan | CRUD | CRUD | R | - | `GET, POST, PUT, DELETE /api/target` |
| **UC-26** | Rekap Progres Halaqah | R | R | - | - | `GET /api/progress/halaqah/:id/target-rekap` |
| **UC-27** | Alert Belum Setor > 7 Hari | R | R | - | - | `GET /api/progress/perlu-perhatian` |
| **UC-28** | Visualisasi Peta 30 Juz | R | R | R (Pribadi) | R (Anak) | `GET /api/progress/santri/:id` |
| **UC-29** | Peringkat Santri Se-Halaqah | - | - | R | - | `SantriHomeScreen.kt` |
| **UC-30** | Ekspor Rapor PDF & CSV | CR | - | CR (Pribadi) | - | `FileStorageManager.kt` & `Laporan` |
| **UC-31** | Berkas Laporan Lokal (Share) | CRUD | - | CRUD | - | `BerkasLaporanScreen.kt` |
| **UC-32** | Tambah Tautan Anak (Wali) | - | - | - | C | `POST /api/kode-undangan/tambah-anak` |

---

## 5. Rincian Relasi Include dan Extend

### 5.1 Relasi `<<include>>` (Ketergantungan Wajib)
1. **`UC-16/17` include `UC-19 (Validasi Surah & Ayat)`**:
   Setiap kali ustadz menginput setoran (Ziyadah maupun Muroja'ah), sistem secara wajib mengecek kecocokan surah (1-114), memastikan nomor ayat tidak melampaui batas ayat surah bersangkutan (FR-23), dan ayat awal tidak melebihi ayat akhir.
2. **`UC-16/17` include `UC-18 (Kalkulasi Nilai & Predikat Otomatis)`**:
   Sistem secara otomatis menghitung nilai rata-rata dari 3 parameter bobot (Kelancaran, Tajwid, Makhraj), menentukan predikat mutu (Mumtaz, Jayyid Jiddan, Jayyid, Maqbul, Perlu Diulang), serta menetapkan status LULUS atau ULANG (BR-02).
3. **`UC-22` include `UC-23 (Pilih Tanggal Sesi)`**:
   Proses pencatatan presensi halaqah wajib mengikutsertakan tanggal sesi spesifik melalui komponen kalender dialog (`DatePickerDialog`) agar kehadiran dapat dicatat sesuai waktu riil sesi diadakan.
4. **`UC-07 & UC-32` include `UC-15 (Validasi Kode Undangan)`**:
   Proses registrasi wali baru atau penautan anak kedua/ketiga wajib memvalidasi token kode undangan aktif dan belum kedaluwarsa.

### 5.2 Relasi `<<extend>>` (Alur Perluasan Kondisional)
1. **`UC-05 (Ganti Sandi Wajib)` extend `UC-01 (Login)`**:
   Dieksekusi hanya jika flag `wajib_ganti_sandi == true` (misalnya saat santri pertama kali login menggunakan kredensial default NIS).
2. **`UC-06 (Kunci Akun Otomatis)` extend `UC-01 (Login)`**:
   Terpicu jika pengguna mengalami kegagalan login sebanyak 5 kali berturut-turut, menyebabkan akun dibekukan sementara selama 15 menit (FR-13).
3. **`UC-11 (Impor Data Santri)` extend `UC-10 (Kelola Data Santri)`**:
   Fitur alternatif bagi Admin untuk mendaftarkan santri secara massal melalui berkas format CSV tanpa perlu mengisi form satu per satu.
4. **`UC-27 (Alert Belum Setor > 7 Hari)` extend `UC-26 (Rekap Progres Halaqah)`**:
   Menampilkan kartu peringatan khusus di bagian atas layar halaqah jika terdapat santri yang tidak melakukan setoran selama lebih dari batas toleransi hari.

---

## 6. Catatan Analisis Perbedaan Rancangan Awal vs Implementasi Aktual

1. **Pemisahan Peran Pengelolaan Data Santri**:
   * *Rancangan Awal Deskriptif:* Menyebutkan *"Ustadz dapat mengelola data santri"*.
   * *Implementasi Aktual:* Master data santri (tambah santri, ubah identitas, hapus, impor CSV, dan penempatan halaqah) secara ketat dibatasi untuk peran **Admin** (`requireRole('ADMIN')`). Ustadz memiliki peran manajerial operasional (monitoring santri dalam halaqahnya, mencatat setoran, mencatat presensi, dan evaluasi target).
2. **Kategori Setoran Al-Qur'an**:
   * Tidak hanya setoran baru dan muroja'ah umum, implementasi membagi muroja'ah menjadi **SABQI** (hafalan baru/dekat) dan **MANZIL** (hafalan lama/khatam) sesuai standar baku tahfidz internasional.
3. **Pemberdayaan Santri Mandiri (Self-Service Rapor)**:
   * Santri diberikan hak akses untuk mengunduh dokumen Rapor PDF pribadinya sendiri langsung ke penyimpanan lokal gawai mereka (`BerkasLaporanScreen.kt`).
