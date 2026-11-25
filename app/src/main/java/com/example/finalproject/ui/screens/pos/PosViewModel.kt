package com.example.finalproject.ui.screens.pos

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.Category
import com.example.finalproject.data.model.CreateTransactionItemRequest
import com.example.finalproject.data.model.CreateTransactionRequest
import com.example.finalproject.data.model.ProductVariant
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

data class CartItem(
    val product: ProductVariant,
    val quantity: Int
) {
    val subtotal: Double get() = product.price * quantity
}

data class PosUiState(
    val products: List<ProductVariant> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val cart: Map<String, CartItem> = emptyMap(),
    val totalItemsCount: Int = 0,
    val totalAmount: Double = 0.0,
    val isCartSheetOpen: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val completedTransaction: Transaction? = null
)

sealed class PosUiEvent {
    data class ShowSnackbar(val message: String, val isError: Boolean = false) : PosUiEvent()
    data class NavigateToReceipt(val transaction: Transaction) : PosUiEvent()
}

sealed class PosIntent {
    data class Search(val query: String) : PosIntent()
    data class SelectCategory(val categoryId: String?) : PosIntent()
    data class AddToCart(val product: ProductVariant) : PosIntent()
    data class IncrementCart(val productId: String) : PosIntent()
    data class DecrementCart(val productId: String) : PosIntent()
    data class RemoveFromCart(val productId: String) : PosIntent()
    data object ClearCart : PosIntent()
    data object OpenCartSheet : PosIntent()
    data object CloseCartSheet : PosIntent()
    data class Checkout(
        val customerName: String,
        val paymentMethod: String,
        val amountPaid: Double,
        val change: Double,
        val note: String?
    ) : PosIntent()
    data object Refresh : PosIntent()
    data object ClearCompletedTransaction : PosIntent()
}

class PosViewModel(private val repository: WearIqRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PosUiState())
    val uiState: StateFlow<PosUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PosUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            refreshCategories()
            fetchProducts()
        }
    }

    private suspend fun refreshCategories() {
        val result = repository.getCategories()
        result.onSuccess { cats ->
            _uiState.update { it.copy(categories = cats) }
        }
    }

    fun onIntent(intent: PosIntent) {
        when (intent) {
            is PosIntent.Search -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(300L)
                    fetchProducts()
                }
            }
            is PosIntent.SelectCategory -> {
                _uiState.update { it.copy(selectedCategoryId = intent.categoryId) }
                fetchProducts()
            }
            is PosIntent.AddToCart -> addToCart(intent.product)
            is PosIntent.IncrementCart -> incrementCart(intent.productId)
            is PosIntent.DecrementCart -> decrementCart(intent.productId)
            is PosIntent.RemoveFromCart -> removeFromCart(intent.productId)
            is PosIntent.ClearCart -> {
                _uiState.update { it.copy(cart = emptyMap(), totalItemsCount = 0, totalAmount = 0.0) }
            }
            is PosIntent.OpenCartSheet -> _uiState.update { it.copy(isCartSheetOpen = true) }
            is PosIntent.CloseCartSheet -> _uiState.update { it.copy(isCartSheetOpen = false) }
            is PosIntent.Checkout -> checkout(
                customerName = intent.customerName,
                paymentMethod = intent.paymentMethod,
                amountPaid = intent.amountPaid,
                change = intent.change,
                note = intent.note
            )
            is PosIntent.Refresh -> loadInitialData()
            is PosIntent.ClearCompletedTransaction -> _uiState.update { it.copy(completedTransaction = null) }
        }
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getProducts(
                query = state.searchQuery,
                categoryId = state.selectedCategoryId,
                lowStock = null
            )
            result.onSuccess { list ->
                _uiState.update { it.copy(products = list, isLoading = false, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat produk") }
            }
        }
    }

    private fun addToCart(product: ProductVariant) {
        if (product.stock <= 0) {
            viewModelScope.launch {
                _uiEvent.send(PosUiEvent.ShowSnackbar("Stok produk ini sedang habis.", true))
            }
            return
        }

        val currentCart = _uiState.value.cart.toMutableMap()
        val currentQty = currentCart[product.id]?.quantity ?: 0

        if (currentQty >= product.stock) {
            viewModelScope.launch {
                _uiEvent.send(PosUiEvent.ShowSnackbar("Mencapai batas stok tersedia (${product.stock} pcs).", true))
            }
            return
        }

        currentCart[product.id] = CartItem(product = product, quantity = currentQty + 1)
        updateCartState(currentCart)
    }

    private fun incrementCart(productId: String) {
        val currentCart = _uiState.value.cart.toMutableMap()
        val item = currentCart[productId] ?: return

        if (item.quantity >= item.product.stock) {
            viewModelScope.launch {
                _uiEvent.send(PosUiEvent.ShowSnackbar("Mencapai batas stok tersedia (${item.product.stock} pcs).", true))
            }
            return
        }

        currentCart[productId] = item.copy(quantity = item.quantity + 1)
        updateCartState(currentCart)
    }

    private fun decrementCart(productId: String) {
        val currentCart = _uiState.value.cart.toMutableMap()
        val item = currentCart[productId] ?: return

        if (item.quantity <= 1) {
            currentCart.remove(productId)
        } else {
            currentCart[productId] = item.copy(quantity = item.quantity - 1)
        }
        updateCartState(currentCart)
    }

    private fun removeFromCart(productId: String) {
        val currentCart = _uiState.value.cart.toMutableMap()
        currentCart.remove(productId)
        updateCartState(currentCart)
    }

    private fun updateCartState(updatedCart: Map<String, CartItem>) {
        val totalCount = updatedCart.values.sumOf { it.quantity }
        val totalSum = updatedCart.values.sumOf { it.subtotal }
        _uiState.update {
            it.copy(
                cart = updatedCart,
                totalItemsCount = totalCount,
                totalAmount = totalSum
            )
        }
    }

    private fun checkout(
        customerName: String,
        paymentMethod: String,
        amountPaid: Double,
        change: Double,
        note: String?
    ) {
        val cartItems = _uiState.value.cart.values.toList()
        if (cartItems.isEmpty()) {
            viewModelScope.launch {
                _uiEvent.send(PosUiEvent.ShowSnackbar("Keranjang belanja masih kosong.", true))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }

            val requestItems = cartItems.map {
                CreateTransactionItemRequest(
                    variantId = it.product.id,
                    productName = it.product.name,
                    quantity = it.quantity,
                    unitPrice = it.product.price,
                    subtotal = it.subtotal
                )
            }

            val request = CreateTransactionRequest(
                customerName = customerName.ifBlank { "Umum" },
                paymentMethod = paymentMethod,
                totalAmount = _uiState.value.totalAmount,
                amountPaid = amountPaid,
                change = change,
                note = note?.ifBlank { null },
                items = requestItems
            )

            val result = repository.createTransaction(request)
            result.onSuccess { tx ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        isCartSheetOpen = false,
                        cart = emptyMap(),
                        totalItemsCount = 0,
                        totalAmount = 0.0,
                        completedTransaction = tx
                    )
                }
                _uiEvent.send(PosUiEvent.ShowSnackbar("Transaksi berhasil diproses!"))
                _uiEvent.send(PosUiEvent.NavigateToReceipt(tx))
                fetchProducts() // Refresh sisa stok
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(PosUiEvent.ShowSnackbar(err.message ?: "Transaksi gagal diproses.", true))
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = ApiClient.getRepository(context)
                return PosViewModel(repo) as T
            }
        }

        fun provideFactory(repository: WearIqRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PosViewModel(repository) as T
            }
        }
    }
}
