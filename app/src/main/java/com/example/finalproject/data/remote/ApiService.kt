package com.example.finalproject.data.remote

import com.example.finalproject.data.model.AiInsight
import com.example.finalproject.data.model.ApiEnvelope
import com.example.finalproject.data.model.Category
import com.example.finalproject.data.model.LoginRequest
import com.example.finalproject.data.model.LoginResponse
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.data.model.RefreshTokenRequest
import com.example.finalproject.data.model.RefreshTokenResponse
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.data.model.User
import com.example.finalproject.data.model.CreateUserRequest
import com.example.finalproject.data.model.UpdateUserRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.PUT

/**
 * Retrofit Interface untuk seluruh endpoint REST API WearIQ POS.
 */
interface ApiService {

    // ==================== AUTH ====================
    @Headers("No-Authentication: true")
    @POST("auth/register")
    suspend fun register(@Body request: com.example.finalproject.data.model.RegisterRequest): Response<LoginResponse>

    @Headers("No-Authentication: true")
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @Headers("No-Authentication: true")
    @POST("auth/refresh")
    fun refreshTokenCall(@Body request: RefreshTokenRequest): Call<ApiEnvelope<RefreshTokenResponse>>

    @Headers("No-Authentication: true")
    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<ApiEnvelope<RefreshTokenResponse>>

    @POST("auth/logout")
    suspend fun logout(@Body body: Map<String, String>? = null): Response<ApiEnvelope<Any?>>

    // ==================== USERS ====================
    @GET("users")
    suspend fun getUsers(
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("include_inactive") includeInactive: Boolean = true
    ): Response<ApiEnvelope<List<User>>>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<ApiEnvelope<User>>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: String,
        @Body request: UpdateUserRequest
    ): Response<ApiEnvelope<User>>

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): Response<ApiEnvelope<Any?>>

    // ==================== CATALOG & CATEGORIES ====================
    @GET("categories")
    suspend fun getCategories(
        @Query("q") query: String? = null
    ): Response<List<Category>>

    @POST("categories")
    suspend fun createCategory(@Body category: Map<String, String?>): Response<Category>

    @retrofit2.http.PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: String,
        @Body category: Map<String, String?>
    ): Response<Category>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): Response<Unit>

    @GET("products/variants")
    suspend fun getProductVariants(
        @Query("q") query: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("ukuran") ukuran: String? = null,
        @Query("low_stock") lowStock: Boolean? = null
    ): Response<List<ProductVariant>>

    @POST("products")
    suspend fun createProduct(@Body product: ProductVariant): Response<ProductVariant>

    @retrofit2.http.PUT("products/{id}")
    suspend fun updateProduct(
        @Path("id") id: String,
        @Body product: ProductVariant
    ): Response<ProductVariant>

    @PATCH("products/{id}/restock")
    suspend fun restockProduct(
        @Path("id") id: String,
        @Body body: Map<String, Int>
    ): Response<ProductVariant>

    @DELETE("products/{id}")
    suspend fun deleteProduct(@Path("id") id: String): Response<Unit>

    // ==================== POS & TRANSACTIONS ====================
    @GET("transactions")
    suspend fun getTransactions(
        @Query("q") query: String? = null
    ): Response<List<Transaction>>

    @POST("transactions")
    suspend fun createTransaction(
        @Body request: com.example.finalproject.data.model.CreateTransactionRequest
    ): Response<Transaction>

    @retrofit2.http.PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: String,
        @Body body: Map<String, String?>
    ): Response<Unit>

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(
        @Path("id") id: String
    ): Response<Unit>

    @GET("transactions/export")
    suspend fun exportTransactions(
        @Query("period") period: String = "ALL",
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<com.example.finalproject.data.model.ApiEnvelope<com.example.finalproject.data.model.SalesExportResponseData>>

    // ==================== DASHBOARD ====================
    @GET("dashboard/summary")
    suspend fun getDashboardSummary(): Response<com.example.finalproject.data.model.DashboardSummary>

    // ==================== AI INSIGHTS ====================
    @GET("ai-insights")
    suspend fun getAiInsights(
        @Query("search") search: String? = null,
        @Query("tipe") tipe: String? = null
    ): Response<com.example.finalproject.data.model.ApiEnvelope<List<AiInsight>>>

    @POST("ai-insights/generate")
    suspend fun generateAiInsight(
        @Body request: com.example.finalproject.data.model.GenerateAiInsightRequest
    ): Response<com.example.finalproject.data.model.ApiEnvelope<AiInsight>>

    @retrofit2.http.PUT("ai-insights/{id}")
    suspend fun updateAiInsight(
        @Path("id") id: String,
        @Body request: com.example.finalproject.data.model.UpdateAiInsightRequest
    ): Response<com.example.finalproject.data.model.ApiEnvelope<AiInsight>>

    @DELETE("ai-insights/{id}")
    suspend fun deleteAiInsight(@Path("id") id: String): Response<Unit>
}
