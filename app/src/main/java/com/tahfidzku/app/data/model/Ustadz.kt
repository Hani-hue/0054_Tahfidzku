package com.tahfidzku.app.data.model

import com.google.gson.annotations.SerializedName

data class Ustadz(
    @SerializedName("id") val id: Int,
    @SerializedName("pengguna_id") val penggunaId: Int?,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("kontak") val kontak: String?,
    @SerializedName("halaqah") val halaqah: List<HalaqahSimple>? = null,
    @SerializedName("user") val user: UserSimple? = null
)

data class CreateUstadzRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("kontak") val kontak: String?,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String? = null
)

data class UpdateUstadzRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String?,
    @SerializedName("kontak") val kontak: String?,
    @SerializedName("username") val username: String? = null
)

data class CsvUstadzItem(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("kontak") val kontak: String? = null,
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String? = null
)

data class ImportCsvUstadzRequest(
    @SerializedName("ustadzList") val ustadzList: List<CsvUstadzItem>
)
