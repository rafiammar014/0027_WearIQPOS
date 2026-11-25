package com.example.finalproject.ui.screens.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.theme.DarkNavySurface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.screens.catalog.components.CategoryManagerSheet
import com.example.finalproject.ui.screens.catalog.components.ProductFormSheet
import com.example.finalproject.ui.screens.catalog.components.RestockDialog
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import com.example.finalproject.ui.theme.WarningAmber
import java.io.File
import java.text.DecimalFormat

/**
 * Layar Katalog Pakaian WearIQ POS (100% Jetpack Compose, Material 3, MVVM).
 * Mendukung pencarian real-time debounce 300ms, filter kategori, stok menipis,
 * CRUDS penuh produk, penyimpanan foto lokal, restock cepat, dan manajemen kategori.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    modifier: Modifier = Modifier,
    viewModel: CatalogViewModel = viewModel(
        factory = CatalogViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOwner = uiState.userRole.equals("OWNER", ignoreCase = true)
    val snackbarHostState = remember { SnackbarHostState() }

    val formSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categorySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var productToDelete by remember { mutableStateOf<ProductVariant?>(null) }

    // Tangkap UI One-Time Event (Snackbar)
    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CatalogUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DarkNavyBackground),
        containerColor = DarkNavyBackground,
        snackbarHost = { WearIqSnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // FAB Tambah Varian (Khusus OWNER)
            if (isOwner) {
                FloatingActionButton(
                    onClick = { viewModel.onIntent(CatalogIntent.OpenAddProduct) },
                    containerColor = CrimsonRed,
                    contentColor = WarmCream,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .padding(bottom = 90.dp) // Berada di atas Floating Glass Bottom Bar
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah Varian",
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Tambah Varian",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AmbientBackground {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    // ================= TOP HEADER =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Katalog Pakaian",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream,
                                letterSpacing = (-0.4).sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isOwner) "Kelola varian busana, stok & harga" else "Cari & tinjau ketersediaan pakaian kasir",
                                fontSize = 12.sp,
                                color = WarmCream.copy(alpha = 0.65f)
                            )
                        }

                        // Tombol Ikon Kaca "Kelola Kategori"
                        IconButton(
                            onClick = { viewModel.onIntent(CatalogIntent.OpenCategoryManager) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                                .border(1.dp, WarmCream.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Category,
                                contentDescription = "Kelola Kategori",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // ================= GLASS SEARCH BAR =================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onIntent(CatalogIntent.Search(it)) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Cari produk, SKU, warna, atau ukuran...",
                                    fontSize = 13.sp,
                                    color = WarmCream.copy(alpha = 0.40f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Cari",
                                    tint = WarmCream.copy(alpha = 0.65f),
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotBlank()) {
                                    IconButton(onClick = { viewModel.onIntent(CatalogIntent.Search("")) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "Hapus Pencarian",
                                            tint = WarmCream.copy(alpha = 0.70f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = WarmCream.copy(alpha = 0.08f),
                                unfocusedContainerColor = WarmCream.copy(alpha = 0.05f),
                                focusedBorderColor = CrimsonRed,
                                unfocusedBorderColor = WarmCream.copy(alpha = 0.15f),
                                focusedTextColor = WarmCream,
                                unfocusedTextColor = WarmCream,
                                cursorColor = CrimsonRed
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ================= HORIZONTAL FILTER BAR =================
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Chip "Semua"
                        item {
                            val isSelected = uiState.selectedCategoryId == null && !uiState.isLowStockOnly
                            FilterChipPill(
                                label = "Semua",
                                isSelected = isSelected,
                                onClick = {
                                    viewModel.onIntent(CatalogIntent.SelectCategory(null))
                                    if (uiState.isLowStockOnly) viewModel.onIntent(CatalogIntent.ToggleLowStock(false))
                                }
                            )
                        }

                        // Chip Kategori dari API
                        items(uiState.categories) { category ->
                            val isSelected = uiState.selectedCategoryId == category.id && !uiState.isLowStockOnly
                            FilterChipPill(
                                label = category.name,
                                isSelected = isSelected,
                                onClick = {
                                    viewModel.onIntent(CatalogIntent.SelectCategory(category.id))
                                    if (uiState.isLowStockOnly) viewModel.onIntent(CatalogIntent.ToggleLowStock(false))
                                }
                            )
                        }

                        // Chip Filter Khusus "Stok Menipis"
                        item {
                            val isActive = uiState.isLowStockOnly
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isActive) ErrorBrightRed else ErrorBrightRed.copy(alpha = 0.12f))
                                    .border(
                                        1.dp,
                                        if (isActive) ErrorBrightRed else ErrorBrightRed.copy(alpha = 0.35f),
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { viewModel.onIntent(CatalogIntent.ToggleLowStock(!isActive)) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = if (isActive) WarmCream else ErrorBrightRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Stok Menipis",
                                        fontSize = 12.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isActive) WarmCream else ErrorBrightRed
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // ================= DAFTAR PRODUK (GRID 2 KOLOM) =================
                    Box(modifier = Modifier.fillMaxSize()) {
                        when {
                            // Loading State (Shimmer Skeleton)
                            uiState.isLoading && uiState.products.isEmpty() -> {
                                CatalogLoadingSkeleton()
                            }

                            // Error State
                            uiState.errorMessage != null && uiState.products.isEmpty() -> {
                                CatalogErrorState(
                                    message = uiState.errorMessage.orEmpty(),
                                    onRetry = { viewModel.onIntent(CatalogIntent.Refresh) }
                                )
                            }

                            // Empty State
                            !uiState.isLoading && uiState.products.isEmpty() -> {
                                CatalogEmptyState(
                                    hasFilter = uiState.searchQuery.isNotBlank() || uiState.selectedCategoryId != null || uiState.isLowStockOnly,
                                    isOwner = isOwner,
                                    onResetFilter = {
                                        viewModel.onIntent(CatalogIntent.Search(""))
                                        viewModel.onIntent(CatalogIntent.SelectCategory(null))
                                        viewModel.onIntent(CatalogIntent.ToggleLowStock(false))
                                    },
                                    onAddProduct = { viewModel.onIntent(CatalogIntent.OpenAddProduct) }
                                )
                            }

                            // Product Grid Content
                            else -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    contentPadding = PaddingValues(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = 4.dp,
                                        bottom = 130.dp // Aman di atas Floating Glass Bottom Bar
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(uiState.products, key = { it.id }) { product ->
                                        ProductGridCard(
                                            product = product,
                                            isOwner = isOwner,
                                            onEdit = { viewModel.onIntent(CatalogIntent.OpenEditProduct(product)) },
                                            onRestock = { viewModel.onIntent(CatalogIntent.OpenRestock(product)) },
                                            onDelete = { productToDelete = product }
                                        )
                                    }
                                }
                            }
                        }

                        // Indikator loading kecil di pojok jika sedang merefresh data
                        if (uiState.isLoading && uiState.products.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(DarkNavyContainerHigh.copy(alpha = 0.90f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        color = CrimsonRed,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Memperbarui katalog...",
                                        fontSize = 11.sp,
                                        color = WarmCream
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ================= MODAL SHEETS & DIALOGS =================

    // Modal Form Produk (Tambah / Edit)
    if (uiState.isProductFormOpen) {
        ProductFormSheet(
            sheetState = formSheetState,
            categories = uiState.categories,
            editingProduct = uiState.editingProduct,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { viewModel.onIntent(CatalogIntent.CloseProductForm) },
            onSave = { product, imageUri, context ->
                viewModel.onIntent(CatalogIntent.SaveProduct(product, imageUri, context))
            }
        )
    }

    // Modal Kelola Kategori (CRUDS)
    if (uiState.isCategoryManagerOpen) {
        CategoryManagerSheet(
            sheetState = categorySheetState,
            categories = uiState.categories,
            userRole = uiState.userRole,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { viewModel.onIntent(CatalogIntent.CloseCategoryManager) },
            onCreateCategory = { name, desc ->
                viewModel.onIntent(CatalogIntent.CreateCategory(name, desc))
            },
            onUpdateCategory = { id, name, desc ->
                viewModel.onIntent(CatalogIntent.UpdateCategory(id, name, desc))
            },
            onDeleteCategory = { id ->
                viewModel.onIntent(CatalogIntent.DeleteCategory(id))
            }
        )
    }

    // Dialog Restock Cepat
    if (uiState.isRestockDialogOpen && uiState.restockTargetProduct != null) {
        RestockDialog(
            product = uiState.restockTargetProduct!!,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { viewModel.onIntent(CatalogIntent.CloseRestock) },
            onConfirmRestock = { addedStock ->
                viewModel.onIntent(CatalogIntent.SubmitRestock(uiState.restockTargetProduct!!.id, addedStock))
            }
        )
    }

    // Dialog Konfirmasi Hapus Produk
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Hapus Varian Busana?",
                    fontWeight = FontWeight.Bold,
                    color = WarmCream,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus \"${productToDelete?.name}\" (SKU: ${productToDelete?.sku})? Data varian akan dihapus dari katalog.",
                    color = WarmCream.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        productToDelete?.let { viewModel.onIntent(CatalogIntent.DeleteProduct(it.id)) }
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorBrightRed,
                        contentColor = WarmCream
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Hapus Produk")
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Batal", color = WarmCream.copy(alpha = 0.70f))
                }
            }
        )
    }
}

/**
 * Kartu Produk Grid Glassmorphism 20.dp
 */
