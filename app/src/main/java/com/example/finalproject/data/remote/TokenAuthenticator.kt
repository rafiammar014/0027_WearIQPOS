package com.example.finalproject.data.remote

import android.util.Log
import com.example.finalproject.data.model.RefreshTokenRequest
import com.example.finalproject.utils.TokenManager
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * OkHttp Authenticator untuk menangani HTTP 401 Unauthorized secara otomatis:
 * 1. Mengabaikan endpoint auth publik (/auth/login, /auth/register, /auth/refresh, /auth/logout).
 * 2. Mencegah infinite loop apabila request sudah pernah di-retry >= 1 kali via priorResponse.
 * 3. Menggunakan synchronized(this) agar request paralel yang terkena 401 bersamaan
 *    cukup melakukan satu kali refresh token.
 * 4. Memanggil POST /api/auth/refresh secara sinkron (.execute()) memakai client terpisah.
 * 5. Menyimpan token baru atau membersihkan sesi & memicu auto-logout jika refresh gagal.
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiProvider: () -> ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/auth/logout")
        ) {
            return null
        }

        // Hitung jumlah retry sebelumnya; jika sudah >= 1 kali retry, hentikan agar tidak infinite loop
        if (priorRetryCount(response) >= 1) {
            Log.w(TAG, "Retry 401 sudah mencapai batas untuk $path. Membersihkan sesi.")
            tokenManager.clearSessionAndNotifyExpiredBlocking()
            return null
        }

        synchronized(this) {
            val currentAccessToken = tokenManager.getAccessTokenBlocking()
            val requestAuthHeader = response.request.header("Authorization")
            val requestAccessToken = requestAuthHeader?.removePrefix("Bearer ")?.trim()

            // Jika thread lain sudah memperbarui token di DataStore, langsung ulangi request dengan token baru
            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != requestAccessToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshTokenBlocking()
            if (refreshToken.isNullOrBlank()) {
                Log.w(TAG, "Refresh token kosong. Memaksa logout.")
                tokenManager.clearSessionAndNotifyExpiredBlocking()
                return null
            }

            return try {
                val refreshResponse = refreshApiProvider()
                    .refreshTokenCall(RefreshTokenRequest(refreshToken = refreshToken))
                    .execute()

                val envelope = refreshResponse.body()
                val tokenData = envelope?.data

                if (refreshResponse.isSuccessful &&
                    envelope?.success == true &&
                    tokenData != null &&
                    tokenData.accessToken.isNotBlank()
                ) {
                    tokenManager.updateTokensBlocking(
                        accessToken = tokenData.accessToken,
                        refreshToken = tokenData.refreshToken
                    )

                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${tokenData.accessToken}")
                        .build()
                } else {
                    Log.w(TAG, "Refresh token ditolak server (HTTP ${refreshResponse.code()}). Sesi berakhir.")
                    tokenManager.clearSessionAndNotifyExpiredBlocking()
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gagal melakukan refresh token", e)
                tokenManager.clearSessionAndNotifyExpiredBlocking()
                null
            }
        }
    }

    private fun priorRetryCount(response: Response): Int {
        var retries = 0
        var prior = response.priorResponse
        while (prior != null) {
            retries++
            prior = prior.priorResponse
        }
        return retries
    }

    companion object {
        private const val TAG = "TokenAuthenticator"
    }
}
