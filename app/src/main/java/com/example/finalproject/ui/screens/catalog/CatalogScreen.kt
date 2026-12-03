package com.example.finalproject.ui.screens.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.AnimatedSearchBar
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.SunsetPillButton
import com.example.finalproject.ui.components.UixiqbalFilterChip
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.components.bouncePress
import com.example.finalproject.ui.screens.catalog.components.CategoryManagerSheet
import com.example.finalproject.ui.screens.catalog.components.ProductFormSheet
import com.example.finalproject.ui.screens.catalog.components.RestockDialog
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface
import java.io.File
import java.text.DecimalFormat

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

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CatalogUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TwilightNavy)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(TwilightNavy),
            containerColor = TwilightNavy,
            contentWindowInsets = WindowInsets(0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AmbientBackground {
                    UixiqbalScenicHeader(
                        variant = ScenicVariant.MOONLIGHT,
                        height = 195.dp
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        // ================= TOP HEADER =================
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Katalog Pakaian",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    letterSpacing = (-0.4).sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isOwner) {
                                        "Kelola varian busana, stok & harga"
                                    } else {
                                        "Cari & tinjau ketersediaan pakaian kasir"
                                    },
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            if (isOwner) {
                                GlassIconButton(
                                    icon = Icons.Rounded.Category,
                                    contentDescription = "Kelola Kategori",
                                    onClick = { viewModel.onIntent(CatalogIntent.OpenCategoryManager) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // ================= SEARCH BAR =================
                        AnimatedSearchBar(
                            query = uiState.searchQuery,
                            onQueryChange = { viewModel.onIntent(CatalogIntent.Search(it)) },
                            placeholder = "Cari produk, SKU, warna, atau ukuran...",
                            modifier = Modifier.padding(horizontal = 20.dp),
                            focusAccentColor = SkyAzure
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // ================= HORIZONTAL FILTER BAR =================
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item(key = "filter_all") {
                                val isSelected = uiState.selectedCategoryId == null && !uiState.isLowStockOnly
                                UixiqbalFilterChip(
                                    label = "Semua",
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.onIntent(CatalogIntent.SelectCategory(null))
                                        if (uiState.isLowStockOnly) {
                                            viewModel.onIntent(CatalogIntent.ToggleLowStock(false))
                                        }
                                    },
                                    accentColor = SunsetCoral
                                )
                            }

                            items(uiState.categories, key = { it.id }) { category ->
                                val isSelected = uiState.selectedCategoryId == category.id && !uiState.isLowStockOnly
                                UixiqbalFilterChip(
                                    label = category.name,
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.onIntent(CatalogIntent.SelectCategory(category.id))
                                        if (uiState.isLowStockOnly) {
                                            viewModel.onIntent(CatalogIntent.ToggleLowStock(false))
                                        }
                                    },
                                    accentColor = SunsetCoral
                                )
                            }

                            item(key = "filter_low_stock") {
                                val isActive = uiState.isLowStockOnly
                                val shape = RoundedCornerShape(16.dp)
                                val bgColor by animateColorAsState(
                                    targetValue = if (isActive) AmberGold.copy(alpha = 0.28f) else FrostedGlassFill,
                                    animationSpec = tween(200),
                                    label = "lowStockBg"
                                )
                                val borderColor by animateColorAsState(
                                    targetValue = if (isActive) AmberGold else AmberGold.copy(alpha = 0.40f),
                                    animationSpec = tween(200),
                                    label = "lowStockBorder"
                                )
                                val labelColor by animateColorAsState(
                                    targetValue = if (isActive) TextPrimary else AmberGold,
                                    animationSpec = tween(180),
                                    label = "lowStockText"
                                )

                                Box(
                                    modifier = Modifier
                                        .bounceClick(pressScale = 0.94f) {
                                            viewModel.onIntent(CatalogIntent.ToggleLowStock(!isActive))
                                        }
                                        .clip(shape)
                                        .background(bgColor)
                                        .border(1.dp, borderColor, shape)
                                        .padding(horizontal = 14.dp, vertical = 9.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = AmberGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Stok Menipis",
                                            fontSize = 12.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                            color = labelColor
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // ================= DAFTAR PRODUK (GRID 2 KOLOM) =================
                        Box(modifier = Modifier.fillMaxSize()) {
                            when {
                                uiState.isLoading && uiState.products.isEmpty() -> {
                                    CatalogLoadingSkeleton()
                                }

                                uiState.errorMessage != null && uiState.products.isEmpty() -> {
                                    CatalogErrorState(
                                        message = uiState.errorMessage.orEmpty(),
                                        onRetry = { viewModel.onIntent(CatalogIntent.Refresh) }
                                    )
                                }

                                !uiState.isLoading && uiState.products.isEmpty() -> {
                                    CatalogEmptyState(
                                        hasFilter = uiState.searchQuery.isNotBlank() ||
                                            uiState.selectedCategoryId != null ||
                                            uiState.isLowStockOnly,
                                        isOwner = isOwner,
                                        onResetFilter = {
                                            viewModel.onIntent(CatalogIntent.Search(""))
                                            viewModel.onIntent(CatalogIntent.SelectCategory(null))
                                            viewModel.onIntent(CatalogIntent.ToggleLowStock(false))
                                        },
                                        onAddProduct = { viewModel.onIntent(CatalogIntent.OpenAddProduct) }
                                    )
                                }

                                else -> {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        contentPadding = PaddingValues(
                                            start = 20.dp,
                                            end = 20.dp,
                                            top = 2.dp,
                                            bottom = 170.dp
                                        ),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(uiState.products, key = { it.id }) { product ->
                                            ProductGridCard(
                                                product = product,
                                                isOwner = isOwner,
                                                onEdit = {
                                                    viewModel.onIntent(CatalogIntent.OpenEditProduct(product))
                                                },
                                                onRestock = {
                                                    viewModel.onIntent(CatalogIntent.OpenRestock(product))
                                                },
                                                onDelete = { productToDelete = product }
                                            )
                                        }
                                    }
                                }
                            }

                            if (uiState.isLoading && uiState.products.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(TwilightSurface.copy(alpha = 0.94f))
                                        .border(1.dp, FrostedBorderTop, RoundedCornerShape(50))
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(13.dp),
                                            color = SunsetCoral,
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = "Memperbarui katalog...",
                                            fontSize = 11.sp,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ================= FLOATING ACTION BUTTON (OWNER ONLY) =================
        if (isOwner) {
            val fabShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 20.dp, bottom = 92.dp)
                    .bounceClick(pressScale = 0.94f) {
                        viewModel.onIntent(CatalogIntent.OpenAddProduct)
                    }
                    .shadow(
                        elevation = 16.dp,
                        shape = fabShape,
                        ambientColor = SunsetCoral.copy(alpha = 0.50f),
                        spotColor = SunsetCoral.copy(alpha = 0.60f)
                    )
                    .clip(fabShape)
                    .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), fabShape)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Varian",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tambah Varian",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                }
            }
        }

        // ================= SNACKBAR OVERLAY (RAPI DI BAWAH, DI ATAS DOCK & FAB) =================
        WearIqSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (isOwner) 62.dp else 0.dp)
        )
    }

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

    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CoralRose.copy(alpha = 0.16f))
                        .border(1.dp, CoralRose.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = CoralRose,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Hapus Varian Busana?",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus \"${productToDelete?.name}\" (SKU: ${productToDelete?.sku})? Data varian akan dihapus dari katalog.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                val deleteInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        productToDelete?.let { viewModel.onIntent(CatalogIntent.DeleteProduct(it.id)) }
                        productToDelete = null
                    },
                    interactionSource = deleteInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralRose,
                        contentColor = TwilightNavy
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.bouncePress(deleteInteraction, pressScale = 0.94f)
                ) {
                    Text("Hapus Produk", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProductGridCard(
    product: ProductVariant,
    isOwner: Boolean,
    onEdit: () -> Unit,
    onRestock: () -> Unit,
    onDelete: () -> Unit
) {
    val isLowOrCritical = product.stock <= product.minStock
    val stockColor = when {
        product.stock <= 0 -> CoralRose
        isLowOrCritical -> AmberGold
        else -> SageMint
    }

    val stockLabel = when {
        product.stock <= 0 -> "Habis"
        isLowOrCritical -> "${product.stock} pcs (Kritis)"
        else -> "${product.stock} pcs"
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isOwner) {
                    Modifier.bounceClick(pressScale = 0.97f, onClick = onEdit)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1F3858),
                                Color(0xFF14243A)
                            )
                        )
                    )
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
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        SkyAzure.copy(alpha = 0.14f),
                                        Color.Transparent
                                    ),
                                    center = Offset(0f, 0f),
                                    radius = 320f
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(FrostedGlassFill)
                                .border(1.dp, FrostedBorderTop.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Checkroom,
                                contentDescription = null,
                                tint = TextSecondary.copy(alpha = 0.85f),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // Size Badge dalam frosted dark glass pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x990D1B2A))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = product.size,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                // Stock Badge dengan AnimatedContent
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(stockColor.copy(alpha = 0.92f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    AnimatedContent(
                        targetState = stockLabel,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.86f, animationSpec = tween(180)))
                                .togetherWith(fadeOut(tween(120)))
                        },
                        label = "catalogStockBadge"
                    ) { label ->
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TwilightNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "${product.color} • ${product.sku}",
                fontSize = 11.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formatRupiah(product.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SunsetPeach
            )

            if (isOwner) {
                if (product.costPrice != null && product.costPrice > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Modal: ${formatRupiah(product.costPrice)}",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                var isMenuOpen by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val restockBrush = if (isLowOrCritical) {
                        Brush.horizontalGradient(
                            listOf(
                                SunsetCoral.copy(alpha = 0.26f),
                                SunsetPeach.copy(alpha = 0.20f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                SkyAzure.copy(alpha = 0.20f),
                                SkyAzure.copy(alpha = 0.12f)
                            )
                        )
                    }
                    val restockBorder = if (isLowOrCritical) {
                        SunsetCoral.copy(alpha = 0.55f)
                    } else {
                        SkyAzure.copy(alpha = 0.45f)
                    }
                    val restockTint = if (isLowOrCritical) SunsetPeach else SkyAzure

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .bounceClick(pressScale = 0.94f, onClick = onRestock)
                            .clip(RoundedCornerShape(14.dp))
                            .background(restockBrush)
                            .border(1.dp, restockBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = restockTint,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "+ Restock",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = restockTint
                            )
                        }
                    }

                    Box {
                        val menuInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = { isMenuOpen = true },
                            interactionSource = menuInteraction,
                            modifier = Modifier
                                .size(38.dp)
                                .bouncePress(menuInteraction, pressScale = 0.90f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(FrostedGlassFill)
                                .border(1.dp, FrostedBorderBottom, RoundedCornerShape(14.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Menu Aksi",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = isMenuOpen,
                            onDismissRequest = { isMenuOpen = false },
                            modifier = Modifier
                                .background(TwilightSurface)
                                .border(1.dp, FrostedBorderTop, RoundedCornerShape(14.dp))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit Varian", color = TextPrimary, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = SkyAzure,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    isMenuOpen = false
                                    onEdit()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus Varian", color = CoralRose, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = null,
                                        tint = CoralRose,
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
private fun CatalogLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SkeletonCard(modifier = Modifier.weight(1f))
            SkeletonCard(modifier = Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SkeletonCard(modifier = Modifier.weight(1f))
            SkeletonCard(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SkeletonCard(modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FrostedGlassFill)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(FrostedGlassFill)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(FrostedGlassFill.copy(alpha = 0.08f))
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
                .background(FrostedGlassFill)
                .border(1.dp, FrostedBorderTop, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Checkroom,
                contentDescription = null,
                tint = SkyAzure,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (hasFilter) "Tidak Ada Produk yang Cocok" else "Katalog Masih Kosong",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (hasFilter) {
                "Coba ubah kata kunci pencarian atau reset filter kategori."
            } else {
                "Tambahkan varian busana pertama Anda untuk mulai mengelola stok dan kasir."
            },
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (hasFilter) {
            Button(
                onClick = onResetFilter,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FrostedGlassFill,
                    contentColor = TextPrimary
                )
            ) {
                Text("Reset Semua Filter", fontWeight = FontWeight.SemiBold)
            }
        } else if (isOwner) {
            SunsetPillButton(onClick = onAddProduct) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Produk Sekarang", fontWeight = FontWeight.Bold, color = TextPrimary)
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
                .background(CoralRose.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = CoralRose,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Gagal Memuat Katalog",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = message,
            fontSize = 12.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        SunsetPillButton(onClick = onRetry) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Coba Lagi", fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
