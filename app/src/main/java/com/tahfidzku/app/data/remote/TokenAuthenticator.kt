package com.tahfidzku.app.data.remote

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tahfidzku.app.data.local.TokenDataStore
import com.tahfidzku.app.data.model.ApiResponse
import com.tahfidzku.app.data.model.RefreshData
import com.tahfidzku.app.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.util.concurrent.TimeUnit

class TokenAuthenticator(
    private val tokenDataStore: TokenDataStore,
    private val baseUrlProvider: () -> String
) : Authenticator {

    private val gson = Gson()
    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
    private val refreshResponseType = object : TypeToken<ApiResponse<RefreshData>>() {}.type

    override fun authenticate(route: Route?, response: Response): Request? {
        val urlPath = response.request.url.encodedPath
        // Hindari infinite loop atau refresh yang tidak perlu pada endpoint autentikasi publik
        if (urlPath.contains("api/auth/refresh") ||
            urlPath.contains("api/auth/login") ||
            urlPath.contains("api/auth/register-wali")
        ) {
            return null
        }

        // Batasi percobaan ulang agar tidak terjadi loop tak berujung
        if (responseCount(response) >= 2) {
            return null
        }

        synchronized(this) {
            val currentAccessToken = runBlocking { tokenDataStore.getAccessToken() }
            val requestAuthHeader = response.request.header("Authorization")

            // Jika thread lain sudah memperbarui token, langsung pakai token terbaru tanpa memanggil refresh lagi
            if (!currentAccessToken.isNullOrBlank() &&
                requestAuthHeader != null &&
                requestAuthHeader != "Bearer $currentAccessToken"
            ) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenDataStore.getRefreshToken() } ?: return null

            val rawBaseUrl = baseUrlProvider().trim()
            val normalizedBaseUrl = if (rawBaseUrl.endsWith("/")) rawBaseUrl else "$rawBaseUrl/"

            val jsonBody = gson.toJson(RefreshTokenRequest(refreshToken))
            val refreshRequest = Request.Builder()
                .url("${normalizedBaseUrl}api/auth/refresh")
                .post(jsonBody.toRequestBody("application/json".toMediaTypeOrNull()))
                .header("Accept", "application/json")
                .build()

            try {
                refreshClient.newCall(refreshRequest).execute().use { refreshResponse ->
                    if (refreshResponse.isSuccessful) {
                        val responseBody = refreshResponse.body?.string()
                        if (!responseBody.isNullOrBlank()) {
                            val result: ApiResponse<RefreshData>? = gson.fromJson(
                                responseBody,
                                refreshResponseType
                            )
                            val newAccessToken = result?.data?.accessToken

                            if (!newAccessToken.isNullOrBlank()) {
                                runBlocking { tokenDataStore.updateAccessToken(newAccessToken) }
                                return response.request.newBuilder()
                                    .header("Authorization", "Bearer $newAccessToken")
                                    .build()
                            }
                        }
                    } else if (refreshResponse.code == 401 || refreshResponse.code == 403) {
                        // Sesi refresh token benar-benar ditolak server -> hapus sesi
                        runBlocking { tokenDataStore.clearSession() }
                        return null
                    }
                }
            } catch (e: Exception) {
                // Gangguan jaringan sementara / parsing error: jangan hapus sesi paksa
                e.printStackTrace()
            }

            return null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