@Composable
private fun ProductGridCard(
    product: ProductVariant,
    isOwner: Boolean,
    onEdit: () -> Unit,
    onRestock: () -> Unit,
    onDelete: () -> Unit
) {
    // Indikator Stok Semantik
    val stockColor = when {
        product.stock <= product.minStock -> ErrorBrightRed
        product.stock <= product.minStock * 2 -> WarningAmber
        else -> SuccessEmerald
    }

    val stockLabel = when {
        product.stock <= 0 -> "Habis"
        product.stock <= product.minStock -> "${product.stock} pcs (Kritis)"
        else -> "${product.stock} pcs"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCream.copy(alpha = 0.07f))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(WarmCream.copy(alpha = 0.22f), Color.Transparent)
                ),
                RoundedCornerShape(20.dp)
            )
            .padding(10.dp)
    ) {
        Column {
            // Thumbnail Foto Produk Rasio 4:3
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkNavyContainerHigh.copy(alpha = 0.65f))
            ) {
                val imageFile = product.imageUrl?.let { File(it) }
                if (imageFile != null && imageFile.exists()) {
                    AsyncImage(
                        model = imageFile,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Fallback container kaca + ikon Checkroom
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checkroom,
                            contentDescription = null,
                            tint = WarmCream.copy(alpha = 0.35f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Badge Ukuran di Pojok Kiri Atas
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkNavyBackground.copy(alpha = 0.85f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = product.size,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                }

                // Badge Stok Semantik di Pojok Kanan Atas
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(stockColor.copy(alpha = 0.90f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stockLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nama Produk
            // Nama Produk dengan minLines = 2 dan maxLines = 2 agar tinggi kartu seragam
            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCream,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Label Warna & SKU
            Text(
                text = "${product.color} • ${product.sku}",
                fontSize = 11.sp,
                color = WarmCream.copy(alpha = 0.60f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Harga Jual (Bold, Cream)
            Text(
                text = formatRupiah(product.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = WarmCream
            )

            // Info Khusus OWNER: Harga Modal (Cream 65% #A6F5EFE6) & Baris Aksi Cepat
            if (isOwner) {
                if (product.costPrice != null && product.costPrice > 0) {
                    Text(
                        text = "Modal: ${formatRupiah(product.costPrice)}",
                        fontSize = 10.sp,
                        color = Color(0xA6F5EFE6)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                var isMenuOpen by remember { mutableStateOf(false) }

                // Baris Aksi Rapih: 1 Tombol + Restock Lega (weight 1f, tinggi 38.dp) + Menu MoreVert
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tombol Restock Cepat Lega
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CrimsonRed.copy(alpha = 0.18f))
                            .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onRestock),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = CrimsonRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "+ Restock",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrimsonRed
                            )
                        }
                    }

                    // Tombol Menu Lainnya (MoreVert) -> DropdownMenu
                    Box {
                        IconButton(
                            onClick = { isMenuOpen = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                                .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Menu Aksi",
                                tint = WarmCream,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = isMenuOpen,
                            onDismissRequest = { isMenuOpen = false },
                            modifier = Modifier
                                .background(DarkNavySurface)
                                .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit Varian", color = WarmCream, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = WarmCream,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    isMenuOpen = false
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus Varian", color = ErrorBrightRed, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = null,
                                        tint = ErrorBrightRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    isMenuOpen = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) WarmCream else WarmCream.copy(alpha = 0.08f))
            .border(
                1.dp,
                if (isSelected) WarmCream else WarmCream.copy(alpha = 0.15f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) DarkNavyBackground else WarmCream
        )
    }
}

@Composable
private fun CatalogLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonCard(modifier = Modifier.weight(1f))
            SkeletonCard(modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonCard(modifier = Modifier.weight(1f))
            SkeletonCard(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SkeletonCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCream.copy(alpha = 0.05f))
            .padding(10.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmCream.copy(alpha = 0.08f))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarmCream.copy(alpha = 0.08f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(WarmCream.copy(alpha = 0.05f))
            )
        }
    }
}

@Composable
private fun CatalogEmptyState(
    hasFilter: Boolean,
    isOwner: Boolean,
    onResetFilter: () -> Unit,
    onAddProduct: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(WarmCream.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Checkroom,
                contentDescription = null,
                tint = WarmCream.copy(alpha = 0.65f),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (hasFilter) "Tidak Ada Produk yang Cocok" else "Katalog Masih Kosong",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = WarmCream
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (hasFilter)
                "Coba ubah kata kunci pencarian atau reset filter kategori."
            else
                "Tambahkan varian busana pertama Anda untuk mulai mengelola stok dan kasir.",
            fontSize = 13.sp,
            color = WarmCream.copy(alpha = 0.65f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (hasFilter) {
            Button(
                onClick = onResetFilter,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmCream.copy(alpha = 0.15f),
                    contentColor = WarmCream
                )
            ) {
                Text("Reset Semua Filter", fontWeight = FontWeight.SemiBold)
            }
        } else if (isOwner) {
            Button(
                onClick = onAddProduct,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRed,
                    contentColor = WarmCream
                )
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Produk Sekarang", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CatalogErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ErrorBrightRed.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = ErrorBrightRed,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Gagal Memuat Katalog",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = WarmCream
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = message,
            fontSize = 12.sp,
            color = WarmCream.copy(alpha = 0.65f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonRed,
                contentColor = WarmCream
            )
        ) {
            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Coba Lagi")
        }
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
