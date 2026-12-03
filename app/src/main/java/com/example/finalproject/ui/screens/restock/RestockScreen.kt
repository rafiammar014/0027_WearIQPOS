package com.example.finalproject.ui.screens.restock

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.AnimatedSearchBar
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.SunsetPillButton
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.screens.catalog.components.RestockDialog
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedGlassCard
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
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
            .background(TwilightNavy),
        containerColor = TwilightNavy,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { WearIqSnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AmbientBackground {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Matikan bulan sabit agar tidak bertabrakan dengan subjudul & ikon Refresh
                    UixiqbalScenicHeader(
                        variant = ScenicVariant.MOONLIGHT,
                        height = 220.dp,
                        showMoon = false,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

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
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GlassIconButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Kembali",
                                    onClick = onBack
                                )

                                Column {
                                    Text(
                                        text = "Manajemen Restock",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Pantau & perbarui stok varian pakaian",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            GlassIconButton(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang Stok",
                                onClick = { viewModel.loadProducts() }
                            )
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
                                activeColor = CoralRose,
                                icon = Icons.Rounded.ErrorOutline,
                                modifier = Modifier.weight(1f)
                            )
                            RestockSummaryCard(
                                label = "Stok Menipis",
                                count = uiState.lowStockCount,
                                activeColor = AmberGold,
                                icon = Icons.Rounded.WarningAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // ================= 3. SEARCH BAR & SLIDING SEGMENTED PILL =================
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AnimatedSearchBar(
                                query = uiState.searchQuery,
                                onQueryChange = viewModel::setSearchQuery,
                                placeholder = "Cari nama pakaian, SKU, atau warna...",
                                focusAccentColor = SkyAzure
                            )

                            SlidingSegmentedFilter(
                                showLowStockOnly = uiState.showLowStockOnly,
                                onSelect = viewModel::setShowLowStockOnly
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (uiState.isLoading && uiState.variants.isNotEmpty()) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                color = SunsetCoral,
                                trackColor = FrostedGlassFill
                            )
                            Spacer(modifier = Modifier.height(10.dp))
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
                                    CircularProgressIndicator(color = SunsetCoral)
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
                                                    .size(54.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(DeepRedContainer.copy(alpha = 0.70f))
                                                    .border(
                                                        1.dp,
                                                        CoralRose.copy(alpha = 0.45f),
                                                        RoundedCornerShape(16.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = CoralRose,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text(
                                                text = "Gagal Memuat Data Stok",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = uiState.errorMessage.orEmpty(),
                                                fontSize = 12.sp,
                                                color = CoralRose,
                                                lineHeight = 18.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(18.dp))
                                            SunsetPillButton(
                                                onClick = { viewModel.loadProducts() },
                                                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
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
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isAllSafe) SageMint.copy(alpha = 0.16f)
                                                        else FrostedGlassFill
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isAllSafe) SageMint.copy(alpha = 0.45f)
                                                        else FrostedBorderBottom,
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isAllSafe) {
                                                        Icons.Rounded.Verified
                                                    } else {
                                                        Icons.Rounded.Inventory2
                                                    },
                                                    contentDescription = null,
                                                    tint = if (isAllSafe) SageMint else TextSecondary,
                                                    modifier = Modifier.size(30.dp)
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
                                                color = TextPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (isAllSafe) {
                                                    "Tidak ada varian dengan jumlah stok di bawah batas minimum saat ini."
                                                } else {
                                                    "Ubah kata kunci pencarian atau pilih tab Semua Produk."
                                                },
                                                fontSize = 12.sp,
                                                color = TextSecondary,
                                                lineHeight = 18.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            if (isAllSafe) {
                                                Spacer(modifier = Modifier.height(16.dp))
                                                Button(
                                                    onClick = { viewModel.setShowLowStockOnly(false) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = FrostedGlassFill,
                                                        contentColor = TextPrimary
                                                    ),
                                                    shape = RoundedCornerShape(16.dp)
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
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
private fun SlidingSegmentedFilter(
    showLowStockOnly: Boolean,
    onSelect: (Boolean) -> Unit
) {
    val capsuleShape = RoundedCornerShape(18.dp)
    val pillShape = RoundedCornerShape(14.dp)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(capsuleShape)
            .background(FrostedGlassFill)
            .border(1.dp, FrostedBorderBottom, capsuleShape)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (showLowStockOnly) 0.dp else segmentWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "restockFilterIndicator"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 8.dp,
                    shape = pillShape,
                    ambientColor = SunsetCoral.copy(alpha = 0.35f),
                    spotColor = SunsetCoral.copy(alpha = 0.45f)
                )
                .clip(pillShape)
                .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            val lowTextColor by animateColorAsState(
                targetValue = if (showLowStockOnly) TextPrimary else TextSecondary,
                animationSpec = tween(180),
                label = "lowText"
            )
            val allTextColor by animateColorAsState(
                targetValue = if (!showLowStockOnly) TextPrimary else TextSecondary,
                animationSpec = tween(180),
                label = "allText"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .bounceClick(pressScale = 0.96f) { onSelect(true) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Stok Menipis",
                    fontSize = 13.sp,
                    fontWeight = if (showLowStockOnly) FontWeight.Bold else FontWeight.Medium,
                    color = lowTextColor
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .bounceClick(pressScale = 0.96f) { onSelect(false) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Semua Produk",
                    fontSize = 13.sp,
                    fontWeight = if (!showLowStockOnly) FontWeight.Bold else FontWeight.Medium,
                    color = allTextColor
                )
            }
        }
    }
}

@Composable
private fun RestockSummaryCard(
    label: String,
    count: Int,
    activeColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val animatedCount by animateIntAsState(
        targetValue = count,
        animationSpec = tween(320),
        label = "restockSummaryCount"
    )
    val semanticColor by animateColorAsState(
        targetValue = if (count > 0) activeColor else SageMint,
        animationSpec = tween(260),
        label = "restockSummaryColor"
    )
    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        semanticColor.copy(alpha = 0.16f),
                        FrostedGlassCard
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(semanticColor.copy(alpha = 0.45f), FrostedBorderBottom)
                ),
                shape = cardShape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(semanticColor.copy(alpha = 0.18f))
                    .border(1.dp, semanticColor.copy(alpha = 0.40f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (count == 0) Icons.Rounded.Verified else icon,
                    contentDescription = null,
                    tint = semanticColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "$animatedCount",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = TextSecondary,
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
        isCritical -> CoralRose
        isLow -> AmberGold
        else -> SageMint
    }
    val badgeText = when {
        isCritical -> "Habis (0 pcs)"
        isLow -> "Menipis (${product.stock}/${product.minStock})"
        else -> "Aman (${product.stock} pcs)"
    }

    val targetStock = (product.minStock * 2f).coerceAtLeast(1f)
    val rawProgress = (product.stock.toFloat() / targetStock).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(420),
        label = "stockProgressBar"
    )

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SKU: ${product.sku.ifBlank { "-" }}",
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(1.dp, badgeColor.copy(alpha = 0.38f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    AnimatedContent(
                        targetState = badgeText,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.88f, animationSpec = tween(180)))
                                .togetherWith(fadeOut(tween(120)))
                        },
                        label = "restockStatusBadge"
                    ) { label ->
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val variantDetail = listOf(product.size, product.color)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    Text(
                        text = variantDetail.ifBlank { "Standar" },
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Min: ${product.minStock} pcs • ${CurrencyFormatter.formatRupiah(product.price)}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                if (isOwner) {
                    val pillShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .bounceClick(pressScale = 0.94f, onClick = onRestockClick)
                            .shadow(
                                elevation = 8.dp,
                                shape = pillShape,
                                ambientColor = SunsetCoral.copy(alpha = 0.35f),
                                spotColor = SunsetCoral.copy(alpha = 0.45f)
                            )
                            .clip(pillShape)
                            .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Restock",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(FrostedGlassFill)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Restock: Owner",
                            fontSize = 11.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ================= ANIMATED STOCK LEVEL PROGRESS BAR =================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(FrostedGlassFill)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(badgeColor)
                )
            }
        }
    }
}
