const { Op } = require('sequelize');
const { Kehadiran, Santri, Halaqah } = require('../models');
const {
  getAuthorizedSantriIds,
  getAuthorizedHalaqahIds,
  canAccessSantri,
  canAccessHalaqah
} = require('../utils/accessControl');

// Helper bersama untuk memfilter query kehadiran sesuai hak akses pengguna
const buildKehadiranScopeWhere = async (user, { santri_id, halaqah_id }) => {
  const allowedSantriIds = await getAuthorizedSantriIds(user);
  const allowedHalaqahIds = await getAuthorizedHalaqahIds(user);
  const whereClause = {};

  if (santri_id) {
    const reqSantriId = parseInt(santri_id, 10);
    if (isNaN(reqSantriId)) {
      return { status: 400, message: 'Parameter santri_id tidak valid' };
    }
    if (allowedSantriIds !== null && !allowedSantriIds.includes(reqSantriId)) {
      return { status: 403, message: 'Akses ditolak: Anda tidak berhak melihat kehadiran santri ini' };
    }
    whereClause.santri_id = reqSantriId;
  } else if (allowedSantriIds !== null) {
    if (allowedSantriIds.length === 0) return { empty: true };
    whereClause.santri_id = { [Op.in]: allowedSantriIds };
  }

  if (halaqah_id) {
    const reqHalaqahId = parseInt(halaqah_id, 10);
    if (isNaN(reqHalaqahId)) {
      return { status: 400, message: 'Parameter halaqah_id tidak valid' };
    }
    if (allowedHalaqahIds !== null && !allowedHalaqahIds.includes(reqHalaqahId)) {
      return { status: 403, message: 'Akses ditolak: Anda tidak berhak melihat kehadiran halaqah ini' };
    }
    whereClause.halaqah_id = reqHalaqahId;
  }

  return { whereClause };
};

// CRUDS Kehadiran Halaqah (FR-36, FR-37)
exports.getAllKehadiran = async (req, res) => {
  try {
    const { santri_id, halaqah_id, tanggal, tanggal_awal, tanggal_akhir, sesi, search = '' } = req.query;
    const scope = await buildKehadiranScopeWhere(req.user, { santri_id, halaqah_id });
    if (scope.status) return res.status(scope.status).json({ success: false, message: scope.message });
    if (scope.empty) return res.json({ success: true, data: [] });

    let whereClause = scope.whereClause;
    if (sesi) whereClause.sesi = sesi;
    if (tanggal_awal && tanggal_akhir) {
      whereClause.tanggal = { [Op.between]: [tanggal_awal, tanggal_akhir] };
    } else if (tanggal) {
      whereClause.tanggal = tanggal;
    }

    let santriWhere = {};
    if (search.trim()) {
      santriWhere[Op.or] = [
        { nama_lengkap: { [Op.like]: `%${search.trim()}%` } },
        { nis: { [Op.like]: `%${search.trim()}%` } }
      ];
    }

    const kehadiranList = await Kehadiran.findAll({
      where: whereClause,
      include: [
        { model: Santri, as: 'santri', where: santriWhere, attributes: ['id', 'nis', 'nama_lengkap'] },
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama'] }
      ],
      order: [['tanggal', 'DESC'], ['id', 'DESC']]
    });

    return res.json({ success: true, data: kehadiranList });
  } catch (error) {
    console.error('getAllKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data kehadiran' });
  }
};

exports.createKehadiran = async (req, res) => {
  try {
    const { santri_id, halaqah_id, tanggal, sesi = "Ba'da Subuh", status, keterangan } = req.body;
    if (!santri_id || !halaqah_id || !tanggal || !status) {
      return res.status(400).json({ success: false, message: 'Data kehadiran tidak lengkap' });
    }

    const allowedHalaqah = await canAccessHalaqah(req.user, halaqah_id);
    const allowedSantri = await canAccessSantri(req.user, santri_id);
    if (!allowedHalaqah || !allowedSantri) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Santri atau halaqah di luar binaan Anda' });
    }

    // Upsert kehadiran untuk santri, tanggal, dan sesi yang sama
    const [kehadiran, created] = await Kehadiran.findOrCreate({
      where: { santri_id, tanggal, sesi },
      defaults: { halaqah_id, status, keterangan: keterangan || '' }
    });

    if (!created) {
      await kehadiran.update({ status, keterangan: keterangan || '', halaqah_id });
    }

    return res.status(201).json({
      success: true,
      message: 'Presensi berhasil dicatat',
      data: kehadiran
    });
  } catch (error) {
    console.error('createKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencatat kehadiran' });
  }
};

