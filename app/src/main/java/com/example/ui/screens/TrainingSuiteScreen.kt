package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BlunderCard
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PuzzleLibrary
import com.example.chess.RepertoireNode
import com.example.chess.Square
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGlassTokens
import kotlinx.coroutines.delay
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingSuiteScreen(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    survivalBestScore: Int,
    coordBestScore: Int,
    blunderDeck: List<BlunderCard>,
    repertoire: List<RepertoireNode>,
    onSaveSurvivalBest: (Int) -> Unit,
    onSaveCoordBest: (Int) -> Unit,
    onUpdateBlunderDeck: (List<BlunderCard>) -> Unit,
    onSaveRepertoire: (List<RepertoireNode>) -> Unit,
    onSoundMove: (Boolean) -> Unit,
    onBack: () -> Unit,
    initialTab: Int = 0
) {
    BackHandler(onBack = onBack)
    val tokens = LocalGlassTokens.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf("Survival", "Coords", "Blunders", "Repertoire")

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Training Suite", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("training_back")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = Color.Transparent,
                edgePadding = 16.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text(label, fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Medium) },
                        modifier = Modifier.testTag("training_tab_${label.lowercase()}")
                    )
                }
            }

            when (activeTab) {
                0 -> PuzzleSurvivalTab(
                    boardTheme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    bestScore = survivalBestScore,
                    onSaveBest = onSaveSurvivalBest,
                    onSoundMove = onSoundMove
                )
                1 -> CoordinateSpeedTab(
                    boardTheme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    bestScore = coordBestScore,
                    onSaveBest = onSaveCoordBest,
                    onSoundMove = onSoundMove
                )
                2 -> BlunderDeckTab(
                    boardTheme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    deck = blunderDeck,
                    onUpdateDeck = onUpdateBlunderDeck,
                    onSoundMove = onSoundMove
                )
                3 -> RepertoireTreeTab(
                    repertoire = repertoire,
                    onSaveRepertoire = onSaveRepertoire
                )
            }
            }
        }
    }
}

@Composable
private fun PuzzleSurvivalTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    bestScore: Int,
    onSaveBest: (Int) -> Unit,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val pool = remember { PuzzleLibrary.ALL.sortedBy { it.rating } }
    var running by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var streak by remember { mutableIntStateOf(0) }
    var strikes by remember { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(180) }
    var puzzleIdx by remember { mutableIntStateOf(0) }
    var selectedSq by remember { mutableStateOf<Square?>(null) }
    var feedback by remember { mutableStateOf("Hit Start for a 3-minute, 3-strike puzzle survival run!") }

    val puzzle = pool[puzzleIdx % pool.size]
    val board = remember(puzzleIdx) { ChessBoard.fromFen(puzzle.fen) }
    val legalMoves = remember(board, selectedSq) {
        selectedSq?.let { board.legalMovesFrom(it) } ?: emptyList()
    }
    val expectedUci = puzzle.solutionUci.firstOrNull().orEmpty()

    LaunchedEffect(running) {
        while (running && secondsLeft > 0 && strikes < 3) {
            delay(1000L)
            secondsLeft--
        }
        if (running && (secondsLeft <= 0 || strikes >= 3)) {
            running = false
            gameOver = true
            onSaveBest(streak)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SURVIVAL", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        Text(
                            text = "$streak Streak",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TIME", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        Text(
                            text = "%d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BEST: $bestScore", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        Text(
                            text = "✗".repeat(strikes) + "○".repeat((3 - strikes).coerceAtLeast(0)),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (strikes >= 2) Color(0xFFF87171) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                selectedSquare = selectedSq,
                legalMoves = legalMoves,
                lastMove = null,
                pieceCustomization = pieceCustomization,
                flipped = board.sideToMove == PieceColor.BLACK,
                interactive = running,
                onSquareTap = { sq ->
                    if (!running) return@ChessBoardView
                    val cur = selectedSq
                    if (cur == null) {
                        if (board.get(sq)?.color == board.sideToMove) selectedSq = sq
                    } else if (cur == sq) {
                        selectedSq = null
                    } else {
                        val move = board.findLegalMove(cur, sq, com.example.chess.PieceType.QUEEN)
                        if (move != null) {
                            val ok = move.toUci().take(4) == expectedUci.take(4)
                            selectedSq = null
                            if (ok) {
                                streak++
                                onSaveBest(streak)
                                feedback = "Solved! Next puzzle (${puzzle.rating} ELO)..."
                                onSoundMove(true)
                                puzzleIdx = (puzzleIdx + 1) % pool.size
                            } else {
                                strikes++
                                onSoundMove(false)
                                if (strikes >= 3) {
                                    running = false
                                    gameOver = true
                                    onSaveBest(streak)
                                    feedback = "Run over! Final streak: $streak"
                                } else {
                                    feedback = "Strike $strikes/3 — keep pushing!"
                                    puzzleIdx = (puzzleIdx + 1) % pool.size
                                }
                            }
                        } else if (board.get(sq)?.color == board.sideToMove) {
                            selectedSq = sq
                        } else {
                            selectedSq = null
                        }
                    }
                }
            )
        }

        item {
            Text(
                text = if (running) "${puzzle.theme} · ${puzzle.rating} · $feedback" else feedback,
                style = MaterialTheme.typography.bodyMedium,
                color = if (gameOver) Color(0xFFFBBF24) else tokens.subtleText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    streak = 0
                    strikes = 0
                    secondsLeft = 180
                    puzzleIdx = 0
                    selectedSq = null
                    gameOver = false
                    running = true
                    feedback = "Find the best move for ${if (board.sideToMove == PieceColor.WHITE) "White" else "Black"}!"
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("survival_start_btn")
            ) {
                Icon(if (running) Icons.Outlined.Refresh else Icons.Outlined.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (running) "Restart Run" else "Start Survival")
            }
        }
    }
}

