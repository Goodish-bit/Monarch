package com.example.viewmodel

import com.example.chess.BlunderCard
import com.example.chess.ChessAiEngine
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.ChessPgnTools
import com.example.chess.ChessPuzzle
import com.example.chess.GameReviewEngine
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.PuzzleCategory
import com.example.chess.PuzzleLibrary
import com.example.chess.Square
import com.example.chess.guessBlunderMotif
import com.example.data.AiCoachRepository
import com.example.data.AiCoachState
import com.example.data.MonarchRepository
import com.example.data.PreferencesManager
import com.example.data.SavedGame
import com.example.data.UserProfile
import com.example.util.ChessSoundManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class MonarchStudyDelegate(
    private val scope: CoroutineScope,
    private val repository: MonarchRepository?,
    private val aiCoachRepository: AiCoachRepository?,
    private val preferencesManager: PreferencesManager,
    private val soundManager: ChessSoundManager,
    private val currentUserId: String,
    private val profileProvider: () -> UserProfile,
    private val puzzleState: MutableStateFlow<PuzzleSessionState>,
    private val analysisState: MutableStateFlow<AnalysisState>,
    private val aiCoachState: MutableStateFlow<AiCoachState>,
    private val puzzleCoachState: MutableStateFlow<AiCoachState>,
    private val onToast: (String) -> Unit
) {
    private var rushTimerJob: Job? = null

    fun selectPuzzle(puzzle: ChessPuzzle, category: PuzzleCategory) {
        rushTimerJob?.cancel()
        val board = ChessBoard.fromFen(puzzle.fen)
        puzzleCoachState.value = AiCoachState.Idle
        puzzleState.value = PuzzleSessionState(
            puzzle = puzzle,
            category = category,
            board = board,
            feedbackMessage = "${puzzle.theme} · ${board.sideToMove.name.lowercase().replaceFirstChar { it.uppercase() }} to move"
        )
    }

    fun startTacticalRush() {
        val first = PuzzleLibrary.ALL.shuffled().first()
        val board = ChessBoard.fromFen(first.fen)
        puzzleCoachState.value = AiCoachState.Idle
        puzzleState.value = PuzzleSessionState(
            puzzle = first,
            category = PuzzleCategory.TACTICS,
            board = board,
            rushActive = true,
            rushScore = 0,
            rushStrikes = 0,
            rushSecondsLeft = 180,
            feedbackMessage = "Rush! Solve fast before 3 strikes."
        )
        rushTimerJob?.cancel()
        rushTimerJob = scope.launch {
            while (true) {
                delay(1000L)
                val p = puzzleState.value
                if (!p.rushActive) break
                val next = p.rushSecondsLeft - 1
                if (next <= 0) {
                    puzzleState.update {
                        it.copy(rushActive = false, rushSecondsLeft = 0, feedbackMessage = "Time's up! Rush score: ${it.rushScore}")
                    }
                    break
                } else {
                    puzzleState.update { it.copy(rushSecondsLeft = next) }
                }
            }
        }
    }

    fun onPuzzleSquareTap(square: Square) {
        val p = puzzleState.value
        if (p.solved) return
        val selected = p.selectedSquare
        if (selected != null) {
            val matching = p.legalMoves.filter { it.to == square }
            if (matching.isNotEmpty()) {
                val chosen = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
                checkPuzzleMove(chosen)
                return
            }
        }
        val piece = p.board.get(square)
        if (piece != null && piece.color == p.board.sideToMove) {
            puzzleState.update { it.copy(selectedSquare = square, legalMoves = p.board.legalMovesFrom(square)) }
        } else {
            puzzleState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    private fun checkPuzzleMove(move: ChessMove) {
        val p = puzzleState.value
        val expectedUci = p.puzzle.solutionUci.getOrNull(p.stepIndex) ?: return
        val uci = move.toUci()
        val matches = uci == expectedUci || (expectedUci.length == 4 && uci.startsWith(expectedUci))

        if (matches) {
            val nextBoard = p.board.applyUnchecked(move)
            val nextStep = p.stepIndex + 1
            if (nextStep >= p.puzzle.solutionUci.size) {
                soundManager.playPuzzleSolved()
                scope.launch { preferencesManager.recordPuzzleSolved() }
                val elapsed = ((System.currentTimeMillis() - p.startedAtMs) / 1000L).coerceAtLeast(1L)
                val profile = profileProvider()
                val isDaily = p.puzzle.id == PuzzleLibrary.dailyPuzzle().id && p.category == PuzzleCategory.DAILY
                val delta = if (p.failedAttempt) 6L else 14L
                repository?.let { repo ->
                    scope.launch {
                        repo.recordPuzzleSolved(
                            userId = currentUserId,
                            currentProfile = profile,
                            puzzleId = p.puzzle.id,
                            isDaily = isDaily,
                            dateKey = PuzzleLibrary.todayKey(),
                            attempts = (p.attempts + 1).toLong(),
                            elapsedSeconds = elapsed,
                            ratingDelta = delta
                        )
                    }
                }
                if (p.rushActive) {
                    puzzleState.update {
                        it.copy(
                            board = nextBoard,
                            lastMove = move,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            solved = true,
                            rushScore = p.rushScore + 1,
                            feedbackMessage = "Correct! +1 Rush point"
                        )
                    }
                    scope.launch {
                        delay(700L)
                        if (puzzleState.value.rushActive) {
                            val nextPuzzle = PuzzleLibrary.ALL.filter { it.id != p.puzzle.id }.random()
                            puzzleState.update {
                                it.copy(
                                    puzzle = nextPuzzle,
                                    board = ChessBoard.fromFen(nextPuzzle.fen),
                                    selectedSquare = null,
                                    legalMoves = emptyList(),
                                    lastMove = null,
                                    hintArrow = null,
                                    showHintText = false,
                                    stepIndex = 0,
                                    solved = false,
                                    failedAttempt = false,
                                    attempts = 0,
                                    startedAtMs = System.currentTimeMillis(),
                                    feedbackMessage = "${nextPuzzle.theme} · Keep the streak!"
                                )
                            }
                        }
                    }
                } else {
                    puzzleState.update {
                        it.copy(
                            board = nextBoard,
                            lastMove = move,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            hintArrow = null,
                            solved = true,
                            feedbackMessage = "Solved! +$delta Puzzle Elo · ${p.puzzle.explanation}"
                        )
                    }
                }
            } else {
                soundManager.playMove()
                puzzleState.update {
                    it.copy(
                        board = nextBoard,
                        lastMove = move,
                        stepIndex = nextStep,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedbackMessage = "Great move! Continue…"
                    )
                }
            }
        } else {
            soundManager.playPuzzleWrong()
            if (p.rushActive) {
                val strikes = p.rushStrikes + 1
                if (strikes >= 3) {
                    rushTimerJob?.cancel()
                    puzzleState.update {
                        it.copy(
                            rushActive = false,
                            rushStrikes = strikes,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedbackMessage = "3 strikes! Final Rush score: ${it.rushScore}"
                        )
                    }
                } else {
                    puzzleState.update {
                        it.copy(
                            rushStrikes = strikes,
                            attempts = it.attempts + 1,
                            failedAttempt = true,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedbackMessage = "Not quite! Strike $strikes/3"
                        )
                    }
                }
            } else {
                puzzleState.update {
                    it.copy(
                        attempts = it.attempts + 1,
                        failedAttempt = true,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedbackMessage = "Try again — look for a forcing move!"
                    )
                }
            }
        }
    }

    fun showPuzzleHint() {
        val p = puzzleState.value
        val expected = p.puzzle.solutionUci.getOrNull(p.stepIndex) ?: return
        puzzleState.update { it.copy(showHintText = true, hintArrow = p.board.findLegalMoveByUci(expected)) }
    }

    fun nextPuzzle() {
        val all = PuzzleLibrary.ALL
        val currentIdx = all.indexOfFirst { it.id == puzzleState.value.puzzle.id }
        val next = all[(currentIdx + 1) % all.size]
        selectPuzzle(next, next.category)
    }

    fun askAiPuzzleExplanation() {
        val p = puzzleState.value
        val coach = aiCoachRepository ?: run {
            puzzleCoachState.value = AiCoachState.Error("AI Coach requires Firebase AI Logic in this build.")
            return
        }
        val prompt = buildString {
            appendLine("Explain this chess puzzle clearly in 3 short sentences.")
            appendLine("Title: ${p.puzzle.title} (${p.puzzle.theme}, rating ${p.puzzle.rating})")
            appendLine("FEN: ${p.puzzle.fen}")
            appendLine("Winning move (UCI): ${p.puzzle.solutionUci.joinToString(" ")}")
            appendLine("State why the tactic works and what idea the player should remember.")
        }
        scope.launch {
            coach.streamAnalysis(prompt).collect { puzzleCoachState.value = it }
        }
    }

    fun openActiveGameInAnalysis(g: ActiveGameState) {
        val boards = g.boardSnapshots
        val moves = g.history
        analysisState.value = AnalysisState(
            boardHistory = boards,
            moves = moves,
            cursorIndex = boards.lastIndex,
            gameLabel = "Review vs ${g.opponentName}",
            flipped = g.playerColor == PieceColor.BLACK,
            reviewSummary = null,
            reviewComputing = boards.size >= 2 && moves.isNotEmpty()
        )
        aiCoachState.value = AiCoachState.Idle
        runAnalysisEngine()
        if (boards.size >= 2 && moves.isNotEmpty()) {
            computeReview(boards, moves, g.playerColor)
        }
    }

    fun openSavedGameInAnalysis(saved: SavedGame) {
        val (snaps, parsed) = if (saved.pgn.isNotBlank()) {
            ChessPgnTools.replayPgn(saved.pgn)
        } else {
            listOf(ChessBoard.fromFen(saved.fen)) to emptyList()
        }
        val moves = parsed.mapIndexed { idx, (mv, san) ->
            MoveRecord(san = san, uci = mv.toUci(), fenAfter = snaps.getOrNull(idx + 1)?.toFen() ?: saved.fen, move = mv)
        }
        val pColor = if (saved.playerColor == "BLACK") PieceColor.BLACK else PieceColor.WHITE
        analysisState.value = AnalysisState(
            boardHistory = snaps,
            moves = moves,
            cursorIndex = snaps.lastIndex,
            gameLabel = "${saved.result} vs ${saved.opponentName}",
            flipped = pColor == PieceColor.BLACK,
            linkedGameId = saved.id,
            reviewComputing = snaps.size >= 2 && moves.isNotEmpty()
        )
        aiCoachState.value = if (!saved.aiAnalysis.isNullOrBlank()) AiCoachState.Success(saved.aiAnalysis) else AiCoachState.Idle
        runAnalysisEngine()
        if (snaps.size >= 2 && moves.isNotEmpty()) {
            computeReview(snaps, moves, pColor)
        }
    }

    private fun computeReview(boards: List<ChessBoard>, moves: List<MoveRecord>, playerColor: PieceColor) {
        scope.launch {
            val summary = withContext(Dispatchers.Default) {
                GameReviewEngine.analyzeGame(boards, moves.map { it.move }, moves.map { it.san }, playerColor)
            }
            val gradedMoves = moves.mapIndexed { idx, rec -> rec.copy(quality = summary.moveGrades.getOrNull(idx)) }
            analysisState.update { it.copy(moves = gradedMoves, reviewSummary = summary, reviewComputing = false) }
            summary.mistakeDrills.take(5).forEach { drill ->
                preferencesManager.saveBlunderCard(
                    BlunderCard(
                        id = "blunder_${System.currentTimeMillis()}_${drill.plyIndex}",
                        fen = drill.boardBefore.toFen(),
                        playedSan = drill.sanPlayed,
                        bestMoveUci = drill.bestMove.toUci(),
                        bestMoveSan = drill.bestMoveSan,
                        motif = guessBlunderMotif(drill.boardBefore, drill.bestMove.toUci())
                    )
                )
            }
        }
    }

    fun onAnalysisSquareTap(square: Square) {
        val a = analysisState.value
        val selected = a.selectedSquare
        if (selected != null) {
            val matching = a.legalMoves.filter { it.to == square }
            if (matching.isNotEmpty()) {
                val move = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
                playAnalysisMove(move)
                return
            }
        }
        val piece = a.currentBoard.get(square)
        if (piece != null && piece.color == a.currentBoard.sideToMove) {
            analysisState.update { it.copy(selectedSquare = square, legalMoves = a.currentBoard.legalMovesFrom(square)) }
        } else {
            analysisState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    private fun playAnalysisMove(move: ChessMove) {
        val a = analysisState.value
        val currentBoard = a.currentBoard
        val beforeEval = a.evaluation
        val movedColor = currentBoard.sideToMove
        val san = currentBoard.toSan(move)
        val nextBoard = currentBoard.applyUnchecked(move)
        when {
            move.promotion != null -> soundManager.playPromotion()
            move.isCapture -> soundManager.playCapture()
            else -> soundManager.playMove()
        }
        val prefixBoards = a.boardHistory.take(a.cursorIndex + 1)
        val prefixMoves = a.moves.take(a.cursorIndex)
        val record = MoveRecord(san = san, uci = move.toUci(), fenAfter = nextBoard.toFen(), move = move)
        analysisState.update {
            it.copy(
                boardHistory = prefixBoards + nextBoard,
                moves = prefixMoves + record,
                cursorIndex = prefixBoards.size,
                selectedSquare = null,
                legalMoves = emptyList()
            )
        }
        scope.launch {
            analysisState.update { it.copy(analyzing = true) }
            val afterEval = withContext(Dispatchers.Default) { ChessAiEngine.analyzePosition(nextBoard, depth = 2) }
            val quality = beforeEval?.let {
                ChessAiEngine.classifyMove(it.scoreCentipawns, afterEval.scoreCentipawns, movedColor, it.bestMove?.toUci() == move.toUci())
            }
            analysisState.update { state ->
                val updated = state.moves.toMutableList()
                val idx = state.cursorIndex - 1
                if (idx in updated.indices) updated[idx] = updated[idx].copy(quality = quality)
                state.copy(moves = updated, evaluation = afterEval, analyzing = false)
            }
        }
    }

    fun importFenOrPgnToAnalysis(input: String) {
        val clean = input.trim()
        if (clean.split("/").size == 8 && !clean.contains("1.")) {
            val board = ChessBoard.fromFen(clean)
            analysisState.value = AnalysisState(boardHistory = listOf(board), gameLabel = "Imported Position")
            aiCoachState.value = AiCoachState.Idle
            runAnalysisEngine()
            return
        }
        val (snaps, parsed) = ChessPgnTools.replayPgn(clean)
        if (parsed.isEmpty()) {
            onToast("Enter a valid FEN or PGN move list.")
            return
        }
        val moves = parsed.mapIndexed { idx, (mv, san) ->
            MoveRecord(san = san, uci = mv.toUci(), fenAfter = snaps.getOrNull(idx + 1)?.toFen().orEmpty(), move = mv)
        }
        analysisState.value = AnalysisState(
            boardHistory = snaps,
            moves = moves,
            cursorIndex = snaps.lastIndex,
            gameLabel = "Imported PGN",
            reviewComputing = true
        )
        aiCoachState.value = AiCoachState.Idle
        runAnalysisEngine()
        computeReview(snaps, moves, PieceColor.WHITE)
    }

    fun analysisStepTo(index: Int) {
        val a = analysisState.value
        analysisState.update { it.copy(cursorIndex = index.coerceIn(0, a.boardHistory.lastIndex), selectedSquare = null, legalMoves = emptyList()) }
        runAnalysisEngine()
    }

    fun resetAnalysisBoard() {
        analysisState.value = AnalysisState()
        aiCoachState.value = AiCoachState.Idle
        runAnalysisEngine()
    }

    fun runAnalysisEngine() {
        val board = analysisState.value.currentBoard
        scope.launch {
            analysisState.update { it.copy(analyzing = true) }
            val eval = withContext(Dispatchers.Default) { ChessAiEngine.analyzePosition(board, depth = 2) }
            analysisState.update { it.copy(evaluation = eval, analyzing = false) }
        }
    }

    fun askAiCoachForAnalysis() {
        val a = analysisState.value
        val coach = aiCoachRepository ?: run {
            aiCoachState.value = AiCoachState.Error("AI Coach requires Firebase AI Logic in this build.")
            return
        }
        val movesStr = ChessBoard.formatMoveList(a.moves.take(a.cursorIndex).map { it.san })
        val prompt = buildString {
            appendLine("Analyze this chess position for an improving player.")
            appendLine("FEN: ${a.currentBoard.toFen()}")
            appendLine("Engine Eval: ${a.evaluation?.formatScore() ?: "0.0"} (Positive favors White)")
            a.evaluation?.bestMoveSan?.takeIf { it.isNotEmpty() }?.let { appendLine("Engine Best Move: $it") }
            if (movesStr.isNotEmpty()) appendLine("Moves played so far: $movesStr")
            appendLine("Give: (1) Position summary, (2) Key threat or tactical motif, (3) Best plan for the side to move.")
        }
        scope.launch {
            coach.streamAnalysis(prompt).collect { state ->
                aiCoachState.value = state
                if (state is AiCoachState.Success && a.linkedGameId != null) {
                    repository?.saveAiAnalysisForGame(currentUserId, a.linkedGameId, state.text)
                }
            }
        }
    }

    fun release() {
        rushTimerJob?.cancel()
    }
}
