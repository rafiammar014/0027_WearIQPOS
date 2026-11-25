package com.example.finalproject.ui.screens.ai_insight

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.finalproject.data.model.AiInsight
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.DarkNavySurface
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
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
                ) {
                    // ================= TOP BAR =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WearIQ AI Insights",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream
                            )
                            Text(
                                text = "Analisis cerdas data 30 hari • Multi-Agent AI",
                                fontSize = 12.sp,
                                color = WarmCream.copy(alpha = 0.65f)
                            )
                        }

                        IconButton(
                            onClick = { vm.load() },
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

                    // ================= KONTEN UTAMA (LAZY COLUMN) =================
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Kartu Generator Analisis AI
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                CrimsonRed.copy(alpha = 0.16f),
                                                DarkNavyContainerHigh.copy(alpha = 0.85f)
                                            )
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        Brush.linearGradient(
                                            listOf(
                                                CrimsonRed.copy(alpha = 0.40f),
                                                WarmCream.copy(alpha = 0.12f)
                                            )
                                        ),
                                        RoundedCornerShape(22.dp)
                                    )
                                    .padding(16.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Tipe Analisis Bisnis",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = WarmCream.copy(alpha = 0.80f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val types = listOf(
                                            "RESTOCK_PREDICTION" to "Prediksi Restock",
                                            "BESTSELLER_TREND" to "Tren Terlaris",
                                            "REVENUE_SUMMARY" to "Ringkasan Omzet"
                                        )
                                        items(types) { (value, label) ->
                                            AiChoicePill(
                                                label = label,
                                                selected = selectedType == value,
                                                activeColor = CrimsonRed,
                                                onClick = { selectedType = value }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "Mesin AI",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = WarmCream.copy(alpha = 0.80f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val providers = listOf(
                                            "AUTO" to "Otomatis (Cadangan)",
                                            "GEMINI_1" to "Gemini 1",
                                            "GEMINI_2" to "Gemini 2",
                                            "OPENAI" to "OpenAI"
                                        )
                                        items(providers) { (value, label) ->
                                            AiChoicePill(
                                                label = label,
                                                selected = s.selectedProvider == value,
                                                activeColor = WarmCream.copy(alpha = 0.22f),
                                                onClick = { vm.setProvider(value) }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = { vm.generate(selectedType) },
                                        enabled = !s.isGenerating,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CrimsonRed,
                                            contentColor = WarmCream,
                                            disabledContainerColor = CrimsonRed.copy(alpha = 0.55f),
                                            disabledContentColor = WarmCream.copy(alpha = 0.85f)
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        if (s.isGenerating) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = WarmCream,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Menganalisis data 30 hari...",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Generate Analisis AI",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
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
                                        .border(1.dp, ErrorBrightRed.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WarningAmber,
                                            contentDescription = null,
                                            tint = ErrorBrightRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = s.error.orEmpty(),
                                            color = WarmCream,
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
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = s.query,
                                    onValueChange = vm::setQuery,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text(
                                            text = "Cari judul atau isi analisis...",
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
                                        if (s.query.isNotBlank()) {
                                            IconButton(onClick = { vm.setQuery("") }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Clear,
                                                    contentDescription = "Hapus",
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

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val filterOptions = listOf(
                                        null to "Semua",
                                        "RESTOCK_PREDICTION" to "Restock",
                                        "BESTSELLER_TREND" to "Terlaris",
                                        "REVENUE_SUMMARY" to "Omzet"
                                    )
                                    items(filterOptions) { (value, label) ->
                                        AiChoicePill(
                                            label = label,
                                            selected = s.filter == value,
                                            activeColor = CrimsonRed,
                                            onClick = { vm.setFilter(value) }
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
                                    CircularProgressIndicator(color = CrimsonRed)
                                }
                            }
                        } else if (s.insights.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(WarmCream.copy(alpha = 0.05f))
                                        .border(1.dp, WarmCream.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                                        .padding(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = WarmCream.copy(alpha = 0.40f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Belum Ada Analisis AI",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = WarmCream
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Tekan tombol Generate Analisis AI di atas untuk mulai menganalisis penjualan 30 hari.",
                                            fontSize = 12.sp,
                                            color = WarmCream.copy(alpha = 0.60f)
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
            }
        }
    }

    // ================= MODAL BOTTOM SHEET DETAIL & EDIT PESAN AI =================
    val selectedInsight = s.selected
    if (selectedInsight != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var editTitle by remember(selectedInsight.id) { mutableStateOf(selectedInsight.effectiveTitle) }
        var editNote by remember(selectedInsight.id) { mutableStateOf(selectedInsight.catatanOwner.orEmpty()) }

        ModalBottomSheet(
            onDismissRequest = { vm.select(null) },
            sheetState = sheetState,
            containerColor = DarkNavySurface,
            contentColor = WarmCream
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
                                .clip(RoundedCornerShape(8.dp))
                                .background(CrimsonRed.copy(alpha = 0.18f))
                                .border(1.dp, CrimsonRed.copy(alpha = 0.40f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = formatInsightTypeLabel(selectedInsight.tipeInsight),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CrimsonRed
                            )
                        }

                        selectedInsight.aiModelUsed?.let { model ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SuccessEmerald.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = model,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SuccessEmerald
                                )
                            }
                        }
                    }

                    IconButton(onClick = { vm.select(null) }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = WarmCream
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = selectedInsight.effectiveTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmCream
                )

                if (selectedInsight.effectiveCreatedAt.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = DateFormatter.formatIsoToIndonesian(selectedInsight.effectiveCreatedAt),
                        fontSize = 11.sp,
                        color = WarmCream.copy(alpha = 0.55f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Kontainer Pesan Lengkap Hasil Analisis AI
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkNavyContainerHigh.copy(alpha = 0.70f))
                        .border(1.dp, WarmCream.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = selectedInsight.effectiveSummary.ifBlank { "Tidak ada konten analisis." },
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = WarmCream.copy(alpha = 0.92f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = WarmCream.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Judul & Catatan Owner",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmCream
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Judul Insight", color = WarmCream.copy(alpha = 0.70f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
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
                    label = { Text("Catatan Tindak Lanjut Owner", color = WarmCream.copy(alpha = 0.70f)) },
                    placeholder = { Text("Contoh: Segera PO 20 pcs minggu ini", color = WarmCream.copy(alpha = 0.40f)) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedBorderColor = CrimsonRed,
                        unfocusedBorderColor = WarmCream.copy(alpha = 0.20f),
                        cursorColor = CrimsonRed
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { insightToDelete = selectedInsight },
                        enabled = !s.isSubmitting,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorBrightRed),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ErrorBrightRed.copy(alpha = 0.50f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            if (editTitle.isNotBlank()) {
                                vm.save(selectedInsight, editTitle, editNote)
                            }
                        },
                        enabled = !s.isSubmitting && editTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = WarmCream),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        if (s.isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = WarmCream, strokeWidth = 2.dp)
                        } else {
                            Icon(imageVector = Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Catatan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    // Dialog Konfirmasi Hapus Insight
    if (insightToDelete != null) {
        AlertDialog(
            onDismissRequest = { insightToDelete = null },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Hapus Analisis AI?", fontWeight = FontWeight.Bold, color = WarmCream, fontSize = 16.sp)
            },
            text = {
                Text(
                    text = "Laporan \"${insightToDelete?.effectiveTitle}\" akan dihapus permanen dari riwayat.",
                    color = WarmCream.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        insightToDelete?.let { vm.delete(it) }
                        insightToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorBrightRed, contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { insightToDelete = null }) {
                    Text("Batal", color = WarmCream.copy(alpha = 0.70f))
                }
            }
        )
    }
}

@Composable
private fun AiChoicePill(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) activeColor else WarmCream.copy(alpha = 0.06f))
            .border(
                1.dp,
                if (selected) activeColor.copy(alpha = 0.85f) else WarmCream.copy(alpha = 0.15f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) WarmCream else WarmCream.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun AiInsightCard(
    item: AiInsight,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCream.copy(alpha = 0.06f))
            .border(
                1.dp,
                Brush.linearGradient(listOf(WarmCream.copy(alpha = 0.20f), Color.Transparent)),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CrimsonRed.copy(alpha = 0.16f))
                        .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = formatInsightTypeLabel(item.tipeInsight),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonRed
                    )
                }

                if (item.effectiveCreatedAt.isNotBlank()) {
                    Text(
                        text = DateFormatter.formatIsoToIndonesian(item.effectiveCreatedAt),
                        fontSize = 11.sp,
                        color = WarmCream.copy(alpha = 0.55f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.effectiveTitle.ifBlank { "Analisis WearIQ AI" },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = WarmCream
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.effectiveSummary.ifBlank { "Ketuk untuk melihat hasil analisis lengkap." },
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = WarmCream.copy(alpha = 0.78f),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            if (!item.catatanOwner.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.StickyNote2,
                        contentDescription = null,
                        tint = SuccessEmerald,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = item.catatanOwner,
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = SuccessEmerald,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.aiModelUsed?.let { "Model: $it" } ?: "WearIQ AI",
                    fontSize = 11.sp,
                    color = WarmCream.copy(alpha = 0.50f)
                )

                Text(
                    text = "Baca Selengkapnya →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CrimsonRed
                )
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
