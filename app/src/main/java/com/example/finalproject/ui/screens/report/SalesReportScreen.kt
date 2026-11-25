package com.example.finalproject.ui.screens.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.data.model.LocalCsvReportFile
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.screens.report.components.CsvTableViewerSheet
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.DeepRedContainer
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.MutedCream
import com.example.finalproject.ui.theme.SoftCream
import com.example.finalproject.ui.theme.WarmCream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PERIOD_OPTIONS = listOf(
    "ALL" to "Semua",
    "TODAY" to "Hari Ini",
    "7D" to "7 Hari",
    "30D" to "30 Hari"
)

@Composable
fun SalesReportScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SalesReportViewModel = viewModel(
        factory = SalesReportViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var fileToDelete by remember { mutableStateOf<LocalCsvReportFile?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadSavedReports()
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SalesReportUiEvent.ShowSnackbar -> {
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
        contentWindowInsets = WindowInsets(0),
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
                    // ================= 1. TOP BAR =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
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
                                    text = "Arsip Laporan Lokal (CSV)",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Ekspor & baca tabel penjualan internal",
                                    fontSize = 12.sp,
                                    color = SoftCream.copy(alpha = 0.70f)
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.loadSavedReports() },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WarmCream.copy(alpha = 0.08f))
                                .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang Arsip",
                                tint = WarmCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // ================= 2. ERROR BANNER (JIKA ADA) =================
                    AnimatedVisibility(visible = uiState.errorMessage != null) {
                        uiState.errorMessage?.let { errText ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DeepRedContainer.copy(alpha = 0.75f))
                                    .border(1.dp, ErrorBrightRed.copy(alpha = 0.50f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = errText,
                                        color = WarmCream,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.clearError() },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Tutup Error",
                                            tint = WarmCream,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // ================= 3. PANEL EKSPOR LAPORAN BARU (GLASSCARD) =================
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CrimsonRed.copy(alpha = 0.16f))
                                        .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Assessment,
                                        contentDescription = null,
                                        tint = CrimsonRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = "Ekspor Laporan Penjualan",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmCream
                                    )
                                    Text(
                                        text = "Pilih periode lalu simpan ke arsip CSV perangkat",
                                        fontSize = 11.sp,
                                        color = SoftCream.copy(alpha = 0.75f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Chips Periode
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(PERIOD_OPTIONS) { (code, label) ->
                                    val isSelected = uiState.selectedPeriod == code
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) CrimsonRed
                                                else WarmCream.copy(alpha = 0.07f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) CrimsonRed else WarmCream.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable(enabled = !uiState.isExporting) {
                                                viewModel.selectPeriod(code)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) WarmCream else SoftCream
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val buttonContainerColor = if (uiState.isExporting) {
                                DeepRedContainer
                            } else {
                                CrimsonRed
                            }

                            Button(
                                onClick = { viewModel.exportSalesReport(uiState.selectedPeriod) },
                                enabled = !uiState.isExporting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = buttonContainerColor,
                                    contentColor = WarmCream,
                                    disabledContainerColor = DeepRedContainer,
                                    disabledContentColor = WarmCream.copy(alpha = 0.85f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                if (uiState.isExporting) {
                                    CircularProgressIndicator(
                                        color = WarmCream,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Mengekspor Laporan CSV...",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.FileDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Ekspor Laporan CSV",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // ================= 4. HEADER DAFTAR ARSIP LOKAL =================
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Berkas CSV Tersimpan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Text(
                            text = "${uiState.savedReports.size} file",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SoftCream.copy(alpha = 0.70f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // ================= 5. DAFTAR ARSIP FILE CSV LOKAL =================
                    when {
                        uiState.isLoadingFiles && uiState.savedReports.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = CrimsonRed)
                            }
                        }

                        uiState.savedReports.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(WarmCream.copy(alpha = 0.08f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.FolderOpen,
                                                contentDescription = null,
                                                tint = SoftCream.copy(alpha = 0.75f),
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "Belum Ada Arsip Laporan",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmCream
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Pilih periode di atas lalu tekan \"Ekspor Laporan CSV\" untuk menyimpan laporan ke perangkat.",
                                            fontSize = 12.sp,
                                            color = SoftCream.copy(alpha = 0.70f),
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 2.dp,
                                    bottom = 28.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.savedReports, key = { it.filePath }) { reportFile ->
                                    CsvArchiveFileCard(
                                        file = reportFile,
                                        isReading = uiState.isReadingFile,
                                        onOpen = { viewModel.openReport(reportFile) },
                                        onDelete = { fileToDelete = reportFile }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ================= CSV TABLE VIEWER SHEET =================
    uiState.openedReport?.let { parsed ->
        CsvTableViewerSheet(
            report = parsed,
            onDismiss = { viewModel.closeOpenedReport() }
        )
    }

    // ================= DIALOG KONFIRMASI HAPUS CSV =================
    fileToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            containerColor = DarkNavyContainerHigh,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = ErrorBrightRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Hapus Arsip CSV?",
                        fontWeight = FontWeight.Bold,
                        color = WarmCream,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Text(
                    text = "Berkas lokal ${target.fileName} akan dihapus permanen dari penyimpanan perangkat. Data transaksi di server tetap aman.",
                    color = SoftCream,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteReport(target)
                        fileToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorBrightRed,
                        contentColor = WarmCream
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Hapus File", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) {
                    Text("Batal", color = SoftCream)
                }
            }
        )
    }
}

@Composable
private fun CsvArchiveFileCard(
    file: LocalCsvReportFile,
    isReading: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val formattedDate = remember(file.lastModifiedMillis) {
        SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
            .format(Date(file.lastModifiedMillis))
    }
    val formattedSize = remember(file.fileSizeBytes) {
        if (file.fileSizeBytes < 1024L) {
            "${file.fileSizeBytes} B"
        } else {
            String.format(Locale.US, "%.1f KB", file.fileSizeBytes / 1024.0)
        }
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isReading, onClick = onOpen),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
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
                            .background(WarmCream.copy(alpha = 0.09f))
                            .border(1.dp, WarmCream.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = WarmCream,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Column {
                        Text(
                            text = file.fileName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = formattedDate,
                            fontSize = 11.sp,
                            color = SoftCream.copy(alpha = 0.70f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${file.rowCount} baris transaksi • $formattedSize",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MutedCream
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ErrorBrightRed.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Hapus Arsip",
                        tint = ErrorBrightRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CrimsonRed.copy(alpha = 0.15f))
                    .border(1.dp, CrimsonRed.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .clickable(enabled = !isReading, onClick = onOpen),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TableChart,
                        contentDescription = null,
                        tint = CrimsonRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isReading) "Membaca Tabel..." else "Lihat Tabel",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrimsonRed
                    )
                }
            }
        }
    }
}
