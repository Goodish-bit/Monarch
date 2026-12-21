package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.Square
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class KingShard(
    val startX: Float,   // normalized inside cell [-0.3, 0.3]
    val startY: Float,   // normalized inside cell [-0.42, 0.38]
    val velX: Float,     // cell units per normalized time
    val velY: Float,     // negative = upward pop
    val spinDeg: Float,  // total rotation degrees
    val sizeFrac: Float, // relative to cellSize
    val points: List<Offset>, // unit polygon vertices around (0,0)
    val delay: Float,    // slight stagger 0..0.14
    val isAccent: Boolean
)

private data class CrumbleMote(
    val angleRad: Float,
    val speedCells: Float,
    val driftYCells: Float,
    val radiusFrac: Float,
    val delay: Float,
    val tone: Int // 0 = gold, 1 = crimson, 2 = dust/white
)

private val KING_SHARDS: List<KingShard> = listOf(
    // Crown cross & finial shards (fly up & outward first)
    KingShard(0.00f, -0.36f, -0.32f, -1.05f, -310f, 0.10f, listOf(Offset(-0.4f, -0.9f), Offset(0.5f, -0.6f), Offset(0.3f, 0.8f), Offset(-0.6f, 0.5f)), 0.00f, true),
    KingShard(0.04f, -0.30f, 0.55f, -0.95f, 290f, 0.09f, listOf(Offset(0f, -0.9f), Offset(0.8f, 0.1f), Offset(0.2f, 0.8f), Offset(-0.7f, 0.2f)), 0.01f, false),
    KingShard(-0.14f, -0.22f, -0.88f, -0.78f, -240f, 0.12f, listOf(Offset(-0.8f, -0.5f), Offset(0.6f, -0.7f), Offset(0.7f, 0.4f), Offset(-0.4f, 0.7f)), 0.02f, false),
    KingShard(0.14f, -0.20f, 0.92f, -0.72f, 260f, 0.12f, listOf(Offset(-0.5f, -0.8f), Offset(0.8f, -0.2f), Offset(0.5f, 0.7f), Offset(-0.6f, 0.4f)), 0.02f, true),
    // Upper torso / shoulders
    KingShard(-0.18f, -0.06f, -1.02f, -0.45f, -200f, 0.13f, listOf(Offset(-0.7f, -0.7f), Offset(0.7f, -0.4f), Offset(0.5f, 0.6f), Offset(-0.8f, 0.5f)), 0.04f, false),
    KingShard(-0.04f, -0.04f, -0.35f, -0.62f, 185f, 0.13f, listOf(Offset(-0.5f, -0.8f), Offset(0.6f, -0.6f), Offset(0.8f, 0.5f), Offset(-0.4f, 0.8f)), 0.05f, false),
    KingShard(0.08f, -0.05f, 0.38f, -0.58f, -195f, 0.12f, listOf(Offset(-0.6f, -0.6f), Offset(0.7f, -0.7f), Offset(0.5f, 0.7f), Offset(-0.5f, 0.6f)), 0.04f, false),
    KingShard(0.20f, -0.02f, 1.08f, -0.36f, 230f, 0.12f, listOf(Offset(-0.4f, -0.8f), Offset(0.8f, -0.4f), Offset(0.6f, 0.6f), Offset(-0.7f, 0.3f)), 0.05f, false),
    // Mid body
    KingShard(-0.12f, 0.10f, -0.72f, -0.25f, -165f, 0.13f, listOf(Offset(-0.8f, -0.4f), Offset(0.4f, -0.8f), Offset(0.8f, 0.4f), Offset(-0.3f, 0.8f)), 0.06f, false),
    KingShard(0.00f, 0.12f, 0.14f, -0.32f, 150f, 0.14f, listOf(Offset(-0.7f, -0.6f), Offset(0.7f, -0.5f), Offset(0.6f, 0.7f), Offset(-0.6f, 0.6f)), 0.07f, true),
    KingShard(0.14f, 0.12f, 0.76f, -0.20f, 195f, 0.13f, listOf(Offset(-0.5f, -0.7f), Offset(0.8f, -0.3f), Offset(0.4f, 0.8f), Offset(-0.7f, 0.5f)), 0.06f, false),
    // Base plinth crumble (slides slightly & tumbles down)
    KingShard(-0.22f, 0.25f, -0.68f, 0.05f, -135f, 0.12f, listOf(Offset(-0.9f, -0.4f), Offset(0.6f, -0.5f), Offset(0.7f, 0.5f), Offset(-0.8f, 0.5f)), 0.08f, false),
    KingShard(-0.08f, 0.28f, -0.28f, 0.08f, -95f, 0.13f, listOf(Offset(-0.7f, -0.5f), Offset(0.7f, -0.4f), Offset(0.8f, 0.5f), Offset(-0.6f, 0.5f)), 0.09f, false),
    KingShard(0.06f, 0.28f, 0.30f, 0.06f, 110f, 0.13f, listOf(Offset(-0.6f, -0.5f), Offset(0.8f, -0.4f), Offset(0.6f, 0.5f), Offset(-0.8f, 0.4f)), 0.09f, false),
    KingShard(0.22f, 0.26f, 0.72f, 0.04f, 140f, 0.12f, listOf(Offset(-0.7f, -0.4f), Offset(0.8f, -0.5f), Offset(0.7f, 0.5f), Offset(-0.6f, 0.5f)), 0.08f, false),
    KingShard(0.00f, 0.34f, -0.05f, 0.15f, 75f, 0.11f, listOf(Offset(-0.8f, -0.3f), Offset(0.8f, -0.3f), Offset(0.6f, 0.5f), Offset(-0.7f, 0.5f)), 0.11f, true)
)

