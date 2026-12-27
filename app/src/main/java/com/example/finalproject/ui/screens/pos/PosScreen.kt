package com.example.finalproject.ui.screens.pos

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import com.example.finalproject.ui.components.ProductVisualPlaceholder
import com.example.finalproject.ui.components.StaggeredAnimatedBox
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import com.example.finalproject.ui.screens.pos.components.CartCheckoutBottomSheet
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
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
import com.example.finalproject.ui.theme.TwilightSurface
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

    var lastValidItemCount by remember { mutableIntStateOf(1) }
    var lastValidTotalAmount by remember { mutableDoubleStateOf(0.0) }
    val coroutineScope = rememberCoroutineScope()
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    var cartTargetCenter by remember { mutableStateOf(Offset(200f, 1600f)) }
    val flyingOrbs = remember { mutableStateListOf<FlyingOrb>() }
    var nextOrbId by remember { mutableIntStateOf(0) }

    fun triggerFlyToCart(startInRoot: Offset) {
        val id = nextOrbId++
        val startLocal = startInRoot - rootOffset
        val endLocal = cartTargetCenter - rootOffset
        val orb = FlyingOrb(id = id, start = startLocal, end = endLocal)
        flyingOrbs.add(orb)
        coroutineScope.launch {
            orb.progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
            flyingOrbs.remove(orb)
        }
    }

    if (uiState.totalItemsCount > 0) {
        lastValidItemCount = uiState.totalItemsCount
        lastValidTotalAmount = uiState.totalAmount
    }

    LaunchedEffect(Unit) {
        viewModel.onIntent(PosIntent.Refresh)
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PosUiEvent.ShowSnackbar -> {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(event.message)
                    }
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
            .background(TwilightNavy)
            .onGloballyPositioned { coords ->
                rootOffset = coords.positionInRoot()
            },
        containerColor = TwilightNavy,
        snackbarHost = { WearIqSnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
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
                    // ================= 1. TOP HEADER =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kasir (POS)",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                letterSpacing = (-0.4).sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Pilih pakaian dan proses transaksi penjualan",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }

                        GlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = "Riwayat Transaksi",
                            onClick = onNavigateToHistory
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // ================= 2. ANIMATED FROSTED SEARCH BAR =================
                    AnimatedSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = { viewModel.onIntent(PosIntent.Search(it)) },
                        placeholder = "Cari nama pakaian atau kode SKU...",
                        focusAccentColor = SkyAzure,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // ================= 3. CHIP FILTER KATEGORI =================
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            UixiqbalFilterChip(
                                label = "Semua",
                                selected = uiState.selectedCategoryId == null,
                                onClick = { viewModel.onIntent(PosIntent.SelectCategory(null)) },
                                accentColor = SunsetCoral
                            )
                        }

                        items(uiState.categories) { category ->
                            UixiqbalFilterChip(
                                label = category.name,
                                selected = uiState.selectedCategoryId == category.id,
                                onClick = { viewModel.onIntent(PosIntent.SelectCategory(category.id)) },
                                accentColor = SunsetCoral
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ================= 4. GRID PRODUK SIAP JUAL =================
                    Box(modifier = Modifier.fillMaxSize()) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 2.dp,
                                bottom = 200.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(uiState.products, key = { _, it -> it.id }) { index, product ->
                                val inCartQty = uiState.cart[product.id]?.quantity ?: 0

                                StaggeredAnimatedBox(index = index) {
                                    PosProductCard(
                                        product = product,
                                        cartQty = inCartQty,
                                        onAddToCart = { startOffset ->
                                            triggerFlyToCart(startOffset)
                                            viewModel.onIntent(PosIntent.AddToCart(product))
                                        },
                                        onIncrement = { viewModel.onIntent(PosIntent.IncrementCart(product.id)) },
                                        onDecrement = { viewModel.onIntent(PosIntent.DecrementCart(product.id)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ================= 5. STICKY FLOATING CHECKOUT BAR =================
            AnimatedVisibility(
                visible = uiState.totalItemsCount > 0,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(tween(220)),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 92.dp)
                    .padding(horizontal = 20.dp)
            ) {
                val displayItems = if (uiState.totalItemsCount > 0) uiState.totalItemsCount else lastValidItemCount
                val displayAmount = if (uiState.totalItemsCount > 0) uiState.totalAmount else lastValidTotalAmount
                val animatedTotal by animateFloatAsState(
                    targetValue = displayAmount.toFloat(),
                    animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                    label = "checkoutBarTotal"
                )
                val barShape = RoundedCornerShape(22.dp)

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            cartTargetCenter = Offset(
                                x = pos.x + 56f,
                                y = pos.y + coords.size.height / 2f
                            )
                        }
                        .shadow(
                            elevation = 18.dp,
                            shape = barShape,
                            ambientColor = Color.Black.copy(alpha = 0.55f),
                            spotColor = SunsetCoral.copy(alpha = 0.35f)
                        )
                        .bounceClick(pressScale = 0.97f) {
                            viewModel.onIntent(PosIntent.OpenCartSheet)
                        },
                    shape = barShape,
                    containerColor = TwilightSurface.copy(alpha = 0.98f),
                    borderTopColor = SunsetPeach.copy(alpha = 0.55f),
                    showBorder = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(SunsetCoral.copy(alpha = 0.22f))
                                    .border(1.dp, SunsetCoral.copy(alpha = 0.50f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingCart,
                                    contentDescription = null,
                                    tint = SunsetPeach,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            Column {
                                AnimatedContent(
                                    targetState = displayItems,
                                    transitionSpec = {
                                        (fadeIn(tween(150)) + scaleIn(initialScale = 0.92f))
                                            .togetherWith(fadeOut(tween(120)))
                                    },
                                    label = "checkoutItemCount"
                                ) { count ->
                                    Text(
                                        text = "$count Pakaian",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = formatRupiah(animatedTotal.toDouble()),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }

                        val payInteraction = remember { MutableInteractionSource() }
                        SunsetPillButton(
                            onClick = { viewModel.onIntent(PosIntent.OpenCartSheet) },
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier.bouncePress(payInteraction, pressScale = 0.94f)
                        ) {
                            Text(
                                text = "Bayar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // ================= 6. FLYING ORBS ("PRODUK TERBANG KE KERANJANG") =================
            flyingOrbs.forEach { orb ->
                val t = orb.progress.value
                val x = orb.start.x + (orb.end.x - orb.start.x) * t
                val arcLift = -140f * 4f * t * (1f - t)
                val y = orb.start.y + (orb.end.y - orb.start.y) * t + arcLift
                val scale = 1.1f - 0.5f * t
                val alpha = if (t < 0.85f) 1f else (1f - t) / 0.15f

                Box(
                    modifier = Modifier
                        .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(SunsetPeach, SunsetCoral))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }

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

private data class FlyingOrb(
    val id: Int,
    val start: Offset,
    val end: Offset,
    val progress: Animatable<Float, *> = Animatable(0f)
)

@Composable
private fun PosProductCard(
    product: ProductVariant,
    cartQty: Int,
    onAddToCart: (Offset) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val isOutOfStock = product.stock <= 0
    val isInCart = cartQty > 0
    var addButtonCenter by remember { mutableStateOf(Offset.Zero) }

    val stockColor = when {
        isOutOfStock -> CoralRose
        product.stock <= product.minStock -> AmberGold
        else -> SageMint
    }

    val stockLabel = if (isOutOfStock) "Habis" else "${product.stock} pcs"

    val cardContainerColor by animateColorAsState(
        targetValue = if (isInCart) Color(0x28FF6B4A) else FrostedGlassCard,
        animationSpec = tween(220),
        label = "posCardContainer"
    )
    val cardBorderTop by animateColorAsState(
        targetValue = if (isInCart) SunsetCoral.copy(alpha = 0.85f) else Color.Transparent,
        animationSpec = tween(220),
        label = "posCardBorderTop"
    )
    val cardBorderBottom by animateColorAsState(
        targetValue = if (isInCart) SunsetPeach.copy(alpha = 0.35f) else Color.Transparent,
        animationSpec = tween(220),
        label = "posCardBorderBottom"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isOutOfStock) 0.52f else 1.0f),
        shape = RoundedCornerShape(22.dp),
        containerColor = cardContainerColor,
        borderTopColor = cardBorderTop,
        borderBottomColor = cardBorderBottom,
        showBorder = isInCart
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
                    ProductVisualPlaceholder(
                        productName = product.name,
                        colorName = product.color
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TwilightNavy.copy(alpha = 0.85f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${product.size} • ${product.color}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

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
                        color = TwilightNavy
                    )
                }

                // Badge jumlah di keranjang dengan pop-scale animation
                androidx.compose.animation.AnimatedVisibility(
                    visible = isInCart,
                    enter = scaleIn(initialScale = 0.65f, animationSpec = tween(180)) + fadeIn(tween(180)),
                    exit = scaleOut(targetScale = 0.65f, animationSpec = tween(150)) + fadeOut(tween(150)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = CircleShape,
                                ambientColor = SunsetCoral,
                                spotColor = SunsetCoral
                            )
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = cartQty,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.78f, animationSpec = tween(150)) + fadeIn(tween(150)))
                                    .togetherWith(fadeOut(tween(100)))
                            },
                            label = "cartCornerBadge"
                        ) { qty ->
                            Text(
                                text = "${qty}x",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formatRupiah(product.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SunsetPeach
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = isInCart,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f, animationSpec = tween(200)))
                        .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(140)))
                },
                label = "posCardActionMorph"
            ) { inCart ->
                if (!inCart) {
                    val addBrush = if (isOutOfStock) {
                        Brush.horizontalGradient(
                            listOf(FrostedGlassFill.copy(alpha = 0.05f), FrostedGlassFill.copy(alpha = 0.05f))
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(SunsetCoral.copy(alpha = 0.22f), SunsetPeach.copy(alpha = 0.14f))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .onGloballyPositioned { coords ->
                                val p = coords.positionInRoot()
                                addButtonCenter = Offset(
                                    x = p.x + coords.size.width / 2f,
                                    y = p.y + coords.size.height / 2f
                                )
                            }
                            .bounceClick(
                                enabled = !isOutOfStock,
                                pressScale = 0.94f,
                                onClick = { onAddToCart(addButtonCenter) }
                            )
                            .clip(CircleShape)
                            .background(addBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = if (isOutOfStock) TextMuted else SunsetPeach,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isOutOfStock) "Stok Habis" else "Tambah",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOutOfStock) TextMuted else TextPrimary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach))),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .bounceClick(pressScale = 0.85f, onClick = onDecrement),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Kurang",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        AnimatedContent(
                            targetState = cartQty,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.8f, animationSpec = tween(150)) + fadeIn(tween(150)))
                                    .togetherWith(fadeOut(tween(100)))
                            },
                            label = "inlineStepperQty"
                        ) { qty ->
                            Text(
                                text = "$qty",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .bounceClick(pressScale = 0.85f, onClick = onIncrement),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
