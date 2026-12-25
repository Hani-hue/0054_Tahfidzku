package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class Santri(
    @SerializedName("id") val id: Int,
    @SerializedName("pengguna_id") val penggunaId: Int?,
    @SerializedName("nis") val nis: String,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("angkatan") val angkatan: String?,
    @SerializedName("halaqah_id") val halaqahId: Int?,
    @SerializedName("nama_wali") val namaWali: String?,
    @SerializedName("kontak_wali") val kontakWali: String?,
    @SerializedName("halaqah") val halaqah: HalaqahSimple? = null,
    @SerializedName("user") val user: UserSimple? = null
) {
    val halaqahNama: String get() = halaqah?.nama ?: ""
}

data class HalaqahSimple(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("jadwal") val jadwal: String?
)

data class UserSimple(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("status") val status: String,
    @SerializedName("wajib_ganti_sandi") val wajibGantiSandi: Boolean
)

data class CreateSantriRequest(
    @SerializedName("nis") val nis: String,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("angkatan") val angkatan: String?,
    @SerializedName("halaqah_id") val halaqahId: Int?,
    @SerializedName("nama_wali") val namaWali: String?,
    @SerializedName("kontak_wali") val kontakWali: String?
)

data class UpdateSantriRequest(
    @SerializedName("nis") val nis: String? = null,
    @SerializedName("nama_lengkap") val namaLengkap: String?,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    @SerializedName("angkatan") val angkatan: String?,
    @SerializedName("halaqah_id") val halaqahId: Int?,
    @SerializedName("nama_wali") val namaWali: String?,
    @SerializedName("kontak_wali") val kontakWali: String?
)

data class CsvSantriItem(
    @SerializedName("nis") val nis: String,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("angkatan") val angkatan: String? = null,
    @SerializedName("nama_wali") val namaWali: String? = null,
    @SerializedName("kontak_wali") val kontakWali: String? = null
)

data class ImportCsvRequest(
    @SerializedName("dataList") val dataList: List<CsvSantriItem>
)
