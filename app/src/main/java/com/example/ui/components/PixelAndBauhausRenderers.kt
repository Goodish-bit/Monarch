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

private val PIXEL_PAWN = arrayOf(
    "................",
    "................",
    "......OOOO......",
    ".....OHHFFO.....",
    ".....OHFFSO.....",
    ".....OFFSSO.....",
    "......OOOO......",
    "....OOHFFSOO....",
    ".....OOHFSO.....",
    ".....OHFFSO.....",
    "....OOHFFSSO....",
    "....OHFFFSSO....",
    "...OOHFFFSSOO...",
    "...OSSSSSSSSO...",
    "...OOOOOOOOOO...",
    "................"
)

private val PIXEL_ROOK = arrayOf(
    "................",
    "..OOO.OOOO.OOO..",
    "..OHF.OHFF.FSO..",
    "..OHFOHFFFSOFO..",
    "..OHFFFFFFFSSO..",
    "...OOHFFFFSSO...",
    "....OHFFFFSO....",
    "....OHFFAFSO....",
    "....OHFFFFSO....",
    "....OHFFFSSO....",
    "....OHFFFSSO....",
    "...OOHFFFSSOO...",
    "..OOHFFFFFSSOO..",
    "..OSSSSSSSSSSO..",
    "..OOOOOOOOOOOO..",
    "................"
)

private val PIXEL_KNIGHT = arrayOf(
    "................",
    "......OOO.......",
    ".....OHFFOO.....",
    "....OHHFFFFO....",
    "...OHHFAFFFSO...",
    "..OHHFFFFFFSSO..",
    "..OFFFOOHFFSSO..",
    "...OOO..OHFSSO..",
    ".......OHFFSSO..",
    "......OHFFFSSO..",
    ".....OHFFFFSSO..",
    "....OHFFFFSSOO..",
    "...OOHFFFFSSOO..",
    "...OSSSSSSSSSO..",
    "...OOOOOOOOOOO..",
    "................"
)

private val PIXEL_BISHOP = arrayOf(
    ".......OO.......",
    "......OAAO......",
    ".....OOHFOO.....",
    "....OHHFSSFO....",
    "....OHFFOFSO....",
    "....OHFOFSSO....",
    ".....OFFSSO.....",
    "....OOHAASOO....",
    ".....OHFFSO.....",
    "....OHFFFSSO....",
    "....OHFFFSSO....",
    "...OOHFFFSSOO...",
    "..OOHFFFFFSSOO..",
    "..OSSSSSSSSSSO..",
    "..OOOOOOOOOOOO..",
    "................"
)

private val PIXEL_QUEEN = arrayOf(
    ".......OO.......",
    "..OO..OAAO..OO..",
    ".OAAO.OHFO.OAAO.",
    ".OHFOOHFFSOOFSO.",
    "..OHFOHFFSOFSO..",
    "..OHFFHFFFSSSO..",
    "...OHFAFFAASO...",
    "...OOHFFFFSOO...",
    "....OHFFFFSO....",
    "...OHFFFFFFSO...",
    "...OHFFFFFSSO...",
    "...OOHFFFSSOO...",
    "..OOHFFFFFSSOO..",
    "..OSSSSSSSSSSO..",
    "..OOOOOOOOOOOO..",
    "................"
)

private val PIXEL_KING = arrayOf(
    ".......OO.......",
    "......OAAO......",
    ".....OAAAAO.....",
    "......OAAO......",
    "...OOOOOOOOOO...",
    "..OHHFFAAFFSSO..",
    "..OHFFFAAFFSSO..",
    "..OHFFFFFFFSSO..",
    "...OHFFAAFFSO...",
    "...OHFFFFFFSO...",
    "...OHFFFFFSSO...",
    "...OOHFFFSSOO...",
    "..OOHFFFFFSSOO..",
    "..OSSSSSSSSSSO..",
    "..OOOOOOOOOOOO..",
    "................"
)

internal fun DrawScope.drawPixelRetroPiece(piece: Piece, s: Float, tint: PieceTint, isDark: Boolean) {
    val grid = when (piece.type) {
        PieceType.PAWN -> PIXEL_PAWN
        PieceType.ROOK -> PIXEL_ROOK
        PieceType.KNIGHT -> PIXEL_KNIGHT
        PieceType.BISHOP -> PIXEL_BISHOP
        PieceType.QUEEN -> PIXEL_QUEEN
        PieceType.KING -> PIXEL_KING
    }
    val outlineColor = if (isDark) Color.White.copy(alpha = 0.42f) else tint.stroke
    val accent = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    val cell = s / 16f
    // Slight overdraw (+0.45px) prevents hairlines between adjacent pixel cells
    val pad = 0.45f

    drawOval(
        color = Color.Black.copy(alpha = 0.24f),
        topLeft = Offset(s * 0.16f, s * 0.85f),
        size = Size(s * 0.68f, s * 0.08f)
    )

    for (r in grid.indices) {
        val row = grid[r]
        for (c in row.indices) {
            val ch = row[c]
            if (ch == '.') continue
            val color = when (ch) {
                'O' -> outlineColor
                'H' -> tint.highlight
                'F' -> tint.fill
                'S' -> tint.shade
                'A' -> accent
                else -> continue
            }
            drawRect(
                color = color,
                topLeft = Offset(c * cell, r * cell),
                size = Size(cell + pad, cell + pad)
            )
        }
    }
}

