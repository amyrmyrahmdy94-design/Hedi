package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startYOffset: Float,
    val fallSpeed: Float,
    val driftAmplitude: Float,
    val driftFreq: Float,
    val rotationSpeed: Float,
    val baseAngle: Float,
    val widthDp: Float,
    val heightDp: Float,
    val isCircle: Boolean,
    val color: Color
)

private val pastelConfettiColors = listOf(
    Color(0xFFFFB7C5), // Pastel Blush
    Color(0xFF98E2C6), // Pastel Mint
    Color(0xFFCDB4DB), // Pastel Lavender
    Color(0xFFFDE4A6), // Pastel Buttercream
    Color(0xFFA7D8F5), // Pastel Baby Sky
    Color(0xFFFFC9A9), // Pastel Peach
    Color(0xFFFFADAD)  // Pastel Coral
)

/**
 * Full-screen non-blocking pastel confetti & sparkle burst shown when a financial goal
 * or task/note is completed.
 */
@Composable
fun CelebrationConfettiOverlay(
    triggerId: Long,
    message: String?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (triggerId <= 0L) return

    val progress = remember(triggerId) { Animatable(0f) }
    val particles = remember(triggerId) {
        val rng = Random(triggerId)
        List(58) { idx ->
            ConfettiParticle(
                xFraction = rng.nextFloat().coerceIn(0.03f, 0.97f),
                startYOffset = -0.05f - rng.nextFloat() * 0.25f,
                fallSpeed = 0.72f + rng.nextFloat() * 0.65f,
                driftAmplitude = 10f + rng.nextFloat() * 26f,
                driftFreq = 2f + rng.nextFloat() * 3.5f,
                rotationSpeed = (if (rng.nextBoolean()) 1f else -1f) * (160f + rng.nextFloat() * 240f),
                baseAngle = rng.nextFloat() * 360f,
                widthDp = 6f + rng.nextFloat() * 6f,
                heightDp = 4f + rng.nextFloat() * 7f,
                isCircle = idx % 3 == 0,
                color = pastelConfettiColors[idx % pastelConfettiColors.size]
            )
        }
    }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearOutSlowInEasing)
        )
        onFinished()
    }

    val t = progress.value
    val fadeAlpha = when {
        t < 0.72f -> 1f
        else -> ((1f - t) / 0.28f).coerceIn(0f, 1f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val yNorm = p.startYOffset + t * p.fallSpeed * 1.18f
                val xCenter = size.width * p.xFraction + sin(t * Math.PI * p.driftFreq).toFloat() * p.driftAmplitude
                val yCenter = size.height * yNorm
                val angle = p.baseAngle + t * p.rotationSpeed
                val color = p.color.copy(alpha = fadeAlpha)
                if (yCenter in -60f..(size.height + 60f)) {
                    if (p.isCircle) {
                        drawCircle(
                            color = color,
                            radius = (p.widthDp * 0.55f).dp.toPx(),
                            center = Offset(xCenter, yCenter)
                        )
                    } else {
                        rotate(degrees = angle, pivot = Offset(xCenter, yCenter)) {
                            val w = p.widthDp.dp.toPx()
                            val h = p.heightDp.dp.toPx()
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(xCenter - w / 2f, yCenter - h / 2f),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        if (!message.isNullOrBlank()) {
            val pillAlpha = when {
                t < 0.14f -> (t / 0.14f).coerceIn(0f, 1f)
                t > 0.76f -> ((1f - t) / 0.24f).coerceIn(0f, 1f)
                else -> 1f
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f * pillAlpha),
                border = BorderStroke(
                    1.3.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.6f * pillAlpha)
                ),
                shadowElevation = if (pillAlpha > 0.5f) 8.dp else 0.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 24.dp, end = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = pillAlpha),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = pillAlpha)
                    )
                }
            }
        }
    }
}