// Batch create presensi untuk satu halaqah per sesi sholat wajib
exports.createBatchKehadiran = async (req, res) => {
  try {
    const { halaqah_id, tanggal, sesi = "Ba'da Subuh", presensiList } = req.body;
    if (!halaqah_id || !tanggal || !Array.isArray(presensiList)) {
      return res.status(400).json({ success: false, message: 'Format batch presensi tidak valid' });
    }

    const allowedHalaqah = await canAccessHalaqah(req.user, halaqah_id);
    if (!allowedHalaqah) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Halaqah di luar binaan Anda' });
    }

    const allowedSantriIds = await getAuthorizedSantriIds(req.user);
    if (allowedSantriIds !== null) {
      const unauthorizedItem = presensiList.find(
        item => !allowedSantriIds.includes(parseInt(item.santri_id, 10))
      );
      if (unauthorizedItem) {
        return res.status(403).json({ success: false, message: 'Akses ditolak: Terdapat santri di luar halaqah binaan Anda' });
      }
    }

    for (const item of presensiList) {
      const [record, created] = await Kehadiran.findOrCreate({
        where: { santri_id: item.santri_id, tanggal, sesi },
        defaults: { halaqah_id, status: item.status || 'HADIR', keterangan: item.keterangan || '' }
      });
      if (!created) {
        await record.update({ status: item.status || 'HADIR', keterangan: item.keterangan || '' });
      }
    }

    return res.json({ success: true, message: `Berhasil mencatat presensi sesi ${sesi} untuk ${presensiList.length} santri` });
  } catch (error) {
    console.error('createBatchKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencatat presensi batch' });
  }
};

exports.updateKehadiran = async (req, res) => {
  try {
    const { id } = req.params;
    const kehadiran = await Kehadiran.findByPk(id);
    if (!kehadiran) return res.status(404).json({ success: false, message: 'Data kehadiran tidak ditemukan' });

    const allowed = await canAccessHalaqah(req.user, kehadiran.halaqah_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Presensi ini di luar halaqah binaan Anda' });
    }

    const { status, keterangan } = req.body;
    await kehadiran.update({
      status: status || kehadiran.status,
      keterangan: keterangan !== undefined ? keterangan : kehadiran.keterangan
    });

    return res.json({ success: true, message: 'Data kehadiran berhasil diperbarui', data: kehadiran });
  } catch (error) {
    console.error('updateKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui kehadiran' });
  }
};

exports.deleteKehadiran = async (req, res) => {
  try {
    const { id } = req.params;
    const kehadiran = await Kehadiran.findByPk(id);
    if (!kehadiran) return res.status(404).json({ success: false, message: 'Data kehadiran tidak ditemukan' });

    const allowed = await canAccessHalaqah(req.user, kehadiran.halaqah_id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Presensi ini di luar halaqah binaan Anda' });
    }
    await kehadiran.destroy();
    return res.json({ success: true, message: 'Data kehadiran berhasil dihapus' });
  } catch (error) {
    console.error('deleteKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus data kehadiran' });
  }
};

exports.getRekapKehadiran = async (req, res) => {
  try {
    const { halaqah_id, santri_id, tanggal, tanggal_awal, tanggal_akhir, sesi } = req.query;
    const scope = await buildKehadiranScopeWhere(req.user, { santri_id, halaqah_id });
    if (scope.status) return res.status(scope.status).json({ success: false, message: scope.message });
    if (scope.empty) {
      return res.json({ success: true, data: { HADIR: 0, IZIN: 0, SAKIT: 0, ALPA: 0, total: 0 } });
    }

    let whereClause = scope.whereClause;
    if (sesi) whereClause.sesi = sesi;
    if (tanggal_awal && tanggal_akhir) {
      whereClause.tanggal = { [Op.between]: [tanggal_awal, tanggal_akhir] };
    } else if (tanggal) {
      whereClause.tanggal = tanggal;
    }

    const data = await Kehadiran.findAll({ where: whereClause });
    const rekap = { HADIR: 0, IZIN: 0, SAKIT: 0, ALPA: 0, total: data.length };
    data.forEach(item => {
      if (rekap[item.status] !== undefined) rekap[item.status]++;
    });

    return res.json({ success: true, data: rekap });
  } catch (error) {
    console.error('getRekapKehadiran error:', error);
    return res.status(500).json({ success: false, message: 'Gagal merekap kehadiran' });
  }
};
