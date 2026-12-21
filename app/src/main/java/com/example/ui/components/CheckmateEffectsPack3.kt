package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.chess.CheckmateEffect
import com.example.chess.Piece
import com.example.chess.PieceCustomization
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

fun checkmateShakeOffsetPack3(effect: CheckmateEffect, progress: Float): Offset = when (effect) {
    CheckmateEffect.TSUNAMI_WAVE -> {
        if (progress in 0.24f..0.58f) {
            val k = sin(((progress - 0.24f) / 0.34f) * PI).toFloat()
            Offset(sin(progress * 64f) * 10f * k, cos(progress * 48f) * 5f * k)
        } else Offset.Zero
    }
    CheckmateEffect.TORNADO_SPIN -> {
        if (progress in 0.16f..0.72f) {
            val k = sin(((progress - 0.16f) / 0.56f) * PI).toFloat() * 0.7f
            Offset(sin(progress * 90f) * 7f * k, cos(progress * 82f) * 6f * k)
        } else Offset.Zero
    }
    CheckmateEffect.ORBITAL_BEAM -> {
        if (progress in 0.22f..0.62f) {
            val k = 1f - ((progress - 0.22f) / 0.40f)
            Offset(sin(progress * 150f) * 14f * k, cos(progress * 135f) * 11f * k)
        } else Offset.Zero
    }
    CheckmateEffect.KNIGHT_STAMPEDE -> {
        if (progress in 0.12f..0.68f) {
            val k = sin(((progress - 0.12f) / 0.56f) * PI).toFloat()
            Offset(sin(progress * 120f) * 9f * k, cos(progress * 145f) * 8f * k)
        } else Offset.Zero
    }
    else -> Offset.Zero
}

fun DrawScope.drawMatedKingPack3(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    effect: CheckmateEffect,
    mp: Float,
    customization: PieceCustomization
) {
    when (effect) {
        CheckmateEffect.TSUNAMI_WAVE -> {
            if (mp >= 0.74f) return
            val sweep = ((mp - 0.28f) / 0.46f).coerceIn(0f, 1f)
            val dx = cellSize * 1.45f * sweep * sweep
            val dy = -sin(sweep * PI).toFloat() * cellSize * 0.22f
            val rot = 68f * sweep
            val pivot = Offset(topLeft.x + cellSize * 0.5f + dx, topLeft.y + cellSize * 0.6f + dy)
            rotate(degrees = rot, pivot = pivot) {
                translate(left = topLeft.x + dx, top = topLeft.y + dy) {
                    drawChessPiece(piece, cellSize, customization)
                }
            }
        }
        CheckmateEffect.TORNADO_SPIN -> {
            if (mp >= 0.80f) return
            val t = ((mp - 0.10f) / 0.70f).coerceIn(0f, 1f)
            val spin = t * 920f
            val lift = -cellSize * 1.35f * t * t
            val wobble = sin(t * 24f) * cellSize * 0.16f
            val shrink = (1f - t * 0.82f).coerceAtLeast(0.08f)
            val pivot = Offset(topLeft.x + cellSize * 0.5f + wobble, topLeft.y + cellSize * 0.5f + lift)
            rotate(degrees = spin, pivot = pivot) {
                scale(scale = shrink, pivot = pivot) {
                    translate(left = topLeft.x + wobble, top = topLeft.y + lift) {
                        drawChessPiece(piece, cellSize, customization)
                    }
                }
            }
        }
        CheckmateEffect.ORBITAL_BEAM -> {
            if (mp >= 0.58f) return
            val jitter = if (mp in 0.22f..0.58f) sin(mp * 190f) * cellSize * 0.045f else 0f
            val shrink = if (mp > 0.34f) (1f - (mp - 0.34f) / 0.24f).coerceIn(0.05f, 1f) else 1f
            val pivot = Offset(topLeft.x + cellSize * 0.5f, topLeft.y + cellSize * 0.55f)
            scale(scaleX = shrink, scaleY = 1f + (1f - shrink) * 0.6f, pivot = pivot) {
                translate(left = topLeft.x + jitter, top = topLeft.y) {
                    drawChessPiece(piece, cellSize, customization)
                }
            }
        }
        CheckmateEffect.KNIGHT_STAMPEDE -> {
            if (mp >= 0.54f) return
            val hit = ((mp - 0.30f) / 0.24f).coerceIn(0f, 1f)
            val dx = cellSize * 1.3f * hit
            val dy = -sin(hit * PI).toFloat() * cellSize * 0.55f
            val pivot = Offset(topLeft.x + cellSize * 0.5f + dx, topLeft.y + cellSize * 0.5f + dy)
            rotate(degrees = 140f * hit, pivot = pivot) {
                translate(left = topLeft.x + dx, top = topLeft.y + dy) {
                    drawChessPiece(piece, cellSize, customization)
                }
            }
        }
        else -> Unit
    }
}

