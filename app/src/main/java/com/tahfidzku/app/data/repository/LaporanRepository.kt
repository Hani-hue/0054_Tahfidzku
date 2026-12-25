package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface LaporanRepository {
    suspend fun getLaporan(
        santriId: Int? = null,
        halaqahId: Int? = null,
        tanggalMulai: String? = null,
        tanggalSelesai: String? = null
    ): Result<List<LaporanSantri>>

    suspend fun getKodeUndanganList(): Result<List<KodeUndangan>>
    suspend fun createKodeUndangan(santriId: Int): Result<KodeUndangan>
    suspend fun revokeKodeUndangan(id: Int): Result<Unit>
    suspend fun tambahAnakWali(kode: String): Result<Santri>
    suspend fun getPenggunaByRole(role: String? = null): Result<List<User>>
    suspend fun resetSandiUser(userId: Int): Result<Unit>
    suspend fun updateStatusUser(userId: Int, status: String): Result<Unit>
}

class NetworkLaporanRepository(private val apiService: TahfidzkuApiService) : LaporanRepository {
    override suspend fun getLaporan(
        santriId: Int?,
        halaqahId: Int?,
        tanggalMulai: String?,
        tanggalSelesai: String?
    ): Result<List<LaporanSantri>> {
        return try {
            val response = apiService.getLaporan(santriId, halaqahId, tanggalMulai, tanggalSelesai)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat laporan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getKodeUndanganList(): Result<List<KodeUndangan>> {
        return try {
            val response = apiService.getAllKodeUndangan()
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat kode undangan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createKodeUndangan(santriId: Int): Result<KodeUndangan> {
        return try {
            val response = apiService.createKodeUndangan(CreateKodeRequest(santriId))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal membuat kode undangan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun revokeKodeUndangan(id: Int): Result<Unit> {
        return try {
            val response = apiService.revokeKodeUndangan(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mencabut kode undangan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun tambahAnakWali(kode: String): Result<Santri> {
        return try {
            val response = apiService.tambahAnakWali(TambahAnakRequest(kode))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menautkan anak"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPenggunaByRole(role: String?): Result<List<User>> {
        return try {
            val response = apiService.getPenggunaByRole(role)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat daftar akun"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetSandiUser(userId: Int): Result<Unit> {
        return try {
            val response = apiService.resetSandi(userId, ResetPasswordRequest())
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal reset kata sandi"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStatusUser(userId: Int, status: String): Result<Unit> {
        return try {
            val response = apiService.updateStatusPengguna(userId, UpdateStatusRequest(status))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengubah status akun"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
