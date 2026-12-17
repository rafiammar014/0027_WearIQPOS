package com.example.finalproject.ui.screens.report.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.DeepCobalt
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassCard
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface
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
        containerColor = TwilightSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        contentWindowInsets = { WindowInsets(0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(FrostedBorderTop)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // ================= HEADER SHEET =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SkyAzure.copy(alpha = 0.16f))
                            .border(1.dp, SkyAzure.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TableChart,
                            contentDescription = null,
                            tint = SkyAzure,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = report.fileName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Pratinjau Tabel Laporan CSV Lokal",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Tutup Tabel",
                    onClick = onDismiss,
                    size = 38.dp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ================= RINGKASAN DATA CSV LOKAL =================
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Baris Transaksi",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${report.totalRows} Transaksi • $totalItemsFromCsv Pcs",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Total Omzet (CSV)",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = CurrencyFormatter.formatRupiah(totalRevenueFromCsv),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SageMint
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ================= TABEL CSV (HORIZONTAL + VERTICAL SCROLL) =================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(TwilightNavy)
                    .border(1.dp, FrostedBorderBottom, RoundedCornerShape(22.dp))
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
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Berkas CSV ini hanya berisi header kolom tanpa baris transaksi.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        // Header Tabel Tema Gelap Uixiqbal
                        Row(
                            modifier = Modifier
                                .background(DeepCobalt.copy(alpha = 0.85f))
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            report.headers.forEachIndexed { colIndex, headerText ->
                                val width = columnWidths.getOrElse(colIndex) { 135.dp }
                                Text(
                                    text = headerText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .width(width)
                                        .padding(12.dp)
                                )
                            }
                        }

                        HorizontalDivider(
                            color = SkyAzure.copy(alpha = 0.45f),
                            thickness = 1.dp
                        )

                        // Baris Transaksi (LazyColumn Vertical Scroll)
                        LazyColumn(
                            modifier = Modifier.heightIn(min = 120.dp, max = 420.dp)
                        ) {
                            itemsIndexed(report.rows) { rowIndex, row ->
                                val rowBg = if (rowIndex % 2 == 0) {
                                    Color.Transparent
                                } else {
                                    FrostedGlassCard
                                }

                                Column {
                                    Row(
                                        modifier = Modifier
                                            .background(rowBg)
                                            .padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        report.headers.forEachIndexed { colIndex, header ->
                                            val width = columnWidths.getOrElse(colIndex) { 135.dp }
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
                                                    .padding(12.dp)
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        color = FrostedGlassFill,
                                        thickness = 1.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Geser tabel ke kanan/kiri untuk melihat seluruh ${report.headers.size} kolom laporan.",
                fontSize = 11.sp,
                color = TextMuted
            )
        }
    }
}

private fun columnWidthForHeader(header: String): Dp {
    return when {
        header.contains("Invoice", ignoreCase = true) -> 165.dp
        header.contains("Tanggal", ignoreCase = true) -> 165.dp
        header.contains("Pelanggan", ignoreCase = true) -> 145.dp
        header.contains("Kasir", ignoreCase = true) -> 135.dp
        header.contains("Total Item", ignoreCase = true) -> 96.dp
        header.contains("Total Harga", ignoreCase = true) -> 140.dp
        header.contains("Metode", ignoreCase = true) -> 115.dp
        header.contains("Uang Bayar", ignoreCase = true) -> 140.dp
        header.contains("Kembalian", ignoreCase = true) -> 135.dp
        header.contains("Catatan", ignoreCase = true) -> 200.dp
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
        return TextPrimary
    }
    if (header.contains("Metode", ignoreCase = true)) {
        return when (rawValue.uppercase()) {
            "TUNAI" -> SageMint
            "QRIS" -> SkyAzure
            "DEBIT" -> AmberGold
            else -> TextPrimary
        }
    }
    return TextSecondary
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