internal fun DrawScope.drawBauhausGeoPiece(piece: Piece, s: Float, tint: PieceTint, isDark: Boolean) {
    val fill = tint.fill
    val shade = tint.shade
    val hi = tint.highlight
    val gold = Color(0xFFFBBF24)
    val cobalt = if (isDark) Color(0xFF38BDF8) else Color(0xFF1D4ED8)
    val outlineColor = if (isDark) Color.White.copy(alpha = 0.36f) else tint.stroke
    val outline = Stroke(width = s * 0.030f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val bodyBrush = Brush.horizontalGradient(listOf(hi, fill, shade), startX = s * 0.22f, endX = s * 0.78f)

    // Grounding shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.26f),
        topLeft = Offset(s * 0.16f, s * 0.82f),
        size = Size(s * 0.68f, s * 0.09f)
    )

    fun drawPlinth(widthScale: Float = 1f) {
        val w = s * 0.64f * widthScale
        val left = (s - w) / 2f
        drawRoundRect(
            brush = bodyBrush,
            topLeft = Offset(left, s * 0.75f),
            size = Size(w, s * 0.10f),
            cornerRadius = CornerRadius(s * 0.02f, s * 0.02f)
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(left, s * 0.75f),
            size = Size(w, s * 0.10f),
            cornerRadius = CornerRadius(s * 0.02f, s * 0.02f),
            style = outline
        )
    }

    when (piece.type) {
        PieceType.PAWN -> {
            val stem = Path().apply {
                moveTo(s * 0.32f, s * 0.75f)
                lineTo(s * 0.42f, s * 0.44f)
                lineTo(s * 0.58f, s * 0.44f)
                lineTo(s * 0.68f, s * 0.75f)
                close()
            }
            drawPath(stem, bodyBrush)
            drawPath(stem, outlineColor, style = outline)
            drawRect(gold, Offset(s * 0.35f, s * 0.40f), Size(s * 0.30f, s * 0.055f))
            drawCircle(Brush.radialGradient(listOf(hi, fill, shade), Offset(s * 0.45f, s * 0.23f), s * 0.20f), s * 0.145f, Offset(s * 0.50f, s * 0.26f))
            drawCircle(outlineColor, s * 0.145f, Offset(s * 0.50f, s * 0.26f), style = outline)
            drawCircle(cobalt, s * 0.045f, Offset(s * 0.50f, s * 0.61f))
            drawPlinth(0.88f)
        }

        PieceType.ROOK -> {
            val tower = Path().apply {
                moveTo(s * 0.28f, s * 0.75f)
                lineTo(s * 0.32f, s * 0.30f)
                lineTo(s * 0.68f, s * 0.30f)
                lineTo(s * 0.72f, s * 0.75f)
                close()
            }
            drawPath(tower, bodyBrush)
            drawPath(tower, outlineColor, style = outline)
            // Architectural merlons
            val top = Path().apply {
                moveTo(s * 0.26f, s * 0.30f)
                lineTo(s * 0.26f, s * 0.15f)
                lineTo(s * 0.38f, s * 0.15f)
                lineTo(s * 0.38f, s * 0.22f)
                lineTo(s * 0.45f, s * 0.22f)
                lineTo(s * 0.45f, s * 0.15f)
                lineTo(s * 0.55f, s * 0.15f)
                lineTo(s * 0.55f, s * 0.22f)
                lineTo(s * 0.62f, s * 0.22f)
                lineTo(s * 0.62f, s * 0.15f)
                lineTo(s * 0.74f, s * 0.15f)
                lineTo(s * 0.74f, s * 0.30f)
                close()
            }
            drawPath(top, bodyBrush)
            drawPath(top, outlineColor, style = outline)
            // Bauhaus asymmetric geometric blocks
            drawRect(gold, Offset(s * 0.38f, s * 0.39f), Size(s * 0.14f, s * 0.14f))
            drawRect(cobalt, Offset(s * 0.52f, s * 0.53f), Size(s * 0.11f, s * 0.16f))
            drawPlinth(0.96f)
        }

        PieceType.KNIGHT -> {
            // Sharp Bauhaus constructivist steed
            val steed = Path().apply {
                moveTo(s * 0.28f, s * 0.75f)
                lineTo(s * 0.72f, s * 0.75f)
                quadraticTo(s * 0.74f, s * 0.24f, s * 0.46f, s * 0.18f)
                lineTo(s * 0.39f, s * 0.11f)
                lineTo(s * 0.35f, s * 0.21f)
                lineTo(s * 0.20f, s * 0.42f)
                lineTo(s * 0.29f, s * 0.52f)
                lineTo(s * 0.47f, s * 0.43f)
                lineTo(s * 0.28f, s * 0.68f)
                close()
            }
            drawPath(steed, bodyBrush)
            drawPath(steed, outlineColor, style = outline)
            drawCircle(gold, s * 0.055f, Offset(s * 0.43f, s * 0.30f))
            drawCircle(outlineColor, s * 0.022f, Offset(s * 0.43f, s * 0.30f))
            drawPlinth(0.96f)
        }

        PieceType.BISHOP -> {
            val cone = Path().apply {
                moveTo(s * 0.30f, s * 0.75f)
                lineTo(s * 0.40f, s * 0.47f)
                lineTo(s * 0.60f, s * 0.47f)
                lineTo(s * 0.70f, s * 0.75f)
                close()
            }
            drawPath(cone, bodyBrush)
            drawPath(cone, outlineColor, style = outline)
            val mitre = Path().apply {
                moveTo(s * 0.37f, s * 0.47f)
                quadraticTo(s * 0.33f, s * 0.26f, s * 0.50f, s * 0.17f)
                quadraticTo(s * 0.67f, s * 0.26f, s * 0.63f, s * 0.47f)
                close()
            }
            drawPath(mitre, bodyBrush)
            drawPath(mitre, outlineColor, style = outline)
            drawLine(gold, Offset(s * 0.48f, s * 0.26f), Offset(s * 0.60f, s * 0.38f), strokeWidth = s * 0.048f, cap = StrokeCap.Round)
            drawCircle(gold, s * 0.052f, Offset(s * 0.50f, s * 0.14f))
            drawCircle(outlineColor, s * 0.052f, Offset(s * 0.50f, s * 0.14f), style = outline)
            drawRect(cobalt, Offset(s * 0.43f, s * 0.57f), Size(s * 0.14f, s * 0.08f))
            drawPlinth(0.94f)
        }

        PieceType.QUEEN -> {
            val crown = Path().apply {
                moveTo(s * 0.27f, s * 0.75f)
                lineTo(s * 0.20f, s * 0.28f)
                lineTo(s * 0.37f, s * 0.44f)
                lineTo(s * 0.50f, s * 0.19f)
                lineTo(s * 0.63f, s * 0.44f)
                lineTo(s * 0.80f, s * 0.28f)
                lineTo(s * 0.73f, s * 0.75f)
                close()
            }
            drawPath(crown, bodyBrush)
            drawPath(crown, outlineColor, style = outline)
            drawRect(gold, Offset(s * 0.31f, s * 0.63f), Size(s * 0.38f, s * 0.06f))
            listOf(Offset(s * 0.19f, s * 0.25f), Offset(s * 0.50f, s * 0.16f), Offset(s * 0.81f, s * 0.25f)).forEach { pt ->
                drawCircle(gold, s * 0.048f, pt)
                drawCircle(outlineColor, s * 0.048f, pt, style = outline)
            }
            drawCircle(cobalt, s * 0.05f, Offset(s * 0.50f, s * 0.52f))
            drawPlinth(1.0f)
        }

        PieceType.KING -> {
            // Architectural monolith + golden crown cross
            drawRect(gold, Offset(s * 0.455f, s * 0.08f), Size(s * 0.09f, s * 0.18f))
            drawRect(gold, Offset(s * 0.37f, s * 0.135f), Size(s * 0.26f, s * 0.075f))

            val body = Path().apply {
                moveTo(s * 0.27f, s * 0.75f)
                lineTo(s * 0.30f, s * 0.33f)
                lineTo(s * 0.70f, s * 0.33f)
                lineTo(s * 0.73f, s * 0.75f)
                close()
            }
            drawPath(body, bodyBrush)
            drawPath(body, outlineColor, style = outline)
            drawRoundRect(gold, Offset(s * 0.26f, s * 0.26f), Size(s * 0.48f, s * 0.08f), CornerRadius(s * 0.02f, s * 0.02f))
            drawRoundRect(outlineColor, Offset(s * 0.26f, s * 0.26f), Size(s * 0.48f, s * 0.08f), CornerRadius(s * 0.02f, s * 0.02f), style = outline)
            drawCircle(cobalt, s * 0.075f, Offset(s * 0.50f, s * 0.53f))
            drawPlinth(1.02f)
        }
    }
}
