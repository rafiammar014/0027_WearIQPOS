package com.example.finalproject.ui.screens.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyContainerHigh
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream

@Composable
fun RestockDialog(
    product: ProductVariant,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirmRestock: (addedStock: Int) -> Unit
) {
    var addedStockText by remember { mutableStateOf("10") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val presetAmounts = listOf(5, 10, 20, 50)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkNavyContainerHigh,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrimsonRed.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = CrimsonRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Restock Cepat",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                    Text(
                        text = product.name,
                        fontSize = 12.sp,
                        color = WarmCream.copy(alpha = 0.70f),
                        maxLines = 1
                    )
                }
            }
        },
        text = {
            Column {
                // Info stok saat ini & batas minimum
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(WarmCream.copy(alpha = 0.06f))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Stok Saat Ini", fontSize = 11.sp, color = WarmCream.copy(alpha = 0.6f))
                            Text(
                                text = "${product.stock} pcs",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (product.stock <= product.minStock) ErrorBrightRed else SuccessEmerald
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Batas Minimum", fontSize = 11.sp, color = WarmCream.copy(alpha = 0.6f))
                            Text(
                                text = "${product.minStock} pcs",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmCream
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Pilih Jumlah Penambahan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WarmCream
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Presets (+5, +10, +20, +50)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { amount ->
                        val isSelected = addedStockText == amount.toString()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CrimsonRed else WarmCream.copy(alpha = 0.08f))
                                .border(
                                    1.dp,
                                    if (isSelected) CrimsonRed else WarmCream.copy(alpha = 0.15f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    addedStockText = amount.toString()
                                    errorMessage = null
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+$amount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarmCream
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input Custom Jumlah
                OutlinedTextField(
                    value = addedStockText,
                    onValueChange = {
                        addedStockText = it.filter { ch -> ch.isDigit() }
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Jumlah pcs yang ditambah", color = WarmCream.copy(alpha = 0.70f)) },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedBorderColor = CrimsonRed,
                        unfocusedBorderColor = WarmCream.copy(alpha = 0.20f),
                        cursorColor = CrimsonRed
                    )
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        color = ErrorBrightRed,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = addedStockText.toIntOrNull() ?: 0
                    if (amount <= 0) {
                        errorMessage = "Jumlah penambahan harus lebih dari 0."
                        return@Button
                    }
                    onConfirmRestock(amount)
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRed,
                    contentColor = WarmCream
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = WarmCream,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Memproses...")
                } else {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah Stok")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                Text("Batal", color = WarmCream.copy(alpha = 0.70f))
            }
        }
    )
}
