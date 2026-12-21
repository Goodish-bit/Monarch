package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.ChessBoard
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BoardAtmosphereOverlay(
    atmosphere: BoardAtmosphere,
    modifier: Modifier = Modifier
) {
    if (atmosphere == BoardAtmosphere.NONE) return

    val infinite = rememberInfiniteTransition(label = "boardAtmosphere")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (atmosphere == BoardAtmosphere.RAIN) 2400 else 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "atmospherePhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (atmosphere) {
            BoardAtmosphere.STARFIELD -> {
                for (i in 0 until 26) {
                    val sx = (((i * 73) % 100) / 100f) * w
                    val sy = (((i * 41) % 100) / 100f) * h
                    val twinkle = (0.25f + 0.75f * ((sin((phase * 2f * PI + i * 1.1).toDouble()).toFloat() + 1f) * 0.5f))
                    drawCircle(
                        color = (if (i % 3 == 0) Color(0xFFBAE6FD) else Color.White).copy(alpha = 0.45f * twinkle),
                        radius = (1.5f + (i % 3) * 1.1f),
                        center = Offset(sx, sy)
                    )
                }
            }
            BoardAtmosphere.SAKURA -> {
                for (i in 0 until 14) {
                    val baseX = ((i * 59) % 100) / 100f
                    val progress = (phase + i * 0.13f) % 1f
                    val px = (baseX + sin(progress * 2f * PI + i).toFloat() * 0.08f) * w
                    val py = progress * (h + 24f) - 12f
                    rotate(degrees = progress * 360f + i * 25f, pivot = Offset(px, py)) {
                        drawOval(
                            color = Color(0xFFF9A8D4).copy(alpha = 0.58f),
                            topLeft = Offset(px - 6f, py - 3.5f),
                            size = Size(12f, 7f)
                        )
                    }
                }
            }
            BoardAtmosphere.EMBERS -> {
                for (i in 0 until 18) {
                    val baseX = ((i * 67) % 100) / 100f
                    val progress = (phase + i * 0.19f) % 1f
                    val px = (baseX + sin(progress * 3f * PI + i * 0.8f).toFloat() * 0.05f) * w
                    val py = h - progress * (h + 20f) + 10f
                    val fade = sin(progress * PI).toFloat()
                    drawCircle(
                        color = (if (i % 2 == 0) Color(0xFFFB923C) else Color(0xFFFEF08A)).copy(alpha = 0.65f * fade),
                        radius = 2f + (i % 3) * 1.2f,
                        center = Offset(px, py)
                    )
                }
            }
            BoardAtmosphere.RAIN -> {
                for (i in 0 until 24) {
                    val startX = (((i * 43) % 100) / 100f) * w
                    val progress = (phase + i * 0.21f) % 1f
                    val rx = startX - progress * 22f
                    val ry = progress * h
                    drawLine(
                        color = Color(0xFF93C5FD).copy(alpha = 0.28f),
                        start = Offset(rx, ry - 18f),
                        end = Offset(rx - 5f, ry),
                        strokeWidth = 1.6f,
                        cap = StrokeCap.Round
                    )
                }
            }
            BoardAtmosphere.NONE -> Unit
        }
    }
}

fun DrawScope.drawBoardTexture(texture: BoardTexture, cellSize: Float) {
    when (texture) {
        BoardTexture.NONE -> Unit
        BoardTexture.WOOD_GRAIN -> {
            val lines = 28
            for (i in 0 until lines) {
                val y = (size.height / lines) * i + ((i % 3) * 1.5f)
                drawLine(
                    color = Color(0xFF3E2723).copy(alpha = if (i % 4 == 0) 0.11f else 0.06f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y + sin(i * 0.9f) * 3f),
                    strokeWidth = 1.6f
                )
            }
        }
        BoardTexture.MARBLE -> {
            for (i in 0 until 9) {
                val sx = (i * size.width / 8f) - size.width * 0.1f
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(sx, 0f),
                    end = Offset(sx + size.width * 0.35f, size.height),
                    strokeWidth = 2.4f + (i % 3) * 1.2f
                )
            }
        }
        BoardTexture.CYBER_GRID -> {
            for (i in 1..7) {
                val pos = i * cellSize
                drawLine(
                    color = Color(0xFF22D3EE).copy(alpha = 0.20f),
                    start = Offset(pos, 0f),
                    end = Offset(pos, size.height),
                    strokeWidth = 1.4f
                )
                drawLine(
                    color = Color(0xFF22D3EE).copy(alpha = 0.20f),
                    start = Offset(0f, pos),
                    end = Offset(size.width, pos),
                    strokeWidth = 1.4f
                )
            }
            drawRect(
                color = Color(0xFF22D3EE).copy(alpha = 0.28f),
                topLeft = Offset.Zero,
                size = size,
                style = Stroke(width = 3f)
            )
        }
    }
}

/**
 * Computes squares containing non-king pieces for [side] that are currently attacked by the opponent.
 */
fun computeThreatSquares(board: ChessBoard, side: PieceColor = board.sideToMove): Set<Square> {
    val threats = mutableSetOf<Square>()
    val enemy = side.opposite()
    for (r in 0..7) {
        for (c in 0..7) {
            val sq = Square(r, c)
            val piece = board.get(sq) ?: continue
            if (piece.color != side || piece.type == PieceType.KING) continue
            if (board.isSquareAttacked(sq, enemy)) {
                threats.add(sq)
            }
        }
    }
    return threats
}
