package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Framed luminous Hedi Bank Cat-Crest Shield Emblem with pointed cat ears, subtle whiskers,
 * and blended cat paw artwork inside, matching the warm copper crest in the mockup.
 */
@Composable
fun BlendedCatPawBadge(
    size: Dp = 54.dp,
    showCatEars: Boolean = true,
    modifier: Modifier = Modifier
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFF6C28B),
            Color(0xFFE58454),
            Color(0xFFB55A2E)
        )
    )
    Box(
        modifier = modifier.size(width = size + 6.dp, height = if (showCatEars) size + 8.dp else size),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (showCatEars) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val w = this.size.width
                val h = this.size.height
                val strokePx = 1.5.dp.toPx()

                // Pointed cat ears rising cleanly above the emblem
                val leftEar = Path().apply {
                    moveTo(w * 0.16f, h * 0.25f)
                    lineTo(w * 0.21f, h * 0.03f)
                    lineTo(w * 0.40f, h * 0.18f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(w * 0.84f, h * 0.25f)
                    lineTo(w * 0.79f, h * 0.03f)
                    lineTo(w * 0.60f, h * 0.18f)
                    close()
                }
                drawPath(leftEar, color = Color(0xFF33190E))
                drawPath(rightEar, color = Color(0xFF33190E))
                drawPath(leftEar, brush = borderBrush, style = Stroke(width = strokePx, join = StrokeJoin.Round))
                drawPath(rightEar, brush = borderBrush, style = Stroke(width = strokePx, join = StrokeJoin.Round))

                // Delicate copper cat whiskers extending on both sides
                val whiskerColor = Color(0xCCE58454)
                val whiskerStroke = 1.1.dp.toPx()
                drawLine(whiskerColor, Offset(w * 0.02f, h * 0.52f), Offset(w * 0.13f, h * 0.55f), whiskerStroke, StrokeCap.Round)
                drawLine(whiskerColor, Offset(w * 0.03f, h * 0.65f), Offset(w * 0.14f, h * 0.63f), whiskerStroke, StrokeCap.Round)
                drawLine(whiskerColor, Offset(w * 0.98f, h * 0.52f), Offset(w * 0.87f, h * 0.55f), whiskerStroke, StrokeCap.Round)
                drawLine(whiskerColor, Offset(w * 0.97f, h * 0.65f), Offset(w * 0.86f, h * 0.63f), whiskerStroke, StrokeCap.Round)
            }
        }

        Box(
            modifier = Modifier
                .size(size - 2.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 22.dp, bottomEnd = 22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF3B1C0E), Color(0xFF1F110B))
                    )
                )
                .border(
                    width = 1.6.dp,
                    brush = borderBrush,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hedi_cat_paw_1797158343788),
                contentDescription = "نشان پنجه گربه ترکیبی Hedi Bank",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.5.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 19.dp, bottomEnd = 19.dp))
            )
        }
    }
}

/**
 * Cute pointed pair of cat ears drawn cleanly on Canvas, used to top the
 * indigo search bar and the featured copper Bento card.
 */
