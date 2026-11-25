package com.example.finalproject.ui.screens.receipt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import com.example.finalproject.utils.FileStorageHelper
import kotlinx.coroutines.launch
import java.io.File
import java.text.DecimalFormat

@Composable
fun ReceiptScreen(
    transaction: Transaction,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isArchiveDialogOpen by remember { mutableStateOf(false) }
    var selectedArchiveFile by remember { mutableStateOf<File?>(null) }
    var archiveFileContent by remember { mutableStateOf<String?>(null) }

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
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Text(
                            text = "Struk Pembelian Digital",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )

                        // Tombol Lihat Arsip Struk
                        IconButton(
                            onClick = { isArchiveDialogOpen = true },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = "Arsip Struk",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // ================= KARTU STRUK THERMAL MODERN (CREAM SOLID) =================
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(WarmCream) // Editorial Contrast Cream Solid (#F5EFE6)
                            .padding(22.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Header Toko
                            Text(
                                text = "WEARIQ BOUTIQUE",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkNavyBackground,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Fashion & Apparel Point of Sale",
                                fontSize = 11.sp,
                                color = DarkNavyBackground.copy(alpha = 0.65f)
                            )
                            Text(
                                text = "Jl. Busana Trendi No. 27, Indonesia",
                                fontSize = 10.sp,
                                color = DarkNavyBackground.copy(alpha = 0.50f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(14.dp))

                            // Metadata Transaksi
                            ReceiptRow("No. Invoice", transaction.invoiceNumber)
                            ReceiptRow("Tanggal", com.example.finalproject.utils.DateFormatter.formatIsoToIndonesian(transaction.createdAt))
                            ReceiptRow("Kasir", transaction.cashierName ?: "Kasir Toko")
                            ReceiptRow("Pelanggan", transaction.customerName ?: "Pelanggan Umum")

                            Spacer(modifier = Modifier.height(14.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(14.dp))

                            // Rincian Item Pakaian
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                transaction.items.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.productName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkNavyBackground
                                            )
                                            Text(
                                                text = "${item.quantity} x ${formatRupiah(item.unitPrice)}",
                                                fontSize = 11.sp,
                                                color = DarkNavyBackground.copy(alpha = 0.60f)
                                            )
                                        }
                                        Text(
                                            text = formatRupiah(item.subtotal),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkNavyBackground
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(14.dp))

                            // Rincian Total & Pembayaran
                            ReceiptRow("Total Belanja", formatRupiah(transaction.totalAmount), isBold = true)
                            ReceiptRow("Metode Bayar", transaction.paymentMethod)
                            ReceiptRow("Uang Diterima", formatRupiah(transaction.amountPaid))
                            ReceiptRow("Kembalian", formatRupiah(transaction.change), isBold = true, isHighlight = true)

                            if (!transaction.note.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                ReceiptRow("Catatan", transaction.note)
                            }

                            Spacer(modifier = Modifier.height(18.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(14.dp))

                            // Footer Struk
                            Text(
                                text = "Terima kasih atas kunjungan Anda!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkNavyBackground
                            )
                            Text(
                                text = "Barang yang sudah dibeli tidak dapat ditukar tanpa struk asli.",
                                fontSize = 10.sp,
                                color = DarkNavyBackground.copy(alpha = 0.50f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ================= AKSI PENYIMPANAN BERKAS LOKAL =================
                    Text(
                        text = "Simpan Struk ke Penyimpanan Perangkat",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WarmCream
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tombol Simpan PDF
                        Button(
                            onClick = {
                                val lines = buildPdfReceiptLines(transaction)
                                val file = FileStorageHelper.saveSimplePdfReceipt(
                                    context = context,
                                    fileName = transaction.invoiceNumber,
                                    lines = lines
                                )
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Struk PDF berhasil disimpan di: ${file.name}")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmCream.copy(alpha = 0.12f),
                                contentColor = WarmCream
                            )
                        ) {
                            Icon(imageVector = Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Tombol Simpan TXT
                        Button(
                            onClick = {
                                val content = buildTextReceiptContent(transaction)
                                val file = FileStorageHelper.saveTxtReceipt(
                                    context = context,
                                    fileName = transaction.invoiceNumber,
                                    textContent = content
                                )
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Struk TXT berhasil disimpan di: ${file.name}")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmCream.copy(alpha = 0.12f),
                                contentColor = WarmCream
                            )
                        ) {
                            Icon(imageVector = Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan TXT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tombol Selesai (Kembali ke Kasir)
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonRed,
                            contentColor = WarmCream
                        )
                    ) {
                        Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Selesai & Transaksi Baru", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }

    // Dialog Arsip Struk Tersimpan di filesDir
    if (isArchiveDialogOpen) {
        val savedFiles = remember { FileStorageHelper.listSavedReceipts(context) }

        AlertDialog(
            onDismissRequest = { isArchiveDialogOpen = false },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Rounded.Folder, contentDescription = null, tint = WarmCream, modifier = Modifier.size(20.dp))
                    Text("Arsip Struk Lokal", fontWeight = FontWeight.Bold, color = WarmCream, fontSize = 17.sp)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Berkas struk yang tersimpan di internal storage (${savedFiles.size} berkas):",
                        fontSize = 12.sp,
                        color = WarmCream.copy(alpha = 0.70f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (savedFiles.isEmpty()) {
                        Text(
                            text = "Belum ada struk yang disimpan ke perangkat.",
                            fontSize = 12.sp,
                            color = WarmCream.copy(alpha = 0.40f)
                        )
                    } else {
                        savedFiles.forEach { file ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(WarmCream.copy(alpha = 0.08f))
                                    .clickable {
                                        selectedArchiveFile = file
                                        archiveFileContent = FileStorageHelper.readTxtReceipt(file)
                                    }
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(file.name, fontWeight = FontWeight.Bold, color = WarmCream, fontSize = 12.sp)
                                        Text("${file.length()} bytes", color = WarmCream.copy(alpha = 0.5f), fontSize = 10.sp)
                                    }
                                    Text("Buka", color = CrimsonRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isArchiveDialogOpen = false }) {
                    Text("Tutup", color = WarmCream)
                }
            }
        )
    }

    // Dialog Pratinjau Isi Struk Teks dari Berkas Lokal
    if (selectedArchiveFile != null && archiveFileContent != null) {
        AlertDialog(
            onDismissRequest = {
                selectedArchiveFile = null
                archiveFileContent = null
            },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = selectedArchiveFile?.name.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    color = WarmCream,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(WarmCream.copy(alpha = 0.06f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = archiveFileContent.orEmpty(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = WarmCream,
                            lineHeight = 16.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    selectedArchiveFile = null
                    archiveFileContent = null
                }) {
                    Text("Tutup", color = WarmCream)
                }
            }
        )
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = DarkNavyBackground.copy(alpha = 0.75f)
        )
        Text(
            text = value,
            fontSize = if (isBold) 14.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = if (isHighlight) SuccessEmerald else DarkNavyBackground
        )
    }
}

@Composable
private fun DashedDivider() {
    Text(
        text = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
        color = DarkNavyBackground.copy(alpha = 0.25f),
        fontSize = 12.sp,
        maxLines = 1,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

private fun buildPdfReceiptLines(tx: Transaction): List<String> {
    val list = mutableListOf<String>()
    list.add("================================")
    list.add("        WEARIQ BOUTIQUE         ")
    list.add(" Fashion & Apparel Point of Sale")
    list.add("================================")
    list.add("Invoice : ${tx.invoiceNumber}")
    list.add("Kasir   : ${tx.cashierName ?: "Kasir Toko"}")
    list.add("Customer: ${tx.customerName ?: "Umum"}")
    list.add("Waktu   : ${com.example.finalproject.utils.DateFormatter.formatIsoToIndonesian(tx.createdAt)}")
    list.add("--------------------------------")
    tx.items.forEach { item ->
        list.add("${item.productName}")
        list.add("  ${item.quantity} x ${formatRupiah(item.unitPrice)} = ${formatRupiah(item.subtotal)}")
    }
    list.add("--------------------------------")
    list.add("TOTAL     : ${formatRupiah(tx.totalAmount)}")
    list.add("METODE    : ${tx.paymentMethod}")
    list.add("BAYAR     : ${formatRupiah(tx.amountPaid)}")
    list.add("KEMBALIAN : ${formatRupiah(tx.change)}")
    if (!tx.note.isNullOrBlank()) {
        list.add("Catatan   : ${tx.note}")
    }
    list.add("================================")
    list.add(" Terima kasih telah berbelanja! ")
    list.add("================================")
    return list
}

private fun buildTextReceiptContent(tx: Transaction): String {
    return buildString {
        appendLine("================================")
        appendLine("        WEARIQ BOUTIQUE         ")
        appendLine(" Fashion & Apparel Point of Sale")
        appendLine("================================")
        appendLine("Invoice : ${tx.invoiceNumber}")
        appendLine("Kasir   : ${tx.cashierName ?: "Kasir Toko"}")
        appendLine("Customer: ${tx.customerName ?: "Umum"}")
        appendLine("Waktu   : ${com.example.finalproject.utils.DateFormatter.formatIsoToIndonesian(tx.createdAt)}")
        appendLine("--------------------------------")
        tx.items.forEach { item ->
            appendLine("${item.productName}")
            appendLine("  ${item.quantity} x ${formatRupiah(item.unitPrice)} = ${formatRupiah(item.subtotal)}")
        }
        appendLine("--------------------------------")
        appendLine("TOTAL     : ${formatRupiah(tx.totalAmount)}")
        appendLine("METODE    : ${tx.paymentMethod}")
        appendLine("BAYAR     : ${formatRupiah(tx.amountPaid)}")
        appendLine("KEMBALIAN : ${formatRupiah(tx.change)}")
        if (!tx.note.isNullOrBlank()) {
            appendLine("Catatan   : ${tx.note}")
        }
        appendLine("================================")
        appendLine(" Terima kasih telah berbelanja! ")
        appendLine("================================")
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
