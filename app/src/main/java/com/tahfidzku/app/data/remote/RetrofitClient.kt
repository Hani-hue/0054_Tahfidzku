package com.tahfidzku.app.data.remote

import com.tahfidzku.app.data.local.TokenDataStore
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Default IP laptop untuk HP fisik (atau http://10.0.2.2:5000/ untuk Android Emulator)
    var BASE_URL = "http://10.69.12.188:5000/"  //ntar jangan lupa diganti sesuai ip yg tertera nanti

    fun createService(tokenDataStore: TokenDataStore): TahfidzkuApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // Level.BASIC hanya mencatat method, URL, status, dan durasi (tanpa password/token di body & header)
            redactHeader("Authorization")
            level = HttpLoggingInterceptor.Level.BASIC
        }

        // Interceptor dinamis: mengubah host/port secara real-time saat user mengubah konfigurasi di aplikasi
        val dynamicHostInterceptor = Interceptor { chain ->
            var request = chain.request()
            val targetUrl = BASE_URL.toHttpUrlOrNull()
            if (targetUrl != null) {
                val newUrl = request.url.newBuilder()
                    .scheme(targetUrl.scheme)
                    .host(targetUrl.host)
                    .port(targetUrl.port)
                    .build()
                request = request.newBuilder().url(newUrl).build()
            }
            chain.proceed(request)
        }

        val authInterceptor = AuthInterceptor(tokenDataStore)
        val tokenAuthenticator = TokenAuthenticator(tokenDataStore) { BASE_URL }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(dynamicHostInterceptor)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(TahfidzkuApiService::class.java)
    }
}
