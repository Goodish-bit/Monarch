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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.Piece
import com.example.chess.PieceCustomization
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private data class KingShard(
    val startX: Float,
    val startY: Float,
    val velX: Float,
    val velY: Float,
    val spinDeg: Float,
    val sizeFrac: Float,
    val points: List<Offset>,
    val delay: Float,
    val isAccent: Boolean
)

private data class EffectMote(
    val angleRad: Float,
    val speedCells: Float,
    val driftYCells: Float,
    val radiusFrac: Float,
    val delay: Float,
    val tone: Int
)

private data class FlameTongue(
    val offsetX: Float,
    val widthFrac: Float,
    val maxHeightFrac: Float,
    val phase: Float,
    val speed: Float
)

private val KING_SHARDS: List<KingShard> = listOf(
    KingShard(0.00f, -0.36f, -0.32f, -1.05f, -310f, 0.10f, listOf(Offset(-0.4f, -0.9f), Offset(0.5f, -0.6f), Offset(0.3f, 0.8f), Offset(-0.6f, 0.5f)), 0.00f, true),
    KingShard(0.04f, -0.30f, 0.55f, -0.95f, 290f, 0.09f, listOf(Offset(0f, -0.9f), Offset(0.8f, 0.1f), Offset(0.2f, 0.8f), Offset(-0.7f, 0.2f)), 0.01f, false),
    KingShard(-0.14f, -0.22f, -0.88f, -0.78f, -240f, 0.12f, listOf(Offset(-0.8f, -0.5f), Offset(0.6f, -0.7f), Offset(0.7f, 0.4f), Offset(-0.4f, 0.7f)), 0.02f, false),
    KingShard(0.14f, -0.20f, 0.92f, -0.72f, 260f, 0.12f, listOf(Offset(-0.5f, -0.8f), Offset(0.8f, -0.2f), Offset(0.5f, 0.7f), Offset(-0.6f, 0.4f)), 0.02f, true),
    KingShard(-0.18f, -0.06f, -1.02f, -0.45f, -200f, 0.13f, listOf(Offset(-0.7f, -0.7f), Offset(0.7f, -0.4f), Offset(0.5f, 0.6f), Offset(-0.8f, 0.5f)), 0.04f, false),
    KingShard(-0.04f, -0.04f, -0.35f, -0.62f, 185f, 0.13f, listOf(Offset(-0.5f, -0.8f), Offset(0.6f, -0.6f), Offset(0.8f, 0.5f), Offset(-0.4f, 0.8f)), 0.05f, false),
    KingShard(0.08f, -0.05f, 0.38f, -0.58f, -195f, 0.12f, listOf(Offset(-0.6f, -0.6f), Offset(0.7f, -0.7f), Offset(0.5f, 0.7f), Offset(-0.5f, 0.6f)), 0.04f, false),
    KingShard(0.20f, -0.02f, 1.08f, -0.36f, 230f, 0.12f, listOf(Offset(-0.4f, -0.8f), Offset(0.8f, -0.4f), Offset(0.6f, 0.6f), Offset(-0.7f, 0.3f)), 0.05f, false),
    KingShard(-0.12f, 0.10f, -0.72f, -0.25f, -165f, 0.13f, listOf(Offset(-0.8f, -0.4f), Offset(0.4f, -0.8f), Offset(0.8f, 0.4f), Offset(-0.3f, 0.8f)), 0.06f, false),
    KingShard(0.00f, 0.12f, 0.14f, -0.32f, 150f, 0.14f, listOf(Offset(-0.7f, -0.6f), Offset(0.7f, -0.5f), Offset(0.6f, 0.7f), Offset(-0.6f, 0.6f)), 0.07f, true),
    KingShard(0.14f, 0.12f, 0.76f, -0.20f, 195f, 0.13f, listOf(Offset(-0.5f, -0.7f), Offset(0.8f, -0.3f), Offset(0.4f, 0.8f), Offset(-0.7f, 0.5f)), 0.06f, false),
    KingShard(-0.22f, 0.25f, -0.68f, 0.05f, -135f, 0.12f, listOf(Offset(-0.9f, -0.4f), Offset(0.6f, -0.5f), Offset(0.7f, 0.5f), Offset(-0.8f, 0.5f)), 0.08f, false),
    KingShard(-0.08f, 0.28f, -0.28f, 0.08f, -95f, 0.13f, listOf(Offset(-0.7f, -0.5f), Offset(0.7f, -0.4f), Offset(0.8f, 0.5f), Offset(-0.6f, 0.5f)), 0.09f, false),
    KingShard(0.06f, 0.28f, 0.30f, 0.06f, 110f, 0.13f, listOf(Offset(-0.6f, -0.5f), Offset(0.8f, -0.4f), Offset(0.6f, 0.5f), Offset(-0.8f, 0.4f)), 0.09f, false),
    KingShard(0.22f, 0.26f, 0.72f, 0.04f, 140f, 0.12f, listOf(Offset(-0.7f, -0.4f), Offset(0.8f, -0.5f), Offset(0.7f, 0.5f), Offset(-0.6f, 0.5f)), 0.08f, false),
    KingShard(0.00f, 0.34f, -0.05f, 0.15f, 75f, 0.11f, listOf(Offset(-0.8f, -0.3f), Offset(0.8f, -0.3f), Offset(0.6f, 0.5f), Offset(-0.7f, 0.5f)), 0.11f, true)
)

private val EFFECT_MOTES: List<EffectMote> = List(28) { i ->
    val angle = (2.0 * PI * i / 28.0 + (i % 3) * 0.13).toFloat()
    EffectMote(
        angleRad = angle,
        speedCells = 0.65f + (i % 5) * 0.38f,
        driftYCells = -0.35f - (i % 4) * 0.22f,
        radiusFrac = 0.028f + (i % 3) * 0.016f,
        delay = (i % 7) * 0.032f,
        tone = i % 3
    )
}

private val FLAME_TONGUES: List<FlameTongue> = listOf(
    FlameTongue(-0.32f, 0.22f, 0.88f, 0.3f, 14f),
    FlameTongue(-0.18f, 0.28f, 1.15f, 1.1f, 18f),
    FlameTongue(-0.04f, 0.32f, 1.38f, 2.0f, 16f),
    FlameTongue(0.10f, 0.28f, 1.24f, 0.8f, 20f),
    FlameTongue(0.24f, 0.24f, 1.02f, 2.7f, 15f),
    FlameTongue(0.35f, 0.18f, 0.78f, 1.5f, 17f)
)

/**
 * Returns the screen shake offset (in px) for the current checkmate effect & progress.
 */
