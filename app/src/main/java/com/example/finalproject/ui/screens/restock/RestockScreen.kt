package com.example.finalproject.ui.screens.restock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.screens.catalog.components.RestockDialog
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.MutedCream
import com.example.finalproject.ui.theme.SoftCream
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import com.example.finalproject.ui.theme.WarningAmber
import com.example.finalproject.utils.CurrencyFormatter

@Composable
fun RestockScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RestockViewModel = viewModel(
        factory = RestockViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is RestockUiEvent.ShowSnackbar -> {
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
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { WearIqSnackbarHost(snackbarHostState) }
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
                        .navigationBarsPadding()
                ) {
                    // ================= 1. TOP BAR =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WarmCream.copy(alpha = 0.08f))
                                    .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = WarmCream,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Manajemen Restock",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Pantau & perbarui stok varian pakaian",
                                    fontSize = 12.sp,
                                    color = SoftCream.copy(alpha = 0.70f)
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.loadProducts() },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                                .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang Stok",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // ================= 2. RINGKASAN STOK KRITIS & MENIPIS =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RestockSummaryCard(
                            label = "Stok Habis (0)",
                            count = uiState.criticalCount,
                            accentColor = ErrorBrightRed,
                            icon = Icons.Rounded.ErrorOutline,
                            modifier = Modifier.weight(1f)
                        )
                        RestockSummaryCard(
                            label = "Stok Menipis",
                            count = uiState.lowStockCount,
                            accentColor = WarningAmber,
                            icon = Icons.Rounded.WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ================= 3. SEARCH BAR & TAB FILTER =================
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::setSearchQuery,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Cari nama pakaian, SKU, atau warna...",
                                    color = MutedCream,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = SoftCream.copy(alpha = 0.75f)
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Hapus Pencarian",
                                            tint = SoftCream.copy(alpha = 0.75f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = WarmCream,
                                unfocusedTextColor = WarmCream,
                                focusedBorderColor = CrimsonRed,
                                unfocusedBorderColor = WarmCream.copy(alpha = 0.18f),
                                focusedContainerColor = WarmCream.copy(alpha = 0.05f),
                                unfocusedContainerColor = WarmCream.copy(alpha = 0.04f),
                                cursorColor = CrimsonRed
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(
                                true to "Stok Menipis",
                                false to "Semua Produk"
                            ).forEach { (lowOnly, label) ->
                                val selected = uiState.showLowStockOnly == lowOnly
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) CrimsonRed else WarmCream.copy(alpha = 0.06f))
                                        .border(
                                            1.dp,
                                            if (selected) CrimsonRed else WarmCream.copy(alpha = 0.16f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.setShowLowStockOnly(lowOnly) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) WarmCream else SoftCream
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (uiState.isLoading && uiState.variants.isNotEmpty()) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            color = CrimsonRed,
                            trackColor = WarmCream.copy(alpha = 0.10f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // ================= 4. KONTEN UTAMA =================
                    when {
                        uiState.isLoading && uiState.variants.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CrimsonRed)
                            }
                        }

                        uiState.errorMessage != null && uiState.variants.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(DeepRedContainer.copy(alpha = 0.70f))
                                                .border(
                                                    1.dp,
                                                    ErrorBrightRed.copy(alpha = 0.45f),
                                                    RoundedCornerShape(14.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ErrorOutline,
                                                contentDescription = null,
                                                tint = ErrorBrightRed,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "Gagal Memuat Data Stok",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmCream
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = uiState.errorMessage.orEmpty(),
                                            fontSize = 12.sp,
                                            color = ErrorBrightRed,
                                            lineHeight = 18.sp
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = { viewModel.loadProducts() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = CrimsonRed,
                                                contentColor = WarmCream
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Coba Lagi", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        uiState.variants.isEmpty() -> {
                            val isAllSafe = uiState.showLowStockOnly && uiState.searchQuery.isBlank()
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (isAllSafe) SuccessEmerald.copy(alpha = 0.16f)
                                                    else WarmCream.copy(alpha = 0.08f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isAllSafe) SuccessEmerald.copy(alpha = 0.35f)
                                                    else WarmCream.copy(alpha = 0.15f),
                                                    RoundedCornerShape(16.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isAllSafe) Icons.Rounded.CheckCircle else Icons.Rounded.Inventory2,
                                                contentDescription = null,
                                                tint = if (isAllSafe) SuccessEmerald else SoftCream,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = if (isAllSafe) {
                                                "Semua stok pakaian dalam kondisi aman"
                                            } else {
                                                "Varian Pakaian Tidak Ditemukan"
                                            },
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmCream
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (isAllSafe) {
                                                "Tidak ada varian dengan jumlah stok di bawah batas minimum saat ini."
                                            } else {
                                                "Ubah kata kunci pencarian atau pilih tab Semua Produk."
                                            },
                                            fontSize = 12.sp,
                                            color = SoftCream.copy(alpha = 0.72f),
                                            lineHeight = 18.sp
                                        )
                                        if (isAllSafe) {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = { viewModel.setShowLowStockOnly(false) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = WarmCream.copy(alpha = 0.12f),
                                                    contentColor = WarmCream
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Lihat Semua Produk", fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 4.dp,
                                    bottom = 28.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(uiState.variants, key = { it.id }) { product ->
                                    RestockProductCard(
                                        product = product,
                                        isOwner = uiState.isOwner,
                                        onRestockClick = { viewModel.openRestockDialog(product) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Reuse RestockDialog dari Katalog
    uiState.selectedProductForRestock?.let { targetProduct ->
        RestockDialog(
            product = targetProduct,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { viewModel.closeRestockDialog() },
            onConfirmRestock = { addedStock ->
                viewModel.restockProduct(targetProduct.id, addedStock)
            }
        )
    }
}

@Composable
private fun RestockSummaryCard(
    label: String,
    count: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = "$count",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmCream
                )
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = SoftCream.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RestockProductCard(
    product: ProductVariant,
    isOwner: Boolean,
    onRestockClick: () -> Unit
) {
    val isCritical = product.stock == 0
    val isLow = product.stock <= product.minStock
    val badgeColor = when {
        isCritical -> ErrorBrightRed
        isLow -> WarningAmber
        else -> SuccessEmerald
    }
    val badgeText = when {
        isCritical -> "Habis (0 pcs)"
        isLow -> "Menipis (${product.stock}/${product.minStock})"
        else -> "Aman (${product.stock} pcs)"
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "SKU: ${product.sku.ifBlank { "-" }}",
                        fontSize = 11.sp,
                        color = MutedCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(1.dp, badgeColor.copy(alpha = 0.38f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val variantDetail = listOf(product.size, product.color)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    Text(
                        text = variantDetail.ifBlank { "Standar" },
                        fontSize = 12.sp,
                        color = SoftCream.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Min: ${product.minStock} pcs • ${CurrencyFormatter.formatRupiah(product.price)}",
                        fontSize = 11.sp,
                        color = MutedCream
                    )
                }

                if (isOwner) {
                    Button(
                        onClick = onRestockClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonRed,
                            contentColor = WarmCream
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Restock",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarmCream.copy(alpha = 0.06f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Restock: Owner",
                            fontSize = 11.sp,
                            color = MutedCream,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
