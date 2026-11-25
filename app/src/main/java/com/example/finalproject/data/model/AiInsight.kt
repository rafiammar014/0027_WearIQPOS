package com.example.finalproject.data.model

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class ApiEnvelope<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null
)

data class AiInsight(
    @SerializedName("id") val id: String = "",
    @SerializedName("userId") val userId: String? = null,
    @SerializedName("tipeInsight") val tipeInsight: String = "",
    @SerializedName("judulInsight") val judulInsight: String = "",
    @SerializedName("konteksDataJson") val konteksDataJson: JsonElement? = null,
    @SerializedName("hasilAnalisisAi") val hasilAnalisisAi: String = "",
    @SerializedName("catatanOwner") val catatanOwner: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("recommended_action") val recommendedAction: String? = null,
    @SerializedName("confidence_score") val confidenceScore: Double = 0.0,
    @SerializedName("generated_at") val generatedAt: String? = null
) {
    val effectiveTitle: String
        get() = judulInsight.ifBlank { title.orEmpty() }

    val effectiveSummary: String
        get() = hasilAnalisisAi.ifBlank { summary.orEmpty() }

    val effectiveCreatedAt: String
        get() = createdAt?.ifBlank { null } ?: generatedAt.orEmpty()

    val aiModelUsed: String?
        get() = try {
            konteksDataJson?.asJsonObject?.get("ai_model_used")?.asString
        } catch (_: Exception) {
            null
        }

    val aiProviderUsed: String?
        get() = try {
            konteksDataJson?.asJsonObject?.get("ai_provider_used")?.asString
        } catch (_: Exception) {
            null
        }
}

data class GenerateAiInsightRequest(
    @SerializedName("tipe_insight") val tipeInsight: String,
    @SerializedName("provider") val provider: String = "AUTO"
)

data class UpdateAiInsightRequest(
    @SerializedName("judul_insight") val judulInsight: String,
    @SerializedName("catatan_owner") val catatanOwner: String?
)
