package com.example.finalproject.ui.screens.catalog

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finalproject.data.model.Category
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.data.repository.WearIqRepository
import com.example.finalproject.utils.FileStorageHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val products: List<ProductVariant> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val selectedCategoryId: String? = null,
    val isLowStockOnly: Boolean = false,
    val searchQuery: String = "",
    val userRole: String = "OWNER",
    val isProductFormOpen: Boolean = false,
    val editingProduct: ProductVariant? = null,
    val isCategoryManagerOpen: Boolean = false,
    val isRestockDialogOpen: Boolean = false,
    val restockTargetProduct: ProductVariant? = null
)

sealed class CatalogUiEvent {
    data class ShowSnackbar(val message: String, val isError: Boolean = false) : CatalogUiEvent()
}

sealed class CatalogIntent {
    data class Search(val query: String) : CatalogIntent()
    data class SelectCategory(val categoryId: String?) : CatalogIntent()
    data class ToggleLowStock(val active: Boolean) : CatalogIntent()
    data object Refresh : CatalogIntent()
    data object OpenAddProduct : CatalogIntent()
    data class OpenEditProduct(val product: ProductVariant) : CatalogIntent()
    data object CloseProductForm : CatalogIntent()
    data class SaveProduct(
        val product: ProductVariant,
        val imageUri: Uri?,
        val context: Context
    ) : CatalogIntent()
    data class OpenRestock(val product: ProductVariant) : CatalogIntent()
    data object CloseRestock : CatalogIntent()
    data class SubmitRestock(val id: String, val addedStock: Int) : CatalogIntent()
    data class DeleteProduct(val id: String) : CatalogIntent()
    data object OpenCategoryManager : CatalogIntent()
    data object CloseCategoryManager : CatalogIntent()
    data class CreateCategory(val name: String, val description: String?) : CatalogIntent()
    data class UpdateCategory(val id: String, val name: String, val description: String?) : CatalogIntent()
    data class DeleteCategory(val id: String) : CatalogIntent()
}

