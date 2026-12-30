const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const { Op } = require('sequelize');
const { User, RefreshToken, KodeUndangan, Wali, WaliSantri, Santri, sequelize } = require('../models');
const { JWT_ACCESS_SECRET, JWT_REFRESH_SECRET } = require('../config/auth');

const generateTokens = (user) => {
  const payload = {
    id: user.id,
    username: user.username,
    role: user.role,
    nama_tampil: user.nama_tampil
  };

  const accessToken = jwt.sign(payload, JWT_ACCESS_SECRET, { expiresIn: '15m' });
  const refreshToken = jwt.sign({ id: user.id }, JWT_REFRESH_SECRET, { expiresIn: '7d' });

  return { accessToken, refreshToken };
};

const issueAndSaveTokens = async (user, transaction = undefined) => {
  const { accessToken, refreshToken } = generateTokens(user);
  const tokenHash = await bcrypt.hash(refreshToken, 10);
  const berlakuHingga = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);

  await RefreshToken.create({
    pengguna_id: user.id,
    token_hash: tokenHash,
    berlaku_hingga: berlakuHingga,
    dicabut: false
  }, transaction ? { transaction } : undefined);

  return { accessToken, refreshToken };
};

exports.login = async (req, res) => {
  try {
    const { username, password } = req.body;
    if (!username || !password) {
      return res.status(400).json({ success: false, message: 'Username dan kata sandi wajib diisi' });
    }

    const user = await User.findOne({
      where: { username },
      include: [
        { model: Santri, as: 'santri' },
        { model: Wali, as: 'wali' }
      ]
    });
    if (!user) {
      return res.status(401).json({ success: false, message: 'Username atau kata sandi salah' });
    }

    // Periksa kunci akun (FR-13)
    if (user.terkunci_hingga && new Date() < new Date(user.terkunci_hingga)) {
      const sisaMenit = Math.ceil((new Date(user.terkunci_hingga) - new Date()) / 60000);
      return res.status(403).json({
        success: false,
        message: `Akun terkunci karena 5x salah kata sandi. Silakan coba lagi dalam ${sisaMenit} menit.`
      });
    }

    if (user.status !== 'AKTIF') {
      return res.status(403).json({ success: false, message: 'Akun ini dinonaktifkan oleh Admin' });
    }

    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      const gagalBaru = user.percobaan_gagal + 1;
      let updateData = { percobaan_gagal: gagalBaru };
      if (gagalBaru >= 5) {
        updateData.terkunci_hingga = new Date(Date.now() + 15 * 60 * 1000); // Kunci 15 menit
      }
      await user.update(updateData);
      return res.status(401).json({
        success: false,
        message: gagalBaru >= 5
          ? 'Akun dikunci selama 15 menit karena 5 kali salah kata sandi.'
          : `Kata sandi salah. Percobaan gagal: ${gagalBaru}/5`
      });
    }

    // Reset percobaan gagal
    await user.update({ percobaan_gagal: 0, terkunci_hingga: null });

    // Generate dan simpan hash refresh token (FR-03)
    const { accessToken, refreshToken } = await issueAndSaveTokens(user);

    return res.json({
      success: true,
      message: 'Login berhasil',
      data: {
        accessToken,
        refreshToken,
        user: {
          id: user.id,
          username: user.username,
          role: user.role,
          nama_tampil: user.nama_tampil,
          wajib_ganti_sandi: user.wajib_ganti_sandi,
          santri_id: user.santri ? user.santri.id : null,
          wali_id: user.wali ? user.wali.id : null
        }
      }
    });
  } catch (error) {
    console.error('Login error:', error);
    return res.status(500).json({ success: false, message: 'Terjadi kesalahan pada server' });
  }
};

exports.refresh = async (req, res) => {
  try {
    const { refreshToken } = req.body;
    if (!refreshToken) {
      return res.status(400).json({ success: false, message: 'Refresh token wajib disertakan' });
    }

    let decoded;
    try {
      decoded = jwt.verify(refreshToken, JWT_REFRESH_SECRET);
    } catch (err) {
      return res.status(401).json({ success: false, message: 'Refresh token tidak valid atau kedaluwarsa' });
    }

    const activeTokens = await RefreshToken.findAll({
      where: {
        pengguna_id: decoded.id,
        dicabut: false,
        berlaku_hingga: { [Op.gt]: new Date() }
      }
    });

    let validTokenRecord = null;
    for (const record of activeTokens) {
      const match = await bcrypt.compare(refreshToken, record.token_hash);
      if (match) {
        validTokenRecord = record;
        break;
      }
    }

    if (!validTokenRecord) {
      return res.status(401).json({ success: false, message: 'Sesi tidak valid atau telah dicabut' });
    }

    const user = await User.findByPk(decoded.id);
    if (!user || user.status !== 'AKTIF') {
      return res.status(401).json({ success: false, message: 'Pengguna tidak ditemukan atau tidak aktif' });
    }

    const newAccessToken = jwt.sign(
      {
        id: user.id,
        username: user.username,
        role: user.role,
        nama_tampil: user.nama_tampil
      },
      JWT_ACCESS_SECRET,
      { expiresIn: '15m' }
    );

    return res.json({
      success: true,
      message: 'Token berhasil diperbarui',
      data: { accessToken: newAccessToken }
    });
  } catch (error) {
    console.error('Refresh error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui token' });
  }
};