@Composable
fun CatEarsPairDecoration(
    earFillColor: Color,
    innerEarColor: Color,
    borderColor: Color,
    width: Dp = 44.dp,
    height: Dp = 15.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = this.size.width
        val h = this.size.height

        fun drawEar(baseLeftX: Float, tipX: Float, baseRightX: Float) {
            val outer = Path().apply {
                moveTo(baseLeftX, h)
                quadraticTo(tipX - (tipX - baseLeftX) * 0.15f, h * 0.12f, tipX, h * 0.05f)
                quadraticTo(tipX + (baseRightX - tipX) * 0.15f, h * 0.12f, baseRightX, h)
                close()
            }
            val inner = Path().apply {
                moveTo(baseLeftX + (baseRightX - baseLeftX) * 0.25f, h)
                lineTo(tipX, h * 0.34f)
                lineTo(baseRightX - (baseRightX - baseLeftX) * 0.25f, h)
                close()
            }
            drawPath(outer, color = earFillColor)
            drawPath(inner, color = innerEarColor)
            drawPath(
                path = outer,
                color = borderColor,
                style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        drawEar(w * 0.04f, w * 0.22f, w * 0.45f)
        drawEar(w * 0.55f, w * 0.78f, w * 0.96f)
    }
}

/**
 * Custom iridescent Butterfly icon drawn cleanly on Canvas for the Notes & Calculator sections.
 * Rich jewel-tone copper, turquoise, rose, and warm gold gradients with luminous wing spots.
 */
@Composable
fun BeautifulButterflyIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.52f

        // Soft warm aura glow behind wings
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x40F6C28B), Color(0x142DD4BF), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(cx, cy)
        )

        val upperWingBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF38E8D3), Color(0xFFEA8B55), Color(0xFFFFD38C)),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        val lowerWingBrush = Brush.linearGradient(
            colors = listOf(Color(0xFFF07B84), Color(0xFFE58454), Color(0xFF2DD4BF)),
            start = Offset(0f, h),
            end = Offset(w, 0f)
        )

        val leftUpper = Path().apply {
            moveTo(cx, cy - h * 0.05f)
            cubicTo(cx - w * 0.14f, h * 0.06f, w * 0.02f, h * 0.12f, w * 0.09f, cy - h * 0.02f)
            cubicTo(w * 0.11f, cy + h * 0.11f, cx - w * 0.10f, cy + h * 0.08f, cx, cy + h * 0.02f)
            close()
        }
        val rightUpper = Path().apply {
            moveTo(cx, cy - h * 0.05f)
            cubicTo(cx + w * 0.14f, h * 0.06f, w * 0.98f, h * 0.12f, w * 0.91f, cy - h * 0.02f)
            cubicTo(w * 0.89f, cy + h * 0.11f, cx + w * 0.10f, cy + h * 0.08f, cx, cy + h * 0.02f)
            close()
        }
        val leftLower = Path().apply {
            moveTo(cx, cy + h * 0.02f)
            cubicTo(cx - w * 0.25f, cy + h * 0.04f, w * 0.13f, h * 0.78f, w * 0.28f, h * 0.87f)
            cubicTo(w * 0.41f, h * 0.91f, cx - w * 0.04f, cy + h * 0.22f, cx, cy + h * 0.14f)
            close()
        }
        val rightLower = Path().apply {
            moveTo(cx, cy + h * 0.02f)
            cubicTo(cx + w * 0.25f, cy + h * 0.04f, w * 0.87f, h * 0.78f, w * 0.72f, h * 0.87f)
            cubicTo(w * 0.59f, h * 0.91f, cx + w * 0.04f, cy + h * 0.22f, cx, cy + h * 0.14f)
            close()
        }

        drawPath(leftLower, brush = lowerWingBrush)
        drawPath(rightLower, brush = lowerWingBrush)
        drawPath(leftUpper, brush = upperWingBrush)
        drawPath(rightUpper, brush = upperWingBrush)

        // Delicate luminous rim on upper wings
        val rimStroke = Stroke(width = w * 0.024f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(leftUpper, color = Color(0x66FFF4E0), style = rimStroke)
        drawPath(rightUpper, color = Color(0x66FFF4E0), style = rimStroke)

        // Shimmering wing accent pearls
        drawCircle(color = Color(0xDDFFF9F0), radius = w * 0.048f, center = Offset(w * 0.26f, h * 0.36f))
        drawCircle(color = Color(0xDDFFF9F0), radius = w * 0.048f, center = Offset(w * 0.74f, h * 0.36f))
        drawCircle(color = Color(0xAAFFE4B8), radius = w * 0.028f, center = Offset(w * 0.32f, h * 0.69f))
        drawCircle(color = Color(0xAAFFE4B8), radius = w * 0.028f, center = Offset(w * 0.68f, h * 0.69f))

        drawLine(
            color = Color(0xFFFFE4C4),
            start = Offset(cx, cy - h * 0.18f),
            end = Offset(cx, cy + h * 0.24f),
            strokeWidth = w * 0.072f,
            cap = StrokeCap.Round
        )

        val leftAnt = Path().apply {
            moveTo(cx - w * 0.02f, cy - h * 0.17f)
            quadraticTo(cx - w * 0.10f, h * 0.09f, cx - w * 0.19f, h * 0.11f)
        }
        val rightAnt = Path().apply {
            moveTo(cx + w * 0.02f, cy - h * 0.17f)
            quadraticTo(cx + w * 0.10f, h * 0.09f, cx + w * 0.19f, h * 0.11f)
        }
        drawPath(leftAnt, color = Color(0xFFFFD8A8), style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
        drawPath(rightAnt, color = Color(0xFFFFD8A8), style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
    }
}

/**
 * Framed luminous Iridescent Butterfly Emblem — the signature counterpart to BlendedCatPawBadge
 * used in the Calculator and Notes/Tasks screens.
 */
@Composable
fun IridescentButterflyBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF38E8D3),
            Color(0xFFF6C28B),
            Color(0xFFE58454)
        )
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF472111), Color(0xFF24171D), Color(0xFF172D2B))
                )
            )
            .border(1.4.dp, borderBrush, RoundedCornerShape(15.dp)),
        contentAlignment = Alignment.Center
    ) {
        BeautifulButterflyIcon(size = size * 0.66f)
    }
}

