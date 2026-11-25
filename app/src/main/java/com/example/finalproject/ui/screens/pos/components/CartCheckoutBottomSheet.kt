package com.example.finalproject.ui.screens.pos.components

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
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.finalproject.ui.screens.pos.CartItem
import com.example.finalproject.ui.theme.CrimsonRed
import com.example.finalproject.ui.theme.DarkNavyBackground
import com.example.finalproject.ui.theme.DarkNavySurface
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream
import java.text.DecimalFormat

private val PAYMENT_METHODS = listOf("TUNAI", "QRIS", "DEBIT")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutBottomSheet(
    sheetState: SheetState,
    cartItems: List<CartItem>,
    totalAmount: Double,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onIncrement: (productId: String) -> Unit,
    onDecrement: (productId: String) -> Unit,
    onRemove: (productId: String) -> Unit,
    onCheckout: (
        customerName: String,
        paymentMethod: String,
        amountPaid: Double,
        change: Double,
        note: String?
    ) -> Unit
) {
    var customerName by remember { mutableStateOf("Umum") }
    var note by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("TUNAI") }

    var cashPaidText by remember(totalAmount) {
        mutableStateOf(totalAmount.toLong().toString())
    }

    // Hitung nominal bayar & kembalian
    val isCash = selectedPaymentMethod == "TUNAI"
    val finalAmountPaid = if (isCash) {
        cashPaidText.toDoubleOrNull() ?: 0.0
    } else {
        totalAmount
    }
    val change = finalAmountPaid - totalAmount
    val isPaymentValid = finalAmountPaid >= totalAmount && totalAmount > 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkNavySurface,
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
            // Header Bottom Sheet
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
                            .background(CrimsonRed.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Keranjang Belanja",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Text(
                            text = "${cartItems.sumOf { it.quantity }} Pakaian dipilih",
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

            Spacer(modifier = Modifier.height(16.dp))

            // ================= 1. DAFTAR ITEM KERANJANG =================
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cartItems.forEach { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(WarmCream.copy(alpha = 0.05f))
                            .border(1.dp, WarmCream.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmCream,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(DarkNavyBackground)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${item.product.size} • ${item.product.color}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = WarmCream
                                        )
                                    }
                                    Text(
                                        text = "@${formatRupiah(item.product.price)}",
                                        fontSize = 11.sp,
                                        color = WarmCream.copy(alpha = 0.60f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatRupiah(item.subtotal),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WarmCream
                                )
                            }

                            // Stepper Kuantitas [- qty +]
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(WarmCream.copy(alpha = 0.10f))
                                        .clickable { onDecrement(item.product.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Kurang",
                                        tint = WarmCream,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = "${item.quantity}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmCream,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CrimsonRed)
                                        .clickable { onIncrement(item.product.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Tambah",
                                        tint = WarmCream,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onRemove(item.product.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Hapus",
                                        tint = ErrorBrightRed.copy(alpha = 0.75f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = WarmCream.copy(alpha = 0.10f))
            Spacer(modifier = Modifier.height(16.dp))

            // ================= 2. DATA PELANGGAN & CATATAN =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Nama Pelanggan", fontSize = 11.sp, color = WarmCream.copy(alpha = 0.65f)) },
                    placeholder = { Text("Umum", fontSize = 12.sp, color = WarmCream.copy(alpha = 0.35f)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Person, contentDescription = null, tint = WarmCream.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedBorderColor = CrimsonRed,
                        unfocusedBorderColor = WarmCream.copy(alpha = 0.15f),
                        cursorColor = CrimsonRed
                    )
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Catatan", fontSize = 11.sp, color = WarmCream.copy(alpha = 0.65f)) },
                    placeholder = { Text("Opsional", fontSize = 12.sp, color = WarmCream.copy(alpha = 0.35f)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.Notes, contentDescription = null, tint = WarmCream.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedBorderColor = CrimsonRed,
                        unfocusedBorderColor = WarmCream.copy(alpha = 0.15f),
                        cursorColor = CrimsonRed
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ================= 3. METODE PEMBAYARAN (GLASS SEGMENTED PILL) =================
            Text(
                text = "Metode Pembayaran",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = WarmCream
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WarmCream.copy(alpha = 0.06f))
                    .border(1.dp, WarmCream.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PAYMENT_METHODS.forEach { method ->
                    val isSelected = method == selectedPaymentMethod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) WarmCream else androidx.compose.ui.graphics.Color.Transparent)
                            .clickable { selectedPaymentMethod = method }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = method,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DarkNavyBackground else WarmCream
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ================= 4. INPUT UANG BAYAR & KEMBALIAN =================
            if (isCash) {
                Text(
                    text = "Uang Diterima (Tunai)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WarmCream
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = cashPaidText,
                    onValueChange = { cashPaidText = it.filter { ch -> ch.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Payments, contentDescription = null, tint = WarmCream.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                    },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    visualTransformation = com.example.finalproject.utils.ThousandSeparatorVisualTransformation(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmCream,
                        unfocusedTextColor = WarmCream,
                        focusedBorderColor = CrimsonRed,
                        unfocusedBorderColor = WarmCream.copy(alpha = 0.18f),
                        cursorColor = CrimsonRed
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3 Chip Cepat Uang Tunai
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickCashChip(
                        label = "Uang Pas",
                        modifier = Modifier.weight(1f),
                        onClick = { cashPaidText = totalAmount.toLong().toString() }
                    )
                    QuickCashChip(
                        label = "+50.000",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val current = cashPaidText.toLongOrNull() ?: 0L
                            cashPaidText = (current + 50000L).toString()
                        }
                    )
                    QuickCashChip(
                        label = "+100.000",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val current = cashPaidText.toLongOrNull() ?: 0L
                            cashPaidText = (current + 100000L).toString()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Ringkasan Pembayaran & Kembalian
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(WarmCream.copy(alpha = 0.06f))
                    .border(1.dp, WarmCream.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Tagihan", fontSize = 13.sp, color = WarmCream.copy(alpha = 0.70f))
                        Text(formatRupiah(totalAmount), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmCream)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Uang Bayar", fontSize = 13.sp, color = WarmCream.copy(alpha = 0.70f))
                        Text(formatRupiah(finalAmountPaid), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = WarmCream)
                    }

                    HorizontalDivider(color = WarmCream.copy(alpha = 0.10f), modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (change >= 0) "Kembalian" else "Kurang",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmCream
                        )
                        Text(
                            text = if (change >= 0) formatRupiah(change) else "- ${formatRupiah(-change)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (change >= 0) SuccessEmerald else ErrorBrightRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ================= 5. TOMBOL PROSES TRANSAKSI =================
            Button(
                onClick = {
                    onCheckout(
                        customerName.trim(),
                        selectedPaymentMethod,
                        finalAmountPaid,
                        if (change > 0) change else 0.0,
                        note.trim().ifBlank { null }
                    )
                },
                enabled = isPaymentValid && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonRed,
                    contentColor = WarmCream,
                    disabledContainerColor = CrimsonRed.copy(alpha = 0.35f),
                    disabledContentColor = WarmCream.copy(alpha = 0.45f)
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = WarmCream,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Memproses Transaksi Kasir...")
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Proses Transaksi (${formatRupiah(totalAmount)})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCashChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WarmCream.copy(alpha = 0.08f))
            .border(1.dp, WarmCream.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = WarmCream
        )
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
