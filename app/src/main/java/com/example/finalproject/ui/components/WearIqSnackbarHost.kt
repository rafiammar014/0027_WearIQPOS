package com.example.finalproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.ui.theme.ErrorBrightRed
import com.example.finalproject.ui.theme.SuccessEmerald
import com.example.finalproject.ui.theme.WarmCream

/**
 * Custom Glass/Pill SnackbarHost untuk WearIQ POS:
 * 1. Diposisikan melayang rapi di atas Floating Glass Bottom Navigation Bar (padding bawah 96.dp).
 * 2. Background DarkNavySurface (#162242) dengan sudut 16.dp.
 * 3. Border tipis sesuai status: Emerald untuk sukses, Rose/Red untuk error.
 * 4. Teks Cream (#F5EFE6) dan ikon status rounded.
 */
@Composable
fun WearIqSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .padding(horizontal = 20.dp)
            .padding(bottom = 96.dp)
    ) { data ->
        val message = data.visuals.message
        val isError = message.contains("gagal", ignoreCase = true) ||
                message.contains("error", ignoreCase = true) ||
                message.contains("tidak", ignoreCase = true) ||
                message.contains("kurang", ignoreCase = true) ||
                message.contains("batal", ignoreCase = true)

        val borderColor = if (isError) ErrorBrightRed.copy(alpha = 0.65f) else SuccessEmerald.copy(alpha = 0.65f)
        val icon = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle
        val iconColor = if (isError) ErrorBrightRed else SuccessEmerald

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF162242))
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = WarmCream,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
