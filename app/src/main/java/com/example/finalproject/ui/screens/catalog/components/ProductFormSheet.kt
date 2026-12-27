package com.example.finalproject.ui.screens.catalog.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.finalproject.data.model.Category
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface
import com.example.finalproject.utils.ThousandSeparatorVisualTransformation
import java.io.File
import java.text.DecimalFormat
import kotlin.math.roundToInt

private val AVAILABLE_SIZES = listOf("XS", "S", "M", "L", "XL", "XXL")
private val STEP_TITLES = listOf("Foto & Info", "Varian", "Harga & Stok")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormSheet(
    sheetState: SheetState,
    categories: List<Category>,
    editingProduct: ProductVariant?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (product: ProductVariant, imageUri: Uri?, context: android.content.Context) -> Unit
) {
    val context = LocalContext.current
    val isEdit = editingProduct != null

    var currentStep by remember(editingProduct) { mutableIntStateOf(0) }
    var name by remember(editingProduct) { mutableStateOf(editingProduct?.name.orEmpty()) }
    var sku by remember(editingProduct) { mutableStateOf(editingProduct?.sku.orEmpty()) }
    var selectedCategoryId by remember(editingProduct, categories) {
        mutableStateOf(
            editingProduct?.categoryId
                ?: editingProduct?.productId
                ?: categories.firstOrNull()?.id.orEmpty()
        )
    }
    var selectedSize by remember(editingProduct) { mutableStateOf(editingProduct?.size ?: "M") }
    var color by remember(editingProduct) { mutableStateOf(editingProduct?.color.orEmpty()) }
    var costPriceText by remember(editingProduct) {
        mutableStateOf(editingProduct?.costPrice?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var priceText by remember(editingProduct) {
        mutableStateOf(editingProduct?.price?.takeIf { it > 0 }?.toLong()?.toString().orEmpty())
    }
    var stockText by remember(editingProduct) {
        mutableStateOf(editingProduct?.stock?.toString() ?: "10")
    }
    var minStockText by remember(editingProduct) {
        mutableStateOf(editingProduct?.minStock?.toString() ?: "5")
    }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var localImagePath by remember(editingProduct) { mutableStateOf(editingProduct?.imageUrl) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            localImagePath = null
        }
    }

    val uniqueCategories = remember(categories, selectedCategoryId) {
        categories
            .groupBy { it.name.trim().lowercase() }
            .values
            .map { group -> group.firstOrNull { it.id == selectedCategoryId } ?: group.first() }
    }

    val costVal = costPriceText.toDoubleOrNull() ?: 0.0
    val priceVal = priceText.toDoubleOrNull() ?: 0.0

    fun validateAndAdvance(): Boolean {
        return when (currentStep) {
            0 -> {
                when {
                    name.isBlank() -> {
                        validationError = "Nama produk busana wajib diisi."
                        false
                    }
                    selectedCategoryId.isBlank() -> {
                        validationError = "Pilih salah satu kategori busana terlebih dahulu."
                        false
                    }
                    else -> {
                        validationError = null
                        true
                    }
                }
            }
            1 -> {
                when {
                    sku.isBlank() -> {
                        validationError = "Kode SKU wajib diisi."
                        false
                    }
                    color.isBlank() -> {
                        validationError = "Warna pakaian wajib diisi."
                        false
                    }
                    else -> {
                        validationError = null
                        true
                    }
                }
            }
            else -> true
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TwilightSurface,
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
            // ================= HEADER =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEdit) "Edit Varian Busana" else "Tambah Varian Baru",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Langkah ${currentStep + 1} dari 3 • ${STEP_TITLES[currentStep]}",
                        fontSize = 12.sp,
                        color = SunsetPeach,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Tutup",
                    onClick = onDismiss,
                    size = 40.dp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ================= 3-STEP INDICATOR =================
            FormStepIndicator(
                steps = STEP_TITLES,
                currentStep = currentStep,
                onStepSelected = { target ->
                    if (target < currentStep || validateAndAdvance()) {
                        validationError = null
                        currentStep = target
                    }
                }
            )

            Spacer(modifier = Modifier.height(22.dp))

            // ================= STEP BODY (ANIMATED) =================
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(220)))
                        .togetherWith(
                            slideOutHorizontally(tween(220)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(160))
                        )
                },
                label = "productFormStep"
            ) { step ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (step) {
                        // -------- LANGKAH 1: FOTO & INFO --------
                        0 -> {
                            Text(
                                text = "Foto Produk Lokal (JPG/PNG)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(172.dp)
                                    .bounceClick(pressScale = 0.98f) {
                                        imagePickerLauncher.launch("image/*")
                                    }
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(FrostedGlassFill),
                                contentAlignment = Alignment.Center
                            ) {
                                val imageModel = selectedImageUri ?: localImagePath?.let { File(it) }

                                if (imageModel != null) {
                                    AsyncImage(
                                        model = imageModel,
                                        contentDescription = "Foto Produk",
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clip(RoundedCornerShape(22.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(12.dp)
                                            .clip(CircleShape)
                                            .background(TwilightNavy.copy(alpha = 0.85f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Ganti Foto",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(SkyAzure.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                                contentDescription = null,
                                                tint = SkyAzure,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "Ketuk untuk pilih foto dari galeri",
                                            fontSize = 12.sp,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Opsional • disimpan lokal di perangkat",
                                            fontSize = 10.sp,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            FormTextField(
                                value = name,
                                onValueChange = {
                                    name = it
                                    validationError = null
                                },
                                label = "Nama Produk Busana",
                                placeholder = "Misal: Kemeja Linen Kerah Shanghai",
                                leadingIcon = Icons.Rounded.Sell,
                                focusAccentColor = SkyAzure
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "Pilih Kategori",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uniqueCategories.forEach { cat ->
                                    val isSelected = cat.id == selectedCategoryId
                                    val chipBgStart by animateColorAsState(
                                        targetValue = if (isSelected) SunsetCoral.copy(alpha = 0.88f) else FrostedGlassFill,
                                        animationSpec = tween(180),
                                        label = "catChipStart"
                                    )
                                    val chipBgEnd by animateColorAsState(
                                        targetValue = if (isSelected) SunsetPeach.copy(alpha = 0.78f) else FrostedGlassFill,
                                        animationSpec = tween(180),
                                        label = "catChipEnd"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .bounceClick(pressScale = 0.94f) {
                                                selectedCategoryId = cat.id
                                                validationError = null
                                            }
                                            .clip(CircleShape)
                                            .background(Brush.horizontalGradient(listOf(chipBgStart, chipBgEnd)))
                                            .padding(horizontal = 15.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = cat.name,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) TextPrimary else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        // -------- LANGKAH 2: VARIAN --------
                        1 -> {
                            FormTextField(
                                value = sku,
                                onValueChange = {
                                    sku = it.uppercase()
                                    validationError = null
                                },
                                label = "Kode SKU",
                                placeholder = "Misal: KMN-LNN-WHT-M",
                                leadingIcon = Icons.Rounded.Numbers,
                                focusAccentColor = SkyAzure
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Pilih Ukuran (Size)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AVAILABLE_SIZES.forEach { sizeOption ->
                                    val isSelected = sizeOption == selectedSize
                                    val startColor by animateColorAsState(
                                        targetValue = if (isSelected) SunsetCoral else FrostedGlassFill,
                                        animationSpec = tween(180),
                                        label = "sizeBgStart"
                                    )
                                    val endColor by animateColorAsState(
                                        targetValue = if (isSelected) SunsetPeach else FrostedGlassFill,
                                        animationSpec = tween(180),
                                        label = "sizeBgEnd"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .bounceClick(pressScale = 0.92f) { selectedSize = sizeOption }
                                            .clip(CircleShape)
                                            .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                                            .padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = sizeOption,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) TextPrimary else TextSecondary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            FormTextField(
                                value = color,
                                onValueChange = {
                                    color = it
                                    validationError = null
                                },
                                label = "Warna Pakaian",
                                placeholder = "Misal: Putih Bersih / Navy",
                                leadingIcon = Icons.Rounded.FormatColorFill,
                                focusAccentColor = SkyAzure
                            )
                        }

                        // -------- LANGKAH 3: HARGA & STOK --------
                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FormTextField(
                                    modifier = Modifier.weight(1f),
                                    value = costPriceText,
                                    onValueChange = { costPriceText = it.filter { ch -> ch.isDigit() } },
                                    label = "Harga Modal (Rp)",
                                    placeholder = "45000",
                                    leadingIcon = Icons.Rounded.Payments,
                                    keyboardType = KeyboardType.Number,
                                    visualTransformation = ThousandSeparatorVisualTransformation(),
                                    focusAccentColor = SunsetPeach
                                )

                                FormTextField(
                                    modifier = Modifier.weight(1f),
                                    value = priceText,
                                    onValueChange = {
                                        priceText = it.filter { ch -> ch.isDigit() }
                                        validationError = null
                                    },
                                    label = "Harga Jual (Rp)",
                                    placeholder = "89000",
                                    leadingIcon = Icons.Rounded.Payments,
                                    keyboardType = KeyboardType.Number,
                                    visualTransformation = ThousandSeparatorVisualTransformation(),
                                    focusAccentColor = SunsetPeach
                                )
                            }

                            val showMarginPreview = costVal > 0.0 && priceVal > 0.0
                            AnimatedVisibility(
                                visible = showMarginPreview,
                                enter = expandVertically(animationSpec = tween(220)) + fadeIn(tween(220)),
                                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(tween(180))
                            ) {
                                val profitRaw = (priceVal - costVal).roundToInt()
                                val marginRaw = ((priceVal - costVal) / priceVal * 100.0).roundToInt()
                                val animatedProfit by animateIntAsState(
                                    targetValue = profitRaw,
                                    animationSpec = tween(220),
                                    label = "animatedProfit"
                                )
                                val animatedMargin by animateIntAsState(
                                    targetValue = marginRaw,
                                    animationSpec = tween(220),
                                    label = "animatedMargin"
                                )
                                val semanticColor by animateColorAsState(
                                    targetValue = when {
                                        priceVal > costVal -> SageMint
                                        priceVal == costVal -> AmberGold
                                        else -> CoralRose
                                    },
                                    animationSpec = tween(200),
                                    label = "marginSemanticColor"
                                )
                                val previewIcon = when {
                                    priceVal > costVal -> Icons.AutoMirrored.Rounded.TrendingUp
                                    priceVal == costVal -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.WarningAmber
                                }

                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(semanticColor.copy(alpha = 0.14f))
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = previewIcon,
                                                        contentDescription = null,
                                                        tint = semanticColor,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Estimasi Laba/pcs",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Text(
                                                    text = "${formatSignedRupiah(animatedProfit)} • $animatedMargin%",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = semanticColor
                                                )
                                            }
                                            if (priceVal < costVal) {
                                                Text(
                                                    text = "Harga jual di bawah modal",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = CoralRose
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FormTextField(
                                    modifier = Modifier.weight(1f),
                                    value = stockText,
                                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                                    label = if (isEdit) "Stok Saat Ini" else "Stok Awal",
                                    placeholder = "15",
                                    leadingIcon = Icons.Rounded.Inventory,
                                    keyboardType = KeyboardType.Number,
                                    focusAccentColor = SageMint
                                )

                                FormTextField(
                                    modifier = Modifier.weight(1f),
                                    value = minStockText,
                                    onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                                    label = "Batas Minimum",
                                    placeholder = "5",
                                    leadingIcon = Icons.Rounded.WarningAmber,
                                    keyboardType = KeyboardType.Number,
                                    focusAccentColor = AmberGold
                                )
                            }
                        }
                    }
                }
            }

            if (validationError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = validationError.orEmpty(),
                    fontSize = 12.sp,
                    color = CoralRose,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ================= FOOTER NAVIGATION =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .bounceClick(enabled = !isSubmitting, pressScale = 0.94f) {
                                validationError = null
                                currentStep -= 1
                            }
                            .clip(CircleShape)
                            .background(FrostedGlassFill)
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Kembali",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                }

                if (currentStep < 2) {
                    ShimmerCtaButton(
                        text = "Lanjut",
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = {
                            if (validateAndAdvance()) {
                                currentStep += 1
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    ShimmerCtaButton(
                        text = if (isEdit) "Simpan Perubahan" else "Tambahkan ke Katalog",
                        loadingText = "Menyimpan Varian...",
                        isLoading = isSubmitting,
                        enabled = !isSubmitting,
                        onClick = {
                            if (name.isBlank() || sku.isBlank() || color.isBlank() || priceText.isBlank()) {
                                validationError = "Harap lengkapi Nama, SKU, Warna, dan Harga Jual."
                                return@ShimmerCtaButton
                            }
                            if (selectedCategoryId.isBlank()) {
                                validationError = "Pilih salah satu kategori busana terlebih dahulu."
                                return@ShimmerCtaButton
                            }

                            validationError = null
                            val product = ProductVariant(
                                id = editingProduct?.id.orEmpty(),
                                productId = selectedCategoryId,
                                categoryId = selectedCategoryId,
                                sku = sku.trim(),
                                name = name.trim(),
                                size = selectedSize,
                                color = color.trim(),
                                price = priceVal,
                                costPrice = costVal,
                                stock = stockText.toIntOrNull() ?: 0,
                                minStock = minStockText.toIntOrNull() ?: 5,
                                imageUrl = localImagePath
                            )
                            onSave(product, selectedImageUri, context)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FormStepIndicator(
    steps: List<String>,
    currentStep: Int,
    onStepSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, title ->
            val isCompleted = index < currentStep
            val isActive = index == currentStep
            val bgColor by animateColorAsState(
                targetValue = when {
                    isActive -> SunsetCoral.copy(alpha = 0.22f)
                    isCompleted -> SageMint.copy(alpha = 0.16f)
                    else -> Color(0x14FFFFFF)
                },
                animationSpec = tween(200),
                label = "stepBg_$index"
            )
            val accentColor = when {
                isActive -> SunsetPeach
                isCompleted -> SageMint
                else -> TextMuted
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressScale = 0.96f) { onStepSelected(index) }
                    .clip(CircleShape)
                    .background(bgColor)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isActive -> SunsetCoral
                                isCompleted -> SageMint
                                else -> Color(0x28FFFFFF)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = TwilightNavy,
                            modifier = Modifier.size(12.dp)
                        )
                    } else {
                        Text(
                            text = "${index + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) TextPrimary else TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = title,
                    fontSize = 10.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = accentColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    focusAccentColor: Color = SunsetPeach
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) focusAccentColor else Color.Transparent,
        animationSpec = tween(200),
        label = "formBorderColor"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) FrostedGlassFill else Color(0x16FFFFFF),
        animationSpec = tween(200),
        label = "formContainerColor"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isFocused) focusAccentColor else TextSecondary,
        animationSpec = tween(200),
        label = "formIconTint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isFocused) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "formIconScale"
    )

    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isFocused) focusAccentColor else TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = placeholder,
                    color = TextMuted,
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(iconScale)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = containerColor,
                unfocusedContainerColor = containerColor,
                focusedBorderColor = borderColor,
                unfocusedBorderColor = FrostedBorderBottom,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = focusAccentColor
            )
        )
    }
}

private fun formatSignedRupiah(amount: Int): String {
    val formatter = DecimalFormat("#,###")
    val absFormatted = formatter.format(kotlin.math.abs(amount)).replace(',', '.')
    return if (amount < 0) "-Rp $absFormatted" else "+Rp $absFormatted"
}
