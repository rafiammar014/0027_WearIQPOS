package com.example.finalproject.ui.screens.ai_insight

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.example.finalproject.R
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.finalproject.data.model.AiInsight
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.AnimatedSearchBar
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.UixiqbalFilterChip
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.components.bouncePress
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassCard
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SoftLavender
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface
import com.example.finalproject.utils.DateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiInsightScreen(
    modifier: Modifier = Modifier,
    vm: AiInsightViewModel = viewModel(factory = AiInsightViewModel.provideFactory(LocalContext.current))
) {
    val s by vm.uiState.collectAsState()
    var selectedType by remember { mutableStateOf("RESTOCK_PREDICTION") }
    var insightToDelete by remember { mutableStateOf<AiInsight?>(null) }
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
        label = "aiTopScrimAlpha"
    )

    LaunchedEffect(vm) {
        vm.events.collect { event ->
            when (event) {
                is AiInsightEvent.Message -> {
                    snackbarHostState.showSnackbar(event.text)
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
                    ) {
                        // ================= TOP BAR =================
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(FrostedGlassFill)
                                        .border(1.dp, SoftLavender.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.weariq_logo_mark),
                                        contentDescription = "WearIQ AI Logo",
                                        modifier = Modifier.size(34.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "WearIQ AI Insights",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Analisis cerdas data 30 hari • Multi-Agent AI",
                                        fontSize = 12.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            GlassIconButton(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                onClick = { vm.load() }
                            )
                        }

                        // ================= KONTEN UTAMA (LAZY COLUMN) =================
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 120.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // 1. Kartu Generator Analisis AI
                            item {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(22.dp),
                                    containerColor = Color(0xFF1A223D)
                                ) {
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Text(
                                            text = "Tipe Analisis Bisnis",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val types = listOf(
                                                "RESTOCK_PREDICTION" to "Prediksi Restock",
                                                "BESTSELLER_TREND" to "Tren Terlaris",
                                                "REVENUE_SUMMARY" to "Ringkasan Omzet"
                                            )
                                            types.forEach { (value, label) ->
                                                UixiqbalFilterChip(
                                                    label = label,
                                                    selected = selectedType == value,
                                                    onClick = { selectedType = value },
                                                    accentColor = SoftLavender
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Text(
                                            text = "Mesin AI",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val providers = listOf(
                                                "AUTO" to "Otomatis (Cadangan)",
                                                "GEMINI_1" to "Gemini 1",
                                                "GEMINI_2" to "Gemini 2",
                                                "OPENAI" to "OpenAI"
                                            )
                                            providers.forEach { (value, label) ->
                                                UixiqbalFilterChip(
                                                    label = label,
                                                    selected = s.selectedProvider == value,
                                                    onClick = { vm.setProvider(value) },
                                                    accentColor = SkyAzure
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(18.dp))

                                        ShimmerCtaButton(
                                            text = "Generate Analisis AI",
                                            icon = Icons.Rounded.AutoAwesome,
                                            isLoading = s.isGenerating,
                                            loadingText = "Menganalisis data 30 hari...",
                                            onClick = { vm.generate(selectedType) }
                                        )
                                    }
                                }
                            }

                            // 2. Banner Error jika ada masalah koneksi / akses
                            if (!s.error.isNullOrBlank()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(DeepRedContainer.copy(alpha = 0.65f))
                                            .border(1.dp, CoralRose.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = CoralRose,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = s.error.orEmpty(),
                                                color = TextPrimary,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Kolom Pencarian & Filter Riwayat Insight
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    AnimatedSearchBar(
                                        query = s.query,
                                        onQueryChange = vm::setQuery,
                                        placeholder = "Cari judul atau isi analisis...",
                                        focusAccentColor = SoftLavender
                                    )

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val filterOptions = listOf(
                                            null to "Semua",
                                            "RESTOCK_PREDICTION" to "Restock",
                                            "BESTSELLER_TREND" to "Terlaris",
                                            "REVENUE_SUMMARY" to "Omzet"
                                        )
                                        filterOptions.forEach { (value, label) ->
                                            UixiqbalFilterChip(
                                                label = label,
                                                selected = s.filter == value,
                                                onClick = { vm.setFilter(value) },
                                                accentColor = SoftLavender
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Daftar Hasil Analisis AI
                            if (s.isLoading && s.insights.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = SoftLavender)
                                    }
                                }
                            } else if (s.insights.isEmpty()) {
                                item {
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
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = SoftLavender.copy(alpha = 0.65f),
                                                modifier = Modifier.size(42.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "Belum Ada Analisis AI",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = TextPrimary
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Tekan tombol Generate Analisis AI di atas untuk mulai menganalisis penjualan 30 hari.",
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(s.insights, key = { it.id }) { item ->
                                    AiInsightCard(
                                        item = item,
                                        onClick = { vm.select(item) }
                                    )
                                }
                            }
                        }
                    }

                    // Subtle Status Bar Scrim on scroll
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

    // ================= MODAL BOTTOM SHEET DETAIL & EDIT PESAN AI =================
    val selectedInsight = s.selected
    if (selectedInsight != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var editTitle by remember(selectedInsight.id) { mutableStateOf(selectedInsight.effectiveTitle) }
        var editNote by remember(selectedInsight.id) { mutableStateOf(selectedInsight.catatanOwner.orEmpty()) }
        val deleteInteractionSource = remember { MutableInteractionSource() }

        ModalBottomSheet(
            onDismissRequest = { vm.select(null) },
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
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SoftLavender.copy(alpha = 0.18f))
                                .border(1.dp, SoftLavender.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = formatInsightTypeLabel(selectedInsight.tipeInsight),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftLavender
                            )
                        }

                        selectedInsight.aiModelUsed?.let { model ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SageMint.copy(alpha = 0.16f))
                                    .border(1.dp, SageMint.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = model,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SageMint
                                )
                            }
                        }
                    }

                    GlassIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        onClick = { vm.select(null) },
                        size = 38.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = selectedInsight.effectiveTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                if (selectedInsight.effectiveCreatedAt.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = DateFormatter.formatIsoToIndonesian(selectedInsight.effectiveCreatedAt),
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ================= VISUAL KPI, GRAFIK PRODUK TERLARIS & ACCORDION =================
                val detailMetrics = remember(selectedInsight.id, selectedInsight.konteksDataJson) {
                    parseInsightMetrics(selectedInsight)
                }
                val detailSections = remember(selectedInsight.id, selectedInsight.effectiveSummary) {
                    parseInsightSections(selectedInsight.effectiveSummary)
                }

                if (detailMetrics.totalRevenue != null || detailMetrics.totalTransactions != null) {
                    InsightKpiMetricsRow(metrics = detailMetrics)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (detailMetrics.topProducts.isNotEmpty()) {
                    InsightTopProductsChart(products = detailMetrics.topProducts)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (detailSections.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        detailSections.forEachIndexed { idx, section ->
                            InsightExpandableSection(
                                section = section,
                                initiallyExpanded = idx == 0 || section.isRecommendation
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(FrostedGlassCard)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = selectedInsight.effectiveSummary.ifBlank { "Tidak ada konten analisis." },
                            fontSize = 13.sp,
                            lineHeight = 21.sp,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = FrostedBorderBottom)
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Judul & Catatan Owner",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Judul Insight", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = SoftLavender,
                        unfocusedBorderColor = FrostedBorderBottom,
                        focusedContainerColor = FrostedGlassFill,
                        unfocusedContainerColor = FrostedGlassFill,
                        cursorColor = SoftLavender
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = editNote,
                    onValueChange = { editNote = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Catatan Tindak Lanjut Owner", color = TextSecondary) },
                    placeholder = { Text("Contoh: Segera PO 20 pcs minggu ini", color = TextMuted) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = SoftLavender,
                        unfocusedBorderColor = FrostedBorderBottom,
                        focusedContainerColor = FrostedGlassFill,
                        unfocusedContainerColor = FrostedGlassFill,
                        cursorColor = SoftLavender
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { insightToDelete = selectedInsight },
                        enabled = !s.isSubmitting,
                        interactionSource = deleteInteractionSource,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralRose),
                        border = BorderStroke(1.dp, CoralRose.copy(alpha = 0.50f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(50.dp)
                            .bouncePress(
                                interactionSource = deleteInteractionSource,
                                enabled = !s.isSubmitting,
                                pressScale = 0.94f
                            )
                    ) {
                        Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    ShimmerCtaButton(
                        text = "Simpan Catatan",
                        icon = Icons.Rounded.Save,
                        isLoading = s.isSubmitting,
                        loadingText = "Menyimpan...",
                        enabled = !s.isSubmitting && editTitle.isNotBlank(),
                        height = 50.dp,
                        onClick = {
                            if (editTitle.isNotBlank()) {
                                vm.save(selectedInsight, editTitle, editNote)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Dialog Konfirmasi Hapus Insight
    if (insightToDelete != null) {
        AlertDialog(
            onDismissRequest = { insightToDelete = null },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text("Hapus Analisis AI?", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
            },
            text = {
                Text(
                    text = "Laporan \"${insightToDelete?.effectiveTitle}\" akan dihapus permanen dari riwayat.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        insightToDelete?.let { vm.delete(it) }
                        insightToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRose, contentColor = TextPrimary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { insightToDelete = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AiInsightCard(
    item: AiInsight,
    onClick: () -> Unit
) {
    val metrics = remember(item.id, item.konteksDataJson) { parseInsightMetrics(item) }
    val previewSections = remember(item.id, item.effectiveSummary) { parseInsightSections(item.effectiveSummary) }
    val primaryPreview = previewSections.firstOrNull()?.body ?: item.effectiveSummary

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressScale = 0.97f, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        containerColor = Color(0xFF16263C)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SoftLavender.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = formatInsightTypeLabel(item.tipeInsight),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftLavender
                        )
                    }
                    InsightLowStockPill(count = metrics.lowStockCount)
                }

                if (item.effectiveCreatedAt.isNotBlank()) {
                    Text(
                        text = DateFormatter.formatIsoToIndonesian(item.effectiveCreatedAt),
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.effectiveTitle.ifBlank { "Analisis WearIQ AI" },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            if (metrics.totalRevenue != null || metrics.totalTransactions != null) {
                Spacer(modifier = Modifier.height(12.dp))
                InsightKpiMetricsRow(metrics = metrics)
            }

            if (metrics.topProducts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                InsightTopProductsChart(products = metrics.topProducts.take(2))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = primaryPreview.ifBlank { "Ketuk untuk melihat hasil analisis lengkap." },
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (!item.catatanOwner.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.StickyNote2,
                        contentDescription = null,
                        tint = SageMint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = item.catatanOwner,
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = SageMint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(FrostedGlassFill)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.aiModelUsed?.let { "Model: $it" } ?: "WearIQ AI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Buka Detail",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SunsetPeach
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = SunsetPeach,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private fun formatInsightTypeLabel(type: String): String = when (type.uppercase()) {
    "RESTOCK_PREDICTION" -> "PREDIKSI RESTOCK"
    "BESTSELLER_TREND" -> "TREN TERLARIS"
    "REVENUE_SUMMARY" -> "RINGKASAN OMZET"
    else -> type.ifBlank { "AI INSIGHT" }
}