fun DrawScope.drawCheckmateOverlayPack3(
    effect: CheckmateEffect,
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    when (effect) {
        CheckmateEffect.TSUNAMI_WAVE -> drawTsunamiOverlay(center, cellSize, mp)
        CheckmateEffect.TORNADO_SPIN -> drawTornadoOverlay(center, cellSize, mp)
        CheckmateEffect.ORBITAL_BEAM -> drawOrbitalBeamOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.KNIGHT_STAMPEDE -> drawStampedeOverlay(center, cellSize, mp)
        else -> Unit
    }
}

private fun DrawScope.drawTsunamiOverlay(center: Offset, cellSize: Float, mp: Float) {
    val waveT = mp.coerceIn(0f, 1f)
    val frontX = center.x - cellSize * 2.8f + cellSize * 5.8f * waveT
    val waveH = cellSize * 2.4f
    val wall = Path().apply {
        moveTo(frontX - cellSize * 2.1f, center.y + cellSize * 1.2f)
        lineTo(frontX - cellSize * 2.1f, center.y - waveH * 0.55f)
        quadraticTo(frontX - cellSize * 0.5f, center.y - waveH * 0.92f, frontX + cellSize * 0.15f, center.y - waveH * 0.25f)
        quadraticTo(frontX + cellSize * 0.35f, center.y + cellSize * 0.35f, frontX, center.y + cellSize * 1.2f)
        close()
    }
    val alpha = sin(waveT * PI).toFloat().coerceIn(0f, 0.92f)
    drawPath(
        path = wall,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFBAE6FD).copy(alpha = alpha), Color(0xFF0284C7).copy(alpha = alpha), Color(0xFF0C4A6E).copy(alpha = alpha)),
            startY = center.y - waveH * 0.7f,
            endY = center.y + cellSize * 1.2f
        )
    )
    // Foamy sea crest droplets
    for (i in 0 until 14) {
        val fx = frontX - cellSize * 0.1f + sin(i * 1.9f + mp * 12f) * cellSize * 0.35f
        val fy = center.y - cellSize * 0.95f + (i / 14f) * cellSize * 1.9f
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * alpha),
            radius = cellSize * (0.045f + (i % 3) * 0.02f),
            center = Offset(fx, fy)
        )
    }
    drawShockwaveRing(center, cellSize, mp, start = 0.25f, duration = 0.5f, maxRadius = 3.6f, color = Color(0xFF38BDF8), widthFrac = 0.06f)
}

private fun DrawScope.drawTornadoOverlay(center: Offset, cellSize: Float, mp: Float) {
    val fade = sin(mp.coerceIn(0f, 1f) * PI).toFloat().coerceIn(0f, 1f)
    val baseY = center.y + cellSize * 0.48f
    val rings = 10
    for (i in 0 until rings) {
        val hFrac = i.toFloat() / rings
        val ry = baseY - hFrac * cellSize * 2.15f
        val rw = cellSize * (0.36f + hFrac * 1.15f)
        val rh = rw * 0.26f
        val sway = sin(mp * 22f + i * 0.75f) * cellSize * 0.10f * (0.5f + hFrac)
        drawOval(
            color = (if (i % 2 == 0) Color(0xFFCBD5E1) else Color(0xFF94A3B8)).copy(alpha = (0.72f - hFrac * 0.25f) * fade),
            topLeft = Offset(center.x + sway - rw / 2f, ry - rh / 2f),
            size = Size(rw, rh),
            style = Stroke(width = cellSize * 0.055f)
        )
    }
    // Orbiting debris specks
    for (i in 0 until 14) {
        val angle = mp * 18f + i * 0.9f
        val hFrac = (i % 7) / 7f
        val r = cellSize * (0.38f + hFrac * 0.95f)
        val dx = center.x + cos(angle) * r
        val dy = baseY - hFrac * cellSize * 1.9f + sin(angle) * cellSize * 0.12f
        drawCircle(
            color = Color(0xFFE2E8F0).copy(alpha = 0.8f * fade),
            radius = cellSize * 0.032f,
            center = Offset(dx, dy)
        )
    }
}

