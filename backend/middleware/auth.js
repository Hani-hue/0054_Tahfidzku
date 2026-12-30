const jwt = require('jsonwebtoken');
const { JWT_ACCESS_SECRET } = require('../config/auth');

/**
 * Middleware autentikasi (verifikasi identitas pengguna yang sedang login).
 * Sistem mengetahui siapa dan apa role pengguna dari payload JWT pada header
 * `Authorization: Bearer <accessToken>` yang diterbitkan saat login.
 * Setelah valid, payload disimpan ke `req.user` agar bisa dibaca oleh RBAC/controller.
 */
const verifyToken = (req, res, next) => {
  const authHeader = req.headers['authorization'];
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({
      success: false,
      message: 'Akses ditolak: Token otentikasi tidak ditemukan'
    });
  }

  const token = authHeader.split(' ')[1];
  try {
    const decoded = jwt.verify(token, JWT_ACCESS_SECRET);
    req.user = decoded; // Berisi { id, username, role, nama_tampil } dari JWT
    next();
  } catch (err) {
    return res.status(401).json({
      success: false,
      message: 'Token tidak valid atau telah kedaluwarsa',
      expired: err.name === 'TokenExpiredError'
    });
  }
};

/**
 * Middleware RBAC (Role-Based Access Control) tingkat endpoint.
 * Harus dipanggil setelah `verifyToken` karena memeriksa `req.user.role`.
 * Jika role pengguna tidak termasuk dalam daftar `roles` yang diizinkan,
 * request langsung ditolak dengan status 403 Forbidden.
 */
const requireRole = (...roles) => {
  return (req, res, next) => {
    if (!req.user || !roles.includes(req.user.role)) {
      return res.status(403).json({
        success: false,
        message: 'Akses ditolak: Anda tidak memiliki izin untuk fitur ini'
      });
    }
    next();
  };
};

module.exports = {
  verifyToken,
  requireRole
};