fun checkmateShakeOffset(effect: CheckmateEffect, progress: Float): Offset {
    if (progress <= 0.01f) return Offset.Zero
    return when (effect) {
        CheckmateEffect.SHATTER -> {
            if (progress in 0.01f..0.28f) {
                val k = 1f - ((progress - 0.01f) / 0.27f)
                val mag = k * k
                Offset(sin(progress * 95f) * 14f * mag, cos(progress * 115f) * 9f * mag)
            } else Offset.Zero
        }
        CheckmateEffect.SLICE -> {
            if (progress in 0.14f..0.32f) {
                val k = 1f - ((progress - 0.14f) / 0.18f)
                val mag = k * k
                Offset(sin(progress * 140f) * 16f * mag, cos(progress * 120f) * 11f * mag)
            } else Offset.Zero
        }
        CheckmateEffect.BURN -> {
            if (progress in 0.08f..0.36f) {
                val k = sin(((progress - 0.08f) / 0.28f) * PI).toFloat()
                Offset(sin(progress * 70f) * 5f * k, cos(progress * 82f) * 4f * k)
            } else Offset.Zero
        }
        CheckmateEffect.UFO_ABDUCTION -> {
            if (progress in 0.24f..0.55f) {
                val k = sin(((progress - 0.24f) / 0.31f) * PI).toFloat() * 0.45f
                Offset(sin(progress * 52f) * 3.5f * k, 0f)
            } else Offset.Zero
        }
        CheckmateEffect.LIGHTNING -> {
            if (progress in 0.14f..0.38f) {
                val k = 1f - ((progress - 0.14f) / 0.24f)
                val mag = k * k
                Offset(sin(progress * 155f) * 18f * mag, cos(progress * 135f) * 14f * mag)
            } else Offset.Zero
        }
        CheckmateEffect.ICE_FREEZE -> {
            if (progress in 0.16f..0.34f) {
                val k = sin(((progress - 0.16f) / 0.18f) * PI).toFloat() * 0.6f
                Offset(sin(progress * 110f) * 6f * k, 0f)
            } else Offset.Zero
        }
        CheckmateEffect.BLACK_HOLE -> {
            if (progress in 0.20f..0.72f) {
                val k = sin(((progress - 0.20f) / 0.52f) * PI).toFloat() * 0.55f
                Offset(sin(progress * 68f) * 5f * k, cos(progress * 74f) * 5f * k)
            } else Offset.Zero
        }
        CheckmateEffect.SLOW_TIME -> Offset.Zero // Bullet-time stays eerily calm & smooth
        CheckmateEffect.METEOR_SMASH,
        CheckmateEffect.GLITCH_DELETE,
        CheckmateEffect.PORTAL_DROP,
        CheckmateEffect.CROWN_CRUSH -> checkmateShakeOffsetPack2(effect, progress)
        CheckmateEffect.TSUNAMI_WAVE,
        CheckmateEffect.TORNADO_SPIN,
        CheckmateEffect.ORBITAL_BEAM,
        CheckmateEffect.KNIGHT_STAMPEDE -> checkmateShakeOffsetPack3(effect, progress)
    }
}

/**
 * Draws the mated king piece transformed according to the active [CheckmateEffect].
 */
fun DrawScope.drawMatedKingWithEffect(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    effect: CheckmateEffect,
    mp: Float,
    customization: PieceCustomization
) {
    when (effect) {
        CheckmateEffect.SLOW_TIME -> drawSlowTimeKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.SHATTER -> {
            if (mp < 0.22f) {
                val crackT = (mp / 0.22f).coerceIn(0f, 1f)
                val wobble = sin(crackT * 42f) * 9f * crackT
                val pivot = topLeft + Offset(cellSize * 0.5f, cellSize * 0.78f)
                rotate(degrees = wobble, pivot = pivot) {
                    translate(left = topLeft.x, top = topLeft.y) {
                        drawChessPiece(piece, cellSize, customization)
                    }
                }
                drawKingCracks(topLeft, cellSize, crackT)
            }
        }
        CheckmateEffect.UFO_ABDUCTION -> drawAbductedKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.SLICE -> drawSlicedKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.BURN -> drawBurningKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.LIGHTNING -> drawLightningKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.ICE_FREEZE -> drawFrozenKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.BLACK_HOLE -> drawBlackHoleKing(piece, topLeft, cellSize, mp, customization)
        CheckmateEffect.METEOR_SMASH,
        CheckmateEffect.GLITCH_DELETE,
        CheckmateEffect.PORTAL_DROP,
        CheckmateEffect.CROWN_CRUSH -> drawMatedKingPack2(piece, topLeft, cellSize, effect, mp, customization)
        CheckmateEffect.TSUNAMI_WAVE,
        CheckmateEffect.TORNADO_SPIN,
        CheckmateEffect.ORBITAL_BEAM,
        CheckmateEffect.KNIGHT_STAMPEDE -> drawMatedKingPack3(piece, topLeft, cellSize, effect, mp, customization)
    }
}

/**
 * Draws the full effect overlay (vignette, lock-on frame, beams, flames, blades, shards, clocks).
 */
fun DrawScope.drawCheckmateOverlay(
    effect: CheckmateEffect,
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    matedKingPiece: Piece?,
    mp: Float,
    matePulse: Float,
    pieceCustomization: PieceCustomization,
    vignetteRadiusCells: Float = 3.8f
) {
    val accent = effect.accentColor
    val dimAlpha = (mp / 0.30f).coerceIn(0f, 1f) * when (effect) {
        CheckmateEffect.SLOW_TIME -> 0.46f
        CheckmateEffect.UFO_ABDUCTION -> 0.44f
        CheckmateEffect.BURN -> 0.42f
        else -> 0.38f
    }

    // Atmosphere vignette
    val vignetteTint = when (effect) {
        CheckmateEffect.SLOW_TIME -> Color(0xFF04101F)
        CheckmateEffect.UFO_ABDUCTION -> Color(0xFF021611)
        CheckmateEffect.BURN -> Color(0xFF1A0703)
        CheckmateEffect.SLICE -> Color(0xFF18040A)
        CheckmateEffect.LIGHTNING -> Color(0xFF060E24)
        CheckmateEffect.ICE_FREEZE -> Color(0xFF041821)
        CheckmateEffect.BLACK_HOLE -> Color(0xFF05020E)
        CheckmateEffect.METEOR_SMASH -> Color(0xFF1F0902)
        CheckmateEffect.GLITCH_DELETE -> Color(0xFF041418)
        CheckmateEffect.PORTAL_DROP -> Color(0xFF120220)
        CheckmateEffect.CROWN_CRUSH -> Color(0xFF1A1403)
        CheckmateEffect.TSUNAMI_WAVE -> Color(0xFF041421)
        CheckmateEffect.TORNADO_SPIN -> Color(0xFF0E1318)
        CheckmateEffect.ORBITAL_BEAM -> Color(0xFF180418)
        CheckmateEffect.KNIGHT_STAMPEDE -> Color(0xFF1A1003)
        CheckmateEffect.SHATTER -> Color.Black
    }
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, vignetteTint.copy(alpha = dimAlpha)),
            center = center,
            radius = cellSize * vignetteRadiusCells
        ),
        size = size
    )

    // Crisp themed lock-on frame
    drawRect(
        color = accent.copy(alpha = 0.88f),
        topLeft = topLeft + Offset(2f, 2f),
        size = Size(cellSize - 4f, cellSize - 4f),
        style = Stroke(width = 4f)
    )

    when (effect) {
        CheckmateEffect.SLOW_TIME -> drawSlowTimeOverlay(center, cellSize, mp, matePulse)
        CheckmateEffect.SHATTER -> drawShatterOverlay(center, cellSize, matedKingPiece, mp, matePulse, pieceCustomization)
        CheckmateEffect.UFO_ABDUCTION -> drawUfoOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.SLICE -> drawSliceOverlay(center, cellSize, mp)
        CheckmateEffect.BURN -> drawBurnOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.LIGHTNING -> drawLightningOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.ICE_FREEZE -> drawIceFreezeOverlay(center, topLeft, cellSize, mp)
        CheckmateEffect.BLACK_HOLE -> drawBlackHoleOverlay(center, cellSize, mp)
        CheckmateEffect.METEOR_SMASH,
        CheckmateEffect.GLITCH_DELETE,
        CheckmateEffect.PORTAL_DROP,
        CheckmateEffect.CROWN_CRUSH -> drawCheckmateOverlayPack2(effect, center, topLeft, cellSize, mp)
        CheckmateEffect.TSUNAMI_WAVE,
        CheckmateEffect.TORNADO_SPIN,
        CheckmateEffect.ORBITAL_BEAM,
        CheckmateEffect.KNIGHT_STAMPEDE -> drawCheckmateOverlayPack3(effect, center, topLeft, cellSize, mp)
    }
}

// -------------------------------------------------------------------------
// 1. SLOW TIME (Default — Bullet-time dilation & freezing analog clock)
// -------------------------------------------------------------------------

