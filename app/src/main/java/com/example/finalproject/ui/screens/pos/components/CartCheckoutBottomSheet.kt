package com.example.finalproject.ui.screens.pos.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.ui.components.GlassCard
import com.example.finalproject.ui.components.GlassIconButton
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.screens.pos.CartItem
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.FrostedBorderBottom
import com.example.finalproject.ui.theme.FrostedBorderTop
import com.example.finalproject.ui.theme.FrostedGlassFill
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.ui.theme.TwilightSurface
import com.example.finalproject.utils.ThousandSeparatorVisualTransformation
import java.text.DecimalFormat
import kotlin.math.abs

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

    val isCash = selectedPaymentMethod == "TUNAI"
    val finalAmountPaid = if (isCash) {
        cashPaidText.toDoubleOrNull() ?: 0.0
    } else {
        totalAmount
    }
    val change = finalAmountPaid - totalAmount
    val isPaymentValid = finalAmountPaid >= totalAmount && totalAmount > 0

    val animatedTotal by animateIntAsState(
        targetValue = totalAmount.toInt(),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "sheetTotalAnim"
    )
    val animatedPaid by animateIntAsState(
        targetValue = finalAmountPaid.toInt(),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "sheetPaidAnim"
    )
    val animatedChangeAbs by animateIntAsState(
        targetValue = abs(change.toInt()),
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "sheetChangeAnim"
    )
    val changeColor by animateColorAsState(
        targetValue = if (change >= 0) SageMint else CoralRose,
        animationSpec = tween(220),
        label = "sheetChangeColor"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TwilightSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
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
            // Header Bottom Sheet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SunsetCoral.copy(alpha = 0.20f))
                            .border(1.dp, SunsetCoral.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = SunsetPeach,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Keranjang Belanja",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${cartItems.sumOf { it.quantity }} Pakaian dipilih",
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

            // ================= 1. DAFTAR ITEM KERANJANG =================
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                cartItems.forEach { item ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(TwilightNavy)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${item.product.size} • ${item.product.color}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = "@${formatRupiah(item.product.price)}",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = formatRupiah(item.subtotal),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SunsetPeach
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .bounceClick(pressScale = 0.88f) { onDecrement(item.product.id) }
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(FrostedGlassFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Kurang",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                AnimatedContent(
                                    targetState = item.quantity,
                                    transitionSpec = {
                                        (scaleIn(initialScale = 0.78f, animationSpec = tween(150)) + fadeIn(tween(150)))
                                            .togetherWith(fadeOut(tween(100)))
                                    },
                                    label = "cartItemQty_${item.product.id}"
                                ) { qty ->
                                    Text(
                                        text = "$qty",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .bounceClick(pressScale = 0.88f) { onIncrement(item.product.id) }
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Tambah",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { onRemove(item.product.id) },
                                    modifier = Modifier.size(32.dp)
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

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(20.dp))

            // ================= 2. DATA PELANGGAN & CATATAN (100% SEJAJAR) =================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nama Pelanggan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SheetFocusTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        placeholder = "Umum",
                        leadingIcon = Icons.Rounded.Person,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Catatan (Opsional)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SheetFocusTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Catatan...",
                        leadingIcon = Icons.AutoMirrored.Rounded.Notes,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ================= 3. METODE PEMBAYARAN (SLIDING PILL) =================
            Text(
                text = "Metode Pembayaran",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            val selectedMethodIndex = PAYMENT_METHODS.indexOf(selectedPaymentMethod).coerceAtLeast(0)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FrostedGlassFill)
                    .border(1.dp, FrostedBorderBottom, RoundedCornerShape(16.dp))
                    .padding(4.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val tabWidth = maxWidth / PAYMENT_METHODS.size
                    val indicatorOffset by animateDpAsState(
                        targetValue = tabWidth * selectedMethodIndex,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "paymentPillOffset"
                    )

                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach)))
                    )

                    Row(modifier = Modifier.fillMaxSize()) {
                        PAYMENT_METHODS.forEach { method ->
                            val isSelected = method == selectedPaymentMethod
                            val labelColor by animateColorAsState(
                                targetValue = if (isSelected) TextPrimary else TextSecondary,
                                animationSpec = tween(180),
                                label = "paymentMethodColor_$method"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { selectedPaymentMethod = method }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = method,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = labelColor
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ================= 4. INPUT UANG BAYAR (ANIMATED VISIBILITY) & KEMBALIAN =================
            AnimatedVisibility(
                visible = isCash,
                enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Uang Diterima (Tunai)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SheetFocusTextField(
                        value = cashPaidText,
                        onValueChange = { cashPaidText = it.filter { ch -> ch.isDigit() } },
                        placeholder = "0",
                        leadingIcon = Icons.Rounded.Payments,
                        leadingTintFocused = SunsetPeach,
                        leadingTintUnfocused = SunsetPeach,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = ThousandSeparatorVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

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

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Ringkasan Pembayaran & Kembalian
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Tagihan", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = formatRupiah(animatedTotal.toDouble()),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Uang Bayar", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = formatRupiah(animatedPaid.toDouble()),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }

                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (change >= 0) "Kembalian" else "Kurang",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (change >= 0) {
                                formatRupiah(animatedChangeAbs.toDouble())
                            } else {
                                "- ${formatRupiah(animatedChangeAbs.toDouble())}"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = changeColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ================= 5. TOMBOL PROSES TRANSAKSI (SHIMMER CTA) =================
            ShimmerCtaButton(
                text = "Proses Transaksi (${formatRupiah(totalAmount)})",
                loadingText = "Memproses Transaksi Kasir...",
                isLoading = isSubmitting,
                enabled = isPaymentValid && !isSubmitting,
                icon = Icons.Rounded.CheckCircle,
                onClick = {
                    onCheckout(
                        customerName.trim().ifBlank { "Umum" },
                        selectedPaymentMethod,
                        finalAmountPaid,
                        if (change > 0) change else 0.0,
                        note.trim().ifBlank { null }
                    )
                }
            )
        }
    }
}

@Composable
private fun SheetFocusTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    leadingTintFocused: Color = SunsetPeach,
    leadingTintUnfocused: Color = TextSecondary,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) SunsetPeach else FrostedBorderBottom,
        animationSpec = tween(200),
        label = "sheetFieldBorder"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isFocused) FrostedGlassFill else FrostedGlassFill.copy(alpha = 0.06f),
        animationSpec = tween(200),
        label = "sheetFieldContainer"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isFocused) leadingTintFocused else leadingTintUnfocused,
        animationSpec = tween(200),
        label = "sheetFieldIconTint"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isFocused) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "sheetFieldIconScale"
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.onFocusChanged { isFocused = it.isFocused },
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 12.sp,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(17.dp)
                    .scale(iconScale)
            )
        },
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedBorderColor = borderColor,
            unfocusedBorderColor = borderColor,
            cursorColor = SunsetCoral
        )
    )
}

@Composable
private fun QuickCashChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .bounceClick(pressScale = 0.94f, onClick = onClick)
            .clip(shape)
            .background(FrostedGlassFill)
            .border(1.dp, FrostedBorderTop.copy(alpha = 0.35f), shape)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

private fun formatRupiah(amount: Double): String {
    val formatter = DecimalFormat("#,###")
    val formatted = formatter.format(amount).replace(',', '.')
    return "Rp $formatted"
}
