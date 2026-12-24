const bcrypt = require('bcrypt');
const { User, LogAktivitas } = require('../models');

exports.getAllPengguna = async (req, res) => {
  try {
    const { role } = req.query;
    const whereClause = {};
    if (role) whereClause.role = role.toUpperCase();

    const users = await User.findAll({
      where: whereClause,
      attributes: ['id', 'username', 'role', 'nama_tampil', 'status', 'wajib_ganti_sandi'],
      order: [['nama_tampil', 'ASC']]
    });

    return res.json({ success: true, data: users });
  } catch (error) {
    console.error('getAllPengguna error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil daftar pengguna' });
  }
};

exports.resetPassword = async (req, res) => {
  try {
    const { id } = req.params;
    const { password_baru } = req.body;

    const user = await User.findByPk(id);
    if (!user) {
      return res.status(404).json({ success: false, message: 'Pengguna tidak ditemukan' });
    }

    const newPass = password_baru || 'password1234';
    const hash = await bcrypt.hash(newPass, 10);

    await user.update({
      password_hash: hash,
      wajib_ganti_sandi: true,
      percobaan_gagal: 0,
      terkunci_hingga: null
    });

    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'RESET_PASSWORD',
      entitas: 'User',
      entitas_id: user.id,
      detail: `Reset sandi pengguna username ${user.username}`
    });

    return res.json({
      success: true,
      message: `Kata sandi pengguna ${user.username} berhasil di-reset`,
      password_sementara: newPass
    });
  } catch (error) {
    console.error('resetPassword error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mereset kata sandi' });
  }
};

exports.updateStatus = async (req, res) => {
  try {
    const { id } = req.params;
    const { status } = req.body; // 'AKTIF' atau 'NONAKTIF'

    if (!['AKTIF', 'NONAKTIF'].includes(status)) {
      return res.status(400).json({ success: false, message: 'Status hanya boleh AKTIF atau NONAKTIF' });
    }

    const user = await User.findByPk(id);
    if (!user) {
      return res.status(404).json({ success: false, message: 'Pengguna tidak ditemukan' });
    }

    await user.update({ status });

    await LogAktivitas.create({
      pengguna_id: req.user ? req.user.id : null,
      aksi: 'UPDATE_STATUS',
      entitas: 'User',
      entitas_id: user.id,
      detail: `Ubah status akun ${user.username} menjadi ${status}`
    });

    return res.json({ success: true, message: `Status pengguna berhasil diubah menjadi ${status}` });
  } catch (error) {
    console.error('updateStatus error:', error);
    return res.status(500).json({ success: false, message: 'Gagal memperbarui status pengguna' });
  }
};
