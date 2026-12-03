package com.example.finalproject.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.finalproject.ui.theme.TwilightNavy

enum class ScenicVariant { SUNSET, MOONLIGHT }

@Composable
fun UixiqbalScenicHeader(
    variant: ScenicVariant,
    modifier: Modifier = Modifier,
    height: Dp = 260.dp,
    showMoon: Boolean = true,
    moonOffsetFraction: Offset = Offset(0.64f, 0.43f)
) {
    val transition = rememberInfiniteTransition(label = "scenic")
    val sunPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunPulse"
    )
    val cloudDrift by transition.animateFloat(
        initialValue = -18f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudDrift"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val w = size.width
        val h = size.height

        val skyColors = if (variant == ScenicVariant.SUNSET) {
            listOf(
                Color(0xFF121A33),
                Color(0xFF4A355E),
                Color(0xFFD96B52),
                Color(0xFFF6B07B)
            )
        } else {
            listOf(
                Color(0xFF0F2544),
                Color(0xFF1E497A),
                Color(0xFF2E699E)
            )
        }

        drawRect(brush = Brush.verticalGradient(skyColors))

        if (variant == ScenicVariant.SUNSET) {
            // Subtle twinkling stars in upper twilight sky
            val sunsetStars = listOf(
                Triple(0.10f, 0.14f, 1.7f),
                Triple(0.21f, 0.22f, 1.4f),
                Triple(0.32f, 0.10f, 2.0f),
                Triple(0.45f, 0.18f, 1.5f),
                Triple(0.54f, 0.09f, 1.8f),
                Triple(0.65f, 0.20f, 1.4f),
                Triple(0.74f, 0.12f, 1.9f),
                Triple(0.86f, 0.16f, 1.6f),
                Triple(0.93f, 0.26f, 1.5f)
            )
            sunsetStars.forEachIndexed { idx, (sx, sy, sr) ->
                val phase = if (idx % 2 == 0) sunPulse else 1f - sunPulse
                val starAlpha = (0.20f + 0.42f * phase).coerceIn(0.15f, 0.70f)
                drawCircle(
                    color = Color(0xFFFFF4E6).copy(alpha = starAlpha),
                    radius = sr * density,
                    center = Offset(w * sx, h * sy)
                )
            }

            // Two thin semi-transparent drifting clouds
            val driftPx = cloudDrift * density
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFFDFC4).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    startX = w * 0.14f + driftPx,
                    endX = w * 0.46f + driftPx
                ),
                topLeft = Offset(w * 0.14f + driftPx, h * 0.27f),
                size = Size(w * 0.32f, 7.dp.toPx()),
                cornerRadius = CornerRadius(50f, 50f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFF6B07B).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    startX = w * 0.48f - driftPx * 0.8f,
                    endX = w * 0.82f - driftPx * 0.8f
                ),
                topLeft = Offset(w * 0.48f - driftPx * 0.8f, h * 0.38f),
                size = Size(w * 0.34f, 6.dp.toPx()),
                cornerRadius = CornerRadius(50f, 50f)
            )

            // Breathing sun with 2 animated halo glow circles
            val sunCenter = Offset(w * 0.78f, h * 0.47f)
            val outerHaloRadius = h * (0.43f + 0.06f * sunPulse)
            val innerHaloRadius = h * (0.24f + 0.04f * sunPulse)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFF6B07B).copy(alpha = 0.30f + 0.12f * sunPulse),
                        Color(0xFFD96B52).copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = outerHaloRadius
                ),
                radius = outerHaloRadius,
                center = sunCenter
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFE0B2).copy(alpha = 0.46f + 0.16f * sunPulse),
                        Color(0xFFF6B07B).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = innerHaloRadius
                ),
                radius = innerHaloRadius,
                center = sunCenter
            )
            drawCircle(
                color = Color(0xFFFFE6BA).copy(alpha = 0.94f),
                radius = h * 0.108f,
                center = sunCenter
            )
        } else {
            // Subtle twinkling stars for MOONLIGHT variant (keep extreme top-right action bar area clear)
            val starCoords = listOf(
                Triple(0.14f, 0.22f, 2.0f),
                Triple(0.28f, 0.16f, 1.7f),
                Triple(0.41f, 0.27f, 2.2f),
                Triple(0.53f, 0.18f, 1.6f),
                Triple(0.60f, 0.30f, 1.9f),
                Triple(0.71f, 0.25f, 1.6f),
                Triple(0.22f, 0.36f, 1.5f),
                Triple(0.48f, 0.39f, 1.4f)
            )
            starCoords.forEachIndexed { idx, (sx, sy, sr) ->
                val phase = if (idx % 2 == 0) sunPulse else 1f - sunPulse
                val starAlpha = (0.30f + 0.40f * phase).coerceIn(0.18f, 0.78f)
                drawCircle(
                    color = Color.White.copy(alpha = starAlpha),
                    radius = sr * density,
                    center = Offset(w * sx, h * sy)
                )
            }

            // Luminous crescent moon positioned in lower-center-right sky (clear of top-right buttons & status bar)
            if (showMoon) {
                val moonCenter = Offset(w * moonOffsetFraction.x, h * moonOffsetFraction.y)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE0F2FE).copy(alpha = 0.20f + 0.08f * sunPulse),
                            Color(0xFF38BDF8).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = moonCenter,
                        radius = h * 0.22f
                    ),
                    radius = h * 0.22f,
                    center = moonCenter
                )
                drawCircle(
                    color = Color(0xFFF8FAFC).copy(alpha = 0.85f),
                    radius = h * 0.068f,
                    center = moonCenter
                )
                drawCircle(
                    color = Color(0xFF1F4D7E),
                    radius = h * 0.060f,
                    center = Offset(moonCenter.x + h * 0.026f, moonCenter.y - h * 0.018f)
                )
            }
        }

        // 3 layered mountain / hill silhouettes
        val ridgeColors = if (variant == ScenicVariant.SUNSET) {
            listOf(
                Color(0xFF273859),
                Color(0xFF18263F),
                TwilightNavy
            )
        } else {
            listOf(
                Color(0xFF214672),
                Color(0xFF153050),
                TwilightNavy
            )
        }

        // Back ridge
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.60f)
                quadraticTo(w * 0.22f, h * 0.42f, w * 0.48f, h * 0.58f)
                quadraticTo(w * 0.74f, h * 0.71f, w, h * 0.49f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = ridgeColors[0]
        )

        // Mid ridge
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.67f)
                quadraticTo(w * 0.28f, h * 0.54f, w * 0.56f, h * 0.69f)
                quadraticTo(w * 0.80f, h * 0.79f, w, h * 0.60f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = ridgeColors[1]
        )

        if (variant == ScenicVariant.SUNSET) {
            // Minimalist pine tree silhouettes on left & right mid/foreground ridges
            val midPineColor = ridgeColors[1]
            drawPineTree(w * 0.06f, h * 0.66f, w * 0.045f, h * 0.14f, midPineColor)
            drawPineTree(w * 0.12f, h * 0.64f, w * 0.036f, h * 0.11f, midPineColor)
            drawPineTree(w * 0.90f, h * 0.63f, w * 0.042f, h * 0.13f, midPineColor)
            drawPineTree(w * 0.96f, h * 0.61f, w * 0.036f, h * 0.11f, midPineColor)
        }

        // Foreground ridge
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.78f)
                quadraticTo(w * 0.26f, h * 0.69f, w * 0.55f, h * 0.80f)
                quadraticTo(w * 0.82f, h * 0.89f, w, h * 0.74f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = ridgeColors[2]
        )

        if (variant == ScenicVariant.SUNSET) {
            val frontPineColor = ridgeColors[2]
            drawPineTree(w * 0.04f, h * 0.78f, w * 0.052f, h * 0.16f, frontPineColor)
            drawPineTree(w * 0.10f, h * 0.76f, w * 0.040f, h * 0.12f, frontPineColor)
            drawPineTree(w * 0.86f, h * 0.80f, w * 0.042f, h * 0.12f, frontPineColor)
            drawPineTree(w * 0.93f, h * 0.77f, w * 0.054f, h * 0.16f, frontPineColor)
        }

        // Seamless bottom fade into TwilightNavy canvas
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    TwilightNavy.copy(alpha = 0.72f),
                    TwilightNavy
                ),
                startY = h * 0.72f,
                endY = h
            )
        )
    }
}

private fun DrawScope.drawPineTree(
    centerX: Float,
    baseY: Float,
    width: Float,
    height: Float,
    color: Color
) {
    val halfW = width * 0.5f
    val path = Path().apply {
        // Top tier
        moveTo(centerX, baseY - height)
        lineTo(centerX + halfW * 0.55f, baseY - height * 0.52f)
        lineTo(centerX - halfW * 0.55f, baseY - height * 0.52f)
        close()

        // Middle tier
        moveTo(centerX, baseY - height * 0.72f)
        lineTo(centerX + halfW * 0.80f, baseY - height * 0.25f)
        lineTo(centerX - halfW * 0.80f, baseY - height * 0.25f)
        close()

        // Bottom tier
        moveTo(centerX, baseY - height * 0.45f)
        lineTo(centerX + halfW, baseY + height * 0.12f)
        lineTo(centerX - halfW, baseY + height * 0.12f)
        close()
    }
    drawPath(path = path, color = color)
}
