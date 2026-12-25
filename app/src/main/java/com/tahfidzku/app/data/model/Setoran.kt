package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class Setoran(
    @SerializedName("id") val id: Int,
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("ustadz_id") val ustadzId: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("jenis") val jenis: String, // ZIYADAH, SABQI, MANZIL
    @SerializedName("surah_awal") val surahAwal: Int,
    @SerializedName("ayat_awal") val ayatAwal: Int,
    @SerializedName("surah_akhir") val surahAkhir: Int,
    @SerializedName("ayat_akhir") val ayatAkhir: Int,
    @SerializedName("jumlah_ayat") val jumlahAyat: Int,
    @SerializedName("nilai_kelancaran") val nilaiKelancaran: Int,
    @SerializedName("nilai_tajwid") val nilaiTajwid: Int,
    @SerializedName("nilai_makhraj") val nilaiMakhraj: Int,
    @SerializedName("nilai_rata_rata") val nilaiRataRata: Float,
    @SerializedName("predikat") val predikat: String,
    @SerializedName("jumlah_kesalahan") val jumlahKesalahan: Int,
    @SerializedName("status") val status: String, // LULUS, ULANG
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("santri") val santri: SantriSimple? = null,
    @SerializedName("ustadz") val ustadz: UstadzSimple? = null,
    @SerializedName("surah_awal_ref") val surahAwalRef: Surah? = null,
    @SerializedName("surah_akhir_ref") val surahAkhirRef: Surah? = null
)

data class CreateSetoranRequest(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("surah_awal") val surahAwal: Int,
    @SerializedName("ayat_awal") val ayatAwal: Int,
    @SerializedName("surah_akhir") val surahAkhir: Int,
    @SerializedName("ayat_akhir") val ayatAkhir: Int,
    @SerializedName("nilai_kelancaran") val nilaiKelancaran: Int,
    @SerializedName("nilai_tajwid") val nilaiTajwid: Int,
    @SerializedName("nilai_makhraj") val nilaiMakhraj: Int,
    @SerializedName("jumlah_kesalahan") val jumlahKesalahan: Int = 0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)

data class UpdateSetoranRequest(
    @SerializedName("tanggal") val tanggal: String? = null,
    @SerializedName("jenis") val jenis: String? = null,
    @SerializedName("surah_awal") val surahAwal: Int? = null,
    @SerializedName("ayat_awal") val ayatAwal: Int? = null,
    @SerializedName("surah_akhir") val surahAkhir: Int? = null,
    @SerializedName("ayat_akhir") val ayatAkhir: Int? = null,
    @SerializedName("nilai_kelancaran") val nilaiKelancaran: Int,
    @SerializedName("nilai_tajwid") val nilaiTajwid: Int,
    @SerializedName("nilai_makhraj") val nilaiMakhraj: Int,
    @SerializedName("jumlah_kesalahan") val jumlahKesalahan: Int = 0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("catatan") val catatan: String? = null
)
