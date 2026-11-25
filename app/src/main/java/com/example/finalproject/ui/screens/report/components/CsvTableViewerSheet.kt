package com.example.finalproject.ui.screens.report.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.ParsedCsvReport
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerLow
import com.example.finalproject.ui.theme.DarkNavySurface
import com.example.finalproject.ui.theme.SoftCream
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import com.example.finalproject.ui.theme.WarningAmber
import com.example.finalproject.utils.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvTableViewerSheet(
    report: ParsedCsvReport,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val horizontalScrollState = rememberScrollState()

    val columnWidths = remember(report.headers) {
        report.headers.map { header -> columnWidthForHeader(header) }
    }

    val totalRevenueFromCsv = remember(report) {
        val totalHargaIndex = report.headers.indexOfFirst {
            it.equals("Total Harga", ignoreCase = true)
        }.let { if (it >= 0) it else 5 }

        report.rows.sumOf { row ->
            val raw = row.getOrNull(totalHargaIndex).orEmpty()
            parseNumericCell(raw) ?: 0.0
        }
    }

    val totalItemsFromCsv = remember(report) {
        val totalItemIndex = report.headers.indexOfFirst {
            it.equals("Total Item", ignoreCase = true)
        }.let { if (it >= 0) it else 4 }

        report.rows.sumOf { row ->
            row.getOrNull(totalItemIndex)?.trim()?.toIntOrNull() ?: 0
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkNavySurface,
        contentColor = WarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            // ================= HEADER SHEET =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CrimsonRed.copy(alpha = 0.16f))
                            .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TableChart,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = report.fileName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Pratinjau Tabel Laporan CSV Lokal",
                            fontSize = 11.sp,
                            color = SoftCream.copy(alpha = 0.75f)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmCream.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup Tabel",
                        tint = WarmCream,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= RINGKASAN DATA CSV LOKAL =================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Baris Transaksi",
                            fontSize = 11.sp,
                            color = SoftCream.copy(alpha = 0.75f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${report.totalRows} Transaksi • $totalItemsFromCsv Pcs",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Omzet (CSV)",
                            fontSize = 11.sp,
                            color = SoftCream.copy(alpha = 0.75f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyFormatter.formatRupiah(totalRevenueFromCsv),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessEmerald
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= TABEL CSV (HORIZONTAL + VERTICAL SCROLL) =================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkNavyContainerLow)
                    .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
            ) {
                if (report.rows.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum Ada Data Transaksi",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Berkas CSV ini hanya berisi header kolom tanpa baris transaksi.",
                            fontSize = 12.sp,
                            color = SoftCream.copy(alpha = 0.70f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        // Header Tabel Editorial Kontras Cream Solid
                        Row(
                            modifier = Modifier
                                .background(WarmCream)
                                .padding(vertical = 10.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            report.headers.forEachIndexed { colIndex, headerText ->
                                val width = columnWidths.getOrElse(colIndex) { 130.dp }
                                Text(
                                    text = headerText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkNavyBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .width(width)
                                        .padding(horizontal = 6.dp)
                                )
                            }
                        }

                        // Baris Transaksi (LazyColumn Vertical Scroll)
                        LazyColumn(
                            modifier = Modifier.heightIn(min = 120.dp, max = 420.dp)
                        ) {
                            itemsIndexed(report.rows) { rowIndex, row ->
                                val rowBg = if (rowIndex % 2 == 0) {
                                    Color.Transparent
                                } else {
                                    WarmCream.copy(alpha = 0.03f)
                                }

                                Column {
                                    Row(
                                        modifier = Modifier
                                            .background(rowBg)
                                            .padding(vertical = 10.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        report.headers.forEachIndexed { colIndex, header ->
                                            val width = columnWidths.getOrElse(colIndex) { 130.dp }
                                            val rawCell = row.getOrNull(colIndex).orEmpty().ifBlank { "-" }
                                            val formattedCell = formatCellForDisplay(header, rawCell)
                                            val cellColor = resolveCellColor(header, rawCell)
                                            val cellWeight = if (isBoldColumn(header)) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }

                                            Text(
                                                text = formattedCell,
                                                fontSize = 12.sp,
                                                fontWeight = cellWeight,
                                                color = cellColor,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .width(width)
                                                    .padding(horizontal = 6.dp)
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        color = WarmCream.copy(alpha = 0.08f),
                                        thickness = 1.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Geser tabel ke kanan/kiri untuk melihat seluruh ${report.headers.size} kolom laporan.",
                fontSize = 11.sp,
                color = SoftCream.copy(alpha = 0.65f)
            )
        }
    }
}

private fun columnWidthForHeader(header: String): Dp {
    return when {
        header.contains("Invoice", ignoreCase = true) -> 165.dp
        header.contains("Tanggal", ignoreCase = true) -> 185.dp
        header.contains("Pelanggan", ignoreCase = true) -> 140.dp
        header.contains("Kasir", ignoreCase = true) -> 130.dp
        header.contains("Total Item", ignoreCase = true) -> 88.dp
        header.contains("Total Harga", ignoreCase = true) -> 135.dp
        header.contains("Metode", ignoreCase = true) -> 112.dp
        header.contains("Uang Bayar", ignoreCase = true) -> 135.dp
        header.contains("Kembalian", ignoreCase = true) -> 125.dp
        header.contains("Catatan", ignoreCase = true) -> 195.dp
        else -> 135.dp
    }
}

private fun isCurrencyHeader(header: String): Boolean {
    return header.contains("Harga", ignoreCase = true) ||
        header.contains("Bayar", ignoreCase = true) && !header.contains("Metode", ignoreCase = true) ||
        header.contains("Kembalian", ignoreCase = true)
}

private fun isBoldColumn(header: String): Boolean {
    return header.contains("Invoice", ignoreCase = true) ||
        header.contains("Total Harga", ignoreCase = true) ||
        header.contains("Metode", ignoreCase = true)
}

private fun formatCellForDisplay(header: String, rawValue: String): String {
    if (rawValue == "-") return "-"
    if (isCurrencyHeader(header)) {
        val numeric = parseNumericCell(rawValue)
        if (numeric != null) {
            return CurrencyFormatter.formatRupiah(numeric)
        }
    }
    return rawValue
}

private fun resolveCellColor(header: String, rawValue: String): Color {
    if (header.contains("Total Harga", ignoreCase = true)) {
        return WarmCream
    }
    if (header.contains("Metode", ignoreCase = true)) {
        return when (rawValue.uppercase()) {
            "TUNAI" -> SuccessEmerald
            "QRIS" -> Color(0xFF38BDF8)
            "DEBIT" -> WarningAmber
            else -> WarmCream
        }
    }
    return WarmCream.copy(alpha = 0.88f)
}

private fun parseNumericCell(raw: String): Double? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed == "-") return null
    trimmed.toDoubleOrNull()?.let { return it }

    // Fallback jika nilai sudah terformat seperti "Rp 120.000"
    val stripped = trimmed
        .replace("Rp", "", ignoreCase = true)
        .replace(".", "")
        .replace(",", "")
        .trim()
    return stripped.toDoubleOrNull()
}
