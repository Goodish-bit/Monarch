package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.CheckmatePatternsLibrary
import com.example.chess.ChessBoard
import com.example.chess.MotifSpotterLibrary
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.theme.LocalGlassTokens

@Composable
fun CheckmatePatternsTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var idx by remember { mutableIntStateOf(0) }
    val pattern = CheckmatePatternsLibrary.PATTERNS[idx % CheckmatePatternsLibrary.PATTERNS.size]
    var board by remember(pattern.id) { mutableStateOf(ChessBoard.fromFen(pattern.fen)) }
    var selectedSq by remember(pattern.id) { mutableStateOf<Square?>(null) }
    var solved by remember(pattern.id) { mutableStateOf(false) }
    var feedback by remember(pattern.id) { mutableStateOf(pattern.tip) }

    val legal = remember(board, selectedSq) { selectedSq?.let { board.legalMovesFrom(it) } ?: emptyList() }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CheckmatePatternsLibrary.PATTERNS.indices.toList()) { i ->
                    val item = CheckmatePatternsLibrary.PATTERNS[i]
                    FilterChip(selected = i == idx, onClick = { idx = i }, label = { Text(item.name) })
                }
            }
        }
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassBadge(text = if (solved) "CHECKMATE!" else "MATE IN 1", color = pattern.accent)
                    Text(pattern.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(feedback, style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                }
            }
        }
        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedSquare = selectedSq,
                legalMoves = legal,
                lastMove = null,
                interactive = !solved,
                onSquareTap = { sq ->
                    val cur = selectedSq
                    if (cur == null) {
                        if (board.get(sq)?.color == board.sideToMove) selectedSq = sq
                    } else if (cur == sq) {
                        selectedSq = null
                    } else {
                        val move = board.findLegalMove(cur, sq, PieceType.QUEEN)
                        if (move != null) {
                            selectedSq = null
                            if (move.toUci().take(4) == pattern.moveUci.take(4)) {
                                board = board.applyUnchecked(move)
                                solved = true
                                feedback = "Bullseye! ${pattern.name} delivered."
                                onSoundMove(true)
                            } else {
                                onSoundMove(false)
                                feedback = "Close, but deliver the exact mate pattern!"
                            }
                        } else if (board.get(sq)?.color == board.sideToMove) {
                            selectedSq = sq
                        } else selectedSq = null
                    }
                }
            )
        }
        item {
            Button(
                onClick = { idx = (idx + 1) % CheckmatePatternsLibrary.PATTERNS.size },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Next Pattern") }
        }
    }
}

