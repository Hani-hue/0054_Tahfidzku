const { Op } = require('sequelize');
const { Setoran, Santri, Surah, Halaqah } = require('../models');
const { getAuthorizedHalaqahIds, canAccessSantri, canAccessHalaqah } = require('../utils/accessControl');

// Data pemetaan ayat per juz untuk Al-Qur'an (30 Juz)
// Estimasi standar: ~200-240 ayat per juz
const TOTAL_AYAT_ALQURAN = 6236;
const TOTAL_HALAMAN_ALQURAN = 604;

// Helper bersama untuk memetakan seluruh ayat & surah unik yang sudah dihafal (termasuk lintas surah)
const buildMemorizedAyatData = (setoranLulus, surahs) => {
  const surahMap = new Map(surahs.map(su => [su.nomor, su]));
  const memorizedAyatMap = new Map(); // key: "surah:ayat"
  const surahSet = new Set();

  setoranLulus.forEach((s) => {
    if (s.surah_awal === s.surah_akhir) {
      surahSet.add(s.surah_awal);
      for (let a = s.ayat_awal; a <= s.ayat_akhir; a++) {
        memorizedAyatMap.set(`${s.surah_awal}:${a}`, true);
      }
      return;
    }

    if (s.surah_awal < s.surah_akhir) {
      for (let no = s.surah_awal; no <= s.surah_akhir; no++) {
        const ref = surahMap.get(no);
        if (!ref) continue;
        surahSet.add(no);

        const mulaiAyat = no === s.surah_awal ? s.ayat_awal : 1;
        const akhirAyat = no === s.surah_akhir ? s.ayat_akhir : ref.jumlah_ayat;
        for (let a = mulaiAyat; a <= akhirAyat; a++) {
          memorizedAyatMap.set(`${no}:${a}`, true);
        }
      }
    }
  });

  return { memorizedAyatMap, surahSet };
};

exports.getSantriProgress = async (req, res) => {
  try {
    const { id } = req.params; // santri_id
    const santri = await Santri.findByPk(id, {
      include: [{ model: Halaqah, as: 'halaqah' }]
    });
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Santri tidak ditemukan' });
    }

    const allowed = await canAccessSantri(req.user, santri.id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat progres santri ini' });
    }

    // Ambil semua setoran Ziyadah yang Lulus dan tidak dihapus (BR-01)
    const setoranLulus = await Setoran.findAll({
      where: {
        santri_id: id,
        jenis: 'ZIYADAH',
        status: 'LULUS',
        dihapus_pada: null
      },
      include: [
        { model: Surah, as: 'surah_awal_ref' },
        { model: Surah, as: 'surah_akhir_ref' }
      ],
      order: [['tanggal', 'ASC']]
    });

    const surahs = await Surah.findAll({ order: [['nomor', 'ASC']] });

    // Hitung himpunan ayat unik yang sudah dihafal (mencegah hitung ganda BR-01)
    const { memorizedAyatMap, surahSet } = buildMemorizedAyatData(setoranLulus, surahs);

    const totalAyatHafal = memorizedAyatMap.size;
    const totalSurahHafal = surahSet.size;
    const estimasiHalaman = Math.round((totalAyatHafal / TOTAL_AYAT_ALQURAN) * TOTAL_HALAMAN_ALQURAN * 10) / 10;
    const estimasiJuz = Math.round((totalAyatHafal / (TOTAL_AYAT_ALQURAN / 30)) * 10) / 10;

    // Hitung rata-rata nilai seluruh setoran
    const semuaSetoran = await Setoran.findAll({
      where: { santri_id: id, dihapus_pada: null }
    });
    const totalNilai = semuaSetoran.reduce((sum, item) => sum + (item.nilai_rata_rata || 0), 0);
    const rataRataNilai = semuaSetoran.length > 0 ? Math.round((totalNilai / semuaSetoran.length) * 10) / 10 : 0;

    // Visualisasi 30 Juz (FR-30, BR-03)
    // Standar 30 Juz Al-Qur'an: perkiraan proporsional juz
    const juzList = [];

    for (let j = 1; j <= 30; j++) {
      // Cari surah yang berada di juz j
      const surahsInJuz = surahs.filter(s => s.juz_awal === j);
      let juzAyatMemorized = 0;
      let totalJuzAyat = 0;

      surahsInJuz.forEach(s => {
        totalJuzAyat += s.jumlah_ayat;
        for (let a = 1; a <= s.jumlah_ayat; a++) {
          if (memorizedAyatMap.has(`${s.nomor}:${a}`)) {
            juzAyatMemorized++;
          }
        }
      });

      let statusJuz = 'BELUM';
      if (juzAyatMemorized > 0 && juzAyatMemorized >= (totalJuzAyat || 200)) {
        statusJuz = 'SUDAH';
      } else if (juzAyatMemorized > 0) {
        statusJuz = 'SEDANG';
      }

      juzList.push({
        juz: j,
        status: statusJuz, // BELUM, SEDANG, SUDAH
        ayat_terhafal: juzAyatMemorized,
        total_ayat: totalJuzAyat || 200
      });
    }

    // Riwayat per bulan (FR-31)
    const monthlyMap = {};
    setoranLulus.forEach(s => {
      const monthKey = s.tanggal.slice(0, 7); // YYYY-MM
      if (!monthlyMap[monthKey]) {
        monthlyMap[monthKey] = { bulan: monthKey, total_ayat: 0, setoran_count: 0 };
      }
      monthlyMap[monthKey].total_ayat += s.jumlah_ayat;
      monthlyMap[monthKey].setoran_count += 1;
    });
    const grafikPerkembangan = Object.values(monthlyMap);

    return res.json({
      success: true,
      data: {
        santri: {
          id: santri.id,
          nama: santri.nama_lengkap,
          nis: santri.nis,
          halaqah: santri.halaqah ? santri.halaqah.nama : '-'
        },
        ringkasan: {
          total_juz: estimasiJuz,
          total_surah: totalSurahHafal,
          total_ayat: totalAyatHafal,
          total_halaman: estimasiHalaman,
          rata_rata_nilai: rataRataNilai,
          total_setoran: semuaSetoran.length
        },
        peta_30_juz: juzList,
        grafik_perkembangan: grafikPerkembangan
      }
    });
  } catch (error) {
    console.error('getSantriProgress error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil progres santri' });
  }
};

