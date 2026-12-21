package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChessBoardView(
    board: ChessBoard,
    theme: BoardTheme,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    lastMove: ChessMove?,
    bestMoveArrow: ChessMove? = null,
    hintMoveArrow: ChessMove? = null,
    flipped: Boolean = false,
    interactive: Boolean = true,
    onSquareTap: (Square) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassTokens.current
    val inCheckSquare = remember(board) {
        if (board.isInCheck(board.sideToMove)) board.findKing(board.sideToMove) else null
    }
    val legalTargets = remember(legalMoves) { legalMoves.map { it.to }.toSet() }

    val pulseTransition = rememberInfiniteTransition(label = "checkPulse")
    val checkAlpha by pulseTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "checkAlpha"
    )

    // Smooth slide animation for the most recent moved piece
    val slideProgress = remember { Animatable(1f) }
    LaunchedEffect(lastMove) {
        if (lastMove != null) {
            slideProgress.snapTo(0f)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
            )
        } else {
            slideProgress.snapTo(1f)
        }
    }

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(18.dp, shape, ambientColor = theme.accent.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.6f))
            .clip(shape)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(glass.borderTop, theme.accent.copy(alpha = 0.45f), glass.borderBottom)
                ),
                shape = shape
            )
            .testTag("chess_board")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(flipped, interactive) {
                    if (!interactive) return@pointerInput
                    detectTapGestures { offset ->
                        val cell = size.width / 8f
                        val visualCol = (offset.x / cell).toInt().coerceIn(0, 7)
                        val visualRow = (offset.y / cell).toInt().coerceIn(0, 7)
                        val boardRow = if (flipped) 7 - visualRow else visualRow
                        val boardCol = if (flipped) 7 - visualCol else visualCol
                        onSquareTap(Square(boardRow, boardCol))
                    }
                }
        ) {
            val cellSize = size.width / 8f

            // 1. Draw board squares
            for (vr in 0..7) {
                for (vc in 0..7) {
                    val br = if (flipped) 7 - vr else vr
                    val bc = if (flipped) 7 - vc else vc
                    val sq = Square(br, bc)
                    val isLight = (br + bc) % 2 == 0
                    val baseColor = if (isLight) theme.lightSquare else theme.darkSquare
                    val topLeft = Offset(vc * cellSize, vr * cellSize)

                    drawRect(
                        color = baseColor,
                        topLeft = topLeft,
                        size = Size(cellSize, cellSize)
                    )

                    // Subtle liquid sheen on each tile
                    if (!isLight) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                                start = topLeft,
                                end = topLeft + Offset(cellSize, cellSize)
                            ),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }

                    // Last move highlight
                    if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                        drawRect(
                            color = theme.highlight.copy(alpha = if (isLight) 0.55f else 0.48f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }

                    // Selected square glow
                    if (selectedSquare == sq) {
                        drawRect(
                            color = theme.accent.copy(alpha = 0.52f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.7f),
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellSize - 4f, cellSize - 4f),
                            cornerRadius = CornerRadius(4f, 4f),
                            style = Stroke(width = 2.5f)
                        )
                    }

                    // Pulsing check highlight
                    if (inCheckSquare == sq) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFEF4444).copy(alpha = checkAlpha),
                                    Color(0xFFB91C1C).copy(alpha = checkAlpha * 0.25f),
                                    Color.Transparent
                                ),
                                center = topLeft + Offset(cellSize / 2f, cellSize / 2f),
                                radius = cellSize * 0.72f
                            ),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }
                }
            }

            // 2. Coordinates along bottom rank and left file
            val textPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = cellSize * 0.21f
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            }
            for (i in 0..7) {
                val br = if (flipped) 7 - i else i
                val isLightRank = (br + (if (flipped) 7 else 0)) % 2 == 0
                textPaint.color = (if (isLightRank) theme.darkSquare else theme.lightSquare).copy(alpha = 0.78f).hashCode()
                drawContext.canvas.nativeCanvas.drawText(
                    (8 - br).toString(),
                    cellSize * 0.08f,
                    i * cellSize + cellSize * 0.25f,
                    textPaint
                )

                val bc = if (flipped) 7 - i else i
                val isLightFile = ((if (flipped) 0 else 7) + bc) % 2 == 0
                textPaint.color = (if (isLightFile) theme.darkSquare else theme.lightSquare).copy(alpha = 0.78f).hashCode()
                drawContext.canvas.nativeCanvas.drawText(
                    ('a' + bc).toString(),
                    (i + 1) * cellSize - cellSize * 0.22f,
                    8 * cellSize - cellSize * 0.09f,
                    textPaint
                )
            }

            // 3. Draw pieces (sliding last moved piece smoothly)
            for (br in 0..7) {
                for (bc in 0..7) {
                    val piece = board.get(br, bc) ?: continue
                    val sq = Square(br, bc)
                    val targetVr = if (flipped) 7 - br else br
                    val targetVc = if (flipped) 7 - bc else bc

                    val drawOffset = if (lastMove != null && sq == lastMove.to && slideProgress.value < 1f) {
                        val fromVr = if (flipped) 7 - lastMove.from.row else lastMove.from.row
                        val fromVc = if (flipped) 7 - lastMove.from.col else lastMove.from.col
                        val p = slideProgress.value
                        Offset(
                            (fromVc + (targetVc - fromVc) * p) * cellSize,
                            (fromVr + (targetVr - fromVr) * p) * cellSize
                        )
                    } else {
                        Offset(targetVc * cellSize, targetVr * cellSize)
                    }

                    translate(left = drawOffset.x, top = drawOffset.y) {
                        drawChessPiece(piece, cellSize)
                    }
                }
            }

            // 4. Legal move indicators (dots & capture rings)
            for (target in legalTargets) {
                val vr = if (flipped) 7 - target.row else target.row
                val vc = if (flipped) 7 - target.col else target.col
                val center = Offset((vc + 0.5f) * cellSize, (vr + 0.5f) * cellSize)
                val hasPiece = board.get(target) != null
                if (hasPiece) {
                    drawCircle(
                        color = theme.accent.copy(alpha = 0.78f),
                        radius = cellSize * 0.41f,
                        center = center,
                        style = Stroke(width = cellSize * 0.09f)
                    )
                } else {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.28f),
                        radius = cellSize * 0.16f,
                        center = center
                    )
                    drawCircle(
                        color = theme.accent.copy(alpha = 0.55f),
                        radius = cellSize * 0.11f,
                        center = center
                    )
                }
            }

            // 5. Analysis best move / hint arrow
            bestMoveArrow?.let { move ->
                drawMoveArrow(move, cellSize, flipped, Color(0xCC34D399))
            }
            hintMoveArrow?.let { move ->
                drawMoveArrow(move, cellSize, flipped, Color(0xDDFBBF24))
            }
        }
    }
}

