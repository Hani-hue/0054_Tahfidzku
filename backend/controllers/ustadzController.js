const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const { Ustadz, User, Halaqah, sequelize } = require('../models');

exports.getAllUstadz = async (req, res) => {
  try {
    const { search = '' } = req.query;
    let whereClause = {};
    if (search.trim()) {
      whereClause.nama_lengkap = { [Op.like]: `%${search.trim()}%` };
    }

    const ustadzList = await Ustadz.findAll({
      where: whereClause,
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama', 'jadwal'] },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ],
      order: [['nama_lengkap', 'ASC']]
    });

    return res.json({ success: true, data: ustadzList });
  } catch (error) {
    console.error('getAllUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil data ustadz' });
  }
};

exports.getUstadzById = async (req, res) => {
  try {
    const { id } = req.params;
    const ustadz = await Ustadz.findByPk(id, {
      include: [
        { model: Halaqah, as: 'halaqah' },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ]
    });
    if (!ustadz) {
      return res.status(404).json({ success: false, message: 'Data ustadz tidak ditemukan' });
    }
    return res.json({ success: true, data: ustadz });
  } catch (error) {
    console.error('getUstadzById error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil detail ustadz' });
  }
};

exports.createUstadz = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { nama_lengkap, kontak, username, password } = req.body;
    if (!nama_lengkap || !username) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Nama lengkap dan username wajib diisi' });
    }

    const exist = await User.findOne({ where: { username }, transaction });
    if (exist) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Username sudah digunakan' });
    }

    const defaultPassword = password || 'ustadz1234';
    const passwordHash = await bcrypt.hash(defaultPassword, 10);

    const newUser = await User.create({
      username,
      password_hash: passwordHash,
      role: 'USTADZ',
      nama_tampil: nama_lengkap,
      status: 'AKTIF',
      wajib_ganti_sandi: true
    }, { transaction });

    const newUstadz = await Ustadz.create({
      pengguna_id: newUser.id,
      nama_lengkap,
      kontak: kontak || ''
    }, { transaction });

    await transaction.commit();

    return res.status(201).json({
      success: true,
      message: 'Ustadz dan akun berhasil dibuat',
      data: newUstadz,
      kredensial: {
        username,
        password_sementara: defaultPassword
      }
    });
  } catch (error) {
    await transaction.rollback();
    console.error('createUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menambahkan ustadz' });
  }
};

exports.updateUstadz = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { id } = req.params;
    const { nama_lengkap, kontak, username } = req.body;

    const ustadz = await Ustadz.findByPk(id, { transaction });
    if (!ustadz) {
      await transaction.rollback();
      return res.status(404).json({ success: false, message: 'Data ustadz tidak ditemukan' });
    }

    if (username && username.trim() && ustadz.pengguna_id) {
      const cleanUsername = username.trim().replace(/^@/, '');
      const existingUser = await User.findOne({
        where: {
          username: cleanUsername,
          id: { [Op.ne]: ustadz.pengguna_id }
        },
        transaction
      });
      if (existingUser) {
        await transaction.rollback();
        return res.status(400).json({ success: false, message: `Username '${cleanUsername}' sudah digunakan oleh pengguna lain` });
      }
      await User.update(
        {
          username: cleanUsername,
          ...(nama_lengkap ? { nama_tampil: nama_lengkap } : {})
        },
        { where: { id: ustadz.pengguna_id }, transaction }
      );
    } else if (ustadz.pengguna_id && nama_lengkap) {
      await User.update({ nama_tampil: nama_lengkap }, { where: { id: ustadz.pengguna_id }, transaction });
    }

    await ustadz.update({
      nama_lengkap: nama_lengkap || ustadz.nama_lengkap,
      kontak: kontak !== undefined ? kontak : ustadz.kontak
    }, { transaction });

    await transaction.commit();

    const updated = await Ustadz.findByPk(id, {
      include: [
        { model: Halaqah, as: 'halaqah', attributes: ['id', 'nama', 'jadwal'] },
        { model: User, as: 'user', attributes: ['id', 'username', 'status', 'wajib_ganti_sandi'] }
      ]
    });

    return res.json({ success: true, message: 'Data ustadz berhasil diperbarui', data: updated });
  } catch (error) {
    await transaction.rollback();
    console.error('updateUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui ustadz' });
  }
};

exports.importCsvUstadz = async (req, res) => {
  try {
    const { ustadzList } = req.body; // Array of { nama_lengkap, kontak, username, password? }
    if (!Array.isArray(ustadzList) || ustadzList.length === 0) {
      return res.status(400).json({ success: false, message: 'Data CSV ustadz kosong atau format tidak valid' });
    }

    let berhasil = 0;
    let gagal = 0;
    const detail_gagal = [];

    for (let i = 0; i < ustadzList.length; i++) {
      const row = ustadzList[i];
      const nama = row.nama_lengkap ? String(row.nama_lengkap).trim() : '';
      const rawUsername = row.username ? String(row.username).trim().replace(/^@/, '') : '';
      const kontak = row.kontak ? String(row.kontak).trim() : '';
      const pass = row.password && String(row.password).trim().length >= 8
        ? String(row.password).trim()
        : 'ustadz1234';

      if (!nama || !rawUsername) {
        gagal++;
        detail_gagal.push(`Baris ${i + 1}: Nama lengkap dan username wajib diisi`);
        continue;
      }

      const exist = await User.findOne({ where: { username: rawUsername } });
      if (exist) {
        gagal++;
        detail_gagal.push(`Baris ${i + 1}: Username '${rawUsername}' sudah terdaftar`);
        continue;
      }

      const transaction = await sequelize.transaction();
      try {
        const passwordHash = await bcrypt.hash(pass, 10);
        const newUser = await User.create({
          username: rawUsername,
          password_hash: passwordHash,
          role: 'USTADZ',
          nama_tampil: nama,
          status: 'AKTIF',
          wajib_ganti_sandi: true
        }, { transaction });

        await Ustadz.create({
          pengguna_id: newUser.id,
          nama_lengkap: nama,
          kontak
        }, { transaction });

        await transaction.commit();
        berhasil++;
      } catch (err) {
        await transaction.rollback();
        gagal++;
        detail_gagal.push(`Baris ${i + 1}: Gagal menyimpan (${err.message})`);
      }
    }

    return res.json({
      success: true,
      message: `Impor CSV ustadz selesai: ${berhasil} berhasil, ${gagal} gagal`,
      data: { berhasil, gagal, detail_gagal }
    });
  } catch (error) {
    console.error('importCsvUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengimpor data CSV ustadz' });
  }
};

exports.deleteUstadz = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { id } = req.params;
    const ustadz = await Ustadz.findByPk(id, { transaction });
    if (!ustadz) {
      await transaction.rollback();
      return res.status(404).json({ success: false, message: 'Data ustadz tidak ditemukan' });
    }

    const penggunaId = ustadz.pengguna_id;
    await ustadz.destroy({ transaction });
    if (penggunaId) {
      await User.destroy({ where: { id: penggunaId }, transaction });
    }

    await transaction.commit();
    return res.json({ success: true, message: 'Ustadz berhasil dihapus' });
  } catch (error) {
    await transaction.rollback();
    console.error('deleteUstadz error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menghapus ustadz' });
  }
};
