package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.chess.PromotionEffect
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawPromotionEffect(
    effect: PromotionEffect,
    center: Offset,
    cellSize: Float,
    progress: Float
) {
    val p = progress.coerceIn(0f, 1f)
    val fade = (1f - p * p).coerceIn(0f, 1f)
    if (fade <= 0.01f) return

    when (effect) {
        PromotionEffect.ASCENSION_HALO -> {
            // Vertical golden light pillar + expanding radiant rings + rising gold dust
            val pillarHalfW = cellSize * (0.46f - 0.14f * p)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFDE047).copy(alpha = 0.55f * fade),
                        Color(0xFFFBBF24).copy(alpha = 0.72f * fade),
                        Color.Transparent
                    ),
                    startY = center.y - cellSize * 1.45f,
                    endY = center.y + cellSize * 0.65f
                ),
                topLeft = Offset(center.x - pillarHalfW, center.y - cellSize * 1.45f),
                size = Size(pillarHalfW * 2f, cellSize * 2.10f)
            )
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = 0.90f * fade),
                radius = cellSize * (0.28f + 0.72f * p),
                center = center,
                style = Stroke(width = cellSize * 0.075f * fade)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.75f * fade),
                radius = cellSize * (0.16f + 0.48f * p),
                center = center,
                style = Stroke(width = cellSize * 0.04f * fade)
            )
            for (i in 0 until 8) {
                val angle = (2.0 * PI * i / 8.0).toFloat()
                val rx = center.x + cos(angle) * cellSize * (0.26f + 0.24f * p)
                val ry = center.y + sin(angle) * cellSize * 0.18f - cellSize * (0.18f + 0.95f * p * ((i % 3) * 0.2f + 0.8f))
                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFFEF08A).copy(alpha = fade) else Color.White.copy(alpha = 0.9f * fade),
                    radius = cellSize * 0.048f * fade,
                    center = Offset(rx, ry)
                )
            }
        }

        PromotionEffect.STARBURST_NOVA -> {
            // Rotating 8-point celestial flare + cyan-white core + diamond sparklers
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.9f * fade), Color(0xFF38BDF8).copy(alpha = 0.65f * fade), Color.Transparent),
                    center = center,
                    radius = cellSize * (0.38f + 0.65f * p)
                ),
                radius = cellSize * (0.38f + 0.65f * p),
                center = center
            )
            rotate(degrees = p * 55f, pivot = center) {
                for (i in 0 until 8) {
                    val a = (2.0 * PI * i / 8.0).toFloat()
                    val len = cellSize * (if (i % 2 == 0) 0.98f else 0.68f) * (0.35f + 0.65f * p)
                    val end = Offset(center.x + cos(a) * len, center.y + sin(a) * len)
                    drawLine(
                        color = (if (i % 2 == 0) Color.White else Color(0xFF38BDF8)).copy(alpha = 0.92f * fade),
                        start = center,
                        end = end,
                        strokeWidth = cellSize * (if (i % 2 == 0) 0.065f else 0.042f) * fade,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color(0xFFBAE6FD).copy(alpha = fade),
                        radius = cellSize * 0.045f * fade,
                        center = end
                    )
                }
            }
        }

        PromotionEffect.ROYAL_CROWNING -> {
            // Descending amethyst-gold crown settling onto square + royal confetti burst
            val crownY = center.y - cellSize * (0.95f * (1f - p).coerceIn(0f, 1f) + 0.34f)
            val cw = cellSize * 0.48f
            val ch = cellSize * 0.28f
            val crown = Path().apply {
                moveTo(center.x - cw * 0.50f, crownY + ch * 0.50f)
                lineTo(center.x + cw * 0.50f, crownY + ch * 0.50f)
                lineTo(center.x + cw * 0.62f, crownY - ch * 0.35f)
                lineTo(center.x + cw * 0.26f, crownY + ch * 0.05f)
                lineTo(center.x, crownY - ch * 0.55f)
                lineTo(center.x - cw * 0.26f, crownY + ch * 0.05f)
                lineTo(center.x - cw * 0.62f, crownY - ch * 0.35f)
                close()
            }
            drawPath(crown, Color(0xFFFBBF24).copy(alpha = (0.95f * fade).coerceIn(0f, 1f)))
            drawPath(crown, Color(0xFFA78BFA).copy(alpha = fade), style = Stroke(width = cellSize * 0.03f, join = StrokeJoin.Round))
            drawCircle(
                color = Color(0xFFA78BFA).copy(alpha = 0.85f * fade),
                radius = cellSize * (0.24f + 0.72f * p),
                center = center,
                style = Stroke(width = cellSize * 0.065f * fade)
            )
            for (i in 0 until 10) {
                val a = (2.0 * PI * i / 10.0 + 0.2).toFloat()
                val dist = cellSize * (0.22f + 0.74f * p)
                val px = center.x + cos(a) * dist
                val py = center.y + sin(a) * dist + cellSize * 0.14f * p * p
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFFFBBF24) else Color(0xFFC084FC)).copy(alpha = fade),
                    radius = cellSize * 0.044f * fade,
                    center = Offset(px, py)
                )
            }
        }

        PromotionEffect.PHOENIX_RISE -> {
            // Sweeping twin flame wings + radial amber glow + ascending ember plumes
            val wingSpread = cellSize * (0.35f + 0.82f * p)
            val wingLift = cellSize * (0.12f + 0.56f * p)
            for (dir in listOf(-1f, 1f)) {
                val wing = Path().apply {
                    moveTo(center.x, center.y + cellSize * 0.12f)
                    quadraticTo(
                        center.x + dir * wingSpread * 0.65f,
                        center.y - wingLift * 0.95f,
                        center.x + dir * wingSpread,
                        center.y - wingLift * 0.35f
                    )
                    quadraticTo(
                        center.x + dir * wingSpread * 0.55f,
                        center.y + cellSize * 0.04f,
                        center.x,
                        center.y + cellSize * 0.22f
                    )
                    close()
                }
                drawPath(
                    wing,
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFEF08A).copy(alpha = 0.9f * fade), Color(0xFFFB923C).copy(alpha = 0.85f * fade), Color(0xFFEF4444).copy(alpha = 0.55f * fade)),
                        start = center,
                        end = Offset(center.x + dir * wingSpread, center.y - wingLift)
                    )
                )
            }
            for (i in 0 until 9) {
                val a = (2.0 * PI * i / 9.0).toFloat()
                val ex = center.x + cos(a) * cellSize * (0.18f + 0.56f * p)
                val ey = center.y + sin(a) * cellSize * 0.28f - cellSize * (0.24f + 0.72f * p)
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFFFEF08A) else Color(0xFFFB923C)).copy(alpha = fade),
                    radius = cellSize * 0.052f * fade,
                    center = Offset(ex, ey)
                )
            }
        }

        PromotionEffect.CRYSTAL_BLOOM -> {
            // Rotating 6-petal emerald geometric lotus + shimmering prism rings
            val ringRadius = cellSize * (0.22f + 0.75f * p)
            drawCircle(
                color = Color(0xFF34D399).copy(alpha = 0.85f * fade),
                radius = ringRadius,
                center = center,
                style = Stroke(width = cellSize * 0.06f * fade)
            )
            rotate(degrees = p * 75f, pivot = center) {
                for (i in 0 until 6) {
                    val a = (2.0 * PI * i / 6.0).toFloat()
                    val rOuter = cellSize * (0.28f + 0.68f * p)
                    val tip = Offset(center.x + cos(a) * rOuter, center.y + sin(a) * rOuter)
                    val left = Offset(center.x + cos(a - 0.34f) * rOuter * 0.52f, center.y + sin(a - 0.34f) * rOuter * 0.52f)
                    val right = Offset(center.x + cos(a + 0.34f) * rOuter * 0.52f, center.y + sin(a + 0.34f) * rOuter * 0.52f)
                    val petal = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(left.x, left.y)
                        lineTo(tip.x, tip.y)
                        lineTo(right.x, right.y)
                        close()
                    }
                    drawPath(petal, Color(0xFF34D399).copy(alpha = 0.48f * fade))
                    drawPath(petal, Color(0xFFA7F3D0).copy(alpha = 0.90f * fade), style = Stroke(width = cellSize * 0.025f * fade))
                }
            }
        }
    }
}
