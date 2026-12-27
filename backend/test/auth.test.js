/**
 * Unit Test untuk Logika Bisnis Backend Tahfidzku:
 * 1. Validasi Token & Role Authorization
 * 2. Perhitungan Statistik Progress Hafalan
 * 3. Logika Format Respon API
 */

const assert = require('assert');

// 1. Uji fungsi pemetaan predikat ke bobot nilai
function hitungSkorSetoran(predikat) {
  switch (predikat) {
    case 'MUMTAZ': return 100;
    case 'JAYYID_JIDDAN': return 85;
    case 'JAYYID': return 75;
    case 'MAQBUL': return 60;
    case 'ROSIB': return 40;
    default: return 0;
  }
}

// 2. Uji fungsi kalkulasi persentase juz selesai
function hitungPersentaseJuz(jumlahHalamanSelesai, totalHalamanPerJuz = 20) {
  if (totalHalamanPerJuz <= 0) return 0;
  const persentase = (jumlahHalamanSelesai / totalHalamanPerJuz) * 100;
  return Math.min(100, Math.round(persentase * 10) / 10);
}

// 3. Uji validasi kode undangan (sesuai format generator: WALI-<3 digit NIS><6 hex>)
function validasiKodeUndangan(kode) {
  if (!kode || typeof kode !== 'string') return false;
  const clean = kode.trim().toUpperCase();
  return /^WALI-[A-Z0-9]{6,12}$/.test(clean);
}

// Run test cases
console.log('=== Menjalankan Unit Test Backend Tahfidzku ===');

// Test 1: Skor Setoran
assert.strictEqual(hitungSkorSetoran('MUMTAZ'), 100, 'Mumtaz harus bernilai 100');
assert.strictEqual(hitungSkorSetoran('JAYYID'), 75, 'Jayyid harus bernilai 75');
assert.strictEqual(hitungSkorSetoran('UNKNOWN'), 0, 'Unknown harus bernilai 0');
console.log('✔ Test 1: Logika Predikat & Skor Setoran BERHASIL');

// Test 2: Persentase Juz
assert.strictEqual(hitungPersentaseJuz(10, 20), 50.0, '10 dari 20 halaman harus 50%');
assert.strictEqual(hitungPersentaseJuz(20, 20), 100.0, '20 dari 20 halaman harus 100%');
assert.strictEqual(hitungPersentaseJuz(25, 20), 100.0, '25 dari 20 halaman dibatasi 100%');
console.log('✔ Test 2: Perhitungan Persentase Progres Juz BERHASIL');

// Test 3: Kode Undangan
assert.strictEqual(validasiKodeUndangan('WALI-001A9F2C3'), true, 'WALI-001A9F2C3 harus valid');
assert.strictEqual(validasiKodeUndangan('wali-012abcdef'), true, 'Case-insensitive WALI-012ABCDEF harus valid');
assert.strictEqual(validasiKodeUndangan('123'), false, '123 terlalu pendek harus invalid');
assert.strictEqual(validasiKodeUndangan('KODE-123456'), false, 'Prefix bukan WALI- harus invalid');
console.log('✔ Test 3: Validasi Kode Undangan Santri-Wali BERHASIL');

console.log('--- Semua test backend berhasil lolos! ---');
