# Dokumentasi REST API Tahfidzku v1.1

Aplikasi **Tahfidzku** menggunakan arsitektur backend REST API berbasis **Node.js + Express.js** dengan database relasional **MySQL** (diakses melalui Sequelize ORM). Seluruh endpoint menggunakan format pertukaran data JSON dan sistem otentikasi stateless menggunakan **JWT (JSON Web Token)**.

---

## 1. Konvensi Umum API

- **Base URL:** `http://localhost:5000/api` (atau `http://10.0.2.2:5000/api` untuk Android Emulator)
- **Format Respons:**
```json
{
  "success": true,
  "message": "Deskripsi pesan status",
  "data": { ... }
}
```
- **Format Header Otorisasi:**
```http
Authorization: Bearer <access_token>
```
- **Durasi Token:**
  - `accessToken`: 15 Menit
  - `refreshToken`: 7 Hari

---

## 2. Ringkasan Endpoint

### A. Autentikasi (`/api/auth`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| POST | `/api/auth/login` | Publik | Login pengguna (Admin, Ustadz, Santri, Wali) |
| POST | `/api/auth/register-wali` | Publik | Registrasi mandiri akun Wali Santri (simpan refresh token atomik) |
| POST | `/api/auth/refresh` | Publik | Memperbarui Access Token menggunakan Refresh Token |
| POST | `/api/auth/logout` | Terotentikasi | Logout dan mencabut Refresh Token di database |
| PUT | `/api/auth/password` | Terotentikasi | Mengganti kata sandi pengguna aktif |

### B. Manajemen Santri (`/api/santri`) - [CRUDS #1]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/santri` | Terotentikasi (difilter RBAC) | Ambil daftar santri sesuai cakupan akses role |
| GET | `/api/santri/:id` | Terotentikasi (difilter RBAC) | Ambil detail satu santri sesuai hak akses |
| POST | `/api/santri` | Admin | Tambah data santri baru (otomatis buat akun) |
| PUT | `/api/santri/:id` | Admin | Perbarui data santri (sinkronisasi NIS & username) |
| DELETE | `/api/santri/:id` | Admin | Hapus data santri |
| POST | `/api/santri/import-csv` | Admin | Impor massal data santri melalui CSV |

### C. Manajemen Ustadz (`/api/ustadz`) - [CRUDS #2]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/ustadz` | Admin, Ustadz | Ambil daftar ustadz pembina |
| GET | `/api/ustadz/:id` | Admin, Ustadz | Ambil detail ustadz |
| POST | `/api/ustadz` | Admin | Tambah data ustadz baru (otomatis buat akun) |
| POST | `/api/ustadz/import-csv` | Admin | Impor massal data ustadz melalui CSV (sandi min. 8 karakter) |
| PUT | `/api/ustadz/:id` | Admin | Perbarui data ustadz (termasuk username) |
| DELETE | `/api/ustadz/:id` | Admin | Hapus data ustadz dan akun (transaksional) |

### D. Manajemen Halaqah (`/api/halaqah`) - [CRUDS #3]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/halaqah` | Terotentikasi (difilter RBAC) | Ambil daftar kelompok halaqah sesuai akses role |
| GET | `/api/halaqah/:id` | Terotentikasi (difilter RBAC) | Ambil detail halaqah & anggota sesuai hak akses |
| POST | `/api/halaqah` | Admin | Buat kelompok halaqah baru |
| PUT | `/api/halaqah/:id` | Admin | Perbarui nama/jadwal/ustadz/target juz halaqah |
| DELETE | `/api/halaqah/:id` | Admin | Hapus kelompok halaqah |
| POST | `/api/halaqah/:id/assign-santri` | Admin | Menempatkan santri ke dalam halaqah |

