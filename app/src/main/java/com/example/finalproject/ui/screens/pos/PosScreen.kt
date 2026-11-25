package com.example.finalproject.ui.screens.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.screens.pos.components.CartCheckoutBottomSheet
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import com.example.finalproject.ui.theme.WarningAmber
import java.io.File
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    onNavigateToHistory: () -> Unit = {},
    onNavigateToReceipt: (Transaction) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PosViewModel = viewModel(
        factory = PosViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val cartSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Snapshot nilai terakhir untuk mencegah Sticky Bar menampilkan "0 Pakaian • Rp 0" saat exit animation
    var lastValidItemCount by remember { androidx.compose.runtime.mutableIntStateOf(1) }
    var lastValidTotalAmount by remember { androidx.compose.runtime.mutableDoubleStateOf(0.0) }

    if (uiState.totalItemsCount > 0) {
        lastValidItemCount = uiState.totalItemsCount
        lastValidTotalAmount = uiState.totalAmount
    }

    // Muat ulang data varian produk setiap kali layar Kasir dibuka
    LaunchedEffect(Unit) {
        viewModel.onIntent(PosIntent.Refresh)
    }

    // Tangani One-Time Event dari ViewModel
    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PosUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is PosUiEvent.NavigateToReceipt -> {
                    onNavigateToReceipt(event.transaction)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DarkNavyBackground),
        containerColor = DarkNavyBackground,
        snackbarHost = { com.example.finalproject.ui.components.WearIqSnackbarHost(snackbarHostState) }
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
                    // ================= 1. TOP HEADER =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Kasir (POS)",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream,
                                letterSpacing = (-0.4).sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Pilih pakaian dan proses transaksi penjualan",
                                fontSize = 12.sp,
                                color = WarmCream.copy(alpha = 0.65f)
                            )
                        }

                        // Tombol Ikon Kaca Menuju Riwayat Transaksi
                        IconButton(
                            onClick = onNavigateToHistory,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                                .border(1.dp, WarmCream.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                contentDescription = "Riwayat Transaksi",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // ================= 2. GLASS SEARCH BAR =================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onIntent(PosIntent.Search(it)) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Cari nama pakaian atau kode SKU...",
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
                                    IconButton(onClick = { viewModel.onIntent(PosIntent.Search("")) }) {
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

                    // ================= 3. BARIS CHIP FILTER KATEGORI =================
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            val isSelected = uiState.selectedCategoryId == null
                            PosFilterChip(
                                label = "Semua",
                                isSelected = isSelected,
                                onClick = { viewModel.onIntent(PosIntent.SelectCategory(null)) }
                            )
                        }

                        items(uiState.categories) { category ->
                            val isSelected = uiState.selectedCategoryId == category.id
                            PosFilterChip(
                                label = category.name,
                                isSelected = isSelected,
                                onClick = { viewModel.onIntent(PosIntent.SelectCategory(category.id)) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // ================= 4. DAFTAR VARIAN SIAP JUAL (GRID 2 KOLOM) =================
                    Box(modifier = Modifier.fillMaxSize()) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 4.dp,
                                bottom = 200.dp // Ruang aman ekstra di atas Sticky Bar & Floating Bottom Bar
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.products, key = { it.id }) { product ->
                                val inCartQty = uiState.cart[product.id]?.quantity ?: 0

                                PosProductCard(
                                    product = product,
                                    cartQty = inCartQty,
                                    onAddToCart = { viewModel.onIntent(PosIntent.AddToCart(product)) },
                                    onIncrement = { viewModel.onIntent(PosIntent.IncrementCart(product.id)) },
                                    onDecrement = { viewModel.onIntent(PosIntent.DecrementCart(product.id)) }
                                )
                            }
                        }
                    }
                }
            }

            // ================= 5. STICKY FLOATING CHECKOUT BAR =================
            // Muncul di atas Floating Glass Bottom Navigation Bar saat keranjang tidak kosong
            AnimatedVisibility(
                visible = uiState.totalItemsCount > 0,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 92.dp) // Berada tepat di atas dermaga navigasi utama
                    .padding(horizontal = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(WarmCream) // Editorial Contrast Cream Solid (#F5EFE6)
                        .clickable { viewModel.onIntent(PosIntent.OpenCartSheet) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(DarkNavyBackground),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingCart,
                                    contentDescription = null,
                                    tint = WarmCream,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            val displayItems = if (uiState.totalItemsCount > 0) uiState.totalItemsCount else lastValidItemCount
                            val displayAmount = if (uiState.totalItemsCount > 0) uiState.totalAmount else lastValidTotalAmount

                            Column {
                                Text(
                                    text = "$displayItems Pakaian",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkNavyBackground.copy(alpha = 0.70f)
                                )
                                Text(
                                    text = formatRupiah(displayAmount),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavyBackground
                                )
                            }
                        }

                        // Tombol Aksi "Bayar" (Red Solid #E63946)
                        Button(
                            onClick = { viewModel.onIntent(PosIntent.OpenCartSheet) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonRed,
                                contentColor = WarmCream
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Bayar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // ================= MODAL BOTTOM SHEET KERANJANG =================
    if (uiState.isCartSheetOpen) {
        CartCheckoutBottomSheet(
            sheetState = cartSheetState,
            cartItems = uiState.cart.values.toList(),
            totalAmount = uiState.totalAmount,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { viewModel.onIntent(PosIntent.CloseCartSheet) },
            onIncrement = { viewModel.onIntent(PosIntent.IncrementCart(it)) },
            onDecrement = { viewModel.onIntent(PosIntent.DecrementCart(it)) },
            onRemove = { viewModel.onIntent(PosIntent.RemoveFromCart(it)) },
            onCheckout = { custName, payMethod, amtPaid, change, note ->
                viewModel.onIntent(
                    PosIntent.Checkout(
                        customerName = custName,
                        paymentMethod = payMethod,
                        amountPaid = amtPaid,
                        change = change,
                        note = note
                    )
                )
            }
        )
    }
}

/**
 * Kartu Produk POS dengan Kontrol Kuantitas Langsung
 */
@Composable
private fun PosProductCard(
    product: ProductVariant,
    cartQty: Int,
    onAddToCart: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val isOutOfStock = product.stock <= 0

    val stockColor = when {
        isOutOfStock -> ErrorBrightRed
        product.stock <= product.minStock -> WarningAmber
        else -> SuccessEmerald
    }

    val stockLabel = when {
        isOutOfStock -> "Habis"
        product.stock <= product.minStock -> "${product.stock} pcs"
        else -> "${product.stock} pcs"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCream.copy(alpha = 0.07f))
            .border(
                1.dp,
                Brush.linearGradient(listOf(WarmCream.copy(alpha = 0.20f), Color.Transparent)),
                RoundedCornerShape(20.dp)
            )
            .alpha(if (isOutOfStock) 0.48f else 1.0f)
            .padding(10.dp)
    ) {
        Column {
            // Foto Produk 4:3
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
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checkroom,
                            contentDescription = null,
                            tint = WarmCream.copy(alpha = 0.35f),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Badge Ukuran & Warna
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkNavyBackground.copy(alpha = 0.85f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${product.size} • ${product.color}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                }

                // Badge Sisa Stok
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
            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCream,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Harga Jual
            Text(
                text = formatRupiah(product.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = WarmCream
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Kontrol Keranjang
            if (cartQty == 0) {
                // Tombol "+ Tambah"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isOutOfStock) WarmCream.copy(alpha = 0.05f) else WarmCream.copy(alpha = 0.10f))
                        .border(
                            1.dp,
                            if (isOutOfStock) WarmCream.copy(alpha = 0.10f) else CrimsonRed.copy(alpha = 0.50f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable(enabled = !isOutOfStock, onClick = onAddToCart),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = if (isOutOfStock) WarmCream.copy(alpha = 0.4f) else CrimsonRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isOutOfStock) "Stok Habis" else "Tambah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOutOfStock) WarmCream.copy(alpha = 0.4f) else WarmCream
                        )
                    }
                }
            } else {
                // Stepper [- qty +]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrimsonRed),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onDecrement),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurang",
                            tint = WarmCream,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = "$cartQty",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onIncrement),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah",
                            tint = WarmCream,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosFilterChip(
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

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