private fun DrawScope.drawSlowTimeKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    // Nonlinear temporal easing: starts moving quickly, then drags almost to a standstill
    val timeWarp = 1f - (1f - mp.coerceIn(0f, 1f)).pow(2.8f)
    val tiltDeg = 28f * timeWarp
    val driftY = cellSize * 0.06f * timeWarp
    val pivot = topLeft + Offset(cellSize * 0.5f, cellSize * 0.80f)

    // 3 translucent cyan/white ghost afterimages trailing behind in slow motion
    val trailOffsets = listOf(0.55f to 0.14f, 0.72f to 0.24f, 0.87f to 0.36f)
    for ((lag, alphaMul) in trailOffsets) {
        if (mp > 0.08f) {
            val ghostTilt = tiltDeg * lag
            val ghostOffset = Offset(topLeft.x - cellSize * 0.04f * (1f - lag) * timeWarp, topLeft.y + driftY * lag)
            rotate(degrees = ghostTilt, pivot = pivot) {
                translate(left = ghostOffset.x, top = ghostOffset.y) {
                    drawChessPiece(piece, cellSize, customization)
                }
            }
            // Cool cyan ghost shimmer ring
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = alphaMul * (1f - mp * 0.3f)),
                radius = cellSize * (0.42f + 0.08f * (1f - lag)),
                center = Offset(ghostOffset.x + cellSize * 0.5f, ghostOffset.y + cellSize * 0.5f),
                style = Stroke(width = 1.8f)
            )
        }
    }

    // Main king gently tipping backward in suspended slow motion
    rotate(degrees = tiltDeg, pivot = pivot) {
        translate(left = topLeft.x, top = topLeft.y + driftY) {
            drawChessPiece(piece, cellSize, customization)
        }
    }
}

private fun DrawScope.drawSlowTimeOverlay(
    center: Offset,
    cellSize: Float,
    mp: Float,
    matePulse: Float
) {
    // Time-slow curve: hands tick fast initially then crawl nearly to a stop
    val clockProgress = 1f - (1f - mp.coerceIn(0f, 1f)).pow(3.2f)
    val dialAlpha = (sin((mp.coerceIn(0f, 1f)) * PI).toFloat() * 1.15f).coerceIn(0f, 0.85f)
    val dialRadius = cellSize * (0.72f + 0.24f * clockProgress)

    // Translucent cyan temporal glow behind the king
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF38BDF8).copy(alpha = 0.28f * dialAlpha),
                Color(0xFF0EA5E9).copy(alpha = 0.08f * dialAlpha),
                Color.Transparent
            ),
            center = center,
            radius = dialRadius * 1.45f
        ),
        radius = dialRadius * 1.45f,
        center = center
    )

    // Analog clock face & 12 tick marks around the king
    if (dialAlpha > 0.03f) {
        drawCircle(
            color = Color(0xFF7DD3FC).copy(alpha = 0.70f * dialAlpha),
            radius = dialRadius,
            center = center,
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.30f * dialAlpha),
            radius = dialRadius * 0.86f,
            center = center,
            style = Stroke(width = 1.2f)
        )
        for (i in 0 until 12) {
            val a = (2.0 * PI * i / 12.0 - PI / 2.0).toFloat()
            val inner = if (i % 3 == 0) dialRadius * 0.78f else dialRadius * 0.88f
            val outer = dialRadius * 0.98f
            drawLine(
                color = (if (i % 3 == 0) Color.White else Color(0xFF7DD3FC)).copy(alpha = 0.85f * dialAlpha),
                start = Offset(center.x + cos(a) * inner, center.y + sin(a) * inner),
                end = Offset(center.x + cos(a) * outer, center.y + sin(a) * outer),
                strokeWidth = if (i % 3 == 0) 3f else 1.5f,
                cap = StrokeCap.Round
            )
        }

        // Minute hand sweeps rapidly then freezes mid-arc
        val minAngle = (-90f + clockProgress * 315f) * (PI.toFloat() / 180f)
        val hourAngle = (-90f + clockProgress * 42f) * (PI.toFloat() / 180f)
        drawLine(
            color = Color.White.copy(alpha = 0.90f * dialAlpha),
            start = center,
            end = Offset(center.x + cos(minAngle) * dialRadius * 0.74f, center.y + sin(minAngle) * dialRadius * 0.74f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF38BDF8).copy(alpha = 0.95f * dialAlpha),
            start = center,
            end = Offset(center.x + cos(hourAngle) * dialRadius * 0.48f, center.y + sin(hourAngle) * dialRadius * 0.48f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.95f * dialAlpha),
            radius = cellSize * 0.045f,
            center = center
        )
    }

    // Slow-motion concentric dilation ripples
    drawShockwaveRing(center, cellSize, mp, start = 0.04f, duration = 0.72f, maxRadius = 3.6f, color = Color(0xFF38BDF8), widthFrac = 0.055f)
    drawShockwaveRing(center, cellSize, mp, start = 0.18f, duration = 0.78f, maxRadius = 2.8f, color = Color.White, widthFrac = 0.032f)

    // Floating suspended time-crystal motes slowing to a near freeze
    for (mote in EFFECT_MOTES) {
        val raw = ((mp - mote.delay) / (1f - mote.delay)).coerceIn(0f, 1f)
        if (raw <= 0f) continue
        // Heavy ease-out simulates particles suspended in frozen air
        val slowT = 1f - (1f - raw).pow(3.0f)
        val dist = mote.speedCells * cellSize * 0.95f * slowT
        val mx = center.x + cos(mote.angleRad) * dist
        val my = center.y + sin(mote.angleRad) * dist + mote.driftYCells * cellSize * 0.55f * slowT
        val fade = sin(raw * PI).toFloat().coerceIn(0f, 1f)
        val color = when (mote.tone) {
            0 -> Color(0xFF38BDF8)
            1 -> Color(0xFFE0F2FE)
            else -> Color(0xFFFBBF24)
        }
        drawCircle(
            color = color.copy(alpha = 0.85f * fade),
            radius = mote.radiusFrac * cellSize * (0.75f + 0.35f * (1f - slowT)),
            center = Offset(mx, my)
        )
    }

    // Lingering pulsing freeze ring once settled
    if (mp > 0.65f) {
        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = 0.50f),
            radius = cellSize * 0.48f * matePulse,
            center = center,
            style = Stroke(width = 2.5f)
        )
    }
}

// -------------------------------------------------------------------------
// 2. SHATTER (Cracks, flash & crumbling shards)
// -------------------------------------------------------------------------

