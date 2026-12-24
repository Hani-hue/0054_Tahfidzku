const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const { Santri, User, Halaqah, sequelize } = require('../models');
const {
  getAuthorizedSantriIds,
  getAuthorizedHalaqahIds,
  canAccessSantri
} = require('../utils/accessControl');

// CRUDS Santri
exports.getAllSantri = async (req, res) => {
  try {
    const { search = '', halaqah_id, page = 1, limit = 20 } = req.query;
    const offset = (Math.max(1, parseInt(page)) - 1) * parseInt(limit);

    const allowedSantriIds = await getAuthorizedSantriIds(req.user);
    const allowedHalaqahIds = await getAuthorizedHalaqahIds(req.user);

    let whereClause = {};
    if (allowedSantriIds !== null) {
      if (allowedSantriIds.length === 0) {
        return res.json({ success: true, total: 0, page: parseInt(page), totalPages: 0, data: [] });
      }
      whereClause.id = { [Op.in]: allowedSantriIds };
    }
    if (search.trim()) {
      whereClause[Op.or] = [
        { nama_lengkap: { [Op.like]: `%${search.trim()}%` } },
        { nis: { [Op.like]: `%${search.trim()}%` } }
      ];
    }
    if (halaqah_id) {
      const reqHalaqahId = parseInt(halaqah_id, 10);
      if (isNaN(reqHalaqahId)) {
        return res.status(400).json({ success: false, message: 'Parameter halaqah_id tidak valid' });
      }
      if (allowedHalaqahIds !== null && !allowedHalaqahIds.includes(reqHalaqahId)) {
        return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat santri di halaqah ini' });
      }
      whereClause.halaqah_id = reqHalaqahId;
    }

    const { count, rows } = await Santri.findAndCountAll({
      where: whereClause,
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama', 'jadwal'] },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ],
      order: [['nama_lengkap', 'ASC']],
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
    console.error('getAllSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data santri' });
  }
};

exports.getSantriById = async (req, res) => {
  try {
    const { id } = req.params;
    const santri = await Santri.findByPk(id, {
      include: [
        { model: Halaqah, as: 'halaqah' },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ]
    });
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Data santri tidak ditemukan' });
    }
    const allowed = await canAccessSantri(req.user, santri.id);
    if (!allowed) {
      return res.status(403).json({ success: false, message: 'Akses ditolak: Anda tidak berhak melihat detail santri ini' });
    }
    return res.json({ success: true, data: santri });
  } catch (error) {
    console.error('getSantriById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail santri' });
  }
};

// Helper: ubah tanggal lahir (YYYY-MM-DD) menjadi sandi sementara 8 digit DDMMYYYY
function buatPasswordDariTanggalLahir(tanggalLahir) {
  if (tanggalLahir && typeof tanggalLahir === 'string') {
    const match = tanggalLahir.trim().match(/^(\d{4})-(\d{2})-(\d{2})$/);
    if (match) {
      const [, yyyy, mm, dd] = match;
      return `${dd}${mm}${yyyy}`; // Contoh: 2010-04-12 -> 12042010
    }
  }
  return 'santri1234';
}

exports.createSantri = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { nis, nama_lengkap, tanggal_lahir, angkatan, halaqah_id, nama_wali, kontak_wali } = req.body;
    if (!nis || !nama_lengkap) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'NIS dan Nama Lengkap wajib diisi' });
    }

    const cleanNis = String(nis).trim();
    if (!/^\d+$/.test(cleanNis)) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'NIS harus berupa angka saja' });
    }

    const exist = await Santri.findOne({ where: { nis: cleanNis }, transaction });
    if (exist) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'NIS sudah terdaftar' });
    }

    // Buat akun pengguna otomatis untuk santri (FR-07)
    // Username = NIS, password sementara = Tanggal Lahir (DDMMYYYY) atau fallback santri1234
    const defaultPassword = buatPasswordDariTanggalLahir(tanggal_lahir);
    const passwordHash = await bcrypt.hash(defaultPassword, 10);
    const newUser = await User.create({
      username: cleanNis,
      password_hash: passwordHash,
      role: 'SANTRI',
      nama_tampil: nama_lengkap,
      status: 'AKTIF',
      wajib_ganti_sandi: true
    }, { transaction });

    const newSantri = await Santri.create({
      pengguna_id: newUser.id,
      nis: cleanNis,
      nama_lengkap,
      tanggal_lahir: tanggal_lahir || null,
      angkatan: angkatan || '2026',
      halaqah_id: halaqah_id || null,
      nama_wali: nama_wali || '',
      kontak_wali: kontak_wali || ''
    }, { transaction });

    await transaction.commit();

    return res.status(201).json({
      success: true,
      message: `Santri berhasil dibuat (Username: ${cleanNis}, Sandi awal: ${defaultPassword})`,
      data: newSantri,
      kredensial: {
        username: cleanNis,
        password_sementara: defaultPassword
      }
    });
  } catch (error) {
    await transaction.rollback();
    console.error('createSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan santri' });
  }
};