private val CRUMBLE_MOTES: List<CrumbleMote> = List(24) { i ->
    val angle = (2.0 * PI * i / 24.0 + (i % 3) * 0.11).toFloat()
    CrumbleMote(
        angleRad = angle,
        speedCells = 0.75f + (i % 5) * 0.42f,
        driftYCells = -0.35f - (i % 4) * 0.18f,
        radiusFrac = 0.032f + (i % 3) * 0.018f,
        delay = (i % 6) * 0.035f,
        tone = i % 3
    )
}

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
    val boardStatus = remember(board) { board.evaluateStatus() }
    val isCheckmate = boardStatus == GameStatus.CHECKMATE_WHITE_WINS ||
        boardStatus == GameStatus.CHECKMATE_BLACK_WINS
    val inCheckSquare = remember(board) {
        if (board.isInCheck(board.sideToMove)) board.findKing(board.sideToMove) else null
    }
    val matedKingSquare = if (isCheckmate) inCheckSquare else null
    val winningKingSquare = remember(board, boardStatus) {
        when (boardStatus) {
            GameStatus.CHECKMATE_WHITE_WINS -> board.findKing(PieceColor.WHITE)
            GameStatus.CHECKMATE_BLACK_WINS -> board.findKing(PieceColor.BLACK)
            else -> null
        }
    }
    val legalTargets = remember(legalMoves) { legalMoves.map { it.to }.toSet() }

    val pulseTransition = rememberInfiniteTransition(label = "checkPulse")
    val checkAlpha by pulseTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "checkAlpha"
    )
    val matePulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "matePulse"
    )
    val winnerGlow by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "winnerGlow"
    )

    // Smooth 2.1s cinematic checkmate sequence (impact shake -> king cracks -> crumbles into shards -> dust settles)
    val mateProgress = remember { Animatable(0f) }
    LaunchedEffect(isCheckmate, board) {
        if (isCheckmate) {
            mateProgress.snapTo(0f)
            mateProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2100, easing = LinearEasing)
            )
        } else {
            mateProgress.snapTo(0f)
        }
    }

    // Tactile slide + lift animation for every moved piece (plus simultaneous rook animation on castling & capture ripple)
    val slideProgress = remember { Animatable(1f) }
    val impactProgress = remember { Animatable(1f) }
    LaunchedEffect(lastMove) {
        if (lastMove != null) {
            slideProgress.snapTo(0f)
            impactProgress.snapTo(0f)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 270, easing = FastOutSlowInEasing)
            )
            impactProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            slideProgress.snapTo(1f)
            impactProgress.snapTo(1f)
        }
    }

    // Crisp decaying micro-shake on checkmate impact (first ~24% of sequence)
    val shakeIntensity = if (isCheckmate && mateProgress.value in 0.01f..0.28f) {
        val k = 1f - ((mateProgress.value - 0.01f) / 0.27f)
        k * k
    } else 0f
    val shakeX = if (shakeIntensity > 0f) sin(mateProgress.value * 95f) * 14f * shakeIntensity else 0f
    val shakeY = if (shakeIntensity > 0f) cos(mateProgress.value * 115f) * 9f * shakeIntensity else 0f

    // Castling rook coordinates so both pieces slide smoothly together
    val castleRookMove: Pair<Square, Square>? = remember(lastMove) {
        when {
            lastMove == null -> null
            lastMove.isCastlingKingside -> Square(lastMove.from.row, 7) to Square(lastMove.from.row, 5)
            lastMove.isCastlingQueenside -> Square(lastMove.from.row, 0) to Square(lastMove.from.row, 3)
            else -> null
        }
    }

    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                translationX = shakeX
                translationY = shakeY
            }
            .clip(shape)
            .border(
                width = 1.5.dp,
                color = if (isCheckmate) Color(0xFFEF4444).copy(alpha = 0.72f) else tokens.borderTop,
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
            val mp = mateProgress.value

            // 1. Crisp flat board squares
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

                    if (lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                        drawRect(
                            color = theme.highlight.copy(alpha = if (isLight) 0.56f else 0.50f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }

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

                    // Subtle golden victory aura under the winning king on checkmate
                    if (isCheckmate && winningKingSquare == sq) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFBBF24).copy(alpha = 0.55f * winnerGlow * mp.coerceIn(0f, 1f)),
                                    Color(0xFF22C55E).copy(alpha = 0.24f * winnerGlow * mp.coerceIn(0f, 1f)),
                                    Color.Transparent
                                ),
                                center = topLeft + Offset(cellSize / 2f, cellSize / 2f),
                                radius = cellSize * 0.85f
                            ),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }
                }
            }

            // 2. Crisp coordinate labels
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

            // 3. Draw static pieces first, then animate moving piece(s) on top with arc lift & shadow
            var movingPieceData: Triple<com.example.chess.Piece, Offset, Float>? = null
            var movingRookData: Triple<com.example.chess.Piece, Offset, Float>? = null
            val matedKingPiece = matedKingSquare?.let { board.get(it) }

            for (br in 0..7) {
                for (bc in 0..7) {
                    val piece = board.get(br, bc) ?: continue
                    val sq = Square(br, bc)
                    val targetVr = if (flipped) 7 - br else br
                    val targetVc = if (flipped) 7 - bc else bc
                    val restOffset = Offset(targetVc * cellSize, targetVr * cellSize)

                    val isSlidingMain = lastMove != null && sq == lastMove.to && slideProgress.value < 1f
                    val isSlidingRook = castleRookMove != null && sq == castleRookMove.second && slideProgress.value < 1f

                    if (isSlidingMain && lastMove != null) {
                        val p = slideProgress.value
                        val fromVr = if (flipped) 7 - lastMove.from.row else lastMove.from.row
                        val fromVc = if (flipped) 7 - lastMove.from.col else lastMove.from.col
                        val lift = sin(p * PI).toFloat()
                        val ox = (fromVc + (targetVc - fromVc) * p) * cellSize
                        val oy = (fromVr + (targetVr - fromVr) * p) * cellSize - lift * cellSize * 0.16f
                        movingPieceData = Triple(piece, Offset(ox, oy), lift)
                        continue
                    }

                    if (isSlidingRook && castleRookMove != null) {
                        val p = slideProgress.value
                        val fromVr = if (flipped) 7 - castleRookMove.first.row else castleRookMove.first.row
                        val fromVc = if (flipped) 7 - castleRookMove.first.col else castleRookMove.first.col
                        val lift = sin(p * PI).toFloat() * 0.65f
                        val ox = (fromVc + (targetVc - fromVc) * p) * cellSize
                        val oy = (fromVr + (targetVr - fromVr) * p) * cellSize - lift * cellSize * 0.10f
                        movingRookData = Triple(piece, Offset(ox, oy), lift)
                        continue
                    }

                    // Mated king cracks & tilts before shattering into shards at mp >= 0.22
                    if (isCheckmate && sq == matedKingSquare) {
                        if (mp < 0.22f) {
                            val crackT = (mp / 0.22f).coerceIn(0f, 1f)
                            val wobble = sin(crackT * 42f) * 9f * crackT
                            val pivot = restOffset + Offset(cellSize * 0.5f, cellSize * 0.78f)
                            rotate(degrees = wobble, pivot = pivot) {
                                translate(left = restOffset.x, top = restOffset.y) {
                                    drawChessPiece(piece, cellSize, pieceCustomization)
                                }
                            }
                            drawKingCracks(restOffset, cellSize, crackT)
                        }
                        continue
                    }

                    translate(left = restOffset.x, top = restOffset.y) {
                        drawChessPiece(piece, cellSize, pieceCustomization)
                    }
                }
            }

            // Draw landing ripple / capture sparks right when a piece lands
            if (lastMove != null && impactProgress.value < 0.99f && !isCheckmate) {
                val ip = impactProgress.value
                val vr = if (flipped) 7 - lastMove.to.row else lastMove.to.row
                val vc = if (flipped) 7 - lastMove.to.col else lastMove.to.col
                val center = Offset((vc + 0.5f) * cellSize, (vr + 0.5f) * cellSize)
                val fade = (1f - ip).coerceIn(0f, 1f)
                if (lastMove.isCapture) {
                    drawCircle(
                        color = theme.accent.copy(alpha = 0.80f * fade),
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
                } else {
                    drawCircle(
                        color = theme.accent.copy(alpha = 0.45f * fade),
                        radius = cellSize * (0.22f + 0.30f * ip),
                        center = center,
                        style = Stroke(width = 3f * fade)
                    )
                }
            }

            // Draw airborne castling rook and main moving piece on top of all other pieces
            movingRookData?.let { (piece, offset, lift) ->
                drawLiftedPiece(piece, offset, cellSize, lift, pieceCustomization)
            }
            movingPieceData?.let { (piece, offset, lift) ->
                drawLiftedPiece(piece, offset, cellSize, lift, pieceCustomization)
            }

            // 4. Legal move indicators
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

            // 6. Full cinematic checkmate effects: spotlight, triple shockwave, crumbling king shards & billowing dust
            if (isCheckmate && matedKingSquare != null) {
                val vr = if (flipped) 7 - matedKingSquare.row else matedKingSquare.row
                val vc = if (flipped) 7 - matedKingSquare.col else matedKingSquare.col
                val center = Offset((vc + 0.5f) * cellSize, (vr + 0.5f) * cellSize)
                val dimAlpha = (mp / 0.35f).coerceIn(0f, 1f) * 0.38f

                // Spotlight vignette dimming non-mated squares
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = dimAlpha)
                        ),
                        center = center,
                        radius = cellSize * 3.8f
                    ),
                    size = size
                )

                // Crisp crimson lock-on frame on the mated king square
                drawRect(
                    color = Color(0xFFEF4444).copy(alpha = 0.92f),
                    topLeft = Offset(vc * cellSize + 2f, vr * cellSize + 2f),
                    size = Size(cellSize - 4f, cellSize - 4f),
                    style = Stroke(width = 4f)
                )

                // Breathing halo ring around fallen king square
                if (mp > 0.25f) {
                    drawCircle(
                        color = Color(0xFFEF4444).copy(alpha = 0.55f),
                        radius = cellSize * 0.44f * matePulse,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                }

                // Bright white-gold shatter flash at the exact moment the king breaks (mp 0.19..0.34)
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

                // Three staggered expanding shockwave rings radiating outward
                drawShockwaveRing(center, cellSize, mp, start = 0.16f, duration = 0.36f, maxRadius = 3.2f, color = Color.White, widthFrac = 0.08f)
                drawShockwaveRing(center, cellSize, mp, start = 0.20f, duration = 0.48f, maxRadius = 4.6f, color = Color(0xFFEF4444), widthFrac = 0.10f)
                drawShockwaveRing(center, cellSize, mp, start = 0.28f, duration = 0.52f, maxRadius = 4.0f, color = Color(0xFFFBBF24), widthFrac = 0.06f)

                // CRUMBLING KING SHARDS (physics gravity + rotation + user's exact piece tint!)
                if (mp >= 0.22f && matedKingPiece != null) {
                    val tint = pieceCustomization.tintFor(matedKingPiece.color)
                    val baseFill = tint.fill
                    val baseStroke = tint.stroke
                    val elapsed = ((mp - 0.22f) / 0.78f).coerceIn(0f, 1f)

                    for (shard in KING_SHARDS) {
                        val t = ((elapsed - shard.delay) / (1f - shard.delay)).coerceIn(0f, 1f)
                        if (t <= 0f) continue
                        val gravity = 2.65f
                        val sx = center.x + (shard.startX + shard.velX * t) * cellSize
                        val sy = center.y + (shard.startY + shard.velY * t + 0.5f * gravity * t * t) * cellSize
                        val alpha = (1f - (t - 0.62f).coerceAtLeast(0f) / 0.38f).coerceIn(0f, 1f)
                        val r = shard.sizeFrac * cellSize
                        val shardColor = if (shard.isAccent) Color(0xFFFBBF24).copy(alpha = alpha) else baseFill.copy(alpha = alpha)
                        val edgeColor = if (shard.isAccent) Color(0xFFEF4444).copy(alpha = alpha) else baseStroke.copy(alpha = alpha)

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

                    // 24 billowing dust, ember & gold motes radiating outward
                    for (mote in CRUMBLE_MOTES) {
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
        }
    }
}

private fun DrawScope.drawLiftedPiece(
    piece: com.example.chess.Piece,
    offset: Offset,
    cellSize: Float,
    lift: Float,
    customization: PieceCustomization
) {
    // Soft grounded shadow underneath airborne moving piece
    if (lift > 0.02f) {
        drawCircle(
            color = Color.Black.copy(alpha = 0.28f * lift),
            radius = cellSize * (0.30f + 0.06f * lift),
            center = Offset(offset.x + cellSize * 0.5f, offset.y + cellSize * (0.64f + 0.14f * lift))
        )
    }
    val pieceScale = 1f + 0.17f * lift
    val pivot = Offset(offset.x + cellSize * 0.5f, offset.y + cellSize * 0.5f)
    scale(scale = pieceScale, pivot = pivot) {
        translate(left = offset.x, top = offset.y) {
            drawChessPiece(piece, cellSize, customization)
        }
    }
}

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

private fun DrawScope.drawShockwaveRing(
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