private fun DrawScope.drawOrbitalBeamOverlay(center: Offset, topLeft: Offset, cellSize: Float, mp: Float) {
    // Target lock reticle before beam fires
    if (mp < 0.26f) {
        val lt = (mp / 0.26f).coerceIn(0f, 1f)
        val rad = cellSize * (1.2f - 0.65f * lt)
        drawCircle(color = Color(0xFFEF4444).copy(alpha = 0.9f * lt), radius = rad, center = center, style = Stroke(width = 3f))
        drawLine(Color(0xFFEF4444).copy(alpha = 0.85f * lt), Offset(center.x - rad, center.y), Offset(center.x + rad, center.y), strokeWidth = 2f)
        drawLine(Color(0xFFEF4444).copy(alpha = 0.85f * lt), Offset(center.x, center.y - rad), Offset(center.x, center.y + rad), strokeWidth = 2f)
    }

    // Massive orbital plasma pillar
    if (mp in 0.20f..0.72f) {
        val local = ((mp - 0.20f) / 0.52f).coerceIn(0f, 1f)
        val intensity = sin(local * PI).toFloat()
        val beamW = cellSize * (0.58f + 0.35f * (1f - (1f - local).pow(2)))
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFEC4899).copy(alpha = 0.72f * intensity),
                    Color.White.copy(alpha = 0.96f * intensity),
                    Color(0xFF38BDF8).copy(alpha = 0.72f * intensity),
                    Color.Transparent
                ),
                startX = center.x - beamW,
                endX = center.x + beamW
            ),
            topLeft = Offset(center.x - beamW, 0f),
            size = Size(beamW * 2f, topLeft.y + cellSize * 0.96f)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.9f * intensity),
            topLeft = Offset(center.x - beamW * 0.65f, topLeft.y + cellSize * 0.62f),
            size = Size(beamW * 1.3f, cellSize * 0.34f)
        )
    }
    drawShockwaveRing(center, cellSize, mp, start = 0.22f, duration = 0.48f, maxRadius = 4.2f, color = Color(0xFFEC4899), widthFrac = 0.09f)
    drawShockwaveRing(center, cellSize, mp, start = 0.28f, duration = 0.52f, maxRadius = 3.5f, color = Color(0xFF38BDF8), widthFrac = 0.055f)
}

private fun DrawScope.drawStampedeOverlay(center: Offset, cellSize: Float, mp: Float) {
    val dustFade = sin(mp.coerceIn(0f, 1f) * PI).toFloat().coerceIn(0f, 1f)
    // Charging silhouette chevron steeds racing left-to-right across the king's rank
    for (i in 0 until 5) {
        val delay = i * 0.07f
        val local = ((mp - delay) / 0.52f).coerceIn(0f, 1f)
        if (local <= 0f || local >= 1f) continue
        val sx = center.x - cellSize * 3.0f + local * cellSize * 6.2f
        val bob = sin(local * 26f + i) * cellSize * 0.08f
        val sy = center.y + ((i - 2) * cellSize * 0.22f) + bob
        drawRoundRect(
            color = (if (i % 2 == 0) Color(0xFFFBBF24) else Color(0xFFFB923C)).copy(alpha = 0.92f),
            topLeft = Offset(sx - cellSize * 0.28f, sy - cellSize * 0.14f),
            size = Size(cellSize * 0.56f, cellSize * 0.26f),
            cornerRadius = CornerRadius(cellSize * 0.08f, cellSize * 0.08f)
        )
        // Speed lines behind each charger
        drawLine(
            color = Color.White.copy(alpha = 0.65f * (1f - local)),
            start = Offset(sx - cellSize * 0.32f, sy),
            end = Offset(sx - cellSize * 0.95f, sy),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
    // Dust clouds erupting behind the stampede
    for (i in 0 until 12) {
        val cx = center.x + (i - 6) * cellSize * 0.32f
        val cy = center.y + cellSize * 0.32f - sin(mp * 6f + i) * cellSize * 0.15f
        drawCircle(
            color = Color(0xFFD6D3D1).copy(alpha = 0.34f * dustFade),
            radius = cellSize * (0.16f + (i % 3) * 0.07f),
            center = Offset(cx, cy)
        )
    }
    drawShockwaveRing(center, cellSize, mp, start = 0.30f, duration = 0.42f, maxRadius = 3.2f, color = Color(0xFFFBBF24), widthFrac = 0.065f)
}
