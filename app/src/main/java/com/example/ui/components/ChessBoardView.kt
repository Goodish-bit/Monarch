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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.PieceCustomization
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
    pieceCustomization: PieceCustomization = PieceCustomization(),
    bestMoveArrow: ChessMove? = null,
    hintMoveArrow: ChessMove? = null,
    flipped: Boolean = false,
    interactive: Boolean = true,
    onSquareTap: (Square) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val inCheckSquare = remember(board) {
        if (board.isInCheck(board.sideToMove)) board.findKing(board.sideToMove) else null
    }
    val legalTargets = remember(legalMoves) { legalMoves.map { it.to }.toSet() }

    val pulseTransition = rememberInfiniteTransition(label = "checkPulse")
    val checkAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "checkAlpha"
    )

    // Smooth snappy slide animation for the most recent moved piece
    val slideProgress = remember { Animatable(1f) }
    LaunchedEffect(lastMove) {
        if (lastMove != null) {
            slideProgress.snapTo(0f)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
            )
        } else {
            slideProgress.snapTo(1f)
        }
    }

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .border(
                width = 1.5.dp,
                color = tokens.borderTop,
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

            // 1. Crisp flat board squares (no glossy sheen)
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

                    // Last move highlight
                    if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                        drawRect(
                            color = theme.highlight.copy(alpha = if (isLight) 0.56f else 0.50f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }

                    // Selected square crisp border highlight
                    if (selectedSquare == sq) {
                        drawRect(
                            color = theme.accent.copy(alpha = 0.42f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                        drawRect(
                            color = theme.accent,
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellSize - 4f, cellSize - 4f),
                            style = Stroke(width = 4f)
                        )
                    }

                    // Pulsing check highlight
                    if (inCheckSquare == sq) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFEF4444).copy(alpha = checkAlpha),
                                    Color(0xFF991B1B).copy(alpha = checkAlpha * 0.25f),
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

            // 2. Crisp coordinate labels (using toArgb() for accurate Android Paint color)
            val textPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = cellSize * 0.20f
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
            }
            for (i in 0..7) {
                val br = if (flipped) 7 - i else i
                val isLightRank = (br + (if (flipped) 7 else 0)) % 2 == 0
                textPaint.color = (if (isLightRank) theme.darkSquare else theme.lightSquare).copy(alpha = 0.88f).toArgb()
                drawContext.canvas.nativeCanvas.drawText(
                    (8 - br).toString(),
                    cellSize * 0.08f,
                    i * cellSize + cellSize * 0.24f,
                    textPaint
                )

                val bc = if (flipped) 7 - i else i
                val isLightFile = ((if (flipped) 0 else 7) + bc) % 2 == 0
                textPaint.color = (if (isLightFile) theme.darkSquare else theme.lightSquare).copy(alpha = 0.88f).toArgb()
                drawContext.canvas.nativeCanvas.drawText(
                    ('a' + bc).toString(),
                    (i + 1) * cellSize - cellSize * 0.21f,
                    8 * cellSize - cellSize * 0.09f,
                    textPaint
                )
            }

            // 3. Draw customizable chess pieces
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
                        drawChessPiece(piece, cellSize, pieceCustomization)
                    }
                }
            }

            // 4. Legal move indicators (clean dots & capture rings)
            for (target in legalTargets) {
                val vr = if (flipped) 7 - target.row else target.row
                val vc = if (flipped) 7 - target.col else target.col
                val center = Offset((vc + 0.5f) * cellSize, (vr + 0.5f) * cellSize)
                val hasPiece = board.get(target) != null
                if (hasPiece) {
                    drawCircle(
                        color = theme.accent.copy(alpha = 0.84f),
                        radius = cellSize * 0.42f,
                        center = center,
                        style = Stroke(width = cellSize * 0.08f)
                    )
                } else {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.30f),
                        radius = cellSize * 0.145f,
                        center = center
                    )
                }
            }

            // 5. Analysis best move / hint arrow
            bestMoveArrow?.let { move ->
                drawMoveArrow(move, cellSize, flipped, Color(0xDD22C55E))
            }
            hintMoveArrow?.let { move ->
                drawMoveArrow(move, cellSize, flipped, Color(0xE6FBBF24))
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
        strokeWidth = cellSize * 0.14f,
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
