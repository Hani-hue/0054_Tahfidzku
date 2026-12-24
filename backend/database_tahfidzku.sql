-- Skrip Basis Data MySQL Tahfidzku
-- Proyek Akhir Pengembangan Aplikasi Mobile (PAM) 2026
-- Sesuai SRS v1.1 & Pedoman PAM 2026 (Room dilarang, MySQL wajib)

CREATE DATABASE IF NOT EXISTS `tahfidzku_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `tahfidzku_db`;

-- 1. Tabel Pengguna (User)
CREATE TABLE IF NOT EXISTS `pengguna` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password_hash` VARCHAR(255) NOT NULL,
  `role` ENUM('ADMIN', 'USTADZ', 'SANTRI', 'WALI') NOT NULL DEFAULT 'SANTRI',
  `nama_tampil` VARCHAR(100) NOT NULL,
  `status` ENUM('AKTIF', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
  `wajib_ganti_sandi` BOOLEAN DEFAULT FALSE,
  `percobaan_gagal` INT DEFAULT 0,
  `terkunci_hingga` DATETIME NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Tabel Ustadz
CREATE TABLE IF NOT EXISTS `ustadz` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `pengguna_id` INT NULL,
  `nama_lengkap` VARCHAR(100) NOT NULL,
  `kontak` VARCHAR(30) NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Tabel Halaqah
CREATE TABLE IF NOT EXISTS `halaqah` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `nama` VARCHAR(100) NOT NULL,
  `ustadz_id` INT NULL,
  `tahun_ajaran` VARCHAR(20) NOT NULL DEFAULT '2026/2027',
  `jadwal` VARCHAR(100) NULL,
  `target_juz` VARCHAR(255) NULL,
  `target_deadline` DATE NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`ustadz_id`) REFERENCES `ustadz`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Tabel Santri
CREATE TABLE IF NOT EXISTS `santri` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `pengguna_id` INT NULL,
  `nis` VARCHAR(30) NOT NULL UNIQUE,
  `nama_lengkap` VARCHAR(100) NOT NULL,
  `tanggal_lahir` DATE NULL,
  `angkatan` VARCHAR(20) NULL,
  `halaqah_id` INT NULL,
  `nama_wali` VARCHAR(100) NULL,
  `kontak_wali` VARCHAR(30) NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna`(`id`) ON DELETE SET NULL,
  FOREIGN KEY (`halaqah_id`) REFERENCES `halaqah`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Tabel Wali
CREATE TABLE IF NOT EXISTS `wali` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `pengguna_id` INT NULL,
  `nama_lengkap` VARCHAR(100) NOT NULL,
  `kontak` VARCHAR(30) NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Tabel WaliSantri (Relasi Many to Many)
CREATE TABLE IF NOT EXISTS `wali_santri` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `wali_id` INT NOT NULL,
  `santri_id` INT NOT NULL,
  `hubungan` VARCHAR(50) DEFAULT 'Orang Tua',
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`wali_id`) REFERENCES `wali`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`santri_id`) REFERENCES `santri`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Tabel KodeUndangan
CREATE TABLE IF NOT EXISTS `kode_undangan` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `kode` VARCHAR(32) NOT NULL UNIQUE,
  `santri_id` INT NOT NULL,
  `dibuat_oleh` INT NULL,
  `berlaku_hingga` DATETIME NOT NULL,
  `status` ENUM('AKTIF', 'TERPAKAI', 'DICABUT') NOT NULL DEFAULT 'AKTIF',
  `dipakai_oleh` INT NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`santri_id`) REFERENCES `santri`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`dibuat_oleh`) REFERENCES `pengguna`(`id`) ON DELETE SET NULL,
  FOREIGN KEY (`dipakai_oleh`) REFERENCES `wali`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Tabel RefreshToken
CREATE TABLE IF NOT EXISTS `refresh_token` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `pengguna_id` INT NOT NULL,
  `token_hash` VARCHAR(255) NOT NULL,
  `berlaku_hingga` DATETIME NOT NULL,
  `dicabut` BOOLEAN DEFAULT FALSE,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. Tabel Surah (Referensi 114 Surah Al-Qur'an)
CREATE TABLE IF NOT EXISTS `surah` (
  `nomor` INT PRIMARY KEY,
  `nama_arab` VARCHAR(100) NOT NULL,
  `nama_latin` VARCHAR(100) NOT NULL,
  `jumlah_ayat` INT NOT NULL,
  `juz_awal` INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. Tabel Setoran
CREATE TABLE IF NOT EXISTS `setoran` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `santri_id` INT NOT NULL,
  `ustadz_id` INT NOT NULL,
  `tanggal` DATE NOT NULL,
  `jenis` ENUM('ZIYADAH', 'SABQI', 'MANZIL') NOT NULL,
  `surah_awal` INT NOT NULL,
  `ayat_awal` INT NOT NULL,
  `surah_akhir` INT NOT NULL,
  `ayat_akhir` INT NOT NULL,
  `jumlah_ayat` INT NOT NULL,
  `nilai_kelancaran` INT NOT NULL DEFAULT 80,
  `nilai_tajwid` INT NOT NULL DEFAULT 80,
  `nilai_makhraj` INT NOT NULL DEFAULT 80,
  `nilai_rata_rata` FLOAT NOT NULL DEFAULT 80.0,
  `predikat` VARCHAR(30) NOT NULL DEFAULT 'Jayyid Jiddan',
  `jumlah_kesalahan` INT DEFAULT 0,
  `status` ENUM('LULUS', 'ULANG') NOT NULL DEFAULT 'LULUS',
  `catatan` TEXT NULL,
  `dihapus_pada` DATETIME NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`santri_id`) REFERENCES `santri`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`ustadz_id`) REFERENCES `ustadz`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`surah_awal`) REFERENCES `surah`(`nomor`),
  FOREIGN KEY (`surah_akhir`) REFERENCES `surah`(`nomor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. Tabel Target
CREATE TABLE IF NOT EXISTS `target` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `tipe` ENUM('SANTRI', 'HALAQAH') NOT NULL,
  `subjek_id` INT NOT NULL,
  `periode_mulai` DATE NOT NULL,
  `periode_akhir` DATE NOT NULL,
  `target_ayat` INT DEFAULT 0,
  `target_halaman` INT DEFAULT 0,
  `target_juz` FLOAT DEFAULT 1.0,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 12. Tabel Kehadiran
CREATE TABLE IF NOT EXISTS `kehadiran` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `santri_id` INT NOT NULL,
  `halaqah_id` INT NOT NULL,
  `tanggal` DATE NOT NULL,
  `sesi` VARCHAR(30) NOT NULL DEFAULT 'Ba''da Subuh',
  `status` ENUM('HADIR', 'IZIN', 'SAKIT', 'ALPA') NOT NULL DEFAULT 'HADIR',
  `keterangan` VARCHAR(255) NULL,
  `dibuat_pada` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `diperbarui_pada` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`santri_id`) REFERENCES `santri`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`halaqah_id`) REFERENCES `halaqah`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 13. Tabel LogAktivitas (Audit Log)
CREATE TABLE IF NOT EXISTS `log_aktivitas` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `pengguna_id` INT NULL,
  `aksi` VARCHAR(50) NOT NULL,
  `entitas` VARCHAR(50) NOT NULL,
  `entitas_id` INT NULL,
  `waktu` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `detail` TEXT NULL,
  FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