private fun DrawScope.drawShatterOverlay(
    center: Offset,
    cellSize: Float,
    matedKingPiece: Piece?,
    mp: Float,
    matePulse: Float,
    pieceCustomization: PieceCustomization
) {
    if (mp > 0.25f) {
        drawCircle(
            color = Color(0xFFEF4444).copy(alpha = 0.55f),
            radius = cellSize * 0.44f * matePulse,
            center = center,
            style = Stroke(width = 3f)
        )
    }

    // White-gold shatter flash
    if (mp in 0.18f..0.38f) {
        val ft = (mp - 0.18f) / 0.20f
        val flashAlpha = sin(ft * PI).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f * flashAlpha),
                    Color(0xFFFBBF24).copy(alpha = 0.65f * flashAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = cellSize * (0.65f + 0.75f * ft)
            ),
            radius = cellSize * (0.65f + 0.75f * ft),
            center = center
        )
    }

    drawShockwaveRing(center, cellSize, mp, start = 0.16f, duration = 0.36f, maxRadius = 3.2f, color = Color.White, widthFrac = 0.08f)
    drawShockwaveRing(center, cellSize, mp, start = 0.20f, duration = 0.48f, maxRadius = 4.6f, color = Color(0xFFEF4444), widthFrac = 0.10f)
    drawShockwaveRing(center, cellSize, mp, start = 0.28f, duration = 0.52f, maxRadius = 4.0f, color = Color(0xFFFBBF24), widthFrac = 0.06f)

    if (mp >= 0.22f && matedKingPiece != null) {
        val tint = pieceCustomization.tintFor(matedKingPiece.color)
        val elapsed = ((mp - 0.22f) / 0.78f).coerceIn(0f, 1f)

        for (shard in KING_SHARDS) {
            val t = ((elapsed - shard.delay) / (1f - shard.delay)).coerceIn(0f, 1f)
            if (t <= 0f) continue
            val gravity = 2.65f
            val sx = center.x + (shard.startX + shard.velX * t) * cellSize
            val sy = center.y + (shard.startY + shard.velY * t + 0.5f * gravity * t * t) * cellSize
            val alpha = (1f - (t - 0.62f).coerceAtLeast(0f) / 0.38f).coerceIn(0f, 1f)
            val r = shard.sizeFrac * cellSize
            val shardColor = if (shard.isAccent) Color(0xFFFBBF24).copy(alpha = alpha) else tint.fill.copy(alpha = alpha)
            val edgeColor = if (shard.isAccent) Color(0xFFEF4444).copy(alpha = alpha) else tint.stroke.copy(alpha = alpha)

            rotate(degrees = shard.spinDeg * t, pivot = Offset(sx, sy)) {
                val poly = Path().apply {
                    shard.points.forEachIndexed { idx, pt ->
                        val px = sx + pt.x * r
                        val py = sy + pt.y * r
                        if (idx == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(poly, color = shardColor)
                drawPath(poly, color = edgeColor, style = Stroke(width = 2f))
            }
        }

        for (mote in EFFECT_MOTES) {
            val t = ((elapsed - mote.delay) / (1f - mote.delay)).coerceIn(0f, 1f)
            if (t <= 0f) continue
            val dist = mote.speedCells * cellSize * (1f - (1f - t) * (1f - t))
            val mx = center.x + cos(mote.angleRad) * dist
            val my = center.y + sin(mote.angleRad) * dist + mote.driftYCells * cellSize * t
            val alpha = ((1f - t) * 0.92f).coerceIn(0f, 1f)
            val color = when (mote.tone) {
                0 -> Color(0xFFFBBF24)
                1 -> Color(0xFFEF4444)
                else -> Color.White
            }
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = mote.radiusFrac * cellSize * (0.5f + 0.5f * (1f - t)),
                center = Offset(mx, my)
            )
        }
    }
}

// -------------------------------------------------------------------------
// 3. UFO ABDUCTION (Flying saucer, emerald tractor beam & levitation)
// -------------------------------------------------------------------------

private fun DrawScope.drawAbductedKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    // Once pulled inside the hatch at mp >= 0.72, king is gone!
    if (mp >= 0.72f) return
    val liftT = ((mp - 0.24f) / 0.48f).coerceIn(0f, 1f)
    val eased = liftT * liftT * (3f - 2f * liftT)
    val wobbleX = if (liftT > 0f) sin(liftT * 26f) * cellSize * 0.08f * (1f - eased * 0.6f) else 0f
    val wobbleDeg = if (liftT > 0f) sin(liftT * 18f) * 14f * (1f - eased * 0.4f) else 0f
    val liftY = -cellSize * 1.18f * eased
    val scaleX = 1f - 0.72f * eased
    val scaleY = 1f + 0.22f * sin(liftT * PI).toFloat() - 0.75f * eased
    val pivot = Offset(topLeft.x + cellSize * 0.5f + wobbleX, topLeft.y + cellSize * 0.5f + liftY)

    rotate(degrees = wobbleDeg, pivot = pivot) {
        scale(scaleX = scaleX.coerceAtLeast(0.08f), scaleY = scaleY.coerceAtLeast(0.08f), pivot = pivot) {
            translate(left = topLeft.x + wobbleX, top = topLeft.y + liftY) {
                drawChessPiece(piece, cellSize, customization)
            }
        }
    }
}

private fun DrawScope.drawUfoOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    val hoverY = center.y - cellSize * 1.25f
    val ufoX: Float
    val ufoY: Float
    val tiltDeg: Float

    when {
        mp < 0.22f -> {
            // Swoop in from upper-left
            val t = (mp / 0.22f).coerceIn(0f, 1f)
            val eased = 1f - (1f - t).pow(3f)
            ufoX = center.x - cellSize * 2.1f * (1f - eased)
            ufoY = hoverY - cellSize * 0.9f * (1f - eased)
            tiltDeg = 18f * (1f - eased)
        }
        mp < 0.74f -> {
            // Steady hover with subtle bob
            val bob = sin((mp - 0.22f) * 16f) * cellSize * 0.045f
            ufoX = center.x
            ufoY = hoverY + bob
            tiltDeg = sin((mp - 0.22f) * 10f) * 3f
        }
        else -> {
            // Warp speed zip-off to upper-right!
            val t = ((mp - 0.74f) / 0.26f).coerceIn(0f, 1f)
            val accel = t * t
            ufoX = center.x + cellSize * 3.8f * accel
            ufoY = hoverY - cellSize * 2.4f * accel
            tiltDeg = -24f * accel
            // Glowing hyperspace trail streak
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color(0xFF34D399).copy(alpha = 0.85f * (1f - t)), Color.White.copy(alpha = 0.9f * (1f - t))),
                    start = Offset(center.x, hoverY),
                    end = Offset(ufoX, ufoY)
                ),
                start = Offset(center.x, hoverY),
                end = Offset(ufoX, ufoY),
                strokeWidth = cellSize * 0.14f * (1f - t * 0.7f),
                cap = StrokeCap.Round
            )
        }
    }

    // Volumetric emerald-cyan tractor beam cone
    if (mp in 0.18f..0.76f) {
        val beamFade = when {
            mp < 0.26f -> (mp - 0.18f) / 0.08f
            mp > 0.68f -> (0.76f - mp) / 0.08f
            else -> 1f
        }.coerceIn(0f, 1f)

        val conePath = Path().apply {
            moveTo(ufoX - cellSize * 0.22f, ufoY + cellSize * 0.08f)
            lineTo(ufoX + cellSize * 0.22f, ufoY + cellSize * 0.08f)
            lineTo(center.x + cellSize * 0.56f, topLeft.y + cellSize * 0.92f)
            lineTo(center.x - cellSize * 0.56f, topLeft.y + cellSize * 0.92f)
            close()
        }
        drawPath(
            path = conePath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFA7F3D0).copy(alpha = 0.72f * beamFade),
                    Color(0xFF34D399).copy(alpha = 0.36f * beamFade),
                    Color(0xFF059669).copy(alpha = 0.16f * beamFade)
                ),
                startY = ufoY,
                endY = topLeft.y + cellSize
            )
        )

        // Glowing target rings on the square floor
        drawOval(
            color = Color(0xFF6EE7B7).copy(alpha = 0.85f * beamFade),
            topLeft = Offset(center.x - cellSize * 0.46f, center.y + cellSize * 0.20f),
            size = Size(cellSize * 0.92f, cellSize * 0.28f),
            style = Stroke(width = 3f)
        )

        // Rising tractor-beam sparkles & scan rings
        for (i in 0 until 6) {
            val phase = ((mp * 3.8f + i / 6f) % 1f)
            val ry = (topLeft.y + cellSize * 0.86f) - phase * ((topLeft.y + cellSize * 0.86f) - (ufoY + cellSize * 0.12f))
            val halfW = cellSize * (0.48f - 0.26f * phase)
            drawLine(
                color = Color(0xFF6EE7B7).copy(alpha = 0.65f * beamFade * sin(phase * PI).toFloat()),
                start = Offset(ufoX - halfW, ry),
                end = Offset(ufoX + halfW, ry),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }
        for (i in 0 until 14) {
            val phase = ((mp * 3.2f + i * 0.19f) % 1f)
            val px = center.x + sin(i * 2.1f + mp * 8f) * cellSize * (0.38f - 0.20f * phase)
            val py = (topLeft.y + cellSize * 0.88f) - phase * ((topLeft.y + cellSize * 0.88f) - ufoY)
            drawCircle(
                color = Color(0xFFA7F3D0).copy(alpha = 0.85f * beamFade * sin(phase * PI).toFloat()),
                radius = cellSize * 0.032f,
                center = Offset(px, py)
            )
        }
    }

    // Draw the metallic flying saucer
    val saucerW = cellSize * 1.18f
    val saucerH = cellSize * 0.34f
    rotate(degrees = tiltDeg, pivot = Offset(ufoX, ufoY)) {
        // Soft underside beam glow
        drawCircle(
            color = Color(0xFF34D399).copy(alpha = 0.35f),
            radius = cellSize * 0.45f,
            center = Offset(ufoX, ufoY + saucerH * 0.4f)
        )
        // Glass dome
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFA7F3D0), Color(0xFF10B981), Color(0xFF065F46)),
                startY = ufoY - saucerH * 0.95f,
                endY = ufoY
            ),
            topLeft = Offset(ufoX - saucerW * 0.26f, ufoY - saucerH * 0.92f),
            size = Size(saucerW * 0.52f, saucerH * 1.12f)
        )
        // Main metallic hull
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFF4F4F5), Color(0xFF94A3B8), Color(0xFF334155)),
                startY = ufoY - saucerH * 0.45f,
                endY = ufoY + saucerH * 0.55f
            ),
            topLeft = Offset(ufoX - saucerW / 2f, ufoY - saucerH * 0.40f),
            size = Size(saucerW, saucerH)
        )
        drawOval(
            color = Color(0xFFE2E8F0).copy(alpha = 0.7f),
            topLeft = Offset(ufoX - saucerW / 2f, ufoY - saucerH * 0.40f),
            size = Size(saucerW, saucerH),
            style = Stroke(width = 1.8f)
        )
        // 5 cycling glowing rim lights
        for (i in 0 until 5) {
            val frac = (i - 2) / 2f
            val lx = ufoX + frac * saucerW * 0.36f
            val ly = ufoY + saucerH * 0.14f + (1f - frac * frac) * saucerH * 0.12f
            val active = ((mp * 14f).toInt() % 5) == i
            drawCircle(
                color = if (active) Color(0xFFFFFFFF) else Color(0xFF34D399),
                radius = cellSize * (if (active) 0.052f else 0.036f),
                center = Offset(lx, ly)
            )
        }
    }

    // Small glowing abduction hatch flash when beam closes
    if (mp in 0.70f..0.82f) {
        val ft = sin(((mp - 0.70f) / 0.12f) * PI).toFloat()
        drawCircle(
            color = Color.White.copy(alpha = 0.90f * ft),
            radius = cellSize * 0.35f * ft,
            center = Offset(ufoX, ufoY + cellSize * 0.08f)
        )
    }
}

