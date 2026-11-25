package com.example.finalproject.ui.screens.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.DarkNavySurface
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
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
            .background(DarkNavyBackground),
        containerColor = DarkNavyBackground,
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
                    // ================= TOP BAR =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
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
                                    text = "Riwayat Transaksi",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmCream
                                )
                                Text(
                                    text = "Daftar struk & catatan penjualan toko",
                                    fontSize = 12.sp,
                                    color = WarmCream.copy(alpha = 0.65f)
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
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CrimsonRed.copy(alpha = 0.16f))
                                        .border(1.dp, CrimsonRed.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                                        .clickable(onClick = onNavigateToSalesReport)
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FileDownload,
                                            contentDescription = "Ekspor CSV",
                                            tint = CrimsonRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "CSV",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CrimsonRed
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { viewModel.onIntent(TransactionHistoryIntent.Refresh) },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WarmCream.copy(alpha = 0.08f))
                                    .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    tint = WarmCream,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // ================= RINGKASAN METRIK OMZET BENTO CARD =================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        DarkNavyContainerHigh.copy(alpha = 0.85f),
                                        DarkNavySurface.copy(alpha = 0.70f)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        WarmCream.copy(alpha = 0.22f),
                                        Color.Transparent
                                    )
                                ),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        tint = SuccessEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Total Penjualan",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = WarmCream.copy(alpha = 0.70f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = formatRupiah(uiState.totalRevenue),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = WarmCream
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "${uiState.filteredTransactions.size} Transaksi Selesai • ${uiState.totalItemsCount} Pcs Busana",
                                    fontSize = 11.sp,
                                    color = WarmCream.copy(alpha = 0.60f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(WarmCream.copy(alpha = 0.08f))
                                    .border(1.dp, WarmCream.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = WarmCream,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ================= GLASS SEARCH BAR =================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.onIntent(TransactionHistoryIntent.Search(it)) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Cari nomor invoice atau pelanggan...",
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
                                    IconButton(onClick = { viewModel.onIntent(TransactionHistoryIntent.Search("")) }) {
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

                    Spacer(modifier = Modifier.height(10.dp))

                    // ================= FILTER METODE BAYAR TABS =================
                    val paymentMethods = listOf("SEMUA", "TUNAI", "QRIS", "DEBIT")
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(paymentMethods) { method ->
                            val isSelected = uiState.selectedPaymentMethod.equals(method, ignoreCase = true)
                            val label = when (method) {
                                "SEMUA" -> "Semua Metode"
                                else -> method
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) CrimsonRed
                                        else WarmCream.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) CrimsonRed
                                        else WarmCream.copy(alpha = 0.15f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.onIntent(TransactionHistoryIntent.SelectPaymentFilter(method))
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) WarmCream else WarmCream.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // ================= DAFTAR TRANSAKSI (LAZY COLUMN) =================
                    when {
                        uiState.isLoading && uiState.transactions.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CrimsonRed)
                            }
                        }

                        uiState.filteredTransactions.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = WarmCream.copy(alpha = 0.40f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Belum Ada Transaksi",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = WarmCream
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (uiState.searchQuery.isNotBlank() || uiState.selectedPaymentMethod != "SEMUA")
                                            "Tidak ada transaksi yang cocok dengan filter."
                                        else
                                            "Transaksi yang diproses di kasir akan muncul di sini.",
                                        fontSize = 12.sp,
                                        color = WarmCream.copy(alpha = 0.60f)
                                    )
                                }
                            }
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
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
            }
        }
    }

    // ================= DIALOG EDIT TRANSAKSI (CATATAN & PELANGGAN) =================
    if (uiState.isEditDialogOpen && uiState.editingTransaction != null) {
        var editCustomer by remember { mutableStateOf(uiState.editingTransaction?.customerName.orEmpty()) }
        var editNote by remember { mutableStateOf(uiState.editingTransaction?.note.orEmpty()) }

        AlertDialog(
            onDismissRequest = { viewModel.onIntent(TransactionHistoryIntent.CloseEdit) },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Edit Data Transaksi",
                    fontWeight = FontWeight.Bold,
                    color = WarmCream,
                    fontSize = 16.sp
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = editCustomer,
                        onValueChange = { editCustomer = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Pelanggan", color = WarmCream.copy(alpha = 0.70f)) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WarmCream,
                            unfocusedTextColor = WarmCream,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = WarmCream.copy(alpha = 0.20f),
                            cursorColor = CrimsonRed
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editNote,
                        onValueChange = { editNote = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Catatan Transaksi", color = WarmCream.copy(alpha = 0.70f)) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WarmCream,
                            unfocusedTextColor = WarmCream,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = WarmCream.copy(alpha = 0.20f),
                            cursorColor = CrimsonRed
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
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Perbarui")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(TransactionHistoryIntent.CloseEdit) }) {
                    Text("Batal", color = WarmCream.copy(alpha = 0.70f))
                }
            }
        )
    }

    // ================= DIALOG KONFIRMASI BATALKAN TRANSAKSI (KHUSUS OWNER) =================
    if (transactionToDelete != null) {
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Rounded.WarningAmber, contentDescription = null, tint = ErrorBrightRed, modifier = Modifier.size(20.dp))
                    Text("Batalkan Transaksi?", fontWeight = FontWeight.Bold, color = WarmCream, fontSize = 16.sp)
                }
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin membatalkan transaksi ${transactionToDelete?.invoiceNumber}? Seluruh ${transactionToDelete?.items?.sumOf { it.quantity } ?: 0} pcs pakaian akan otomatis dikembalikan ke stok katalog.",
                    color = WarmCream.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        transactionToDelete?.let { viewModel.onIntent(TransactionHistoryIntent.DeleteTransaction(it.id)) }
                        transactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorBrightRed, contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Batalkan & Kembalikan Stok")
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text("Tutup", color = WarmCream.copy(alpha = 0.70f))
                }
            }
        )
    }
}

