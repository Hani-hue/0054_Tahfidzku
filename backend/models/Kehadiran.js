const { DataTypes } = require('sequelize');
const sequelize = require('../config/database');

const Kehadiran = sequelize.define('Kehadiran', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  santri_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  halaqah_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  tanggal: {
    type: DataTypes.DATEONLY,
    allowNull: false
  },
  sesi: {
    type: DataTypes.STRING(30),
    allowNull: false,
    defaultValue: "Ba'da Subuh"
  },
  status: {
    type: DataTypes.ENUM('HADIR', 'IZIN', 'SAKIT', 'ALPA'),
    allowNull: false,
    defaultValue: 'HADIR'
  },
  keterangan: {
    type: DataTypes.STRING(255),
    allowNull: true
  }
}, {
  tableName: 'kehadiran',
  timestamps: true,
  createdAt: 'dibuat_pada',
  updatedAt: 'diperbarui_pada'
});

module.exports = Kehadiran;
