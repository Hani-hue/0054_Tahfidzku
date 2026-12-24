const bcrypt = require('bcrypt');
const mysql = require('mysql2/promise');
require('dotenv').config();

const {
  sequelize,
  User,
  Santri,
  Ustadz,
  Halaqah,
  Wali,
  WaliSantri,
  KodeUndangan,
  Surah,
  Setoran,
  Target,
  Kehadiran
} = require('./models');
const surahList = require('./data/surahData');

async function ensureDatabaseExists() {
  const dbName = process.env.DB_NAME || 'tahfidzku_db';
  const host = process.env.DB_HOST || '127.0.0.1';
  const port = process.env.DB_PORT || 3306;
  const user = process.env.DB_USER || 'root';
  const password = process.env.DB_PASS || '';

  try {
    const connection = await mysql.createConnection({ host, port, user, password });
    await connection.query(`CREATE DATABASE IF NOT EXISTS \`${dbName}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`);
    await connection.end();
    console.log(`✅ Basis data '${dbName}' siap digunakan.`);
  } catch (err) {
    console.warn(`⚠️ Peringatan saat membuat database '${dbName}':`, err.message);
  }
}

async function seedDatabase() {
  try {
    await ensureDatabaseExists();

    console.log('🔄 Menghubungkan ke basis data MySQL...');
    await sequelize.authenticate();
    console.log('✅ Koneksi MySQL berhasil.');

    // Sinkronkan model dengan tabel
    await sequelize.sync({ alter: true });
    console.log('✅ Tabel basis data berhasil disinkronisasi.');

    // 1. Seed 114 Surah Al-Qur'an (FR-17)
    const surahCount = await Surah.count();
    if (surahCount === 0) {
      console.log('📖 Mengisi data 114 Surah Al-Qur\'an...');
      await Surah.bulkCreate(surahList);
      console.log('✅ 114 Surah berhasil di-seed.');
    } else {
      console.log(`ℹ️ Data Surah sudah ada (${surahCount} surah).`);
    }

    // 2. Seed Akun Default Admin (FR-06)
    const adminExist = await User.findOne({ where: { username: 'admin' } });
    let adminUser;
    if (!adminExist) {
      console.log('👤 Membuat akun default Admin...');
      const adminPassHash = await bcrypt.hash('admin1234', 10);
      adminUser = await User.create({
        username: 'admin',
        password_hash: adminPassHash,
        role: 'ADMIN',
        nama_tampil: 'Ustadz Pengelola (Admin)',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      console.log('✅ Akun Admin berhasil dibuat (username: admin, pass: admin1234).');
    } else {
      adminUser = adminExist;
    }

    // 3. Seed Ustadz & Akun (FR-07)
    let u1 = await Ustadz.findOne({ where: { nama_lengkap: 'Ustadz Ahmad Fauzi, S.Pd.I' } });
    if (!u1) {
      const ustadzPass = await bcrypt.hash('ustadz1234', 10);
      const userU1 = await User.create({
        username: 'ustadz_ahmad',
        password_hash: ustadzPass,
        role: 'USTADZ',
        nama_tampil: 'Ustadz Ahmad Fauzi',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      u1 = await Ustadz.create({
        pengguna_id: userU1.id,
        nama_lengkap: 'Ustadz Ahmad Fauzi, S.Pd.I',
        kontak: '081234567891'
      });
      console.log('✅ Ustadz Ahmad berhasil dibuat (username: ustadz_ahmad, pass: ustadz1234).');
    }

    let u2 = await Ustadz.findOne({ where: { nama_lengkap: 'Ustadz Hidayatullah, Lc' } });
    if (!u2) {
      const ustadzPass2 = await bcrypt.hash('ustadz1234', 10);
      const userU2 = await User.create({
        username: 'ustadz_hidayat',
        password_hash: ustadzPass2,
        role: 'USTADZ',
        nama_tampil: 'Ustadz Hidayatullah, Lc',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      u2 = await Ustadz.create({
        pengguna_id: userU2.id,
        nama_lengkap: 'Ustadz Hidayatullah, Lc',
        kontak: '081234567892'
      });
      console.log('✅ Ustadz Hidayatullah berhasil dibuat.');
    }

    // 4. Seed Halaqah (FR-20)
    let h1 = await Halaqah.findOne({ where: { nama: 'Halaqah Al-Fatihah (Takhassus)' } });
    if (!h1) {
      h1 = await Halaqah.create({
        nama: 'Halaqah Al-Fatihah (Takhassus)',
        ustadz_id: u1.id,
        tahun_ajaran: '2026/2027',
        jadwal: 'Ba\'da Subuh & Ba\'da Ashar',
        target_juz: '28,29,30',
        target_deadline: '2026-12-31'
      });
      console.log('✅ Halaqah Al-Fatihah dibuat.');
    } else {
      await h1.update({
        target_juz: h1.target_juz || '28,29,30',
        target_deadline: h1.target_deadline || '2026-12-31'
      });
    }

    let h2 = await Halaqah.findOne({ where: { nama: 'Halaqah Al-Ikhlas (Reguler)' } });
    if (!h2) {
      h2 = await Halaqah.create({
        nama: 'Halaqah Al-Ikhlas (Reguler)',
        ustadz_id: u2.id,
        tahun_ajaran: '2026/2027',
        jadwal: 'Ba\'da Maghrib & Ba\'da Isya',
        target_juz: '30',
        target_deadline: '2026-12-31'
      });
      console.log('✅ Halaqah Al-Ikhlas dibuat.');
    } else {
      await h2.update({
        target_juz: h2.target_juz || '30',
        target_deadline: h2.target_deadline || '2026-12-31'
      });
    }

    // 5. Seed 20 Santri TERDAFTAR Halaqah (NIS 2026001 - 2026020) + 20 Santri BELUM Halaqah (NIS 2026021 - 2026040)
    const defaultSantriPassHash = await bcrypt.hash('santri1234', 10);

    const dataSantriBerhalaqah = [
      // 10 Santri di Halaqah Al-Fatihah (Takhassus - Ustadz Ahmad, Target Juz 28,29,30)
      { nis: '2026001', nama: 'Muhammad Rizky', tgl: '2010-04-12', halaqah: h1, ustadz: u1, wali: 'Budi Santoso', kontak: '081398765432' },
      { nis: '2026002', nama: 'Aisyah Nur Rahma', tgl: '2011-08-20', halaqah: h1, ustadz: u1, wali: 'Rahmat Hidayat', kontak: '081398765433' },
      { nis: '2026003', nama: 'Fajar Pratama', tgl: '2010-11-05', halaqah: h1, ustadz: u1, wali: 'Bambang Supriyadi', kontak: '081398765434' },
      { nis: '2026004', nama: 'Nadia Azzahra', tgl: '2011-02-14', halaqah: h1, ustadz: u1, wali: 'Hendra Wijaya', kontak: '081398765435' },
      { nis: '2026005', nama: 'Zaidan Al-Farizi', tgl: '2010-06-28', halaqah: h1, ustadz: u1, wali: 'Slamet Riyadi', kontak: '081398765436' },
      { nis: '2026006', nama: 'Fatimah Az-Zahra', tgl: '2011-09-09', halaqah: h1, ustadz: u1, wali: 'Agus Salim', kontak: '081398765437' },
      { nis: '2026007', nama: 'Luqman Hakim', tgl: '2010-01-19', halaqah: h1, ustadz: u1, wali: 'Mulyono', kontak: '081398765438' },
      { nis: '2026008', nama: 'Hafshah Khairunnisa', tgl: '2011-05-03', halaqah: h1, ustadz: u1, wali: 'Surya Darma', kontak: '081398765439' },
      { nis: '2026009', nama: 'Ibrahim Al-Ghifari', tgl: '2010-10-22', halaqah: h1, ustadz: u1, wali: 'Dedi Kurniawan', kontak: '081398765440' },
      { nis: '2026010', nama: 'Salma Salsabila', tgl: '2011-12-01', halaqah: h1, ustadz: u1, wali: 'Taufik Ismail', kontak: '081398765441' },

      // 10 Santri di Halaqah Al-Ikhlas (Reguler - Ustadz Hidayat, Target Juz 30)
      { nis: '2026011', nama: 'Umar Abdul Aziz', tgl: '2010-03-17', halaqah: h2, ustadz: u2, wali: 'Arif Budiman', kontak: '081398765442' },
      { nis: '2026012', nama: 'Maryam Al-Adawiyah', tgl: '2011-07-25', halaqah: h2, ustadz: u2, wali: 'Yusuf Mansur', kontak: '081398765443' },
      { nis: '2026013', nama: 'Bilal Ramadhan', tgl: '2010-09-11', halaqah: h2, ustadz: u2, wali: 'Hasan Basri', kontak: '081398765444' },
      { nis: '2026014', nama: 'Khadijah Humaira', tgl: '2011-04-06', halaqah: h2, ustadz: u2, wali: 'Ridwan Kamil', kontak: '081398765445' },
      { nis: '2026015', nama: 'Sulaiman Al-Fatih', tgl: '2010-08-30', halaqah: h2, ustadz: u2, wali: 'Faisal Rahman', kontak: '081398765446' },
      { nis: '2026016', nama: 'Zainab Al-Kubra', tgl: '2011-11-15', halaqah: h2, ustadz: u2, wali: 'Ahmad Dahlan', kontak: '081398765447' },
      { nis: '2026017', nama: 'Hamzah Asadullah', tgl: '2010-05-21', halaqah: h2, ustadz: u2, wali: 'Wahyu Pratama', kontak: '081398765448' },
      { nis: '2026018', nama: 'Ruqayyah Azzahra', tgl: '2011-01-29', halaqah: h2, ustadz: u2, wali: 'Eko Prasetyo', kontak: '081398765449' },
      { nis: '2026019', nama: 'Yusuf Al-Qaradawi', tgl: '2010-07-08', halaqah: h2, ustadz: u2, wali: 'Joko Susilo', kontak: '081398765450' },
      { nis: '2026020', nama: 'Asma Binti Abu Bakar', tgl: '2011-10-18', halaqah: h2, ustadz: u2, wali: 'Imam Syafii', kontak: '081398765451' }
    ];

    const dataSantriBelumHalaqah = [
      { nis: '2026021', nama: 'Rafi Akbar Maulana', tgl: '2011-03-10', wali: 'Andi Wijaya', kontak: '081398765461' },
      { nis: '2026022', nama: 'Syifa Aulia Putri', tgl: '2011-06-14', wali: 'Bambang Hermawan', kontak: '081398765462' },
      { nis: '2026023', nama: 'Daffa Pratama Putra', tgl: '2010-12-22', wali: 'Cahyono', kontak: '081398765463' },
      { nis: '2026024', nama: 'Zahra Amelia', tgl: '2011-04-19', wali: 'Darmawan', kontak: '081398765464' },
      { nis: '2026025', nama: 'Naufal Zaki', tgl: '2010-09-04', wali: 'Edi Santoso', kontak: '081398765465' },
      { nis: '2026026', nama: 'Keyla Salsabila', tgl: '2011-08-27', wali: 'Fajar Nugroho', kontak: '081398765466' },
      { nis: '2026027', nama: 'Farhan Abdillah', tgl: '2010-02-11', wali: 'Gunawan', kontak: '081398765467' },
      { nis: '2026028', nama: 'Aulia Rahmawati', tgl: '2011-05-16', wali: 'Haris Munandar', kontak: '081398765468' },
      { nis: '2026029', nama: 'Rayhan Al-Kautsar', tgl: '2010-07-23', wali: 'Irfan Hakim', kontak: '081398765469' },
      { nis: '2026030', nama: 'Nabila Khansa', tgl: '2011-11-02', wali: 'Jamaludin', kontak: '081398765470' },
      { nis: '2026031', nama: 'Ilham Saputra', tgl: '2010-10-09', wali: 'Kurnia Sandi', kontak: '081398765471' },
      { nis: '2026032', nama: 'Meisya Putri Azzahra', tgl: '2011-01-13', wali: 'Lukmanul Hakim', kontak: '081398765472' },
      { nis: '2026033', nama: 'Azka Fadhilah', tgl: '2010-05-29', wali: 'Maman Abdurrahman', kontak: '081398765473' },
      { nis: '2026034', nama: 'Tsabita Qonita', tgl: '2011-09-18', wali: 'Nugroho', kontak: '081398765474' },
      { nis: '2026035', nama: 'Gibran Al-Mubarok', tgl: '2010-08-07', wali: 'Oki Setiawan', kontak: '081398765475' },
      { nis: '2026036', nama: 'Humaira Azzahra', tgl: '2011-02-26', wali: 'Purnomo', kontak: '081398765476' },
      { nis: '2026037', nama: 'Fathir Muhammad', tgl: '2010-04-03', wali: 'Qomarudin', kontak: '081398765477' },
      { nis: '2026038', nama: 'Kayla Nadira', tgl: '2011-07-11', wali: 'Rizaldy', kontak: '081398765478' },
      { nis: '2026039', nama: 'Haidar Ali', tgl: '2010-11-28', wali: 'Samsul Arifin', kontak: '081398765479' },
      { nis: '2026040', nama: 'Alifa Nurul Izzah', tgl: '2011-12-15', wali: 'Tri Widodo', kontak: '081398765480' }
    ];

    const createdBerhalaqah = [];
    for (const item of dataSantriBerhalaqah) {
      let santriRecord = await Santri.findOne({ where: { nis: item.nis } });
      if (!santriRecord) {
        let userRecord = await User.findOne({ where: { username: item.nis } });
        if (!userRecord) {
          userRecord = await User.create({
            username: item.nis,
            password_hash: defaultSantriPassHash,
            role: 'SANTRI',
            nama_tampil: item.nama,
            status: 'AKTIF',
            wajib_ganti_sandi: false
          });
        }
        santriRecord = await Santri.create({
          pengguna_id: userRecord.id,
          nis: item.nis,
          nama_lengkap: item.nama,
          tanggal_lahir: item.tgl,
          angkatan: '2026',
          halaqah_id: item.halaqah.id,
          nama_wali: item.wali,
          kontak_wali: item.kontak
        });
      }
      createdBerhalaqah.push({ santri: santriRecord, halaqah: item.halaqah, ustadz: item.ustadz });
    }
    console.log(`✅ 20 Santri terdaftar halaqah siap (${createdBerhalaqah.length} santri: 10 di Halaqah Al-Fatihah, 10 di Halaqah Al-Ikhlas).`);

    let unassignedCount = 0;
    for (const item of dataSantriBelumHalaqah) {
      let santriRecord = await Santri.findOne({ where: { nis: item.nis } });
      if (!santriRecord) {
        let userRecord = await User.findOne({ where: { username: item.nis } });
        if (!userRecord) {
          userRecord = await User.create({
            username: item.nis,
            password_hash: defaultSantriPassHash,
            role: 'SANTRI',
            nama_tampil: item.nama,
            status: 'AKTIF',
            wajib_ganti_sandi: false
          });
        }
        await Santri.create({
          pengguna_id: userRecord.id,
          nis: item.nis,
          nama_lengkap: item.nama,
          tanggal_lahir: item.tgl,
          angkatan: '2026',
          halaqah_id: null,
          nama_wali: item.wali,
          kontak_wali: item.kontak
        });
        unassignedCount++;
      }
    }
    console.log(`✅ 20 Santri belum tergabung halaqah siap (${unassignedCount} baru ditambahkan, NIS 2026021 - 2026040).`);

    const s1 = createdBerhalaqah[0].santri;
    const s2 = createdBerhalaqah[1].santri;

    // 6. Seed Wali & Hubungkan ke Santri (FR-10, FR-11)
    let w1 = await Wali.findOne({ where: { nama_lengkap: 'Budi Santoso' } });
    if (!w1) {
      const wPass = await bcrypt.hash('wali1234', 10);
      const userW1 = await User.create({
        username: 'wali_budi',
        password_hash: wPass,
        role: 'WALI',
        nama_tampil: 'Budi Santoso (Wali)',
        status: 'AKTIF',
        wajib_ganti_sandi: false
      });
      w1 = await Wali.create({
        pengguna_id: userW1.id,
        nama_lengkap: 'Budi Santoso',
        kontak: '081398765432'
      });
      await WaliSantri.findOrCreate({
        where: { wali_id: w1.id, santri_id: s1.id },
        defaults: { hubungan: 'Ayah Kandung' }
      });
      console.log('✅ Wali Budi Santoso dibuat (username: wali_budi, pass: wali1234).');
    }

    // 7. Seed Kode Undangan Aktif (FR-09)
    await KodeUndangan.findOrCreate({
      where: { kode: 'WALI-RZK2026' },
      defaults: {
        santri_id: s2.id,
        dibuat_oleh: adminUser.id,
        berlaku_hingga: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
        status: 'AKTIF'
      }
    });

    // 8. Seed Riwayat Setoran untuk SELURUH 20 Santri yang Terdaftar di Halaqah
    const surahJuz30Pool = [
      { nomor: 78, nama: 'An-Naba', maxAyat: 40 },
      { nomor: 79, nama: 'An-Naziat', maxAyat: 46 },
      { nomor: 80, nama: 'Abasa', maxAyat: 42 },
      { nomor: 81, nama: 'At-Takwir', maxAyat: 29 },
      { nomor: 82, nama: 'Al-Infitar', maxAyat: 19 },
      { nomor: 83, nama: 'Al-Mutaffifin', maxAyat: 36 },
      { nomor: 84, nama: 'Al-Insyiqaq', maxAyat: 25 },
      { nomor: 85, nama: 'Al-Buruj', maxAyat: 22 },
      { nomor: 86, nama: 'At-Tariq', maxAyat: 17 },
      { nomor: 87, nama: 'Al-Ala', maxAyat: 19 }
    ];

    const hitungPredikatSeed = (avg) => {
      if (avg >= 90) return 'Mumtaz';
      if (avg >= 80) return 'Jayyid Jiddan';
      if (avg >= 70) return 'Jayyid';
      if (avg >= 60) return 'Maqbul';
      return 'Perlu Diulang';
    };

    let totalSetoranBaru = 0;
    for (let idx = 0; idx < createdBerhalaqah.length; idx++) {
      const { santri, halaqah, ustadz } = createdBerhalaqah[idx];
      const existingCount = await Setoran.count({ where: { santri_id: santri.id } });
      if (existingCount === 0) {
        const refSurah = surahJuz30Pool[idx % surahJuz30Pool.length];
        const halfAyat = Math.max(5, Math.floor(refSurah.maxAyat / 2));

        // Skor variatif agar peringkat & statistik realistis
        const baseScore = 76 + ((idx * 3) % 20); // 76 - 95
        const k1 = Math.min(98, baseScore);
        const t1 = Math.min(98, baseScore - 1);
        const m1 = Math.min(98, baseScore + 1);
        const avg1 = Math.round(((k1 + t1 + m1) / 3) * 10) / 10;

        const k2 = Math.min(98, baseScore + 2);
        const t2 = Math.min(98, baseScore);
        const m2 = Math.min(98, baseScore + 1);
        const avg2 = Math.round(((k2 + t2 + m2) / 3) * 10) / 10;

        await Setoran.bulkCreate([
          {
            santri_id: santri.id,
            ustadz_id: ustadz.id,
            tanggal: '2026-11-28',
            jenis: 'ZIYADAH',
            surah_awal: refSurah.nomor,
            ayat_awal: 1,
            surah_akhir: refSurah.nomor,
            ayat_akhir: halfAyat,
            jumlah_ayat: halfAyat,
            nilai_kelancaran: k1,
            nilai_tajwid: t1,
            nilai_makhraj: m1,
            nilai_rata_rata: avg1,
            predikat: hitungPredikatSeed(avg1),
            jumlah_kesalahan: avg1 >= 90 ? 0 : 1,
            status: 'LULUS',
            catatan: `Ziyadah Surah ${refSurah.nama} ayat 1-${halfAyat} baik dan lancar`
          },
          {
            santri_id: santri.id,
            ustadz_id: ustadz.id,
            tanggal: '2026-12-01',
            jenis: 'ZIYADAH',
            surah_awal: refSurah.nomor,
            ayat_awal: halfAyat + 1,
            surah_akhir: refSurah.nomor,
            ayat_akhir: refSurah.maxAyat,
            jumlah_ayat: refSurah.maxAyat - halfAyat,
            nilai_kelancaran: k2,
            nilai_tajwid: t2,
            nilai_makhraj: m2,
            nilai_rata_rata: avg2,
            predikat: hitungPredikatSeed(avg2),
            jumlah_kesalahan: avg2 >= 90 ? 0 : 2,
            status: 'LULUS',
            catatan: `Lanjutan Surah ${refSurah.nama} tuntas, perhatikan panjang mad`
          },
          {
            santri_id: santri.id,
            ustadz_id: ustadz.id,
            tanggal: '2026-12-03',
            jenis: idx % 2 === 0 ? 'SABQI' : 'MANZIL',
            surah_awal: refSurah.nomor,
            ayat_awal: 1,
            surah_akhir: refSurah.nomor,
            ayat_akhir: refSurah.maxAyat,
            jumlah_ayat: refSurah.maxAyat,
            nilai_kelancaran: k2,
            nilai_tajwid: t2,
            nilai_makhraj: m2,
            nilai_rata_rata: avg2,
            predikat: hitungPredikatSeed(avg2),
            jumlah_kesalahan: 0,
            status: 'LULUS',
            catatan: `Muraja'ah Surah ${refSurah.nama} mutqin dan stabil`
          }
        ]);
        totalSetoranBaru += 3;
      }

      // 10. Seed Kehadiran untuk tiap santri yang terdaftar halaqah
      await Kehadiran.findOrCreate({
        where: { santri_id: santri.id, tanggal: '2026-12-03' },
        defaults: {
          halaqah_id: halaqah.id,
          status: idx % 7 === 0 ? 'IZIN' : 'HADIR',
          keterangan: idx % 7 === 0 ? 'Izin keperluan keluarga' : 'Hadir tepat waktu'
        }
      });
    }
    console.log(`✅ Riwayat setoran & kehadiran 20 santri halaqah siap (${totalSetoranBaru} setoran baru ditambahkan).`);

    // 9. Seed Target Hafalan (FR-34)
    await Target.findOrCreate({
      where: { tipe: 'SANTRI', subjek_id: s1.id },
      defaults: {
        periode_mulai: '2026-11-01',
        periode_akhir: '2026-12-31',
        target_ayat: 100,
        target_halaman: 5,
        target_juz: 0.5
      }
    });

    console.log('🎉 SEEDING SELESAI DENGAN SUKSES!');
    console.log('--------------------------------------------------');
    console.log('Ringkasan Data Santri:');
    console.log('- 20 Santri TERDAFTAR Halaqah (+ riwayat setoran): NIS 2026001 - 2026020');
    console.log('  • Halaqah Al-Fatihah (Ustadz Ahmad)  : NIS 2026001 - 2026010');
    console.log('  • Halaqah Al-Ikhlas  (Ustadz Hidayat): NIS 2026011 - 2026020');
    console.log('- 20 Santri BELUM Halaqah (siap di-assign Admin) : NIS 2026021 - 2026040');
    console.log('--------------------------------------------------');
    console.log('Kredensial Login Tersedia:');
    console.log('1. Admin   : username: admin          | pass: admin1234');
    console.log('2. Ustadz 1: username: ustadz_ahmad   | pass: ustadz1234');
    console.log('3. Ustadz 2: username: ustadz_hidayat | pass: ustadz1234');
    console.log('4. Santri  : username: 2026001..2026040 | pass: santri1234');
    console.log('5. Wali    : username: wali_budi      | pass: wali1234');
    console.log('6. Kode Reg: WALI-RZK2026 (Untuk pendaftaran wali baru)');
    console.log('--------------------------------------------------');
  } catch (error) {
    console.error('❌ Terjadi kesalahan saat seeding:', error);
  } finally {
    process.exit(0);
  }
}

seedDatabase();
