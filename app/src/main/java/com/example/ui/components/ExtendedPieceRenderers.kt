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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.chess.Piece
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.PieceType

fun DrawScope.drawExtendedChessPiece(
    piece: Piece,
    s: Float,
    style: PieceStyle,
    tint: PieceTint
) {
    val fill = tint.fill
    val shade = tint.shade
    val hi = tint.highlight
    val lum = 0.299f * fill.red + 0.587f * fill.green + 0.114f * fill.blue
    val isDark = lum < 0.42f
    val strokeColor = if (isDark) Color.White.copy(alpha = 0.36f) else tint.stroke
    val accentColor = if (isDark) tint.detail else tint.stroke

    when (style) {
        PieceStyle.PIXEL_RETRO -> {
            drawPixelRetroPiece(piece, s, tint, isDark)
            return
        }
        PieceStyle.BAUHAUS_GEO -> {
            drawBauhausGeoPiece(piece, s, tint, isDark)
            return
        }
        else -> Unit
    }

    // Grounded contact shadow for depth across all sculpted styles
    drawOval(
        color = Color.Black.copy(alpha = if (style == PieceStyle.NEON_CYBER) 0.35f else 0.25f),
        topLeft = Offset(s * 0.17f, s * 0.81f),
        size = Size(s * 0.66f, s * 0.095f)
    )

    val p = sculptedSilhouette(piece.type, s, angular = style == PieceStyle.ORIGAMI_FOLD || style == PieceStyle.CRYSTAL_PRISM)
    val baseOutline = Stroke(width = s * 0.030f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val miterOutline = Stroke(width = s * 0.028f, cap = StrokeCap.Square, join = StrokeJoin.Miter)

    fun drawFinials(orbColor: Color, orbStroke: Color, crossColor: Color, crossW: Float = s * 0.055f) {
        when (piece.type) {
            PieceType.BISHOP -> {
                drawCircle(orbColor, s * 0.048f, Offset(s * 0.50f, s * 0.135f))
                drawCircle(orbStroke, s * 0.048f, Offset(s * 0.50f, s * 0.135f), style = Stroke(width = s * 0.022f))
                drawLine(accentColor, Offset(s * 0.50f, s * 0.26f), Offset(s * 0.59f, s * 0.36f), strokeWidth = s * 0.032f, cap = StrokeCap.Round)
            }
            PieceType.QUEEN -> {
                listOf(
                    Offset(s * 0.17f, s * 0.25f),
                    Offset(s * 0.38f, s * 0.18f),
                    Offset(s * 0.50f, s * 0.15f),
                    Offset(s * 0.62f, s * 0.18f),
                    Offset(s * 0.83f, s * 0.25f)
                ).forEach { o ->
                    drawCircle(orbColor, s * 0.038f, o)
                    drawCircle(orbStroke, s * 0.038f, o, style = Stroke(width = s * 0.020f))
                }
            }
            PieceType.KING -> {
                drawLine(crossColor, Offset(s * 0.50f, s * 0.08f), Offset(s * 0.50f, s * 0.27f), strokeWidth = crossW, cap = StrokeCap.Round)
                drawLine(crossColor, Offset(s * 0.40f, s * 0.16f), Offset(s * 0.60f, s * 0.16f), strokeWidth = crossW, cap = StrokeCap.Round)
            }
            PieceType.KNIGHT -> {
                drawCircle(accentColor, s * 0.028f, Offset(s * 0.39f, s * 0.31f))
            }
            else -> Unit
        }
    }

    when (style) {
        PieceStyle.NEON_CYBER -> {
            val neonGlow = if (isDark) Color(0xFF22D3EE) else hi
            drawPath(p, Brush.verticalGradient(listOf(fill.copy(alpha = 0.28f), shade.copy(alpha = 0.46f))))
            drawPath(p, neonGlow.copy(alpha = 0.32f), style = Stroke(width = s * 0.082f, join = StrokeJoin.Round, cap = StrokeCap.Round))
            drawPath(p, neonGlow, style = Stroke(width = s * 0.028f, join = StrokeJoin.Round, cap = StrokeCap.Round))
            clipPath(p) {
                drawLine(neonGlow.copy(alpha = 0.55f), Offset(s * 0.50f, s * 0.42f), Offset(s * 0.50f, s * 0.78f), strokeWidth = s * 0.020f)
                drawLine(neonGlow.copy(alpha = 0.50f), Offset(s * 0.26f, s * 0.74f), Offset(s * 0.74f, s * 0.74f), strokeWidth = s * 0.022f)
            }
            drawCircle(neonGlow.copy(alpha = 0.30f), radius = s * 0.068f, center = Offset(s * 0.50f, s * 0.58f))
            drawCircle(neonGlow, radius = s * 0.036f, center = Offset(s * 0.50f, s * 0.58f))
            drawFinials(neonGlow, neonGlow, neonGlow)
        }

        PieceStyle.CRYSTAL_PRISM -> {
            drawPath(p, Brush.linearGradient(listOf(hi, fill, shade), Offset(s * 0.20f, s * 0.14f), Offset(s * 0.80f, s * 0.86f)))
            clipPath(p) {
                val leftFacet = Path().apply {
                    moveTo(s * 0.50f, s * 0.14f)
                    lineTo(s * 0.18f, s * 0.85f)
                    lineTo(s * 0.50f, s * 0.85f)
                    close()
                }
                val rightFacet = Path().apply {
                    moveTo(s * 0.50f, s * 0.14f)
                    lineTo(s * 0.82f, s * 0.85f)
                    lineTo(s * 0.50f, s * 0.85f)
                    close()
                }
                val topPrism = Path().apply {
                    moveTo(s * 0.50f, s * 0.14f)
                    lineTo(s * 0.36f, s * 0.48f)
                    lineTo(s * 0.50f, s * 0.62f)
                    lineTo(s * 0.64f, s * 0.48f)
                    close()
                }
                drawPath(leftFacet, hi.copy(alpha = 0.26f))
                drawPath(rightFacet, shade.copy(alpha = 0.34f))
                drawPath(topPrism, Color.White.copy(alpha = 0.22f))
                drawLine(Color.White.copy(alpha = 0.55f), Offset(s * 0.50f, s * 0.14f), Offset(s * 0.50f, s * 0.84f), strokeWidth = s * 0.018f)
            }
            drawPath(p, Color.White.copy(alpha = 0.72f), style = miterOutline)
            drawFinials(Color.White.copy(alpha = 0.90f), strokeColor, Color.White.copy(alpha = 0.92f))
        }

        PieceStyle.ORIGAMI_FOLD -> {
            drawPath(p, Brush.verticalGradient(listOf(hi, fill)))
            clipPath(p) {
                val rightWing = Path().apply {
                    moveTo(s * 0.50f, s * 0.14f)
                    lineTo(s * 0.85f, s * 0.45f)
                    lineTo(s * 0.85f, s * 0.85f)
                    lineTo(s * 0.50f, s * 0.85f)
                    close()
                }
                val diagFold = Path().apply {
                    moveTo(s * 0.22f, s * 0.74f)
                    lineTo(s * 0.50f, s * 0.48f)
                    lineTo(s * 0.78f, s * 0.74f)
                    lineTo(s * 0.50f, s * 0.85f)
                    close()
                }
                drawPath(rightWing, shade.copy(alpha = 0.44f))
                drawPath(diagFold, hi.copy(alpha = 0.28f))
                drawLine(hi.copy(alpha = 0.85f), Offset(s * 0.50f, s * 0.15f), Offset(s * 0.50f, s * 0.84f), strokeWidth = s * 0.020f)
            }
            drawPath(p, strokeColor, style = miterOutline)
            drawFinials(hi, strokeColor, strokeColor)
        }

        PieceStyle.GOTHIC_SPIRE -> {
            drawPath(p, Brush.horizontalGradient(listOf(hi, fill, shade), startX = s * 0.22f, endX = s * 0.78f))
            clipPath(p) {
                val arch = Path().apply {
                    moveTo(s * 0.40f, s * 0.80f)
                    lineTo(s * 0.40f, s * 0.56f)
                    quadraticTo(s * 0.50f, s * 0.40f, s * 0.60f, s * 0.56f)
                    lineTo(s * 0.60f, s * 0.80f)
                }
                drawPath(arch, accentColor.copy(alpha = 0.75f), style = Stroke(width = s * 0.026f, cap = StrokeCap.Round))
                drawCircle(accentColor.copy(alpha = 0.65f), s * 0.042f, Offset(s * 0.50f, s * 0.63f), style = Stroke(width = s * 0.018f))
                drawLine(accentColor.copy(alpha = 0.6f), Offset(s * 0.24f, s * 0.73f), Offset(s * 0.76f, s * 0.73f), strokeWidth = s * 0.026f)
            }
            drawPath(p, strokeColor, style = baseOutline)
            drawFinials(fill, strokeColor, strokeColor, s * 0.058f)
        }

        PieceStyle.SAMURAI_SHOGUN -> {
            val lacquerGold = Color(0xFFFBBF24)
            drawPath(p, Brush.horizontalGradient(listOf(hi, fill, shade), startX = s * 0.22f, endX = s * 0.78f))
            clipPath(p) {
                drawLine(lacquerGold.copy(alpha = 0.82f), Offset(s * 0.24f, s * 0.67f), Offset(s * 0.76f, s * 0.67f), strokeWidth = s * 0.032f)
                drawLine(accentColor.copy(alpha = 0.72f), Offset(s * 0.22f, s * 0.75f), Offset(s * 0.78f, s * 0.75f), strokeWidth = s * 0.030f)
                drawLine(lacquerGold.copy(alpha = 0.75f), Offset(s * 0.34f, s * 0.45f), Offset(s * 0.66f, s * 0.45f), strokeWidth = s * 0.024f)
            }
            drawPath(p, strokeColor, style = baseOutline)
            if (piece.type == PieceType.KING || piece.type == PieceType.QUEEN || piece.type == PieceType.BISHOP) {
                val horn = Path().apply {
                    moveTo(s * 0.28f, s * 0.14f)
                    quadraticTo(s * 0.50f, s * 0.28f, s * 0.72f, s * 0.14f)
                    quadraticTo(s * 0.50f, s * 0.22f, s * 0.28f, s * 0.14f)
                    close()
                }
                drawPath(horn, lacquerGold)
                drawPath(horn, strokeColor, style = Stroke(width = s * 0.016f, join = StrokeJoin.Round))
            }
            if (piece.type == PieceType.KNIGHT) {
                drawCircle(lacquerGold, s * 0.030f, Offset(s * 0.39f, s * 0.31f))
            }
        }

        PieceStyle.BOTANICAL_FLORA -> {
            val leafGreen = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
            drawPath(p, Brush.horizontalGradient(listOf(hi, fill, shade), startX = s * 0.22f, endX = s * 0.78f))
            clipPath(p) {
                drawLine(leafGreen.copy(alpha = 0.85f), Offset(s * 0.50f, s * 0.80f), Offset(s * 0.50f, s * 0.42f), strokeWidth = s * 0.026f, cap = StrokeCap.Round)
                drawLine(leafGreen.copy(alpha = 0.85f), Offset(s * 0.50f, s * 0.67f), Offset(s * 0.37f, s * 0.56f), strokeWidth = s * 0.024f, cap = StrokeCap.Round)
                drawLine(leafGreen.copy(alpha = 0.85f), Offset(s * 0.50f, s * 0.67f), Offset(s * 0.63f, s * 0.56f), strokeWidth = s * 0.024f, cap = StrokeCap.Round)
                drawLine(leafGreen.copy(alpha = 0.70f), Offset(s * 0.25f, s * 0.75f), Offset(s * 0.75f, s * 0.75f), strokeWidth = s * 0.024f)
            }
            drawPath(p, strokeColor, style = baseOutline)
            drawFinials(leafGreen, strokeColor, leafGreen)
        }

        PieceStyle.STEAMPUNK_BRASS -> {
            val brassGold = Color(0xFFFBBF24)
            val copper = Color(0xFFD97706)
            drawPath(p, Brush.horizontalGradient(listOf(hi, fill, shade), startX = s * 0.22f, endX = s * 0.78f))
            clipPath(p) {
                val gearCenter = Offset(s * 0.50f, s * 0.60f)
                drawCircle(copper, radius = s * 0.088f, center = gearCenter, style = Stroke(width = s * 0.032f))
                for (i in 0..5) {
                    rotate(degrees = i * 60f, pivot = gearCenter) {
                        drawRect(brassGold, Offset(gearCenter.x - s * 0.018f, gearCenter.y - s * 0.118f), Size(s * 0.036f, s * 0.044f))
                    }
                }
                drawCircle(brassGold, radius = s * 0.028f, center = gearCenter)
                drawRoundRect(copper, Offset(s * 0.26f, s * 0.73f), Size(s * 0.48f, s * 0.045f), CornerRadius(s * 0.02f, s * 0.02f))
            }
            drawPath(p, strokeColor, style = baseOutline)
            drawCircle(Color(0xFFFDE047), radius = s * 0.024f, center = Offset(s * 0.30f, s * 0.79f))
            drawCircle(Color(0xFFFDE047), radius = s * 0.024f, center = Offset(s * 0.70f, s * 0.79f))
            drawFinials(brassGold, strokeColor, brassGold)
        }

        else -> Unit
    }
}

private fun sculptedSilhouette(type: PieceType, s: Float, angular: Boolean): Path = when (type) {
    PieceType.PAWN -> Path().apply {
        moveTo(s * 0.24f, s * 0.84f)
        lineTo(s * 0.76f, s * 0.84f)
        lineTo(s * 0.73f, s * 0.74f)
        if (angular) {
            lineTo(s * 0.61f, s * 0.64f)
            lineTo(s * 0.56f, s * 0.41f)
            lineTo(s * 0.64f, s * 0.29f)
            lineTo(s * 0.50f, s * 0.18f)
            lineTo(s * 0.36f, s * 0.29f)
            lineTo(s * 0.44f, s * 0.41f)
            lineTo(s * 0.39f, s * 0.64f)
        } else {
            quadraticTo(s * 0.62f, s * 0.66f, s * 0.56f, s * 0.41f)
            quadraticTo(s * 0.66f, s * 0.24f, s * 0.50f, s * 0.19f)
            quadraticTo(s * 0.34f, s * 0.24f, s * 0.44f, s * 0.41f)
            quadraticTo(s * 0.38f, s * 0.66f, s * 0.27f, s * 0.74f)
        }
        lineTo(s * 0.27f, s * 0.74f)
        close()
    }
    PieceType.ROOK -> Path().apply {
        moveTo(s * 0.23f, s * 0.84f)
        lineTo(s * 0.77f, s * 0.84f)
        lineTo(s * 0.73f, s * 0.73f)
        lineTo(s * 0.65f, s * 0.66f)
        lineTo(s * 0.64f, s * 0.34f)
        lineTo(s * 0.74f, s * 0.28f)
        lineTo(s * 0.74f, s * 0.15f)
        lineTo(s * 0.61f, s * 0.15f)
        lineTo(s * 0.61f, s * 0.23f)
        lineTo(s * 0.54f, s * 0.23f)
        lineTo(s * 0.54f, s * 0.15f)
        lineTo(s * 0.46f, s * 0.15f)
        lineTo(s * 0.46f, s * 0.23f)
        lineTo(s * 0.39f, s * 0.23f)
        lineTo(s * 0.39f, s * 0.15f)
        lineTo(s * 0.26f, s * 0.15f)
        lineTo(s * 0.26f, s * 0.28f)
        lineTo(s * 0.36f, s * 0.34f)
        lineTo(s * 0.35f, s * 0.66f)
        lineTo(s * 0.27f, s * 0.73f)
        close()
    }
    PieceType.KNIGHT -> Path().apply {
        moveTo(s * 0.24f, s * 0.84f)
        lineTo(s * 0.76f, s * 0.84f)
        lineTo(s * 0.74f, s * 0.71f)
        if (angular) {
            lineTo(s * 0.72f, s * 0.36f)
            lineTo(s * 0.56f, s * 0.18f)
        } else {
            quadraticTo(s * 0.77f, s * 0.39f, s * 0.56f, s * 0.18f)
        }
        lineTo(s * 0.42f, s * 0.12f)
        lineTo(s * 0.38f, s * 0.21f)
        lineTo(s * 0.31f, s * 0.17f)
        lineTo(s * 0.31f, s * 0.27f)
        lineTo(s * 0.19f, s * 0.45f)
        lineTo(s * 0.30f, s * 0.54f)
        lineTo(s * 0.46f, s * 0.44f)
        lineTo(s * 0.27f, s * 0.71f)
        close()
    }
    PieceType.BISHOP -> Path().apply {
        moveTo(s * 0.24f, s * 0.84f)
        lineTo(s * 0.76f, s * 0.84f)
        lineTo(s * 0.73f, s * 0.73f)
        lineTo(s * 0.60f, s * 0.64f)
        lineTo(s * 0.65f, s * 0.41f)
        if (angular) {
            lineTo(s * 0.50f, s * 0.17f)
            lineTo(s * 0.35f, s * 0.41f)
        } else {
            quadraticTo(s * 0.67f, s * 0.24f, s * 0.50f, s * 0.17f)
            quadraticTo(s * 0.33f, s * 0.24f, s * 0.35f, s * 0.41f)
        }
        lineTo(s * 0.40f, s * 0.64f)
        lineTo(s * 0.27f, s * 0.73f)
        close()
    }
    PieceType.QUEEN -> Path().apply {
        moveTo(s * 0.24f, s * 0.84f)
        lineTo(s * 0.76f, s * 0.84f)
        lineTo(s * 0.73f, s * 0.69f)
        lineTo(s * 0.82f, s * 0.27f)
        lineTo(s * 0.65f, s * 0.47f)
        lineTo(s * 0.61f, s * 0.20f)
        lineTo(s * 0.50f, s * 0.43f)
        lineTo(s * 0.39f, s * 0.20f)
        lineTo(s * 0.35f, s * 0.47f)
        lineTo(s * 0.18f, s * 0.27f)
        lineTo(s * 0.27f, s * 0.69f)
        close()
    }
    PieceType.KING -> Path().apply {
        moveTo(s * 0.24f, s * 0.84f)
        lineTo(s * 0.76f, s * 0.84f)
        lineTo(s * 0.73f, s * 0.69f)
        if (angular) {
            lineTo(s * 0.81f, s * 0.37f)
            lineTo(s * 0.63f, s * 0.27f)
            lineTo(s * 0.50f, s * 0.38f)
            lineTo(s * 0.37f, s * 0.27f)
            lineTo(s * 0.19f, s * 0.37f)
        } else {
            cubicTo(s * 0.86f, s * 0.45f, s * 0.78f, s * 0.25f, s * 0.62f, s * 0.28f)
            quadraticTo(s * 0.54f, s * 0.29f, s * 0.50f, s * 0.38f)
            quadraticTo(s * 0.46f, s * 0.29f, s * 0.38f, s * 0.28f)
            cubicTo(s * 0.22f, s * 0.25f, s * 0.14f, s * 0.45f, s * 0.27f, s * 0.69f)
        }
        close()
    }
}
