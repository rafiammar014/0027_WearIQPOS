package com.example.finalproject.ui.screens.catalog.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Inventory2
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.ui.components.ShimmerCtaButton
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.theme.AmberGold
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
import com.example.finalproject.ui.theme.TwilightSurface

@Composable
fun RestockDialog(
    product: ProductVariant,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirmRestock: (addedStock: Int) -> Unit
) {
    var addedStockText by remember { mutableStateOf("10") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isInputFocused by remember { mutableStateOf(false) }

    val presetAmounts = listOf(5, 10, 20, 50)
    val addedInt = addedStockText.toIntOrNull() ?: 0
    val finalStock = product.stock + addedInt

    val inputBorderColor by animateColorAsState(
        targetValue = if (isInputFocused) SunsetPeach else FrostedBorderBottom,
        animationSpec = tween(200),
        label = "restockInputBorder"
    )
    val inputContainerColor by animateColorAsState(
        targetValue = if (isInputFocused) FrostedGlassFill else FrostedGlassFill.copy(alpha = 0.06f),
        animationSpec = tween(200),
        label = "restockInputContainer"
    )
    val inputIconScale by animateFloatAsState(
        targetValue = if (isInputFocused) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "restockIconScale"
    )

    Dialog(onDismissRequest = { if (!isSubmitting) onDismiss() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(TwilightSurface)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(FrostedBorderTop, FrostedBorderBottom)),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // ================= HEADER =================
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
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = SunsetPeach,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Restock Cepat",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = product.name,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ================= INFO STOK SAAT INI =================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(FrostedGlassFill)
                        .border(1.dp, FrostedBorderBottom, RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Stok Saat Ini", fontSize = 11.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${product.stock} pcs",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    product.stock <= 0 -> CoralRose
                                    product.stock <= product.minStock -> AmberGold
                                    else -> SageMint
                                }
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Batas Minimum", fontSize = 11.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${product.minStock} pcs",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ================= LIVE FINAL STOCK PREVIEW =================
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SageMint.copy(alpha = 0.12f))
                        .border(1.dp, SageMint.copy(alpha = 0.36f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${product.stock} pcs",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = SageMint,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AnimatedContent(
                                targetState = finalStock,
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(180)))
                                            .togetherWith(slideOutVertically(tween(140)) { -it / 2 } + fadeOut(tween(140)))
                                    } else {
                                        (slideInVertically(tween(180)) { -it / 2 } + fadeIn(tween(180)))
                                            .togetherWith(slideOutVertically(tween(140)) { it / 2 } + fadeOut(tween(140)))
                                    }
                                },
                                label = "finalStockAnim"
                            ) { target ->
                                Text(
                                    text = "$target pcs",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SageMint
                                )
                            }
                            Text(
                                text = " setelah restock",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SageMint
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pilih Jumlah Penambahan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { amount ->
                        val isSelected = addedStockText == amount.toString()
                        val shape = RoundedCornerShape(14.dp)
                        val startBg by animateColorAsState(
                            targetValue = if (isSelected) SunsetCoral else FrostedGlassFill,
                            animationSpec = tween(180),
                            label = "presetBgStart"
                        )
                        val endBg by animateColorAsState(
                            targetValue = if (isSelected) SunsetPeach else FrostedGlassFill,
                            animationSpec = tween(180),
                            label = "presetBgEnd"
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (isSelected) SunsetPeach else FrostedBorderBottom,
                            animationSpec = tween(180),
                            label = "presetBorder"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .bounceClick(pressScale = 0.92f) {
                                    addedStockText = amount.toString()
                                    errorMessage = null
                                }
                                .clip(shape)
                                .background(Brush.horizontalGradient(listOf(startBg, endBg)))
                                .border(1.dp, chipBorder, shape)
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+$amount",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Jumlah pcs yang ditambah",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isInputFocused) SunsetPeach else TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = addedStockText,
                    onValueChange = {
                        addedStockText = it.filter { ch -> ch.isDigit() }
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isInputFocused = it.isFocused },
                    placeholder = {
                        Text(
                            text = "Masukkan jumlah pcs (misal: 10)",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = if (isInputFocused) SunsetPeach else TextSecondary,
                            modifier = Modifier
                                .size(18.dp)
                                .scale(inputIconScale)
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = inputContainerColor,
                        unfocusedContainerColor = inputContainerColor,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = inputBorderColor,
                        unfocusedBorderColor = inputBorderColor,
                        cursorColor = SunsetCoral
                    )
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        color = CoralRose,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ================= ACTION BUTTONS =================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isSubmitting,
                        modifier = Modifier.weight(0.36f)
                    ) {
                        Text("Batal", color = TextSecondary, fontWeight = FontWeight.SemiBold)
                    }

                    ShimmerCtaButton(
                        text = "Tambah Stok",
                        loadingText = "Memproses...",
                        icon = Icons.Rounded.Add,
                        isLoading = isSubmitting,
                        enabled = !isSubmitting,
                        height = 48.dp,
                        onClick = {
                            val amount = addedStockText.toIntOrNull() ?: 0
                            if (amount <= 0) {
                                errorMessage = "Jumlah penambahan harus lebih dari 0."
                                return@ShimmerCtaButton
                            }
                            onConfirmRestock(amount)
                        },
                        modifier = Modifier.weight(0.64f)
                    )
                }
            }
        }
    }
}
