package com.tahfidzku.app.data.repository

import com.tahfidzku.app.data.local.TokenDataStore
import com.tahfidzku.app.data.local.UserSession
import com.tahfidzku.app.data.model.*
import com.tahfidzku.app.data.remote.TahfidzkuApiService
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import retrofit2.Response

interface AuthRepository {
    val sessionStream: Flow<UserSession>
    suspend fun login(request: LoginRequest): Result<User>
    suspend fun registerWali(request: RegisterWaliRequest): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun changePassword(request: ChangePasswordRequest): Result<Unit>
}

class NetworkAuthRepository(
    private val apiService: TahfidzkuApiService,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    override val sessionStream: Flow<UserSession> = tokenDataStore.userSessionFlow

    private fun <T> extractErrorMessage(response: Response<ApiResponse<T>>, fallback: String): String {
        val bodyMessage = response.body()?.message
        if (!bodyMessage.isNullOrBlank()) return bodyMessage

        val rawError = response.errorBody()?.string().orEmpty()
        if (rawError.isBlank()) return fallback

        return try {
            val json = JSONObject(rawError)
            json.optString("message").ifBlank { fallback }
        } catch (_: Exception) {
            fallback
        }
    }

    override suspend fun login(request: LoginRequest): Result<User> {
        return try {
            val response = apiService.login(request)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data!!
                tokenDataStore.saveSession(data.accessToken, data.refreshToken, data.user)
                Result.success(data.user)
            } else {
                val err = extractErrorMessage(response, "Username atau kata sandi salah")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registerWali(request: RegisterWaliRequest): Result<User> {
        return try {
            val response = apiService.registerWali(request)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()?.data!!
                tokenDataStore.saveSession(data.accessToken, data.refreshToken, data.user)
                Result.success(data.user)
            } else {
                val err = extractErrorMessage(response, "Gagal mendaftar wali")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            val refreshToken = tokenDataStore.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                apiService.logout(RefreshTokenRequest(refreshToken))
            }
            tokenDataStore.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            tokenDataStore.clearSession()
            Result.success(Unit)
        }
    }

    override suspend fun changePassword(request: ChangePasswordRequest): Result<Unit> {
        return try {
            val response = apiService.changePassword(request)
            if (response.isSuccessful && response.body()?.success == true) {
                tokenDataStore.setPasswordChanged()
                Result.success(Unit)
            } else {
                val err = extractErrorMessage(response, "Gagal mengubah kata sandi")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
