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
import androidx.compose.ui.graphics.drawscope.clipRect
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

fun checkmateShakeOffsetPack2(effect: CheckmateEffect, progress: Float): Offset = when (effect) {
    CheckmateEffect.METEOR_SMASH -> {
        if (progress in 0.24f..0.60f) {
            val k = 1f - ((progress - 0.24f) / 0.36f)
            val mag = k * k
            Offset(sin(progress * 145f) * 20f * mag, cos(progress * 125f) * 16f * mag)
        } else Offset.Zero
    }
    CheckmateEffect.GLITCH_DELETE -> {
        if (progress in 0.08f..0.68f) {
            val jitter = sin(progress * 230f) * cos(progress * 97f)
            Offset(jitter * 9f, sin(progress * 180f) * 4f)
        } else Offset.Zero
    }
    CheckmateEffect.PORTAL_DROP -> {
        if (progress in 0.16f..0.52f) {
            val k = sin(((progress - 0.16f) / 0.36f) * PI).toFloat() * 0.45f
            Offset(0f, sin(progress * 68f) * 5f * k)
        } else Offset.Zero
    }
    CheckmateEffect.CROWN_CRUSH -> {
        if (progress in 0.28f..0.58f) {
            val k = 1f - ((progress - 0.28f) / 0.30f)
            val mag = k * k
            Offset(sin(progress * 130f) * 11f * mag, cos(progress * 155f) * 18f * mag)
        } else Offset.Zero
    }
    else -> Offset.Zero
}

fun DrawScope.drawMatedKingPack2(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    effect: CheckmateEffect,
    mp: Float,
    customization: PieceCustomization
) {
    when (effect) {
        CheckmateEffect.METEOR_SMASH -> drawMeteorKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.GLITCH_DELETE -> drawGlitchKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.PORTAL_DROP -> drawPortalKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.CROWN_CRUSH -> drawCrownCrushKing(piece, topLeft, cellSize, mp, customization)
        else -> Unit
    }
}

fun DrawScope.drawCheckmateOverlayPack2(
    effect: CheckmateEffect,
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    when (effect) {
        CheckmateEffect.METEOR_SMASH -> drawMeteorOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.GLITCH_DELETE -> drawGlitchOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.PORTAL_DROP -> drawPortalOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.CROWN_CRUSH -> drawCrownCrushOverlay(center, topLeft, cellSize, mp)
        else -> Unit
    }
}

// -------------------------------------------------------------------------
// 9. METEOR SMASH (Blazing asteroid slams the square & cracks the floor)
// -------------------------------------------------------------------------

private fun DrawScope.drawMeteorKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    if (mp >= 0.30f) return
    val brace = ((mp - 0.12f) / 0.18f).coerceIn(0f, 1f)
    val squash = 1f - 0.35f * brace * brace
    val pivot = Offset(topLeft.x + cellSize * 0.5f, topLeft.y + cellSize * 0.88f)
    scale(scaleX = 1f + 0.18f * brace, scaleY = squash, pivot = pivot) {
        translate(left = topLeft.x, top = topLeft.y) {
            drawChessPiece(piece, cellSize, customization)
        }
    }
}

