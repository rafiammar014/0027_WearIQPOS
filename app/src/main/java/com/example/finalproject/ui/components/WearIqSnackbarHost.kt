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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.ui.theme.CoralRose
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TwilightSurface

@Composable
fun WearIqSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .padding(horizontal = 20.dp)
            .padding(bottom = 92.dp)
    ) { data ->
        val message = data.visuals.message
        val isError = message.contains("gagal", ignoreCase = true) ||
            message.contains("error", ignoreCase = true) ||
            message.contains("tidak", ignoreCase = true) ||
            message.contains("kurang", ignoreCase = true) ||
            message.contains("batal", ignoreCase = true)

        val accentColor = if (isError) CoralRose else SageMint
        val icon = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle
        val shape = RoundedCornerShape(18.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(TwilightSurface.copy(alpha = 0.96f))
                .border(1.dp, accentColor.copy(alpha = 0.65f), shape)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
