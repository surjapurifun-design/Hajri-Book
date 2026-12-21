package com.gulab.workerbook.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.gulab.workerbook.ui.theme.ThemeAnimation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val TWO_PI = (PI * 2.0).toFloat()

/**
 * Full-bleed live animated canvas rendered ONLY behind screen content
 * (TopAppBar and bottom NavigationBar stay solid for readability).
 */
@Composable
fun AnimatedThemeBackdrop(
    animation: ThemeAnimation,
    modifier: Modifier = Modifier
) {
    if (animation == ThemeAnimation.NONE) return

    val infiniteTransition = rememberInfiniteTransition(label = "themeBackdrop")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "backdropPhase"
    )

    // Smooth angle in radians looping seamlessly (0 .. 2π * 6)
    val t = phase * TWO_PI

    Canvas(modifier = modifier) {
        when (animation) {
            ThemeAnimation.RIVER -> drawRiver(t, phase)
            ThemeAnimation.MUSTARD -> drawMustard(t, phase)
            ThemeAnimation.RAIN -> drawRain(t, phase)
            ThemeAnimation.PETALS -> drawPetals(t, phase)
            ThemeAnimation.FIREFLIES -> drawFireflies(t, phase)
            ThemeAnimation.NONE -> Unit
        }
    }
}

private fun DrawScope.drawRiver(t: Float, phase: Float) {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFCFFAFE),
                Color(0xFF67E8F9),
                Color(0xFF0891B2)
            )
        )
    )

    // Drifting sunlit water shimmer streaks
    for (i in 0 until 18) {
        val seedX = ((i * 73) % 100) / 100f
        val seedY = 0.12f + ((i * 41) % 78) / 100f
        val speedMul = 1f + (i % 3)
        val px = (((seedX + phase * speedMul) % 1.2f) - 0.1f) * w
        val py = seedY * h + sin(t * 2f + i * 0.8f) * 8f
        val streakW = (44f + (i % 5) * 20f)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.16f + (i % 4) * 0.05f),
            topLeft = Offset(px, py),
            size = Size(streakW, 5f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }

    // Layered undulating wave bands
    drawWaveBand(h * 0.24f, 18f, 0.008f, t * 2f, Color.White.copy(alpha = 0.24f))
    drawWaveBand(h * 0.42f, 22f, 0.0065f, -t * 2f + 1.2f, Color(0xFF0EA5E9).copy(alpha = 0.22f))
    drawWaveBand(h * 0.61f, 26f, 0.0075f, t * 3f + 0.6f, Color(0xFF06B6D4).copy(alpha = 0.28f))
    drawWaveBand(h * 0.78f, 20f, 0.006f, -t * 2f + 2.4f, Color(0xFF0891B2).copy(alpha = 0.34f))
    drawWaveBand(h * 0.90f, 14f, 0.009f, t * 3f + 3.1f, Color.White.copy(alpha = 0.22f))

    // Rising water bubbles
    for (i in 0 until 20) {
        val bx = (((i * 97) % 100) / 100f) * w + sin(t * 2f + i * 0.9f) * 18f
        val rawY = (((i * 53) % 100) / 100f) - phase * (1f + (i % 2))
        val by = (((rawY % 1f) + 1f) % 1f) * h
        val r = 4f + (i % 5) * 2f
        drawCircle(color = Color.White.copy(alpha = 0.16f), radius = r, center = Offset(bx, by))
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = r,
            center = Offset(bx, by),
            style = Stroke(width = 1.6f)
        )
    }
}