private fun DrawScope.drawMeteorOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    // 1. Incoming fiery asteroid streak
    if (mp < 0.32f) {
        val t = (mp / 0.28f).coerceIn(0f, 1f)
        val eased = t * t
        val startX = center.x + cellSize * 2.6f
        val startY = center.y - cellSize * 3.8f
        val mx = startX + (center.x - startX) * eased
        val my = startY + (center.y - startY) * eased

        // Tail fire trail
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0xFFEA580C).copy(alpha = 0.72f), Color(0xFFFEF08A)),
                start = Offset(mx + cellSize * 1.6f, my - cellSize * 2.3f),
                end = Offset(mx, my)
            ),
            start = Offset(mx + cellSize * 1.6f, my - cellSize * 2.3f),
            end = Offset(mx, my),
            strokeWidth = cellSize * 0.42f,
            cap = StrokeCap.Round
        )

        // Glowing molten rock body
        val r = cellSize * 0.42f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF9C3), Color(0xFFF97316), Color(0xFF7C2D12)),
                center = Offset(mx - r * 0.2f, my - r * 0.2f),
                radius = r * 1.35f
            ),
            radius = r,
            center = Offset(mx, my)
        )
        drawCircle(
            color = Color(0xFF431407).copy(alpha = 0.72f),
            radius = r * 0.25f,
            center = Offset(mx + r * 0.22f, my + r * 0.16f)
        )
        drawCircle(
            color = Color(0xFF431407).copy(alpha = 0.65f),
            radius = r * 0.18f,
            center = Offset(mx - r * 0.26f, my + r * 0.28f)
        )
    }

    // 2. Impact crater, magma fissures & shockwave rings
    if (mp >= 0.25f) {
        val elapsed = ((mp - 0.25f) / 0.75f).coerceIn(0f, 1f)
        val glowFade = (1f - elapsed * 0.45f).coerceIn(0f, 1f)

        // White-orange blast flash
        if (elapsed < 0.25f) {
            val ft = sin((elapsed / 0.25f) * PI).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f * ft),
                        Color(0xFFF97316).copy(alpha = 0.75f * ft),
                        Color.Transparent
                    ),
                    center = center,
                    radius = cellSize * (0.9f + 1.4f * elapsed * 4f)
                ),
                radius = cellSize * (0.9f + 1.4f * elapsed * 4f),
                center = center
            )
        }

        // Scorched crater disc
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFEF08A).copy(alpha = 0.72f * glowFade),
                    Color(0xFFEA580C).copy(alpha = 0.65f * glowFade),
                    Color(0xFF1C0A05).copy(alpha = 0.85f)
                ),
                center = center,
                radius = cellSize * 0.62f
            ),
            topLeft = Offset(topLeft.x + cellSize * 0.04f, topLeft.y + cellSize * 0.14f),
            size = Size(cellSize * 0.92f, cellSize * 0.72f)
        )

        // Radiating magma crack lines
        for (i in 0 until 7) {
            val a = (2.0 * PI * i / 7.0 + 0.22).toFloat()
            val len = cellSize * (0.55f + (i % 3) * 0.25f) * (1f - (1f - elapsed).pow(2.4f))
            drawLine(
                color = Color(0xFFFB923C).copy(alpha = 0.90f * glowFade),
                start = center,
                end = Offset(center.x + cos(a) * len, center.y + sin(a) * len),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
        }

        drawShockwaveRing(center, cellSize, mp, start = 0.25f, duration = 0.48f, maxRadius = 4.6f, color = Color(0xFFF97316), widthFrac = 0.11f)
        drawShockwaveRing(center, cellSize, mp, start = 0.30f, duration = 0.52f, maxRadius = 3.8f, color = Color(0xFFFEF08A), widthFrac = 0.055f)

        // Tumbling volcanic debris & embers
        for (i in 0 until 18) {
            val a = (2.0 * PI * i / 18.0).toFloat()
            val speed = 0.9f + (i % 5) * 0.38f
            val dx = cos(a) * cellSize * speed * elapsed
            val dy = sin(a) * cellSize * speed * elapsed - cellSize * 0.85f * elapsed + cellSize * 1.4f * elapsed * elapsed
            val fade = (1f - elapsed).coerceIn(0f, 1f)
            val isRock = i % 3 == 0
            drawCircle(
                color = (if (isRock) Color(0xFF44403C) else if (i % 2 == 0) Color(0xFFF97316) else Color(0xFFFEF08A)).copy(alpha = 0.95f * fade),
                radius = cellSize * (if (isRock) 0.065f else 0.042f) * (0.4f + 0.6f * fade),
                center = Offset(center.x + dx, center.y + dy)
            )
        }
    }
}