// -------------------------------------------------------------------------
// 4. SLICE (Laser katana slash splits the king cleanly in two)
// -------------------------------------------------------------------------

private fun DrawScope.drawSlicedKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    if (mp < 0.22f) {
        translate(left = topLeft.x, top = topLeft.y) {
            drawChessPiece(piece, cellSize, customization)
        }
        return
    }
    val splitT = ((mp - 0.22f) / 0.66f).coerceIn(0f, 1f)
    val slide = 1f - (1f - splitT).pow(2.4f)
    val fade = (1f - (mp - 0.72f).coerceAtLeast(0f) / 0.28f).coerceIn(0f, 1f)
    if (fade <= 0.02f) return

    val cx = topLeft.x + cellSize * 0.5f
    val cy = topLeft.y + cellSize * 0.5f
    val pad = cellSize * 0.8f

    // Diagonal cut runs from lower-left to upper-right across the king's torso
    val topClip = Path().apply {
        moveTo(cx - pad, cy - pad)
        lineTo(cx + pad, cy - pad)
        lineTo(cx + pad, cy - cellSize * 0.26f)
        lineTo(cx - pad, cy + cellSize * 0.28f)
        close()
    }
    val bottomClip = Path().apply {
        moveTo(cx - pad, cy + cellSize * 0.28f)
        lineTo(cx + pad, cy - cellSize * 0.26f)
        lineTo(cx + pad, cy + pad)
        lineTo(cx - pad, cy + pad)
        close()
    }

    // Upper half slides up-right & rotates
    val upDx = cellSize * 0.26f * slide
    val upDy = -cellSize * 0.20f * slide
    rotate(degrees = 14f * slide, pivot = Offset(cx + upDx, cy + upDy)) {
        translate(left = upDx, top = upDy) {
            clipPath(topClip) {
                translate(left = topLeft.x, top = topLeft.y) {
                    drawChessPiece(piece, cellSize, customization)
                }
            }
        }
    }

    // Lower half kicks slightly down-left
    val dnDx = -cellSize * 0.14f * slide
    val dnDy = cellSize * 0.08f * slide
    rotate(degrees = -9f * slide, pivot = Offset(cx + dnDx, cy + dnDy + cellSize * 0.25f)) {
        translate(left = dnDx, top = dnDy) {
            clipPath(bottomClip) {
                translate(left = topLeft.x, top = topLeft.y) {
                    drawChessPiece(piece, cellSize, customization)
                }
            }
        }
    }

    // Soft rose fade veil when dissolving away at the tail end
    if (fade < 0.98f) {
        drawCircle(
            color = Color(0xFF000000).copy(alpha = (1f - fade) * 0.65f),
            radius = cellSize * 0.72f,
            center = Offset(cx, cy)
        )
    }
}

private fun DrawScope.drawSliceOverlay(center: Offset, cellSize: Float, mp: Float) {
    // Blazing diagonal blade slash across the king
    if (mp in 0.08f..0.42f) {
        val slashT = ((mp - 0.08f) / 0.14f).coerceIn(0f, 1f)
        val fade = (1f - (mp - 0.22f).coerceAtLeast(0f) / 0.20f).coerceIn(0f, 1f)
        val start = Offset(center.x - cellSize * 1.15f, center.y + cellSize * 0.42f)
        val fullEnd = Offset(center.x + cellSize * 1.15f, center.y - cellSize * 0.42f)
        val currEnd = Offset(
            start.x + (fullEnd.x - start.x) * slashT,
            start.y + (fullEnd.y - start.y) * slashT
        )
        // Wide crimson outer glow
        drawLine(
            color = Color(0xFFF43F5E).copy(alpha = 0.72f * fade),
            start = start,
            end = currEnd,
            strokeWidth = cellSize * 0.20f * fade,
            cap = StrokeCap.Round
        )
        // White-hot laser blade core
        drawLine(
            color = Color.White.copy(alpha = 0.96f * fade),
            start = start,
            end = currEnd,
            strokeWidth = cellSize * 0.065f * fade,
            cap = StrokeCap.Round
        )
    }

    // Shockwave ring on impact
    drawShockwaveRing(center, cellSize, mp, start = 0.16f, duration = 0.38f, maxRadius = 3.2f, color = Color(0xFFF43F5E), widthFrac = 0.07f)

    // Seam sparks shooting out along the diagonal cut line
    if (mp >= 0.18f) {
        val elapsed = ((mp - 0.18f) / 0.65f).coerceIn(0f, 1f)
        val cutAngle = -0.35f // matches slash slope
        for (i in 0 until 20) {
            val side = if (i % 2 == 0) 1f else -1f
            val spread = ((i / 2) / 10f - 0.5f) * 0.48f
            val angle = cutAngle + spread + (if (side < 0f) PI.toFloat() else 0f)
            val speed = cellSize * (0.85f + (i % 4) * 0.45f)
            val dist = speed * (1f - (1f - elapsed).pow(2.2f))
            val sx = center.x + cos(angle) * dist
            val sy = center.y + sin(angle) * dist
            val alpha = (1f - elapsed).coerceIn(0f, 1f)
            drawLine(
                color = (if (i % 3 == 0) Color.White else Color(0xFFF43F5E)).copy(alpha = 0.92f * alpha),
                start = Offset(sx, sy),
                end = Offset(sx - cos(angle) * cellSize * 0.14f * alpha, sy - sin(angle) * cellSize * 0.14f * alpha),
                strokeWidth = 3f * alpha + 1f,
                cap = StrokeCap.Round
            )
        }
    }
}