private fun DrawScope.drawWaveBand(
    baseY: Float,
    amp: Float,
    freq: Float,
    offset: Float,
    color: Color
) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, h)
        var x = 0f
        while (x <= w + 28f) {
            val y = baseY + sin(x * freq + offset) * amp + cos(x * freq * 0.6f - offset) * (amp * 0.4f)
            lineTo(x, y)
            x += 28f
        }
        lineTo(w, h)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawMustard(t: Float, phase: Float) {
    val w = size.width
    val h = size.height

    // Sunlit golden sky to warm meadow green gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFEF9C3),
                Color(0xFFFEF08A),
                Color(0xFFD9F99D),
                Color(0xFF65A30D)
            )
        )
    )

    // Soft morning sun glow top-right
    val sunCenter = Offset(w * 0.82f, h * 0.16f)
    val sunRadius = minOf(w, h) * 0.34f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFBEB).copy(alpha = 0.85f),
                Color(0xFFFDE047).copy(alpha = 0.35f),
                Color.Transparent
            ),
            center = sunCenter,
            radius = sunRadius
        ),
        radius = sunRadius,
        center = sunCenter
    )

    // Rolling meadow hills
    drawWaveBand(h * 0.64f, 24f, 0.0045f, t, Color(0xFF84CC16).copy(alpha = 0.25f))
    drawWaveBand(h * 0.75f, 18f, 0.0052f, -t + 1.5f, Color(0xFF65A30D).copy(alpha = 0.28f))

    // Swaying sarso (mustard) stems & yellow 4-petal flowers
    val stemCount = 26
    for (i in 0 until stemCount) {
        val layer = i % 3
        val frac = (i.toFloat() / (stemCount - 1)) * 1.06f - 0.03f
        val baseX = frac * w
        val baseY = h + 10f
        val stemH = (0.24f + ((i * 29) % 19) * 0.013f) * h
        val breeze = sin(t * 2f + i * 0.55f + frac * 5f) * (24f + layer * 10f)
        val topX = baseX + breeze
        val topY = baseY - stemH

        val stemColor = when (layer) {
            0 -> Color(0xFF4D7C0F).copy(alpha = 0.42f)
            1 -> Color(0xFF3F6212).copy(alpha = 0.56f)
            else -> Color(0xFF365314).copy(alpha = 0.72f)
        }

        val stemPath = Path().apply {
            moveTo(baseX, baseY)
            quadraticBezierTo(baseX + breeze * 0.35f, baseY - stemH * 0.55f, topX, topY)
        }
        drawPath(
            path = stemPath,
            color = stemColor,
            style = Stroke(width = 3.5f + layer * 1.2f, cap = StrokeCap.Round)
        )

        // Small green leaves
        val leafY = baseY - stemH * 0.48f
        val leafX = baseX + breeze * 0.32f
        drawOval(
            color = stemColor.copy(alpha = 0.52f),
            topLeft = Offset(leafX - 24f, leafY - 7f),
            size = Size(24f, 12f)
        )
        drawOval(
            color = stemColor.copy(alpha = 0.52f),
            topLeft = Offset(leafX + 2f, leafY + 14f),
            size = Size(22f, 11f)
        )

        // Cluster of bright yellow sarso flowers
        val flowerSize = (10f + (i % 4) * 2.5f) * (0.9f + layer * 0.1f)
        val blossomCount = 4 + (i % 3)
        for (b in 0 until blossomCount) {
            val ang = (b.toFloat() / blossomCount) * TWO_PI + t * 0.5f
            val dist = if (b == 0) 0f else flowerSize * 1.05f
            val fx = topX + cos(ang) * dist
            val fy = topY + sin(ang) * dist * 0.75f + (b % 2) * 4f
            val pr = flowerSize * 0.46f
            val petalColor = if (b % 2 == 0) Color(0xFFFACC15).copy(alpha = 0.94f) else Color(0xFFEAB308).copy(alpha = 0.9f)

            for (p in 0 until 4) {
                val pa = (p * PI / 2.0 + 0.4).toFloat()
                drawCircle(
                    color = petalColor,
                    radius = pr * 0.62f,
                    center = Offset(fx + cos(pa) * pr * 0.65f, fy + sin(pa) * pr * 0.65f)
                )
            }
            drawCircle(
                color = Color(0xFFCA8A04),
                radius = pr * 0.32f,
                center = Offset(fx, fy)
            )
        }
    }

    // Floating golden pollen specks
    for (i in 0 until 18) {
        val px = ((((i * 61) % 100) / 100f + phase) % 1.1f - 0.05f) * w
        val py = ((((i * 37) % 100) / 100f + sin(t + i) * 0.03f) % 1f + 1f) % 1f * h
        drawCircle(
            color = Color(0xFFFEF08A).copy(alpha = 0.8f),
            radius = 2.8f + (i % 3) * 1.5f,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawRain(t: Float, phase: Float) {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFCBD5E1),
                Color(0xFF94A3B8),
                Color(0xFF475569)
            )
        )
    )

    // Soft drifting mist clouds
    for (i in 0 until 4) {
        val cx = (((i * 0.32f + phase) % 1.35f) - 0.18f) * w
        val cy = (0.14f + (i % 2) * 0.1f) * h
        val cr = minOf(w, h) * (0.24f + (i % 2) * 0.06f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF1F5F9).copy(alpha = 0.32f), Color.Transparent),
                center = Offset(cx, cy),
                radius = cr
            ),
            radius = cr,
            center = Offset(cx, cy)
        )
    }

    // Slanted falling raindrops
    for (i in 0 until 64) {
        val speedMul = 4 + (i % 4)
        val prog = (((i * 83) % 100) / 100f + phase * speedMul) % 1.1f
        val py = (prog - 0.05f) * h
        val baseX = ((i * 47) % 110) / 100f - 0.05f
        val px = ((baseX + prog * 0.16f) % 1.15f) * w - w * 0.05f
        val len = 24f + (i % 5) * 9f
        drawLine(
            color = Color(0xFFF1F5F9).copy(alpha = 0.24f + (i % 4) * 0.09f),
            start = Offset(px, py),
            end = Offset(px + len * 0.28f, py + len),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    // Expanding rain ripples on lower half
    for (i in 0 until 10) {
        val cycle = (phase * 4f + i * 0.37f) % 1f
        val rx = 14f + cycle * 66f
        val ry = rx * 0.36f
        val cx = (0.08f + ((i * 67) % 84) / 100f) * w
        val cy = (0.55f + ((i * 29) % 38) / 100f) * h
        drawOval(
            color = Color(0xFFE2E8F0).copy(alpha = (1f - cycle) * 0.42f),
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 2.2f)
        )
    }
}

