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
import com.example.chess.Piece
import com.example.chess.PieceTint
import com.example.chess.PieceType

/**
 * WITTY ALIEN: Expressive sci-fi cartoon chess pieces with googly eyes, antennae,
 * levitating flying-saucer rooks, tentacle space-steeds, ray-helmet bishops, and a
 * 3-eyed grinning alien overlord king.
 */
fun DrawScope.drawWittyAlienPiece(piece: Piece, s: Float, tint: PieceTint) {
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

    // Subtle tractor beam puddle shadow
    drawOval(
        color = fill.copy(alpha = 0.22f),
        topLeft = Offset(s * 0.18f, s * 0.82f),
        size = Size(s * 0.64f, s * 0.10f)
    )

    fun drawGooglyEye(center: Offset, radius: Float, lookDx: Float = 0.18f, lookDy: Float = -0.10f) {
        drawCircle(eyeWhite, radius = radius, center = center)
        drawCircle(outline, radius = radius, center = center, style = Stroke(width = s * 0.018f))
        drawCircle(
            pupilColor,
            radius = radius * 0.48f,
            center = center + Offset(radius * lookDx, radius * lookDy)
        )
        drawCircle(Color.White, radius = radius * 0.18f, center = center + Offset(-radius * 0.22f, -radius * 0.25f))
    }

    when (piece.type) {
        PieceType.PAWN -> {
            // Plump wobbly space-goblin with twin springy antennae
            drawLine(outline, Offset(s * 0.42f, s * 0.28f), Offset(s * 0.34f, s * 0.13f), strokeWidth = s * 0.03f, cap = StrokeCap.Round)
            drawLine(outline, Offset(s * 0.58f, s * 0.28f), Offset(s * 0.66f, s * 0.13f), strokeWidth = s * 0.03f, cap = StrokeCap.Round)
            drawCircle(hi, s * 0.045f, Offset(s * 0.34f, s * 0.12f))
            drawCircle(hi, s * 0.045f, Offset(s * 0.66f, s * 0.12f))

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

            // Big silly uneven googly eyes + cheeky smirk
            drawGooglyEye(Offset(s * 0.42f, s * 0.39f), s * 0.068f, lookDx = 0.25f)
            drawGooglyEye(Offset(s * 0.58f, s * 0.38f), s * 0.055f, lookDx = -0.22f, lookDy = 0.15f)
            drawArc(
                color = grinColor,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(s * 0.40f, s * 0.48f),
                size = Size(s * 0.20f, s * 0.09f),
                style = Stroke(width = s * 0.026f, cap = StrokeCap.Round)
            )
        }

        PieceType.ROOK -> {
            // Hovering flying saucer with glass dome pilot and glowing abduction beam!
            val beam = Path().apply {
                moveTo(s * 0.38f, s * 0.60f)
                lineTo(s * 0.62f, s * 0.60f)
                lineTo(s * 0.76f, s * 0.86f)
                lineTo(s * 0.24f, s * 0.86f)
                close()
            }
            drawPath(beam, Brush.verticalGradient(listOf(hi.copy(alpha = 0.55f), Color.Transparent), startY = s * 0.60f, endY = s * 0.86f))

            // Glass cockpit dome with squinting alien inside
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

            // Main saucer hull + portholes
            drawOval(Brush.verticalGradient(listOf(hi, fill, shade)), Offset(s * 0.12f, s * 0.36f), Size(s * 0.76f, s * 0.26f))
            drawOval(outline, Offset(s * 0.12f, s * 0.36f), Size(s * 0.76f, s * 0.26f), style = outlineStroke)
            listOf(0.27f, 0.42f, 0.58f, 0.73f).forEach { px ->
                drawCircle(Color(0xFFFDE047), radius = s * 0.032f, center = Offset(s * px, s * 0.49f))
            }
        }

        PieceType.KNIGHT -> {
            // Quirky tentacle-maned Martian steed with bug-eye stalks!
            drawLine(outline, Offset(s * 0.36f, s * 0.24f), Offset(s * 0.31f, s * 0.12f), strokeWidth = s * 0.03f)
            drawLine(outline, Offset(s * 0.48f, s * 0.21f), Offset(s * 0.52f, s * 0.10f), strokeWidth = s * 0.03f)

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

            // Tentacle wavy fins down the neck
            for (i in 0..2) {
                val ty = s * (0.34f + i * 0.12f)
                drawArc(
                    color = hi,
                    startAngle = -60f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(s * 0.66f, ty),
                    size = Size(s * 0.13f, s * 0.09f),
                    style = Stroke(width = s * 0.03f, cap = StrokeCap.Round)
                )
            }
            drawGooglyEye(Offset(s * 0.31f, s * 0.12f), s * 0.058f, lookDx = -0.25f)
            drawGooglyEye(Offset(s * 0.52f, s * 0.10f), s * 0.054f, lookDx = 0.2f)
            // Silly protruding tooth
            drawCircle(Color.White, s * 0.025f, Offset(s * 0.24f, s * 0.52f))
        }

        PieceType.BISHOP -> {
            // Laser-helmet cosmic oracle with lightning-ray antenna & knowing wink
            drawLine(Color(0xFFFDE047), Offset(s * 0.50f, s * 0.18f), Offset(s * 0.50f, s * 0.07f), strokeWidth = s * 0.035f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFDE047), s * 0.048f, Offset(s * 0.50f, s * 0.08f))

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

            // Cyclops visor band + goofy giant single eye
            drawRoundRect(Color(0xFF0F172A), Offset(s * 0.33f, s * 0.27f), Size(s * 0.34f, s * 0.13f), CornerRadius(s * 0.06f, s * 0.06f))
            drawGooglyEye(Offset(s * 0.50f, s * 0.335f), s * 0.062f, lookDx = 0.22f, lookDy = 0f)
            // Zapper glyph on chest
            drawCircle(Color(0xFF22D3EE), s * 0.045f, Offset(s * 0.50f, s * 0.60f))
        }

        PieceType.QUEEN -> {
            // Telekinetic Nebula Empress with floating crown ring & 2 smug eyes
            drawOval(Color(0xFFFDE047), Offset(s * 0.28f, s * 0.10f), Size(s * 0.44f, s * 0.09f), style = Stroke(width = s * 0.032f))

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

            drawGooglyEye(Offset(s * 0.41f, s * 0.47f), s * 0.062f, lookDx = -0.15f)
            drawGooglyEye(Offset(s * 0.59f, s * 0.47f), s * 0.062f, lookDx = -0.15f)
            // Side orbiting mini-moons
            drawCircle(Color(0xFFFDE047), s * 0.038f, Offset(s * 0.16f, s * 0.27f))
            drawCircle(Color(0xFFFDE047), s * 0.038f, Offset(s * 0.84f, s * 0.27f))
            drawArc(grinColor, 10f, 160f, false, Offset(s * 0.41f, s * 0.57f), Size(s * 0.18f, s * 0.09f), style = Stroke(width = s * 0.026f, cap = StrokeCap.Round))
        }

        PieceType.KING -> {
            // Three-eyed Overlord Alien King with crooked tiny floating crown + wide goofy grin!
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

            // Three googly eyes!
            drawGooglyEye(Offset(s * 0.50f, s * 0.33f), s * 0.056f, lookDy = -0.22f)
            drawGooglyEye(Offset(s * 0.36f, s * 0.43f), s * 0.058f, lookDx = 0.20f)
            drawGooglyEye(Offset(s * 0.64f, s * 0.43f), s * 0.058f, lookDx = -0.20f)

            // Big cheeky alien mouth with two fang teeth
            drawRoundRect(Color(0xFF09090B), Offset(s * 0.34f, s * 0.55f), Size(s * 0.32f, s * 0.12f), CornerRadius(s * 0.05f, s * 0.05f))
            drawRect(Color.White, Offset(s * 0.39f, s * 0.55f), Size(s * 0.055f, s * 0.055f))
            drawRect(Color.White, Offset(s * 0.55f, s * 0.55f), Size(s * 0.055f, s * 0.055f))
        }
    }
}
