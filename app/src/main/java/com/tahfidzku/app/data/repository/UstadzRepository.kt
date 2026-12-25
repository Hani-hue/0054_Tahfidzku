package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService

interface UstadzRepository {
    suspend fun getUstadzList(search: String? = null): Result<List<Ustadz>>
    suspend fun createUstadz(request: CreateUstadzRequest): Result<Ustadz>
    suspend fun updateUstadz(id: Int, request: UpdateUstadzRequest): Result<Ustadz>
    suspend fun deleteUstadz(id: Int): Result<Unit>
    suspend fun importCsvUstadz(items: List<CsvUstadzItem>): Result<String>
}

class NetworkUstadzRepository(private val apiService: TahfidzkuApiService) : UstadzRepository {
    override suspend fun getUstadzList(search: String?): Result<List<Ustadz>> {
        return try {
            val response = apiService.getAllUstadz(search)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memuat ustadz"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createUstadz(request: CreateUstadzRequest): Result<Ustadz> {
        return try {
            val response = apiService.createUstadz(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal membuat ustadz"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUstadz(id: Int, request: UpdateUstadzRequest): Result<Ustadz> {
        return try {
            val response = apiService.updateUstadz(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal memperbarui ustadz"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteUstadz(id: Int): Result<Unit> {
        return try {
            val response = apiService.deleteUstadz(id)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal menghapus ustadz"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun importCsvUstadz(items: List<CsvUstadzItem>): Result<String> {
        return try {
            val response = apiService.importCsvUstadz(ImportCsvUstadzRequest(items))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Impor CSV ustadz berhasil")
            } else {
                Result.failure(Exception(response.body()?.message ?: "Gagal mengimpor CSV ustadz"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