/**
 * Translucent stylized Butterfly watermark — counterpart to BlendedCatPawVectorIcon
 * for subtle decorative accents on Calculator displays, Notes cards, and section headers.
 */
@Composable
fun SoftButterflyWatermark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color? = null,
    rotationDeg: Float = -14f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h * 0.52f
        val wingBrush = if (tint != null) {
            Brush.linearGradient(colors = listOf(tint, tint.copy(alpha = tint.alpha * 0.7f)))
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0x552DD4BF), Color(0x66E58454), Color(0x55F6C28B))
            )
        }

        rotate(rotationDeg, pivot = Offset(cx, cy)) {
            val leftUpper = Path().apply {
                moveTo(cx, cy - h * 0.05f)
                cubicTo(cx - w * 0.14f, h * 0.08f, w * 0.04f, h * 0.14f, w * 0.11f, cy - h * 0.02f)
                cubicTo(w * 0.14f, cy + h * 0.10f, cx - w * 0.10f, cy + h * 0.08f, cx, cy + h * 0.02f)
                close()
            }
            val rightUpper = Path().apply {
                moveTo(cx, cy - h * 0.05f)
                cubicTo(cx + w * 0.14f, h * 0.08f, w * 0.96f, h * 0.14f, w * 0.89f, cy - h * 0.02f)
                cubicTo(w * 0.86f, cy + h * 0.10f, cx + w * 0.10f, cy + h * 0.08f, cx, cy + h * 0.02f)
                close()
            }
            val leftLower = Path().apply {
                moveTo(cx, cy + h * 0.02f)
                cubicTo(cx - w * 0.24f, cy + h * 0.05f, w * 0.16f, h * 0.78f, w * 0.30f, h * 0.86f)
                cubicTo(w * 0.42f, h * 0.89f, cx - w * 0.04f, cy + h * 0.22f, cx, cy + h * 0.14f)
                close()
            }
            val rightLower = Path().apply {
                moveTo(cx, cy + h * 0.02f)
                cubicTo(cx + w * 0.24f, cy + h * 0.05f, w * 0.84f, h * 0.78f, w * 0.70f, h * 0.86f)
                cubicTo(w * 0.58f, h * 0.89f, cx + w * 0.04f, cy + h * 0.22f, cx, cy + h * 0.14f)
                close()
            }
            drawPath(leftLower, brush = wingBrush)
            drawPath(rightLower, brush = wingBrush)
            drawPath(leftUpper, brush = wingBrush)
            drawPath(rightUpper, brush = wingBrush)
            drawLine(
                brush = wingBrush,
                start = Offset(cx, cy - h * 0.16f),
                end = Offset(cx, cy + h * 0.22f),
                strokeWidth = w * 0.065f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Multi-tone or tinted Cat Paw Canvas icon — used for the active Home tab,
 * section headers, featured Notes card, and subtle card corner watermarks.
 */
@Composable
fun BlendedCatPawVectorIcon(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color? = null,
    rotationDeg: Float = 0f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val padBrush = if (tint != null) {
            Brush.linearGradient(colors = listOf(tint, tint))
        } else {
            Brush.linearGradient(colors = listOf(Color(0xFFFFDEC2), Color(0xFFE58454), Color(0xFFEDB44C)))
        }
        val toeBrush = if (tint != null) {
            Brush.linearGradient(colors = listOf(tint, tint))
        } else {
            Brush.linearGradient(colors = listOf(Color(0xFFFFE6CE), Color(0xFFE58454)))
        }

        rotate(rotationDeg, pivot = Offset(w / 2f, h / 2f)) {
            val palm = Path().apply {
                moveTo(w * 0.50f, h * 0.44f)
                cubicTo(w * 0.66f, h * 0.44f, w * 0.80f, h * 0.64f, w * 0.76f, h * 0.80f)
                cubicTo(w * 0.72f, h * 0.92f, w * 0.58f, h * 0.88f, w * 0.50f, h * 0.84f)
                cubicTo(w * 0.42f, h * 0.88f, w * 0.28f, h * 0.92f, w * 0.24f, h * 0.80f)
                cubicTo(w * 0.20f, h * 0.64f, w * 0.34f, h * 0.44f, w * 0.50f, h * 0.44f)
                close()
            }
            drawPath(palm, brush = padBrush)

            rotate(-22f, pivot = Offset(w * 0.19f, h * 0.45f)) {
                drawOval(brush = toeBrush, topLeft = Offset(w * 0.10f, h * 0.34f), size = Size(w * 0.18f, h * 0.23f))
            }
            rotate(-8f, pivot = Offset(w * 0.38f, h * 0.25f)) {
                drawOval(brush = toeBrush, topLeft = Offset(w * 0.29f, h * 0.13f), size = Size(w * 0.18f, h * 0.24f))
            }
            rotate(8f, pivot = Offset(w * 0.62f, h * 0.25f)) {
                drawOval(brush = toeBrush, topLeft = Offset(w * 0.53f, h * 0.13f), size = Size(w * 0.18f, h * 0.24f))
            }
            rotate(22f, pivot = Offset(w * 0.81f, h * 0.45f)) {
                drawOval(brush = toeBrush, topLeft = Offset(w * 0.72f, h * 0.34f), size = Size(w * 0.18f, h * 0.23f))
            }
        }
    }
}

/**
 * Cozy curled-up sleeping tabby kitten illustration drawn cleanly on Canvas
 * for the Bento card corner (matching the mockup's sleeping kitten accent).
 */
@Composable
fun CuteSleepingKittenArt(
    modifier: Modifier = Modifier,
    width: Dp = 56.dp,
    height: Dp = 32.dp
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = this.size.width
        val h = this.size.height
        val furWarm = Color(0xFFB59A84)
        val furCream = Color(0xFFD7C2AE)
        val stripeBrown = Color(0xFF5D4334)
        val earPink = Color(0xFFD6907E)

        // Curled sleeping body
        drawOval(
            color = furWarm,
            topLeft = Offset(w * 0.24f, h * 0.34f),
            size = Size(w * 0.66f, h * 0.56f)
        )
        // Soft tabby stripes on back
        drawLine(stripeBrown, Offset(w * 0.48f, h * 0.38f), Offset(w * 0.52f, h * 0.56f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(stripeBrown, Offset(w * 0.60f, h * 0.36f), Offset(w * 0.64f, h * 0.55f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(stripeBrown, Offset(w * 0.72f, h * 0.40f), Offset(w * 0.74f, h * 0.56f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)

        // Curled tail wrapping around
        val tail = Path().apply {
            moveTo(w * 0.86f, h * 0.62f)
            cubicTo(w * 0.98f, h * 0.74f, w * 0.84f, h * 0.95f, w * 0.56f, h * 0.88f)
        }
        drawPath(tail, color = furCream, style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round))

        // Little round sleeping head
        drawCircle(color = furCream, radius = h * 0.32f, center = Offset(w * 0.28f, h * 0.60f))
        // Pointed kitten ears
        val earL = Path().apply {
            moveTo(w * 0.14f, h * 0.45f)
            lineTo(w * 0.18f, h * 0.16f)
            lineTo(w * 0.27f, h * 0.36f)
            close()
        }
        val earR = Path().apply {
            moveTo(w * 0.29f, h * 0.36f)
            lineTo(w * 0.38f, h * 0.16f)
            lineTo(w * 0.42f, h * 0.45f)
            close()
        }
        drawPath(earL, color = furWarm)
        drawPath(earR, color = furWarm)
        drawCircle(color = earPink, radius = 1.8.dp.toPx(), center = Offset(w * 0.20f, h * 0.32f))
        drawCircle(color = earPink, radius = 1.8.dp.toPx(), center = Offset(w * 0.36f, h * 0.32f))

        // Happy closed sleeping eyes (gentle U curves)
        val eyeL = Path().apply {
            moveTo(w * 0.19f, h * 0.60f)
            quadraticTo(w * 0.23f, h * 0.68f, w * 0.26f, h * 0.60f)
        }
        val eyeR = Path().apply {
            moveTo(w * 0.30f, h * 0.60f)
            quadraticTo(w * 0.34f, h * 0.68f, w * 0.37f, h * 0.60f)
        }
        drawPath(eyeL, color = stripeBrown, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
        drawPath(eyeR, color = stripeBrown, style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round))
        // Tiny pink nose
        drawCircle(color = earPink, radius = 1.5.dp.toPx(), center = Offset(w * 0.28f, h * 0.68f))
    }
}

/**
 * Playful peeking kitten illustration for Bento card corner accent.
 */
@Composable
fun CutePlayfulKittenArt(
    modifier: Modifier = Modifier,
    width: Dp = 48.dp,
    height: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = this.size.width
        val h = this.size.height
        val furWarm = Color(0xFFB59A84)
        val furCream = Color(0xFFDFC9B4)
        val stripeBrown = Color(0xFF533A2C)
        val nosePink = Color(0xFFE08C7E)

        // Tail curling up playfully
        val tail = Path().apply {
            moveTo(w * 0.26f, h * 0.72f)
            cubicTo(w * 0.04f, h * 0.56f, w * 0.08f, h * 0.18f, w * 0.22f, h * 0.24f)
        }
        drawPath(tail, color = furWarm, style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))

        // Compact sitting body
        drawOval(color = furWarm, topLeft = Offset(w * 0.22f, h * 0.44f), size = Size(w * 0.48f, h * 0.48f))
        // Round head
        drawCircle(color = furCream, radius = h * 0.26f, center = Offset(w * 0.64f, h * 0.50f))
        // Ears
        val earL = Path().apply {
            moveTo(w * 0.48f, h * 0.38f)
            lineTo(w * 0.52f, h * 0.12f)
            lineTo(w * 0.62f, h * 0.30f)
            close()
        }
        val earR = Path().apply {
            moveTo(w * 0.66f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.38f)
            close()
        }
        drawPath(earL, color = furWarm)
        drawPath(earR, color = furWarm)

        // Cute eyes & nose
        drawCircle(color = stripeBrown, radius = 1.9.dp.toPx(), center = Offset(w * 0.58f, h * 0.49f))
        drawCircle(color = stripeBrown, radius = 1.9.dp.toPx(), center = Offset(w * 0.72f, h * 0.49f))
        drawCircle(color = Color.White, radius = 0.7.dp.toPx(), center = Offset(w * 0.57f, h * 0.47f))
        drawCircle(color = Color.White, radius = 0.7.dp.toPx(), center = Offset(w * 0.71f, h * 0.47f))
        drawCircle(color = nosePink, radius = 1.4.dp.toPx(), center = Offset(w * 0.65f, h * 0.56f))
    }
}

/**
 * Cute subtle cat-fish silhouette watermark for Bento card corners.
 */
@Composable
fun CuteFishSilhouetteIcon(
    color: Color,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val body = Path().apply {
            moveTo(w * 0.12f, h * 0.50f)
            quadraticTo(w * 0.42f, h * 0.18f, w * 0.72f, h * 0.50f)
            quadraticTo(w * 0.42f, h * 0.82f, w * 0.12f, h * 0.50f)
            close()
        }
        val tail = Path().apply {
            moveTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.92f, h * 0.28f)
            lineTo(w * 0.88f, h * 0.50f)
            lineTo(w * 0.92f, h * 0.72f)
            close()
        }
        drawPath(body, color = color)
        drawPath(tail, color = color)
        drawCircle(color = Color(0xFF1A130E), radius = w * 0.055f, center = Offset(w * 0.30f, h * 0.46f))
    }
}

/**
 * Cat-themed section header matching the mockup:
 * Glowing warm copper Cat Paw icon + bold title on start,
 * warm copper-outlined "مشاهده همه ←" pill on end.
 */
@Composable
fun HediSectionHeader(
    title: String,
    icon: ImageVector,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BlendedCatPawVectorIcon(
                size = 24.dp,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (actionLabel != null && onActionClick != null) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onActionClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