exports.updateSantri = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { id } = req.params;
    const { nis, nama_lengkap, tanggal_lahir, angkatan, halaqah_id, nama_wali, kontak_wali } = req.body;

    const santri = await Santri.findByPk(id, { transaction });
    if (!santri) {
      await transaction.rollback();
      return res.status(404).json({ success: false, message: 'Data santri tidak ditemukan' });
    }

    let updatedNis = santri.nis;
    if (nis !== undefined && String(nis).trim() !== '' && String(nis).trim() !== santri.nis) {
      const cleanNis = String(nis).trim();
      if (!/^\d+$/.test(cleanNis)) {
        await transaction.rollback();
        return res.status(400).json({ success: false, message: 'NIS harus berupa angka saja' });
      }
      const dupSantri = await Santri.findOne({
        where: { nis: cleanNis, id: { [Op.ne]: santri.id } },
        transaction
      });
      if (dupSantri) {
        await transaction.rollback();
        return res.status(400).json({ success: false, message: `NIS '${cleanNis}' sudah digunakan oleh santri lain` });
      }
      if (santri.pengguna_id) {
        const dupUser = await User.findOne({
          where: { username: cleanNis, id: { [Op.ne]: santri.pengguna_id } },
          transaction
        });
        if (dupUser) {
          await transaction.rollback();
          return res.status(400).json({ success: false, message: `Username '${cleanNis}' sudah digunakan akun lain` });
        }
      }
      updatedNis = cleanNis;
    }

    await santri.update({
      nis: updatedNis,
      nama_lengkap: nama_lengkap || santri.nama_lengkap,
      tanggal_lahir: tanggal_lahir || santri.tanggal_lahir,
      angkatan: angkatan || santri.angkatan,
      halaqah_id: halaqah_id !== undefined ? halaqah_id : santri.halaqah_id,
      nama_wali: nama_wali !== undefined ? nama_wali : santri.nama_wali,
      kontak_wali: kontak_wali !== undefined ? kontak_wali : santri.kontak_wali
    }, { transaction });

    if (santri.pengguna_id) {
      const userUpdates = {};
      if (nama_lengkap) userUpdates.nama_tampil = nama_lengkap;
      if (updatedNis !== santri.nis || nis !== undefined) userUpdates.username = updatedNis;
      if (Object.keys(userUpdates).length > 0) {
        await User.update(userUpdates, { where: { id: santri.pengguna_id }, transaction });
      }
    }

    await transaction.commit();

    return res.json({ success: true, message: 'Data santri berhasil diperbarui', data: santri });
  } catch (error) {
    await transaction.rollback();
    console.error('updateSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui data santri' });
  }
};

exports.deleteSantri = async (req, res) => {
  try {
    const { id } = req.params;
    const santri = await Santri.findByPk(id);
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Data santri tidak ditemukan' });
    }

    if (santri.pengguna_id) {
      await User.destroy({ where: { id: santri.pengguna_id } });
    }
    await santri.destroy();

    return res.json({ success: true, message: 'Santri berhasil dihapus' });
  } catch (error) {
    console.error('deleteSantri error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus santri' });
  }
};

// Impor CSV Santri (FR-21)
exports.importCsvSantri = async (req, res) => {
  const { dataList } = req.body; // array of { nis, nama_lengkap, angkatan, nama_wali, kontak_wali }
  if (!Array.isArray(dataList) || dataList.length === 0) {
    return res.status(400).json({ success: false, message: 'Format data CSV tidak valid atau kosong' });
  }

  let berhasil = 0;
  let gagal = 0;
  const errors = [];

  for (const item of dataList) {
    try {
      if (!item.nis || !item.nama_lengkap) {
        gagal++;
        errors.push(`Baris NIS ${item.nis || '-'}: NIS dan Nama wajib diisi`);
        continue;
      }
      const cleanNis = String(item.nis).trim();
      if (!/^\d+$/.test(cleanNis)) {
        gagal++;
        errors.push(`NIS ${item.nis}: NIS harus berupa angka saja`);
        continue;
      }
      const existing = await Santri.findOne({ where: { nis: cleanNis } });
      if (existing) {
        gagal++;
        errors.push(`NIS ${cleanNis}: Sudah ada di database`);
        continue;
      }

      const defaultPassword = buatPasswordDariTanggalLahir(item.tanggal_lahir);
      const passwordHash = await bcrypt.hash(defaultPassword, 10);
      const user = await User.create({
        username: cleanNis,
        password_hash: passwordHash,
        role: 'SANTRI',
        nama_tampil: item.nama_lengkap.trim(),
        status: 'AKTIF',
        wajib_ganti_sandi: true
      });

      await Santri.create({
        pengguna_id: user.id,
        nis: cleanNis,
        nama_lengkap: item.nama_lengkap.trim(),
        tanggal_lahir: item.tanggal_lahir || null,
        angkatan: item.angkatan || '2026',
        nama_wali: item.nama_wali || '',
        kontak_wali: item.kontak_wali || ''
      });
      berhasil++;
    } catch (err) {
      gagal++;
      errors.push(`NIS ${item.nis}: ${err.message}`);
    }
  }

  return res.json({
    success: true,
    message: `Impor selesai: ${berhasil} berhasil, ${gagal} gagal.`,
    berhasil,
    gagal,
    errors
  });
};
