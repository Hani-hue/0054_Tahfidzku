# Kamus Data (Data Dictionary) Basis Data TahfidzKu

## 1. Tabel `pengguna`
Menyimpan seluruh akun pengguna dan kredensial autentikasi untuk keempat role (ADMIN, USTADZ, SANTRI, WALI).

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik akun pengguna |
| 2 | `username` | `VARCHAR(50)` | NOT NULL, UNIQUE | Nama pengguna / NIS untuk login |
| 3 | `password_hash` | `VARCHAR(255)` | NOT NULL | Kata sandi terenkripsi (bcrypt) |
| 4 | `role` | `ENUM('ADMIN','USTADZ','SANTRI','WALI')` | NOT NULL, DEFAULT 'SANTRI' | Peran / hak akses pengguna |
| 5 | `nama_tampil` | `VARCHAR(100)` | NOT NULL | Nama yang ditampilkan di aplikasi |
| 6 | `status` | `ENUM('AKTIF','NONAKTIF')` | NOT NULL, DEFAULT 'AKTIF' | Status keaktifan akun |
| 7 | `wajib_ganti_sandi` | `BOOLEAN` | DEFAULT FALSE | Penanda akun menggunakan sandi sementara |
| 8 | `percobaan_gagal` | `INT` | DEFAULT 0 | Jumlah percobaan login gagal berturut-turut |
| 9 | `terkunci_hingga` | `DATETIME` | NULL | Batas waktu penguncian akun (lockout) |
| 10 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu pembuatan akun |
| 11 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu pembaruan terakhir |

## 2. Tabel `ustadz`
Menyimpan data profil pembimbing halaqah.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik ustadz |
| 2 | `pengguna_id` | `INT` | FK -> `pengguna(id)`, NULL | Referensi ke akun login ustadz |
| 3 | `nama_lengkap` | `VARCHAR(100)` | NOT NULL | Nama lengkap ustadz |
| 4 | `kontak` | `VARCHAR(30)` | NULL | Nomor HP / WhatsApp ustadz |
| 5 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu data dibuat |
| 6 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu data diperbarui |

## 3. Tabel `halaqah`
Menyimpan data kelompok bimbingan tahfidz, jadwal, dan target juz.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik halaqah |
| 2 | `nama` | `VARCHAR(100)` | NOT NULL | Nama kelompok halaqah |
| 3 | `ustadz_id` | `INT` | FK -> `ustadz(id)`, NULL | Ustadz pembimbing halaqah |
| 4 | `tahun_ajaran` | `VARCHAR(20)` | NOT NULL, DEFAULT '2026/2027' | Tahun ajaran aktif |
| 5 | `jadwal` | `VARCHAR(100)` | NULL | Kategori jadwal setoran halaqah |
| 6 | `target_juz` | `VARCHAR(255)` | NULL | Target juz hafalan halaqah |
| 7 | `target_deadline` | `DATE` | NULL | Tenggat waktu capaian target halaqah |
| 8 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu data dibuat |
| 9 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu data diperbarui |

## 4. Tabel `santri`
Menyimpan data induk santri peserta tahfidz.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik santri |
| 2 | `pengguna_id` | `INT` | FK -> `pengguna(id)`, NULL | Referensi ke akun login santri |
| 3 | `nis` | `VARCHAR(30)` | NOT NULL, UNIQUE | Nomor Induk Santri (sinkron username) |
| 4 | `nama_lengkap` | `VARCHAR(100)` | NOT NULL | Nama lengkap santri |
| 5 | `tanggal_lahir` | `DATE` | NULL | Tanggal lahir (acuan sandi awal DDMMYYYY) |
| 6 | `angkatan` | `VARCHAR(20)` | NULL | Tahun angkatan masuk santri |
| 7 | `halaqah_id` | `INT` | FK -> `halaqah(id)`, NULL | Kelompok halaqah tempat santri tergabung |
| 8 | `nama_wali` | `VARCHAR(100)` | NULL | Nama orang tua / wali santri |
| 9 | `kontak_wali` | `VARCHAR(30)` | NULL | Nomor HP wali santri |
| 10 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu data dibuat |
| 11 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu data diperbarui |

## 5. Tabel `wali`
Menyimpan data profil orang tua / wali santri.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik wali santri |
| 2 | `pengguna_id` | `INT` | FK -> `pengguna(id)`, NULL | Referensi ke akun login wali |
| 3 | `nama_lengkap` | `VARCHAR(100)` | NOT NULL | Nama lengkap wali santri |
| 4 | `kontak` | `VARCHAR(30)` | NULL | Nomor HP wali santri |
| 5 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu data dibuat |
| 6 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu data diperbarui |