// -------------------------------------------------------------------------
// 10. GLITCH DELETE (Chromatic aberration, scanline tears & pixel erasure)
// -------------------------------------------------------------------------

private fun DrawScope.drawGlitchKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    if (mp >= 0.72f) return
    val strips = 6
    val stripH = cellSize / strips
    val decay = (1f - (mp / 0.72f).pow(1.8f)).coerceIn(0f, 1f)

    for (i in 0 until strips) {
        // Progressively erase random strips as mp approaches 0.72
        val vanishAt = 0.32f + ((i * 37) % 10) * 0.042f
        if (mp > vanishAt) continue
        val jitterX = if (mp > 0.08f) sin(mp * 140f + i * 2.4f) * cellSize * 0.22f * (1f - decay * 0.3f) else 0f
        clipRect(
            left = topLeft.x - cellSize * 0.35f,
            top = topLeft.y + i * stripH,
            right = topLeft.x + cellSize * 1.35f,
            bottom = topLeft.y + (i + 1) * stripH
        ) {
            translate(left = topLeft.x + jitterX, top = topLeft.y) {
                drawChessPiece(piece, cellSize, customization)
            }
        }
    }
}

private fun DrawScope.drawGlitchOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    val active = sin(mp.coerceIn(0f, 1f) * PI).toFloat()
    // RGB chromatic ghost bars around the square
    for (i in 0 until 8) {
        val phase = (mp * 18f + i * 1.7f)
        val bx = topLeft.x + (sin(phase) * 0.45f) * cellSize
        val by = topLeft.y + ((i / 8f) * cellSize)
        val bw = cellSize * (0.45f + 0.55f * ((sin(phase * 1.3f) + 1f) * 0.5f))
        val bh = cellSize * (0.04f + (i % 3) * 0.02f)
        val col = when (i % 3) {
            0 -> Color(0xFF22D3EE)
            1 -> Color(0xFFF43F5E)
            else -> Color(0xFFA78BFA)
        }
        drawRect(
            color = col.copy(alpha = 0.72f * active),
            topLeft = Offset(bx, by),
            size = Size(bw, bh)
        )
    }

    // Floating corrupted pixel blocks evaporating upward
    if (mp >= 0.14f) {
        val t = ((mp - 0.14f) / 0.86f).coerceIn(0f, 1f)
        for (i in 0 until 20) {
            val col = i % 5
            val row = i / 5
            val px = topLeft.x + cellSize * (0.14f + col * 0.18f) + sin(t * 20f + i) * cellSize * 0.12f
            val py = topLeft.y + cellSize * (0.16f + row * 0.18f) - t * cellSize * (0.5f + (i % 4) * 0.28f)
            val s = cellSize * 0.10f * (1f - t * 0.75f)
            val alpha = ((1f - t) * 0.92f).coerceIn(0f, 1f)
            val color = when (i % 4) {
                0 -> Color(0xFF22D3EE)
                1 -> Color(0xFFE879F9)
                2 -> Color(0xFFFFFFFF)
                else -> Color(0xFF000000)
            }
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(px, py),
                size = Size(s, s),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }

    drawShockwaveRing(center, cellSize, mp, start = 0.18f, duration = 0.42f, maxRadius = 3.2f, color = Color(0xFF22D3EE), widthFrac = 0.06f)
}

// -------------------------------------------------------------------------
// 11. PORTAL DROP (Dimensional rift opens below & swallows the king)
// -------------------------------------------------------------------------

private fun DrawScope.drawPortalKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    if (mp >= 0.74f) return
    val dropT = ((mp - 0.22f) / 0.52f).coerceIn(0f, 1f)
    val eased = dropT * dropT
    val dropY = cellSize * 0.92f * eased
    val floorY = topLeft.y + cellSize * 0.88f

    clipRect(
        left = topLeft.x - cellSize * 0.2f,
        top = topLeft.y - cellSize * 0.3f,
        right = topLeft.x + cellSize * 1.2f,
        bottom = floorY
    ) {
        val tilt = sin(dropT * 10f) * 8f * dropT
        rotate(degrees = tilt, pivot = Offset(topLeft.x + cellSize * 0.5f, topLeft.y + cellSize * 0.5f + dropY)) {
            translate(left = topLeft.x, top = topLeft.y + dropY) {
                drawChessPiece(piece, cellSize, customization)
            }
        }
    }
}