// -------------------------------------------------------------------------
// 5. BURN (Roaring flames, magma cracks & king disintegrating into ash)
// -------------------------------------------------------------------------

private fun DrawScope.drawBurningKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    // King burns down from top to bottom between mp 0.16..0.76
    val meltT = ((mp - 0.16f) / 0.60f).coerceIn(0f, 1f)
    if (meltT >= 0.98f) return
    val visibleTop = topLeft.y + cellSize * meltT * 0.88f
    clipRect(
        left = topLeft.x,
        top = visibleTop,
        right = topLeft.x + cellSize,
        bottom = topLeft.y + cellSize
    ) {
        translate(left = topLeft.x, top = topLeft.y + cellSize * meltT * 0.08f) {
            drawChessPiece(piece, cellSize, customization)
        }
    }
    // Glowing molten burn line right across the disintegrating edge
    if (meltT > 0.02f) {
        val edgeY = visibleTop + 2f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color(0xFFFB923C), Color(0xFFFEF08A), Color(0xFFFB923C), Color.Transparent),
                startX = topLeft.x + cellSize * 0.10f,
                endX = topLeft.x + cellSize * 0.90f
            ),
            start = Offset(topLeft.x + cellSize * 0.12f, edgeY),
            end = Offset(topLeft.x + cellSize * 0.88f, edgeY),
            strokeWidth = cellSize * 0.08f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBurnOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    // Scorched floor glow & glowing magma ring
    val scorchAlpha = (mp / 0.25f).coerceIn(0f, 1f) * 0.72f
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFB923C).copy(alpha = 0.68f * scorchAlpha * (1f - mp * 0.35f)),
                Color(0xFF991B1B).copy(alpha = 0.55f * scorchAlpha),
                Color(0xFF1C0A06).copy(alpha = 0.65f * scorchAlpha)
            ),
            center = Offset(center.x, topLeft.y + cellSize * 0.76f),
            radius = cellSize * 0.72f
        ),
        topLeft = topLeft,
        size = Size(cellSize, cellSize),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Animated roaring flame tongues
    val flameIntensity = when {
        mp < 0.18f -> (mp / 0.18f)
        mp < 0.66f -> 1f
        else -> (1f - (mp - 0.66f) / 0.34f)
    }.coerceIn(0f, 1f)

    if (flameIntensity > 0.04f) {
        val baseY = topLeft.y + cellSize * 0.90f
        for (tongue in FLAME_TONGUES) {
            val flicker = 0.78f + 0.24f * sin(mp * tongue.speed + tongue.phase)
            val h = cellSize * tongue.maxHeightFrac * flameIntensity * flicker
            val w = cellSize * tongue.widthFrac
            val fx = center.x + tongue.offsetX * cellSize
            val sway = sin(mp * (tongue.speed * 0.7f) + tongue.phase) * cellSize * 0.08f

            // Outer deep crimson-orange flame
            val outer = Path().apply {
                moveTo(fx - w * 0.55f, baseY)
                quadraticTo(fx - w * 0.45f, baseY - h * 0.55f, fx + sway, baseY - h)
                quadraticTo(fx + w * 0.45f, baseY - h * 0.55f, fx + w * 0.55f, baseY)
                close()
            }
            drawPath(
                path = outer,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFEF08A), Color(0xFFFB923C), Color(0xFFDC2626)),
                    startY = baseY - h,
                    endY = baseY
                ),
                alpha = 0.86f * flameIntensity
            )

            // Bright yellow-white inner tongue
            val inner = Path().apply {
                moveTo(fx - w * 0.28f, baseY)
                quadraticTo(fx - w * 0.18f, baseY - h * 0.35f, fx + sway * 0.6f, baseY - h * 0.62f)
                quadraticTo(fx + w * 0.18f, baseY - h * 0.35f, fx + w * 0.28f, baseY)
                close()
            }
            drawPath(
                path = inner,
                color = Color(0xFFFEF9C3).copy(alpha = 0.80f * flameIntensity)
            )
        }
    }

    // 28 rising embers & dark drifting ash flakes
    for (mote in EFFECT_MOTES) {
        val t = ((mp - mote.delay * 0.6f) / (1f - mote.delay * 0.6f)).coerceIn(0f, 1f)
        if (t <= 0f) continue
        val sway = sin(t * 9f + mote.angleRad) * cellSize * 0.22f
        val mx = center.x + cos(mote.angleRad) * cellSize * 0.42f + sway
        val my = (topLeft.y + cellSize * 0.85f) - t * cellSize * (1.25f + mote.speedCells * 0.55f)
        val alpha = sin(t * PI).toFloat().coerceIn(0f, 1f)
        val color = when (mote.tone) {
            0 -> Color(0xFFFEF08A)
            1 -> Color(0xFFFB923C)
            else -> Color(0xFF52525B)
        }
        drawCircle(
            color = color.copy(alpha = 0.90f * alpha),
            radius = mote.radiusFrac * cellSize * (0.6f + 0.5f * (1f - t)),
            center = Offset(mx, my)
        )
    }

    // Heatwave pulse ring
    drawShockwaveRing(center, cellSize, mp, start = 0.12f, duration = 0.46f, maxRadius = 3.6f, color = Color(0xFFFB923C), widthFrac = 0.06f)
}

// -------------------------------------------------------------------------
// Shared helpers
// -------------------------------------------------------------------------