## 6. Tabel `wali_santri`
Tabel penghubung (associative table) yang memecah relasi banyak-ke-banyak antara `wali` dan `santri` (mendukung pemantauan multi-anak).

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik relasi |
| 2 | `wali_id` | `INT` | FK -> `wali(id)`, NOT NULL | Referensi ke data wali |
| 3 | `santri_id` | `INT` | FK -> `santri(id)`, NOT NULL | Referensi ke data santri |
| 4 | `hubungan` | `VARCHAR(50)` | DEFAULT 'Orang Tua' | Status hubungan kekeluargaan |
| 5 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu penautan dibuat |
| 6 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu data diperbarui |

## 7. Tabel `kode_undangan`
Menyimpan kode undangan sekali pakai untuk pendaftaran atau penautan akun wali.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik kode undangan |
| 2 | `kode` | `VARCHAR(32)` | NOT NULL, UNIQUE | String kode undangan unik |
| 3 | `santri_id` | `INT` | FK -> `santri(id)`, NOT NULL | Santri yang terkait dengan kode |
| 4 | `dibuat_oleh` | `INT` | FK -> `pengguna(id)`, NULL | Admin pembuat kode |
| 5 | `berlaku_hingga` | `DATETIME` | NOT NULL | Batas masa berlaku kode |
| 6 | `status` | `ENUM('AKTIF','TERPAKAI','DICABUT')` | NOT NULL, DEFAULT 'AKTIF' | Status penggunaan kode |
| 7 | `dipakai_oleh` | `INT` | FK -> `wali(id)`, NULL | Wali yang menggunakan kode |
| 8 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu kode dibuat |
| 9 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu status diperbarui |

## 8. Tabel `refresh_token`
Menyimpan hash token pembaruan sesi JWT guna mendukung perpanjangan sesi otomatis dan pencabutan saat logout.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik token |
| 2 | `pengguna_id` | `INT` | FK -> `pengguna(id)`, NOT NULL | Pemilik sesi token |
| 3 | `token_hash` | `VARCHAR(255)` | NOT NULL | Nilai hash refresh token |
| 4 | `berlaku_hingga` | `DATETIME` | NOT NULL | Masa berlaku token |
| 5 | `dicabut` | `BOOLEAN` | DEFAULT FALSE | Status pencabutan token saat logout |
| 6 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu token diterbitkan |
| 7 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu token diperbarui |

## 9. Tabel `surah`
Tabel referensi master berisi 114 surah Al-Qur'an untuk validasi batas ayat setoran.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `nomor` | `INT` | PK | Nomor urut surah (1-114) |
| 2 | `nama_arab` | `VARCHAR(100)` | NOT NULL | Nama surah dalam huruf Arab |
| 3 | `nama_latin` | `VARCHAR(100)` | NOT NULL | Nama surah dalam huruf Latin |
| 4 | `jumlah_ayat` | `INT` | NOT NULL | Total ayat resmi dalam surah |
| 5 | `juz_awal` | `INT` | NOT NULL | Nomor juz awal surah (1-30) |

## 10. Tabel `setoran`
Menyimpan catatan transaksi setoran hafalan santri beserta nilai 3 aspek dan predikatnya.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik setoran |
| 2 | `santri_id` | `INT` | FK -> `santri(id)`, NOT NULL | Santri yang menyetor |
| 3 | `ustadz_id` | `INT` | FK -> `ustadz(id)`, NOT NULL | Ustadz penyimak setoran |
| 4 | `tanggal` | `DATE` | NOT NULL | Tanggal pelaksanaan setoran |
| 5 | `jenis` | `ENUM('ZIYADAH','SABQI','MANZIL')` | NOT NULL | Kategori jenis setoran |
| 6 | `surah_awal` | `INT` | FK -> `surah(nomor)`, NOT NULL | Nomor surah mulai setoran |
| 7 | `ayat_awal` | `INT` | NOT NULL | Nomor ayat mulai setoran |
| 8 | `surah_akhir` | `INT` | FK -> `surah(nomor)`, NOT NULL | Nomor surah akhir setoran |
| 9 | `ayat_akhir` | `INT` | NOT NULL | Nomor ayat akhir setoran |
| 10 | `jumlah_ayat` | `INT` | NOT NULL | Total ayat yang disetorkan |
| 11 | `nilai_kelancaran` | `INT` | NOT NULL, DEFAULT 80 | Skor aspek kelancaran (0-100) |
| 12 | `nilai_tajwid` | `INT` | NOT NULL, DEFAULT 80 | Skor aspek tajwid (0-100) |
| 13 | `nilai_makhraj` | `INT` | NOT NULL, DEFAULT 80 | Skor aspek makhraj (0-100) |
| 14 | `nilai_rata_rata` | `FLOAT` | NOT NULL, DEFAULT 80.0 | Nilai rata-rata ketiga aspek |
| 15 | `predikat` | `VARCHAR(30)` | NOT NULL, DEFAULT 'Jayyid Jiddan' | Predikat otomatis berdasarkan nilai |
| 16 | `jumlah_kesalahan` | `INT` | DEFAULT 0 | Jumlah kesalahan bacaan saat setoran |
| 17 | `status` | `ENUM('LULUS','ULANG')` | NOT NULL, DEFAULT 'LULUS' | Status kelulusan setoran |
| 18 | `catatan` | `TEXT` | NULL | Catatan evaluasi tajwid/makhraj dari ustadz |
| 19 | `dihapus_pada` | `DATETIME` | NULL | Penanda soft delete setoran |
| 20 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu pencatatan |
| 21 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu pembaruan terakhir |

