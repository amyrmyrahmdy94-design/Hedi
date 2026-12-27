package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.ui.theme.LocalPildarColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object SampledBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(8)
    fun get(resId: Int, targetPx: Int): ImageBitmap? = cache.get("$resId:$targetPx")
    fun put(resId: Int, targetPx: Int, bitmap: ImageBitmap) {
        cache.put("$resId:$targetPx", bitmap)
    }
}

@Composable
fun rememberSampledImageBitmap(
    @DrawableRes resId: Int,
    targetPx: Int
): ImageBitmap? {
    val context = LocalContext.current
    val cached = SampledBitmapCache.get(resId, targetPx)
    return produceState<ImageBitmap?>(initialValue = cached, resId, targetPx) {
        if (cached != null) {
            value = cached
            return@produceState
        }
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                val res = context.resources
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeResource(res, resId, bounds)
                var sampleSize = 1
                val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                if (maxSide > targetPx) {
                    while (maxSide / (sampleSize * 2) >= targetPx) {
                        sampleSize *= 2
                    }
                }
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                BitmapFactory.decodeResource(res, resId, opts)?.asImageBitmap()
            }.getOrNull()
        }
        if (decoded != null) {
            SampledBitmapCache.put(resId, targetPx, decoded)
            value = decoded
        }
    }.value
}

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
            val pawBitmap = rememberSampledImageBitmap(
                resId = R.drawable.img_hedi_cat_paw_1797158343788,
                targetPx = 192
            )
            if (pawBitmap != null) {
                Image(
                    bitmap = pawBitmap,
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
    val isDark = LocalPildarColors.current.isDark
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF38E8D3),
            Color(0xFFF6C28B),
            Color(0xFFE58454)
        )
    )
    val bgBrush = if (isDark) {
        Brush.linearGradient(colors = listOf(Color(0xFF472111), Color(0xFF24171D), Color(0xFF172D2B)))
    } else {
        Brush.linearGradient(colors = listOf(Color(0xFF6B3219), Color(0xFF4A263C), Color(0xFF1E4C47)))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(15.dp))
            .background(bgBrush)
            .border(1.5.dp, borderBrush, RoundedCornerShape(15.dp)),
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
            val isObsidian = com.example.ui.theme.LocalPildarColors.current.isObsidianGlass
            val pillShape = RoundedCornerShape(if (isObsidian) 18.dp else 999.dp)
            val pillBg = if (isObsidian) com.example.ui.theme.ObsidianSeeAllBg else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            val pillBorder = if (isObsidian) {
                BorderStroke(1.dp, obsidianBevelledRimBrush(MaterialTheme.colorScheme.primary))
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            }
            val pillTextColor = if (isObsidian) com.example.ui.theme.ObsidianFrostedSilver else MaterialTheme.colorScheme.primary
            Surface(
                shape = pillShape,
                color = pillBg,
                border = pillBorder,
                modifier = Modifier
                    .clip(pillShape)
                    .clickable(onClick = onActionClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = pillTextColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = if (isObsidian) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Cute Cat Paw holding a golden-turquoise Pencil — the signature emblem for the Goals section!
 */
@Composable
fun CatPawWithPencilIcon(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // 1. Diagonal golden-turquoise pencil tucked into the cat paw
        rotate(-34f, pivot = Offset(w * 0.56f, h * 0.44f)) {
            val pLeft = w * 0.44f
            val pTop = h * 0.08f
            val pWidth = w * 0.19f
            val pHeight = h * 0.66f

            // Pink eraser cap at top
            drawRoundRect(
                color = Color(0xFFF28B9C),
                topLeft = Offset(pLeft, pTop),
                size = Size(pWidth, h * 0.11f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            // Metallic ferrule band
            drawRect(
                color = Color(0xFFE7D3BE),
                topLeft = Offset(pLeft, pTop + h * 0.09f),
                size = Size(pWidth, h * 0.06f)
            )
            // Pencil body (warm gold + turquoise stripe)
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFFC86B), Color(0xFFE58454), Color(0xFF2DD4BF)),
                    startX = pLeft,
                    endX = pLeft + pWidth
                ),
                topLeft = Offset(pLeft, pTop + h * 0.15f),
                size = Size(pWidth, pHeight - h * 0.25f)
            )
            // Wooden sharpened cone
            val cone = Path().apply {
                moveTo(pLeft, pTop + pHeight - h * 0.10f)
                lineTo(pLeft + pWidth, pTop + pHeight - h * 0.10f)
                lineTo(pLeft + pWidth * 0.5f, pTop + pHeight + h * 0.11f)
                close()
            }
            drawPath(cone, color = Color(0xFFF7DAB8))
            // Graphite tip
            val tip = Path().apply {
                moveTo(pLeft + pWidth * 0.30f, pTop + pHeight + h * 0.02f)
                lineTo(pLeft + pWidth * 0.70f, pTop + pHeight + h * 0.02f)
                lineTo(pLeft + pWidth * 0.50f, pTop + pHeight + h * 0.11f)
                close()
            }
            drawPath(tip, color = Color(0xFF2D1F1A))
        }

        // 2. Cute fluffy Cat Paw gripping the pencil from bottom-start
        val pawFill = Brush.linearGradient(
            colors = listOf(Color(0xFFFFE7D1), Color(0xFFEBA06F), Color(0xFFD57242))
        )
        val padPink = Color(0xFFF39AA4)

        // Main palm
        val palm = Path().apply {
            moveTo(w * 0.36f, h * 0.54f)
            cubicTo(w * 0.54f, h * 0.52f, w * 0.66f, h * 0.69f, w * 0.61f, h * 0.85f)
            cubicTo(w * 0.56f, h * 0.96f, w * 0.26f, h * 0.96f, w * 0.19f, h * 0.84f)
            cubicTo(w * 0.12f, h * 0.70f, w * 0.22f, h * 0.55f, w * 0.36f, h * 0.54f)
            close()
        }
        drawPath(palm, brush = pawFill)
        // Soft heart-like pink inner pad
        drawOval(
            color = padPink,
            topLeft = Offset(w * 0.27f, h * 0.68f),
            size = Size(w * 0.23f, h * 0.17f)
        )

        // Four cute cat toes hugging around the pencil
        val toes = listOf(
            Triple(Offset(w * 0.14f, h * 0.48f), -26f, Size(w * 0.15f, h * 0.20f)),
            Triple(Offset(w * 0.27f, h * 0.35f), -10f, Size(w * 0.15f, h * 0.20f)),
            Triple(Offset(w * 0.44f, h * 0.36f), 12f, Size(w * 0.15f, h * 0.20f)),
            Triple(Offset(w * 0.56f, h * 0.50f), 28f, Size(w * 0.15f, h * 0.20f))
        )
        toes.forEach { (pos, deg, sz) ->
            rotate(deg, pivot = Offset(pos.x + sz.width / 2f, pos.y + sz.height / 2f)) {
                drawOval(brush = pawFill, topLeft = pos, size = sz)
                drawOval(
                    color = padPink.copy(alpha = 0.85f),
                    topLeft = Offset(pos.x + sz.width * 0.25f, pos.y + sz.height * 0.32f),
                    size = Size(sz.width * 0.50f, sz.height * 0.48f)
                )
            }
        }

        // Tiny gold star sparkle near pencil tip
        drawCircle(color = Color(0xFFFFE699), radius = w * 0.045f, center = Offset(w * 0.84f, h * 0.78f))
    }
}

