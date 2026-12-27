package com.example.finalproject.ui.screens.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.example.finalproject.R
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.model.RecentTransactionDto
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.StaggeredAnimatedBox
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.DeepCobalt
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassCard
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SoftLavender
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.utils.CurrencyFormatter
import com.example.finalproject.utils.DateFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val listState = rememberLazyListState()
    val isOwner = uiState.userRole.equals("OWNER", ignoreCase = true)
    val summary = uiState.summary

    var headerItemHeightPx by remember { mutableIntStateOf(0) }
    val scrollOffsetPx by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat()
            } else {
                (headerItemHeightPx.takeIf { it > 0 } ?: 750).toFloat()
            }
        }
    }

    val showTopScrim by remember { derivedStateOf { scrollOffsetPx > 20f } }
    val topScrimAlpha by animateFloatAsState(
        targetValue = if (showTopScrim) 1f else 0f,
        animationSpec = tween(220),
        label = "topScrimAlpha"
    )

    val formattedToday = remember {
        val raw = SimpleDateFormat("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("id-ID")) else it.toString() }
    }

    LaunchedEffect(Unit) {
        viewModel.loadData(isRefresh = true)
    }

    AmbientBackground(
        modifier = modifier
            .fillMaxSize()
            .background(TwilightNavy)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // ================= PARALLAX SCENIC SUNSET HEADER =================
            UixiqbalScenicHeader(
                variant = ScenicVariant.SUNSET,
                height = 300.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        translationY = -scrollOffsetPx * 0.35f
                    }
            )

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.loadData(isRefresh = true) },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 128.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // ================= 1. GREETING, HERO CARD OMZET & SEPARATE CTA =================
                    item(key = "hero_section") {
                        StaggeredAnimatedBox(index = 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onSizeChanged { headerItemHeightPx = it.height }
                                    .statusBarsPadding()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))

                                // Top Greeting & Logout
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
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(FrostedGlassFill)
                                                .border(1.dp, FrostedBorderTop, RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.weariq_logo_mark),
                                                contentDescription = "WearIQ Logo",
                                                modifier = Modifier.size(38.dp)
                                            )
                                        }
                                        Column {
                                            val roleGreeting = if (isOwner) "Owner" else "Kasir"
                                            Text(
                                                text = "Selamat Bekerja, $roleGreeting",
                                                fontSize = 12.sp,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "WearIQ Boutique",
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                letterSpacing = (-0.4).sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = formattedToday,
                                                fontSize = 11.sp,
                                                color = TextSecondary.copy(alpha = 0.88f),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    PressableCircleIconButton(
                                        icon = Icons.AutoMirrored.Rounded.ExitToApp,
                                        contentDescription = "Keluar Akun",
                                        onClick = { viewModel.logout(onLogout) }
                                    )
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // Warm Frosted Glass Hero Card Omzet + 7-Day Mini Chart
                                HeroRevenueCard(
                                    todayRevenue = summary.todayRevenue,
                                    todayTxCount = summary.todayTxCount,
                                    trendPercent = summary.trendPercent,
                                    weeklySales = uiState.weeklySales,
                                    onStartFirstSale = onNavigateToPos
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Separate Full Pill CTA "Buka Kasir (POS)"
                                DashboardPosCtaButton(
                                    onClick = onNavigateToPos
                                )
                            }
                        }
                    }

                    // ================= 2. BENTO GRID (KATALOG & RESTOCK OWNER-ONLY) =================
                    item(key = "bento_grid") {
                        StaggeredAnimatedBox(index = 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CatalogBentoCard(
                                    totalVariants = summary.totalVariants,
                                    onClick = onNavigateToCatalog,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(158.dp)
                                )

                                if (isOwner) {
                                    RestockBentoCard(
                                        criticalStockCount = summary.criticalStockCount,
                                        onClick = onNavigateToRestock,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(158.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ================= 3. BANNER AI INSIGHT (KHUSUS OWNER) =================
                    if (isOwner) {
                        item(key = "ai_banner") {
                            StaggeredAnimatedBox(index = 2) {
                                val aiHighlight = uiState.aiHighlight
                                AiInsightBannerCard(
                                    rawTitle = aiHighlight?.effectiveTitle,
                                    rawSummary = aiHighlight?.effectiveSummary,
                                    onClick = onNavigateToAiInsight,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                )
                            }
                        }

                        // ================= 4. AKSES KHUSUS OWNER (LIST TANPA KARTU) =================
                        item(key = "owner_access") {
                            StaggeredAnimatedBox(index = 3) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Akses Khusus Owner",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        letterSpacing = 0.2.sp,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )

                                    OwnerMenuListItem(
                                        title = "Arsip Laporan CSV",
                                        subtitle = "Ekspor & pratinjau tabel penjualan",
                                        icon = Icons.Rounded.Assessment,
                                        accentColor = SageMint,
                                        onClick = onNavigateToSalesReport
                                    )

                                    HorizontalDivider(
                                        color = Color(0x18FFFFFF),
                                        thickness = 1.dp,
                                        modifier = Modifier.padding(start = 58.dp)
                                    )

                                    OwnerMenuListItem(
                                        title = "Manajemen Staf",
                                        subtitle = "Kelola akun kasir & hak akses",
                                        icon = Icons.Rounded.Group,
                                        accentColor = SunsetPeach,
                                        onClick = onNavigateToUsers
                                    )
                                }
                            }
                        }
                    }

                    // ================= 5. TRANSAKSI TERAKHIR =================
                    item(key = "recent_transactions") {
                        StaggeredAnimatedBox(index = 4) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Transaksi Terakhir",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    letterSpacing = 0.2.sp
                                )
                                Text(
                                    text = "Lihat Semua",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SunsetPeach,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onNavigateToHistory() }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            val recentList = summary.recentTransactions
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Box(modifier = Modifier.padding(18.dp)) {
                                    if (recentList.isEmpty()) {
                                        Text(
                                            text = "Belum ada transaksi hari ini.",
                                            fontSize = 13.sp,
                                            color = TextMuted,
                                            modifier = Modifier.padding(vertical = 10.dp)
                                        )
                                    } else {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            recentList.forEachIndexed { index, tx ->
                                                if (index > 0) {
                                                    HorizontalDivider(
                                                        color = Color(0x14FFFFFF),
                                                        thickness = 1.dp
                                                    )
                                                }
                                                StaggeredRecentTransactionItem(
                                                    index = index,
                                                    tx = tx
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
            }

            // ================= TOP STATUS BAR SCRIM (ANTI-OVERLAP) =================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .alpha(topScrimAlpha)
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TwilightNavy)
                        .statusBarsPadding()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    TwilightNavy,
                                    TwilightNavy.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun PressableCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .bounceClick(pressScale = 0.92f, onClick = onClick)
            .clip(CircleShape)
            .background(FrostedGlassFill)
            .border(1.dp, FrostedBorderTop, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HeroRevenueCard(
    todayRevenue: Double,
    todayTxCount: Int,
    trendPercent: Double,
    weeklySales: List<DailySalesPoint>,
    onStartFirstSale: () -> Unit
) {
    val animatedRevenue by animateFloatAsState(
        targetValue = todayRevenue.toFloat(),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "revenueCountUp"
    )

    val heroShape = RoundedCornerShape(24.dp)
    val isZeroEmpty = todayRevenue <= 0.0 && (todayTxCount == 0 || trendPercent <= -99.9)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(heroShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF21354D),
                        Color(0xFF15263C)
                    )
                )
            )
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
                    color = TextSecondary
                )

                if (isZeroEmpty) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SkyAzure.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Siap berjualan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SkyAzure
                        )
                    }
                } else {
                    val isPositiveTrend = trendPercent >= 0
                    val trendColor = if (isPositiveTrend) SageMint else CoralRose
                    val trendSign = if (isPositiveTrend) "+" else ""
                    val trendIcon = if (isPositiveTrend) {
                        Icons.AutoMirrored.Rounded.TrendingUp
                    } else {
                        Icons.AutoMirrored.Rounded.TrendingDown
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(trendColor.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = trendIcon,
                                contentDescription = null,
                                tint = trendColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$trendSign$trendPercent%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = trendColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = CurrencyFormatter.formatRupiah(animatedRevenue.toDouble()),
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = (-0.6).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (isZeroEmpty) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bounceClick(pressScale = 0.97f, onClick = onStartFirstSale)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x18FFFFFF))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(SunsetCoral.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PointOfSale,
                                contentDescription = null,
                                tint = SunsetPeach,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Mulai transaksi pertama",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Belum ada penjualan tercatat hari ini",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = SunsetPeach,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Text(
                    text = "$todayTxCount transaksi selesai hari ini",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary.copy(alpha = 0.85f)
                )
            }

            if (weeklySales.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                MiniWeeklySalesChart(points = weeklySales)
            }
        }
    }
}

