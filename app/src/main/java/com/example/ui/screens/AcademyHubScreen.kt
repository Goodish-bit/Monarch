package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.AcademyDrill
import com.example.chess.AcademyLibrary
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessBoard
import com.example.chess.ChessBot
import com.example.chess.ChessMove
import com.example.chess.FamousBots
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.components.ChessBoardView

@Composable
fun AcademyHubScreen(
    bossStage: Int,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    checkmateEffect: CheckmateEffect,
    captureEffect: CaptureEffect,
    atmosphere: BoardAtmosphere,
    boardTexture: BoardTexture,
    visualSettings: BoardVisualSettings,
    customPuzzles: List<String>,
    onPlayBoss: (ChessBot, Int) -> Unit,
    onLessonCompleted: () -> Unit,
    onEndgameCompleted: () -> Unit,
    onSaveCustomPuzzle: (String) -> Unit,
    onStartSparring: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Bosses", "Lessons", "Endgames", "Spar", "Creator")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column {
                Text(
                    "Academy Hub",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "Boss Ladder · Tactics · Endgames · Puzzle Maker",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA1A1AA)
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Black,
            contentColor = Color(0xFF34D399)
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> BossLadderTab(
                bossStage = bossStage,
                onPlayBoss = onPlayBoss
            )
            1 -> DrillTrainerTab(
                drills = AcademyLibrary.TACTICS_LESSONS,
                boardTheme = boardTheme,
                pieceCustomization = pieceCustomization,
                checkmateEffect = checkmateEffect,
                captureEffect = captureEffect,
                atmosphere = atmosphere,
                boardTexture = boardTexture,
                visualSettings = visualSettings,
                onSolved = onLessonCompleted
            )
            2 -> DrillTrainerTab(
                drills = AcademyLibrary.ENDGAME_DRILLS,
                boardTheme = boardTheme,
                pieceCustomization = pieceCustomization,
                checkmateEffect = checkmateEffect,
                captureEffect = captureEffect,
                atmosphere = atmosphere,
                boardTexture = boardTexture,
                visualSettings = visualSettings,
                onSolved = onEndgameCompleted
            )
            3 -> EndgameSparringTab(onStartSparring = onStartSparring)
            4 -> PuzzleCreatorTab(
                boardTheme = boardTheme,
                pieceCustomization = pieceCustomization,
                customPuzzles = customPuzzles,
                onSaveCustomPuzzle = onSaveCustomPuzzle
            )
        }
    }
}

