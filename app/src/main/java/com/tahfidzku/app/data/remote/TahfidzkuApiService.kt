package com.tahfidzku.app.data.remote

import com.tahfidzku.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface TahfidzkuApiService {

    // --- AUTENTIKASI ---
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): Response<ApiResponse<RefreshData>>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Unit>>

    @POST("api/auth/register-wali")
    suspend fun registerWali(@Body request: RegisterWaliRequest): Response<ApiResponse<LoginData>>

    @PUT("api/auth/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Unit>>

    // --- SANTRI ---
    @GET("api/santri")
    suspend fun getAllSantri(
        @Query("search") search: String? = null,
        @Query("halaqah_id") halaqahId: Int? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): Response<ApiResponse<List<Santri>>>

    @GET("api/santri/{id}")
    suspend fun getSantriById(@Path("id") id: Int): Response<ApiResponse<Santri>>

    @POST("api/santri")
    suspend fun createSantri(@Body request: CreateSantriRequest): Response<ApiResponse<Santri>>

    @PUT("api/santri/{id}")
    suspend fun updateSantri(@Path("id") id: Int, @Body request: UpdateSantriRequest): Response<ApiResponse<Santri>>

    @DELETE("api/santri/{id}")
    suspend fun deleteSantri(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @POST("api/santri/import-csv")
    suspend fun importCsvSantri(@Body request: ImportCsvRequest): Response<ApiResponse<Unit>>

    // --- USTADZ ---
    @GET("api/ustadz")
    suspend fun getAllUstadz(@Query("search") search: String? = null): Response<ApiResponse<List<Ustadz>>>

    @GET("api/ustadz/{id}")
    suspend fun getUstadzById(@Path("id") id: Int): Response<ApiResponse<Ustadz>>

    @POST("api/ustadz")
    suspend fun createUstadz(@Body request: CreateUstadzRequest): Response<ApiResponse<Ustadz>>

    @POST("api/ustadz/import-csv")
    suspend fun importCsvUstadz(@Body request: ImportCsvUstadzRequest): Response<ApiResponse<Unit>>

    @PUT("api/ustadz/{id}")
    suspend fun updateUstadz(@Path("id") id: Int, @Body request: UpdateUstadzRequest): Response<ApiResponse<Ustadz>>

    @DELETE("api/ustadz/{id}")
    suspend fun deleteUstadz(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- HALAQAH ---
    @GET("api/halaqah")
    suspend fun getAllHalaqah(@Query("search") search: String? = null): Response<ApiResponse<List<Halaqah>>>

    @GET("api/halaqah/{id}")
    suspend fun getHalaqahById(@Path("id") id: Int): Response<ApiResponse<Halaqah>>

    @POST("api/halaqah")
    suspend fun createHalaqah(@Body request: CreateHalaqahRequest): Response<ApiResponse<Halaqah>>

    @PUT("api/halaqah/{id}")
    suspend fun updateHalaqah(@Path("id") id: Int, @Body request: CreateHalaqahRequest): Response<ApiResponse<Halaqah>>

    @DELETE("api/halaqah/{id}")
    suspend fun deleteHalaqah(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @POST("api/halaqah/{id}/assign-santri")
    suspend fun assignSantri(@Path("id") id: Int, @Body request: AssignSantriRequest): Response<ApiResponse<Unit>>

    // --- SETORAN HAFALAN ---
    @GET("api/setoran")
    suspend fun getAllSetoran(
        @Query("santri_id") santriId: Int? = null,
        @Query("jenis") jenis: String? = null,
        @Query("status") status: String? = null,
        @Query("surah") surah: Int? = null,
        @Query("tanggal_awal") tanggalAwal: String? = null,
        @Query("tanggal_akhir") tanggalAkhir: String? = null,
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 30
    ): Response<ApiResponse<List<Setoran>>>

    @GET("api/setoran/{id}")
    suspend fun getSetoranById(@Path("id") id: Int): Response<ApiResponse<Setoran>>

    @POST("api/setoran")
    suspend fun createSetoran(@Body request: CreateSetoranRequest): Response<ApiResponse<Setoran>>

    @PUT("api/setoran/{id}")
    suspend fun updateSetoran(@Path("id") id: Int, @Body request: UpdateSetoranRequest): Response<ApiResponse<Setoran>>

    @DELETE("api/setoran/{id}")
    suspend fun deleteSetoran(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- TARGET HAFALAN ---
    @GET("api/target")
    suspend fun getAllTarget(
        @Query("tipe") tipe: String? = null,
        @Query("subjek_id") subjekId: Int? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<TargetHafalan>>>

    @POST("api/target")
    suspend fun createTarget(@Body request: CreateTargetRequest): Response<ApiResponse<TargetHafalan>>

    @PUT("api/target/{id}")
    suspend fun updateTarget(@Path("id") id: Int, @Body request: CreateTargetRequest): Response<ApiResponse<TargetHafalan>>

    @DELETE("api/target/{id}")
    suspend fun deleteTarget(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- KEHADIRAN HALAQAH ---
    @GET("api/kehadiran")
    suspend fun getAllKehadiran(
        @Query("santri_id") santriId: Int? = null,
        @Query("halaqah_id") halaqahId: Int? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("tanggal_awal") tanggalAwal: String? = null,
        @Query("tanggal_akhir") tanggalAkhir: String? = null,
        @Query("sesi") sesi: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<Kehadiran>>>

    @GET("api/kehadiran/rekap")
    suspend fun getRekapKehadiran(
        @Query("halaqah_id") halaqahId: Int? = null,
        @Query("santri_id") santriId: Int? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("tanggal_awal") tanggalAwal: String? = null,
        @Query("tanggal_akhir") tanggalAkhir: String? = null,
        @Query("sesi") sesi: String? = null
    ): Response<ApiResponse<RekapKehadiran>>

    @POST("api/kehadiran")
    suspend fun createKehadiran(@Body request: CreateKehadiranRequest): Response<ApiResponse<Kehadiran>>

    @POST("api/kehadiran/batch")
    suspend fun createBatchKehadiran(@Body request: BatchKehadiranRequest): Response<ApiResponse<Unit>>

    @PUT("api/kehadiran/{id}")
    suspend fun updateKehadiran(@Path("id") id: Int, @Body request: CreateKehadiranRequest): Response<ApiResponse<Kehadiran>>

    @DELETE("api/kehadiran/{id}")
    suspend fun deleteKehadiran(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- PROGRESS & MONITORING ---
    @GET("api/progress/santri/{id}")
    suspend fun getSantriProgress(@Path("id") id: Int): Response<ApiResponse<SantriProgressData>>

    @GET("api/progress/halaqah/{id}/target-rekap")
    suspend fun getHalaqahProgressReport(@Path("id") id: Int): Response<ApiResponse<HalaqahProgressReport>>

    @GET("api/progress/perlu-perhatian")
    suspend fun getSantriPerluPerhatian(
        @Query("halaqah_id") halaqahId: Int? = null,
        @Query("batas_hari") batasHari: Int = 7
    ): Response<ApiResponse<List<SantriPerluPerhatian>>>

    // --- LAPORAN ---
    @GET("api/laporan")
    suspend fun getLaporan(
        @Query("santri_id") santriId: Int? = null,
        @Query("halaqah_id") halaqahId: Int? = null,
        @Query("tanggal_mulai") tanggalMulai: String? = null,
        @Query("tanggal_selesai") tanggalSelesai: String? = null
    ): Response<ApiResponse<List<LaporanSantri>>>

    // --- SURAH ---
    @GET("api/surah")
    suspend fun getAllSurah(): Response<ApiResponse<List<Surah>>>

    // --- KODE UNDANGAN ---
    @GET("api/kode-undangan")
    suspend fun getAllKodeUndangan(): Response<ApiResponse<List<KodeUndangan>>>

    @POST("api/kode-undangan")
    suspend fun createKodeUndangan(@Body request: CreateKodeRequest): Response<ApiResponse<KodeUndangan>>

    @DELETE("api/kode-undangan/{id}")
    suspend fun revokeKodeUndangan(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @POST("api/kode-undangan/tambah-anak")
    suspend fun tambahAnakWali(@Body request: TambahAnakRequest): Response<ApiResponse<Santri>>

    // --- PENGGUNA (ADMIN) ---
    @GET("api/pengguna")
    suspend fun getPenggunaByRole(@Query("role") role: String? = null): Response<ApiResponse<List<User>>>

    @POST("api/pengguna/{id}/reset-sandi")
    suspend fun resetSandi(
        @Path("id") id: Int,
        @Body request: ResetPasswordRequest
    ): Response<ApiResponse<Unit>>

    @PUT("api/pengguna/{id}/status")
    suspend fun updateStatusPengguna(
        @Path("id") id: Int,
        @Body request: UpdateStatusRequest
    ): Response<ApiResponse<Unit>>
}
