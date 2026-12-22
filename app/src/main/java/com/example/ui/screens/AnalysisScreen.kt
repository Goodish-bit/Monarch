package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessBoard
import com.example.chess.ChessPgnTools
import com.example.chess.MoveQuality
import com.example.chess.OpeningEcoDetector
import com.example.chess.PieceCustomization
import com.example.chess.PuzzleLibrary
import com.example.chess.Square
import com.example.data.AiCoachState
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GameReviewCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalEvalBar
import com.example.ui.components.MistakeDrillDialog
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.util.PgnExporter
import com.example.viewmodel.AnalysisState
import kotlinx.coroutines.delay

@Composable
fun AnalysisScreen(
    state: AnalysisState,
    coachState: AiCoachState,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    checkmateEffect: CheckmateEffect = CheckmateEffect.SLOW_TIME,
    captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    onMoveSound: (Boolean) -> Unit = {},
    onWrongSound: () -> Unit = {},
    onSquareTap: (Square) -> Unit,
    onStepTo: (Int) -> Unit,
    onToggleArrow: () -> Unit,
    onFlip: () -> Unit,
    onReset: () -> Unit,
    onImportFen: (String) -> Unit,
    onPlayFromPosition: (String) -> Unit = {},
    onAskAiCoach: () -> Unit,
    onNotify: (String) -> Unit,
    onOpenCameraScanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val glass = LocalGlassTokens.current
    var importText by remember { mutableStateOf("") }
    var showImportBox by remember { mutableStateOf(false) }
    var showMistakeDrill by remember { mutableStateOf(false) }
    var autoPlaying by remember { mutableStateOf(false) }
    var playbackSpeedMs by remember { mutableStateOf(900L) }
    var showHeatmap by remember { mutableStateOf(false) }
    var pvStep by remember(state.currentBoard) { mutableIntStateOf(0) }

    val pvLineTokens = state.evaluation?.principalVariation.orEmpty()
    val pvPreviewBoards = remember(state.currentBoard, pvLineTokens) {
        if (pvLineTokens.isEmpty()) emptyList()
        else ChessPgnTools.replayPgn(pvLineTokens.joinToString(" "), state.currentBoard.toFen()).first
    }
    val displayedBoard = if (pvStep > 0 && pvStep < pvPreviewBoards.size) pvPreviewBoards[pvStep] else state.currentBoard
    val ecoMatch = remember(state.moves, state.cursorIndex) {
        OpeningEcoDetector.detect(state.moves.take(state.cursorIndex).map { it.san })
    }

    LaunchedEffect(autoPlaying, state.cursorIndex, state.moves.size, playbackSpeedMs) {
        if (autoPlaying) {
            if (state.cursorIndex < state.moves.size) {
                delay(playbackSpeedMs)
                onStepTo(state.cursorIndex + 1)
            } else autoPlaying = false
        }
    }

    val exportPgn = remember(state.moves, state.gameLabel) {
        ChessBoard.buildPgn(
            whiteName = "White",
            blackName = "Black",
            sans = state.moves.map { it.san },
            resultToken = "*",
            event = state.gameLabel,
            date = PuzzleLibrary.todayPgnDate()
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Analysis", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(ecoMatch?.let { "${it.eco} · ${it.name}" } ?: state.gameLabel, style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                }
                Row {
                    IconButton(onClick = { showHeatmap = !showHeatmap }, modifier = Modifier.testTag("analysis_heatmap_toggle")) {
                        Icon(
                            Icons.Outlined.Whatshot,
                            contentDescription = "Toggle square attack heatmap",
                            tint = if (showHeatmap) Color(0xFFFB923C) else glass.subtleText
                        )
                    }
                    IconButton(onClick = onOpenCameraScanner, modifier = Modifier.testTag("analysis_camera_button")) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = "Scan real-life chessboard", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onToggleArrow, modifier = Modifier.testTag("analysis_arrow_toggle")) {
                        Icon(
                            Icons.Outlined.Navigation,
                            contentDescription = "Toggle best move arrow",
                            tint = if (state.showBestArrow) MaterialTheme.colorScheme.primary else glass.subtleText
                        )
                    }
                    IconButton(onClick = onFlip, modifier = Modifier.testTag("analysis_flip_button")) {
                        Icon(Icons.Outlined.FlipCameraAndroid, contentDescription = "Flip board")
                    }
                    IconButton(onClick = onReset, modifier = Modifier.testTag("analysis_reset_button")) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Reset board")
                    }
                }
            }
        }

        // Eval Bar & Interactive PV Line Stepper
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalEvalBar(evaluation = state.evaluation)
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.analyzing) "Evaluating…" else "Best: ${state.evaluation?.bestMoveSan?.ifEmpty { "—" } ?: "—"}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            GlassBadge(text = "DEPTH ${state.evaluation?.depth ?: 2}", color = MaterialTheme.colorScheme.tertiary)
                        }
                        if (pvLineTokens.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                item {
                                    FilterChip(
                                        selected = pvStep == 0,
                                        onClick = { pvStep = 0 },
                                        label = { Text("Live", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                                itemsIndexed(pvLineTokens) { idx, san ->
                                    val stepTarget = idx + 1
                                    FilterChip(
                                        selected = pvStep == stepTarget,
                                        onClick = { pvStep = if (pvStep == stepTarget) 0 else stepTarget },
                                        label = { Text(san, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Board
        item {
            ChessBoardView(
                board = displayedBoard,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                checkmateEffect = checkmateEffect,
                captureEffect = captureEffect,
                visualSettings = BoardVisualSettings(showAttackHeatmap = showHeatmap),
                selectedSquare = if (pvStep == 0) state.selectedSquare else null,
                legalMoves = if (pvStep == 0) state.legalMoves else emptyList(),
                lastMove = if (pvStep == 0) state.lastMove else null,
                bestMoveArrow = if (pvStep == 0 && state.showBestArrow) state.evaluation?.bestMove else null,
                flipped = state.flipped,
                interactive = pvStep == 0,
                onSquareTap = { sq ->
                    pvStep = 0
                    onSquareTap(sq)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Replay Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { autoPlaying = false; pvStep = 0; onStepTo(0) }, enabled = state.cursorIndex > 0) {
                            Text("⏮", style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { autoPlaying = false; pvStep = 0; onStepTo(state.cursorIndex - 1) }, enabled = state.cursorIndex > 0) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Previous move")
                        }
                        IconButton(
                            onClick = {
                                pvStep = 0
                                if (state.cursorIndex >= state.moves.size && state.moves.isNotEmpty()) onStepTo(0)
                                autoPlaying = !autoPlaying
                            },
                            enabled = state.moves.isNotEmpty(),
                            modifier = Modifier.testTag("replay_play_pause")
                        ) {
                            Icon(if (autoPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = "Play/Pause replay", tint = MaterialTheme.colorScheme.primary)
                        }
                        Text("${state.cursorIndex}/${state.moves.size}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily), color = glass.subtleText)
                        IconButton(onClick = { autoPlaying = false; pvStep = 0; onStepTo(state.cursorIndex + 1) }, enabled = state.cursorIndex < state.moves.size) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Next move")
                        }
                        IconButton(onClick = { autoPlaying = false; pvStep = 0; onStepTo(state.moves.size) }, enabled = state.cursorIndex < state.moves.size) {
                            Text("⏭", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    if (state.moves.isNotEmpty()) {
                        val firstBlunder = remember(state.moves) {
                            state.moves.indexOfFirst { it.quality == MoveQuality.BLUNDER || it.quality == MoveQuality.MISTAKE }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(1400L to "0.5x", 900L to "1x", 450L to "2x").forEach { (ms, label) ->
                                FilterChip(selected = playbackSpeedMs == ms, onClick = { playbackSpeedMs = ms }, label = { Text(label, style = MaterialTheme.typography.labelSmall) })
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (firstBlunder >= 0) {
                                FilterChip(selected = false, onClick = { autoPlaying = false; onStepTo(firstBlunder + 1) }, label = { Text("Key Moment", style = MaterialTheme.typography.labelSmall) })
                            }
                        }
                    }
                }
            }
        }

        if (state.moves.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(state.moves) { idx, rec ->
                        val active = idx + 1 == state.cursorIndex
                        val qualityColor = rec.quality?.let { Color(it.colorHex) } ?: glass.subtleText
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else glass.panelBottom)
                                .border(1.dp, if (active) MaterialTheme.colorScheme.primary else glass.borderBottom, RoundedCornerShape(12.dp))
                                .clickable { pvStep = 0; onStepTo(idx + 1) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${if (idx % 2 == 0) "${idx / 2 + 1}." else ""}${rec.san}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
                            )
                            rec.quality?.let { q -> Text(text = q.badge, style = MaterialTheme.typography.labelSmall, color = qualityColor) }
                        }
                    }
                }
            }
        }

        if (state.reviewComputing || state.reviewSummary != null) {
            item {
                GameReviewCard(
                    review = state.reviewSummary,
                    isComputing = state.reviewComputing,
                    onRetryMistakes = { showMistakeDrill = true }
                )
            }
        }

        // Play AI From Here + Copy/Import Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onPlayFromPosition(displayedBoard.toFen()) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("play_from_analysis_btn")
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play AI From This Position")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            PgnExporter.copyToClipboard(context, "Monarch FEN", displayedBoard.toFen())
                            onNotify("FEN copied.")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Copy FEN", maxLines = 1) }
                    OutlinedButton(
                        onClick = {
                            PgnExporter.copyToClipboard(context, "Monarch Diagram", ChessPgnTools.toUnicodeDiagram(displayedBoard))
                            onNotify("Unicode board diagram copied.")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Diagram", maxLines = 1) }
                    OutlinedButton(
                        onClick = { showImportBox = !showImportBox },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Import", maxLines = 1) }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            PgnExporter.copyToClipboard(context, "Monarch Analysis PGN", exportPgn)
                            onNotify("PGN copied.")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy PGN")
                    }
                    OutlinedButton(
                        onClick = { PgnExporter.sharePgn(context, "Monarch Analysis PGN", exportPgn) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share PGN")
                    }
                }

                if (showImportBox) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = importText,
                                onValueChange = { importText = it },
                                label = { Text("Paste FEN or PGN moves") },
                                singleLine = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onImportFen(importText)
                                    showImportBox = false
                                    importText = ""
                                },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Load Position / Game") }
                        }
                    }
                }
            }
        }

        // AI Coach Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Grandmaster Coach", style = MaterialTheme.typography.titleMedium)
                        }
                        GlassBadge(text = "GEMINI", color = MaterialTheme.colorScheme.secondary)
                    }
                    when (coachState) {
                        is AiCoachState.Idle -> Text("Explain plans, motifs, and pawn structure for this board.", style = MaterialTheme.typography.bodySmall, color = glass.subtleText)
                        is AiCoachState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing…", style = MaterialTheme.typography.bodySmall)
                        }
                        is AiCoachState.Streaming -> Text(coachState.text, style = MaterialTheme.typography.bodyMedium)
                        is AiCoachState.Success -> Text(coachState.text, style = MaterialTheme.typography.bodyMedium)
                        is AiCoachState.Error -> Text(coachState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = onAskAiCoach,
                        shape = RoundedCornerShape(12.dp),
                        enabled = coachState !is AiCoachState.Loading && coachState !is AiCoachState.Streaming,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ask_ai_coach_button")
                    ) { Text("Ask AI Coach") }
                }
            }
        }
    }

    val drills = state.reviewSummary?.mistakeDrills.orEmpty()
    if (showMistakeDrill && drills.isNotEmpty()) {
        MistakeDrillDialog(
            drills = drills,
            boardTheme = boardTheme,
            pieceCustomization = pieceCustomization,
            checkmateEffect = checkmateEffect,
            captureEffect = captureEffect,
            onMoveSound = onMoveSound,
            onWrongSound = onWrongSound,
            onDismiss = { showMistakeDrill = false }
        )
    }
}
