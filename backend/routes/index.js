/**
 * Pusat routing REST API kustom Tahfidzku (Express.js + MySQL/Sequelize).
 *
 * Kenapa membangun API sendiri (bukan hanya API publik)?
 * 1. API publik (misalnya API Qur'an) tidak punya data internal pesantren (santri, ustadz, halaqah,
 *    setoran, kehadiran, target, wali, maupun kode undangan) serta tidak punya sistem RBAC 4 role.
 * 2. Menjaga keamanan & privasi data: seluruh akses melewati autentikasi JWT dan pembatasan
 *    kepemilikan data (Admin, Ustadz, Santri, Wali) di server sebelum menyentuh database MySQL.
 * 3. Logika bisnis (validasi setoran lintas surah, kalkulasi progres 30 juz, skor/predikat,
 *    kode undangan sekali pakai, dan impor CSV) terpusat di backend agar konsisten.
 *
 * Data yang ditarik / dikelola melalui 12 grup endpoint di bawah ini:
 * - /auth           : login, refresh token JWT, logout, registrasi wali (kode undangan), ganti sandi
 * - /pengguna       : profil akun pengguna & data akun wali
 * - /santri         : data master santri & impor CSV
 * - /ustadz         : data master ustadz & impor CSV
 * - /halaqah        : data kelompok halaqah & pembagian ustadz/santri
 * - /setoran        : riwayat & pencatatan setoran hafalan (lintas surah, nilai, predikat)
 * - /target         : target hafalan santri & halaqah
 * - /kehadiran      : presensi harian / per sesi sholat wajib & rekap kehadiran
 * - /progress       : kalkulasi progres hafalan 30 juz & daftar santri perlu perhatian
 * - /laporan        : ringkasan laporan hafalan/kehadiran (Admin, Ustadz, Santri, Wali)
 * - /kode-undangan  : pembuatan & manajemen kode undangan unik untuk registrasi wali
 * - /surah          : data referensi 114 surah Al-Qur'an (nama, jumlah ayat, juz)
 */
const express = require('express');
const router = express.Router();

const authRoutes = require('./authRoutes');
const santriRoutes = require('./santriRoutes');
const ustadzRoutes = require('./ustadzRoutes');
const halaqahRoutes = require('./halaqahRoutes');
const setoranRoutes = require('./setoranRoutes');
const targetRoutes = require('./targetRoutes');
const kehadiranRoutes = require('./kehadiranRoutes');
const progressRoutes = require('./progressRoutes');
const laporanRoutes = require('./laporanRoutes');
const kodeUndanganRoutes = require('./kodeUndanganRoutes');
const penggunaRoutes = require('./penggunaRoutes');
const surahRoutes = require('./surahRoutes');

router.use('/auth', authRoutes);
router.use('/santri', santriRoutes);
router.use('/ustadz', ustadzRoutes);
router.use('/halaqah', halaqahRoutes);
router.use('/setoran', setoranRoutes);
router.use('/target', targetRoutes);
router.use('/kehadiran', kehadiranRoutes);
router.use('/progress', progressRoutes);
router.use('/laporan', laporanRoutes);
router.use('/kode-undangan', kodeUndanganRoutes);
router.use('/pengguna', penggunaRoutes);
router.use('/surah', surahRoutes);

module.exports = router;