private fun DrawScope.drawMoveArrow(
    move: ChessMove,
    cellSize: Float,
    flipped: Boolean,
    color: Color
) {
    val fromVr = if (flipped) 7 - move.from.row else move.from.row
    val fromVc = if (flipped) 7 - move.from.col else move.from.col
    val toVr = if (flipped) 7 - move.to.row else move.to.row
    val toVc = if (flipped) 7 - move.to.col else move.to.col

    val start = Offset((fromVc + 0.5f) * cellSize, (fromVr + 0.5f) * cellSize)
    val end = Offset((toVc + 0.5f) * cellSize, (toVr + 0.5f) * cellSize)
    val angle = atan2(end.y - start.y, end.x - start.x)
    val headLen = cellSize * 0.34f
    val lineEnd = Offset(end.x - cos(angle) * headLen * 0.65f, end.y - sin(angle) * headLen * 0.65f)

    drawLine(
        color = color,
        start = start,
        end = lineEnd,
        strokeWidth = cellSize * 0.15f,
        cap = StrokeCap.Round
    )

    val p1 = Offset(end.x - headLen * cos(angle - 0.55f), end.y - headLen * sin(angle - 0.55f))
    val p2 = Offset(end.x - headLen * cos(angle + 0.55f), end.y - headLen * sin(angle + 0.55f))
    val head = Path().apply {
        moveTo(end.x, end.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(head, color = color)
}

/**
 * Draws crisp Staunton-inspired geometric chess piece vectors inside a [s]x[s] cell.
 */
fun DrawScope.drawChessPiece(piece: Piece, s: Float) {
    val isWhite = piece.color == PieceColor.WHITE
    val bodyBrush = if (isWhite) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7EDF5), Color(0xFFC5D0DE)),
            startY = s * 0.10f,
            endY = s * 0.90f
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0B111E)),
            startY = s * 0.10f,
            endY = s * 0.90f
        )
    }
    val strokeColor = if (isWhite) Color(0xFF1E293B) else Color(0xFFE2E8F0).copy(alpha = 0.78f)
    val detailColor = if (isWhite) Color(0xFF334155) else Color(0xFFFBBF24).copy(alpha = 0.65f)
    val outlineStroke = Stroke(width = s * 0.038f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Soft grounded shadow under piece
    drawOval(
        color = Color.Black.copy(alpha = if (isWhite) 0.28f else 0.36f),
        topLeft = Offset(s * 0.20f, s * 0.79f),
        size = Size(s * 0.60f, s * 0.12f)
    )

    val path = Path()
    when (piece.type) {
        PieceType.PAWN -> {
            // Base + tapered stem
            path.moveTo(s * 0.26f, s * 0.84f)
            path.lineTo(s * 0.74f, s * 0.84f)
            path.quadraticTo(s * 0.73f, s * 0.71f, s * 0.60f, s * 0.66f)
            path.quadraticTo(s * 0.56f, s * 0.53f, s * 0.55f, s * 0.45f)
            path.lineTo(s * 0.45f, s * 0.45f)
            path.quadraticTo(s * 0.44f, s * 0.53f, s * 0.40f, s * 0.66f)
            path.quadraticTo(s * 0.27f, s * 0.71f, s * 0.26f, s * 0.84f)
            path.close()
            drawPath(path, brush = bodyBrush)
            drawPath(path, color = strokeColor, style = outlineStroke)
            // Collar
            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(s * 0.36f, s * 0.41f),
                size = Size(s * 0.28f, s * 0.06f),
                cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
            )
            drawRoundRect(
                color = strokeColor,
                topLeft = Offset(s * 0.36f, s * 0.41f),
                size = Size(s * 0.28f, s * 0.06f),
                cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
                style = outlineStroke
            )
            // Head
            drawCircle(brush = bodyBrush, radius = s * 0.145f, center = Offset(s * 0.50f, s * 0.29f))
            drawCircle(color = strokeColor, radius = s * 0.145f, center = Offset(s * 0.50f, s * 0.29f), style = outlineStroke)
        }

        PieceType.ROOK -> {
            path.moveTo(s * 0.22f, s * 0.84f)
            path.lineTo(s * 0.78f, s * 0.84f)
            path.lineTo(s * 0.73f, s * 0.72f)
            path.lineTo(s * 0.65f, s * 0.68f)
            path.lineTo(s * 0.63f, s * 0.37f)
            path.lineTo(s * 0.73f, s * 0.29f)
            path.lineTo(s * 0.73f, s * 0.16f)
            path.lineTo(s * 0.61f, s * 0.16f)
            path.lineTo(s * 0.61f, s * 0.24f)
            path.lineTo(s * 0.55f, s * 0.24f)
            path.lineTo(s * 0.55f, s * 0.16f)
            path.lineTo(s * 0.45f, s * 0.16f)
            path.lineTo(s * 0.45f, s * 0.24f)
            path.lineTo(s * 0.39f, s * 0.24f)
            path.lineTo(s * 0.39f, s * 0.16f)
            path.lineTo(s * 0.27f, s * 0.16f)
            path.lineTo(s * 0.27f, s * 0.29f)
            path.lineTo(s * 0.37f, s * 0.37f)
            path.lineTo(s * 0.35f, s * 0.68f)
            path.lineTo(s * 0.27f, s * 0.72f)
            path.close()
            drawPath(path, brush = bodyBrush)
            drawPath(path, color = strokeColor, style = outlineStroke)
            drawLine(detailColor, Offset(s * 0.37f, s * 0.37f), Offset(s * 0.63f, s * 0.37f), strokeWidth = s * 0.03f)
            drawLine(detailColor, Offset(s * 0.35f, s * 0.68f), Offset(s * 0.65f, s * 0.68f), strokeWidth = s * 0.03f)
        }

        PieceType.KNIGHT -> {
            path.moveTo(s * 0.24f, s * 0.84f)
            path.lineTo(s * 0.76f, s * 0.84f)
            path.quadraticTo(s * 0.76f, s * 0.70f, s * 0.66f, s * 0.64f)
            path.quadraticTo(s * 0.72f, s * 0.40f, s * 0.64f, s * 0.24f)
            path.lineTo(s * 0.56f, s * 0.14f)
            path.lineTo(s * 0.47f, s * 0.21f)
            path.lineTo(s * 0.39f, s * 0.16f)
            path.lineTo(s * 0.37f, s * 0.27f)
            path.quadraticTo(s * 0.23f, s * 0.37f, s * 0.22f, s * 0.47f)
            path.quadraticTo(s * 0.23f, s * 0.54f, s * 0.31f, s * 0.52f)
            path.lineTo(s * 0.42f, s * 0.47f)
            path.quadraticTo(s * 0.41f, s * 0.58f, s * 0.28f, s * 0.70f)
            path.close()
            drawPath(path, brush = bodyBrush)
            drawPath(path, color = strokeColor, style = outlineStroke)
            // Eye
            drawCircle(
                color = detailColor,
                radius = s * 0.028f,
                center = Offset(s * 0.39f, s * 0.33f)
            )
            // Base line
            drawLine(detailColor, Offset(s * 0.28f, s * 0.75f), Offset(s * 0.72f, s * 0.75f), strokeWidth = s * 0.028f)
        }

        PieceType.BISHOP -> {
            path.moveTo(s * 0.24f, s * 0.84f)
            path.lineTo(s * 0.76f, s * 0.84f)
            path.quadraticTo(s * 0.73f, s * 0.70f, s * 0.60f, s * 0.66f)
            path.quadraticTo(s * 0.64f, s * 0.49f, s * 0.66f, s * 0.41f)
            path.quadraticTo(s * 0.64f, s * 0.26f, s * 0.50f, s * 0.19f)
            path.quadraticTo(s * 0.36f, s * 0.26f, s * 0.34f, s * 0.41f)
            path.quadraticTo(s * 0.36f, s * 0.49f, s * 0.40f, s * 0.66f)
            path.quadraticTo(s * 0.27f, s * 0.70f, s * 0.24f, s * 0.84f)
            path.close()
            drawPath(path, brush = bodyBrush)
            drawPath(path, color = strokeColor, style = outlineStroke)
            // Top knob
            drawCircle(brush = bodyBrush, radius = s * 0.055f, center = Offset(s * 0.50f, s * 0.15f))
            drawCircle(color = strokeColor, radius = s * 0.055f, center = Offset(s * 0.50f, s * 0.15f), style = outlineStroke)
            // Mitre diagonal slash
            drawLine(detailColor, Offset(s * 0.50f, s * 0.30f), Offset(s * 0.60f, s * 0.39f), strokeWidth = s * 0.036f, cap = StrokeCap.Round)
            drawLine(detailColor, Offset(s * 0.38f, s * 0.64f), Offset(s * 0.62f, s * 0.64f), strokeWidth = s * 0.03f)
        }

        PieceType.QUEEN -> {
            path.moveTo(s * 0.23f, s * 0.84f)
            path.lineTo(s * 0.77f, s * 0.84f)
            path.lineTo(s * 0.74f, s * 0.69f)
            path.lineTo(s * 0.83f, s * 0.28f)
            path.lineTo(s * 0.65f, s * 0.48f)
            path.lineTo(s * 0.62f, s * 0.21f)
            path.lineTo(s * 0.50f, s * 0.44f)
            path.lineTo(s * 0.38f, s * 0.21f)
            path.lineTo(s * 0.35f, s * 0.48f)
            path.lineTo(s * 0.17f, s * 0.28f)
            path.lineTo(s * 0.26f, s * 0.69f)
            path.close()
            drawPath(path, brush = bodyBrush)
            drawPath(path, color = strokeColor, style = outlineStroke)
            // Crown orbs
            val orbs = listOf(
                Offset(s * 0.16f, s * 0.26f),
                Offset(s * 0.37f, s * 0.19f),
                Offset(s * 0.50f, s * 0.16f),
                Offset(s * 0.63f, s * 0.19f),
                Offset(s * 0.84f, s * 0.26f)
            )
            orbs.forEach { o ->
                drawCircle(brush = bodyBrush, radius = s * 0.044f, center = o)
                drawCircle(color = strokeColor, radius = s * 0.044f, center = o, style = outlineStroke)
            }
            drawLine(detailColor, Offset(s * 0.26f, s * 0.71f), Offset(s * 0.74f, s * 0.71f), strokeWidth = s * 0.032f)
        }

        PieceType.KING -> {
            // Cross at top
            drawLine(strokeColor, Offset(s * 0.50f, s * 0.09f), Offset(s * 0.50f, s * 0.27f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)
            drawLine(strokeColor, Offset(s * 0.41f, s * 0.16f), Offset(s * 0.59f, s * 0.16f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)

            path.moveTo(s * 0.24f, s * 0.84f)
            path.lineTo(s * 0.76f, s * 0.84f)
            path.lineTo(s * 0.73f, s * 0.69f)
            path.quadraticTo(s * 0.85f, s * 0.44f, s * 0.72f, s * 0.31f)
            path.quadraticTo(s * 0.58f, s * 0.24f, s * 0.50f, s * 0.37f)
            path.quadraticTo(s * 0.42f, s * 0.24f, s * 0.28f, s * 0.31f)
            path.quadraticTo(s * 0.15f, s * 0.44f, s * 0.27f, s * 0.69f)
            path.close()
            drawPath(path, brush = bodyBrush)
            drawPath(path, color = strokeColor, style = outlineStroke)
            drawLine(detailColor, Offset(s * 0.50f, s * 0.37f), Offset(s * 0.50f, s * 0.70f), strokeWidth = s * 0.028f)
            drawLine(detailColor, Offset(s * 0.28f, s * 0.71f), Offset(s * 0.72f, s * 0.71f), strokeWidth = s * 0.032f)
        }
    }
}