private fun DrawScope.drawPortalOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    val openT = when {
        mp < 0.22f -> (mp / 0.22f)
        mp < 0.72f -> 1f
        else -> (1f - (mp - 0.72f) / 0.28f)
    }.coerceIn(0f, 1f)

    if (openT <= 0.02f) return
    val portalCenter = Offset(center.x, topLeft.y + cellSize * 0.84f)
    val rx = cellSize * 0.58f * openT
    val ry = cellSize * 0.22f * openT

    // Outer neon violet halo
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF0A0216),
                Color(0xFF7E22CE).copy(alpha = 0.88f * openT),
                Color(0xFFC084FC).copy(alpha = 0.55f * openT),
                Color.Transparent
            ),
            center = portalCenter,
            radius = rx * 1.7f
        ),
        topLeft = Offset(portalCenter.x - rx * 1.45f, portalCenter.y - ry * 2.0f),
        size = Size(rx * 2.9f, ry * 4.0f)
    )

    // Void ellipse
    drawOval(
        color = Color(0xFF030008),
        topLeft = Offset(portalCenter.x - rx, portalCenter.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )

    // Glowing swirling energy rim
    drawOval(
        color = Color(0xFFE879F9).copy(alpha = 0.95f * openT),
        topLeft = Offset(portalCenter.x - rx, portalCenter.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 4.2f * openT)
    )
    drawOval(
        color = Color(0xFF67E8F9).copy(alpha = 0.72f * openT),
        topLeft = Offset(portalCenter.x - rx * 0.78f, portalCenter.y - ry * 0.72f),
        size = Size(rx * 1.56f, ry * 1.44f),
        style = Stroke(width = 2.4f * openT)
    )

    // Rising dimensional sparks around the rift edge
    for (i in 0 until 14) {
        val phase = (mp * 2.6f + i * 0.17f) % 1f
        val a = (2.0 * PI * i / 14.0 + mp * 4f).toFloat()
        val sx = portalCenter.x + cos(a) * rx * 0.92f
        val sy = portalCenter.y + sin(a) * ry * 0.85f - phase * cellSize * 0.72f
        drawCircle(
            color = (if (i % 2 == 0) Color(0xFFE879F9) else Color(0xFF67E8F9)).copy(alpha = openT * sin(phase * PI).toFloat()),
            radius = cellSize * 0.036f,
            center = Offset(sx, sy)
        )
    }

    drawShockwaveRing(portalCenter, cellSize, mp, start = 0.72f, duration = 0.28f, maxRadius = 2.6f, color = Color(0xFFC084FC), widthFrac = 0.06f)
}

// -------------------------------------------------------------------------
// 12. CROWN CRUSH (Giant golden royal crown slams down from above)
// -------------------------------------------------------------------------

private fun DrawScope.drawCrownCrushKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    val crushT = ((mp - 0.26f) / 0.12f).coerceIn(0f, 1f)
    val scaleY = (1f - 0.76f * crushT).coerceAtLeast(0.22f)
    val scaleX = 1f + 0.34f * crushT
    val pivot = Offset(topLeft.x + cellSize * 0.5f, topLeft.y + cellSize * 0.92f)
    scale(scaleX = scaleX, scaleY = scaleY, pivot = pivot) {
        translate(left = topLeft.x, top = topLeft.y) {
            drawChessPiece(piece, cellSize, customization)
        }
    }
}