// Santri yang belum setor lebih dari N hari (FR-25, FR-33)
exports.getSantriPerluPerhatian = async (req, res) => {
  try {
    const { halaqah_id, batas_hari = 7 } = req.query;
    const thresholdDate = new Date();
    thresholdDate.setDate(thresholdDate.getDate() - parseInt(batas_hari));

    let santriWhere = {};
    const allowedHalaqahIds = await getAuthorizedHalaqahIds(req.user);
    if (halaqah_id) {
      const requestedId = parseInt(halaqah_id, 10);
      if (isNaN(requestedId)) {
        return res.status(400).json({ success: false, message: 'Parameter halaqah_id tidak valid' });
      }
      if (allowedHalaqahIds !== null && !allowedHalaqahIds.includes(requestedId)) {
        return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak membimbing halaqah ini' });
      }
      santriWhere.halaqah_id = requestedId;
    } else if (allowedHalaqahIds !== null) {
      if (allowedHalaqahIds.length === 0) {
        return res.json({ success: true, batas_hari: parseInt(batas_hari), total: 0, data: [] });
      }
      santriWhere.halaqah_id = { [Op.in]: allowedHalaqahIds };
    }

    const santriList = await Santri.findAll({
      where: santriWhere,
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama'] }
      ]
    });

    const hasil = [];
    for (const s of santriList) {
      const lastSetoran = await Setoran.findOne({
        where: { santri_id: s.id, dihapus_pada: null },
        order: [['tanggal', 'DESC']]
      });

      let hariTerakhir = null;
      let perluPerhatian = false;

      if (!lastSetoran) {
        perluPerhatian = true;
        hariTerakhir = 999;
      } else {
        const diffTime = Math.abs(new Date() - new Date(lastSetoran.tanggal));
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
        hariTerakhir = diffDays;
        if (diffDays >= parseInt(batas_hari)) {
          perluPerhatian = true;
        }
      }

      if (perluPerhatian) {
        hasil.push({
          santri_id: s.id,
          nis: s.nis,
          nama: s.nama_lengkap,
          halaqah: s.halaqah ? s.halaqah.nama : '-',
          hari_tanpa_setoran: hariTerakhir === 999 ? 'Belum pernah setor' : `${hariTerakhir} hari`,
          tanggal_terakhir: lastSetoran ? lastSetoran.tanggal : '-'
        });
      }
    }

    return res.json({ success: true, batas_hari: parseInt(batas_hari), total: hasil.length, data: hasil });
  } catch (error) {
    console.error('getSantriPerluPerhatian error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memuat santri perlu perhatian' });
  }
};

