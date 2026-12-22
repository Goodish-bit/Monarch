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
                    color = Color(0xFF3E2723).copy(alpha = if (i % 4 == 0) 0.12f else 0.06f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y + sin(i * 0.9f) * 3f),
                    strokeWidth = 1.6f
                )
            }
        }
        BoardTexture.MARBLE -> {
            for (i in 0 until 10) {
                val sx = (i * size.width / 8f) - size.width * 0.1f
                drawLine(
                    color = Color.White.copy(alpha = 0.09f),
                    start = Offset(sx, 0f),
                    end = Offset(sx + size.width * 0.35f, size.height),
                    strokeWidth = 2.4f + (i % 3) * 1.2f
                )
            }
        }
        BoardTexture.CYBER_GRID -> {
            for (i in 1..7) {
                val pos = i * cellSize
                drawLine(Color(0xFF22D3EE).copy(alpha = 0.22f), Offset(pos, 0f), Offset(pos, size.height), strokeWidth = 1.4f)
                drawLine(Color(0xFF22D3EE).copy(alpha = 0.22f), Offset(0f, pos), Offset(size.width, pos), strokeWidth = 1.4f)
            }
            drawRect(Color(0xFF22D3EE).copy(alpha = 0.28f), Offset.Zero, size, style = Stroke(width = 3f))
        }
        BoardTexture.BRUSHED_STEEL -> {
            for (i in 0 until 36) {
                val y = (size.height / 36f) * i
                drawLine(
                    color = if (i % 2 == 0) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.07f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.2f
                )
            }
        }
        BoardTexture.CARBON_FIBER -> {
            val step = (cellSize / 4f).coerceAtLeast(8f)
            var y = 0f
            var row = 0
            while (y < size.height) {
                var x = if (row % 2 == 0) 0f else step * 0.5f
                while (x < size.width) {
                    drawRect(Color.Black.copy(alpha = 0.12f), Offset(x, y), Size(step * 0.48f, step * 0.48f))
                    x += step
                }
                y += step * 0.65f
                row++
            }
        }
        BoardTexture.LINEN_WEAVE -> {
            val step = (cellSize / 5f).coerceAtLeast(6f)
            var p = 0f
            while (p < size.width) {
                drawLine(Color.White.copy(alpha = 0.055f), Offset(p, 0f), Offset(p, size.height), strokeWidth = 1f)
                drawLine(Color.Black.copy(alpha = 0.055f), Offset(0f, p), Offset(size.width, p), strokeWidth = 1f)
                p += step
            }
        }
        BoardTexture.SLATE_STONE -> {
            for (i in 0 until 18) {
                val x = (((i * 67) % 100) / 100f) * size.width
                val y = (((i * 43) % 100) / 100f) * size.height
                drawLine(
                    color = Color.Black.copy(alpha = 0.10f),
                    start = Offset(x, y),
                    end = Offset(x + 28f, y + ((i % 5) - 2) * 8f),
                    strokeWidth = 1.8f
                )
            }
        }
        BoardTexture.TERRAZZO -> {
            val chips = listOf(Color(0xFFFBBF24), Color(0xFF34D399), Color(0xFFF472B6), Color.White)
            for (i in 0 until 32) {
                val cx = (((i * 79 + 13) % 97) / 97f) * size.width
                val cy = (((i * 53 + 29) % 97) / 97f) * size.height
                drawCircle(chips[i % chips.size].copy(alpha = 0.14f), radius = 2.5f + (i % 4), center = Offset(cx, cy))
            }
        }
        BoardTexture.GALAXY_DUST -> {
            for (i in 0 until 36) {
                val gx = (((i * 83 + 7) % 100) / 100f) * size.width
                val gy = (((i * 47 + 19) % 100) / 100f) * size.height
                val col = if (i % 3 == 0) Color(0xFFA78BFA) else if (i % 3 == 1) Color(0xFF38BDF8) else Color.White
                drawCircle(col.copy(alpha = 0.16f), radius = 1.5f + (i % 3), center = Offset(gx, gy))
            }
        }
        BoardTexture.PARCHMENT -> {
            drawRect(Color(0xFFF59E0B).copy(alpha = 0.06f), Offset.Zero, size)
            for (i in 0 until 14) {
                val y = (size.height / 14f) * i
                drawLine(Color(0xFF78350F).copy(alpha = 0.06f), Offset(0f, y), Offset(size.width, y + cos(i * 1.1f) * 2f), strokeWidth = 1.2f)
            }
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

/**
 * Returns control tension per square: +1 = controlled by White only, -1 = Black only, 0 = neutral.
 */
fun computeSquareHeatMap(board: ChessBoard): Map<Square, Int> {
    val map = HashMap<Square, Int>(64)
    for (r in 0..7) {
        for (c in 0..7) {
            val sq = Square(r, c)
            val w = board.isSquareAttacked(sq, PieceColor.WHITE)
            val b = board.isSquareAttacked(sq, PieceColor.BLACK)
            val v = (if (w) 1 else 0) - (if (b) 1 else 0)
            if (v != 0) map[sq] = v
        }
    }
    return map
}
