package com.example.finalproject.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "weariq_auth_prefs")

/**
 * TokenManager menggunakan DataStore Preferences untuk menyimpan sesi autentikasi:
 * - access_token (JWT berumur pendek)
 * - refresh_token (JWT rotasi berumur panjang)
 * - user_id, nama_lengkap, username, dan role
 *
 * Juga menyediakan sessionExpiredEvent agar UI/NavGraph otomatis redirect ke AuthScreen
 * ketika TokenAuthenticator mendeteksi refresh token invalid/kedaluwarsa.
 */
class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("user_id")
        private val FULL_NAME_KEY = stringPreferencesKey("nama_lengkap")
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
    }

    private val _sessionExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<Unit> = _sessionExpiredEvent.asSharedFlow()

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[ACCESS_TOKEN_KEY]
    }

    val refreshTokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN_KEY]
    }

    val userIdFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }

    val fullNameFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[FULL_NAME_KEY]
    }

    val usernameFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USERNAME_KEY]
    }

    val userRoleFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ROLE_KEY]
    }

    /**
     * Menyimpan sesi autentikasi lengkap setelah login/register berhasil.
     */
    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        role: String,
        userId: String = "",
        fullName: String = "",
        username: String = ""
    ) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
            preferences[USER_ROLE_KEY] = role
            preferences[USER_ID_KEY] = userId
            preferences[FULL_NAME_KEY] = fullName
            preferences[USERNAME_KEY] = username
        }
    }

    /**
     * Memperbarui access_token dan refresh_token baru hasil auto-refresh.
     */
    suspend fun updateTokens(accessToken: String, refreshToken: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                preferences[REFRESH_TOKEN_KEY] = refreshToken
            }
        }
    }

    fun updateTokensBlocking(accessToken: String, refreshToken: String? = null) = runBlocking {
        updateTokens(accessToken, refreshToken)
    }

    /**
     * Mengambil access_token secara sinkron (blocking) untuk OkHttp Interceptor/Authenticator.
     */
    fun getAccessTokenBlocking(): String? = runBlocking {
        accessTokenFlow.firstOrNull()
    }

    /**
     * Mengambil refresh_token secara sinkron (blocking) untuk OkHttp Authenticator.
     */
    fun getRefreshTokenBlocking(): String? = runBlocking {
        refreshTokenFlow.firstOrNull()
    }

    fun emitSessionExpired() {
        _sessionExpiredEvent.tryEmit(Unit)
    }

    /**
     * Menghapus seluruh sesi saat logout atau ketika refresh_token sudah kedaluwarsa/invalid.
     */
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(FULL_NAME_KEY)
            preferences.remove(USERNAME_KEY)
            preferences.remove(USER_ROLE_KEY)
        }
    }

    fun clearSessionAndNotifyExpiredBlocking() = runBlocking {
        clearSession()
        emitSessionExpired()
    }
}
