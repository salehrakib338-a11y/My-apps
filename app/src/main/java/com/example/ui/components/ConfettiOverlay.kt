package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startYOffset: Float,
    val speedMultiplier: Float,
    val driftX: Float,
    val rotationSpeed: Float,
    val sizeDp: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun ConfettiOverlay(
    burstNonce: Int,
    modifier: Modifier = Modifier
) {
    if (burstNonce <= 0) return

    val progress = remember(burstNonce) { Animatable(0f) }
    val particles = remember(burstNonce) {
        val colors = listOf(
            Color(0xFF2563EB),
            Color(0xFFDB2777),
            Color(0xFF059669),
            Color(0xFFF59E0B),
            Color(0xFF7C3AED),
            Color(0xFF06B6D4)
        )
        List(44) { idx ->
            val rnd = Random(burstNonce * 131 + idx)
            ConfettiParticle(
                xFraction = rnd.nextFloat(),
                startYOffset = -rnd.nextFloat() * 0.25f,
                speedMultiplier = 0.75f + rnd.nextFloat() * 0.65f,
                driftX = (rnd.nextFloat() - 0.5f) * 180f,
                rotationSpeed = (rnd.nextFloat() - 0.5f) * 540f,
                sizeDp = 7f + rnd.nextFloat() * 7f,
                color = colors[idx % colors.size],
                isCircle = idx % 3 == 0
            )
        }
    }

    LaunchedEffect(burstNonce) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1750, easing = LinearEasing)
        )
    }

    if (progress.value >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = (1f - (t - 0.7f).coerceAtLeast(0f) / 0.3f).coerceIn(0f, 1f)
        particles.forEach { p ->
            val y = (p.startYOffset + t * 1.3f * p.speedMultiplier) * size.height
            val x = p.xFraction * size.width + sin(t * 6.28f) * 28f + p.driftX * t
            val pxSize = p.sizeDp * density
            val colorWithAlpha = p.color.copy(alpha = alpha)

            if (p.isCircle) {
                drawCircle(
                    color = colorWithAlpha,
                    radius = pxSize * 0.5f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                    drawRect(
                        color = colorWithAlpha,
                        topLeft = Offset(x - pxSize * 0.5f, y - pxSize * 0.3f),
                        size = Size(pxSize, pxSize * 0.6f)
                    )
                }
            }
        }
    }
}