@Composable
private fun CoordinateSpeedTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    bestScore: Int,
    onSaveBest: (Int) -> Unit,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var targetSq by remember { mutableStateOf(Square(Random.nextInt(8), Random.nextInt(8))) }
    var flipped by remember { mutableStateOf(false) }
    var lastStatus by remember { mutableStateOf("Tap the named square as fast as you can!") }

    val startBoard = remember { ChessBoard.fromFen(ChessBoard.STARTING_FEN) }

    LaunchedEffect(running) {
        while (running && timeLeft > 0) {
            delay(1000L)
            timeLeft--
        }
        if (running && timeLeft <= 0) {
            running = false
            onSaveBest(score)
            lastStatus = "Time! Score: $score (Best: ${maxOf(bestScore, score)})"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TARGET SQUARE", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        Text(
                            text = if (running) targetSq.toAlgebraic().uppercase() else "READY",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SCORE", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        Text("$score", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${timeLeft}s", style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
                        Text("Best $bestScore", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                    }
                }
            }
        }

        item {
            ChessBoardView(
                board = startBoard,
                theme = boardTheme,
                selectedSquare = null,
                legalMoves = emptyList(),
                lastMove = null,
                pieceCustomization = pieceCustomization,
                visualSettings = BoardVisualSettings(showCoordinates = !running, showLegalDots = false, showLastMove = false),
                flipped = flipped,
                interactive = running,
                onSquareTap = { sq ->
                    if (!running) return@ChessBoardView
                    if (sq == targetSq) {
                        score++
                        onSaveBest(score)
                        lastStatus = "Hit ${sq.toAlgebraic()}!"
                        onSoundMove(true)
                        targetSq = Square(Random.nextInt(8), Random.nextInt(8))
                    } else {
                        misses++
                        lastStatus = "That was ${sq.toAlgebraic()}, find ${targetSq.toAlgebraic()}!"
                        onSoundMove(false)
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = flipped,
                    onClick = { flipped = !flipped },
                    label = { Text(if (flipped) "Black POV" else "White POV") }
                )
                Text(
                    text = if (running) "Misses: $misses · Coords hidden!" else lastStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.subtleText,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    score = 0
                    misses = 0
                    timeLeft = 60
                    targetSq = Square(Random.nextInt(8), Random.nextInt(8))
                    running = true
                    lastStatus = "Go!"
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("coord_start_btn")
            ) {
                Icon(Icons.Outlined.GridOn, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (running) "Reset 60s Drill" else "Start 60s Drill")
            }
        }
    }
}

