package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianFrostedSilver
import com.example.ui.theme.ObsidianGlassCardEnd
import com.example.ui.theme.ObsidianGlassCardMid
import com.example.ui.theme.ObsidianGlassCardStart
import com.example.ui.theme.ObsidianIceBlue
import com.example.ui.theme.ObsidianRimMidDark
import com.example.ui.theme.ObsidianRimMidLight
import com.example.ui.theme.ObsidianRimTopLeft
import com.example.ui.theme.ObsidianVoid
import kotlin.math.PI
import kotlin.math.sin

const val OBSIDIAN_GLOW_INTENSITY = 0.28f

/**
 * Full-bleed Flowing Silk Background for the Obsidian Glass ("شیشه‌ای") theme.
 * Draws translucent silver-gray and steel-blue Bezier ribbon waves on #05070A,
 * glossy silver-to-ice-blue rim lines along top/mid/bottom wave edges, and two
 * restrained static radial ice-blue ambient glows (alpha 0.18–0.24).
 * Uses only Brush, Path, and drawWithCache — zero Modifier.blur (API 24+ safe).
 */
@Composable
fun FlowingSilkBackground(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "obsidian_silk_transition")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "obsidian_silk_phase"
    )

    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height

            val topGlowCenter = Offset(w * 0.84f, h * 0.08f)
            val topGlowRadius = w * 0.92f
            val topGlowBrush = Brush.radialGradient(
                colors = listOf(ObsidianIceBlue.copy(alpha = 0.20f), Color.Transparent),
                center = topGlowCenter,
                radius = topGlowRadius
            )

            val bottomGlowCenter = Offset(w * 0.50f, h * 0.88f)
            val bottomGlowRadius = w * 0.96f
            val bottomGlowBrush = Brush.radialGradient(
                colors = listOf(ObsidianIceBlue.copy(alpha = 0.22f), Color.Transparent),
                center = bottomGlowCenter,
                radius = bottomGlowRadius
            )

            val silverGlowCenter = Offset(w * 0.16f, h * 0.42f)
            val silverGlowRadius = w * 0.72f
            val silverGlowBrush = Brush.radialGradient(
                colors = listOf(ObsidianFrostedSilver.copy(alpha = 0.09f), Color.Transparent),
                center = silverGlowCenter,
                radius = silverGlowRadius
            )

            val rimBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    ObsidianFrostedSilver.copy(alpha = 0.34f),
                    ObsidianIceBlue.copy(alpha = 0.40f),
                    Color.Transparent
                )
            )
            val softRimBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    ObsidianFrostedSilver.copy(alpha = 0.20f),
                    ObsidianIceBlue.copy(alpha = 0.24f),
                    Color.Transparent
                )
            )
            val ribbonTopBrush = Brush.verticalGradient(
                colors = listOf(Color(0x285B6E82), Color(0x161E293B), Color.Transparent),
                startY = 0f,
                endY = h * 0.34f
            )
            val ribbonMidBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0x1027364A),
                    Color(0x246A7E96),
                    Color(0x1A28435E),
                    Color(0x0A161D27)
                )
            )
            val ribbonBottomBrush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0x1E263547), Color(0x28344B63)),
                startY = h * 0.68f,
                endY = h
            )

            val topRibbon = Path()
            val topEdge = Path()
            val midRibbon = Path()
            val midEdge = Path()
            val bottomRibbon = Path()
            val bottomEdge = Path()

            onDrawBehind {
                // Base Obsidian Void
                drawRect(color = ObsidianVoid)

                // Restrained ambient radial glows (static, no pulsing)
                drawCircle(brush = topGlowBrush, radius = topGlowRadius, center = topGlowCenter)
                drawCircle(brush = silverGlowBrush, radius = silverGlowRadius, center = silverGlowCenter)
                drawCircle(brush = bottomGlowBrush, radius = bottomGlowRadius, center = bottomGlowCenter)

                val driftA = sin(phase) * h * 0.012f
                val driftB = sin(phase + 2.0f) * h * 0.014f
                val driftC = sin(phase + 4.1f) * h * 0.010f

                // 1) Top silk ribbon wave
                topRibbon.reset()
                topRibbon.moveTo(0f, 0f)
                topRibbon.lineTo(w, 0f)
                topRibbon.lineTo(w, h * 0.19f + driftA)
                topRibbon.cubicTo(
                    w * 0.72f, h * 0.27f - driftB,
                    w * 0.34f, h * 0.11f + driftA,
                    0f, h * 0.22f + driftC
                )
                topRibbon.close()
                drawPath(path = topRibbon, brush = ribbonTopBrush)

                topEdge.reset()
                topEdge.moveTo(0f, h * 0.22f + driftC)
                topEdge.cubicTo(
                    w * 0.34f, h * 0.11f + driftA,
                    w * 0.72f, h * 0.27f - driftB,
                    w, h * 0.19f + driftA
                )
                drawPath(
                    path = topEdge,
                    brush = rimBrush,
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                )

                // 2) Middle flowing silk ribbon wave
                midRibbon.reset()
                midRibbon.moveTo(0f, h * 0.42f + driftB)
                midRibbon.cubicTo(
                    w * 0.28f, h * 0.34f - driftA,
                    w * 0.66f, h * 0.56f + driftC,
                    w, h * 0.44f - driftB
                )
                midRibbon.lineTo(w, h * 0.58f - driftA)
                midRibbon.cubicTo(
                    w * 0.66f, h * 0.67f + driftB,
                    w * 0.30f, h * 0.47f - driftC,
                    0f, h * 0.56f + driftA
                )
                midRibbon.close()
                drawPath(path = midRibbon, brush = ribbonMidBrush)

                midEdge.reset()
                midEdge.moveTo(0f, h * 0.42f + driftB)
                midEdge.cubicTo(
                    w * 0.28f, h * 0.34f - driftA,
                    w * 0.66f, h * 0.56f + driftC,
                    w, h * 0.44f - driftB
                )
                drawPath(
                    path = midEdge,
                    brush = softRimBrush,
                    style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                )

                // 3) Bottom silk ribbon wave behind the Floating Glass Dock
                bottomRibbon.reset()
                bottomRibbon.moveTo(0f, h * 0.80f - driftC)
                bottomRibbon.cubicTo(
                    w * 0.32f, h * 0.72f + driftA,
                    w * 0.70f, h * 0.90f - driftB,
                    w, h * 0.78f + driftC
                )
                bottomRibbon.lineTo(w, h)
                bottomRibbon.lineTo(0f, h)
                bottomRibbon.close()
                drawPath(path = bottomRibbon, brush = ribbonBottomBrush)

                bottomEdge.reset()
                bottomEdge.moveTo(0f, h * 0.80f - driftC)
                bottomEdge.cubicTo(
                    w * 0.32f, h * 0.72f + driftA,
                    w * 0.70f, h * 0.90f - driftB,
                    w, h * 0.78f + driftC
                )
                drawPath(
                    path = bottomEdge,
                    brush = rimBrush,
                    style = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    )
}

