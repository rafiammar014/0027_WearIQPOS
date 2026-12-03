package com.example.finalproject.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SoftLavender
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.TwilightNavy

@Composable
fun AmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "ambient")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TwilightNavy)
    ) {
        AmbientOrb(
            size = 360.dp,
            alignment = Alignment.TopEnd,
            x = 50.dp + drift.dp,
            y = (-65).dp,
            color = SunsetCoral,
            alpha = 0.12f * glowPulse
        )
        AmbientOrb(
            size = 330.dp,
            alignment = Alignment.CenterStart,
            x = (-85).dp,
            y = drift.dp,
            color = SkyAzure,
            alpha = 0.14f
        )
        AmbientOrb(
            size = 310.dp,
            alignment = Alignment.BottomEnd,
            x = 65.dp,
            y = 55.dp - drift.dp,
            color = SoftLavender,
            alpha = 0.10f * glowPulse
        )
        content()
    }
}

@Composable
private fun BoxScope.AmbientOrb(
    size: Dp,
    alignment: Alignment,
    x: Dp,
    y: Dp,
    color: Color,
    alpha: Float
) {
    val safeAlpha = alpha.coerceIn(0f, 0.25f)
    Box(
        modifier = Modifier
            .size(size)
            .align(alignment)
            .offset(x = x, y = y)
            .blur(80.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = safeAlpha),
                        color.copy(alpha = safeAlpha * 0.45f),
                        Color.Transparent
                    )
                ),
                shape = CircleShape
            )
    )
}
