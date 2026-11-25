package com.example.finalproject.data.remote

import android.content.Context
import com.example.finalproject.data.repository.WearIqRepository
import com.example.finalproject.utils.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Singleton / Factory untuk menginisialisasi Retrofit Client beserta:
 * - HostFallbackInterceptor (memprioritaskan 127.0.0.1 via adb reverse lalu 10.0.2.2)
 * - AuthInterceptor (penyisipan JWT Access Token)
 * - TokenAuthenticator (auto-refresh Access Token menggunakan Refresh Token saat 401)
 * - HttpLoggingInterceptor (monitoring request & response API)
 *
 * Menyediakan 2 client terautentikasi (main & khusus AI dengan readTimeout 50s) serta
 * 1 client refresh terpisah tanpa TokenAuthenticator untuk mencegah recursion loop.
 */
object ApiClient {

    const val BASE_URL = "http://10.0.2.2:8000/api/"

    @Volatile
    private var apiServiceInstance: ApiService? = null

    @Volatile
    private var aiApiServiceInstance: ApiService? = null

    @Volatile
    private var tokenManagerInstance: TokenManager? = null

    @Volatile
    private var repositoryInstance: WearIqRepository? = null

    fun getTokenManager(context: Context): TokenManager {
        return tokenManagerInstance ?: synchronized(this) {
            tokenManagerInstance ?: TokenManager(context.applicationContext).also {
                tokenManagerInstance = it
            }
        }
    }

    fun getApiService(context: Context): ApiService {
        return apiServiceInstance ?: synchronized(this) {
            if (apiServiceInstance == null) {
                initServices(getTokenManager(context))
            }
            apiServiceInstance!!
        }
    }

    fun getAiApiService(context: Context): ApiService {
        return aiApiServiceInstance ?: synchronized(this) {
            if (aiApiServiceInstance == null) {
                initServices(getTokenManager(context))
            }
            aiApiServiceInstance!!
        }
    }

    fun getRepository(context: Context): WearIqRepository {
        return repositoryInstance ?: synchronized(this) {
            repositoryInstance ?: WearIqRepository(
                apiService = getApiService(context),
                tokenManager = getTokenManager(context),
                aiApiService = getAiApiService(context)
            ).also {
                repositoryInstance = it
            }
        }
    }

    private fun initServices(tokenManager: TokenManager) {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val fallbackInterceptor = HostFallbackInterceptor()

        // Client khusus untuk refresh token (tanpa AuthInterceptor & tanpa TokenAuthenticator)
        val refreshOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(fallbackInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        val refreshApiService: ApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(refreshOkHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }

        val authInterceptor = AuthInterceptor(tokenManager)
        val tokenAuthenticator = TokenAuthenticator(
            tokenManager = tokenManager,
            refreshApiProvider = { refreshApiService }
        )

        // Client utama untuk seluruh endpoint standar POS
        val mainOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(fallbackInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()

        // Client khusus AI Insights dengan readTimeout 50 detik + TokenAuthenticator
        val aiOkHttpClient = OkHttpClient.Builder()
            .addInterceptor(fallbackInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator)
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(50, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .build()

        apiServiceInstance = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(mainOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        aiApiServiceInstance = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(aiOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

/**
 * HostFallbackInterceptor:
 * Mengoptimalkan konektivitas jaringan antara Android Emulator / Device fisik dan Backend:
 * 1. 127.0.0.1 via `adb reverse tcp:8000 tcp:8000` adalah rute paling cepat (<1ms) dan bebas firewall.
 *    Jika adb reverse tidak aktif, socket akan langsung menolak (refused) dalam ~2ms tanpa timeout.
 * 2. 10.0.2.2 adalah gateway virtual loopback emulator Android ke localhost PC host.
 * 3. Jika gagal pada host aktif, host di-reset agar tidak terkunci pada host yang mati.
 */
class HostFallbackInterceptor : Interceptor {

    companion object {
        @Volatile
        var activeHost: String? = null

        // 127.0.0.1 diprioritaskan karena instan via adb reverse.
        // 10.0.2.2 sebagai fallback gateway emulator bawaan Android.
        private val CANDIDATE_HOSTS = listOf("127.0.0.1", "10.0.2.2")
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url

        val hostsToTry = mutableListOf<String>()
        activeHost?.let { hostsToTry.add(it) }
        for (host in CANDIDATE_HOSTS) {
            if (!hostsToTry.contains(host)) {
                hostsToTry.add(host)
            }
        }

        var lastException: IOException? = null

        for (host in hostsToTry) {
            val newUrl = originalUrl.newBuilder().host(host).build()
            val newRequest = originalRequest.newBuilder().url(newUrl).build()

            try {
                val response = chain.proceed(newRequest)
                if (response.isSuccessful || response.code < 500) {
                    activeHost = host
                }
                return response
            } catch (e: IOException) {
                lastException = e
                if (activeHost == host) {
                    activeHost = null
                }
            }
        }

        throw IOException(
            "Tidak dapat terhubung ke server backend (port 8000). " +
            "Pastikan backend aktif ('npm start') dan jalankan 'adb reverse tcp:8000 tcp:8000' pada terminal.",
            lastException
        )
    }
}
