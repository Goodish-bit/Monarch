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

    fun baseSilhouette(): Path = when (piece.type) {
        PieceType.PAWN -> Path().apply {
            moveTo(s * 0.28f, s * 0.84f)
            lineTo(s * 0.72f, s * 0.84f)
            lineTo(s * 0.62f, s * 0.54f)
            lineTo(s * 0.58f, s * 0.39f)
            quadraticTo(s * 0.65f, s * 0.20f, s * 0.50f, s * 0.19f)
            quadraticTo(s * 0.35f, s * 0.20f, s * 0.42f, s * 0.39f)
            lineTo(s * 0.38f, s * 0.54f)
            close()
        }
        PieceType.ROOK -> Path().apply {
            moveTo(s * 0.24f, s * 0.84f)
            lineTo(s * 0.76f, s * 0.84f)
            lineTo(s * 0.68f, s * 0.34f)
            lineTo(s * 0.75f, s * 0.28f)
            lineTo(s * 0.75f, s * 0.15f)
            lineTo(s * 0.61f, s * 0.15f)
            lineTo(s * 0.61f, s * 0.23f)
            lineTo(s * 0.54f, s * 0.23f)
            lineTo(s * 0.54f, s * 0.15f)
            lineTo(s * 0.46f, s * 0.15f)
            lineTo(s * 0.46f, s * 0.23f)
            lineTo(s * 0.39f, s * 0.23f)
            lineTo(s * 0.39f, s * 0.15f)
            lineTo(s * 0.25f, s * 0.15f)
            lineTo(s * 0.25f, s * 0.28f)
            lineTo(s * 0.32f, s * 0.34f)
            close()
        }
        PieceType.KNIGHT -> Path().apply {
            moveTo(s * 0.24f, s * 0.84f)
            lineTo(s * 0.76f, s * 0.84f)
            quadraticTo(s * 0.77f, s * 0.42f, s * 0.58f, s * 0.18f)
            lineTo(s * 0.41f, s * 0.13f)
            lineTo(s * 0.36f, s * 0.23f)
            lineTo(s * 0.19f, s * 0.46f)
            lineTo(s * 0.31f, s * 0.55f)
            lineTo(s * 0.46f, s * 0.44f)
            lineTo(s * 0.26f, s * 0.73f)
            close()
        }
        PieceType.BISHOP -> Path().apply {
            moveTo(s * 0.25f, s * 0.84f)
            lineTo(s * 0.75f, s * 0.84f)
            lineTo(s * 0.62f, s * 0.58f)
            quadraticTo(s * 0.69f, s * 0.32f, s * 0.50f, s * 0.15f)
            quadraticTo(s * 0.31f, s * 0.32f, s * 0.38f, s * 0.58f)
            close()
        }
        PieceType.QUEEN -> Path().apply {
            moveTo(s * 0.23f, s * 0.84f)
            lineTo(s * 0.77f, s * 0.84f)
            lineTo(s * 0.83f, s * 0.26f)
            lineTo(s * 0.65f, s * 0.47f)
            lineTo(s * 0.59f, s * 0.19f)
            lineTo(s * 0.50f, s * 0.44f)
            lineTo(s * 0.41f, s * 0.19f)
            lineTo(s * 0.35f, s * 0.47f)
            lineTo(s * 0.17f, s * 0.26f)
            close()
        }
        PieceType.KING -> Path().apply {
            moveTo(s * 0.24f, s * 0.84f)
            lineTo(s * 0.76f, s * 0.84f)
            lineTo(s * 0.79f, s * 0.38f)
            lineTo(s * 0.59f, s * 0.28f)
            lineTo(s * 0.50f, s * 0.39f)
            lineTo(s * 0.41f, s * 0.28f)
            lineTo(s * 0.21f, s * 0.38f)
            close()
        }
    }

    val p = baseSilhouette()

    when (style) {
        PieceStyle.NEON_CYBER -> {
            drawPath(p, fill.copy(alpha = 0.22f))
            drawPath(p, hi.copy(alpha = 0.40f), style = Stroke(width = s * 0.085f, join = StrokeJoin.Round, cap = StrokeCap.Round))
            drawPath(p, hi, style = Stroke(width = s * 0.032f, join = StrokeJoin.Round, cap = StrokeCap.Round))
            drawCircle(hi, radius = s * 0.05f, center = Offset(s * 0.50f, s * 0.52f))
            if (piece.type == PieceType.KING) {
                drawLine(hi, Offset(s * 0.50f, s * 0.10f), Offset(s * 0.50f, s * 0.28f), strokeWidth = s * 0.05f)
                drawLine(hi, Offset(s * 0.40f, s * 0.18f), Offset(s * 0.60f, s * 0.18f), strokeWidth = s * 0.05f)
            }
        }

        PieceStyle.CRYSTAL_PRISM -> {
            val leftFacet = Path().apply {
                moveTo(s * 0.50f, s * 0.14f)
                lineTo(s * 0.23f, s * 0.84f)
                lineTo(s * 0.50f, s * 0.84f)
                close()
            }
            val rightFacet = Path().apply {
                moveTo(s * 0.50f, s * 0.14f)
                lineTo(s * 0.77f, s * 0.84f)
                lineTo(s * 0.50f, s * 0.84f)
                close()
            }
            drawPath(p, Brush.linearGradient(listOf(hi, fill, shade)))
            drawPath(leftFacet, hi.copy(alpha = 0.25f))
            drawPath(rightFacet, shade.copy(alpha = 0.35f))
            drawPath(p, Color.White.copy(alpha = 0.75f), style = Stroke(width = s * 0.025f, join = StrokeJoin.Miter))
            if (piece.type == PieceType.KING) {
                drawLine(hi, Offset(s * 0.50f, s * 0.09f), Offset(s * 0.50f, s * 0.26f), strokeWidth = s * 0.05f)
                drawLine(hi, Offset(s * 0.41f, s * 0.16f), Offset(s * 0.59f, s * 0.16f), strokeWidth = s * 0.05f)
            }
        }

        PieceStyle.PIXEL_RETRO -> {
            val u = s / 10f
            fun px(cx: Int, cy: Int, cw: Int, ch: Int, c: Color = fill) {
                drawRect(c, Offset(cx * u, cy * u), Size(cw * u, ch * u))
                drawRect(strokeColor.copy(alpha = 0.45f), Offset(cx * u, cy * u), Size(cw * u, ch * u), style = Stroke(width = 1.2f))
            }
            px(2, 8, 6, 1, shade)
            when (piece.type) {
                PieceType.PAWN -> { px(4, 3, 2, 2); px(3, 5, 4, 3) }
                PieceType.ROOK -> { px(2, 2, 1, 2); px(4, 2, 2, 2); px(7, 2, 1, 2); px(3, 3, 4, 5) }
                PieceType.KNIGHT -> { px(4, 2, 3, 2); px(2, 3, 3, 2); px(4, 4, 3, 4); px(5, 3, 1, 1, accentColor) }
                PieceType.BISHOP -> { px(4, 1, 2, 1, hi); px(3, 2, 4, 3); px(3, 5, 4, 3) }
                PieceType.QUEEN -> { px(2, 2, 1, 2, hi); px(4, 1, 2, 2, hi); px(7, 2, 1, 2, hi); px(2, 4, 6, 4) }
                PieceType.KING -> { px(4, 1, 2, 2, hi); px(3, 2, 4, 1, hi); px(2, 3, 6, 5); px(4, 5, 2, 2, accentColor) }
            }
        }

        PieceStyle.ORIGAMI_FOLD -> {
            drawPath(p, fill)
            val crease = Path().apply {
                moveTo(s * 0.50f, s * 0.16f)
                lineTo(s * 0.50f, s * 0.84f)
                lineTo(s * 0.76f, s * 0.84f)
                close()
            }
            drawPath(crease, shade.copy(alpha = 0.55f))
            drawLine(hi.copy(alpha = 0.9f), Offset(s * 0.50f, s * 0.16f), Offset(s * 0.50f, s * 0.84f), strokeWidth = s * 0.022f)
            drawPath(p, strokeColor, style = Stroke(width = s * 0.028f, join = StrokeJoin.Miter))
            if (piece.type == PieceType.KING) {
                drawLine(strokeColor, Offset(s * 0.50f, s * 0.09f), Offset(s * 0.50f, s * 0.27f), strokeWidth = s * 0.048f)
                drawLine(strokeColor, Offset(s * 0.40f, s * 0.17f), Offset(s * 0.60f, s * 0.17f), strokeWidth = s * 0.048f)
            }
        }

        PieceStyle.BAUHAUS_GEO -> {
            val bauhausGold = Color(0xFFFBBF24)
            when (piece.type) {
                PieceType.PAWN -> {
                    drawCircle(fill, s * 0.16f, Offset(s * 0.50f, s * 0.31f))
                    drawRect(fill, Offset(s * 0.32f, s * 0.50f), Size(s * 0.36f, s * 0.34f))
                    drawCircle(bauhausGold, s * 0.055f, Offset(s * 0.50f, s * 0.67f))
                }
                PieceType.ROOK -> {
                    drawRect(fill, Offset(s * 0.26f, s * 0.22f), Size(s * 0.48f, s * 0.62f))
                    drawRect(bauhausGold, Offset(s * 0.26f, s * 0.22f), Size(s * 0.14f, s * 0.14f))
                }
                PieceType.KNIGHT -> {
                    drawPath(p, fill)
                    drawCircle(bauhausGold, s * 0.08f, Offset(s * 0.48f, s * 0.32f))
                }
                PieceType.BISHOP -> {
                    drawPath(p, fill)
                    drawLine(bauhausGold, Offset(s * 0.38f, s * 0.38f), Offset(s * 0.62f, s * 0.62f), strokeWidth = s * 0.06f)
                }
                PieceType.QUEEN -> {
                    drawCircle(bauhausGold, s * 0.10f, Offset(s * 0.50f, s * 0.20f))
                    drawPath(p, fill)
                }
                PieceType.KING -> {
                    drawRect(bauhausGold, Offset(s * 0.46f, s * 0.09f), Size(s * 0.08f, s * 0.18f))
                    drawRect(bauhausGold, Offset(s * 0.38f, s * 0.15f), Size(s * 0.24f, s * 0.07f))
                    drawRect(fill, Offset(s * 0.24f, s * 0.30f), Size(s * 0.52f, s * 0.54f))
                }
            }
            drawPath(p, strokeColor, style = Stroke(width = s * 0.025f))
        }

        PieceStyle.GOTHIC_SPIRE -> {
            drawPath(p, Brush.verticalGradient(listOf(fill, shade)))
            drawPath(p, strokeColor, style = Stroke(width = s * 0.03f, join = StrokeJoin.Round))
            // Tall pointed lancet arch inside every piece
            val arch = Path().apply {
                moveTo(s * 0.42f, s * 0.78f)
                lineTo(s * 0.42f, s * 0.56f)
                quadraticTo(s * 0.50f, s * 0.42f, s * 0.58f, s * 0.56f)
                lineTo(s * 0.58f, s * 0.78f)
            }
            drawPath(arch, accentColor, style = Stroke(width = s * 0.028f))
            if (piece.type == PieceType.KING) {
                drawLine(strokeColor, Offset(s * 0.50f, s * 0.08f), Offset(s * 0.50f, s * 0.29f), strokeWidth = s * 0.055f)
                drawLine(strokeColor, Offset(s * 0.38f, s * 0.16f), Offset(s * 0.62f, s * 0.16f), strokeWidth = s * 0.055f)
            }
        }

        PieceStyle.SAMURAI_SHOGUN -> {
            drawPath(p, Brush.verticalGradient(listOf(hi, fill, shade)))
            drawPath(p, strokeColor, style = Stroke(width = s * 0.03f, join = StrokeJoin.Round))
            // Crescent kabuto crest on Bishop / Queen / King
            if (piece.type == PieceType.KING || piece.type == PieceType.QUEEN || piece.type == PieceType.BISHOP) {
                val horn = Path().apply {
                    moveTo(s * 0.30f, s * 0.16f)
                    quadraticTo(s * 0.50f, s * 0.30f, s * 0.70f, s * 0.16f)
                    quadraticTo(s * 0.50f, s * 0.24f, s * 0.30f, s * 0.16f)
                }
                drawPath(horn, Color(0xFFFBBF24))
            }
            // Armor plates horizontal ribs
            drawLine(accentColor, Offset(s * 0.31f, s * 0.66f), Offset(s * 0.69f, s * 0.66f), strokeWidth = s * 0.03f)
            drawLine(accentColor, Offset(s * 0.34f, s * 0.75f), Offset(s * 0.66f, s * 0.75f), strokeWidth = s * 0.03f)
        }

        PieceStyle.BOTANICAL_FLORA -> {
            drawPath(p, Brush.verticalGradient(listOf(hi, fill, shade)))
            drawPath(p, strokeColor, style = Stroke(width = s * 0.028f, cap = StrokeCap.Round))
            // Organic leaf/petal veins
            drawLine(accentColor, Offset(s * 0.50f, s * 0.78f), Offset(s * 0.50f, s * 0.42f), strokeWidth = s * 0.024f, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(s * 0.50f, s * 0.65f), Offset(s * 0.38f, s * 0.54f), strokeWidth = s * 0.022f, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(s * 0.50f, s * 0.65f), Offset(s * 0.62f, s * 0.54f), strokeWidth = s * 0.022f, cap = StrokeCap.Round)
            if (piece.type == PieceType.KING) {
                drawCircle(Color(0xFF34D399), s * 0.055f, Offset(s * 0.50f, s * 0.16f))
            }
        }

        PieceStyle.STEAMPUNK_BRASS -> {
            drawPath(p, Brush.horizontalGradient(listOf(hi, fill, shade)))
            drawPath(p, strokeColor, style = Stroke(width = s * 0.032f))
            // Exposed cog gear & corner rivets
            val gearCenter = Offset(s * 0.50f, s * 0.58f)
            drawCircle(Color(0xFFD97706), radius = s * 0.095f, center = gearCenter, style = Stroke(width = s * 0.036f))
            for (i in 0..5) {
                rotate(degrees = i * 60f, pivot = gearCenter) {
                    drawRect(Color(0xFFFBBF24), Offset(gearCenter.x - s * 0.02f, gearCenter.y - s * 0.125f), Size(s * 0.04f, s * 0.05f))
                }
            }
            drawCircle(Color(0xFFFDE047), radius = s * 0.026f, center = Offset(s * 0.31f, s * 0.78f))
            drawCircle(Color(0xFFFDE047), radius = s * 0.026f, center = Offset(s * 0.69f, s * 0.78f))
            if (piece.type == PieceType.KING) {
                drawLine(Color(0xFFFBBF24), Offset(s * 0.50f, s * 0.09f), Offset(s * 0.50f, s * 0.27f), strokeWidth = s * 0.06f)
                drawLine(Color(0xFFFBBF24), Offset(s * 0.40f, s * 0.17f), Offset(s * 0.60f, s * 0.17f), strokeWidth = s * 0.06f)
            }
        }

        else -> Unit
    }
}