@Composable
private fun BlunderDeckTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    deck: List<BlunderCard>,
    onUpdateDeck: (List<BlunderCard>) -> Unit,
    onSoundMove: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var cardIdx by remember { mutableIntStateOf(0) }
    var selectedSq by remember { mutableStateOf<Square?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    if (deck.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.HistoryEdu, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                    Text("No Blunder Cards Yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Finish any game and tap Analyze Game — Monarch automatically saves your mistakes & blunders here for spaced-repetition practice.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.subtleText
                    )
                }
            }
        }
        return
    }

    val card = deck[cardIdx % deck.size]
    val board = remember(card.fen) { ChessBoard.fromFen(card.fen) }
    val legalMoves = remember(board, selectedSq) { selectedSq?.let { board.legalMovesFrom(it) } ?: emptyList() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Blunder Review (${(cardIdx % deck.size) + 1}/${deck.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Played ${card.playedSan} · Motif: ${card.motif}", style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                    }
                    GlassBadge(text = "${card.intervalDays}d int", color = Color(0xFF38BDF8))
                }
            }
        }

        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                selectedSquare = selectedSq,
                legalMoves = legalMoves,
                lastMove = null,
                pieceCustomization = pieceCustomization,
                flipped = board.sideToMove == PieceColor.BLACK,
                onSquareTap = { sq ->
                    val cur = selectedSq
                    if (cur == null) {
                        if (board.get(sq)?.color == board.sideToMove) selectedSq = sq
                    } else if (cur == sq) {
                        selectedSq = null
                    } else {
                        val move = board.findLegalMove(cur, sq, com.example.chess.PieceType.QUEEN)
                        if (move != null) {
                            selectedSq = null
                            val ok = move.toUci().take(4) == card.bestMoveUci.take(4)
                            onSoundMove(ok)
                            val updatedCard = if (ok) {
                                val nextDays = (card.intervalDays * 2).coerceAtMost(30)
                                feedback = "Mastered! Next review in $nextDays days (${card.bestMoveSan})."
                                card.copy(intervalDays = nextDays, streak = card.streak + 1, nextReviewMs = System.currentTimeMillis() + nextDays * 86_400_000L)
                            } else {
                                feedback = "Try again — look for ${card.bestMoveSan}!"
                                card.copy(intervalDays = 1, streak = 0)
                            }
                            onUpdateDeck(deck.map { if (it.id == card.id) updatedCard else it })
                        } else if (board.get(sq)?.color == board.sideToMove) {
                            selectedSq = sq
                        } else {
                            selectedSq = null
                        }
                    }
                }
            )
        }

        item {
            feedback?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        feedback = "Best move: ${card.bestMoveSan}"
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Show Answer") }
                Button(
                    onClick = {
                        cardIdx = (cardIdx + 1) % deck.size
                        selectedSq = null
                        feedback = null
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Next Card") }
            }
        }
    }
}

@Composable
private fun RepertoireTreeTab(
    repertoire: List<RepertoireNode>,
    onSaveRepertoire: (List<RepertoireNode>) -> Unit
) {
    val tokens = LocalGlassTokens.current
    var newName by remember { mutableStateOf("") }
    var newMoves by remember { mutableStateOf("") }
    var pickWhite by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Opening Branch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Line Name (e.g. Fried Liver)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newMoves,
                        onValueChange = { newMoves = it },
                        label = { Text("SAN moves (e.g. e4 e5 Nf3 Nc6 Bc4)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(selected = pickWhite, onClick = { pickWhite = true }, label = { Text("White") })
                        FilterChip(selected = !pickWhite, onClick = { pickWhite = false }, label = { Text("Black") })
                        Spacer(modifier = Modifier.weight(1f))
                        Button(
                            onClick = {
                                val moves = newMoves.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                                if (newName.isNotBlank() && moves.isNotEmpty()) {
                                    val node = RepertoireNode(
                                        id = "rep_${System.currentTimeMillis()}",
                                        name = newName.trim(),
                                        color = if (pickWhite) PieceColor.WHITE else PieceColor.BLACK,
                                        lineMovesSan = moves,
                                        masteryPct = 0
                                    )
                                    onSaveRepertoire(listOf(node) + repertoire)
                                    newName = ""
                                    newMoves = ""
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save")
                        }
                    }
                }
            }
        }

        items(repertoire, key = { it.id }) { node ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(node.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = node.lineMovesSan.joinToString(" "),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = tokens.subtleText
                            )
                        }
                        GlassBadge(
                            text = if (node.color == PieceColor.WHITE) "WHITE" else "BLACK",
                            color = if (node.color == PieceColor.WHITE) Color(0xFF38BDF8) else Color(0xFFA78BFA)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { node.masteryPct / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mastery ${node.masteryPct}%", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    val updated = repertoire.map {
                                        if (it.id == node.id) it.copy(masteryPct = (it.masteryPct + 15).coerceAtMost(100)) else it
                                    }
                                    onSaveRepertoire(updated)
                                }
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Drill Complete", tint = Color(0xFF34D399))
                            }
                            IconButton(
                                onClick = { onSaveRepertoire(repertoire.filterNot { it.id == node.id }) }
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete Line", tint = tokens.subtleText)
                            }
                        }
                    }
                }
            }
        }
    }
}