### E. Setoran Hafalan (`/api/setoran`) - [CRUDS #4]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/setoran` | Terotentikasi (difilter RBAC) | Ambil riwayat setoran (filter santri, tanggal, jenis, status, surah) |
| GET | `/api/setoran/:id` | Terotentikasi (difilter RBAC) | Ambil detail satu setoran hafalan |
| POST | `/api/setoran` | Admin, Ustadz (binaan) | Catat setoran hafalan baru (validasi & hitung ayat lintas surah akurat) |
| PUT | `/api/setoran/:id` | Admin, Ustadz (binaan) | Perbarui/koreksi setoran dan hitung ulang predikat |
| DELETE | `/api/setoran/:id` | Admin, Ustadz (binaan) | Soft delete riwayat setoran |

### F. Target Hafalan (`/api/target`) - [CRUDS #5]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/target` | Terotentikasi (difilter RBAC) | Ambil daftar target (filter tipe, subjek_id, search) |
| POST | `/api/target` | Admin, Ustadz (binaan) | Tetapkan target hafalan baru |
| PUT | `/api/target/:id` | Admin, Ustadz (binaan) | Perbarui target hafalan |
| DELETE | `/api/target/:id` | Admin, Ustadz (binaan) | Hapus target hafalan |

### G. Presensi Kehadiran (`/api/kehadiran`) - [CRUDS #6]
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/kehadiran` | Terotentikasi (difilter RBAC) | Ambil data kehadiran (filter santri, halaqah, tanggal, sesi) |
| GET | `/api/kehadiran/rekap` | Terotentikasi (difilter RBAC) | Ambil rekapitulasi Hadir/Izin/Sakit/Alpa |
| POST | `/api/kehadiran` | Admin, Ustadz (binaan) | Input presensi tunggal per sesi sholat wajib (upsert) |
| POST | `/api/kehadiran/batch` | Admin, Ustadz (binaan) | Input presensi batch satu halaqah per sesi sholat wajib |
| PUT | `/api/kehadiran/:id` | Admin, Ustadz (binaan) | Koreksi status kehadiran santri |
| DELETE | `/api/kehadiran/:id` | Admin, Ustadz (binaan) | Hapus data presensi |

### H. Progres & Peta Hafalan (`/api/progress`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/progress/santri/:id` | Terotentikasi (difilter RBAC) | Rekap progres & Peta 30 Juz santri (mendukung lintas surah) |
| GET | `/api/progress/halaqah/:id/target-rekap` | Terotentikasi (difilter RBAC) | Monitoring agregat kemajuan hafalan halaqah |
| GET | `/api/progress/perlu-perhatian` | Admin, Ustadz | Daftar santri yang belum menyetor >= `batas_hari` (default 7) |

### I. Laporan (`/api/laporan`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/laporan` | Terotentikasi (difilter RBAC) | Data laporan santri/halaqah untuk ekspor Rapor PDF & CSV lokal |

### J. Kode Undangan Wali Santri (`/api/kode-undangan`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/kode-undangan` | Admin | Pantau status kode undangan santri |
| POST | `/api/kode-undangan` | Admin | Buat kode undangan baru (`santri_id`, `masa_berlaku_hari`: 1–365) |
| DELETE | `/api/kode-undangan/:id` | Admin | Cabut (revoke) kode undangan |
| POST | `/api/kode-undangan/tambah-anak` | Wali | Klaim kode undangan untuk menautkan anak tambahan |

### K. Manajemen Pengguna (`/api/pengguna`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/pengguna` | Admin | Daftar akun pengguna (opsional filter `?role=`) |
| POST | `/api/pengguna/:id/reset-sandi` | Admin | Reset kata sandi pengguna ke sandi sementara |
| PUT | `/api/pengguna/:id/status` | Admin | Ubah status akun (`AKTIF` / `NONAKTIF`) |

### L. Referensi Surah Al-Qur'an (`/api/surah`)
| Method | Endpoint | Hak Akses | Deskripsi |
|---|---|---|---|
| GET | `/api/surah` | Terotentikasi | Daftar lengkap 114 Surah Al-Qur'an beserta jumlah ayat |
| GET | `/api/surah/:nomor` | Terotentikasi | Detail satu surah berdasarkan nomor urut (1–114) |
