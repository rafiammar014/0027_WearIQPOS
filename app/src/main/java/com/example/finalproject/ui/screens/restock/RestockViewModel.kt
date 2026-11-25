package com.example.finalproject.ui.screens.restock

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.data.repository.WearIqRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RestockUiState(
    val variants: List<ProductVariant> = emptyList(),
    val searchQuery: String = "",
    val showLowStockOnly: Boolean = true,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val selectedProductForRestock: ProductVariant? = null,
    val userRole: String? = null
) {
    val criticalCount: Int
        get() = variants.count { it.stock == 0 }

    val lowStockCount: Int
        get() = variants.count { it.stock <= it.minStock }

    val isOwner: Boolean
        get() = userRole.equals("OWNER", ignoreCase = true)
}

sealed interface RestockUiEvent {
    data class ShowSnackbar(val message: String, val isError: Boolean = false) : RestockUiEvent
}

@OptIn(FlowPreview::class)
class RestockViewModel(
    private val repository: WearIqRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val showLowStockOnlyFlow = MutableStateFlow(true)

    private val _uiState = MutableStateFlow(RestockUiState())
    val uiState: StateFlow<RestockUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<RestockUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        repository.userRoleFlow
            .onEach { role -> _uiState.update { it.copy(userRole = role) } }
            .launchIn(viewModelScope)

        combine(
            searchQueryFlow.debounce(300L),
            showLowStockOnlyFlow
        ) { query, lowOnly -> query to lowOnly }
            .onEach { (query, lowOnly) -> loadProducts(query, lowOnly) }
            .launchIn(viewModelScope)
    }

    fun setSearchQuery(query: String) {
        searchQueryFlow.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setShowLowStockOnly(lowStockOnly: Boolean) {
        if (showLowStockOnlyFlow.value == lowStockOnly) return
        showLowStockOnlyFlow.value = lowStockOnly
        _uiState.update { it.copy(showLowStockOnly = lowStockOnly) }
    }

    fun openRestockDialog(product: ProductVariant) {
        _uiState.update { it.copy(selectedProductForRestock = product) }
    }

    fun closeRestockDialog() {
        if (!_uiState.value.isSubmitting) {
            _uiState.update { it.copy(selectedProductForRestock = null) }
        }
    }

    fun loadProducts(
        query: String = searchQueryFlow.value,
        lowStockOnly: Boolean = showLowStockOnlyFlow.value
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getProducts(
                query = query.trim().ifBlank { null },
                lowStock = if (lowStockOnly) true else null
            )
            result.fold(
                onSuccess = { list ->
                    val sorted = list.sortedWith(
                        compareBy<ProductVariant> { it.stock }
                            .thenBy { it.name.lowercase() }
                    )
                    _uiState.update {
                        it.copy(
                            variants = sorted,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    Log.e(TAG, "Gagal memuat data restock", throwable)
                    val msg = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal memuat daftar stok produk."
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = msg
                        )
                    }
                }
            )
        }
    }

    fun restockProduct(variantId: String, addedQty: Int) {
        if (addedQty <= 0) {
            viewModelScope.launch {
                _uiEvent.send(
                    RestockUiEvent.ShowSnackbar(
                        message = "Jumlah penambahan stok harus lebih dari 0.",
                        isError = true
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.restockProduct(variantId, addedQty)
            result.fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedProductForRestock = null
                        )
                    }
                    _uiEvent.send(
                        RestockUiEvent.ShowSnackbar(
                            message = "Stok ${updated.name} berhasil ditambah (+$addedQty pcs, total ${updated.stock} pcs)."
                        )
                    )
                    loadProducts()
                },
                onFailure = { throwable ->
                    Log.e(TAG, "Gagal memperbarui stok (id=$variantId, qty=$addedQty)", throwable)
                    val msg = throwable.message?.takeIf { it.isNotBlank() }
                        ?: "Gagal menambah stok produk."
                    _uiState.update { it.copy(isSubmitting = false) }
                    _uiEvent.send(RestockUiEvent.ShowSnackbar(message = msg, isError = true))
                }
            )
        }
    }

    companion object {
        private const val TAG = "RestockViewModel"

        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RestockViewModel(ApiClient.getRepository(context)) as T
                }
            }
    }
}
