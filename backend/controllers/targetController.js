const { Op } = require('sequelize');
const { Target, Santri, Halaqah, Setoran } = require('../models');
const {
  getAuthorizedSantriIds,
  getAuthorizedHalaqahIds,
  canAccessSantri,
  canAccessHalaqah
} = require('../utils/accessControl');

// CRUDS Target Hafalan (FR-34, FR-35)
exports.getAllTarget = async (req, res) => {
  try {
    const { tipe, subjek_id, search = '' } = req.query;
    const allowedSantriIds = await getAuthorizedSantriIds(req.user);
    const allowedHalaqahIds = await getAuthorizedHalaqahIds(req.user);

    let whereClause = {};
    if (allowedSantriIds !== null || allowedHalaqahIds !== null) {
      const orConditions = [];
      if (!tipe || tipe === 'SANTRI') {
        if (allowedSantriIds.length > 0) {
          orConditions.push({ tipe: 'SANTRI', subjek_id: { [Op.in]: allowedSantriIds } });
        }
      }
      if (!tipe || tipe === 'HALAQAH') {
        if (allowedHalaqahIds.length > 0) {
          orConditions.push({ tipe: 'HALAQAH', subjek_id: { [Op.in]: allowedHalaqahIds } });
        }
      }

      if (subjek_id) {
        const reqSubjekId = parseInt(subjek_id, 10);
        if (isNaN(reqSubjekId)) {
          return res.status(400).json({ success: false, message: 'Parameter subjek_id tidak valid' });
        }
        const canAccess = tipe === 'HALAQAH'
          ? allowedHalaqahIds.includes(reqSubjekId)
          : tipe === 'SANTRI'
            ? allowedSantriIds.includes(reqSubjekId)
            : allowedSantriIds.includes(reqSubjekId) || allowedHalaqahIds.includes(reqSubjekId);
        if (!canAccess) {
          return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat target ini' });
        }
        whereClause.subjek_id = reqSubjekId;
        if (tipe) whereClause.tipe = tipe;
      } else {
        if (orConditions.length === 0) {
          return res.json({ success: true, data: [] });
        }
        whereClause = { [Op.or]: orConditions };
      }
    } else {
      if (tipe) whereClause.tipe = tipe;
      if (subjek_id) whereClause.subjek_id = subjek_id;
    }

    const targets = await Target.findAll({
      where: whereClause,
      order: [['periode_mulai', 'DESC']]
    });

    // Perkaya data dengan subjek (Santri/Halaqah) dan persentase capaian
    const hasil = await Promise.all(targets.map(async (t) => {
      let subjekNama = '';
      let capaianAyat = 0;

      if (t.tipe === 'SANTRI') {
        const s = await Santri.findByPk(t.subjek_id);
        if (s) subjekNama = s.nama_lengkap;

        // Hitung setoran ziyadah lulus dalam periode
        const setoranLulus = await Setoran.findAll({
          where: {
            santri_id: t.subjek_id,
            jenis: 'ZIYADAH',
            status: 'LULUS',
            dihapus_pada: null,
            tanggal: { [Op.between]: [t.periode_mulai, t.periode_akhir] }
          }
        });
        capaianAyat = setoranLulus.reduce((sum, item) => sum + item.jumlah_ayat, 0);
      } else {
        const h = await Halaqah.findByPk(t.subjek_id);
        if (h) subjekNama = h.nama;
      }

      const targetAyat = t.target_ayat || Math.round((t.target_juz || 1) * 200); // estimasi 200 ayat/juz
      const persentase = targetAyat > 0 ? Math.min(100, Math.round((capaianAyat / targetAyat) * 100)) : 0;
      let statusCapaian = 'Tertinggal';
      if (persentase >= 100) statusCapaian = 'Tercapai';
      else if (persentase >= 50) statusCapaian = 'Sesuai Jalur';

      return {
        ...t.toJSON(),
        subjek_nama: subjekNama,
        capaian_ayat: capaianAyat,
        persentase_capaian: persentase,
        status_capaian: statusCapaian
      };
    }));

    // Filter search by subjek_nama jika ada search query
    const filtered = search.trim()
      ? hasil.filter(item => item.subjek_nama.toLowerCase().includes(search.trim().toLowerCase()))
      : hasil;

    return res.json({ success: true, data: filtered });
  } catch (error) {
    console.error('getAllTarget error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data target hafalan' });
  }
};

exports.createTarget = async (req, res) => {
  try {
    const { tipe, subjek_id, periode_mulai, periode_akhir, target_ayat, target_halaman, target_juz } = req.body;
    if (!tipe || !subjek_id || !periode_mulai || !periode_akhir) {
      return res.status(400).json({ success: false, message: 'Data target belum lengkap' });
    }

    const allowed = tipe === 'HALAQAH'
      ? await canAccessHalaqah(req.user, subjek_id)
      : await canAccessSantri(req.user, subjek_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Subjek target di luar halaqah binaan Anda' });
    }

    const newTarget = await Target.create({
      tipe,
      subjek_id,
      periode_mulai,
      periode_akhir,
      target_ayat: target_ayat || 0,
      target_halaman: target_halaman || 0,
      target_juz: target_juz || 1.0
    });

    return res.status(201).json({ success: true, message: 'Target hafalan berhasil dibuat', data: newTarget });
  } catch (error) {
    console.error('createTarget error:', error);
    return res.status(500).json({ success: false, message: 'Gagal membuat target hafalan' });
  }
};

exports.updateTarget = async (req, res) => {
  try {
    const { id } = req.params;
    const target = await Target.findByPk(id);
    if (!target) return res.status(404).json({ success: false, message: 'Target tidak ditemukan' });

    const allowed = target.tipe === 'HALAQAH'
      ? await canAccessHalaqah(req.user, target.subjek_id)
      : await canAccessSantri(req.user, target.subjek_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Target ini di luar halaqah binaan Anda' });
    }

    const { periode_mulai, periode_akhir, target_ayat, target_halaman, target_juz } = req.body;
    await target.update({
      periode_mulai: periode_mulai || target.periode_mulai,
      periode_akhir: periode_akhir || target.periode_akhir,
      target_ayat: target_ayat !== undefined ? target_ayat : target.target_ayat,
      target_halaman: target_halaman !== undefined ? target_halaman : target.target_halaman,
      target_juz: target_juz !== undefined ? target_juz : target.target_juz
    });

    return res.json({ success: true, message: 'Target berhasil diperbarui', data: target });
  } catch (error) {
    console.error('updateTarget error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui target' });
  }
};

exports.deleteTarget = async (req, res) => {
  try {
    const { id } = req.params;
    const target = await Target.findByPk(id);
    if (!target) return res.status(404).json({ success: false, message: 'Target tidak ditemukan' });

    const allowed = target.tipe === 'HALAQAH'
      ? await canAccessHalaqah(req.user, target.subjek_id)
      : await canAccessSantri(req.user, target.subjek_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Target ini di luar halaqah binaan Anda' });
    }
    await target.destroy();
    return res.json({ success: true, message: 'Target berhasil dihapus' });
  } catch (error) {
    console.error('deleteTarget error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus target' });
  }
};
