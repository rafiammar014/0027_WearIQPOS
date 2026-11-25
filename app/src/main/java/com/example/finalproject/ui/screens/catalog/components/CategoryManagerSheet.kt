package com.example.finalproject.ui.screens.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.Category
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream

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
                .padding(bottom = 36.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarmCream.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Category,
                            contentDescription = null,
                            tint = WarmCream,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Kelola Kategori Busana",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Text(
                            text = if (isOwner) "Atur pengelompokan jenis pakaian toko" else "Daftar kategori pakaian (Hanya Lihat)",
                            fontSize = 12.sp,
                            color = WarmCream.copy(alpha = 0.65f)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(WarmCream.copy(alpha = 0.10f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = WarmCream,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Formulir Tambah Kategori (Khusus OWNER)
            if (isOwner) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WarmCream.copy(alpha = 0.06f))
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(WarmCream.copy(alpha = 0.20f), Color.Transparent)),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "Tambah Kategori Baru",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = {
                                newCategoryName = it
                                formError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Nama Kategori (misal: Celana Chino)", color = WarmCream.copy(alpha = 0.35f), fontSize = 13.sp) },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = WarmCream.copy(alpha = 0.08f),
                                unfocusedContainerColor = WarmCream.copy(alpha = 0.04f),
                                focusedBorderColor = CrimsonRed,
                                unfocusedBorderColor = WarmCream.copy(alpha = 0.15f),
                                focusedTextColor = WarmCream,
                                unfocusedTextColor = WarmCream,
                                cursorColor = CrimsonRed
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = newCategoryDesc,
                            onValueChange = { newCategoryDesc = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Deskripsi singkat (opsional)", color = WarmCream.copy(alpha = 0.35f), fontSize = 13.sp) },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = WarmCream.copy(alpha = 0.08f),
                                unfocusedContainerColor = WarmCream.copy(alpha = 0.04f),
                                focusedBorderColor = CrimsonRed,
                                unfocusedBorderColor = WarmCream.copy(alpha = 0.15f),
                                focusedTextColor = WarmCream,
                                unfocusedTextColor = WarmCream,
                                cursorColor = CrimsonRed
                            )
                        )

                        if (formError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formError.orEmpty(),
                                color = ErrorBrightRed,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (newCategoryName.isBlank()) {
                                    formError = "Nama kategori tidak boleh kosong."
                                    return@Button
                                }
                                onCreateCategory(newCategoryName.trim(), newCategoryDesc.trim().ifBlank { null })
                                newCategoryName = ""
                                newCategoryDesc = ""
                                formError = null
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonRed,
                                contentColor = WarmCream
                            )
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Kategori", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Daftar Kategori yang Ada
            Text(
                text = "Daftar Kategori Terdaftar (${categories.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = WarmCream
            )
            Spacer(modifier = Modifier.height(10.dp))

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
                        color = WarmCream.copy(alpha = 0.50f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

    // Dialog Edit Kategori
    if (editingCategory != null) {
        var editName by remember(editingCategory) { mutableStateOf(editingCategory?.name.orEmpty()) }
        var editDesc by remember(editingCategory) { mutableStateOf(editingCategory?.description.orEmpty()) }

        AlertDialog(
            onDismissRequest = { editingCategory = null },
            containerColor = DarkNavyContainerHigh,
            title = {
                Text(
                    text = "Edit Kategori",
                    fontWeight = FontWeight.Bold,
                    color = WarmCream,
                    fontSize = 16.sp
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nama Kategori", color = WarmCream.copy(alpha = 0.7f)) },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WarmCream,
                            unfocusedTextColor = WarmCream,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = WarmCream.copy(alpha = 0.2f),
                            cursorColor = CrimsonRed
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Deskripsi", color = WarmCream.copy(alpha = 0.7f)) },
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WarmCream,
                            unfocusedTextColor = WarmCream,
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = WarmCream.copy(alpha = 0.2f),
                            cursorColor = CrimsonRed
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank() && editingCategory != null) {
                            onUpdateCategory(editingCategory!!.id, editName.trim(), editDesc.trim().ifBlank { null })
                            editingCategory = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Perbarui")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) {
                    Text("Batal", color = WarmCream.copy(alpha = 0.7f))
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus Kategori
    if (deletingCategory != null) {
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            containerColor = DarkNavyContainerHigh,
            title = {
                Text(
                    text = "Hapus Kategori?",
                    fontWeight = FontWeight.Bold,
                    color = WarmCream,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus kategori \"${deletingCategory?.name}\"? Kategori tidak dapat dihapus jika masih ada produk yang menggunakan kategori ini.",
                    color = WarmCream.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingCategory?.let { onDeleteCategory(it.id) }
                        deletingCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorBrightRed, contentColor = WarmCream),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Hapus Kategori")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) {
                    Text("Batal", color = WarmCream.copy(alpha = 0.7f))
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WarmCream.copy(alpha = 0.05f))
            .border(
                1.dp,
                WarmCream.copy(alpha = 0.12f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        color = WarmCream
                    )

                    // Badge Jumlah Produk
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (category.totalProduk > 0) SuccessEmerald.copy(alpha = 0.18f) else WarmCream.copy(alpha = 0.10f)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${category.totalProduk} Produk",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (category.totalProduk > 0) SuccessEmerald else WarmCream.copy(alpha = 0.65f)
                        )
                    }
                }

                if (!category.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = category.description,
                        fontSize = 12.sp,
                        color = WarmCream.copy(alpha = 0.60f)
                    )
                }
            }

            if (isOwner) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarmCream.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit",
                            tint = WarmCream,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ErrorBrightRed.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Hapus",
                            tint = ErrorBrightRed,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
