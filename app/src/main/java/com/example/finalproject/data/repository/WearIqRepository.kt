package com.example.finalproject.data.repository

import com.example.finalproject.data.model.*
import com.example.finalproject.data.remote.ApiService
import com.example.finalproject.utils.TokenManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import com.google.gson.JsonParser

class WearIqRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager,
    private val aiApiService: ApiService = apiService
) {
    val accessTokenFlow: Flow<String?> = tokenManager.accessTokenFlow
    val userRoleFlow: Flow<String?> = tokenManager.userRoleFlow

    suspend fun login(email: String, password: String): Result<LoginResponse> =
        safeApiCall { apiService.login(LoginRequest(email, password)) }.onSuccess {
            tokenManager.saveSession(
                accessToken = it.accessToken,
                refreshToken = it.refreshToken,
                role = it.user.role,
                userId = it.user.id,
                fullName = it.user.displayName,
                username = it.user.username
            )
        }

    suspend fun register(fullName: String, username: String, email: String, password: String, role: String): Result<LoginResponse> =
        safeApiCall { apiService.register(RegisterRequest(fullName, username, email, password, role)) }.onSuccess {
            tokenManager.saveSession(
                accessToken = it.accessToken,
                refreshToken = it.refreshToken,
                role = it.user.role,
                userId = it.user.id,
                fullName = it.user.displayName,
                username = it.user.username
            )
        }

    suspend fun logout() {
        try {
            val refreshToken = tokenManager.refreshTokenFlow.firstOrNull()
            val body = refreshToken?.takeIf { it.isNotBlank() }?.let { mapOf("refresh_token" to it) }
            apiService.logout(body)
        } catch (_: Exception) {
            // Tetap bersihkan sesi lokal walau jaringan offline / server tidak terjangkau
        } finally {
            tokenManager.clearSession()
        }
    }
    suspend fun getUsers(search: String? = null, role: String? = null): Result<List<User>> =
        safeEnvelopeApiCall { apiService.getUsers(search?.ifBlank { null }, role?.ifBlank { null }) }
    suspend fun createUser(request: CreateUserRequest): Result<User> =
        safeEnvelopeApiCall { apiService.createUser(request) }
    suspend fun updateUser(id: String, request: UpdateUserRequest): Result<User> =
        safeEnvelopeApiCall { apiService.updateUser(id, request) }
    suspend fun deleteUser(id: String): Result<String> =
        safeEnvelopeMessageCall { apiService.deleteUser(id) }
    suspend fun getCategories(query:String?=null):Result<List<Category>> =safeApiCall{apiService.getCategories(query)}
    suspend fun createCategory(name:String,description:String?):Result<Category> =safeApiCall{apiService.createCategory(mapOf("name" to name,"description" to description))}
    suspend fun updateCategory(id:String,name:String,description:String?):Result<Category> =safeApiCall{apiService.updateCategory(id,mapOf("name" to name,"description" to description))}
    suspend fun deleteCategory(id:String):Result<Unit> =safeApiCall{apiService.deleteCategory(id)}
    suspend fun getProducts(query:String?=null,categoryId:String?=null,ukuran:String?=null,lowStock:Boolean?=null):Result<List<ProductVariant>> =safeApiCall{apiService.getProductVariants(query,categoryId,ukuran,lowStock)}
    suspend fun createProduct(product:ProductVariant):Result<ProductVariant> =safeApiCall{apiService.createProduct(product)}
    suspend fun updateProduct(id:String,product:ProductVariant):Result<ProductVariant> =safeApiCall{apiService.updateProduct(id,product)}
    suspend fun restockProduct(id:String,addedStock:Int):Result<ProductVariant> =safeApiCall{apiService.restockProduct(id,mapOf("added_stock" to addedStock))}
    suspend fun deleteProduct(id:String):Result<Unit> =safeApiCall{apiService.deleteProduct(id)}
    suspend fun getTransactions(query:String?=null):Result<List<Transaction>> =safeApiCall{apiService.getTransactions(query)}
    suspend fun createTransaction(request:CreateTransactionRequest):Result<Transaction> =safeApiCall{apiService.createTransaction(request)}
    suspend fun updateTransaction(id:String,customerName:String?,note:String?):Result<Unit> =safeApiCall{apiService.updateTransaction(id,mapOf("customer_name" to customerName,"note" to note))}
    suspend fun deleteTransaction(id:String):Result<Unit> =safeApiCall{apiService.deleteTransaction(id)}
    suspend fun exportTransactions(
        period: String = "ALL",
        startDate: String? = null,
        endDate: String? = null
    ): Result<SalesExportResponseData> =
        safeEnvelopeApiCall { apiService.exportTransactions(period, startDate, endDate) }
    suspend fun getDashboardSummary():Result<DashboardSummary> =safeApiCall{apiService.getDashboardSummary()}

    suspend fun getAiInsights(search: String? = null, type: String? = null): Result<List<AiInsight>> =
        safeEnvelopeApiCall { aiApiService.getAiInsights(search?.ifBlank { null }, type?.ifBlank { null }) }

    suspend fun generateAiInsight(type: String, provider: String = "AUTO"): Result<AiInsight> =
        safeEnvelopeApiCall { aiApiService.generateAiInsight(GenerateAiInsightRequest(type, provider)) }

    suspend fun updateAiInsight(id: String, title: String, note: String?): Result<AiInsight> =
        safeEnvelopeApiCall { aiApiService.updateAiInsight(id, UpdateAiInsightRequest(title, note)) }

    suspend fun deleteAiInsight(id: String): Result<Unit> = safeApiCall { aiApiService.deleteAiInsight(id) }

    private inline fun <T> safeEnvelopeApiCall(call: () -> retrofit2.Response<ApiEnvelope<T>>): Result<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                Result.success(body.data)
            } else {
                val msg = body?.message?.takeIf { it.isNotBlank() }
                    ?: extractErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memproses permintaan (HTTP ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Tidak dapat terhubung ke server."))
        }
    }

    private inline fun safeEnvelopeMessageCall(call: () -> retrofit2.Response<ApiEnvelope<Any?>>): Result<String> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null && body.success) {
                Result.success(body.message.ifBlank { "Berhasil memproses permintaan." })
            } else {
                val msg = body?.message?.takeIf { it.isNotBlank() }
                    ?: extractErrorMessage(response.errorBody()?.string())
                    ?: "Gagal memproses permintaan (HTTP ${response.code()})."
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Tidak dapat terhubung ke server."))
        }
    }

    private inline fun <T> safeApiCall(call: () -> retrofit2.Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful && response.body() != null) Result.success(response.body()!!)
            else Result.failure(Exception(extractErrorMessage(response.errorBody()?.string()) ?: "Gagal memproses permintaan (HTTP ${response.code()})."))
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Tidak dapat terhubung ke server."))
        }
    }
    private fun extractErrorMessage(json: String?): String? = try {
        if (json.isNullOrBlank()) null else JsonParser.parseString(json).asJsonObject.get("message")?.asString
    } catch (_: Exception) { json }
}

