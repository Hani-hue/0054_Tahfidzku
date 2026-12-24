const { Op } = require('sequelize');
const { Setoran, Santri, Ustadz, Surah, LogAktivitas } = require('../models');
const { getAuthorizedSantriIds, canAccessSantri } = require('../utils/accessControl');

// Helper kalkulasi predikat (BR-02)
const hitungPredikat = (rataRata) => {
  if (rataRata >= 90) return 'Mumtaz';
  if (rataRata >= 80) return 'Jayyid Jiddan';
  if (rataRata >= 70) return 'Jayyid';
  if (rataRata >= 60) return 'Maqbul';
  return 'Perlu Diulang';
};

// Helper validasi surah/ayat & hitung total ayat akurat (mendukung lintas >= 2 surah)
const hitungJumlahAyatDanValidasi = async (surahAwalRaw, ayatAwalRaw, surahAkhirRaw, ayatAkhirRaw) => {
  const sAwal = parseInt(surahAwalRaw, 10);
  const sAkhir = parseInt(surahAkhirRaw, 10);
  const aAwal = parseInt(ayatAwalRaw, 10);
  const aAkhir = parseInt(ayatAkhirRaw, 10);

  if (isNaN(sAwal) || isNaN(sAkhir) || isNaN(aAwal) || isNaN(aAkhir)) {
    return { error: 'Nomor surah dan ayat harus berupa angka yang valid' };
  }

  if (sAwal > sAkhir) {
    return { error: 'Surah awal tidak boleh lebih besar dari surah akhir' };
  }

  const surahsInRange = await Surah.findAll({
    where: { nomor: { [Op.between]: [sAwal, sAkhir] } },
    order: [['nomor', 'ASC']]
  });

  const surahAwalRef = surahsInRange.find(s => s.nomor === sAwal);
  const surahAkhirRef = surahsInRange.find(s => s.nomor === sAkhir);

  if (!surahAwalRef || !surahAkhirRef) {
    return { error: 'Nomor Surah tidak valid (1-114)' };
  }

  if (aAwal < 1 || aAwal > surahAwalRef.jumlah_ayat) {
    return {
      error: `Ayat awal (${aAwal}) tidak valid untuk Surah ${surahAwalRef.nama_latin} (total ${surahAwalRef.jumlah_ayat} ayat)`
    };
  }

  if (aAkhir < 1 || aAkhir > surahAkhirRef.jumlah_ayat) {
    return {
      error: `Ayat akhir (${aAkhir}) tidak valid untuk Surah ${surahAkhirRef.nama_latin} (total ${surahAkhirRef.jumlah_ayat} ayat)`
    };
  }

  if (sAwal === sAkhir && aAwal > aAkhir) {
    return { error: 'Ayat awal tidak boleh lebih besar dari ayat akhir' };
  }

  let jumlahAyat = 0;
  if (sAwal === sAkhir) {
    jumlahAyat = (aAkhir - aAwal) + 1;
  } else {
    for (const ref of surahsInRange) {
      if (ref.nomor === sAwal) {
        jumlahAyat += (ref.jumlah_ayat - aAwal) + 1;
      } else if (ref.nomor === sAkhir) {
        jumlahAyat += aAkhir;
      } else {
        jumlahAyat += ref.jumlah_ayat;
      }
    }
  }

  return { sAwal, sAkhir, aAwal, aAkhir, jumlahAyat };
};

// CRUDS Setoran Hafalan
exports.getAllSetoran = async (req, res) => {
  try {
    const {
      santri_id,
      jenis,
      status,
      surah,
      tanggal_awal,
      tanggal_akhir,
      search = '',
      page = 1,
      limit = 20
    } = req.query;

    const offset = (Math.max(1, parseInt(page)) - 1) * parseInt(limit);
    let whereClause = { dihapus_pada: null }; // Exclude soft deleted

    // Filter hak akses peran (FR-16) tanpa bisa ditimpa query santri_id
    const allowedSantriIds = await getAuthorizedSantriIds(req.user);
    if (santri_id) {
      const requestedId = parseInt(santri_id, 10);
      if (isNaN(requestedId)) {
        return res.status(400).json({ success: false, message: 'Parameter santri_id tidak valid' });
      }
      if (allowedSantriIds !== null && !allowedSantriIds.includes(requestedId)) {
        return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat setoran santri ini' });
      }
      whereClause.santri_id = requestedId;
    } else if (allowedSantriIds !== null) {
      if (allowedSantriIds.length === 0) {
        return res.json({ success: true, total: 0, page: parseInt(page), totalPages: 0, data: [] });
      }
      whereClause.santri_id = { [Op.in]: allowedSantriIds };
    }
    if (jenis) whereClause.jenis = jenis;
    if (status) whereClause.status = status;
    if (surah) whereClause.surah_awal = surah;
    if (tanggal_awal && tanggal_akhir) {
      whereClause.tanggal = { [Op.between]: [tanggal_awal, tanggal_akhir] };
    } else if (tanggal_awal) {
      whereClause.tanggal = { [Op.gte]: tanggal_awal };
    }

    let santriWhere = {};
    if (search.trim()) {
      santriWhere[Op.or] = [
        { nama_lengkap: { [Op.like]: `%${search.trim()}%` } },
        { nis: { [Op.like]: `%${search.trim()}%` } }
      ];
    }

    const { count, rows } = await Setoran.findAndCountAll({
      where: whereClause,
      include: [
        {
          model: Santri,
          as: 'santri',
          where: santriWhere,
          attributes: ['id', 'nis', 'nama_lengkap', 'halaqah_id']
        },
        { model: Ustadz, as: 'ustadz', attributes: ['id', 'nama_lengkap'] },
        { model: Surah, as: 'surah_awal_ref', attributes: ['nomor', 'nama_latin', 'nama_arab', 'jumlah_ayat'] },
        { model: Surah, as: 'surah_akhir_ref', attributes: ['nomor', 'nama_latin', 'nama_arab', 'jumlah_ayat'] }
      ],
      order: [['tanggal', 'DESC'], ['id', 'DESC']],
      limit: parseInt(limit),
      offset
    });

    return res.json({
      success: true,
      total: count,
      page: parseInt(page),
      totalPages: Math.ceil(count / parseInt(limit)),
      data: rows
    });
  } catch (error) {
    console.error('getAllSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil riwayat setoran' });
  }
};

