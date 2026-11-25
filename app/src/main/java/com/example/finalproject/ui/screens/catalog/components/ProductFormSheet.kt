package com.example.finalproject.ui.screens.catalog.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.Inventory
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.finalproject.data.model.Category
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.WarmCream
import java.io.File

private val AVAILABLE_SIZES = listOf("XS", "S", "M", "L", "XL", "XXL")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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

    var name by remember(editingProduct) { mutableStateOf(editingProduct?.name.orEmpty()) }
    var sku by remember(editingProduct) { mutableStateOf(editingProduct?.sku.orEmpty()) }
    var selectedCategoryId by remember(editingProduct, categories) {
        mutableStateOf(editingProduct?.categoryId ?: editingProduct?.productId ?: categories.firstOrNull()?.id.orEmpty())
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkNavyBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 44.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(WarmCream.copy(alpha = 0.25f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header Form dengan tombol Back (Icons.AutoMirrored.Rounded.ArrowBack)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmCream.copy(alpha = 0.08f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = WarmCream,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEdit) "Edit Varian Pakaian" else "Tambah Varian Baru",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                    Text(
                        text = "Kelola detail produk, harga, dan foto katalog.",
                        fontSize = 12.sp,
                        color = WarmCream.copy(alpha = 0.65f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Area Foto Produk
            Text(
                text = "Foto Katalog Pakaian",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCream
            )
            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DarkNavyContainerHigh.copy(alpha = 0.60f))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(WarmCream.copy(alpha = 0.25f), Color.Transparent)
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                val imageModel = selectedImageUri ?: localImagePath?.let { File(it) }

                if (imageModel != null) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = "Foto Produk",
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkNavyBackground.copy(alpha = 0.85f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Ganti Foto",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WarmCream
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WarmCream.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = WarmCream.copy(alpha = 0.85f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ketuk untuk pilih foto dari galeri",
                            fontSize = 12.sp,
                            color = WarmCream.copy(alpha = 0.75f),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Disimpan ke penyimpanan internal perangkat",
                            fontSize = 10.sp,
                            color = WarmCream.copy(alpha = 0.45f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dropdown / Chips Kategori
            Text(
                text = "Pilih Kategori",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCream
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat.id == selectedCategoryId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) WarmCream else WarmCream.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) WarmCream else WarmCream.copy(alpha = 0.15f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategoryId = cat.id }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat.name,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DarkNavyBackground else WarmCream
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nama Produk
            FormTextField(
                value = name,
                onValueChange = { name = it },
                label = "Nama Produk Busana",
                placeholder = "Misal: Kemeja Linen Kerah Shanghai",
                leadingIcon = Icons.Rounded.Sell
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Kode SKU
            FormTextField(
                value = sku,
                onValueChange = { sku = it.uppercase() },
                label = "Kode SKU",
                placeholder = "Misal: KMN-LNN-WHT-M",
                leadingIcon = Icons.Rounded.Numbers
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pilihan Ukuran (Chips)
            Text(
                text = "Pilih Ukuran (Size)",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCream
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AVAILABLE_SIZES.forEach { sizeOption ->
                    val isSelected = sizeOption == selectedSize
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) CrimsonRed else WarmCream.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) CrimsonRed else WarmCream.copy(alpha = 0.15f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedSize = sizeOption }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sizeOption,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Warna
            FormTextField(
                value = color,
                onValueChange = { color = it },
                label = "Warna Pakaian",
                placeholder = "Misal: Putih Bersih / Navy",
                leadingIcon = Icons.Rounded.FormatColorFill
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Baris Harga: Modal & Jual
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = costPriceText,
                    onValueChange = { costPriceText = it.filter { ch -> ch.isDigit() } },
                    label = "Harga Modal (Rp)",
                    placeholder = "120000",
                    leadingIcon = Icons.Rounded.Payments,
                    keyboardType = KeyboardType.Number,
                    visualTransformation = com.example.finalproject.utils.ThousandSeparatorVisualTransformation()
                )

                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = "Harga Jual (Rp)",
                    placeholder = "185000",
                    leadingIcon = Icons.Rounded.Payments,
                    keyboardType = KeyboardType.Number,
                    visualTransformation = com.example.finalproject.utils.ThousandSeparatorVisualTransformation()
                )
            }

            // Warning jika harga jual < harga modal
            val costVal = costPriceText.toDoubleOrNull() ?: 0.0
            val priceVal = priceText.toDoubleOrNull() ?: 0.0
            if (costVal > 0 && priceVal > 0 && priceVal < costVal) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = ErrorBrightRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Peringatan: Harga jual lebih rendah dari harga modal!",
                        fontSize = 11.sp,
                        color = ErrorBrightRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Baris Stok: Stok Awal & Batas Minimum
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                    label = "Stok Awal",
                    placeholder = "15",
                    leadingIcon = Icons.Rounded.Inventory,
                    keyboardType = KeyboardType.Number
                )

                FormTextField(
                    modifier = Modifier.weight(1f),
                    value = minStockText,
                    onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                    label = "Batas Minimum",
                    placeholder = "5",
                    leadingIcon = Icons.Rounded.WarningAmber,
                    keyboardType = KeyboardType.Number
                )
            }

            // Pesan Error Validasi
            if (validationError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = validationError.orEmpty(),
                    fontSize = 12.sp,
                    color = ErrorBrightRed,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol Simpan
            Button(
                onClick = {
                    if (name.isBlank() || sku.isBlank() || color.isBlank() || priceText.isBlank()) {
                        validationError = "Harap lengkapi semua kolom wajib (Nama, SKU, Warna, Harga Jual)."
                        return@Button
                    }
                    if (selectedCategoryId.isBlank()) {
                        validationError = "Pilih salah satu kategori busana terlebih dahulu."
                        return@Button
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
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRed,
                    contentColor = WarmCream
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = WarmCream,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Menyimpan Varian...")
                } else {
                    Text(
                        text = if (isEdit) "Simpan Perubahan" else "Tambahkan ke Katalog",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Spacer lega di bawah tombol Simpan agar tidak mepet ke tepi bawah
            Spacer(modifier = Modifier.height(32.dp).navigationBarsPadding())
        }
    }
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = WarmCream
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            placeholder = {
                Text(
                    text = placeholder,
                    color = WarmCream.copy(alpha = 0.35f),
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = WarmCream.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            },
            singleLine = true,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
    }
}
