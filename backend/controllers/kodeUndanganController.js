const crypto = require('crypto');
const { Op } = require('sequelize');
const { KodeUndangan, Santri, Wali, WaliSantri } = require('../models');

// CRUDS Kode Undangan Wali (Admin)
exports.getAllKodeUndangan = async (req, res) => {
  try {
    const list = await KodeUndangan.findAll({
      include: [
        { model: Santri, as: 'santri', attributes: ['id', 'nis', 'nama_lengkap'] }
      ],
      order: [['id', 'DESC']]
    });

    return res.json({ success: true, data: list });
  } catch (error) {
    console.error('getAllKodeUndangan error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mengambil kode undangan' });
  }
};

exports.createKodeUndangan = async (req, res) => {
  try {
    const { santri_id, masa_berlaku_hari = 7 } = req.body;
    if (!santri_id) {
      return res.status(400).json({ success: false, message: 'santri_id wajib diisi' });
    }

    const santri = await Santri.findByPk(santri_id);
    if (!santri) {
      return res.status(404).json({ success: false, message: 'Santri tidak ditemukan' });
    }

    // Format kode: WALI-<4 char random hex> (contoh: WALI-A9F2)
    const randomSuffix = crypto.randomBytes(3).toString('hex').toUpperCase();
    const kode = `WALI-${santri.nis.slice(-3)}${randomSuffix}`;

    const hari = parseInt(masa_berlaku_hari, 10);
    if (isNaN(hari) || hari < 1 || hari > 365) {
      return res.status(400).json({ success: false, message: 'masa_berlaku_hari harus berupa angka antara 1 sampai 365' });
    }

    const berlakuHingga = new Date();
    berlakuHingga.setDate(berlakuHingga.getDate() + hari);

    const newCode = await KodeUndangan.create({
      kode,
      santri_id,
      dibuat_oleh: req.user ? req.user.id : null,
      berlaku_hingga: berlakuHingga,
      status: 'AKTIF'
    });

    return res.status(201).json({
      success: true,
      message: 'Kode undangan berhasil dibuat',
      data: {
        ...newCode.toJSON(),
        santri_nama: santri.nama_lengkap
      }
    });
  } catch (error) {
    console.error('createKodeUndangan error:', error);
    return res.status(500).json({ success: false, message: 'Gagal membuat kode undangan' });
  }
};

exports.revokeKodeUndangan = async (req, res) => {
  try {
    const { id } = req.params;
    const kodeRecord = await KodeUndangan.findByPk(id);
    if (!kodeRecord) {
      return res.status(404).json({ success: false, message: 'Kode undangan tidak ditemukan' });
    }

    await kodeRecord.update({ status: 'DICABUT' });
    return res.json({ success: true, message: 'Kode undangan berhasil dicabut' });
  } catch (error) {
    console.error('revokeKodeUndangan error:', error);
    return res.status(500).json({ success: false, message: 'Gagal mencabut kode undangan' });
  }
};

// Wali menambahkan anak lain dengan kode undangan (FR-11)
exports.tambahAnakWali = async (req, res) => {
  try {
    const { kode_undangan } = req.body;
    if (!kode_undangan) {
      return res.status(400).json({ success: false, message: 'Kode undangan wajib diisi' });
    }

    const wali = await Wali.findOne({ where: { pengguna_id: req.user.id } });
    if (!wali) {
      return res.status(404).json({ success: false, message: 'Profil wali tidak ditemukan' });
    }

    const invitation = await KodeUndangan.findOne({
      where: {
        kode: kode_undangan.trim().toUpperCase(),
        status: 'AKTIF',
        berlaku_hingga: { [Op.gt]: new Date() }
      }
    });

    if (!invitation) {
      return res.status(400).json({
        success: false,
        message: 'Kode undangan tidak valid, sudah dipakai, atau telah kedaluwarsa'
      });
    }

    // Hubungkan santri baru ke wali
    const [relasi, created] = await WaliSantri.findOrCreate({
      where: { wali_id: wali.id, santri_id: invitation.santri_id },
      defaults: { hubungan: 'Orang Tua' }
    });

    await invitation.update({ status: 'TERPAKAI', dipakai_oleh: wali.id });

    const santri = await Santri.findByPk(invitation.santri_id);

    return res.json({
      success: true,
      message: `Berhasil menautkan santri ${santri ? santri.nama_lengkap : ''} ke akun wali`,
      data: santri
    });
  } catch (error) {
    console.error('tambahAnakWali error:', error);
    return res.status(500).json({ success: false, message: 'Gagal menautkan anak' });
  }
};
