package com.example.finalproject.ui.screens.transaction

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.data.repository.WearIqRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransactionHistoryUiState(
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedPaymentMethod: String = "SEMUA",
    val userRole: String = "OWNER",
    val editingTransaction: Transaction? = null,
    val isEditDialogOpen: Boolean = false
) {
    val filteredTransactions: List<Transaction>
        get() = if (selectedPaymentMethod == "SEMUA") {
            transactions
        } else {
            transactions.filter { it.paymentMethod.equals(selectedPaymentMethod, ignoreCase = true) }
        }

    val totalRevenue: Double
        get() = filteredTransactions.sumOf { it.totalAmount }

    val totalItemsCount: Int
        get() = filteredTransactions.sumOf { tx -> tx.items.sumOf { it.quantity } }
}

sealed class TransactionHistoryUiEvent {
    data class ShowSnackbar(val message: String, val isError: Boolean = false) : TransactionHistoryUiEvent()
}

sealed class TransactionHistoryIntent {
    data class Search(val query: String) : TransactionHistoryIntent()
    data class SelectPaymentFilter(val method: String) : TransactionHistoryIntent()
    data object Refresh : TransactionHistoryIntent()
    data class OpenEdit(val transaction: Transaction) : TransactionHistoryIntent()
    data object CloseEdit : TransactionHistoryIntent()
    data class SubmitEdit(val id: String, val customerName: String?, val note: String?) : TransactionHistoryIntent()
    data class DeleteTransaction(val id: String) : TransactionHistoryIntent()
}

class TransactionHistoryViewModel(private val repository: WearIqRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionHistoryUiState())
    val uiState: StateFlow<TransactionHistoryUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<TransactionHistoryUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.userRoleFlow.collect { role ->
                _uiState.update { it.copy(userRole = role ?: "OWNER") }
            }
        }
        loadTransactions()
    }

    fun loadTransactions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getTransactions(_uiState.value.searchQuery)
            result.onSuccess { list ->
                _uiState.update { it.copy(transactions = list, isLoading = false, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat transaksi.") }
            }
        }
    }

    fun onIntent(intent: TransactionHistoryIntent) {
        when (intent) {
            is TransactionHistoryIntent.Search -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(300L)
                    loadTransactions()
                }
            }
            is TransactionHistoryIntent.SelectPaymentFilter -> {
                _uiState.update { it.copy(selectedPaymentMethod = intent.method) }
            }
            is TransactionHistoryIntent.Refresh -> loadTransactions()
            is TransactionHistoryIntent.OpenEdit -> {
                _uiState.update { it.copy(editingTransaction = intent.transaction, isEditDialogOpen = true) }
            }
            is TransactionHistoryIntent.CloseEdit -> {
                _uiState.update { it.copy(editingTransaction = null, isEditDialogOpen = false) }
            }
            is TransactionHistoryIntent.SubmitEdit -> submitEdit(intent.id, intent.customerName, intent.note)
            is TransactionHistoryIntent.DeleteTransaction -> deleteTransaction(intent.id)
        }
    }

    private fun submitEdit(id: String, customerName: String?, note: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.updateTransaction(id, customerName, note)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isEditDialogOpen = false, editingTransaction = null) }
                _uiEvent.send(TransactionHistoryUiEvent.ShowSnackbar("Catatan transaksi berhasil diperbarui."))
                loadTransactions()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(TransactionHistoryUiEvent.ShowSnackbar("Gagal memperbarui: ${err.message}", true))
            }
        }
    }

    private fun deleteTransaction(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.deleteTransaction(id)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(TransactionHistoryUiEvent.ShowSnackbar("Transaksi dibatalkan dan stok dikembalikan."))
                loadTransactions()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(TransactionHistoryUiEvent.ShowSnackbar("Gagal membatalkan transaksi: ${err.message}", true))
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = ApiClient.getRepository(context)
                return TransactionHistoryViewModel(repo) as T
            }
        }
    }
}