exports.logout = async (req, res) => {
  try {
    const { refreshToken } = req.body;
    if (refreshToken && req.user) {
      const tokens = await RefreshToken.findAll({
        where: { pengguna_id: req.user.id, dicabut: false }
      });
      for (const t of tokens) {
        const match = await bcrypt.compare(refreshToken, t.token_hash);
        if (match) {
          await t.update({ dicabut: true });
        }
      }
    }
    return res.json({ success: true, message: 'Logout berhasil' });
  } catch (error) {
    console.error('Logout error:', error);
    return res.status(500).json({ success: false, message: 'Gagal logout' });
  }
};

/**
 * Alur pembuatan akun / registrasi per role (sistem tertutup, TIDAK dibuka publik bebas):
 * - ADMIN  : Tidak bisa registrasi lewat aplikasi; dibuat saat inisialisasi/seeder DB (seed.js).
 * - USTADZ : Tidak bisa registrasi mandiri; dibuat oleh Admin lewat form atau impor CSV (ustadzController.js).
 * - SANTRI : Tidak bisa registrasi mandiri; dibuat oleh Admin lewat form atau impor CSV (santriController.js)
 *            menggunakan NIS sebagai username.
 * - WALI   : Satu-satunya role yang memiliki registrasi mandiri (endpoint ini), tetapi wajib memakai
 *            Kode Undangan aktif & sekali pakai dari Admin agar hanya wali sah yang bisa mendaftar
 *            dan otomatis tertaut ke data santri pemilik kode.
 */
exports.registerWali = async (req, res) => {
  const transaction = await sequelize.transaction();
  try {
    const { kode_undangan, nama, kontak, username, password } = req.body;

    if (!kode_undangan || !nama || !username || !password) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Semua kolom wajib diisi' });
    }

    if (password.length < 8) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Kata sandi minimal 8 karakter' });
    }

    // Periksa kode undangan (FR-09 & FR-10)
    const invitation = await KodeUndangan.findOne({
      where: {
        kode: kode_undangan.trim().toUpperCase(),
        status: 'AKTIF',
        berlaku_hingga: { [Op.gt]: new Date() }
      },
      transaction
    });

    if (!invitation) {
      await transaction.rollback();
      return res.status(400).json({
        success: false,
        message: 'Kode undangan tidak valid, sudah dipakai, atau telah kedaluwarsa'
      });
    }

    // Periksa keunikan username
    const existingUser = await User.findOne({ where: { username }, transaction });
    if (existingUser) {
      await transaction.rollback();
      return res.status(400).json({ success: false, message: 'Username sudah digunakan, silakan pilih yang lain' });
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const newUser = await User.create({
      username,
      password_hash: passwordHash,
      role: 'WALI',
      nama_tampil: nama,
      status: 'AKTIF',
      wajib_ganti_sandi: false
    }, { transaction });

    const newWali = await Wali.create({
      pengguna_id: newUser.id,
      nama_lengkap: nama,
      kontak: kontak || ''
    }, { transaction });

    // Hubungkan dengan santri pemilik kode
    await WaliSantri.create({
      wali_id: newWali.id,
      santri_id: invitation.santri_id,
      hubungan: 'Orang Tua'
    }, { transaction });

    // Tandai kode terpakai
    await invitation.update({
      status: 'TERPAKAI',
      dipakai_oleh: newWali.id
    }, { transaction });

    const { accessToken, refreshToken } = await issueAndSaveTokens(newUser, transaction);

    await transaction.commit();

    return res.status(201).json({
      success: true,
      message: 'Registrasi Wali Santri berhasil',
      data: {
        accessToken,
        refreshToken,
        user: {
          id: newUser.id,
          username: newUser.username,
          role: newUser.role,
          nama_tampil: newUser.nama_tampil,
          wali_id: newWali.id
        }
      }
    });
  } catch (error) {
    await transaction.rollback();
    console.error('Register Wali error:', error);
    return res.status(500).json({ success: false, message: 'Gagal melakukan pendaftaran wali' });
  }
};

exports.changePassword = async (req, res) => {
  try {
    const { password_lama, password_baru } = req.body;
    if (!password_lama || !password_baru) {
      return res.status(400).json({ success: false, message: 'Kata sandi lama dan baru wajib diisi' });
    }

    if (password_baru.length < 8) {
      return res.status(400).json({ success: false, message: 'Kata sandi baru minimal 8 karakter' });
    }

    const user = await User.findByPk(req.user.id);
    const isMatch = await bcrypt.compare(password_lama, user.password_hash);
    if (!isMatch) {
      return res.status(400).json({ success: false, message: 'Kata sandi lama salah' });
    }

    const newHash = await bcrypt.hash(password_baru, 10);
    await user.update({
      password_hash: newHash,
      wajib_ganti_sandi: false
    });

    return res.json({ success: true, message: 'Kata sandi berhasil diperbarui' });
  } catch (error) {
    console.error('Change password error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengubah kata sandi' });
  }
};
