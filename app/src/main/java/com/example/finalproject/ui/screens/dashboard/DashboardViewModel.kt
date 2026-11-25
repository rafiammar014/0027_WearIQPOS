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

data class DashboardUiState(
    val summary: DashboardSummary = DashboardSummary(),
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

            val summary = summaryRes.getOrNull() ?: _uiState.value.summary
            val highlight = aiRes.getOrNull()?.firstOrNull()

            _uiState.update {
                it.copy(
                    summary = summary,
                    aiHighlight = highlight,
                    isLoading = false,
                    isRefreshing = false,
                    errorMessage = summaryRes.exceptionOrNull()?.message
                )
            }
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