## 11. Tabel `target`
Menyimpan target capaian hafalan periodik untuk santri maupun halaqah.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik target |
| 2 | `tipe` | `ENUM('SANTRI','HALAQAH')` | NOT NULL | Jenis subjek pemilik target |
| 3 | `subjek_id` | `INT` | NOT NULL | ID santri atau ID halaqah sesuai tipe |
| 4 | `periode_mulai` | `DATE` | NOT NULL | Tanggal mulai periode target |
| 5 | `periode_akhir` | `DATE` | NOT NULL | Tanggal batas akhir periode target |
| 6 | `target_ayat` | `INT` | DEFAULT 0 | Sasaran jumlah ayat |
| 7 | `target_halaman` | `INT` | DEFAULT 0 | Sasaran jumlah halaman mushaf |
| 8 | `target_juz` | `FLOAT` | DEFAULT 1.0 | Sasaran jumlah juz |
| 9 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu target dibuat |
| 10 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu target diperbarui |

## 12. Tabel `kehadiran`
Menyimpan data presensi kehadiran santri per tanggal dan sesi sholat wajib pada halaqah.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik presensi |
| 2 | `santri_id` | `INT` | FK -> `santri(id)`, NOT NULL | Santri yang dicatat kehadirannya |
| 3 | `halaqah_id` | `INT` | FK -> `halaqah(id)`, NOT NULL | Halaqah pelaksanaan sesi |
| 4 | `tanggal` | `DATE` | NOT NULL | Tanggal presensi |
| 5 | `sesi` | `VARCHAR(30)` | NOT NULL, DEFAULT 'Ba''da Subuh' | Sesi sholat wajib (Subuh/Dzuhur/Ashar/Maghrib/Isya) |
| 6 | `status` | `ENUM('HADIR','IZIN','SAKIT','ALPA')` | NOT NULL, DEFAULT 'HADIR' | Status kehadiran santri |
| 7 | `keterangan` | `VARCHAR(255)` | NULL | Catatan tambahan kehadiran |
| 8 | `dibuat_pada` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu data dibuat |
| 9 | `diperbarui_pada` | `DATETIME` | ON UPDATE CURRENT_TIMESTAMP | Waktu data diperbarui |

## 13. Tabel `log_aktivitas`
Menyimpan rekam jejak (audit trail) aktivitas perubahan data penting pada sistem.

| No | Nama Kolom | Tipe Data | Constraint | Keterangan |
| :-: | :--- | :--- | :--- | :--- |
| 1 | `id` | `INT` | PK, AUTO_INCREMENT | Identitas unik log |
| 2 | `pengguna_id` | `INT` | FK -> `pengguna(id)`, NULL | Pengguna yang melakukan aksi |
| 3 | `aksi` | `VARCHAR(50)` | NOT NULL | Jenis aksi (CREATE, UPDATE, DELETE, LOGIN) |
| 4 | `entitas` | `VARCHAR(50)` | NOT NULL | Nama tabel / entitas yang terdampak |
| 5 | `entitas_id` | `INT` | NULL | ID data pada entitas terdampak |
| 6 | `waktu` | `DATETIME` | DEFAULT CURRENT_TIMESTAMP | Waktu terjadinya aktivitas |
| 7 | `detail` | `TEXT` | NULL | Deskripsi rincian perubahan |