exports.getSetoranById = async (req, res) => {
  try {
    const { id } = req.params;
    const setoran = await Setoran.findOne({
      where: { id, dihapus_pada: null },
      include: [
        { model: Santri, as: 'santri' },
        { model: Ustadz, as: 'ustadz' },
        { model: Surah, as: 'surah_awal_ref' },
        { model: Surah, as: 'surah_akhir_ref' }
      ]
    });
    if (!setoran) {
      return res.status(404).json({ success: false, message: 'Data setoran tidak ditemukan' });
    }
    const allowed = await canAccessSantri(req.user, setoran.santri_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat setoran ini' });
    }
    return res.json({ success: true, data: setoran });
  } catch (error) {
    console.error('getSetoranById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail setoran' });
  }
};

exports.createSetoran = async (req, res) => {
  try {
    const {
      santri_id,
      tanggal,
      jenis,
      surah_awal,
      ayat_awal,
      surah_akhir,
      ayat_akhir,
      nilai_kelancaran = 80,
      nilai_tajwid = 80,
      nilai_makhraj = 80,
      jumlah_kesalahan = 0,
      status,
      catatan
    } = req.body;

    // Dapatkan ustadz_id dari pengguna login atau payload
    let ustadz_id = req.body.ustadz_id;
    if (req.user && req.user.role === 'USTADZ') {
      const ustadz = await Ustadz.findOne({ where: { pengguna_id: req.user.id } });
      if (ustadz) ustadz_id = ustadz.id;
    }

    if (!santri_id || !tanggal || !jenis || !surah_awal || !ayat_awal) {
      return res.status(400).json({ success: false, message: 'Data setoran belum lengkap' });
    }

    const allowed = await canAccessSantri(req.user, santri_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Santri bukan binaan halaqah Anda' });
    }

    const sAkhir = surah_akhir || surah_awal;
    const aAkhir = ayat_akhir || ayat_awal;

    // Validasi surah, ayat & hitung jumlah ayat akurat lintas surah (FR-23)
    const hasilValidasi = await hitungJumlahAyatDanValidasi(surah_awal, ayat_awal, sAkhir, aAkhir);
    if (hasilValidasi.error) {
      return res.status(400).json({ success: false, message: hasilValidasi.error });
    }
    const { sAwal: validSAwal, sAkhir: validSAkhir, aAwal: validAAwal, aAkhir: validAAkhir, jumlahAyat } = hasilValidasi;

    // Hitung nilai rata-rata dan predikat (FR-24, BR-02)
    const rataRata = Math.round(((parseFloat(nilai_kelancaran) + parseFloat(nilai_tajwid) + parseFloat(nilai_makhraj)) / 3) * 10) / 10;
    const predikatOtomatis = hitungPredikat(rataRata);
    const statusFinal = status || (rataRata >= 60 ? 'LULUS' : 'ULANG');

    const newSetoran = await Setoran.create({
      santri_id,
      ustadz_id: ustadz_id || 1,
      tanggal,
      jenis,
      surah_awal: validSAwal,
      ayat_awal: validAAwal,
      surah_akhir: validSAkhir,
      ayat_akhir: validAAkhir,
      jumlah_ayat: jumlahAyat,
      nilai_kelancaran,
      nilai_tajwid,
      nilai_makhraj,
      nilai_rata_rata: rataRata,
      predikat: predikatOtomatis,
      jumlah_kesalahan: jumlah_kesalahan || 0,
      status: statusFinal,
      catatan: catatan || ''
    });

    // Catat audit log (NFR-11, NFR-13)
    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'CREATE',
      entitas: 'Setoran',
      entitas_id: newSetoran.id,
      detail: `Input setoran ${jenis} untuk santri_id ${santri_id}: Surah ${surah_awal}:${ayat_awal}-${aAkhir}`
    });

    return res.status(201).json({
      success: true,
      message: 'Setoran hafalan berhasil dicatat',
      data: newSetoran
    });
  } catch (error) {
    console.error('createSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencatat setoran' });
  }
};