// Rekap Progres Halaqah berdasarkan Target Juz (Agregat + Rincian Per Juz + Tabel Santri)
exports.getHalaqahProgressReport = async (req, res) => {
  try {
    const { id } = req.params; // halaqah_id
    const halaqah = await Halaqah.findByPk(id, {
      include: [
        { model: Santri, as: 'santri' }
      ]
    });

    if (!halaqah) {
      return res.status(404).json({ success: false, message: 'Halaqah tidak ditemukan' });
    }

    const allowed = await canAccessHalaqah(req.user, halaqah.id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat rekap halaqah ini' });
    }

    const targetJuzList = halaqah.target_juz
      ? halaqah.target_juz.split(',').map(j => parseInt(j.trim())).filter(j => !isNaN(j))
      : [30]; // default juz 30

    const santriList = halaqah.santri || [];
    const surahs = await Surah.findAll({ order: [['nomor', 'ASC']] });

    // Rincian capaian per santri
    const santriReport = [];
    const juzBreakdownMap = {}; // juz -> { totalSelesai, totalSantri }
    targetJuzList.forEach(j => {
      juzBreakdownMap[j] = { juz: j, santri_selesai: 0, santri_proses: 0, santri_belum: 0 };
    });

    for (const s of santriList) {
      const setoranLulus = await Setoran.findAll({
        where: {
          santri_id: s.id,
          jenis: 'ZIYADAH',
          status: 'LULUS',
          dihapus_pada: null
        }
      });

      const { memorizedAyatMap } = buildMemorizedAyatData(setoranLulus, surahs);

      // Evaluasi per target juz
      let juzSelesaiCount = 0;
      const statusPerJuz = [];

      for (const j of targetJuzList) {
        const surahsInJuz = surahs.filter(su => su.juz_awal === j);
        let juzAyatMemorized = 0;
        let totalJuzAyat = 0;

        surahsInJuz.forEach(su => {
          totalJuzAyat += su.jumlah_ayat;
          for (let a = 1; a <= su.jumlah_ayat; a++) {
            if (memorizedAyatMap.has(`${su.nomor}:${a}`)) juzAyatMemorized++;
          }
        });

        const targetAyatTotal = totalJuzAyat || 200;
        let st = 'BELUM';
        if (juzAyatMemorized >= targetAyatTotal) {
          st = 'KHATAM';
          juzSelesaiCount++;
          if (juzBreakdownMap[j]) juzBreakdownMap[j].santri_selesai++;
        } else if (juzAyatMemorized > 0) {
          st = 'SEDANG';
          if (juzBreakdownMap[j]) juzBreakdownMap[j].santri_proses++;
        } else {
          if (juzBreakdownMap[j]) juzBreakdownMap[j].santri_belum++;
        }

        statusPerJuz.push({
          juz: j,
          status: st,
          ayat_terhafal: juzAyatMemorized,
          total_ayat: targetAyatTotal,
          persen: Math.min(100, Math.round((juzAyatMemorized / targetAyatTotal) * 100))
        });
      }

      const persenKeseluruhan = targetJuzList.length > 0
        ? Math.round((juzSelesaiCount / targetJuzList.length) * 100)
        : 0;

      santriReport.push({
        santri_id: s.id,
        nis: s.nis,
        nama: s.nama_lengkap,
        juz_selesai_count: juzSelesaiCount,
        total_target_juz: targetJuzList.length,
        persen_keseluruhan: persenKeseluruhan,
        butuh_pendampingan: persenKeseluruhan < 40,
        status_per_juz: statusPerJuz
      });
    }

    // Hitung rata-rata agregat halaqah
    const totalSantri = santriList.length;
    const rataRataCapaian = totalSantri > 0
      ? Math.round(santriReport.reduce((acc, curr) => acc + curr.persen_keseluruhan, 0) / totalSantri)
      : 0;

    const santriKhatamSemua = santriReport.filter(sr => sr.juz_selesai_count === targetJuzList.length).length;
    const santriPerluPendampingan = santriReport.filter(sr => sr.butuh_pendampingan).length;

    return res.json({
      success: true,
      data: {
        halaqah: {
          id: halaqah.id,
          nama: halaqah.nama,
          target_juz: halaqah.target_juz || '30',
          target_deadline: halaqah.target_deadline,
          total_santri: totalSantri
        },
        agregat: {
          rata_rata_persen: rataRataCapaian,
          santri_khatam_semua: santriKhatamSemua,
          santri_perlu_pendampingan: santriPerluPendampingan
        },
        progress_per_juz: Object.values(juzBreakdownMap).map(jb => ({
          ...jb,
          persen_lulus: totalSantri > 0 ? Math.round((jb.santri_selesai / totalSantri) * 100) : 0
        })),
        santri: santriReport
      }
    });
  } catch (error) {
    console.error('getHalaqahProgressReport error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memuat rekap progres halaqah' });
  }
};