private fun DrawScope.drawCrownCrushOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    val fallT = ((mp - 0.04f) / 0.24f).coerceIn(0f, 1f)
    val dropEase = fallT * fallT
    val bounce = if (mp in 0.28f..0.44f) {
        sin(((mp - 0.28f) / 0.16f) * PI).toFloat() * cellSize * 0.14f
    } else 0f

    val crownBottomY = (center.y - cellSize * 2.8f) * (1f - dropEase) + (topLeft.y + cellSize * 0.86f) * dropEase - bounce
    val crownW = cellSize * 0.98f
    val crownH = cellSize * 0.62f
    val cx = center.x

    val crownPath = Path().apply {
        moveTo(cx - crownW * 0.44f, crownBottomY)
        lineTo(cx - crownW * 0.52f, crownBottomY - crownH * 0.82f)
        lineTo(cx - crownW * 0.22f, crownBottomY - crownH * 0.42f)
        lineTo(cx, crownBottomY - crownH)
        lineTo(cx + crownW * 0.22f, crownBottomY - crownH * 0.42f)
        lineTo(cx + crownW * 0.52f, crownBottomY - crownH * 0.82f)
        lineTo(cx + crownW * 0.44f, crownBottomY)
        close()
    }

    // Golden drop aura once landed
    if (mp >= 0.28f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE047).copy(alpha = 0.55f), Color.Transparent),
                center = Offset(cx, crownBottomY - crownH * 0.3f),
                radius = cellSize * 0.95f
            ),
            radius = cellSize * 0.95f,
            center = Offset(cx, crownBottomY - crownH * 0.3f)
        )
    }

    drawPath(
        path = crownPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFEF9C3), Color(0xFFFBBF24), Color(0xFFB45309)),
            startY = crownBottomY - crownH,
            endY = crownBottomY
        )
    )
    drawPath(crownPath, color = Color(0xFF78350F), style = Stroke(width = 3f))

    // Crown tip jewels
    val tips = listOf(
        Offset(cx - crownW * 0.52f, crownBottomY - crownH * 0.82f),
        Offset(cx, crownBottomY - crownH),
        Offset(cx + crownW * 0.52f, crownBottomY - crownH * 0.82f)
    )
    for (tip in tips) {
        drawCircle(color = Color(0xFFFEF08A), radius = cellSize * 0.068f, center = tip)
        drawCircle(color = Color(0xFF92400E), radius = cellSize * 0.068f, center = tip, style = Stroke(width = 1.6f))
    }

    // Base band jewels
    val jewelY = crownBottomY - crownH * 0.17f
    drawCircle(color = Color(0xFFEF4444), radius = cellSize * 0.055f, center = Offset(cx - crownW * 0.22f, jewelY))
    drawCircle(color = Color(0xFF10B981), radius = cellSize * 0.065f, center = Offset(cx, jewelY))
    drawCircle(color = Color(0xFF38BDF8), radius = cellSize * 0.055f, center = Offset(cx + crownW * 0.22f, jewelY))

    // Impact golden confetti sparks & shockwave
    if (mp >= 0.28f) {
        val elapsed = ((mp - 0.28f) / 0.72f).coerceIn(0f, 1f)
        drawShockwaveRing(Offset(cx, crownBottomY), cellSize, mp, start = 0.28f, duration = 0.44f, maxRadius = 3.8f, color = Color(0xFFFDE047), widthFrac = 0.075f)
        for (i in 0 until 18) {
            val a = (2.0 * PI * i / 18.0).toFloat()
            val d = cellSize * (0.35f + 1.45f * (1f - (1f - elapsed).pow(2f)))
            val sx = cx + cos(a) * d
            val sy = (crownBottomY - crownH * 0.2f) + sin(a) * d * 0.7f - cellSize * 0.25f * elapsed
            val fade = (1f - elapsed).coerceIn(0f, 1f)
            drawCircle(
                color = (if (i % 3 == 0) Color.White else if (i % 2 == 0) Color(0xFFFDE047) else Color(0xFFF59E0B)).copy(alpha = 0.92f * fade),
                radius = cellSize * 0.040f * fade + 1.2f,
                center = Offset(sx, sy)
            )
        }
    }
}
