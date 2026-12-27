package com.example.finalproject.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DryCleaning
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import java.util.Locale

data class GarmentPlaceholderStyle(
    val startColor: Color,
    val endColor: Color,
    val accentColor: Color,
    val swatchColor: Color,
    val icon: ImageVector,
    val iconTint: Color
)

@Composable
fun ProductVisualPlaceholder(
    productName: String,
    colorName: String,
    modifier: Modifier = Modifier
) {
    val style = remember(productName, colorName) {
        resolveGarmentPlaceholderStyle(productName, colorName)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(style.startColor, style.endColor),
                    start = Offset(0f, 0f),
                    end = Offset(420f, 320f)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient fabric light & subtle stitch motif
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.accentColor.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.22f, h * 0.24f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.22f, h * 0.24f)
            )

            drawCircle(
                color = style.swatchColor.copy(alpha = 0.14f),
                radius = h * 0.56f,
                center = Offset(w * 0.88f, h * 0.90f)
            )

            // Diagonal weave lines for tactile fabric feel
            val step = 22.dp.toPx()
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = Color.White.copy(alpha = 0.045f),
                    start = Offset(x, 0f),
                    end = Offset(x + h * 0.7f, h),
                    strokeWidth = 1.dp.toPx()
                )
                x += step
            }
        }

        // Subtle circular medallion with category-matched garment icon
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(style.swatchColor.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = null,
                tint = style.iconTint,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

private fun resolveGarmentPlaceholderStyle(
    productName: String,
    colorName: String
): GarmentPlaceholderStyle {
    val nameLower = productName.lowercase(Locale.ROOT)
    val colorLower = colorName.lowercase(Locale.ROOT)

    val icon = when {
        nameLower.contains("kemeja") || nameLower.contains("batik") || nameLower.contains("oxford") -> Icons.Rounded.DryCleaning
        nameLower.contains("celana") || nameLower.contains("chino") || nameLower.contains("jeans") || nameLower.contains("denim") -> Icons.Rounded.Style
        nameLower.contains("hoodie") || nameLower.contains("jaket") || nameLower.contains("sweater") || nameLower.contains("outer") -> Icons.Rounded.ShoppingBag
        else -> Icons.Rounded.Checkroom
    }

    return when {
        colorLower.contains("putih") || colorLower.contains("white") || colorLower.contains("ivory") || colorLower.contains("krem") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF475569),
            endColor = Color(0xFF283548),
            accentColor = Color(0xFFF8FAFC),
            swatchColor = Color(0xFFE2E8F0),
            icon = icon,
            iconTint = Color(0xFFF8FAFC)
        )
        colorLower.contains("hitam") || colorLower.contains("black") || colorLower.contains("charcoal") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF2B313E),
            endColor = Color(0xFF141821),
            accentColor = Color(0xFF94A3B8),
            swatchColor = Color(0xFF64748B),
            icon = icon,
            iconTint = Color(0xFFE2E8F0)
        )
        colorLower.contains("navy") || colorLower.contains("biru") || colorLower.contains("blue") || colorLower.contains("denim") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF1D4E89),
            endColor = Color(0xFF122C4E),
            accentColor = Color(0xFF38BDF8),
            swatchColor = Color(0xFF60A5FA),
            icon = icon,
            iconTint = Color(0xFFE0F2FE)
        )
        colorLower.contains("khaki") || colorLower.contains("coklat") || colorLower.contains("brown") || colorLower.contains("beige") || colorLower.contains("milo") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF785A3A),
            endColor = Color(0xFF423120),
            accentColor = Color(0xFFFBBF24),
            swatchColor = Color(0xFFD6B588),
            icon = icon,
            iconTint = Color(0xFFFEF3C7)
        )
        colorLower.contains("abu") || colorLower.contains("grey") || colorLower.contains("gray") || colorLower.contains("misty") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF4B5563),
            endColor = Color(0xFF262D38),
            accentColor = Color(0xFFCBD5E1),
            swatchColor = Color(0xFF9CA3AF),
            icon = icon,
            iconTint = Color(0xFFF1F5F9)
        )
        colorLower.contains("merah") || colorLower.contains("maroon") || colorLower.contains("red") || colorLower.contains("terracotta") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF7F2A38),
            endColor = Color(0xFF421822),
            accentColor = Color(0xFFFB7185),
            swatchColor = Color(0xFFFDA4AF),
            icon = icon,
            iconTint = Color(0xFFFFE4E6)
        )
        colorLower.contains("hijau") || colorLower.contains("sage") || colorLower.contains("olive") || colorLower.contains("green") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF1F5D4E),
            endColor = Color(0xFF13362F),
            accentColor = Color(0xFF34D399),
            swatchColor = Color(0xFF6EE7B7),
            icon = icon,
            iconTint = Color(0xFFD1FAE5)
        )
        colorLower.contains("ungu") || colorLower.contains("lavender") || colorLower.contains("purple") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF4C3575),
            endColor = Color(0xFF291C42),
            accentColor = Color(0xFFA78BFA),
            swatchColor = Color(0xFFC4B5FD),
            icon = icon,
            iconTint = Color(0xFFEDE9FE)
        )
        nameLower.contains("batik") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF6D3E2E),
            endColor = Color(0xFF38211A),
            accentColor = Color(0xFFFF9666),
            swatchColor = Color(0xFFF59E0B),
            icon = icon,
            iconTint = Color(0xFFFFEDD5)
        )
        nameLower.contains("kemeja") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF1E4A6E),
            endColor = Color(0xFF132C44),
            accentColor = Color(0xFF38BDF8),
            swatchColor = Color(0xFF7DD3FC),
            icon = icon,
            iconTint = Color(0xFFE0F2FE)
        )
        nameLower.contains("celana") || nameLower.contains("chino") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF685139),
            endColor = Color(0xFF372B1F),
            accentColor = Color(0xFFFBBF24),
            swatchColor = Color(0xFFE5C496),
            icon = icon,
            iconTint = Color(0xFFFEF3C7)
        )
        nameLower.contains("hoodie") || nameLower.contains("jaket") -> GarmentPlaceholderStyle(
            startColor = Color(0xFF3F4E63),
            endColor = Color(0xFF1E293B),
            accentColor = Color(0xFFA78BFA),
            swatchColor = Color(0xFF94A3B8),
            icon = icon,
            iconTint = Color(0xFFE2E8F0)
        )
        else -> GarmentPlaceholderStyle(
            startColor = Color(0xFF2E4768),
            endColor = Color(0xFF17273C),
            accentColor = Color(0xFFFF9666),
            swatchColor = Color(0xFF38BDF8),
            icon = icon,
            iconTint = Color(0xFFF8FAFC)
        )
    }
}