private fun DrawScope.drawKingCracks(topLeft: Offset, cellSize: Float, progress: Float) {
    val cx = topLeft.x + cellSize * 0.5f
    val cy = topLeft.y + cellSize * 0.5f
    val crackColor = Color(0xFFFBBF24).copy(alpha = 0.95f * progress)
    val glowColor = Color(0xFFEF4444).copy(alpha = 0.85f * progress)

    val cracks = listOf(
        listOf(Offset(cx, cy - cellSize * 0.30f), Offset(cx - cellSize * 0.06f, cy - cellSize * 0.08f), Offset(cx + cellSize * 0.08f, cy + cellSize * 0.12f), Offset(cx - cellSize * 0.04f, cy + cellSize * 0.34f)),
        listOf(Offset(cx - cellSize * 0.06f, cy - cellSize * 0.08f), Offset(cx - cellSize * 0.24f, cy + cellSize * 0.02f)),
        listOf(Offset(cx + cellSize * 0.05f, cy + cellSize * 0.06f), Offset(cx + cellSize * 0.25f, cy - cellSize * 0.05f))
    )
    for (pts in cracks) {
        val path = Path().apply {
            pts.forEachIndexed { idx, p ->
                if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
        }
        drawPath(path, color = glowColor, style = Stroke(width = 7f, cap = StrokeCap.Round))
        drawPath(path, color = crackColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
    }
}

fun DrawScope.drawShockwaveRing(
    center: Offset,
    cellSize: Float,
    masterProgress: Float,
    start: Float,
    duration: Float,
    maxRadius: Float,
    color: Color,
    widthFrac: Float
) {
    val local = ((masterProgress - start) / duration).coerceIn(0f, 1f)
    if (local <= 0f || local >= 1f) return
    val eased = 1f - (1f - local) * (1f - local)
    val fade = (1f - local).coerceIn(0f, 1f)
    drawCircle(
        color = color.copy(alpha = 0.85f * fade),
        radius = cellSize * (0.35f + maxRadius * eased),
        center = center,
        style = Stroke(width = cellSize * widthFrac * fade)
    )
}

// -------------------------------------------------------------------------
// 6. LIGHTNING STRIKE (Unlockable: Play 1 game)
// -------------------------------------------------------------------------

private fun DrawScope.drawLightningKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    if (mp >= 0.44f) {
        val fade = (1f - (mp - 0.44f) / 0.30f).coerceIn(0f, 1f)
        if (fade <= 0.02f) return
        val pivot = topLeft + Offset(cellSize * 0.5f, cellSize * 0.5f)
        scale(scale = 0.94f + 0.06f * fade, pivot = pivot) {
            translate(left = topLeft.x, top = topLeft.y) {
                drawChessPiece(piece, cellSize, customization)
            }
        }
        return
    }
    val jitter = if (mp in 0.14f..0.44f) sin(mp * 220f) * cellSize * 0.055f else 0f
    translate(left = topLeft.x + jitter, top = topLeft.y) {
        drawChessPiece(piece, cellSize, customization)
    }
}

private fun DrawScope.drawLightningOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    // Blinding sky flash
    if (mp in 0.12f..0.28f) {
        val ft = sin(((mp - 0.12f) / 0.16f) * PI).toFloat()
        drawRect(
            color = Color(0xFFDBEAFE).copy(alpha = 0.55f * ft),
            size = size
        )
    }

    // Main forked lightning bolt from sky straight into the king square
    if (mp in 0.10f..0.44f) {
        val fade = if (mp < 0.18f) 1f else (1f - (mp - 0.18f) / 0.26f).coerceIn(0f, 1f)
        val jitter = sin(mp * 180f) * cellSize * 0.07f
        val startY = (center.y - cellSize * 4.5f).coerceAtLeast(0f)
        val boltPts = listOf(
            Offset(center.x + cellSize * 0.22f, startY),
            Offset(center.x - cellSize * 0.28f + jitter, startY + (center.y - startY) * 0.26f),
            Offset(center.x + cellSize * 0.30f - jitter, startY + (center.y - startY) * 0.48f),
            Offset(center.x - cellSize * 0.18f + jitter, startY + (center.y - startY) * 0.72f),
            Offset(center.x + cellSize * 0.06f, center.y)
        )
        val path = Path().apply {
            boltPts.forEachIndexed { idx, p -> if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }
        drawPath(path, color = Color(0xFF3B82F6).copy(alpha = 0.72f * fade), style = Stroke(width = cellSize * 0.24f, cap = StrokeCap.Round))
        drawPath(path, color = Color(0xFF93C5FD).copy(alpha = 0.90f * fade), style = Stroke(width = cellSize * 0.11f, cap = StrokeCap.Round))
        drawPath(path, color = Color.White.copy(alpha = 0.98f * fade), style = Stroke(width = cellSize * 0.045f, cap = StrokeCap.Round))

        // Side fork
        val fork = Path().apply {
            moveTo(boltPts[2].x, boltPts[2].y)
            lineTo(boltPts[2].x + cellSize * 0.55f, boltPts[2].y + cellSize * 0.52f)
            lineTo(boltPts[2].x + cellSize * 0.32f, boltPts[2].y + cellSize * 1.05f)
        }
        drawPath(fork, color = Color(0xFF93C5FD).copy(alpha = 0.78f * fade), style = Stroke(width = cellSize * 0.05f, cap = StrokeCap.Round))
    }

    // Scorched electric ground mark + sparks
    if (mp >= 0.14f) {
        val elapsed = ((mp - 0.14f) / 0.86f).coerceIn(0f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.65f * (1f - elapsed * 0.65f)), Color.Transparent),
                center = center,
                radius = cellSize * 0.85f
            ),
            radius = cellSize * 0.85f,
            center = center
        )
        drawShockwaveRing(center, cellSize, mp, start = 0.14f, duration = 0.44f, maxRadius = 4.2f, color = Color(0xFF60A5FA), widthFrac = 0.08f)
        for (i in 0 until 16) {
            val a = (2.0 * PI * i / 16.0).toFloat()
            val d = cellSize * (0.2f + 1.4f * elapsed)
            val alpha = (1f - elapsed).coerceIn(0f, 1f)
            drawLine(
                color = (if (i % 2 == 0) Color.White else Color(0xFF60A5FA)).copy(alpha = alpha),
                start = Offset(center.x + cos(a) * d, center.y + sin(a) * d),
                end = Offset(center.x + cos(a) * (d + cellSize * 0.18f), center.y + sin(a) * (d + cellSize * 0.18f)),
                strokeWidth = 2.6f * alpha + 0.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

// -------------------------------------------------------------------------
// 7. ICE FREEZE (Unlockable: Solve 1 puzzle)
// -------------------------------------------------------------------------

private fun DrawScope.drawFrozenKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    // King chills, shivers briefly, then locks motionless inside the crystal
    val shiver = if (mp in 0.06f..0.28f) sin(mp * 190f) * cellSize * 0.032f else 0f
    translate(left = topLeft.x + shiver, top = topLeft.y) {
        drawChessPiece(piece, cellSize, customization)
    }
}

private fun DrawScope.drawIceFreezeOverlay(
    center: Offset,
    topLeft: Offset,
    cellSize: Float,
    mp: Float
) {
    val encaseT = (mp / 0.46f).coerceIn(0f, 1f)
    val eased = 1f - (1f - encaseT).pow(2.4f)

    // Spreading frost floor crystal star
    for (i in 0 until 6) {
        val a = (PI * i / 3.0).toFloat()
        val len = cellSize * 0.85f * eased
        drawLine(
            color = Color(0xFFA5F3FC).copy(alpha = 0.78f * eased),
            start = center,
            end = Offset(center.x + cos(a) * len, center.y + sin(a) * len),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }

    // Translucent faceted ice prism growing around the king
    val halfW = cellSize * 0.46f * eased
    val topY = center.y - cellSize * 0.58f * eased
    val botY = topLeft.y + cellSize * 0.94f
    if (eased > 0.08f) {
        val prism = Path().apply {
            moveTo(center.x, topY)
            lineTo(center.x + halfW, center.y - cellSize * 0.14f)
            lineTo(center.x + halfW * 0.88f, botY)
            lineTo(center.x - halfW * 0.88f, botY)
            lineTo(center.x - halfW, center.y - cellSize * 0.14f)
            close()
        }
        drawPath(
            path = prism,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE0F2FE).copy(alpha = 0.62f * eased),
                    Color(0xFF22D3EE).copy(alpha = 0.36f * eased),
                    Color(0xFF0891B2).copy(alpha = 0.52f * eased)
                ),
                start = Offset(center.x - halfW, topY),
                end = Offset(center.x + halfW, botY)
            )
        )
        drawPath(prism, color = Color(0xFFECFEFF).copy(alpha = 0.88f * eased), style = Stroke(width = 2.6f))
        // Crisp diagonal specular highlight facet
        drawLine(
            color = Color.White.copy(alpha = 0.65f * eased),
            start = Offset(center.x - halfW * 0.42f, center.y - cellSize * 0.34f),
            end = Offset(center.x + halfW * 0.15f, center.y + cellSize * 0.22f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }

    drawShockwaveRing(center, cellSize, mp, start = 0.12f, duration = 0.55f, maxRadius = 3.6f, color = Color(0xFF67E8F9), widthFrac = 0.055f)

    // Drifting snowflakes & icy sparkles
    for (mote in EFFECT_MOTES) {
        val t = ((mp - mote.delay * 0.5f) / (1f - mote.delay * 0.5f)).coerceIn(0f, 1f)
        if (t <= 0f) continue
        val dist = mote.speedCells * cellSize * 0.90f * (1f - (1f - t).pow(2f))
        val mx = center.x + cos(mote.angleRad) * dist
        val my = center.y + sin(mote.angleRad) * dist
        val fade = sin(t * PI).toFloat()
        drawCircle(
            color = (if (mote.tone == 0) Color.White else Color(0xFF67E8F9)).copy(alpha = 0.85f * fade),
            radius = mote.radiusFrac * cellSize * 0.95f,
            center = Offset(mx, my)
        )
    }
}

// -------------------------------------------------------------------------
// 8. BLACK HOLE (Unlockable: Win 1 game or finish an opening)
// -------------------------------------------------------------------------

private fun DrawScope.drawBlackHoleKing(
    piece: Piece,
    topLeft: Offset,
    cellSize: Float,
    mp: Float,
    customization: PieceCustomization
) {
    if (mp >= 0.78f) return
    val pullT = ((mp - 0.18f) / 0.60f).coerceIn(0f, 1f)
    val eased = pullT * pullT
    val spinDeg = eased * 540f
    val shrink = (1f - eased * 0.96f).coerceAtLeast(0.04f)
    val stretchY = 1f + sin(pullT * PI).toFloat() * 0.35f
    val pivot = topLeft + Offset(cellSize * 0.5f, cellSize * 0.5f)

    rotate(degrees = spinDeg, pivot = pivot) {
        scale(scaleX = shrink, scaleY = (shrink * stretchY).coerceAtLeast(0.04f), pivot = pivot) {
            translate(left = topLeft.x, top = topLeft.y) {
                drawChessPiece(piece, cellSize, customization)
            }
        }
    }
}

private fun DrawScope.drawBlackHoleOverlay(
    center: Offset,
    cellSize: Float,
    mp: Float
) {
    val openT = when {
        mp < 0.24f -> mp / 0.24f
        mp < 0.78f -> 1f
        else -> 1f - ((mp - 0.78f) / 0.22f)
    }.coerceIn(0f, 1f)

    if (openT <= 0.02f) return
    val holeRadius = cellSize * 0.52f * openT

    // Swirling violet-indigo accretion disk rings
    rotate(degrees = mp * 420f, pivot = center) {
        drawOval(
            color = Color(0xFFA78BFA).copy(alpha = 0.70f * openT),
            topLeft = Offset(center.x - holeRadius * 2.1f, center.y - holeRadius * 0.85f),
            size = Size(holeRadius * 4.2f, holeRadius * 1.7f),
            style = Stroke(width = cellSize * 0.09f * openT)
        )
        drawOval(
            color = Color(0xFFF472B6).copy(alpha = 0.55f * openT),
            topLeft = Offset(center.x - holeRadius * 1.65f, center.y - holeRadius * 0.62f),
            size = Size(holeRadius * 3.3f, holeRadius * 1.24f),
            style = Stroke(width = cellSize * 0.055f * openT)
        )
    }

    // Event horizon glow + pitch black singularity core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black,
                Color.Black,
                Color(0xFF7C3AED).copy(alpha = 0.85f * openT),
                Color.Transparent
            ),
            center = center,
            radius = holeRadius * 1.95f
        ),
        radius = holeRadius * 1.95f,
        center = center
    )
    drawCircle(
        color = Color.Black,
        radius = holeRadius * 0.90f,
        center = center
    )
    drawCircle(
        color = Color(0xFFDDD6FE).copy(alpha = 0.92f * openT),
        radius = holeRadius * 0.90f,
        center = center,
        style = Stroke(width = 2.5f)
    )

    // Matter particles spiraling inward toward the singularity
    for (mote in EFFECT_MOTES) {
        val raw = ((mp * 1.8f + mote.delay) % 1f)
        val dist = cellSize * 2.0f * (1f - raw) * openT
        val a = mote.angleRad + raw * 5.2f
        val mx = center.x + cos(a) * dist
        val my = center.y + sin(a) * dist
        val color = when (mote.tone) {
            0 -> Color(0xFFA78BFA)
            1 -> Color(0xFFF472B6)
            else -> Color.White
        }
        drawCircle(
            color = color.copy(alpha = 0.90f * openT * (1f - raw * 0.5f)),
            radius = mote.radiusFrac * cellSize * (0.65f + 0.5f * (1f - raw)),
            center = Offset(mx, my)
        )
    }

    // Final snap collapse flash
    if (mp in 0.74f..0.88f) {
        val ft = sin(((mp - 0.74f) / 0.14f) * PI).toFloat()
        drawCircle(
            color = Color(0xFFDDD6FE).copy(alpha = 0.90f * ft),
            radius = cellSize * 0.75f * ft,
            center = center
        )
    }
}

