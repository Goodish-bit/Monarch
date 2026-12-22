package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.ChessOpening
import com.example.chess.ChessPgnTools
import com.example.chess.OpeningLibrary
import com.example.chess.OpeningTrapsLibrary
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.Square
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidAuroraBackground
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay

@Composable
fun OpeningTrainerScreen(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    checkmateEffect: CheckmateEffect,
    captureEffect: CaptureEffect,
    onOpeningCompleted: (ChessOpening) -> Unit,
    onMoveSound: (Boolean) -> Unit,
    onWrongSound: () -> Unit,
    onSolvedSound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val glass = LocalGlassTokens.current

    var trapsMode by remember { mutableStateOf(false) }
    var selectedTrap by remember { mutableStateOf(OpeningTrapsLibrary.TRAPS.first()) }
    var trapStep by remember(selectedTrap) { mutableIntStateOf(0) }
    val trapReplay = remember(selectedTrap) { ChessPgnTools.replayPgn(selectedTrap.moves.joinToString(" ")) }

    var selectedOpening by remember { mutableStateOf(OpeningLibrary.ALL.first()) }
    var board by remember(selectedOpening) { mutableStateOf(ChessBoard.fromFen(ChessBoard.STARTING_FEN)) }
    var stepIndex by remember(selectedOpening) { mutableIntStateOf(0) }
    var selectedSquare by remember(selectedOpening) { mutableStateOf<Square?>(null) }
    var legalMoves by remember(selectedOpening) { mutableStateOf<List<ChessMove>>(emptyList()) }
    var lastMove by remember(selectedOpening) { mutableStateOf<ChessMove?>(null) }
    var hintArrow by remember(selectedOpening) { mutableStateOf<ChessMove?>(null) }
    var feedback by remember(selectedOpening) { mutableStateOf(selectedOpening.tagline) }
    var wrongFlash by remember(selectedOpening) { mutableStateOf(false) }
    var completed by remember(selectedOpening) { mutableStateOf(false) }
    var recordedCompletion by remember(selectedOpening) { mutableStateOf(false) }
    var restartKey by remember { mutableIntStateOf(0) }

    fun resetOpening(op: ChessOpening) {
        selectedOpening = op
        board = ChessBoard.fromFen(ChessBoard.STARTING_FEN)
        stepIndex = 0
        selectedSquare = null
        legalMoves = emptyList()
        lastMove = null
        hintArrow = null
        feedback = op.tagline
        wrongFlash = false
        completed = false
        recordedCompletion = false
        restartKey++
    }

    LaunchedEffect(trapsMode, selectedOpening, stepIndex, completed, restartKey) {
        if (trapsMode || completed) return@LaunchedEffect
        val step = selectedOpening.steps.getOrNull(stepIndex) ?: return@LaunchedEffect
        if (board.sideToMove != selectedOpening.playerColor) {
            delay(440L)
            val parsed = ChessMove.parseUci(step.uci) ?: return@LaunchedEffect
            val move = board.findLegalMove(parsed.first.first, parsed.first.second, parsed.second) ?: return@LaunchedEffect
            board = board.applyUnchecked(move)
            lastMove = move
            onMoveSound(move.isCapture)
            feedback = step.note
            wrongFlash = false
            hintArrow = null
            val nextIdx = stepIndex + 1
            stepIndex = nextIdx
            if (nextIdx >= selectedOpening.steps.size) {
                completed = true
                onSolvedSound()
                if (!recordedCompletion) {
                    recordedCompletion = true
                    onOpeningCompleted(selectedOpening)
                }
            }
        }
    }

    fun handleTap(square: Square) {
        if (trapsMode || completed || board.sideToMove != selectedOpening.playerColor) return
        val expectedStep = selectedOpening.steps.getOrNull(stepIndex) ?: return
        val sel = selectedSquare
        if (sel != null) {
            val match = legalMoves.firstOrNull { it.to == square }
            if (match != null) {
                if (match.toUci() == expectedStep.uci) {
                    board = board.applyUnchecked(match)
                    lastMove = match
                    selectedSquare = null
                    legalMoves = emptyList()
                    hintArrow = null
                    wrongFlash = false
                    feedback = expectedStep.note
                    onMoveSound(match.isCapture)
                    val nextIdx = stepIndex + 1
                    stepIndex = nextIdx
                    if (nextIdx >= selectedOpening.steps.size) {
                        completed = true
                        onSolvedSound()
                        if (!recordedCompletion) {
                            recordedCompletion = true
                            onOpeningCompleted(selectedOpening)
                        }
                    }
                } else {
                    wrongFlash = true
                    feedback = "Off theory — tap Hint if you need a nudge."
                    selectedSquare = null
                    legalMoves = emptyList()
                    onWrongSound()
                }
                return
            }
        }
        val piece = board.get(square)
        if (piece != null && piece.color == board.sideToMove) {
            selectedSquare = square
            legalMoves = board.legalMovesFrom(square)
        } else {
            selectedSquare = null
            legalMoves = emptyList()
        }
    }

    LiquidAuroraBackground {
        Box(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("opening_back_button")) {
                                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                            }
                            Column {
                                Text("Openings & Traps", style = MaterialTheme.typography.headlineMedium)
                                Text("Drill lines or inspect deadly opening traps", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                            }
                        }
                        if (!trapsMode) GlassBadge(text = selectedOpening.eco, color = MaterialTheme.colorScheme.primary)
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !trapsMode, onClick = { trapsMode = false }, label = { Text("Main Lines") })
                        FilterChip(selected = trapsMode, onClick = { trapsMode = true }, label = { Text("Opening Traps (${OpeningTrapsLibrary.TRAPS.size})") })
                    }
                }

                if (!trapsMode) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(OpeningLibrary.ALL) { op ->
                                val active = op.id == selectedOpening.id
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .border(if (active) 1.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else glass.borderTop, RoundedCornerShape(12.dp))
                                        .clickable { resetOpening(op) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("opening_pill_${op.id}")
                                ) {
                                    Text(op.name, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                    Text("${op.playerColor.name.lowercase().replaceFirstChar { it.uppercase() }} · ${op.steps.size} plies", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                                }
                            }
                        }
                    }

                    item {
                        val progress = if (selectedOpening.steps.isEmpty()) 0f else stepIndex.toFloat() / selectedOpening.steps.size
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(selectedOpening.name, style = MaterialTheme.typography.titleMedium)
                                Text("$stepIndex / ${selectedOpening.steps.size}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = MaterialTheme.colorScheme.primary)
                            }
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)))
                        }
                    }

                    item {
                        ChessBoardView(
                            board = board,
                            theme = boardTheme,
                            pieceCustomization = pieceCustomization,
                            checkmateEffect = checkmateEffect,
                            captureEffect = captureEffect,
                            selectedSquare = selectedSquare,
                            legalMoves = legalMoves,
                            lastMove = lastMove,
                            hintMoveArrow = hintArrow,
                            flipped = selectedOpening.playerColor == PieceColor.BLACK,
                            interactive = !completed && board.sideToMove == selectedOpening.playerColor,
                            onSquareTap = ::handleTap,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (completed) {
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Text("Line Mastered!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    } else {
                                        val turnLabel = if (board.sideToMove == selectedOpening.playerColor) "Your Move" else "Opponent Reply…"
                                        GlassBadge(text = turnLabel.uppercase(), color = if (wrongFlash) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
                                    }
                                }
                                Text(
                                    text = if (completed) "Great work! Line mastered." else feedback,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (wrongFlash) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            val step = selectedOpening.steps.getOrNull(stepIndex) ?: return@OutlinedButton
                                            val parsed = ChessMove.parseUci(step.uci) ?: return@OutlinedButton
                                            hintArrow = board.findLegalMove(parsed.first.first, parsed.first.second, parsed.second)
                                        },
                                        enabled = !completed && board.sideToMove == selectedOpening.playerColor,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Hint")
                                    }
                                    Button(
                                        onClick = { resetOpening(selectedOpening) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (completed) "Drill Again" else "Restart")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(OpeningTrapsLibrary.TRAPS) { trap ->
                                FilterChip(selected = trap.id == selectedTrap.id, onClick = { selectedTrap = trap }, label = { Text("${trap.name} (${trap.side})") })
                            }
                        }
                    }
                    item {
                        val snaps = trapReplay.first
                        val mvList = trapReplay.second
                        val snap = snaps.getOrElse(trapStep) { snaps.last() }
                        val mv = if (trapStep > 0) mvList.getOrNull(trapStep - 1)?.first else null
                        ChessBoardView(
                            board = snap,
                            theme = boardTheme,
                            pieceCustomization = pieceCustomization,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            lastMove = mv,
                            flipped = selectedTrap.side == "Black",
                            interactive = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        val maxStep = trapReplay.first.lastIndex
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(selectedTrap.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(selectedTrap.lesson, style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                                Text(selectedTrap.moves.joinToString(" "), style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(onClick = { if (trapStep > 0) trapStep-- }, enabled = trapStep > 0, modifier = Modifier.height(48.dp)) {
                                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Previous trap move")
                                    }
                                    Text("$trapStep / $maxStep", style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily))
                                    Button(onClick = { if (trapStep < maxStep) { trapStep++; onMoveSound(false) } }, enabled = trapStep < maxStep, modifier = Modifier.height(48.dp)) {
                                        Text("Next Move")
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
