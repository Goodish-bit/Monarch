package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun MemoryFlashTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var round by remember { mutableIntStateOf(1) }
    var memorizing by remember { mutableStateOf(true) }
    var targets by remember { mutableStateOf(generateRandomPieces(4)) }
    val guessed = remember { mutableStateListOf<Square>() }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Memorize the piece squares before they vanish!") }

    LaunchedEffect(round, memorizing) {
        if (memorizing) {
            delay(2800L)
            memorizing = false
            feedback = "Tap the ${targets.size} squares where pieces were!"
        }
    }

    val displayBoard = remember(memorizing, targets, guessed.toList()) {
        val squares = arrayOfNulls<Piece>(64)
        if (memorizing) {
            targets.forEach { (sq, p) -> squares[sq.row * 8 + sq.col] = p }
        } else {
            guessed.forEach { sq -> squares[sq.row * 8 + sq.col] = targets[sq] }
        }
        ChessBoard(
            squares = squares,
            whiteCastleKing = false,
            whiteCastleQueen = false,
            blackCastleKing = false,
            blackCastleQueen = false
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Memory Flash · Round $round", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(feedback, style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                    }
                    GlassBadge(text = "SCORE $score", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            ChessBoardView(
                board = displayBoard,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedSquare = null,
                legalMoves = emptyList(),
                lastMove = null,
                interactive = !memorizing,
                onSquareTap = { sq ->
                    if (memorizing || sq in guessed) return@ChessBoardView
                    if (sq in targets.keys) {
                        guessed.add(sq)
                        score += 10
                        onSoundMove(true)
                        if (guessed.size == targets.size) {
                            round++
                            val count = (3 + round).coerceAtMost(8)
                            targets = generateRandomPieces(count)
                            guessed.clear()
                            memorizing = true
                            feedback = "Cleared! Memorize $count pieces…"
                        }
                    } else {
                        onSoundMove(false)
                        feedback = "Miss on ${sq.toAlgebraic()}! Find ${targets.size - guessed.size} left."
                    }
                }
            )
        }
        item {
            Button(
                onClick = {
                    round = 1
                    score = 0
                    targets = generateRandomPieces(4)
                    guessed.clear()
                    memorizing = true
                    feedback = "Memorize the 4 piece squares!"
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("New Memory Round") }
        }
    }
}

@Composable
fun KnightsTourTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var knightSq by remember { mutableStateOf(Square(7, 1)) }
    val visited = remember { mutableStateListOf(Square(7, 1)) }
    var feedback by remember { mutableStateOf("Jump to visit as many squares as possible without revisiting!") }

    val board = remember(knightSq, visited.toList()) {
        val squares = arrayOfNulls<Piece>(64)
        visited.forEach { if (it != knightSq) squares[it.row * 8 + it.col] = Piece(PieceType.PAWN, PieceColor.BLACK) }
        squares[knightSq.row * 8 + knightSq.col] = Piece(PieceType.KNIGHT, PieceColor.WHITE)
        ChessBoard(
            squares = squares,
            whiteCastleKing = false,
            whiteCastleQueen = false,
            blackCastleKing = false,
            blackCastleQueen = false
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Knight's Tour Challenge", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(feedback, style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                    }
                    GlassBadge(text = "${visited.size}/64", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedSquare = knightSq,
                legalMoves = emptyList(),
                lastMove = null,
                onSquareTap = { sq ->
                    val dr = abs(sq.row - knightSq.row)
                    val dc = abs(sq.col - knightSq.col)
                    if ((dr == 2 && dc == 1) || (dr == 1 && dc == 2)) {
                        if (sq !in visited) {
                            visited.add(sq)
                            knightSq = sq
                            onSoundMove(true)
                            feedback = if (visited.size == 64) "64/64! Grandmaster Knight's Tour!" else "${visited.size}/64 squares visited."
                        } else {
                            onSoundMove(false)
                            feedback = "Already visited ${sq.toAlgebraic()}!"
                        }
                    } else onSoundMove(false)
                }
            )
        }
        item {
            OutlinedButton(
                onClick = {
                    knightSq = Square(7, 1)
                    visited.clear()
                    visited.add(Square(7, 1))
                    feedback = "Reset! Visit all 64 squares."
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Reset Tour") }
        }
    }
}

@Composable
fun EightQueensTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val queens = remember { mutableStateListOf<Square>() }
    var statusText by remember { mutableStateOf("Place 8 queens so none attack each other!") }

    val board = remember(queens.toList()) {
        val squares = arrayOfNulls<Piece>(64)
        queens.forEach { squares[it.row * 8 + it.col] = Piece(PieceType.QUEEN, PieceColor.WHITE) }
        ChessBoard(
            squares = squares,
            whiteCastleKing = false,
            whiteCastleQueen = false,
            blackCastleKing = false,
            blackCastleQueen = false
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("8-Queens Puzzle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(statusText, style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                    }
                    GlassBadge(text = "${queens.size}/8", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedSquare = null,
                legalMoves = emptyList(),
                lastMove = null,
                onSquareTap = { sq ->
                    if (sq in queens) {
                        queens.remove(sq)
                        statusText = "${queens.size}/8 queens placed."
                    } else if (queens.size < 8) {
                        val conflicts = queens.any { q ->
                            q.row == sq.row || q.col == sq.col || abs(q.row - sq.row) == abs(q.col - sq.col)
                        }
                        if (conflicts) {
                            onSoundMove(false)
                            statusText = "Conflict! Queens cannot share a rank, file, or diagonal."
                        } else {
                            queens.add(sq)
                            onSoundMove(true)
                            statusText = if (queens.size == 8) "Solved! All 8 non-attacking queens placed!" else "${queens.size}/8 safe queens placed."
                        }
                    }
                }
            )
        }
        item {
            OutlinedButton(
                onClick = {
                    queens.clear()
                    statusText = "Cleared. Place 8 peaceful queens!"
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Clear Board") }
        }
    }
}

private fun generateRandomPieces(count: Int): Map<Square, Piece> {
    val types = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
    val used = mutableSetOf<Square>()
    val map = mutableMapOf<Square, Piece>()
    while (map.size < count) {
        val sq = Square(Random.nextInt(8), Random.nextInt(8))
        if (used.add(sq)) {
            map[sq] = Piece(types.random(), if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK)
        }
    }
    return map
}