@Composable
fun MotifAndOppositionTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var subMode by remember { mutableIntStateOf(0) } // 0 = Motif Spotter, 1 = Hanging Piece Hunter, 2 = K+P Opposition
    var motifIdx by remember { mutableIntStateOf(0) }
    var motifFeedback by remember { mutableStateOf("Spot the winning tactical motif in this position!") }

    val hangingPositions = remember {
        listOf(
            ("rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3" to Square(3, 4)) to "The e5 pawn is completely undefended!",
            ("4k3/8/2n5/8/8/2Q5/8/4K3 w - - 0 1" to Square(2, 2)) to "Knight on c6 has zero defenders.",
            ("4k3/8/8/3b4/8/3R4/8/4K3 w - - 0 1" to Square(3, 3)) to "Bishop on d5 is loose on an open file."
        )
    }
    var hangIdx by remember { mutableIntStateOf(0) }
    var hangFeedback by remember { mutableStateOf("Tap the undefended enemy piece!") }

    // K+P Opposition drill
    var kpBoard by remember { mutableStateOf(ChessBoard.fromFen("8/8/8/4k3/8/4K3/4P3/8 w - - 0 1")) }
    var kpSelected by remember { mutableStateOf<Square?>(null) }
    var kpFeedback by remember { mutableStateOf("Seize direct opposition: move Ke4 directly facing the enemy king!") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = subMode == 0, onClick = { subMode = 0 }, label = { Text("Motif Spotter") })
                FilterChip(selected = subMode == 1, onClick = { subMode = 1 }, label = { Text("Hanging Hunter") })
                FilterChip(selected = subMode == 2, onClick = { subMode = 2 }, label = { Text("Opposition") })
            }
        }

        if (subMode == 0) {
            val item = MotifSpotterLibrary.ITEMS[motifIdx % MotifSpotterLibrary.ITEMS.size]
            item {
                ChessBoardView(
                    board = remember(item.fen) { ChessBoard.fromFen(item.fen) },
                    theme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    selectedSquare = null,
                    legalMoves = emptyList(),
                    lastMove = null,
                    interactive = false
                )
            }
            item {
                Text(motifFeedback, style = MaterialTheme.typography.bodyMedium, color = tokens.subtleText)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Fork", "Pin").forEach { guess ->
                        OutlinedButton(
                            onClick = {
                                val ok = item.motif == guess
                                onSoundMove(ok)
                                motifFeedback = if (ok) "Correct (${item.motif})! ${item.hint}" else "Not a $guess — look closer!"
                                if (ok) motifIdx = (motifIdx + 1) % MotifSpotterLibrary.ITEMS.size
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(guess) }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Skewer", "Discovered").forEach { guess ->
                        OutlinedButton(
                            onClick = {
                                val ok = item.motif == guess
                                onSoundMove(ok)
                                motifFeedback = if (ok) "Correct (${item.motif})! ${item.hint}" else "Not a $guess — look closer!"
                                if (ok) motifIdx = (motifIdx + 1) % MotifSpotterLibrary.ITEMS.size
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(guess) }
                    }
                }
            }
        } else if (subMode == 1) {
            val (pair, explanation) = hangingPositions[hangIdx % hangingPositions.size]
            item {
                val board = remember(pair.first) { ChessBoard.fromFen(pair.first) }
                Text(hangFeedback, style = MaterialTheme.typography.bodyMedium, color = tokens.subtleText)
                ChessBoardView(
                    board = board,
                    theme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    selectedSquare = null,
                    legalMoves = emptyList(),
                    lastMove = null,
                    onSquareTap = { sq ->
                        if (sq == pair.second) {
                            onSoundMove(true)
                            hangFeedback = "Found it! $explanation"
                            hangIdx = (hangIdx + 1) % hangingPositions.size
                        } else {
                            onSoundMove(false)
                            hangFeedback = "Keep scanning — find the undefended target!"
                        }
                    }
                )
            }
        } else {
            item {
                val kpLegal = remember(kpBoard, kpSelected) { kpSelected?.let { kpBoard.legalMovesFrom(it) } ?: emptyList() }
                Text(kpFeedback, style = MaterialTheme.typography.bodyMedium, color = tokens.subtleText)
                ChessBoardView(
                    board = kpBoard,
                    theme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    selectedSquare = kpSelected,
                    legalMoves = kpLegal,
                    lastMove = null,
                    onSquareTap = { sq ->
                        val cur = kpSelected
                        if (cur == null) {
                            if (kpBoard.get(sq)?.color == PieceColor.WHITE) kpSelected = sq
                        } else {
                            val mv = kpBoard.findLegalMove(cur, sq, PieceType.QUEEN)
                            kpSelected = null
                            if (mv != null) {
                                kpBoard = kpBoard.applyUnchecked(mv)
                                val ok = mv.to == Square(4, 4) || mv.to == Square(4, 3) || mv.to == Square(4, 5)
                                onSoundMove(ok)
                                kpFeedback = if (mv.to == Square(3, 4) || sq == Square(4, 4)) "Nice! Direct king shoulder opposition wins the e-pawn endgame." else "Move your King forward in front of the pawn!"
                            }
                        }
                    }
                )
                Button(
                    onClick = {
                        kpBoard = ChessBoard.fromFen("8/8/8/4k3/8/4K3/4P3/8 w - - 0 1")
                        kpSelected = null
                        kpFeedback = "Reset! Seize direct opposition with Ke4."
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Reset Opposition") }
            }
        }
    }
}