exports.updateSetoran = async (req, res) => {
  try {
    const { id } = req.params;
    const setoran = await Setoran.findOne({ where: { id, dihapus_pada: null } });
    if (!setoran) {
      return res.status(404).json({ success: false, message: 'Data setoran tidak ditemukan' });
    }
    const allowed = await canAccessSantri(req.user, setoran.santri_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak mengubah setoran ini' });
    }

    const {
      tanggal,
      jenis,
      surah_awal,
      ayat_awal,
      surah_akhir,
      ayat_akhir,
      nilai_kelancaran,
      nilai_tajwid,
      nilai_makhraj,
      jumlah_kesalahan,
      status,
      catatan
    } = req.body;

    const newSurahAwal = surah_awal !== undefined ? parseInt(surah_awal) : setoran.surah_awal;
    const newSurahAkhir = surah_akhir !== undefined ? parseInt(surah_akhir) : (surah_awal !== undefined ? newSurahAwal : setoran.surah_akhir);
    const newAyatAwal = ayat_awal !== undefined ? parseInt(ayat_awal) : setoran.ayat_awal;
    const newAyatAkhir = ayat_akhir !== undefined ? parseInt(ayat_akhir) : setoran.ayat_akhir;

    let newJumlahAyat = setoran.jumlah_ayat;
    if (
      surah_awal !== undefined ||
      surah_akhir !== undefined ||
      ayat_awal !== undefined ||
      ayat_akhir !== undefined
    ) {
      const hasilValidasi = await hitungJumlahAyatDanValidasi(newSurahAwal, newAyatAwal, newSurahAkhir, newAyatAkhir);
      if (hasilValidasi.error) {
        return res.status(400).json({ success: false, message: hasilValidasi.error });
      }
      newJumlahAyat = hasilValidasi.jumlahAyat;
    }

    const k = nilai_kelancaran !== undefined ? parseFloat(nilai_kelancaran) : setoran.nilai_kelancaran;
    const t = nilai_tajwid !== undefined ? parseFloat(nilai_tajwid) : setoran.nilai_tajwid;
    const m = nilai_makhraj !== undefined ? parseFloat(nilai_makhraj) : setoran.nilai_makhraj;
    const rataRata = Math.round(((k + t + m) / 3) * 10) / 10;
    const predikat = hitungPredikat(rataRata);
    const statusFinal = status || (rataRata >= 60 ? 'LULUS' : 'ULANG');

    await setoran.update({
      tanggal: tanggal || setoran.tanggal,
      jenis: jenis || setoran.jenis,
      surah_awal: newSurahAwal,
      ayat_awal: newAyatAwal,
      surah_akhir: newSurahAkhir,
      ayat_akhir: newAyatAkhir,
      jumlah_ayat: newJumlahAyat,
      nilai_kelancaran: k,
      nilai_tajwid: t,
      nilai_makhraj: m,
      nilai_rata_rata: rataRata,
      predikat,
      jumlah_kesalahan: jumlah_kesalahan !== undefined ? jumlah_kesalahan : setoran.jumlah_kesalahan,
      status: statusFinal,
      catatan: catatan !== undefined ? catatan : setoran.catatan
    });

    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'UPDATE',
      entitas: 'Setoran',
      entitas_id: setoran.id,
      detail: `Ubah setoran id ${setoran.id}: ${setoran.jenis} Surah ${newSurahAwal}:${newAyatAwal}-${newAyatAkhir}`
    });

    return res.json({ success: true, message: 'Setoran berhasil diperbarui', data: setoran });
  } catch (error) {
    console.error('updateSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui setoran' });
  }
};

// Soft delete setoran (BR-05)
exports.deleteSetoran = async (req, res) => {
  try {
    const { id } = req.params;
    const setoran = await Setoran.findOne({ where: { id, dihapus_pada: null } });
    if (!setoran) {
      return res.status(404).json({ success: false, message: 'Data setoran tidak ditemukan' });
    }
    const allowed = await canAccessSantri(req.user, setoran.santri_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak mengubah setoran ini' });
    }

    await setoran.update({ dihapus_pada: new Date() });

    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'DELETE',
      entitas: 'Setoran',
      entitas_id: setoran.id,
      detail: `Soft delete setoran id ${setoran.id}`
    });

    return res.json({ success: true, message: 'Setoran berhasil dihapus (soft delete)' });
  } catch (error) {
    console.error('deleteSetoran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus setoran' });
  }
};