class CatalogViewModel(private val repository: WearIqRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CatalogUiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        // Pantau role user (OWNER atau KASIR)
        viewModelScope.launch {
            repository.userRoleFlow.collect { role ->
                _uiState.update { it.copy(userRole = role ?: "OWNER") }
            }
        }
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
        }.onFailure { err ->
            _uiEvent.send(CatalogUiEvent.ShowSnackbar("Gagal memuat kategori: ${err.message}", true))
        }
    }

    fun onIntent(intent: CatalogIntent) {
        when (intent) {
            is CatalogIntent.Search -> {
                _uiState.update { it.copy(searchQuery = intent.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(300L)
                    fetchProducts()
                }
            }
            is CatalogIntent.SelectCategory -> {
                _uiState.update { it.copy(selectedCategoryId = intent.categoryId) }
                fetchProducts()
            }
            is CatalogIntent.ToggleLowStock -> {
                _uiState.update { it.copy(isLowStockOnly = intent.active) }
                fetchProducts()
            }
            is CatalogIntent.Refresh -> loadInitialData()
            is CatalogIntent.OpenAddProduct -> {
                _uiState.update { it.copy(isProductFormOpen = true, editingProduct = null) }
            }
            is CatalogIntent.OpenEditProduct -> {
                _uiState.update { it.copy(isProductFormOpen = true, editingProduct = intent.product) }
            }
            is CatalogIntent.CloseProductForm -> {
                _uiState.update { it.copy(isProductFormOpen = false, editingProduct = null) }
            }
            is CatalogIntent.SaveProduct -> {
                saveProduct(intent.product, intent.imageUri, intent.context)
            }
            is CatalogIntent.OpenRestock -> {
                _uiState.update { it.copy(isRestockDialogOpen = true, restockTargetProduct = intent.product) }
            }
            is CatalogIntent.CloseRestock -> {
                _uiState.update { it.copy(isRestockDialogOpen = false, restockTargetProduct = null) }
            }
            is CatalogIntent.SubmitRestock -> {
                submitRestock(intent.id, intent.addedStock)
            }
            is CatalogIntent.DeleteProduct -> {
                deleteProduct(intent.id)
            }
            is CatalogIntent.OpenCategoryManager -> {
                _uiState.update { it.copy(isCategoryManagerOpen = true) }
            }
            is CatalogIntent.CloseCategoryManager -> {
                _uiState.update { it.copy(isCategoryManagerOpen = false) }
            }
            is CatalogIntent.CreateCategory -> {
                createCategory(intent.name, intent.description)
            }
            is CatalogIntent.UpdateCategory -> {
                updateCategory(intent.id, intent.name, intent.description)
            }
            is CatalogIntent.DeleteCategory -> {
                deleteCategory(intent.id)
            }
        }
    }

    private fun fetchProducts() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getProducts(
                query = state.searchQuery,
                categoryId = state.selectedCategoryId,
                lowStock = state.isLowStockOnly
            )
            result.onSuccess { list ->
                _uiState.update { it.copy(products = list, isLoading = false, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat produk") }
            }
        }
    }

    private fun saveProduct(product: ProductVariant, imageUri: Uri?, context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }

            // Salin foto baru ke filesDir lokal jika dipilih pengguna
            val localPath = if (imageUri != null) {
                FileStorageHelper.saveProductImage(context, imageUri, product.sku)
            } else {
                product.imageUrl
            }

            val productToSave = product.copy(imageUrl = localPath)

            val isEdit = product.id.isNotBlank() && product.id != "0"
            val result = if (isEdit) {
                repository.updateProduct(product.id, productToSave)
            } else {
                repository.createProduct(productToSave)
            }

            result.onSuccess {
                _uiState.update { state -> state.copy(isSubmitting = false, isProductFormOpen = false, editingProduct = null) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar(if (isEdit) "Produk berhasil diperbarui" else "Varian produk berhasil ditambahkan"))
                fetchProducts()
            }.onFailure { err ->
                _uiState.update { state -> state.copy(isSubmitting = false) }
                val cleanMsg = err.message?.removePrefix("Gagal menyimpan:")?.trim() ?: "Gagal menyimpan produk."
                _uiEvent.send(CatalogUiEvent.ShowSnackbar(cleanMsg, true))
            }
        }
    }

    private fun submitRestock(id: String, addedStock: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.restockProduct(id, addedStock)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false, isRestockDialogOpen = false, restockTargetProduct = null) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Stok berhasil ditambah (+$addedStock pcs)"))
                fetchProducts()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                val cleanMsg = err.message?.removePrefix("Gagal restock:")?.trim() ?: "Gagal menambah stok."
                _uiEvent.send(CatalogUiEvent.ShowSnackbar(cleanMsg, true))
            }
        }
    }

    private fun deleteProduct(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.deleteProduct(id)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Produk berhasil dihapus"))
                fetchProducts()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                val cleanMsg = err.message?.removePrefix("Gagal menghapus:")?.trim() ?: "Gagal menghapus produk."
                _uiEvent.send(CatalogUiEvent.ShowSnackbar(cleanMsg, true))
            }
        }
    }

    private fun createCategory(name: String, description: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.createCategory(name, description)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Kategori \"$name\" berhasil dibuat"))
                refreshCategories()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Gagal membuat kategori: ${err.message}", true))
            }
        }
    }

    private fun updateCategory(id: String, name: String, description: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.updateCategory(id, name, description)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Kategori berhasil diperbarui"))
                refreshCategories()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Gagal memperbarui kategori: ${err.message}", true))
            }
        }
    }

    private fun deleteCategory(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = repository.deleteCategory(id)
            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar("Kategori berhasil dihapus"))
                refreshCategories()
                fetchProducts()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _uiEvent.send(CatalogUiEvent.ShowSnackbar(err.message ?: "Gagal menghapus kategori", true))
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repo = com.example.finalproject.data.remote.ApiClient.getRepository(context)
                return CatalogViewModel(repo) as T
            }
        }

        fun provideFactory(repository: WearIqRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CatalogViewModel(repository) as T
            }
        }
    }
}