/**
 * Framed luminous emblem featuring the Cat Paw holding a Pencil for the Goals header & Bento card.
 */
@Composable
fun CatPawWithPencilBadge(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalPildarColors.current.isDark
    val borderBrush = Brush.linearGradient(
        colors = listOf(Color(0xFFFFD48B), Color(0xFFE58454), Color(0xFF2DD4BF))
    )
    val bgBrush = if (isDark) {
        Brush.linearGradient(colors = listOf(Color(0xFF472512), Color(0xFF2A1D18), Color(0xFF1A302D)))
    } else {
        Brush.linearGradient(colors = listOf(Color(0xFF7B3B18), Color(0xFF532C28), Color(0xFF1F4E49)))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(15.dp))
            .background(bgBrush)
            .border(1.5.dp, borderBrush, RoundedCornerShape(15.dp)),
        contentAlignment = Alignment.Center
    ) {
        CatPawWithPencilIcon(size = size * 0.72f)
    }
}

/**
 * Custom animated illustration of a cute Cat-Shaped Ceramic Piggy Bank with a small iridescent
 * Butterfly fluttering above and dropping a gleaming golden coin into the coin slot!
 */
@Composable
fun CatPiggyBankWithButterflyCoin(
    modifier: Modifier = Modifier,
    width: Dp = 108.dp,
    height: Dp = 104.dp
) {
    val transition = rememberInfiniteTransition(label = "butterfly_coin_bob")
    val bobOffset by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )
    val wingFlap by transition.animateFloat(
        initialValue = 0.84f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wing_flap"
    )

    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = this.size.width
        val h = this.size.height
        val bobPx = bobOffset.dp.toPx()

        // 1. Soft floor shadow under the cat piggy bank
        drawOval(
            color = Color(0x33000000),
            topLeft = Offset(w * 0.16f, h * 0.88f),
            size = Size(w * 0.68f, h * 0.09f)
        )

        // 2. Cute curling cat tail on the side
        val tailPath = Path().apply {
            moveTo(w * 0.78f, h * 0.74f)
            cubicTo(w * 0.96f, h * 0.72f, w * 0.96f, h * 0.46f, w * 0.84f, h * 0.48f)
        }
        drawPath(
            path = tailPath,
            brush = Brush.linearGradient(listOf(Color(0xFFE69A6A), Color(0xFFC56A3B))),
            style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
        )

        // 3. Pointed ceramic cat ears atop the piggy bank
        val leftEar = Path().apply {
            moveTo(w * 0.21f, h * 0.52f)
            lineTo(w * 0.24f, h * 0.30f)
            lineTo(w * 0.40f, h * 0.43f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(w * 0.79f, h * 0.52f)
            lineTo(w * 0.76f, h * 0.30f)
            lineTo(w * 0.60f, h * 0.43f)
            close()
        }
        val earFill = Brush.verticalGradient(listOf(Color(0xFFFFD8B8), Color(0xFFE08552)))
        drawPath(leftEar, brush = earFill)
        drawPath(rightEar, brush = earFill)

        // Pink inner ears
        val leftInner = Path().apply {
            moveTo(w * 0.25f, h * 0.48f)
            lineTo(w * 0.27f, h * 0.35f)
            lineTo(w * 0.36f, h * 0.43f)
            close()
        }
        val rightInner = Path().apply {
            moveTo(w * 0.75f, h * 0.48f)
            lineTo(w * 0.73f, h * 0.35f)
            lineTo(w * 0.64f, h * 0.43f)
            close()
        }
        drawPath(leftInner, color = Color(0xFFF49EA8))
        drawPath(rightInner, color = Color(0xFFF49EA8))

        // 4. Plump ceramic Cat Piggy Bank body
        val bodyBrush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF0DF), Color(0xFFF3B88C), Color(0xFFCD6C3C)),
            center = Offset(w * 0.42f, h * 0.56f),
            radius = w * 0.48f
        )
        drawOval(
            brush = bodyBrush,
            topLeft = Offset(w * 0.16f, h * 0.41f),
            size = Size(w * 0.68f, h * 0.48f)
        )
        // Rim highlight around ceramic body
        drawOval(
            color = Color(0x66FFF4E6),
            topLeft = Offset(w * 0.16f, h * 0.41f),
            size = Size(w * 0.68f, h * 0.48f),
            style = Stroke(width = 1.4.dp.toPx())
        )
        // Little stubby ceramic paws at bottom
        drawRoundRect(
            color = Color(0xFFE7A275),
            topLeft = Offset(w * 0.26f, h * 0.81f),
            size = Size(w * 0.14f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = Color(0xFFE7A275),
            topLeft = Offset(w * 0.60f, h * 0.81f),
            size = Size(w * 0.14f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Glossy ceramic specular gleam on cheek/shoulder
        drawOval(
            color = Color(0x55FFFFFF),
            topLeft = Offset(w * 0.24f, h * 0.48f),
            size = Size(w * 0.14f, h * 0.07f)
        )

        // 5. Coin slot right on top of the cat piggy bank!
        drawRoundRect(
            color = Color(0xFF3E1C0D),
            topLeft = Offset(w * 0.39f, h * 0.435f),
            size = Size(w * 0.22f, h * 0.048f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
        )
        drawRoundRect(
            color = Color(0xAAFFE4C4),
            topLeft = Offset(w * 0.39f, h * 0.435f),
            size = Size(w * 0.22f, h * 0.048f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f),
            style = Stroke(width = 0.9.dp.toPx())
        )

        // 6. Cute Cat Face on the piggy bank (happy eyes, pink nose, tiny smile, whiskers, blush)
        val faceInk = Color(0xFF422114)
        val eyeL = Path().apply {
            moveTo(w * 0.32f, h * 0.64f)
            quadraticTo(w * 0.37f, h * 0.58f, w * 0.42f, h * 0.64f)
        }
        val eyeR = Path().apply {
            moveTo(w * 0.58f, h * 0.64f)
            quadraticTo(w * 0.63f, h * 0.58f, w * 0.68f, h * 0.64f)
        }
        drawPath(eyeL, color = faceInk, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawPath(eyeR, color = faceInk, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

        // Rosy blush circles
        drawCircle(color = Color(0x77F07B84), radius = w * 0.055f, center = Offset(w * 0.29f, h * 0.69f))
        drawCircle(color = Color(0x77F07B84), radius = w * 0.055f, center = Offset(w * 0.71f, h * 0.69f))

        // Cute tiny pink nose + ":3" cat smile
        drawOval(
            color = Color(0xFFEA7682),
            topLeft = Offset(w * 0.468f, h * 0.665f),
            size = Size(w * 0.064f, h * 0.045f)
        )
        val mouth = Path().apply {
            moveTo(w * 0.44f, h * 0.72f)
            quadraticTo(w * 0.47f, h * 0.76f, w * 0.50f, h * 0.72f)
            quadraticTo(w * 0.53f, h * 0.76f, w * 0.56f, h * 0.72f)
        }
        drawPath(mouth, color = faceInk, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round))

        // Whiskers
        val ws = 1.2.dp.toPx()
        drawLine(faceInk.copy(alpha = 0.65f), Offset(w * 0.14f, h * 0.64f), Offset(w * 0.24f, h * 0.66f), ws, StrokeCap.Round)
        drawLine(faceInk.copy(alpha = 0.65f), Offset(w * 0.14f, h * 0.71f), Offset(w * 0.24f, h * 0.70f), ws, StrokeCap.Round)
        drawLine(faceInk.copy(alpha = 0.65f), Offset(w * 0.86f, h * 0.64f), Offset(w * 0.76f, h * 0.66f), ws, StrokeCap.Round)
        drawLine(faceInk.copy(alpha = 0.65f), Offset(w * 0.86f, h * 0.71f), Offset(w * 0.76f, h * 0.70f), ws, StrokeCap.Round)

        // 7. Gleaming Golden Coin dropping into the slot (gently animated!)
        val coinCenter = Offset(w * 0.50f, h * 0.34f + bobPx)
        val coinRadius = w * 0.095f
        // Warm golden halo around coin
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FFD966), Color.Transparent),
                center = coinCenter,
                radius = coinRadius * 1.9f
            ),
            radius = coinRadius * 1.9f,
            center = coinCenter
        )
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF0A6), Color(0xFFF5B52E), Color(0xFFD98218)),
                start = Offset(coinCenter.x - coinRadius, coinCenter.y - coinRadius),
                end = Offset(coinCenter.x + coinRadius, coinCenter.y + coinRadius)
            ),
            radius = coinRadius,
            center = coinCenter
        )
        drawCircle(
            color = Color(0xFFFFF8D6),
            radius = coinRadius * 0.72f,
            center = coinCenter,
            style = Stroke(width = 1.dp.toPx())
        )

        // 8. Small Iridescent Butterfly carrying & guiding the golden coin from above!
        val bfCx = w * 0.52f
        val bfCy = h * 0.16f + bobPx * 0.85f
        val bfW = w * 0.34f * wingFlap
        val bfH = h * 0.22f

        val bfUpperBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF38E8D3), Color(0xFFEA8B55), Color(0xFFFFD38C)),
            start = Offset(bfCx - bfW / 2f, bfCy - bfH / 2f),
            end = Offset(bfCx + bfW / 2f, bfCy + bfH / 2f)
        )
        val bfLowerBrush = Brush.linearGradient(
            colors = listOf(Color(0xFFF07B84), Color(0xFFE58454), Color(0xFF2DD4BF)),
            start = Offset(bfCx - bfW / 2f, bfCy + bfH / 2f),
            end = Offset(bfCx + bfW / 2f, bfCy - bfH / 2f)
        )

        rotate(-10f, pivot = Offset(bfCx, bfCy)) {
            val lUp = Path().apply {
                moveTo(bfCx, bfCy)
                cubicTo(bfCx - bfW * 0.22f, bfCy - bfH * 0.75f, bfCx - bfW * 0.62f, bfCy - bfH * 0.45f, bfCx - bfW * 0.46f, bfCy + bfH * 0.04f)
                close()
            }
            val rUp = Path().apply {
                moveTo(bfCx, bfCy)
                cubicTo(bfCx + bfW * 0.22f, bfCy - bfH * 0.75f, bfCx + bfW * 0.62f, bfCy - bfH * 0.45f, bfCx + bfW * 0.46f, bfCy + bfH * 0.04f)
                close()
            }
            val lLow = Path().apply {
                moveTo(bfCx, bfCy + bfH * 0.04f)
                cubicTo(bfCx - bfW * 0.45f, bfCy + bfH * 0.10f, bfCx - bfW * 0.32f, bfCy + bfH * 0.56f, bfCx - bfW * 0.10f, bfCy + bfH * 0.44f)
                close()
            }
            val rLow = Path().apply {
                moveTo(bfCx, bfCy + bfH * 0.04f)
                cubicTo(bfCx + bfW * 0.45f, bfCy + bfH * 0.10f, bfCx + bfW * 0.32f, bfCy + bfH * 0.56f, bfCx + bfW * 0.10f, bfCy + bfH * 0.44f)
                close()
            }
            drawPath(lLow, brush = bfLowerBrush)
            drawPath(rLow, brush = bfLowerBrush)
            drawPath(lUp, brush = bfUpperBrush)
            drawPath(rUp, brush = bfUpperBrush)
            // Butterfly luminous body & tiny sparkles
            drawLine(
                color = Color(0xFFFFE4C4),
                start = Offset(bfCx, bfCy - bfH * 0.28f),
                end = Offset(bfCx, bfCy + bfH * 0.34f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        // Sparkle dots near butterfly wings
        drawCircle(color = Color(0xDDFFF3B0), radius = 1.8.dp.toPx(), center = Offset(w * 0.30f, h * 0.13f + bobPx * 0.5f))
        drawCircle(color = Color(0xCC5CEAD8), radius = 1.5.dp.toPx(), center = Offset(w * 0.74f, h * 0.18f - bobPx * 0.5f))
    }
}

/**
 * Unified Hedi Bank top page header inspired directly by the Home screen's iconic header:
 * Features a signature Hedi Bank emblem (Cat Paw, Cat Paw with Pencil, or Iridescent Butterfly),
 * expressive title & subtitle, warm sunset-copper accent underline, and optional trailing actions.
 */
@Composable
fun HediBrandPageHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backTestTag: String? = null,
    badgeContent: @Composable () -> Unit = {
        BlendedCatPawBadge(size = 44.dp, showCatEars = true)
    },
    trailingContent: (@Composable () -> Unit)? = null
) {
    val isDark = LocalPildarColors.current.isDark
    val accentLineBrush = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.75f else 0.85f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
            Color.Transparent
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .let { m -> if (backTestTag != null) m.then(Modifier.testTag(backTestTag)) else m }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                }
                badgeContent()
                Spacer(modifier = Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingContent()
            }
        }

        // Delicate Hedi Bank sunset copper-to-turquoise horizon rim line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(accentLineBrush)
        )
    }
}
