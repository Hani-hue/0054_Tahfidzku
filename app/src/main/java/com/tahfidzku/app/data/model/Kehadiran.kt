package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class Kehadiran(
    @SerializedName("id") val id: Int,
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("halaqah_id") val halaqahId: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("sesi") val sesi: String = "Ba'da Subuh",
    @SerializedName("status") val status: String, // HADIR, IZIN, SAKIT, ALPA
    @SerializedName("keterangan") val keterangan: String?,
    @SerializedName("santri") val santri: SantriSimple? = null,
    @SerializedName("halaqah") val halaqah: HalaqahSimple? = null
)

data class CreateKehadiranRequest(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("halaqah_id") val halaqahId: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("sesi") val sesi: String = "Ba'da Subuh",
    @SerializedName("status") val status: String,
    @SerializedName("keterangan") val keterangan: String? = null
)

data class BatchPresensiItem(
    @SerializedName("santri_id") val santriId: Int,
    @SerializedName("status") val status: String,
    @SerializedName("keterangan") val keterangan: String? = null
)

data class BatchKehadiranRequest(
    @SerializedName("halaqah_id") val halaqahId: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("sesi") val sesi: String = "Ba'da Subuh",
    @SerializedName("presensiList") val presensiList: List<BatchPresensiItem>
)

data class RekapKehadiran(
    @SerializedName("HADIR") val hadir: Int = 0,
    @SerializedName("IZIN") val izin: Int = 0,
    @SerializedName("SAKIT") val sakit: Int = 0,
    @SerializedName("ALPA") val alpa: Int = 0,
    @SerializedName("total") val total: Int = 0
)
