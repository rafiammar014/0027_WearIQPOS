package com.example.finalproject.ui.screens.ai_insight

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.AiInsight
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.data.repository.WearIqRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiInsightUiState(
    val isLoading: Boolean = false,
    val insights: List<AiInsight> = emptyList(),
    val isGenerating: Boolean = false,
    val isSubmitting: Boolean = false,
    val query: String = "",
    val filter: String? = null,
    val selected: AiInsight? = null,
    val error: String? = null,
    val selectedProvider: String = "AUTO",
    val userRole: String = "OWNER"
)

sealed interface AiInsightEvent {
    data class Message(val text: String, val isError: Boolean = false) : AiInsightEvent
}

@OptIn(FlowPreview::class)
class AiInsightViewModel(private val repo: WearIqRepository) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val filterFlow = MutableStateFlow<String?>(null)

    private val _state = MutableStateFlow(AiInsightUiState())
    val uiState = _state.asStateFlow()

    private val _events = Channel<AiInsightEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repo.userRoleFlow.collect { role ->
                _state.update { it.copy(userRole = role ?: "OWNER") }
            }
        }

        combine(queryFlow.debounce(300), filterFlow) { q, f -> q to f }
            .onEach { (q, f) -> load(q, f) }
            .launchIn(viewModelScope)
    }

    fun setQuery(v: String) {
        queryFlow.value = v
        _state.update { it.copy(query = v) }
    }

    fun setFilter(v: String?) {
        filterFlow.value = v
        _state.update { it.copy(filter = v) }
    }

    fun setProvider(v: String) {
        _state.update { it.copy(selectedProvider = v) }
    }

    fun select(item: AiInsight?) {
        _state.update { it.copy(selected = item) }
    }

    fun load(q: String = queryFlow.value, f: String? = filterFlow.value) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repo.getAiInsights(q, f).fold(
                onSuccess = { list ->
                    _state.update { it.copy(insights = list, isLoading = false, error = null) }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Gagal memuat analisis AI.") }
                }
            )
        }
    }

    fun generate(type: String) {
        viewModelScope.launch {
            _state.update { it.copy(isGenerating = true, error = null) }
            repo.generateAiInsight(type, _state.value.selectedProvider).fold(
                onSuccess = { item ->
                    _state.update { state ->
                        val updatedList = listOf(item) + state.insights.filterNot { it.id == item.id }
                        state.copy(
                            isGenerating = false,
                            selected = item,
                            insights = updatedList,
                            error = null
                        )
                    }
                    _events.send(AiInsightEvent.Message("Analisis AI berhasil dibuat."))
                    load()
                },
                onFailure = { e ->
                    val errMsg = e.message ?: "Gagal membuat analisis AI."
                    _state.update { it.copy(isGenerating = false, error = errMsg) }
                    _events.send(AiInsightEvent.Message(errMsg, isError = true))
                }
            )
        }
    }

    fun save(item: AiInsight, title: String, note: String?) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            repo.updateAiInsight(item.id, title.trim(), note?.trim()?.ifBlank { null }).fold(
                onSuccess = { updated ->
                    _state.update { state ->
                        state.copy(
                            isSubmitting = false,
                            selected = updated,
                            insights = state.insights.map { if (it.id == updated.id) updated else it }
                        )
                    }
                    _events.send(AiInsightEvent.Message("Catatan insight berhasil diperbarui."))
                    load()
                },
                onFailure = { e ->
                    _state.update { it.copy(isSubmitting = false) }
                    _events.send(AiInsightEvent.Message(e.message ?: "Gagal memperbarui insight.", isError = true))
                }
            )
        }
    }

    fun delete(item: AiInsight) {
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            repo.deleteAiInsight(item.id).fold(
                onSuccess = {
                    _state.update { state ->
                        state.copy(
                            isSubmitting = false,
                            selected = null,
                            insights = state.insights.filterNot { it.id == item.id }
                        )
                    }
                    _events.send(AiInsightEvent.Message("Insight AI berhasil dihapus."))
                    load()
                },
                onFailure = { e ->
                    _state.update { it.copy(isSubmitting = false) }
                    _events.send(AiInsightEvent.Message(e.message ?: "Gagal menghapus insight.", isError = true))
                }
            )
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AiInsightViewModel(ApiClient.getRepository(context)) as T
                }
            }
    }
}