// -------------------------------------------------------------------------
// Capture FX renderer (shared by ChessBoardView and Capture FX preview)
// -------------------------------------------------------------------------

fun DrawScope.drawCaptureEffect(
    effect: CaptureEffect,
    center: Offset,
    cellSize: Float,
    progress: Float,
    accentFallback: Color
) {
    val ip = progress.coerceIn(0f, 1f)
    val fade = (1f - ip).coerceIn(0f, 1f)
    if (fade <= 0.01f) return
    when (effect) {
        CaptureEffect.SPARKS -> {
            drawCircle(
                color = accentFallback.copy(alpha = 0.80f * fade),
                radius = cellSize * (0.20f + 0.58f * ip),
                center = center,
                style = Stroke(width = cellSize * 0.08f * fade)
            )
            for (i in 0 until 8) {
                val a = (2.0 * PI * i / 8.0 + 0.35).toFloat()
                val d = cellSize * (0.18f + 0.52f * ip)
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f * fade),
                    radius = cellSize * 0.045f * fade,
                    center = Offset(center.x + cos(a) * d, center.y + sin(a) * d)
                )
            }
        }
        CaptureEffect.SHOCKWAVE -> {
            drawCircle(
                color = Color(0xFF34D399).copy(alpha = 0.90f * fade),
                radius = cellSize * (0.18f + 0.82f * ip),
                center = center,
                style = Stroke(width = cellSize * 0.09f * fade)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.70f * fade),
                radius = cellSize * (0.12f + 0.52f * ip),
                center = center,
                style = Stroke(width = 3f * fade)
            )
        }
        CaptureEffect.INK_SPLASH -> {
            for (i in 0 until 10) {
                val a = (2.0 * PI * i / 10.0).toFloat()
                val d = cellSize * (0.12f + (0.40f + (i % 3) * 0.16f) * ip)
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFFA78BFA) else Color(0xFF18181B)).copy(alpha = 0.85f * fade),
                    radius = cellSize * (0.09f - 0.04f * ip),
                    center = Offset(center.x + cos(a) * d, center.y + sin(a) * d)
                )
            }
        }
        CaptureEffect.FLAME_POP -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFEF08A).copy(alpha = fade), Color(0xFFFB923C).copy(alpha = 0.8f * fade), Color.Transparent),
                    center = center,
                    radius = cellSize * (0.35f + 0.45f * ip)
                ),
                radius = cellSize * (0.35f + 0.45f * ip),
                center = center
            )
            for (i in 0 until 8) {
                val a = (2.0 * PI * i / 8.0).toFloat()
                val d = cellSize * (0.15f + 0.55f * ip)
                drawCircle(
                    color = Color(0xFFFB923C).copy(alpha = 0.90f * fade),
                    radius = cellSize * 0.055f * fade,
                    center = Offset(center.x + cos(a) * d, center.y + sin(a) * d - cellSize * 0.18f * ip)
                )
            }
        }
        CaptureEffect.LIGHTNING_ARC -> {
            for (i in 0 until 6) {
                val a = (2.0 * PI * i / 6.0 + 0.25).toFloat()
                val mid = Offset(center.x + cos(a + 0.22f) * cellSize * 0.30f * ip, center.y + sin(a + 0.22f) * cellSize * 0.30f * ip)
                val end = Offset(center.x + cos(a) * cellSize * 0.68f * ip, center.y + sin(a) * cellSize * 0.68f * ip)
                val arc = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(mid.x, mid.y)
                    lineTo(end.x, end.y)
                }
                drawPath(arc, color = Color(0xFF38BDF8).copy(alpha = 0.95f * fade), style = Stroke(width = 3.5f * fade + 1f, cap = StrokeCap.Round))
            }
        }
    }
}
