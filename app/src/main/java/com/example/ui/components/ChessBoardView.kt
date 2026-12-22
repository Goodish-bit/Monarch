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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.GameStatus
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceStyle
import com.example.chess.PromotionEffect
import com.example.chess.Square
import com.example.ui.theme.LocalGlassTokens
import kotlin.math.PI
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
    checkmateEffect: CheckmateEffect = CheckmateEffect.SLOW_TIME,
    captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    promotionEffect: PromotionEffect = PromotionEffect.ASCENSION_HALO,
    atmosphere: BoardAtmosphere = BoardAtmosphere.NONE,
    boardTexture: BoardTexture = BoardTexture.NONE,
    visualSettings: BoardVisualSettings = BoardVisualSettings(),
    premove: Pair<Square, Square>? = null,
    bestMoveArrow: ChessMove? = null,
    hintMoveArrow: ChessMove? = null,
    userArrows: List<Pair<Square, Square>> = emptyList(),
    flipped: Boolean = false,
    interactive: Boolean = true,
    previewReplayKey: Int = 0,
    onSquareTap: (Square) -> Unit = {},
    onDragMove: ((Square, Square) -> Unit)? = null,
    onDrawArrow: ((Square, Square) -> Unit)? = null,
    arrowDrawMode: Boolean = false,
    moveTrailsEnabled: Boolean = false,
    pieceGlowAuras: Boolean = false,
    fogVisibleSquares: Set<Square>? = null,
    customLightSquare: Color? = null,
    customDarkSquare: Color? = null,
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
    val threatSquares = remember(board, visualSettings.threatVision) {
        if (visualSettings.threatVision) computeThreatSquares(board) else emptySet()
    }
    val heatMap = remember(board, visualSettings.showAttackHeatmap) {
        if (visualSettings.showAttackHeatmap) computeSquareHeatMap(board) else emptyMap()
    }
    val resolvedLight = customLightSquare ?: theme.lightSquare
    val resolvedDark = customDarkSquare ?: theme.darkSquare
    val speedFactor = (visualSettings.animSpeedPct / 100f).coerceIn(0.5f, 1.5f)
    val pieceScaleFactor = (visualSettings.pieceScalePct / 100f).coerceIn(0.8f, 1.1f)

    // Physical drag-and-drop & planning arrow transient states
    var dragFromSquare by remember { mutableStateOf<Square?>(null) }
    var dragCurrentOffset by remember { mutableStateOf<Offset?>(null) }
    var dragHoverSquare by remember { mutableStateOf<Square?>(null) }
    var dragPiece by remember { mutableStateOf<Piece?>(null) }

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
    val alienPhase = if (pieceCustomization.style == PieceStyle.WITTY_ALIEN) {
        val alienTransition = rememberInfiniteTransition(label = "alienLife")
        val phase by alienTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
            label = "alienPhase"
        )
        phase
    } else {
        0f
    }

    // Cinematic checkmate timeline driven by selected CheckmateEffect
    val mateProgress = remember { Animatable(0f) }
    LaunchedEffect(isCheckmate, board, checkmateEffect, previewReplayKey) {
        if (isCheckmate) {
            mateProgress.snapTo(0f)
            mateProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = checkmateEffect.durationMs, easing = LinearEasing)
            )
        } else {
            mateProgress.snapTo(0f)
        }
    }

    // Lifted move animation; on SLOW_TIME checkmate, the winning move itself enters bullet-time!
    val slideProgress = remember { Animatable(1f) }
    val impactProgress = remember { Animatable(1f) }
    val promotionProgress = remember { Animatable(1f) }
    LaunchedEffect(lastMove, isCheckmate, checkmateEffect, promotionEffect) {
        if (lastMove != null) {
            slideProgress.snapTo(0f)
            impactProgress.snapTo(0f)
            if (lastMove.promotion != null && !isCheckmate) promotionProgress.snapTo(0f) else promotionProgress.snapTo(1f)
            val isSlowMateMove = isCheckmate && checkmateEffect == CheckmateEffect.SLOW_TIME
            val baseSlide = if (isSlowMateMove) 1050 else 250
            val slideDuration = (baseSlide * speedFactor).toInt().coerceIn(90, 1400)
            slideProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = slideDuration, easing = FastOutSlowInEasing)
            )
            if (lastMove.promotion != null && !isCheckmate) {
                promotionProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = (860 * speedFactor).toInt().coerceIn(360, 1200), easing = FastOutSlowInEasing)
                )
            } else {
                impactProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = ((if (isSlowMateMove) 600 else 340) * speedFactor).toInt(), easing = FastOutSlowInEasing)
                )
            }
        } else {
            slideProgress.snapTo(1f)
            impactProgress.snapTo(1f)
            promotionProgress.snapTo(1f)
        }
    }

    val shakeOffset = if (isCheckmate) checkmateShakeOffset(checkmateEffect, mateProgress.value) else Offset.Zero

    val castleRookMove: Pair<Square, Square>? = remember(lastMove) {
        when {
            lastMove == null -> null
            lastMove.isCastlingKingside -> Square(lastMove.from.row, 7) to Square(lastMove.from.row, 5)
            lastMove.isCastlingQueenside -> Square(lastMove.from.row, 0) to Square(lastMove.from.row, 3)
            else -> null
        }
    }

    val shape = RoundedCornerShape(visualSettings.boardCornerRadiusDp.dp)
    val frameWidth = when (visualSettings.boardFrameStyle) {
        com.example.chess.BoardFrameStyle.NONE -> 0.dp
        com.example.chess.BoardFrameStyle.SUBTLE -> 1.5.dp
        com.example.chess.BoardFrameStyle.TOURNAMENT -> 4.dp
        com.example.chess.BoardFrameStyle.NEON_EDGE -> 2.5.dp
    }
    val frameColor = when {
        isCheckmate -> checkmateEffect.accentColor.copy(alpha = 0.85f)
        visualSettings.boardFrameStyle == com.example.chess.BoardFrameStyle.NEON_EDGE -> theme.accent
        visualSettings.boardFrameStyle == com.example.chess.BoardFrameStyle.TOURNAMENT -> resolvedDark
        visualSettings.boardFrameStyle == com.example.chess.BoardFrameStyle.NONE -> Color.Transparent
        else -> tokens.borderTop
    }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                translationX = shakeOffset.x
                translationY = shakeOffset.y
            }
            .clip(shape)
            .border(
                width = frameWidth,
                color = frameColor,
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
                .pointerInput(flipped, interactive, board, visualSettings.dragToMove, arrowDrawMode, onDragMove, onDrawArrow) {
                    if (!interactive) return@pointerInput
                    val canDragPieces = visualSettings.dragToMove && onDragMove != null
                    val canDrawArrows = arrowDrawMode && onDrawArrow != null
                    if (!canDragPieces && !canDrawArrows) return@pointerInput

                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val cell = size.width / 8f
                            val vc = (startOffset.x / cell).toInt().coerceIn(0, 7)
                            val vr = (startOffset.y / cell).toInt().coerceIn(0, 7)
                            val sq = Square(if (flipped) 7 - vr else vr, if (flipped) 7 - vc else vc)
                            if (canDrawArrows) {
                                dragFromSquare = sq
                                dragCurrentOffset = startOffset
                                dragHoverSquare = sq
                                dragPiece = null
                            } else {
                                val p = board.get(sq)
                                if (p != null) {
                                    dragFromSquare = sq
                                    dragCurrentOffset = startOffset
                                    dragHoverSquare = sq
                                    dragPiece = p
                                }
                            }
                        },
                        onDrag = { change, _ ->
                            val pos = change.position
                            val cell = size.width / 8f
                            val vc = (pos.x / cell).toInt().coerceIn(0, 7)
                            val vr = (pos.y / cell).toInt().coerceIn(0, 7)
                            val sq = Square(if (flipped) 7 - vr else vr, if (flipped) 7 - vc else vc)
                            if (dragFromSquare != null) {
                                change.consume()
                                dragCurrentOffset = pos
                                dragHoverSquare = sq
                            }
                        },
                        onDragEnd = {
                            val from = dragFromSquare
                            val to = dragHoverSquare
                            if (from != null && to != null && from != to) {
                                if (canDrawArrows) {
                                    onDrawArrow?.invoke(from, to)
                                } else {
                                    onDragMove?.invoke(from, to)
                                }
                            }
                            dragFromSquare = null
                            dragCurrentOffset = null
                            dragHoverSquare = null
                            dragPiece = null
                        },
                        onDragCancel = {
                            dragFromSquare = null
                            dragCurrentOffset = null
                            dragHoverSquare = null
                            dragPiece = null
                        }
                    )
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
                    val baseColor = if (isLight) resolvedLight else resolvedDark
                    val topLeft = Offset(vc * cellSize, vr * cellSize)

                    drawRect(
                        color = baseColor,
                        topLeft = topLeft,
                        size = Size(cellSize, cellSize)
                    )

                    val heat = heatMap[sq] ?: 0
                    if (heat != 0) {
                        drawRect(
                            color = if (heat > 0) Color(0xFF34D399).copy(alpha = 0.22f) else Color(0xFFF43F5E).copy(alpha = 0.22f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }

                    if (visualSettings.showLastMove && lastMove != null && (sq == lastMove.from || sq == lastMove.to)) {
                        drawRect(
                            color = theme.highlight.copy(alpha = if (isLight) 0.56f else 0.50f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                    }

                    if (premove != null && (sq == premove.first || sq == premove.second)) {
                        drawRect(
                            color = Color(0xFFA78BFA).copy(alpha = 0.42f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                        drawRect(
                            color = Color(0xFFC4B5FD),
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellSize - 4f, cellSize - 4f),
                            style = Stroke(width = 3.5f)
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

                    if (dragHoverSquare == sq && dragFromSquare != null && !arrowDrawMode) {
                        drawRect(
                            color = theme.accent.copy(alpha = 0.32f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                        drawRect(
                            color = Color.White.copy(alpha = 0.72f),
                            topLeft = topLeft + Offset(3f, 3f),
                            size = Size(cellSize - 6f, cellSize - 6f),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Threat Vision warning outline on pieces currently attacked by opponent
                    if (sq in threatSquares && sq != inCheckSquare) {
                        drawRect(
                            color = Color(0xFFF59E0B).copy(alpha = 0.30f),
                            topLeft = topLeft,
                            size = Size(cellSize, cellSize)
                        )
                        drawRect(
                            color = Color(0xFFF59E0B).copy(alpha = 0.80f),
                            topLeft = topLeft + Offset(2f, 2f),
                            size = Size(cellSize - 4f, cellSize - 4f),
                            style = Stroke(width = 2.6f)
                        )
                    }

                    // Pulsing check highlight
                    if (inCheckSquare == sq) {
                        val pulseColor = if (isCheckmate) checkmateEffect.accentColor else Color(0xFFEF4444)
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    pulseColor.copy(alpha = checkAlpha),
                                    pulseColor.copy(alpha = checkAlpha * 0.22f),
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

            // 1b. Optional subtle board surface texture (Wood Grain, Marble veins, Cyber Grid)
            drawBoardTexture(boardTexture, cellSize)

            // 2. Crisp coordinate labels (uses resolved custom colors for guaranteed contrast)
            if (visualSettings.showCoordinates) {
                val textPaint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    textSize = cellSize * 0.20f
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
                }
                for (i in 0..7) {
                    val br = if (flipped) 7 - i else i
                    val isLightRank = (br + (if (flipped) 7 else 0)) % 2 == 0
                    textPaint.color = (if (isLightRank) resolvedDark else resolvedLight).copy(alpha = 0.90f).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        (8 - br).toString(),
                        cellSize * 0.08f,
                        i * cellSize + cellSize * 0.24f,
                        textPaint
                    )

                    val bc = if (flipped) 7 - i else i
                    val isLightFile = ((if (flipped) 0 else 7) + bc) % 2 == 0
                    textPaint.color = (if (isLightFile) resolvedDark else resolvedLight).copy(alpha = 0.90f).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(
                        ('a' + bc).toString(),
                        (i + 1) * cellSize - cellSize * 0.21f,
                        8 * cellSize - cellSize * 0.09f,
                        textPaint
                    )
                }
            }

            // 3. Draw static pieces & animated mated king; lift moving pieces on top
            var movingPieceData: Triple<Piece, Offset, Float>? = null
            var movingRookData: Triple<Piece, Offset, Float>? = null
            val matedKingPiece = matedKingSquare?.let { board.get(it) }

            for (br in 0..7) {
                for (bc in 0..7) {
                    val piece = board.get(br, bc) ?: continue
                    val sq = Square(br, bc)
                    // Fog of War hides enemy pieces outside the viewer's vision
                    if (fogVisibleSquares != null && sq !in fogVisibleSquares) continue
                    if (!arrowDrawMode && dragFromSquare == sq && dragPiece != null) continue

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

                    if (visualSettings.blindfoldMode && !isCheckmate) {
                        // Subtle piece-occupied marker for blindfold calculation practice
                        drawCircle(
                            color = (if (piece.color == PieceColor.WHITE) Color.White else Color.Black).copy(alpha = 0.22f),
                            radius = cellSize * 0.12f,
                            center = restOffset + Offset(cellSize * 0.5f, cellSize * 0.5f)
                        )
                        continue
                    }

                    // Optional rarity glow auras under King and Queen
                    if (pieceGlowAuras && (piece.type == com.example.chess.PieceType.KING || piece.type == com.example.chess.PieceType.QUEEN)) {
                        val auraColor = if (piece.type == com.example.chess.PieceType.KING) Color(0xFFFBBF24) else Color(0xFFA78BFA)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(auraColor.copy(alpha = 0.34f * winnerGlow), Color.Transparent),
                                center = restOffset + Offset(cellSize * 0.5f, cellSize * 0.58f),
                                radius = cellSize * 0.56f
                            ),
                            radius = cellSize * 0.56f,
                            center = restOffset + Offset(cellSize * 0.5f, cellSize * 0.58f)
                        )
                    }

                    if (isCheckmate && sq == matedKingSquare) {
                        drawMatedKingWithEffect(
                            piece = piece,
                            topLeft = restOffset,
                            cellSize = cellSize,
                            effect = checkmateEffect,
                            mp = mp,
                            customization = pieceCustomization
                        )
                        continue
                    }

                    val pivot = restOffset + Offset(cellSize * 0.5f, cellSize * 0.5f)
                    scale(scale = pieceScaleFactor, pivot = pivot) {
                        translate(left = restOffset.x, top = restOffset.y) {
                            drawChessPiece(piece, cellSize, pieceCustomization, alienPhase)
                        }
                    }
                }
            }

            // Fog of War shrouds hidden squares
            if (fogVisibleSquares != null) {
                for (vr in 0..7) {
                    for (vc in 0..7) {
                        val br = if (flipped) 7 - vr else vr
                        val bc = if (flipped) 7 - vc else vc
                        val sq = Square(br, bc)
                        if (sq !in fogVisibleSquares) {
                            drawRect(
                                color = Color(0xE807090F),
                                topLeft = Offset(vc * cellSize, vr * cellSize),
                                size = Size(cellSize, cellSize)
                            )
                        }
                    }
                }
            }

            // Glowing move ribbon trail on normal moves when enabled
            if (moveTrailsEnabled && lastMove != null && slideProgress.value < 1f && !isCheckmate) {
                val p = slideProgress.value
                val fromVr = if (flipped) 7 - lastMove.from.row else lastMove.from.row
                val fromVc = if (flipped) 7 - lastMove.from.col else lastMove.from.col
                val toVr = if (flipped) 7 - lastMove.to.row else lastMove.to.row
                val toVc = if (flipped) 7 - lastMove.to.col else lastMove.to.col
                val startC = Offset((fromVc + 0.5f) * cellSize, (fromVr + 0.5f) * cellSize)
                val currC = Offset((fromVc + (toVc - fromVc) * p + 0.5f) * cellSize, (fromVr + (toVr - fromVr) * p + 0.5f) * cellSize)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, theme.accent.copy(alpha = 0.55f), Color.White.copy(alpha = 0.72f)),
                        start = startC,
                        end = currC
                    ),
                    start = startC,
                    end = currC,
                    strokeWidth = cellSize * 0.20f * (1f - p * 0.3f),
                    cap = StrokeCap.Round
                )
            }

            // Slow-motion cyan trail behind the winning piece during SLOW_TIME checkmate
            if (isCheckmate && checkmateEffect == CheckmateEffect.SLOW_TIME && lastMove != null && slideProgress.value < 1f) {
                val p = slideProgress.value
                val fromVr = if (flipped) 7 - lastMove.from.row else lastMove.from.row
                val fromVc = if (flipped) 7 - lastMove.from.col else lastMove.from.col
                val toVr = if (flipped) 7 - lastMove.to.row else lastMove.to.row
                val toVc = if (flipped) 7 - lastMove.to.col else lastMove.to.col
                val startC = Offset((fromVc + 0.5f) * cellSize, (fromVr + 0.5f) * cellSize)
                val currC = Offset((fromVc + (toVc - fromVc) * p + 0.5f) * cellSize, (fromVr + (toVr - fromVr) * p + 0.5f) * cellSize)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color(0xFF38BDF8).copy(alpha = 0.65f), Color.White.copy(alpha = 0.85f)),
                        start = startC,
                        end = currC
                    ),
                    start = startC,
                    end = currC,
                    strokeWidth = cellSize * 0.24f * (1f - p * 0.35f),
                    cap = StrokeCap.Round
                )
            }

            // Landing ripple / capture sparks / promotion effect
            if (lastMove != null && !isCheckmate) {
                val vr = if (flipped) 7 - lastMove.to.row else lastMove.to.row
                val vc = if (flipped) 7 - lastMove.to.col else lastMove.to.col
                val center = Offset((vc + 0.5f) * cellSize, (vr + 0.5f) * cellSize)
                if (lastMove.promotion != null && promotionProgress.value < 0.99f) {
                    drawPromotionEffect(
                        effect = promotionEffect,
                        center = center,
                        cellSize = cellSize,
                        progress = promotionProgress.value
                    )
                } else if (impactProgress.value < 0.99f) {
                    val ip = impactProgress.value
                    val fade = (1f - ip).coerceIn(0f, 1f)
                    if (lastMove.isCapture) {
                        drawCaptureEffect(
                            effect = captureEffect,
                            center = center,
                            cellSize = cellSize,
                            progress = ip,
                            accentFallback = theme.accent
                        )
                    } else {
                        drawCircle(
                            color = theme.accent.copy(alpha = 0.45f * fade),
                            radius = cellSize * (0.22f + 0.30f * ip),
                            center = center,
                            style = Stroke(width = 3f * fade)
                        )
                    }
                }
            }

            // Draw airborne castling rook and main moving piece on top of all other pieces
            if (!visualSettings.blindfoldMode || isCheckmate) {
                movingRookData?.let { (piece, offset, lift) ->
                    drawLiftedPiece(piece, offset, cellSize, lift, pieceCustomization, alienPhase)
                }
                movingPieceData?.let { (piece, offset, lift) ->
                    drawLiftedPiece(piece, offset, cellSize, lift, pieceCustomization, alienPhase)
                }
            }

            // 4. Legal move indicators
            if (visualSettings.showLegalDots) {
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
            }

            // 5. Planning arrows, analysis best move, hint & premove arrows
            userArrows.forEach { (from, to) ->
                drawMoveArrow(ChessMove(from, to), cellSize, flipped, Color(0xCCF59E0B))
            }
            if (arrowDrawMode && dragFromSquare != null && dragHoverSquare != null && dragFromSquare != dragHoverSquare) {
                drawMoveArrow(ChessMove(dragFromSquare!!, dragHoverSquare!!), cellSize, flipped, Color(0xAAFBBF24))
            }
            premove?.let { (from, to) ->
                drawMoveArrow(ChessMove(from, to), cellSize, flipped, Color(0xCCA78BFA))
            }
            bestMoveArrow?.let { move ->
                drawMoveArrow(move, cellSize, flipped, Color(0xDD22C55E))
            }
            hintMoveArrow?.let { move ->
                drawMoveArrow(move, cellSize, flipped, Color(0xE6FBBF24))
            }

            // 5b. Active finger drag-and-drop lifted ghost piece
            val activeDragPiece = dragPiece
            val activeDragPos = dragCurrentOffset
            if (!arrowDrawMode && activeDragPiece != null && activeDragPos != null && !visualSettings.blindfoldMode) {
                drawLiftedPiece(
                    piece = activeDragPiece,
                    offset = Offset(activeDragPos.x - cellSize * 0.5f, activeDragPos.y - cellSize * 0.72f),
                    cellSize = cellSize,
                    lift = 1.0f,
                    customization = pieceCustomization,
                    animPhase = alienPhase
                )
            }

            // 6. Selected checkmate finisher overlay (All 12 finishers!)
            if (isCheckmate && matedKingSquare != null) {
                val vr = if (flipped) 7 - matedKingSquare.row else matedKingSquare.row
                val vc = if (flipped) 7 - matedKingSquare.col else matedKingSquare.col
                val topLeft = Offset(vc * cellSize, vr * cellSize)
                val center = topLeft + Offset(cellSize * 0.5f, cellSize * 0.5f)
                drawCheckmateOverlay(
                    effect = checkmateEffect,
                    center = center,
                    topLeft = topLeft,
                    cellSize = cellSize,
                    matedKingPiece = matedKingPiece,
                    mp = mp,
                    matePulse = matePulse,
                    pieceCustomization = pieceCustomization
                )
            }
        }

        // Subtle live atmosphere particle layer (Starfield, Sakura, Embers, Rain)
        if (atmosphere != BoardAtmosphere.NONE) {
            BoardAtmosphereOverlay(
                atmosphere = atmosphere,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun DrawScope.drawLiftedPiece(
    piece: Piece,
    offset: Offset,
    cellSize: Float,
    lift: Float,
    customization: PieceCustomization,
    animPhase: Float = 0f
) {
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
            drawChessPiece(piece, cellSize, customization, animPhase)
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
