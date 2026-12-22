package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.chess.BoardTheme
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessMove
import com.example.chess.GameReviewSummary
import com.example.chess.MistakeDrill
import com.example.chess.MoveQuality
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.Square
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens

@Composable
fun GameReviewCard(
    review: GameReviewSummary?,
    isComputing: Boolean,
    onRetryMistakes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassTokens.current
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Game Review", style = MaterialTheme.typography.titleLarge)
                }
                if (review != null) {
                    GlassBadge(text = "${review.playerAccuracy}% ACC", color = MaterialTheme.colorScheme.primary)
                }
            }

            if (isComputing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("Grading moves & building accuracy curve…", style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                }
            } else if (review != null) {
                // White vs Black accuracy pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccuracyPill("WHITE", review.whiteAccuracy, Modifier.weight(1f))
                    AccuracyPill("BLACK", review.blackAccuracy, Modifier.weight(1f))
                }

                // Opening / Middlegame / Endgame breakdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccuracyPill("OPENING", review.phaseAccuracy.opening, Modifier.weight(1f))
                    AccuracyPill("MIDDLE", review.phaseAccuracy.middlegame, Modifier.weight(1f))
                    AccuracyPill("ENDGAME", review.phaseAccuracy.endgame, Modifier.weight(1f))
                }

                // Eval advantage sparkline
                if (review.evalCurve.size >= 2) {
                    EvalSparkline(
                        points = review.evalCurve,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    )
                }

                // Move grade counts
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MoveQuality.entries) { q ->
                        val count = review.gradeCounts[q] ?: 0
                        val c = Color(q.colorHex)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.copy(alpha = 0.14f))
                                .border(1.dp, c.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(q.badge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = c)
                            Text("${q.label} $count", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                if (review.mistakeDrills.isNotEmpty()) {
                    Button(
                        onClick = onRetryMistakes,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("retry_mistakes_button")
                    ) {
                        Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Retry Mistakes (${review.mistakeDrills.size})")
                    }
                }
            }
        }
    }
}

@Composable
private fun AccuracyPill(label: String, accuracy: Int, modifier: Modifier = Modifier) {
    val glass = LocalGlassTokens.current
    val tone = when {
        accuracy >= 85 -> Color(0xFF34D399)
        accuracy >= 70 -> Color(0xFFFBBF24)
        else -> Color(0xFFF87171)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, glass.borderBottom, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
        Text(
            text = "$accuracy%",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
            color = tone
        )
    }
}

@Composable
private fun EvalSparkline(points: List<Float>, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A0A0C))
    ) {
        val midY = size.height / 2f
        drawLine(
            color = Color.White.copy(alpha = 0.16f),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.5f
        )
        if (points.size < 2) return@Canvas
        val dx = size.width / (points.size - 1).coerceAtLeast(1)
        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { idx, v ->
            val x = idx * dx
            val y = midY - v.coerceIn(-1f, 1f) * (size.height * 0.42f)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, midY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, midY)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(primary.copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = size.height
            )
        )
        drawPath(
            path = linePath,
            color = primary,
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun MistakeDrillDialog(
    drills: List<MistakeDrill>,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    checkmateEffect: CheckmateEffect,
    captureEffect: CaptureEffect,
    onMoveSound: (Boolean) -> Unit,
    onWrongSound: () -> Unit,
    onDismiss: () -> Unit
) {
    if (drills.isEmpty()) return
    val glass = LocalGlassTokens.current
    var idx by remember { mutableIntStateOf(0) }
    val drill = drills[idx.coerceIn(0, drills.lastIndex)]
    var selectedSquare by remember(idx) { mutableStateOf<Square?>(null) }
    var legalMoves by remember(idx) { mutableStateOf<List<ChessMove>>(emptyList()) }
    var solved by remember(idx) { mutableStateOf(false) }
    var showHint by remember(idx) { mutableStateOf(false) }
    var statusText by remember(idx) {
        mutableStateOf("You played ${drill.sanPlayed} (${drill.quality.label}). Find a stronger move!")
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Retry Mistakes", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Move ${drill.moveNumber} · ${idx + 1} of ${drills.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = glass.subtleText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close drill")
                }
            }

            ChessBoardView(
                board = if (solved) drill.boardBefore.applyUnchecked(drill.bestMove) else drill.boardBefore,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                checkmateEffect = checkmateEffect,
                captureEffect = captureEffect,
                selectedSquare = selectedSquare,
                legalMoves = legalMoves,
                lastMove = if (solved) drill.bestMove else null,
                hintMoveArrow = if (showHint && !solved) drill.bestMove else null,
                flipped = drill.side == PieceColor.BLACK,
                interactive = !solved,
                onSquareTap = { sq ->
                    val sel = selectedSquare
                    if (sel != null) {
                        val matching = legalMoves.firstOrNull { it.to == sq }
                        if (matching != null) {
                            if (matching.from == drill.bestMove.from && matching.to == drill.bestMove.to) {
                                solved = true
                                selectedSquare = null
                                legalMoves = emptyList()
                                statusText = "Nice! Best move was ${drill.bestMoveSan}."
                                onMoveSound(matching.isCapture)
                            } else {
                                statusText = "Not the strongest — try again or tap Hint."
                                selectedSquare = null
                                legalMoves = emptyList()
                                onWrongSound()
                            }
                            return@ChessBoardView
                        }
                    }
                    val p = drill.boardBefore.get(sq)
                    if (p != null && p.color == drill.boardBefore.sideToMove) {
                        selectedSquare = sq
                        legalMoves = drill.boardBefore.legalMovesFrom(sq)
                    } else {
                        selectedSquare = null
                        legalMoves = emptyList()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (solved) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (solved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { showHint = true },
                    enabled = !solved,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Hint")
                }
                Button(
                    onClick = {
                        if (idx < drills.lastIndex) idx++ else onDismiss()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (idx < drills.lastIndex) "Next" else "Done")
                }
            }
        }
    }
}
