package com.example.finalproject.ui.screens.receipt

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.example.finalproject.R
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.ui.components.AmbientBackground
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ScenicVariant
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.UixiqbalScenicHeader
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.components.bouncePress
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface
import com.example.finalproject.utils.DateFormatter
import com.example.finalproject.utils.FileStorageHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.DecimalFormat

private val ReceiptPaperColor = Color(0xFFF6F2EA)
private val ReceiptEmerald = Color(0xFF0F8B5F)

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

    var paperVisible by remember(transaction.id, transaction.invoiceNumber) { mutableStateOf(false) }
    var pdfSavedFeedback by remember { mutableStateOf(false) }
    var txtSavedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(transaction.id, transaction.invoiceNumber) {
        paperVisible = true
    }

    LaunchedEffect(pdfSavedFeedback) {
        if (pdfSavedFeedback) {
            delay(2000)
            pdfSavedFeedback = false
        }
    }

    LaunchedEffect(txtSavedFeedback) {
        if (txtSavedFeedback) {
            delay(2000)
            txtSavedFeedback = false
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
                        height = 240.dp,
                        showMoon = false,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                    ) {
                        // Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                onClick = onBack
                            )

                            Text(
                                text = "Struk Pembelian Digital",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                            )

                            GlassIconButton(
                                icon = Icons.Rounded.Folder,
                                contentDescription = "Arsip Struk",
                                onClick = { isArchiveDialogOpen = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // ================= KARTU STRUK THERMAL MODERN (ANIMASI TERCETAK) =================
                        AnimatedVisibility(
                            visible = paperVisible,
                            enter = slideInVertically(
                                initialOffsetY = { it / 6 },
                                animationSpec = spring(
                                    dampingRatio = 0.82f,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) + fadeIn(tween(320)) + scaleIn(
                                initialScale = 0.97f,
                                animationSpec = tween(320)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(ReceiptPaperColor)
                                    .border(1.dp, FrostedBorderTop, RoundedCornerShape(22.dp))
                                    .padding(22.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Animasi Centang Transaksi Berhasil
                                    AnimatedReceiptCheckmarkSeal()

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "Transaksi Berhasil",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ReceiptEmerald
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Image(
                                        painter = painterResource(id = R.drawable.weariq_logo_mark),
                                        contentDescription = null,
                                        modifier = Modifier.size(42.dp)
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "WEARIQ BOUTIQUE",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TwilightNavy,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "Fashion & Apparel Point of Sale",
                                        fontSize = 11.sp,
                                        color = TwilightNavy.copy(alpha = 0.65f)
                                    )
                                    Text(
                                        text = "Jl. Busana Trendi No. 27, Indonesia",
                                        fontSize = 10.sp,
                                        color = TwilightNavy.copy(alpha = 0.50f)
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))
                                    DashedDivider()
                                    Spacer(modifier = Modifier.height(14.dp))

                                    ReceiptRow("No. Invoice", transaction.invoiceNumber)
                                    ReceiptRow("Tanggal", DateFormatter.formatIsoToIndonesian(transaction.createdAt))
                                    ReceiptRow("Kasir", transaction.cashierName ?: "Kasir Toko")
                                    ReceiptRow("Pelanggan", transaction.customerName ?: "Pelanggan Umum")

                                    Spacer(modifier = Modifier.height(14.dp))
                                    DashedDivider()
                                    Spacer(modifier = Modifier.height(14.dp))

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
                                                        color = TwilightNavy
                                                    )
                                                    Text(
                                                        text = "${item.quantity} x ${formatRupiah(item.unitPrice)}",
                                                        fontSize = 11.sp,
                                                        color = TwilightNavy.copy(alpha = 0.60f)
                                                    )
                                                }
                                                Text(
                                                    text = formatRupiah(item.subtotal),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TwilightNavy
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    DashedDivider()
                                    Spacer(modifier = Modifier.height(14.dp))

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

                                    Text(
                                        text = "Terima kasih atas kunjungan Anda!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TwilightNavy
                                    )
                                    Text(
                                        text = "Barang yang sudah dibeli tidak dapat ditukar tanpa struk asli.",
                                        fontSize = 10.sp,
                                        color = TwilightNavy.copy(alpha = 0.55f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // ================= AKSI PENYIMPANAN BERKAS LOKAL =================
                        Text(
                            text = "Simpan Struk ke Penyimpanan Perangkat",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val pdfInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    val lines = buildPdfReceiptLines(transaction)
                                    val file = FileStorageHelper.saveSimplePdfReceipt(
                                        context = context,
                                        fileName = transaction.invoiceNumber,
                                        lines = lines
                                    )
                                    pdfSavedFeedback = true
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Struk PDF berhasil disimpan di: ${file.name}")
                                    }
                                },
                                interactionSource = pdfInteraction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .bouncePress(pdfInteraction, pressScale = 0.94f)
                                    .border(
                                        1.dp,
                                        if (pdfSavedFeedback) SageMint.copy(alpha = 0.65f) else FrostedBorderBottom,
                                        RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (pdfSavedFeedback) SageMint.copy(alpha = 0.16f) else FrostedGlassFill,
                                    contentColor = TextPrimary
                                )
                            ) {
                                AnimatedContent(
                                    targetState = pdfSavedFeedback,
                                    transitionSpec = {
                                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f))
                                            .togetherWith(fadeOut(tween(140)))
                                    },
                                    label = "pdfSaveFeedback"
                                ) { isSaved ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.CheckCircle else Icons.Rounded.PictureAsPdf,
                                            contentDescription = null,
                                            tint = if (isSaved) SageMint else SunsetCoral,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isSaved) "Tersimpan" else "Simpan PDF",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            val txtInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    val content = buildTextReceiptContent(transaction)
                                    val file = FileStorageHelper.saveTxtReceipt(
                                        context = context,
                                        fileName = transaction.invoiceNumber,
                                        textContent = content
                                    )
                                    txtSavedFeedback = true
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Struk TXT berhasil disimpan di: ${file.name}")
                                    }
                                },
                                interactionSource = txtInteraction,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .bouncePress(txtInteraction, pressScale = 0.94f)
                                    .border(
                                        1.dp,
                                        if (txtSavedFeedback) SageMint.copy(alpha = 0.65f) else FrostedBorderBottom,
                                        RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (txtSavedFeedback) SageMint.copy(alpha = 0.16f) else FrostedGlassFill,
                                    contentColor = TextPrimary
                                )
                            ) {
                                AnimatedContent(
                                    targetState = txtSavedFeedback,
                                    transitionSpec = {
                                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f))
                                            .togetherWith(fadeOut(tween(140)))
                                    },
                                    label = "txtSaveFeedback"
                                ) { isSaved ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.CheckCircle else Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = if (isSaved) SageMint else SkyAzure,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isSaved) "Tersimpan" else "Simpan TXT",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        ShimmerCtaButton(
                            text = "Selesai & Transaksi Baru",
                            icon = Icons.Rounded.CheckCircle,
                            onClick = onBack
                        )

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    }

    // Dialog Arsip Struk Tersimpan di filesDir
    if (isArchiveDialogOpen) {
        val savedFiles = remember { FileStorageHelper.listSavedReceipts(context) }

        AlertDialog(
            onDismissRequest = { isArchiveDialogOpen = false },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Rounded.Folder, contentDescription = null, tint = SkyAzure, modifier = Modifier.size(20.dp))
                    Text("Arsip Struk Lokal", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 17.sp)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Berkas struk yang tersimpan di internal storage (${savedFiles.size} berkas):",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (savedFiles.isEmpty()) {
                        Text(
                            text = "Belum ada struk yang disimpan ke perangkat.",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    } else {
                        savedFiles.forEach { file ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(FrostedGlassFill)
                                    .border(1.dp, FrostedBorderBottom, RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedArchiveFile = file
                                        archiveFileContent = FileStorageHelper.readTxtReceipt(file)
                                    }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(file.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 12.sp)
                                        Text("${file.length()} bytes", color = TextMuted, fontSize = 10.sp)
                                    }
                                    Text("Buka", color = SunsetCoral, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isArchiveDialogOpen = false }) {
                    Text("Tutup", color = TextPrimary)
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
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = selectedArchiveFile?.name.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(FrostedGlassFill)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = archiveFileContent.orEmpty(),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextPrimary,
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
                    Text("Tutup", color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun AnimatedReceiptCheckmarkSeal() {
    val ringScale = remember { Animatable(0.4f) }
    val checkProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(180)
        ringScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.55f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360)
        )
    }

    Box(
        modifier = Modifier
            .size(56.dp)
            .scale(ringScale.value),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 3.5.dp.toPx()
            drawCircle(
                color = ReceiptEmerald.copy(alpha = 0.14f),
                radius = size.minDimension / 2f
            )
            drawCircle(
                color = ReceiptEmerald,
                radius = size.minDimension / 2f - strokePx / 2f,
                style = Stroke(width = strokePx)
            )

            val p = checkProgress.value
            if (p > 0f) {
                val w = size.width
                val h = size.height
                val p1x = w * 0.29f
                val p1y = h * 0.52f
                val p2x = w * 0.44f
                val p2y = h * 0.67f
                val p3x = w * 0.72f
                val p3y = h * 0.36f

                val path = Path().apply {
                    moveTo(p1x, p1y)
                    if (p <= 0.4f) {
                        val t = p / 0.4f
                        lineTo(p1x + (p2x - p1x) * t, p1y + (p2y - p1y) * t)
                    } else {
                        lineTo(p2x, p2y)
                        val t = (p - 0.4f) / 0.6f
                        lineTo(p2x + (p3x - p2x) * t, p2y + (p3y - p2y) * t)
                    }
                }
                drawPath(
                    path = path,
                    color = ReceiptEmerald,
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isBold) 13.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = TwilightNavy.copy(alpha = 0.75f)
        )
        Text(
            text = value,
            fontSize = if (isBold) 14.sp else 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = if (isHighlight) ReceiptEmerald else TwilightNavy
        )
    }
}

@Composable
private fun DashedDivider() {
    Text(
        text = "- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
        color = TwilightNavy.copy(alpha = 0.25f),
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
    list.add("Waktu   : ${DateFormatter.formatIsoToIndonesian(tx.createdAt)}")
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
        appendLine("Waktu   : ${DateFormatter.formatIsoToIndonesian(tx.createdAt)}")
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