@Composable
private fun EndgameSparringTab(onStartSparring: (String, String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "INTERACTIVE ENDGAME SPARRING",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF34D399),
                fontWeight = FontWeight.Bold
            )
            Text(
                "Launch a live match against the AI from classic winning endgames.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA1A1AA)
            )
        }
        itemsIndexed(com.example.chess.EndgameSparringLibrary.SCENARIOS) { _, scenario ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF111114),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, scenario.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { onStartSparring(scenario.fen, scenario.title) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(scenario.title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(scenario.difficulty, style = MaterialTheme.typography.labelSmall, color = scenario.accentColor)
                        Text(scenario.goal, style = MaterialTheme.typography.bodySmall, color = Color(0xFFA1A1AA))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onStartSparring(scenario.fen, scenario.title) },
                        colors = ButtonDefaults.buttonColors(containerColor = scenario.accentColor),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                        Text("Spar", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BossLadderTab(
    bossStage: Int,
    onPlayBoss: (ChessBot, Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF111114),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("BOSS LADDER", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                        Text(
                            "Cleared ${bossStage.coerceAtMost(FamousBots.ALL.size)} / ${FamousBots.ALL.size} Champions",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(30.dp))
                }
            }
        }
        itemsIndexed(FamousBots.ALL) { index, bot ->
            val defeated = index < bossStage
            val unlocked = index <= bossStage
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (unlocked) Color(0xFF111114) else Color(0xFF0A0A0D),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (index == bossStage) 1.5.dp else 1.dp,
                        color = if (defeated) Color(0xFF34D399) else if (index == bossStage) bot.accentColor else Color(0xFF27272A),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(enabled = unlocked) { onPlayBoss(bot, index) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) bot.accentColor.copy(alpha = 0.20f) else Color(0xFF18181B)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (unlocked) {
                            Text(bot.initials, color = bot.accentColor, fontWeight = FontWeight.Black)
                        } else {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color(0xFF52525B), modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "${index + 1}. ${bot.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (unlocked) Color.White else Color(0xFF71717A),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${bot.rating}",
                                style = MaterialTheme.typography.labelMedium,
                                color = bot.accentColor,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Text(
                            bot.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA1A1AA),
                            maxLines = 1
                        )
                    }
                    if (defeated) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Defeated", tint = Color(0xFF34D399))
                    } else if (unlocked) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Challenge", tint = bot.accentColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun DrillTrainerTab(
    drills: List<AcademyDrill>,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    checkmateEffect: CheckmateEffect,
    captureEffect: CaptureEffect,
    atmosphere: BoardAtmosphere,
    boardTexture: BoardTexture,
    visualSettings: BoardVisualSettings,
    onSolved: () -> Unit
) {
    var activeIndex by remember(drills) { mutableIntStateOf(0) }
    val drill = drills[activeIndex]
    var board by remember(drill) { mutableStateOf(ChessBoard.fromFen(drill.fen)) }
    var selectedSq by remember(drill) { mutableStateOf<Square?>(null) }
    var lastMove by remember(drill) { mutableStateOf<ChessMove?>(null) }
    var feedback by remember(drill) { mutableStateOf<String?>(null) }
    var solved by remember(drill) { mutableStateOf(false) }

    val legalMoves = remember(board, selectedSq) {
        selectedSq?.let { sq -> board.legalMovesFrom(sq) } ?: emptyList()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                drills.forEachIndexed { i, item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (i == activeIndex) Color(0xFF34D399) else Color(0xFF18181B),
                        modifier = Modifier.clickable { activeIndex = i }
                    ) {
                        Text(
                            "${i + 1}. ${item.theme}",
                            color = if (i == activeIndex) Color.Black else Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(drill.title, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Text(drill.prompt, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFA1A1AA))
            }
        }
        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                selectedSquare = selectedSq,
                legalMoves = legalMoves,
                lastMove = lastMove,
                pieceCustomization = pieceCustomization,
                checkmateEffect = checkmateEffect,
                captureEffect = captureEffect,
                atmosphere = atmosphere,
                boardTexture = boardTexture,
                visualSettings = visualSettings.copy(blindfoldMode = false),
                interactive = !solved,
                onSquareTap = { sq ->
                    if (solved) return@ChessBoardView
                    val sel = selectedSq
                    val matchMove = if (sel != null) legalMoves.firstOrNull { it.to == sq } else null
                    if (matchMove != null) {
                        val playedUci = matchMove.toUci()
                        val targetUci = drill.solutionUci.lowercase()
                        if (playedUci.startsWith(targetUci.take(4))) {
                            board = board.applyUnchecked(matchMove)
                            lastMove = matchMove
                            selectedSq = null
                            solved = true
                            feedback = "Spot on! ${drill.explanation}"
                            onSolved()
                        } else {
                            feedback = "Not quite — look for the sharpest forcing move."
                            selectedSq = null
                        }
                    } else {
                        val p = board.get(sq)
                        selectedSq = if (p != null && p.color == board.sideToMove) sq else null
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        feedback?.let { msg ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (solved) Color(0xFF064E3B) else Color(0xFF451A03),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (solved) Color(0xFF34D399) else Color(0xFFF59E0B), RoundedCornerShape(14.dp))
                ) {
                    Text(msg, color = Color.White, modifier = Modifier.padding(14.dp))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        board = ChessBoard.fromFen(drill.fen)
                        selectedSq = null
                        lastMove = null
                        feedback = null
                        solved = false
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Reset")
                }
                Button(
                    onClick = { activeIndex = (activeIndex + 1) % drills.size },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399), contentColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Next Drill", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PuzzleCreatorTab(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    customPuzzles: List<String>,
    onSaveCustomPuzzle: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var boardFen by remember { mutableStateOf("4k3/8/8/8/8/8/8/4K3 w - - 0 1") }
    var activeBrush by remember { mutableStateOf<Piece?>(Piece(PieceType.QUEEN, PieceColor.WHITE)) }
    var whiteToMove by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf("") }
    var savedBanner by remember { mutableStateOf<String?>(null) }

    val board = remember(boardFen) { ChessBoard.fromFen(boardFen) }

    val brushes: List<Pair<String, Piece?>> = listOf(
        "Erase" to null,
        "wK" to Piece(PieceType.KING, PieceColor.WHITE),
        "wQ" to Piece(PieceType.QUEEN, PieceColor.WHITE),
        "wR" to Piece(PieceType.ROOK, PieceColor.WHITE),
        "wB" to Piece(PieceType.BISHOP, PieceColor.WHITE),
        "wN" to Piece(PieceType.KNIGHT, PieceColor.WHITE),
        "wP" to Piece(PieceType.PAWN, PieceColor.WHITE),
        "bK" to Piece(PieceType.KING, PieceColor.BLACK),
        "bQ" to Piece(PieceType.QUEEN, PieceColor.BLACK),
        "bR" to Piece(PieceType.ROOK, PieceColor.BLACK),
        "bB" to Piece(PieceType.BISHOP, PieceColor.BLACK),
        "bN" to Piece(PieceType.KNIGHT, PieceColor.BLACK),
        "bP" to Piece(PieceType.PAWN, PieceColor.BLACK)
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                "Tap any piece brush below, then tap squares on the board to craft your own chess puzzle.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFA1A1AA)
            )
        }
        item {
            ChessBoardView(
                board = board,
                theme = boardTheme,
                selectedSquare = null,
                legalMoves = emptyList(),
                lastMove = null,
                pieceCustomization = pieceCustomization,
                interactive = true,
                onSquareTap = { sq ->
                    boardFen = setPieceInFen(boardFen, sq, activeBrush, whiteToMove)
                    savedBanner = null
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                brushes.forEach { (label, piece) ->
                    val selected = activeBrush == piece
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Color(0xFF34D399) else Color(0xFF18181B),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { activeBrush = piece }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (piece == null) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Erase", tint = if (selected) Color.Black else Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(label, color = if (selected) Color.Black else Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        whiteToMove = !whiteToMove
                        boardFen = updateTurnInFen(boardFen, whiteToMove)
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (whiteToMove) "White to Move" else "Black to Move")
                }
                OutlinedButton(
                    onClick = { boardFen = "8/8/8/8/8/8/8/8 ${if (whiteToMove) "w" else "b"} - - 0 1" },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Clear")
                }
            }
        }
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Puzzle Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(boardFen))
                        savedBanner = "FEN copied to clipboard!"
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy FEN")
                }
                Button(
                    onClick = {
                        val label = title.trim().ifBlank { "Custom #${customPuzzles.size + 1}" }
                        onSaveCustomPuzzle("$label::$boardFen")
                        savedBanner = "Saved \"$label\" locally!"
                        title = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399), contentColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Puzzle", fontWeight = FontWeight.Bold)
                }
            }
        }
        savedBanner?.let { msg ->
            item { Text(msg, color = Color(0xFF34D399), fontWeight = FontWeight.SemiBold) }
        }
        if (customPuzzles.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text("Saved Puzzles", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            }
            itemsIndexed(customPuzzles) { _, entry ->
                val parts = entry.split("::", limit = 2)
                val name = parts.getOrNull(0) ?: "Custom Puzzle"
                val fen = parts.getOrNull(1) ?: return@itemsIndexed
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF111114),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                        .clickable { boardFen = fen }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(fen, color = Color(0xFF71717A), style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, maxLines = 1)
                    }
                }
            }
        }
    }
}

private fun setPieceInFen(fen: String, sq: Square, piece: Piece?, whiteToMove: Boolean): String {
    val ranks = fen.split(" ").first().split("/")
    val grid = MutableList(8) { r ->
        val row = mutableListOf<Char?>()
        for (c in ranks[r]) {
            if (c.isDigit()) repeat(c.digitToInt()) { row.add(null) } else row.add(c)
        }
        row
    }
    grid[sq.row][sq.col] = piece?.toFenChar()
    val placement = grid.joinToString("/") { row ->
        val sb = StringBuilder()
        var empty = 0
        for (ch in row) {
            if (ch == null) empty++ else {
                if (empty > 0) { sb.append(empty); empty = 0 }
                sb.append(ch)
            }
        }
        if (empty > 0) sb.append(empty)
        sb.toString()
    }
    return "$placement ${if (whiteToMove) "w" else "b"} - - 0 1"
}

private fun updateTurnInFen(fen: String, whiteToMove: Boolean): String {
    val parts = fen.split(" ").toMutableList()
    if (parts.size >= 2) parts[1] = if (whiteToMove) "w" else "b"
    return parts.joinToString(" ")
}
