package com.example.finalproject.ui.screens.transaction

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.AnimatedSearchBar
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.UixiqbalFilterChip
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.components.bounceClick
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
import com.example.finalproject.utils.CurrencyFormatter.formatRupiah
import com.example.finalproject.utils.DateFormatter

@Composable
fun TransactionHistoryScreen(
    onBack: () -> Unit,
    onSelectTransaction: (Transaction) -> Unit,
    onNavigateToSalesReport: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: TransactionHistoryViewModel = viewModel(
        factory = TransactionHistoryViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOwner = uiState.userRole.equals("OWNER", ignoreCase = true)
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val showTopScrim by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 20
        }
    }
    val topScrimAlpha by animateFloatAsState(
        targetValue = if (showTopScrim) 1f else 0f,
        animationSpec = tween(220),
        label = "transactionTopScrimAlpha"
    )

    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is TransactionHistoryUiEvent.ShowSnackbar -> {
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
                        // ================= TOP BAR =================
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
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

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Riwayat Transaksi",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Daftar struk & catatan penjualan toko",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isOwner) {
                                    Box(
                                        modifier = Modifier
                                            .height(44.dp)
                                            .bounceClick(pressScale = 0.94f, onClick = onNavigateToSalesReport)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(SkyAzure.copy(alpha = 0.16f))
                                            .border(1.dp, SkyAzure.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.FileDownload,
                                                contentDescription = "Ekspor CSV",
                                                tint = SkyAzure,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "CSV",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SkyAzure
                                            )
                                        }
                                    }
                                }

                                GlassIconButton(
                                    icon = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    onClick = { viewModel.onIntent(TransactionHistoryIntent.Refresh) }
                                )
                            }
                        }

                        // ================= RINGKASAN METRIK OMZET BENTO CARD =================
                        val animatedRevenue by animateFloatAsState(
                            targetValue = uiState.totalRevenue.toFloat(),
                            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                            label = "historyRevenueCountUp"
                        )

                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                            contentDescription = null,
                                            tint = SageMint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Total Penjualan",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextSecondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = formatRupiah(animatedRevenue.toDouble()),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "${uiState.filteredTransactions.size} Transaksi Selesai • ${uiState.totalItemsCount} Pcs Busana",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(SageMint.copy(alpha = 0.16f))
                                        .border(1.dp, SageMint.copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = SageMint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // ================= ANIMATED GLASS SEARCH BAR =================
                        AnimatedSearchBar(
                            query = uiState.searchQuery,
                            onQueryChange = { viewModel.onIntent(TransactionHistoryIntent.Search(it)) },
                            placeholder = "Cari nomor invoice atau pelanggan...",
                            focusAccentColor = SkyAzure,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // ================= FILTER METODE BAYAR TABS =================
                        val paymentMethods = listOf("SEMUA", "TUNAI", "QRIS", "DEBIT")
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(paymentMethods) { method ->
                                val isSelected = uiState.selectedPaymentMethod.equals(method, ignoreCase = true)
                                val label = when (method) {
                                    "SEMUA" -> "Semua Metode"
                                    else -> method
                                }
                                UixiqbalFilterChip(
                                    label = label,
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.onIntent(TransactionHistoryIntent.SelectPaymentFilter(method))
                                    },
                                    accentColor = SunsetCoral
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // ================= DAFTAR TRANSAKSI (LAZY COLUMN) =================
                        when {
                            uiState.isLoading && uiState.transactions.isEmpty() -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = SunsetCoral)
                                }
                            }

                            uiState.filteredTransactions.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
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
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                                contentDescription = null,
                                                tint = TextMuted,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Text(
                                                text = "Belum Ada Transaksi",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = TextPrimary
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (uiState.searchQuery.isNotBlank() || uiState.selectedPaymentMethod != "SEMUA")
                                                    "Tidak ada transaksi yang cocok dengan filter."
                                                else
                                                    "Transaksi yang diproses di kasir akan muncul di sini.",
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 32.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(uiState.filteredTransactions, key = { it.id }) { tx ->
                                        TransactionHistoryCard(
                                            transaction = tx,
                                            isOwner = isOwner,
                                            onCardClick = { onSelectTransaction(tx) },
                                            onEdit = { viewModel.onIntent(TransactionHistoryIntent.OpenEdit(tx)) },
                                            onDelete = { transactionToDelete = tx }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Top Status Bar Scrim on scroll
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .alpha(topScrimAlpha)
                    ) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TwilightNavy.copy(alpha = 0.92f))
                                .statusBarsPadding()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            TwilightNavy.copy(alpha = 0.92f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }
    }

    // ================= DIALOG EDIT TRANSAKSI (CATATAN & PELANGGAN) =================
    if (uiState.isEditDialogOpen && uiState.editingTransaction != null) {
        var editCustomer by remember { mutableStateOf(uiState.editingTransaction?.customerName.orEmpty()) }
        var editNote by remember { mutableStateOf(uiState.editingTransaction?.note.orEmpty()) }

        AlertDialog(
            onDismissRequest = { viewModel.onIntent(TransactionHistoryIntent.CloseEdit) },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Edit Data Transaksi",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editCustomer,
                        onValueChange = { editCustomer = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Pelanggan", color = TextSecondary) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = SkyAzure,
                            unfocusedBorderColor = FrostedBorderBottom,
                            focusedContainerColor = FrostedGlassFill,
                            unfocusedContainerColor = FrostedGlassFill,
                            cursorColor = SunsetCoral
                        )
                    )

                    OutlinedTextField(
                        value = editNote,
                        onValueChange = { editNote = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Catatan Transaksi", color = TextSecondary) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = SkyAzure,
                            unfocusedBorderColor = FrostedBorderBottom,
                            focusedContainerColor = FrostedGlassFill,
                            unfocusedContainerColor = FrostedGlassFill,
                            cursorColor = SunsetCoral
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onIntent(
                            TransactionHistoryIntent.SubmitEdit(
                                id = uiState.editingTransaction!!.id,
                                customerName = editCustomer.trim().ifBlank { "Umum" },
                                note = editNote.trim().ifBlank { null }
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SunsetCoral, contentColor = TextPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Perbarui", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(TransactionHistoryIntent.CloseEdit) }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    // ================= DIALOG KONFIRMASI BATALKAN TRANSAKSI (KHUSUS OWNER) =================
    if (transactionToDelete != null) {
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Rounded.WarningAmber, contentDescription = null, tint = CoralRose, modifier = Modifier.size(20.dp))
                    Text("Batalkan Transaksi?", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                }
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin membatalkan transaksi ${transactionToDelete?.invoiceNumber}? Seluruh ${transactionToDelete?.items?.sumOf { it.quantity } ?: 0} pcs pakaian akan otomatis dikembalikan ke stok katalog.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        transactionToDelete?.let { viewModel.onIntent(TransactionHistoryIntent.DeleteTransaction(it.id)) }
                        transactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRose, contentColor = TextPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Batalkan & Kembalikan Stok", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text("Tutup", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TransactionHistoryCard(
    transaction: Transaction,
    isOwner: Boolean,
    onCardClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    val (badgeBg, badgeBorder, badgeTextColor) = when (transaction.paymentMethod.uppercase()) {
        "TUNAI" -> Triple(
            SageMint.copy(alpha = 0.16f),
            SageMint.copy(alpha = 0.38f),
            SageMint
        )
        "QRIS" -> Triple(
            SkyAzure.copy(alpha = 0.16f),
            SkyAzure.copy(alpha = 0.38f),
            SkyAzure
        )
        "DEBIT" -> Triple(
            AmberGold.copy(alpha = 0.16f),
            AmberGold.copy(alpha = 0.38f),
            AmberGold
        )
        else -> Triple(
            FrostedGlassFill,
            FrostedBorderBottom,
            TextPrimary
        )
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressScale = 0.98f, onClick = onCardClick),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // ================= HEADER KARTU =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.invoiceNumber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = DateFormatter.formatIsoToIndonesian(transaction.createdAt),
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeBg)
                            .border(1.dp, badgeBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = transaction.paymentMethod.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        )
                    }

                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .bounceClick(pressScale = 0.90f) { isMenuOpen = true }
                                .clip(RoundedCornerShape(10.dp))
                                .background(FrostedGlassFill)
                                .border(1.dp, FrostedBorderBottom, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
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
                                text = { Text("Lihat Struk Digital", color = TextPrimary, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    isMenuOpen = false
                                    onCardClick()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Edit Catatan / Pelanggan", color = TextPrimary, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    isMenuOpen = false
                                    onEdit()
                                }
                            )

                            if (isOwner) {
                                DropdownMenuItem(
                                    text = { Text("Batalkan Transaksi", color = CoralRose, fontSize = 13.sp) },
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

            Spacer(modifier = Modifier.height(12.dp))

            // ================= INFO PELANGGAN & KASIR =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = transaction.customerName ?: "Pelanggan Umum",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (!transaction.cashierName.isNullOrBlank()) {
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "Kasir: ${transaction.cashierName}",
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ================= RINCIAN ITEM BUSANA =================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FrostedGlassFill.copy(alpha = 0.45f))
                    .border(1.dp, FrostedBorderBottom, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (transaction.items.isNotEmpty()) {
                        transaction.items.take(2).forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Checkroom,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${item.quantity}x ${item.productName}",
                                        fontSize = 12.sp,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = formatRupiah(item.subtotal),
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        if (transaction.items.size > 2) {
                            Text(
                                text = "+ ${transaction.items.size - 2} varian pakaian lainnya...",
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic,
                                color = TextMuted,
                                modifier = Modifier.padding(start = 19.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "Rincian varian pakaian tercatat",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            if (!transaction.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.StickyNote2,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "\"${transaction.note}\"",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                color = FrostedBorderBottom,
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // ================= FOOTER KARTU =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Penjualan",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatRupiah(transaction.totalAmount),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(FrostedGlassFill)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${transaction.items.sumOf { it.quantity }} Pcs",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .bounceClick(pressScale = 0.94f, onClick = onCardClick)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Lihat Struk",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
