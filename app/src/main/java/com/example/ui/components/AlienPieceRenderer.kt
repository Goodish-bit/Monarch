package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.chess.Piece
import com.example.chess.PieceTint
import com.example.chess.PieceType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * WITTY ALIEN: Expressive sci-fi cartoon chess pieces that float, breathe, blink,
 * dart their googly eyes, wiggle antennae/tentacles, and bank saucers as if alive!
 *
 * All motion uses integer harmonics of `animPhase` (`0f..2πf`) for seamless looping.
 */
fun DrawScope.drawWittyAlienPiece(
    piece: Piece,
    s: Float,
    tint: PieceTint,
    animPhase: Float = 0f
) {
    val fill = tint.fill
    val shade = tint.shade
    val hi = tint.highlight
    val lum = 0.299f * fill.red + 0.587f * fill.green + 0.114f * fill.blue
    val isDark = lum < 0.42f
    val outline = if (isDark) Color.White.copy(alpha = 0.36f) else tint.stroke
    val outlineStroke = Stroke(width = s * 0.032f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val eyeWhite = Color(0xFFFAFAFA)
    val pupilColor = Color(0xFF09090B)
    val grinColor = if (isDark) Color(0xFF34D399) else Color(0xFF065F46)

    // Deterministic per-piece phase offset so pieces don't move identically
    val pPhase = animPhase + piece.type.ordinal * 1.15f + piece.color.ordinal * 0.90f
    val bob = sin(pPhase)
    val bob2 = sin(pPhase * 2f)
    val sway = cos(pPhase)
    val isAnimated = animPhase != 0f

    // Breathing squash & stretch + levitation hop
    val hoverY = when (piece.type) {
        PieceType.ROOK -> if (isAnimated) bob * s * 0.045f else 0f
        PieceType.KNIGHT -> if (isAnimated) -abs(bob) * s * 0.040f else 0f
        else -> if (isAnimated) bob * s * 0.026f else 0f
    }
    val wobbleX = if (isAnimated) sway * s * 0.014f else 0f
    val tiltDeg = when (piece.type) {
        PieceType.ROOK -> if (isAnimated) sway * 6.0f else 0f
        PieceType.KNIGHT -> if (isAnimated) bob * 4.5f else 0f
        else -> if (isAnimated) bob * 3.5f else 0f
    }
    val scaleY = if (isAnimated) 1f + bob2 * 0.032f else 1f
    val scaleX = if (isAnimated) 1f - bob2 * 0.022f else 1f

    // Blink happens briefly once per cycle per piece
    val isBlinking = isAnimated && sin(pPhase + 0.55f) > 0.93f
    val dartX = if (isAnimated) cos(pPhase * 2f) * 0.26f else 0.18f
    val dartY = if (isAnimated) sin(pPhase * 3f) * 0.18f else -0.10f

    // Grounded tractor-beam shadow reacts to hover height
    val shadowScale = (1f + hoverY / (s * 0.35f)).coerceIn(0.82f, 1.10f)
    scale(scaleX = shadowScale, scaleY = 1f, pivot = Offset(s * 0.50f, s * 0.87f)) {
        drawOval(
            color = fill.copy(alpha = 0.24f),
            topLeft = Offset(s * 0.18f, s * 0.82f),
            size = Size(s * 0.64f, s * 0.10f)
        )
    }

    fun drawGooglyEye(
        center: Offset,
        radius: Float,
        lookDx: Float = dartX,
        lookDy: Float = dartY,
        blink: Boolean = isBlinking
    ) {
        if (blink) {
            drawArc(
                color = outline,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius * 0.45f),
                size = Size(radius * 2f, radius * 0.9f),
                style = Stroke(width = s * 0.024f, cap = StrokeCap.Round)
            )
            return
        }
        drawCircle(eyeWhite, radius = radius, center = center)
        drawCircle(outline, radius = radius, center = center, style = Stroke(width = s * 0.018f))
        drawCircle(
            pupilColor,
            radius = radius * 0.48f,
            center = center + Offset(radius * lookDx, radius * lookDy)
        )
        drawCircle(Color.White, radius = radius * 0.18f, center = center + Offset(-radius * 0.22f, -radius * 0.25f))
    }

    val pivot = Offset(s * 0.50f, s * 0.82f)
    translate(left = wobbleX, top = hoverY) {
        rotate(degrees = tiltDeg, pivot = pivot) {
            scale(scaleX = scaleX, scaleY = scaleY, pivot = pivot) {
                when (piece.type) {
                    PieceType.PAWN -> {
                        val ant1Dx = if (isAnimated) sin(pPhase * 2f) * s * 0.042f else 0f
                        val ant2Dx = if (isAnimated) cos(pPhase * 2f) * s * 0.042f else 0f
                        val tip1 = Offset(s * 0.34f + ant1Dx, s * 0.12f)
                        val tip2 = Offset(s * 0.66f + ant2Dx, s * 0.12f)
                        drawLine(outline, Offset(s * 0.42f, s * 0.28f), tip1, strokeWidth = s * 0.03f, cap = StrokeCap.Round)
                        drawLine(outline, Offset(s * 0.58f, s * 0.28f), tip2, strokeWidth = s * 0.03f, cap = StrokeCap.Round)
                        drawCircle(hi, s * 0.045f, tip1)
                        drawCircle(hi, s * 0.045f, tip2)

                        val body = Path().apply {
                            moveTo(s * 0.27f, s * 0.82f)
                            quadraticTo(s * 0.24f, s * 0.52f, s * 0.34f, s * 0.42f)
                            quadraticTo(s * 0.30f, s * 0.23f, s * 0.50f, s * 0.23f)
                            quadraticTo(s * 0.70f, s * 0.23f, s * 0.66f, s * 0.42f)
                            quadraticTo(s * 0.76f, s * 0.52f, s * 0.73f, s * 0.82f)
                            close()
                        }
                        drawPath(body, Brush.verticalGradient(listOf(hi, fill, shade)))
                        drawPath(body, outline, style = outlineStroke)

                        drawGooglyEye(Offset(s * 0.42f, s * 0.39f), s * 0.068f, lookDx = dartX, lookDy = dartY)
                        drawGooglyEye(Offset(s * 0.58f, s * 0.38f), s * 0.055f, lookDx = -dartX * 0.9f, lookDy = -dartY * 0.8f)
                        val grinHeight = if (isAnimated) s * (0.08f + 0.025f * abs(bob2)) else s * 0.09f
                        drawArc(
                            color = grinColor,
                            startAngle = 15f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(s * 0.40f, s * 0.48f),
                            size = Size(s * 0.20f, grinHeight),
                            style = Stroke(width = s * 0.026f, cap = StrokeCap.Round)
                        )
                    }

                    PieceType.ROOK -> {
                        val beamAlpha = if (isAnimated) 0.38f + 0.24f * (0.5f + 0.5f * bob2) else 0.55f
                        val beam = Path().apply {
                            moveTo(s * 0.38f, s * 0.60f)
                            lineTo(s * 0.62f, s * 0.60f)
                            lineTo(s * 0.78f, s * 0.86f)
                            lineTo(s * 0.22f, s * 0.86f)
                            close()
                        }
                        drawPath(beam, Brush.verticalGradient(listOf(hi.copy(alpha = beamAlpha), Color.Transparent), startY = s * 0.60f, endY = s * 0.86f))

                        drawArc(
                            brush = Brush.radialGradient(listOf(Color(0xFFCCFBF1), Color(0xFF2DD4BF).copy(alpha = 0.65f)), center = Offset(s * 0.46f, s * 0.28f), radius = s * 0.24f),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true,
                            topLeft = Offset(s * 0.28f, s * 0.16f),
                            size = Size(s * 0.44f, s * 0.42f)
                        )
                        drawArc(outline, 180f, 180f, true, Offset(s * 0.28f, s * 0.16f), Size(s * 0.44f, s * 0.42f), style = outlineStroke)
                        drawGooglyEye(Offset(s * 0.44f, s * 0.31f), s * 0.044f)
                        drawGooglyEye(Offset(s * 0.56f, s * 0.31f), s * 0.044f)

                        drawOval(Brush.verticalGradient(listOf(hi, fill, shade)), Offset(s * 0.12f, s * 0.36f), Size(s * 0.76f, s * 0.26f))
                        drawOval(outline, Offset(s * 0.12f, s * 0.36f), Size(s * 0.76f, s * 0.26f), style = outlineStroke)
                        listOf(0.27f, 0.42f, 0.58f, 0.73f).forEachIndexed { idx, px ->
                            val pulse = if (isAnimated) 0.5f + 0.5f * sin(pPhase * 2f - idx * 1.4f) else 1f
                            val lightColor = if (pulse > 0.65f) Color(0xFFFDE047) else Color(0xFF38BDF8).copy(alpha = 0.7f)
                            drawCircle(lightColor, radius = s * (0.026f + 0.010f * pulse), center = Offset(s * px, s * 0.49f))
                        }
                    }

                    PieceType.KNIGHT -> {
                        val stalk1 = Offset(s * 0.31f + (if (isAnimated) bob * s * 0.028f else 0f), s * 0.12f)
                        val stalk2 = Offset(s * 0.52f + (if (isAnimated) sway * s * 0.028f else 0f), s * 0.10f)
                        drawLine(outline, Offset(s * 0.36f, s * 0.24f), stalk1, strokeWidth = s * 0.03f, cap = StrokeCap.Round)
                        drawLine(outline, Offset(s * 0.48f, s * 0.21f), stalk2, strokeWidth = s * 0.03f, cap = StrokeCap.Round)

                        val beast = Path().apply {
                            moveTo(s * 0.24f, s * 0.84f)
                            lineTo(s * 0.76f, s * 0.84f)
                            quadraticTo(s * 0.78f, s * 0.52f, s * 0.68f, s * 0.30f)
                            quadraticTo(s * 0.58f, s * 0.16f, s * 0.38f, s * 0.22f)
                            quadraticTo(s * 0.16f, s * 0.33f, s * 0.17f, s * 0.48f)
                            quadraticTo(s * 0.22f, s * 0.58f, s * 0.38f, s * 0.50f)
                            quadraticTo(s * 0.45f, s * 0.62f, s * 0.26f, s * 0.74f)
                            close()
                        }
                        drawPath(beast, Brush.verticalGradient(listOf(hi, fill, shade)))
                        drawPath(beast, outline, style = outlineStroke)

                        for (i in 0..2) {
                            val ty = s * (0.34f + i * 0.12f)
                            val wave = if (isAnimated) sin(pPhase * 2f + i * 1.3f) * s * 0.022f else 0f
                            drawArc(
                                color = hi,
                                startAngle = -60f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(s * 0.66f + wave, ty),
                                size = Size(s * 0.13f, s * 0.09f),
                                style = Stroke(width = s * 0.03f, cap = StrokeCap.Round)
                            )
                        }
                        drawGooglyEye(stalk1, s * 0.058f, lookDx = -dartX, lookDy = dartY)
                        drawGooglyEye(stalk2, s * 0.054f, lookDx = dartX, lookDy = -dartY)
                        drawCircle(Color.White, s * 0.025f, Offset(s * 0.24f, s * 0.52f))
                    }

                    PieceType.BISHOP -> {
                        val zapPulse = if (isAnimated) 0.5f + 0.5f * bob2 else 0.7f
                        drawLine(Color(0xFFFDE047), Offset(s * 0.50f, s * 0.18f), Offset(s * 0.50f + sway * s * 0.02f, s * 0.07f), strokeWidth = s * 0.035f, cap = StrokeCap.Round)
                        val orbPos = Offset(s * 0.50f + sway * s * 0.02f, s * 0.08f)
                        drawCircle(Color(0xFFFDE047).copy(alpha = 0.32f * zapPulse), s * 0.085f, orbPos)
                        drawCircle(Color(0xFFFDE047), s * 0.048f, orbPos)

                        val body = Path().apply {
                            moveTo(s * 0.26f, s * 0.84f)
                            lineTo(s * 0.74f, s * 0.84f)
                            quadraticTo(s * 0.68f, s * 0.56f, s * 0.63f, s * 0.44f)
                            quadraticTo(s * 0.66f, s * 0.18f, s * 0.50f, s * 0.16f)
                            quadraticTo(s * 0.34f, s * 0.18f, s * 0.37f, s * 0.44f)
                            quadraticTo(s * 0.32f, s * 0.56f, s * 0.26f, s * 0.84f)
                            close()
                        }
                        drawPath(body, Brush.verticalGradient(listOf(hi, fill, shade)))
                        drawPath(body, outline, style = outlineStroke)

                        drawRoundRect(Color(0xFF0F172A), Offset(s * 0.33f, s * 0.27f), Size(s * 0.34f, s * 0.13f), CornerRadius(s * 0.06f, s * 0.06f))
                        val scanDx = if (isAnimated) sin(pPhase) * 0.34f else 0.22f
                        drawGooglyEye(Offset(s * 0.50f, s * 0.335f), s * 0.062f, lookDx = scanDx, lookDy = 0f)
                        drawCircle(Color(0xFF22D3EE).copy(alpha = 0.35f + 0.45f * zapPulse), s * 0.065f, Offset(s * 0.50f, s * 0.60f))
                        drawCircle(Color(0xFF22D3EE), s * 0.042f, Offset(s * 0.50f, s * 0.60f))
                    }

                    PieceType.QUEEN -> {
                        val haloDy = if (isAnimated) bob2 * s * 0.022f else 0f
                        rotate(degrees = if (isAnimated) bob * 6f else 0f, pivot = Offset(s * 0.50f, s * 0.14f + haloDy)) {
                            drawOval(Color(0xFFFDE047), Offset(s * 0.28f, s * 0.10f + haloDy), Size(s * 0.44f, s * 0.09f), style = Stroke(width = s * 0.032f))
                        }

                        val body = Path().apply {
                            moveTo(s * 0.22f, s * 0.84f)
                            lineTo(s * 0.78f, s * 0.84f)
                            lineTo(s * 0.70f, s * 0.54f)
                            lineTo(s * 0.82f, s * 0.29f)
                            lineTo(s * 0.63f, s * 0.38f)
                            lineTo(s * 0.50f, s * 0.20f)
                            lineTo(s * 0.37f, s * 0.38f)
                            lineTo(s * 0.18f, s * 0.29f)
                            lineTo(s * 0.30f, s * 0.54f)
                            close()
                        }
                        drawPath(body, Brush.verticalGradient(listOf(hi, fill, shade)))
                        drawPath(body, outline, style = outlineStroke)

                        drawGooglyEye(Offset(s * 0.41f, s * 0.47f), s * 0.062f, lookDx = dartX, lookDy = dartY)
                        drawGooglyEye(Offset(s * 0.59f, s * 0.47f), s * 0.062f, lookDx = dartX, lookDy = dartY)
                        val moon1Dy = if (isAnimated) bob2 * s * 0.038f else 0f
                        val moon2Dy = if (isAnimated) -bob2 * s * 0.038f else 0f
                        drawCircle(Color(0xFFFDE047), s * 0.038f, Offset(s * 0.16f, s * 0.27f + moon1Dy))
                        drawCircle(Color(0xFFFDE047), s * 0.038f, Offset(s * 0.84f, s * 0.27f + moon2Dy))
                        drawArc(grinColor, 10f, 160f, false, Offset(s * 0.41f, s * 0.57f), Size(s * 0.18f, s * 0.09f), style = Stroke(width = s * 0.026f, cap = StrokeCap.Round))
                    }

                    PieceType.KING -> {
                        val crownDy = if (isAnimated) bob2 * s * 0.025f else 0f
                        val crownRot = if (isAnimated) sway * 7f else 0f
                        rotate(degrees = crownRot, pivot = Offset(s * 0.50f, s * 0.15f + crownDy)) {
                            translate(top = crownDy) {
                                val crown = Path().apply {
                                    moveTo(s * 0.34f, s * 0.21f)
                                    lineTo(s * 0.30f, s * 0.09f)
                                    lineTo(s * 0.42f, s * 0.15f)
                                    lineTo(s * 0.50f, s * 0.06f)
                                    lineTo(s * 0.58f, s * 0.15f)
                                    lineTo(s * 0.70f, s * 0.09f)
                                    lineTo(s * 0.66f, s * 0.21f)
                                    close()
                                }
                                drawPath(crown, Color(0xFFFBBF24))
                                drawPath(crown, outline, style = Stroke(width = s * 0.024f, join = StrokeJoin.Round))
                            }
                        }

                        val body = Path().apply {
                            moveTo(s * 0.22f, s * 0.84f)
                            lineTo(s * 0.78f, s * 0.84f)
                            quadraticTo(s * 0.82f, s * 0.52f, s * 0.73f, s * 0.32f)
                            quadraticTo(s * 0.64f, s * 0.22f, s * 0.50f, s * 0.22f)
                            quadraticTo(s * 0.36f, s * 0.22f, s * 0.27f, s * 0.32f)
                            quadraticTo(s * 0.18f, s * 0.52f, s * 0.22f, s * 0.84f)
                            close()
                        }
                        drawPath(body, Brush.verticalGradient(listOf(hi, fill, shade)))
                        drawPath(body, outline, style = outlineStroke)

                        drawGooglyEye(Offset(s * 0.50f, s * 0.33f), s * 0.056f, lookDx = -dartX, lookDy = dartY)
                        drawGooglyEye(Offset(s * 0.36f, s * 0.43f), s * 0.058f, lookDx = dartX, lookDy = -dartY)
                        drawGooglyEye(Offset(s * 0.64f, s * 0.43f), s * 0.058f, lookDx = dartX, lookDy = dartY)

                        val chompH = if (isAnimated) s * (0.105f + 0.030f * abs(bob2)) else s * 0.12f
                        drawRoundRect(Color(0xFF09090B), Offset(s * 0.34f, s * 0.55f), Size(s * 0.32f, chompH), CornerRadius(s * 0.05f, s * 0.05f))
                        drawRect(Color.White, Offset(s * 0.39f, s * 0.55f), Size(s * 0.055f, s * 0.052f))
                        drawRect(Color.White, Offset(s * 0.55f, s * 0.55f), Size(s * 0.055f, s * 0.052f))
                    }
                }
            }
        }
    }
}