@Composable
private fun MiniWeeklySalesChart(
    points: List<DailySalesPoint>,
    modifier: Modifier = Modifier
) {
    val maxAmount = points.maxOfOrNull { it.amount }?.takeIf { it > 0.0 } ?: 1.0
    val hasAnySales = points.any { it.amount > 0.0 }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tren 7 Hari Terakhir",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextMuted
            )
            if (hasAnySales) {
                Text(
                    text = CurrencyFormatter.formatRupiah(points.sumOf { it.amount }),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SunsetPeach
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                val targetFraction = if (hasAnySales) {
                    (point.amount / maxAmount).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                val animatedFraction by animateFloatAsState(
                    targetValue = if (point.amount > 0.0) targetFraction.coerceAtLeast(0.14f) else 0.08f,
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                    label = "miniBarHeight_${point.label}"
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val barWidth = size.width * 0.56f
                            val barLeft = (size.width - barWidth) / 2f
                            val barHeight = (size.height * animatedFraction).coerceAtLeast(4.dp.toPx())
                            val barTop = size.height - barHeight
                            val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                            val barColor = when {
                                point.isToday && point.amount > 0.0 -> Brush.verticalGradient(listOf(SunsetPeach, SunsetCoral))
                                point.amount > 0.0 -> Brush.verticalGradient(listOf(SkyAzure.copy(alpha = 0.85f), SkyAzure.copy(alpha = 0.35f)))
                                else -> Brush.verticalGradient(listOf(Color(0x26FFFFFF), Color(0x14FFFFFF)))
                            }

                            drawRoundRect(
                                brush = barColor,
                                topLeft = Offset(barLeft, barTop),
                                size = Size(barWidth, barHeight),
                                cornerRadius = radius
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = point.label,
                        fontSize = 10.sp,
                        fontWeight = if (point.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (point.isToday) TextPrimary else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardPosCtaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ShimmerCtaButton(
        text = "Buka Kasir (POS)",
        onClick = onClick,
        modifier = modifier,
        icon = Icons.Rounded.PointOfSale,
        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
        height = 54.dp
    )
}

@Composable
private fun CatalogBentoCard(
    totalVariants: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .bounceClick(pressScale = 0.96f, onClick = onClick)
            .clip(shape)
            .background(Color(0xFF16283E))
            .background(
                Brush.radialGradient(
                    colors = listOf(SkyAzure.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = 420f
                )
            )
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SkyAzure.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Checkroom,
                        contentDescription = null,
                        tint = SkyAzure,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = "Katalog",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$totalVariants Varian • SKU",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun RestockBentoCard(
    criticalStockCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCritical = criticalStockCount > 0
    val restockAccent = if (hasCritical) AmberGold else SageMint
    val glowAlpha = if (hasCritical) 0.16f else 0.14f

    val shape = RoundedCornerShape(22.dp)

    val pulseTransition = rememberInfiniteTransition(label = "restockPulse")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "restockHaloScale"
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "restockHaloAlpha"
    )

    Box(
        modifier = modifier
            .bounceClick(pressScale = 0.96f, onClick = onClick)
            .clip(shape)
            .background(Color(0xFF16283E))
            .background(
                Brush.radialGradient(
                    colors = listOf(restockAccent.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = 420f
                )
            )
            .padding(18.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(restockAccent.copy(alpha = 0.16f))
                    .align(Alignment.TopStart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Inventory2,
                    contentDescription = null,
                    tint = restockAccent,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (hasCritical) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .scale(haloScale)
                            .clip(CircleShape)
                            .border(1.5.dp, AmberGold.copy(alpha = haloAlpha), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AmberGold.copy(alpha = 0.22f))
                            .border(1.dp, AmberGold.copy(alpha = 0.60f), CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$criticalStockCount",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberGold
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                )
            }

            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Text(
                    text = "Restock",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (hasCritical) "$criticalStockCount Stok menipis" else "Stok aman",
                    fontSize = 12.sp,
                    color = restockAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AiInsightBannerCard(
    rawTitle: String?,
    rawSummary: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)

    val sparkleTransition = rememberInfiniteTransition(label = "aiSparkle")
    val sparkleRotation by sparkleTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aiSparkleRot"
    )
    val sparkleAlpha by sparkleTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aiSparkleAlpha"
    )

    val formattedTitle = remember(rawTitle) {
        formatAiTitleForUi(rawTitle) ?: "WearIQ AI Insight"
    }
    val formattedSummary = remember(rawSummary) {
        formatAiSummaryForUi(rawSummary) ?: "Prediksi tren & rekomendasi restock siap ditinjau"
    }

    Box(
        modifier = modifier
            .bounceClick(pressScale = 0.96f, onClick = onClick)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF28244A),
                        Color(0xFF172642)
                    )
                )
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftLavender.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = SoftLavender,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(sparkleRotation)
                        .alpha(sparkleAlpha)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formattedTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftLavender,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formattedSummary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    lineHeight = 19.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun OwnerMenuListItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(pressScale = 0.98f, onClick = onClick)
            .clip(RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun StaggeredRecentTransactionItem(
    index: Int,
    tx: RecentTransactionDto
) {
    val alphaAnim = remember(tx.id, index) { Animatable(0f) }
    val slideYAnim = remember(tx.id, index) { Animatable(14f) }

    LaunchedEffect(tx.id, index) {
        kotlinx.coroutines.delay((index.coerceAtMost(5) * 55).toLong())
        alphaAnim.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(tx.id, index) {
        kotlinx.coroutines.delay((index.coerceAtMost(5) * 55).toLong())
        slideYAnim.animateTo(0f, tween(300, easing = FastOutSlowInEasing))
    }

    val titleText = tx.customerName?.ifBlank { null }?.let { "Pelanggan $it" } ?: tx.invoiceNumber
    val method = tx.paymentMethod.uppercase().ifBlank { "TUNAI" }
    val methodColor = when (method) {
        "QRIS" -> SkyAzure
        "DEBIT" -> AmberGold
        else -> SageMint
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = alphaAnim.value
                translationY = slideYAnim.value
            },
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(FrostedGlassFill)
                    .border(1.dp, FrostedBorderBottom, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = SkyAzure,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(methodColor.copy(alpha = 0.16f))
                            .border(1.dp, methodColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = method,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = methodColor
                        )
                    }

                    Text(
                        text = "${tx.totalItems} pcs • ${DateFormatter.formatShortTime(tx.createdAt)}",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = CurrencyFormatter.formatRupiah(tx.totalAmount),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = SageMint
        )
    }
}

private val AI_ENUM_TAG_REGEX = Regex(
    pattern = "\\s*[(\\[](?:BESTSELLER_TREND|RESTOCK_PREDICTION|REVENUE_SUMMARY|STOCK_ALERT|SALES_TREND|[A-Z]+_[A-Z_]+)[)\\]]",
    option = RegexOption.IGNORE_CASE
)

private val LEADING_NUMBERED_HEADER_REGEX = Regex(
    pattern = "^\\s*(?:\\d+[.)]\\s*)?(?:RINGKASAN\\s+DATA\\s+\\d+\\s+HARI\\s+TERAKHIR|RINGKASAN\\s+DATA|RINGKASAN\\s+PENJUALAN|ANALISIS\\s+RESTOCK\\s+PREDICTION\\s+WEARIQ\\s+POS|RINGKASAN)\\s*[:\\-—.]?\\s*",
    option = RegexOption.IGNORE_CASE
)

private val BRAND_WORD_REPLACEMENTS = listOf(
    Regex("\\bweariq\\b", RegexOption.IGNORE_CASE) to "WearIQ",
    Regex("\\bpos\\b", RegexOption.IGNORE_CASE) to "POS",
    Regex("\\bai\\b", RegexOption.IGNORE_CASE) to "AI",
    Regex("\\bsku\\b", RegexOption.IGNORE_CASE) to "SKU",
    Regex("\\bcsv\\b", RegexOption.IGNORE_CASE) to "CSV",
    Regex("\\bqris\\b", RegexOption.IGNORE_CASE) to "QRIS",
    Regex("\\bidr\\b", RegexOption.IGNORE_CASE) to "IDR"
)

private fun restoreBrandTerms(text: String): String {
    var result = text
    for ((regex, replacement) in BRAND_WORD_REPLACEMENTS) {
        result = result.replace(regex, replacement)
    }
    return result
}

private fun cleanAiBannerText(raw: String?): String? {
    val cleaned = raw
        ?.replace(AI_ENUM_TAG_REGEX, "")
        ?.replace(Regex("[*#_`]+"), "")
        ?.replace(Regex("\\s+"), " ")
        ?.trim()
    return cleaned?.ifBlank { null }
}

private fun formatAiTitleForUi(raw: String?): String? {
    val cleaned = cleanAiBannerText(raw)
        ?.replace(Regex("^\\s*\\d+[.)]\\s*"), "")
        ?.replace(Regex("^\\s*RINGKASAN\\s+DATA\\s+\\d+\\s+HARI\\s+TERAKHIR\\s*[:\\-—.]?\\s*", RegexOption.IGNORE_CASE), "")
        ?.trim()
        ?.ifBlank { null }
        ?: return null
    return toReadableTitleCase(cleaned)
}

private fun formatAiSummaryForUi(raw: String?): String? {
    var cleaned = cleanAiBannerText(raw) ?: return null
    repeat(2) {
        cleaned = cleaned
            .replace(LEADING_NUMBERED_HEADER_REGEX, "")
            .replace(Regex("^\\s*[:\\-—•]+\\s*"), "")
            .trim()
    }
    val nonEmpty = cleaned.ifBlank { return null }
    return toReadableSentenceCase(nonEmpty)
}

private fun isMostlyUppercase(text: String): Boolean {
    val letters = text.filter { it.isLetter() }
    return letters.length >= 4 && letters.count { it.isUpperCase() }.toFloat() / letters.length > 0.55f
}

private fun toReadableTitleCase(input: String): String {
    if (!isMostlyUppercase(input)) return restoreBrandTerms(input)

    val locale = Locale.forLanguageTag("id-ID")
    val titleCased = input.split(Regex("\\s+")).joinToString(" ") { word ->
        val cleanWord = word.trim()
        cleanWord.lowercase(locale).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(locale) else it.toString()
        }
    }
    return restoreBrandTerms(titleCased)
}

private fun toReadableSentenceCase(input: String): String {
    val locale = Locale.forLanguageTag("id-ID")
    val normalized = if (isMostlyUppercase(input)) {
        input.lowercase(locale)
    } else {
        // Also normalize any all-caps header/phrase segments (>=2 consecutive uppercase words) inside mixed-case text
        input.replace(Regex("\\b[A-Z]{3,}(?:\\s+[A-Z0-9]{2,})+\\b")) { match ->
            match.value.lowercase(locale)
        }
    }

    val withBrands = restoreBrandTerms(normalized)
    return withBrands.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(locale) else it.toString()
    }
}
