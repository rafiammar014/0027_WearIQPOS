package com.example.finalproject.ui.screens.dashboard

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import com.example.finalproject.utils.CurrencyFormatter
import com.example.finalproject.utils.DateFormatter

/**
 * DashboardScreen WearIQ POS:
 * 1. Root berlatar solid Dark Navy (#0B132B) untuk mencegah ghosting transisi.
 * 2. Top Bar fixed di atas dengan background solid (#0B132B) + statusBarsPadding() sehingga konten yang discroll tidak menabrak status bar.
 * 3. Hero Card Cream Solid (#F5EFE6) kontras tinggi dengan omzet & transaksi real-time + CTA Kasir.
 * 4. Bento Grid 2 Kolom (148.dp, 22.dp) Glassmorphism (Katalog vs Restock) tersambung ke summary API.
 * 5. Banner AI Insights real-time dengan highlight insight terkini.
 * 6. Seksi ringkas "Transaksi Terakhir" mengambil 3 transaksi nyata dari backend.
 * 7. Mendukung PullToRefreshBox dan otomatis refresh saat tab Beranda kembali aktif.
 * 8. Padding bawah 130.dp agar konten tidak tertimpa Floating Bottom Bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToCatalog: () -> Unit,
    onNavigateToPos: () -> Unit,
    onNavigateToRestock: () -> Unit,
    onNavigateToAiInsight: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToUsers: () -> Unit = {},
    onNavigateToSalesReport: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // Otomatis refresh saat layar Dashboard kembali dibuka / aktif
    LaunchedEffect(Unit) {
        viewModel.loadData(isRefresh = true)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkNavyBackground)
    ) {
        AmbientBackground {
            Column(modifier = Modifier.fillMaxSize()) {

                // ================= 1. FIXED TOP BAR (SOLID #0B132B + STATUS BAR PADDING) =================
                // Diposisikan di luar scrollable column agar tidak pernah bertabrakan dengan jam/baterai status bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkNavyBackground)
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Selamat bekerja,",
                                fontSize = 13.sp,
                                color = WarmCream.copy(alpha = 0.60f),
                                fontWeight = FontWeight.Normal
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "WearIQ Boutique",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream,
                                letterSpacing = (-0.3).sp
                            )
                        }

                        // Tombol Bundar Kaca Logout / Profil (44.dp)
                        IconButton(
                            onClick = { viewModel.logout(onLogout) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(WarmCream.copy(alpha = 0.08f))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            WarmCream.copy(alpha = 0.30f),
                                            WarmCream.copy(alpha = 0.05f)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                contentDescription = "Keluar Akun",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // ================= PULL TO REFRESH BOX & SCROLLABLE CONTENT =================
                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.loadData(isRefresh = true) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // ================= 2. HERO CARD — RINGKASAN HARI INI & AKSES KASIR =================
                        val summary = uiState.summary
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(WarmCream)
                                .padding(20.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Penjualan Hari Ini",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DarkNavyBackground.copy(alpha = 0.65f)
                                    )

                                    // Trend badge hijau tipis (atau merah jika turun)
                                    val isPositiveTrend = summary.trendPercent >= 0
                                    val trendColor = if (isPositiveTrend) SuccessEmerald else ErrorBrightRed
                                    val trendSign = if (isPositiveTrend) "+" else ""

                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(trendColor.copy(alpha = 0.12f))
                                            .border(1.dp, trendColor.copy(alpha = 0.35f), CircleShape)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                                contentDescription = null,
                                                tint = trendColor,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "$trendSign${summary.trendPercent}%",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = trendColor
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Nominal Penjualan Real-time
                                Text(
                                    text = CurrencyFormatter.formatRupiah(summary.todayRevenue),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavyBackground,
                                    letterSpacing = (-0.5).sp
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "${summary.todayTxCount} transaksi selesai",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkNavyBackground.copy(alpha = 0.55f)
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                // Tombol Lebar RED SOLID Akses Kasir
                                Button(
                                    onClick = onNavigateToPos,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CrimsonRed,
                                        contentColor = WarmCream
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PointOfSale,
                                            contentDescription = null,
                                            tint = WarmCream,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Buka Kasir (POS)",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmCream
                                        )
                                    }
                                }
                            }
                        }

                        // ================= 3. BENTO GRID 2 KOLOM (148.dp, 22.dp) =================
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // KARTU KIRI: KATALOG PAKAIAN (DATA REAL DARI SUMMARY)
                            BentoGridCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(148.dp)
                                    .clickable(onClick = onNavigateToCatalog)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(WarmCream.copy(alpha = 0.10f))
                                            .border(1.dp, WarmCream.copy(alpha = 0.20f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Checkroom,
                                            contentDescription = null,
                                            tint = WarmCream,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = "Katalog",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmCream
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${summary.totalVariants} Varian • SKU",
                                            fontSize = 12.sp,
                                            color = WarmCream.copy(alpha = 0.65f),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            // KARTU KANAN: RESTOCK (DENGAN BADGE KRITIS REAL)
                            BentoGridCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(148.dp)
                                    .clickable(onClick = onNavigateToRestock)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(WarmCream.copy(alpha = 0.10f))
                                            .border(1.dp, WarmCream.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
                                            .align(Alignment.TopStart),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Inventory2,
                                            contentDescription = null,
                                            tint = CrimsonRed,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    // Badge Bulat Merah Kritis di Pojok Kanan Atas
                                    if (summary.criticalStockCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(CrimsonRed)
                                                .align(Alignment.TopEnd),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${summary.criticalStockCount}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = WarmCream
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(
                                            text = "Restock",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmCream
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (summary.criticalStockCount > 0) "${summary.criticalStockCount} Stok menipis" else "Stok aman",
                                            fontSize = 12.sp,
                                            color = if (summary.criticalStockCount > 0) ErrorBrightRed else SuccessEmerald,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        // ================= 4. WEARIQ AI INSIGHTS BANNER =================
                        val aiHighlight = uiState.aiHighlight
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            CrimsonRed.copy(alpha = 0.18f),
                                            DarkNavyContainerHigh.copy(alpha = 0.65f),
                                            DarkNavyContainerHigh.copy(alpha = 0.85f)
                                        ),
                                        radius = 450f
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            CrimsonRed.copy(alpha = 0.40f),
                                            WarmCream.copy(alpha = 0.10f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clickable(onClick = onNavigateToAiInsight)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DeepRedContainer.copy(alpha = 0.65f))
                                        .border(1.dp, CrimsonRed.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = CrimsonRed,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    val cleanedAiTitle = cleanAiBannerText(aiHighlight?.effectiveTitle)
                                    val cleanedAiSummary = cleanAiBannerText(aiHighlight?.effectiveSummary)
                                    Text(
                                        text = (cleanedAiTitle ?: "WEARIQ AI INSIGHT").uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CrimsonRed,
                                        letterSpacing = 1.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = cleanedAiSummary ?: "Prediksi tren & rekomendasi restock siap ditinjau",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = WarmCream,
                                        lineHeight = 18.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = WarmCream.copy(alpha = 0.60f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        // ================= 4B. AKSES KHUSUS OWNER (RBAC) =================
                        if (uiState.userRole.equals("OWNER", ignoreCase = true)) {
                            Text(
                                text = "Akses Khusus Owner",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream,
                                letterSpacing = 0.3.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BentoGridCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = onNavigateToSalesReport)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(CrimsonRed.copy(alpha = 0.16f))
                                                .border(
                                                    1.dp,
                                                    CrimsonRed.copy(alpha = 0.35f),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Assessment,
                                                contentDescription = "Arsip Laporan CSV",
                                                tint = CrimsonRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Arsip Laporan CSV",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = WarmCream,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Ekspor & Tabel",
                                                fontSize = 11.sp,
                                                color = WarmCream.copy(alpha = 0.60f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                BentoGridCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = onNavigateToUsers)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(WarmCream.copy(alpha = 0.10f))
                                                .border(
                                                    1.dp,
                                                    WarmCream.copy(alpha = 0.20f),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Group,
                                                contentDescription = "Manajemen Staf",
                                                tint = WarmCream,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Manajemen Staf",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = WarmCream,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Akun & Peran",
                                                fontSize = 11.sp,
                                                color = WarmCream.copy(alpha = 0.60f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ================= 5. TRANSAKSI TERAKHIR (REAL-TIME DATA) =================
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Transaksi Terakhir",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream,
                                letterSpacing = 0.3.sp
                            )
                            Text(
                                text = "Lihat Semua",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = CrimsonRed,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onNavigateToHistory() }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        val recentList = summary.recentTransactions
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(WarmCream.copy(alpha = 0.06f))
                                .border(
                                    1.dp,
                                    Brush.linearGradient(
                                        colors = listOf(WarmCream.copy(alpha = 0.20f), Color.Transparent)
                                    ),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(16.dp)
                        ) {
                            if (recentList.isEmpty()) {
                                Text(
                                    text = "Belum ada transaksi hari ini.",
                                    fontSize = 12.sp,
                                    color = WarmCream.copy(alpha = 0.50f),
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    recentList.forEachIndexed { index, tx ->
                                        if (index > 0) {
                                            HorizontalDivider(
                                                color = WarmCream.copy(alpha = 0.08f),
                                                thickness = 1.dp
                                            )
                                        }

                                        val titleText = tx.customerName?.ifBlank { null }?.let { "Pelanggan $it" } ?: tx.invoiceNumber
                                        RecentTransactionItem(
                                            title = titleText,
                                            pcsCount = "${tx.totalItems} pcs",
                                            time = DateFormatter.formatShortTime(tx.createdAt),
                                            amount = CurrencyFormatter.formatRupiah(tx.totalAmount)
                                        )
                                    }
                                }
                            }
                        }

                        // Ruang ekstra bawah agar konten terakhir tidak tertutup Floating Bottom Bar
                        Spacer(modifier = Modifier.height(130.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionItem(
    title: String,
    pcsCount: String,
    time: String,
    amount: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(WarmCream.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = WarmCream.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WarmCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$pcsCount • $time",
                    fontSize = 11.sp,
                    color = WarmCream.copy(alpha = 0.50f)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = amount,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = WarmCream
        )
    }
}

/**
 * Kartu Standar Bento Grid Glassmorphism
 */
@Composable
private fun BentoGridCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(WarmCream.copy(alpha = 0.07f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WarmCream.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        content()
    }
}

private val AI_ENUM_TAG_REGEX = Regex(
    pattern = "\\s*[(\\[](?:BESTSELLER_TREND|RESTOCK_PREDICTION|REVENUE_SUMMARY|STOCK_ALERT|SALES_TREND|[A-Z]+_[A-Z_]+)[)\\]]",
    option = RegexOption.IGNORE_CASE
)

private fun cleanAiBannerText(raw: String?): String? {
    val cleaned = raw
        ?.replace(AI_ENUM_TAG_REGEX, "")
        ?.replace(Regex("\\s{2,}"), " ")
        ?.trim()
    return cleaned?.ifBlank { null }
}
