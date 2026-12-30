/**
 * RBAC tingkat data (kepemilikan/cakupan data) untuk seluruh controller backend.
 * Memakai objek `req.user` (id dan role dari JWT hasil `verifyToken`) agar pengguna
 * tidak bisa mengintip atau mengubah data santri/halaqah milik orang lain lewat API.
 */
const { Op } = require('sequelize');
const { Santri, Ustadz, Halaqah, Wali, WaliSantri } = require('../models');

/**
 * Mengembalikan daftar ID halaqah yang boleh diakses pengguna.
 * - ADMIN: null (akses penuh / tidak dibatasi)
 * - USTADZ: daftar halaqah yang dibimbingnya
 * - SANTRI: halaqah tempat santri tergabung (jika ada)
 * - WALI: daftar halaqah unik dari anak-anak yang tertaut
 */
const getAuthorizedHalaqahIds = async (user) => {
  if (!user) return [];
  if (user.role === 'ADMIN') return null;

  if (user.role === 'USTADZ') {
    const ustadz = await Ustadz.findOne({ where: { pengguna_id: user.id }, attributes: ['id'] });
    if (!ustadz) return [];
    const halaqahs = await Halaqah.findAll({ where: { ustadz_id: ustadz.id }, attributes: ['id'] });
    return halaqahs.map(h => h.id);
  }

  if (user.role === 'SANTRI') {
    const santri = await Santri.findOne({ where: { pengguna_id: user.id }, attributes: ['halaqah_id'] });
    return santri && santri.halaqah_id ? [santri.halaqah_id] : [];
  }

  if (user.role === 'WALI') {
    const wali = await Wali.findOne({ where: { pengguna_id: user.id }, attributes: ['id'] });
    if (!wali) return [];
    const relasi = await WaliSantri.findAll({
      where: { wali_id: wali.id },
      include: [{ model: Santri, as: 'santri', attributes: ['halaqah_id'] }]
    });
    const uniqueIds = new Set(
      relasi.map(r => r.santri && r.santri.halaqah_id).filter(Boolean)
    );
    return Array.from(uniqueIds);
  }

  return [];
};

/**
 * Mengembalikan daftar ID santri yang boleh diakses pengguna.
 * - ADMIN: null (akses penuh / tidak dibatasi)
 * - USTADZ: seluruh santri di halaqah binaannya
 * - SANTRI: hanya dirinya sendiri
 * - WALI: seluruh anak yang tertaut melalui tabel wali_santri
 */
const getAuthorizedSantriIds = async (user) => {
  if (!user) return [];
  if (user.role === 'ADMIN') return null;

  if (user.role === 'SANTRI') {
    const santri = await Santri.findOne({ where: { pengguna_id: user.id }, attributes: ['id'] });
    return santri ? [santri.id] : [];
  }

  if (user.role === 'WALI') {
    const wali = await Wali.findOne({ where: { pengguna_id: user.id }, attributes: ['id'] });
    if (!wali) return [];
    const relasi = await WaliSantri.findAll({ where: { wali_id: wali.id }, attributes: ['santri_id'] });
    return relasi.map(r => r.santri_id);
  }

  if (user.role === 'USTADZ') {
    const halaqahIds = await getAuthorizedHalaqahIds(user);
    if (halaqahIds.length === 0) return [];
    const santris = await Santri.findAll({
      where: { halaqah_id: { [Op.in]: halaqahIds } },
      attributes: ['id']
    });
    return santris.map(s => s.id);
  }

  return [];
};

/**
 * Mengecek apakah pengguna (`req.user`) berhak mengakses satu data santri tertentu.
 */
const canAccessSantri = async (user, santriId) => {
  const idNum = parseInt(santriId, 10);
  if (isNaN(idNum)) return false;
  const allowedIds = await getAuthorizedSantriIds(user);
  if (allowedIds === null) return true;
  return allowedIds.includes(idNum);
};

/**
 * Mengecek apakah pengguna (`req.user`) berhak mengakses satu data halaqah tertentu.
 */
const canAccessHalaqah = async (user, halaqahId) => {
  const idNum = parseInt(halaqahId, 10);
  if (isNaN(idNum)) return false;
  const allowedIds = await getAuthorizedHalaqahIds(user);
  if (allowedIds === null) return true;
  return allowedIds.includes(idNum);
};

module.exports = {
  getAuthorizedHalaqahIds,
  getAuthorizedSantriIds,
  canAccessSantri,
  canAccessHalaqah
};