/**
 * Kartu Riwayat Transaksi Glassmorphism Elegan
 */
@Composable
private fun TransactionHistoryCard(
    transaction: Transaction,
    isOwner: Boolean,
    onCardClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var isMenuOpen by remember { mutableStateOf(false) }

    // Warna & Border Badge Metode Pembayaran Semantik
    val (badgeBg, badgeBorder, badgeTextColor) = when (transaction.paymentMethod.uppercase()) {
        "TUNAI" -> Triple(
            SuccessEmerald.copy(alpha = 0.15f),
            SuccessEmerald.copy(alpha = 0.35f),
            SuccessEmerald
        )
        "QRIS" -> Triple(
            Color(0xFF38BDF8).copy(alpha = 0.15f),
            Color(0xFF38BDF8).copy(alpha = 0.35f),
            Color(0xFF38BDF8)
        )
        "DEBIT" -> Triple(
            Color(0xFFFBBF24).copy(alpha = 0.15f),
            Color(0xFFFBBF24).copy(alpha = 0.35f),
            Color(0xFFFBBF24)
        )
        else -> Triple(
            WarmCream.copy(alpha = 0.10f),
            WarmCream.copy(alpha = 0.20f),
            WarmCream
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCream.copy(alpha = 0.06f))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        WarmCream.copy(alpha = 0.20f),
                        Color.Transparent
                    )
                ),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onCardClick)
            .padding(16.dp)
    ) {
        Column {
            // ================= HEADER KARTU: INVOICE, TANGGAL & STATUS METODE =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(WarmCream.copy(alpha = 0.10f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = transaction.invoiceNumber,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = DateFormatter.formatIsoToIndonesian(transaction.createdAt),
                        fontSize = 11.sp,
                        color = WarmCream.copy(alpha = 0.55f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Badge Metode Bayar
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg)
                            .border(1.dp, badgeBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = transaction.paymentMethod.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeTextColor
                        )
                    }

                    // Menu Opsi Lainnya (MoreVert)
                    Box {
                        IconButton(
                            onClick = { isMenuOpen = true },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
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
                                text = { Text("Lihat Struk Digital", color = WarmCream, fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = WarmCream,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                onClick = {
                                    isMenuOpen = false
                                    onCardClick()
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Edit Catatan / Pelanggan", color = WarmCream, fontSize = 13.sp) },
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

                            if (isOwner) {
                                DropdownMenuItem(
                                    text = { Text("Batalkan Transaksi", color = ErrorBrightRed, fontSize = 13.sp) },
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

            Spacer(modifier = Modifier.height(10.dp))

            // ================= INFO PELANGGAN & KASIR =================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = WarmCream.copy(alpha = 0.65f),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = transaction.customerName ?: "Pelanggan Umum",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = WarmCream.copy(alpha = 0.85f)
                )

                if (!transaction.cashierName.isNullOrBlank()) {
                    Text(
                        text = "•",
                        fontSize = 12.sp,
                        color = WarmCream.copy(alpha = 0.40f)
                    )
                    Text(
                        text = "Kasir: ${transaction.cashierName}",
                        fontSize = 11.sp,
                        color = WarmCream.copy(alpha = 0.60f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ================= RINCIAN ITEM BUSANA (CONTAINER KACA) =================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkNavyContainerHigh.copy(alpha = 0.45f))
                    .border(1.dp, WarmCream.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (transaction.items.isNotEmpty()) {
                        transaction.items.take(2).forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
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
                                        tint = WarmCream.copy(alpha = 0.50f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${item.quantity}x ${item.productName}",
                                        fontSize = 12.sp,
                                        color = WarmCream.copy(alpha = 0.90f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = formatRupiah(item.subtotal),
                                    fontSize = 11.sp,
                                    color = WarmCream.copy(alpha = 0.65f)
                                )
                            }
                        }

                        if (transaction.items.size > 2) {
                            Text(
                                text = "+ ${transaction.items.size - 2} varian pakaian lainnya...",
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic,
                                color = WarmCream.copy(alpha = 0.55f),
                                modifier = Modifier.padding(start = 19.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "Rincian varian pakaian tercatat",
                            fontSize = 11.sp,
                            color = WarmCream.copy(alpha = 0.55f)
                        )
                    }
                }
            }

            // Catatan transaksi jika ada
            if (!transaction.note.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.StickyNote2,
                        contentDescription = null,
                        tint = WarmCream.copy(alpha = 0.50f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "\"${transaction.note}\"",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = WarmCream.copy(alpha = 0.70f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = WarmCream.copy(alpha = 0.10f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ================= FOOTER KARTU: TOTAL BELANJA & TOMBOL STRUK =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Penjualan",
                        fontSize = 10.sp,
                        color = WarmCream.copy(alpha = 0.55f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatRupiah(transaction.totalAmount),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmCream
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(WarmCream.copy(alpha = 0.10f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${transaction.items.sumOf { it.quantity }} Pcs",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmCream.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Tombol "Lihat Struk" Lega & Jelas
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrimsonRed.copy(alpha = 0.18f))
                        .border(1.dp, CrimsonRed.copy(alpha = 0.40f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onCardClick)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Lihat Struk",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonRed
                        )
                    }
                }
            }
        }
    }
}
