package com.tahfidzku.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tahfidzku.app.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tahfidzku_prefs")

data class UserSession(
    val accessToken: String?,
    val refreshToken: String?,
    val userId: Int,
    val username: String,
    val role: String,
    val namaTampil: String,
    val wajibGantiSandi: Boolean,
    val santriId: Int?,
    val waliId: Int?
) {
    val isLoggedIn: Boolean get() = !accessToken.isNullOrBlank()
}

class TokenDataStore(private val context: Context) {

    companion object {
        val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val KEY_USER_ID = intPreferencesKey("user_id")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_ROLE = stringPreferencesKey("role")
        val KEY_NAMA_TAMPIL = stringPreferencesKey("nama_tampil")
        val KEY_WAJIB_GANTI_SANDI = booleanPreferencesKey("wajib_ganti_sandi")
        val KEY_SANTRI_ID = intPreferencesKey("santri_id")
        val KEY_WALI_ID = intPreferencesKey("wali_id")
        val KEY_BASE_URL = stringPreferencesKey("base_url")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val isDarkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: false
    }

    val userSessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS_TOKEN],
            refreshToken = prefs[KEY_REFRESH_TOKEN],
            userId = prefs[KEY_USER_ID] ?: 0,
            username = prefs[KEY_USERNAME] ?: "",
            role = prefs[KEY_ROLE] ?: "",
            namaTampil = prefs[KEY_NAMA_TAMPIL] ?: "",
            wajibGantiSandi = prefs[KEY_WAJIB_GANTI_SANDI] ?: false,
            santriId = prefs[KEY_SANTRI_ID],
            waliId = prefs[KEY_WALI_ID]
        )
    }

    suspend fun getAccessToken(): String? {
        val prefs = context.dataStore.data.first()
        return prefs[KEY_ACCESS_TOKEN]
    }

    suspend fun getRefreshToken(): String? {
        val prefs = context.dataStore.data.first()
        return prefs[KEY_REFRESH_TOKEN]
    }

    suspend fun saveSession(accessToken: String, refreshToken: String, user: User) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USERNAME] = user.username
            prefs[KEY_ROLE] = user.role
            prefs[KEY_NAMA_TAMPIL] = user.namaTampil
            prefs[KEY_WAJIB_GANTI_SANDI] = user.wajibGantiSandi
            if (user.santriId != null) prefs[KEY_SANTRI_ID] = user.santriId
            if (user.waliId != null) prefs[KEY_WALI_ID] = user.waliId
        }
    }

    suspend fun updateAccessToken(newAccessToken: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = newAccessToken
        }
    }

    suspend fun setPasswordChanged() {
        context.dataStore.edit { prefs ->
            prefs[KEY_WAJIB_GANTI_SANDI] = false
        }
    }

    suspend fun getBaseUrl(): String? {
        val prefs = context.dataStore.data.first()
        return prefs[KEY_BASE_URL]
    }

    suspend fun saveBaseUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = url
        }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USERNAME)
            prefs.remove(KEY_ROLE)
            prefs.remove(KEY_NAMA_TAMPIL)
            prefs.remove(KEY_WAJIB_GANTI_SANDI)
            prefs.remove(KEY_SANTRI_ID)
            prefs.remove(KEY_WALI_ID)
        }
    }
}
