package com.example.finalproject.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("email")
    val email: String = "",
    @SerializedName("role")
    val role: String = "KASIR",
    @SerializedName("nama_lengkap")
    val fullName: String? = null,
    @SerializedName("username")
    val username: String = "",
    @SerializedName("is_active")
    val isActive: Boolean = true,
    @SerializedName("created_at")
    val createdAt: String? = null
) {
    val displayName: String
        get() = fullName?.ifBlank { null }
            ?: name?.ifBlank { null }
            ?: username.ifBlank { "Staf" }
}

data class CreateUserRequest(
    @SerializedName("nama_lengkap") val fullName: String,
    val username: String,
    val email: String,
    val password: String,
    val role: String
)

data class UpdateUserRequest(
    @SerializedName("nama_lengkap") val fullName: String? = null,
    val username: String? = null,
    val email: String? = null,
    val password: String? = null,
    val role: String? = null,
    @SerializedName("is_active") val isActive: Boolean? = null
)

data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class RegisterRequest(
    @SerializedName("nama_lengkap")
    val fullName: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("role")
    val role: String = "KASIR"
)

data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
    @SerializedName("user")
    val user: User
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class RefreshTokenResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String? = null
)
