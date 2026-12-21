package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.FilterChip
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.PieceCustomization
import com.example.chess.PuzzleLibrary
import com.example.chess.Square
import com.example.data.AiCoachState
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalEvalBar
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.util.PgnExporter
import com.example.viewmodel.AnalysisState

@Composable
fun AnalysisScreen(
    state: AnalysisState,
    coachState: AiCoachState,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    checkmateEffect: com.example.chess.CheckmateEffect = com.example.chess.CheckmateEffect.SLOW_TIME,
    captureEffect: com.example.chess.CaptureEffect = com.example.chess.CaptureEffect.SPARKS,
    onMoveSound: (Boolean) -> Unit = {},
    onWrongSound: () -> Unit = {},
    onSquareTap: (Square) -> Unit,
    onStepTo: (Int) -> Unit,
    onToggleArrow: () -> Unit,
    onFlip: () -> Unit,
    onReset: () -> Unit,
    onImportFen: (String) -> Unit,
    onAskAiCoach: () -> Unit,
    onNotify: (String) -> Unit,
    onOpenCameraScanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val glass = LocalGlassTokens.current
    var fenInput by remember { mutableStateOf("") }
    var showFenImport by remember { mutableStateOf(false) }
    var showMistakeDrill by remember { mutableStateOf(false) }
    var autoPlaying by remember { mutableStateOf(false) }
    var playbackSpeedMs by remember { mutableStateOf(900L) }

    LaunchedEffect(autoPlaying, state.cursorIndex, state.moves.size, playbackSpeedMs) {
        if (autoPlaying) {
            if (state.cursorIndex < state.moves.size) {
                delay(playbackSpeedMs)
                onStepTo(state.cursorIndex + 1)
            } else {
                autoPlaying = false
            }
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Analysis", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text(state.gameLabel, style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                }
                Row {
                    IconButton(onClick = onOpenCameraScanner, modifier = Modifier.testTag("analysis_camera_button")) {
                        Icon(
                            Icons.Outlined.CameraAlt,
                            contentDescription = "Scan real-life chessboard",
                            tint = MaterialTheme.colorScheme.primary
                        )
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

        // Eval Bar & Best Line
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalEvalBar(evaluation = state.evaluation)
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.analyzing) "Evaluating…" else "Best: ${state.evaluation?.bestMoveSan?.ifEmpty { "—" } ?: "—"}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                            val pvLine = state.evaluation?.principalVariation?.joinToString(" ").orEmpty()
                            if (pvLine.isNotEmpty()) {
                                Text(
                                    text = "Line: $pvLine",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = glass.subtleText
                                )
                            }
                        }
                        GlassBadge(text = "DEPTH ${state.evaluation?.depth ?: 2}", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }

        // Interactive Board
        item {
            ChessBoardView(
                board = state.currentBoard,
                theme = boardTheme,
                pieceCustomization = pieceCustomization,
                checkmateEffect = checkmateEffect,
                captureEffect = captureEffect,
                selectedSquare = state.selectedSquare,
                legalMoves = state.legalMoves,
                lastMove = state.lastMove,
                bestMoveArrow = if (state.showBestArrow) state.evaluation?.bestMove else null,
                flipped = state.flipped,
                onSquareTap = onSquareTap,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Navigation controls & Match Replay Theater
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { autoPlaying = false; onStepTo(0) }, enabled = state.cursorIndex > 0) {
                            Text("⏮", style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { autoPlaying = false; onStepTo(state.cursorIndex - 1) }, enabled = state.cursorIndex > 0) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Previous move")
                        }
                        IconButton(
                            onClick = {
                                if (state.cursorIndex >= state.moves.size && state.moves.isNotEmpty()) onStepTo(0)
                                autoPlaying = !autoPlaying
                            },
                            enabled = state.moves.isNotEmpty(),
                            modifier = Modifier.testTag("replay_play_pause")
                        ) {
                            Icon(
                                imageVector = if (autoPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (autoPlaying) "Pause replay" else "Play replay",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "${state.cursorIndex}/${state.moves.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = glass.subtleText
                        )
                        IconButton(onClick = { autoPlaying = false; onStepTo(state.cursorIndex + 1) }, enabled = state.cursorIndex < state.moves.size) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Next move")
                        }
                        IconButton(onClick = { autoPlaying = false; onStepTo(state.moves.size) }, enabled = state.cursorIndex < state.moves.size) {
                            Text("⏭", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    if (state.moves.isNotEmpty()) {
                        val firstBlunder = remember(state.moves) {
                            state.moves.indexOfFirst { it.quality == com.example.chess.MoveQuality.BLUNDER || it.quality == com.example.chess.MoveQuality.MISTAKE }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(1400L to "0.5x", 900L to "1x", 450L to "2x").forEach { (ms, label) ->
                                FilterChip(
                                    selected = playbackSpeedMs == ms,
                                    onClick = { playbackSpeedMs = ms },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (firstBlunder >= 0) {
                                FilterChip(
                                    selected = false,
                                    onClick = { autoPlaying = false; onStepTo(firstBlunder + 1) },
                                    label = { Text("Key Moment", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Move list with quality badges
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
                                .clickable { onStepTo(idx + 1) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${if (idx % 2 == 0) "${idx / 2 + 1}." else ""}${rec.san}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            rec.quality?.let { q ->
                                Text(text = q.badge, style = MaterialTheme.typography.labelSmall, color = qualityColor)
                            }
                        }
                    }
                }
            }
        }

        // Game Review & Accuracy Card (auto-generated for completed games)
        if (state.reviewComputing || state.reviewSummary != null) {
            item {
                com.example.ui.components.GameReviewCard(
                    review = state.reviewSummary,
                    isComputing = state.reviewComputing,
                    onRetryMistakes = { showMistakeDrill = true }
                )
            }
        }

        // AI Coach Card (Firebase AI Logic Gemini streaming)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Grandmaster Coach", style = MaterialTheme.typography.titleLarge)
                        }
                        GlassBadge(text = "GEMINI", color = MaterialTheme.colorScheme.secondary)
                    }

                    when (coachState) {
                        is AiCoachState.Idle -> Text(
                            text = "Ask the AI Coach to explain king safety, tactical motifs, pawn structure, and the best plan for this exact board.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText
                        )
                        is AiCoachState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Analyzing position…", style = MaterialTheme.typography.bodyMedium)
                        }
                        is AiCoachState.Streaming -> Text(coachState.text, style = MaterialTheme.typography.bodyMedium)
                        is AiCoachState.Success -> Text(coachState.text, style = MaterialTheme.typography.bodyMedium)
                        is AiCoachState.Error -> Text(coachState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = onAskAiCoach,
                        shape = CircleShape,
                        enabled = coachState !is AiCoachState.Loading && coachState !is AiCoachState.Streaming,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ask_ai_coach_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze Position with AI Coach")
                    }
                }
            }
        }

        // Export PGN / Import FEN actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            PgnExporter.copyToClipboard(context, "Monarch Analysis PGN", exportPgn)
                            onNotify("PGN copied to clipboard.")
                        },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy PGN")
                    }
                    OutlinedButton(
                        onClick = { PgnExporter.sharePgn(context, "Monarch Analysis PGN", exportPgn) },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export")
                    }
                    OutlinedButton(
                        onClick = { showFenImport = !showFenImport },
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("FEN")
                    }
                }

                if (showFenImport) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = fenInput,
                                onValueChange = { fenInput = it },
                                label = { Text("Paste FEN string") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onImportFen(fenInput)
                                    showFenImport = false
                                    fenInput = ""
                                },
                                shape = CircleShape,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Load Position")
                            }
                        }
                    }
                }
            }
        }
    }

    val drills = state.reviewSummary?.mistakeDrills.orEmpty()
    if (showMistakeDrill && drills.isNotEmpty()) {
        com.example.ui.components.MistakeDrillDialog(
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