private fun DrawScope.drawPetals(t: Float, phase: Float) {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF1F2),
                Color(0xFFFFE4E6),
                Color(0xFFFECDD3)
            )
        )
    )

    // Warm sunlit blush glow
    val glowCenter = Offset(w * 0.22f, h * 0.22f)
    val glowRadius = w * 0.58f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.7f), Color.Transparent),
            center = glowCenter,
            radius = glowRadius
        ),
        radius = glowRadius,
        center = glowCenter
    )

    // Floating rotating gulab (rose) petals
    for (i in 0 until 26) {
        val speedMul = 1 + (i % 2)
        val py = ((((i * 43) % 100) / 100f + phase * speedMul) % 1.12f - 0.06f) * h
        val rawX = ((i * 59) % 100) / 100f + sin(t * 2f + i * 0.85f) * 0.04f
        val px = (((rawX % 1.1f) + 1.1f) % 1.1f) * w - w * 0.05f
        val rx = 11f + (i % 4) * 3.5f
        val ry = 6f + (i % 3) * 2.2f
        val angle = (if (i % 2 == 0) 1f else -1f) * (phase * 360f) + i * 28f
        val color = when (i % 3) {
            0 -> Color(0xFFF43F5E).copy(alpha = 0.48f)
            1 -> Color(0xFFFB7185).copy(alpha = 0.52f)
            else -> Color(0xFFFDA4AF).copy(alpha = 0.62f)
        }

        rotate(degrees = angle, pivot = Offset(px, py)) {
            drawOval(
                color = color,
                topLeft = Offset(px - rx, py - ry),
                size = Size(rx * 2f, ry * 2f)
            )
        }
    }
}

private fun DrawScope.drawFireflies(t: Float, phase: Float) {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF090F24),
                Color(0xFF0F172A),
                Color(0xFF1E293B)
            )
        )
    )

    // Soft moon glow
    val moonCenter = Offset(w * 0.78f, h * 0.16f)
    val moonRadius = minOf(w, h) * 0.24f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE2E8F0).copy(alpha = 0.26f), Color.Transparent),
            center = moonCenter,
            radius = moonRadius
        ),
        radius = moonRadius,
        center = moonCenter
    )

    // Twinkling stars
    for (i in 0 until 54) {
        val sx = (((i * 71) % 100) / 100f) * w
        val sy = (((i * 37) % 85) / 100f) * h
        val twinkle = 0.28f + 0.72f * (0.5f + 0.5f * sin(t * 4f + i * 1.15f))
        drawCircle(
            color = Color(0xFFF1F5F9).copy(alpha = twinkle * 0.65f),
            radius = 1.4f + (i % 3) * 1.1f,
            center = Offset(sx, sy)
        )
    }

    // Glowing floating fireflies (jugnu)
    for (i in 0 until 22) {
        val baseX = ((((i * 53) % 92) + 4) / 100f) * w
        val baseY = ((((i * 67) % 84) + 8) / 100f) * h
        val px = baseX + sin(t * (1f + (i % 2)) + i * 1.3f) * 42f
        val py = baseY + cos(t * (1f + ((i + 1) % 2)) + i * 0.9f) * 34f
        val pulse = 0.35f + 0.65f * (0.5f + 0.5f * sin(t * 3f + i * 1.7f))
        val haloR = 24f + pulse * 18f
        val tint = if (i % 4 == 0) Color(0xFFFDE047) else Color(0xFFBEF264)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tint.copy(alpha = 0.85f * pulse),
                    tint.copy(alpha = 0.28f * pulse),
                    Color.Transparent
                ),
                center = Offset(px, py),
                radius = haloR
            ),
            radius = haloR,
            center = Offset(px, py)
        )
        drawCircle(
            color = Color(0xFFFFFFF0).copy(alpha = 0.7f + 0.3f * pulse),
            radius = 3.2f + (i % 3) * 0.9f,
            center = Offset(px, py)
        )
    }
}
