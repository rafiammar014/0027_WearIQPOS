package com.example.finalproject.ui.screens.catalog.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.Category
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.bouncePress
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerSheet(
    sheetState: SheetState,
    categories: List<Category>,
    userRole: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onCreateCategory: (name: String, description: String?) -> Unit,
    onUpdateCategory: (id: String, name: String, description: String?) -> Unit,
    onDeleteCategory: (id: String) -> Unit
) {
    val isOwner = userRole.equals("OWNER", ignoreCase = true)

    var newCategoryName by remember { mutableStateOf("") }
    var newCategoryDesc by remember { mutableStateOf("") }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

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
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                            .background(SkyAzure.copy(alpha = 0.16f))
                            .border(1.dp, SkyAzure.copy(alpha = 0.40f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = SkyAzure,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Kelola Kategori Busana",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isOwner) {
                                "Atur pengelompokan jenis pakaian toko"
                            } else {
                                "Daftar kategori pakaian (Hanya Lihat)"
                            },
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                GlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Tutup",
                    onClick = onDismiss,
                    size = 38.dp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isOwner) {
                var isNameFocused by remember { mutableStateOf(false) }
                var isDescFocused by remember { mutableStateOf(false) }

                val nameBorder by animateColorAsState(
                    targetValue = if (isNameFocused) SunsetPeach else FrostedBorderBottom,
                    animationSpec = tween(200),
                    label = "catNameBorder"
                )
                val descBorder by animateColorAsState(
                    targetValue = if (isDescFocused) SkyAzure else FrostedBorderBottom,
                    animationSpec = tween(200),
                    label = "catDescBorder"
                )

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Tambah Kategori Baru",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = {
                                newCategoryName = it
                                formError = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isNameFocused = it.isFocused },
                            placeholder = {
                                Text(
                                    "Nama Kategori (misal: Celana Chino)",
                                    color = TextMuted,
                                    fontSize = 13.sp
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = FrostedGlassFill,
                                unfocusedContainerColor = FrostedGlassFill.copy(alpha = 0.06f),
                                focusedBorderColor = nameBorder,
                                unfocusedBorderColor = nameBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = SunsetCoral
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = newCategoryDesc,
                            onValueChange = { newCategoryDesc = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isDescFocused = it.isFocused },
                            placeholder = {
                                Text(
                                    "Deskripsi singkat (opsional)",
                                    color = TextMuted,
                                    fontSize = 13.sp
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = FrostedGlassFill,
                                unfocusedContainerColor = FrostedGlassFill.copy(alpha = 0.06f),
                                focusedBorderColor = descBorder,
                                unfocusedBorderColor = descBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = SunsetCoral
                            )
                        )

                        if (formError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = formError.orEmpty(),
                                color = CoralRose,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        ShimmerCtaButton(
                            text = "Simpan Kategori",
                            loadingText = "Menyimpan...",
                            icon = Icons.Rounded.Add,
                            isLoading = isSubmitting,
                            enabled = !isSubmitting,
                            height = 50.dp,
                            onClick = {
                                if (newCategoryName.isBlank()) {
                                    formError = "Nama kategori tidak boleh kosong."
                                    return@ShimmerCtaButton
                                }
                                onCreateCategory(
                                    newCategoryName.trim(),
                                    newCategoryDesc.trim().ifBlank { null }
                                )
                                newCategoryName = ""
                                newCategoryDesc = ""
                                formError = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            Text(
                text = "Daftar Kategori Terdaftar (${categories.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada kategori yang terdaftar.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categories.forEach { category ->
                        CategoryItemCard(
                            category = category,
                            isOwner = isOwner,
                            onEdit = { editingCategory = category },
                            onDelete = { deletingCategory = category }
                        )
                    }
                }
            }
        }
    }

    if (editingCategory != null) {
        var editName by remember(editingCategory) { mutableStateOf(editingCategory?.name.orEmpty()) }
        var editDesc by remember(editingCategory) { mutableStateOf(editingCategory?.description.orEmpty()) }

        AlertDialog(
            onDismissRequest = { editingCategory = null },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Edit Kategori",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Kategori", color = TextSecondary) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = FrostedGlassFill,
                            unfocusedContainerColor = FrostedGlassFill.copy(alpha = 0.06f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = SunsetPeach,
                            unfocusedBorderColor = FrostedBorderBottom,
                            cursorColor = SunsetCoral
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Deskripsi", color = TextSecondary) },
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = FrostedGlassFill,
                            unfocusedContainerColor = FrostedGlassFill.copy(alpha = 0.06f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = SkyAzure,
                            unfocusedBorderColor = FrostedBorderBottom,
                            cursorColor = SunsetCoral
                        )
                    )
                }
            },
            confirmButton = {
                val updateInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        if (editName.isNotBlank() && editingCategory != null) {
                            onUpdateCategory(
                                editingCategory!!.id,
                                editName.trim(),
                                editDesc.trim().ifBlank { null }
                            )
                            editingCategory = null
                        }
                    },
                    interactionSource = updateInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunsetCoral,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.bouncePress(updateInteraction, pressScale = 0.94f)
                ) {
                    Text("Perbarui", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (deletingCategory != null) {
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            containerColor = TwilightSurface,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(CoralRose.copy(alpha = 0.16f))
                        .border(1.dp, CoralRose.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = CoralRose,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Hapus Kategori?",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus kategori \"${deletingCategory?.name}\"? Kategori tidak dapat dihapus jika masih ada produk yang menggunakan kategori ini.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                val deleteInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        deletingCategory?.let { onDeleteCategory(it.id) }
                        deletingCategory = null
                    },
                    interactionSource = deleteInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralRose,
                        contentColor = TwilightNavy
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.bouncePress(deleteInteraction, pressScale = 0.94f)
                ) {
                    Text("Hapus Kategori", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CategoryItemCard(
    category: Category,
    isOwner: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = category.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (category.totalProduk > 0) SageMint.copy(alpha = 0.18f) else FrostedGlassFill
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${category.totalProduk} Produk",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (category.totalProduk > 0) SageMint else TextMuted
                        )
                    }
                }

                if (!category.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = category.description,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            if (isOwner) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val editInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onEdit,
                        interactionSource = editInteraction,
                        modifier = Modifier
                            .size(34.dp)
                            .bouncePress(editInteraction, pressScale = 0.90f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(FrostedGlassFill)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit",
                            tint = SkyAzure,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    val deleteInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onDelete,
                        interactionSource = deleteInteraction,
                        modifier = Modifier
                            .size(34.dp)
                            .bouncePress(deleteInteraction, pressScale = 0.90f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CoralRose.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Hapus",
                            tint = CoralRose,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
