package com.example.finalproject.data.remote

import com.example.finalproject.utils.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor untuk menyisipkan Access Token (JWT) ke setiap request yang membutuhkan autentikasi.
 */
class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Lewati penambahan Bearer token jika endpoint ditandai "No-Authentication: true"
        if (originalRequest.header("No-Authentication") == "true") {
            val cleanRequest = originalRequest.newBuilder()
                .removeHeader("No-Authentication")
                .build()
            return chain.proceed(cleanRequest)
        }

        val accessToken = tokenManager.getAccessTokenBlocking()
        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!accessToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $accessToken")
        }

        return chain.proceed(requestBuilder.build())
    }
}
