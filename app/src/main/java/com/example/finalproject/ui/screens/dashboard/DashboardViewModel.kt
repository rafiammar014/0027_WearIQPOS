package com.example.finalproject.ui.screens.dashboard

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.AiInsight
import com.example.finalproject.data.model.DashboardSummary
import com.example.finalproject.data.repository.WearIqRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.finalproject.data.model.Transaction
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DailySalesPoint(
    val label: String,
    val amount: Double,
    val isToday: Boolean = false
)

data class DashboardUiState(
    val summary: DashboardSummary = DashboardSummary(),
    val weeklySales: List<DailySalesPoint> = emptyList(),
    val aiHighlight: AiInsight? = null,
    val userRole: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

class DashboardViewModel(private val repository: WearIqRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.userRoleFlow.collect { role ->
                _uiState.update { it.copy(userRole = role.orEmpty()) }
            }
        }
        loadData()
    }

    fun loadData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val summaryRes = repository.getDashboardSummary()
            val aiRes = repository.getAiInsights()
            val txRes = repository.getTransactions()

            val summary = summaryRes.getOrNull() ?: _uiState.value.summary
            val highlight = aiRes.getOrNull()?.firstOrNull()
            val weeklySales = txRes.getOrNull()?.let { computeLast7DaysSales(it) }
                ?: _uiState.value.weeklySales

            _uiState.update {
                it.copy(
                    summary = summary,
                    weeklySales = weeklySales,
                    aiHighlight = highlight,
                    isLoading = false,
                    isRefreshing = false,
                    errorMessage = summaryRes.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun computeLast7DaysSales(transactions: List<Transaction>): List<DailySalesPoint> {
        val wib = ZoneId.of("Asia/Jakarta")
        val today = LocalDate.now(wib)
        val totalsByDate = mutableMapOf<LocalDate, Double>()

        for (tx in transactions) {
            val date = try {
                Instant.parse(tx.createdAt).atZone(wib).toLocalDate()
            } catch (_: Exception) {
                null
            } ?: continue
            if (!date.isBefore(today.minusDays(6)) && !date.isAfter(today)) {
                totalsByDate[date] = (totalsByDate[date] ?: 0.0) + tx.totalAmount
            }
        }

        val dayFormatter = DateTimeFormatter.ofPattern("EE", Locale.forLanguageTag("id-ID"))
        return (6 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val shortLabel = date.format(dayFormatter)
                .replace(".", "")
                .take(2)
                .replaceFirstChar { it.uppercaseChar() }
            DailySalesPoint(
                label = if (daysAgo == 0) "Hr" else shortLabel,
                amount = totalsByDate[date] ?: 0.0,
                isToday = daysAgo == 0
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = com.example.finalproject.data.remote.ApiClient.getRepository(context)
                return DashboardViewModel(repo) as T
            }
        }
    }
}