/**
 * Shared bevelled metallic-to-ice-blue rim brush used on Obsidian Glass cards & chips.
 */
fun obsidianBevelledRimBrush(accentColor: Color = ObsidianIceBlue): Brush = Brush.linearGradient(
    colors = listOf(
        ObsidianRimTopLeft,
        ObsidianRimMidLight,
        ObsidianRimMidDark,
        accentColor.copy(alpha = 0.68f)
    )
)

/**
 * Frosted smoked glass background gradient (#B22A3748 -> #8E121A24 -> #A60B1017).
 */
fun obsidianGlassCardBrush(): Brush = Brush.linearGradient(
    colors = listOf(
        ObsidianGlassCardStart,
        ObsidianGlassCardMid,
        ObsidianGlassCardEnd
    )
)

/**
 * Draws the subtle internal frosted glass sheen overlay inside any card:
 * - Soft white-silver reflection in top-left corner (~0.37 alpha)
 * - Ultra-subtle curved internal glass wave reflection
 * - Restrained ice-blue reflection in bottom-right corner
 * Keeps drawing purely vector/shader-based (zero Modifier.blur).
 */
fun Modifier.obsidianGlassOverlay(
    cornerRadius: Dp = 24.dp,
    accentColor: Color = ObsidianIceBlue,
    showInnerWave: Boolean = true
): Modifier = this.drawWithContent {
    val w = size.width
    val h = size.height
    val radiusPx = cornerRadius.toPx()

    // Diagonal frosted smoked glass fill behind content
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                ObsidianGlassCardStart,
                ObsidianGlassCardMid,
                ObsidianGlassCardEnd
            ),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        cornerRadius = CornerRadius(radiusPx, radiusPx)
    )

    // Soft white-silver reflection in top-left corner (~0.37 alpha * restrained glow feel)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.37f * OBSIDIAN_GLOW_INTENSITY * 2.1f),
                Color.Transparent
            ),
            center = Offset(w * 0.08f, h * 0.06f),
            radius = maxOf(w, h) * 0.48f
        ),
        radius = maxOf(w, h) * 0.48f,
        center = Offset(w * 0.08f, h * 0.06f)
    )

    // Soft ice-blue reflection in bottom-right corner
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.28f * OBSIDIAN_GLOW_INTENSITY * 2.0f),
                Color.Transparent
            ),
            center = Offset(w * 0.94f, h * 0.96f),
            radius = maxOf(w, h) * 0.46f
        ),
        radius = maxOf(w, h) * 0.46f,
        center = Offset(w * 0.94f, h * 0.96f)
    )

    // Ultra-subtle internal curved glass wave line
    if (showInnerWave && w > 0f && h > 0f) {
        val wave = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(
                w * 0.28f, h * 0.48f,
                w * 0.64f, h * 0.78f,
                w, h * 0.56f
            )
        }
        drawPath(
            path = wave,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    ObsidianFrostedSilver.copy(alpha = 0.14f),
                    accentColor.copy(alpha = 0.16f),
                    Color.Transparent
                )
            ),
            style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        )
    }

    drawContent()
}

/**
 * Subtle metallic divider stroke helper for Obsidian UI elements.
 */
fun obsidianBorderColor(): Color = ObsidianBorder
