package com.example.viewmodel

import com.example.chess.AiDifficulty
import com.example.chess.ChessBoard
import com.example.chess.ChessBot
import com.example.chess.ChessMove
import com.example.chess.ChessPuzzle
import com.example.chess.ChessVariant
import com.example.chess.EvaluationResult
import com.example.chess.GameReviewSummary
import com.example.chess.GameStatus
import com.example.chess.MoveQuality
import com.example.chess.OddsMode
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.PuzzleCategory
import com.example.chess.PuzzleLibrary
import com.example.chess.Square
import com.example.chess.TimeControl
import com.example.chess.isGameOver

enum class ActiveGameMode {
    AI,
    ONLINE,
    PASS_AND_PLAY
}

data class MoveRecord(
    val san: String,
    val uci: String,
    val fenAfter: String,
    val move: ChessMove,
    val quality: MoveQuality? = null
)

data class ActiveGameState(
    val mode: ActiveGameMode = ActiveGameMode.AI,
    val board: ChessBoard = ChessBoard.fromFen(ChessBoard.STARTING_FEN),
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val playerColor: PieceColor = PieceColor.WHITE,
    val player1Name: String = "Player 1",
    val opponentName: String = "Astra",
    val opponentRating: Int = 1250,
    val bot: ChessBot? = null,
    val difficulty: AiDifficulty = AiDifficulty.INTERMEDIATE,
    val timeControl: TimeControl = TimeControl.BLITZ_5_0,
    val whiteClockMs: Long = 300_000L,
    val blackClockMs: Long = 300_000L,
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val lastMove: ChessMove? = null,
    val history: List<MoveRecord> = emptyList(),
    val boardSnapshots: List<ChessBoard> = listOf(ChessBoard.fromFen(ChessBoard.STARTING_FEN)),
    val flipped: Boolean = false,
    val thinking: Boolean = false,
    val showEvalBar: Boolean = false,
    val liveEval: EvaluationResult? = null,
    val hintMove: ChessMove? = null,
    val pendingPromotion: Pair<Square, Square>? = null,
    val pendingConfirmMove: ChessMove? = null,
    val onlineRoomCode: String? = null,
    val onlineStatus: String = "",
    val onlineDrawOfferedBy: String = "",
    val gameOverTitle: String? = null,
    val gameOverReason: String? = null,
    val resultRecorded: Boolean = false,
    val lastRatingDelta: Long = 0L,
    val premove: Pair<Square, Square>? = null,
    val premoveQueue: List<Pair<Square, Square>> = emptyList(),
    val variant: ChessVariant = ChessVariant.STANDARD,
    val oddsMode: OddsMode = OddsMode.STANDARD,
    val bossIndex: Int = -1,
    val customIncrementMs: Long? = null,
    val berserkActive: Boolean = false,
    val capturedByWhite: List<PieceType> = emptyList(),
    val capturedByBlack: List<PieceType> = emptyList(),
    val userArrows: List<Pair<Square, Square>> = emptyList(),
    val reactionMessage: String? = null,
    val whiteChecksGiven: Int = 0,
    val blackChecksGiven: Int = 0,
    val whitePocket: List<PieceType> = emptyList(),
    val blackPocket: List<PieceType> = emptyList(),
    val selectedPocketPiece: PieceType? = null,
    val burstEmoji: String? = null,
    val burstSeq: Int = 0,
    val tournamentP1Id: String? = null,
    val tournamentP2Id: String? = null
) {
    fun buildPgn(playerName: String): String {
        val white = if (playerColor == PieceColor.WHITE) {
            if (mode == ActiveGameMode.PASS_AND_PLAY) player1Name else playerName
        } else opponentName
        val black = if (playerColor == PieceColor.WHITE) {
            opponentName
        } else {
            if (mode == ActiveGameMode.PASS_AND_PLAY) player1Name else playerName
        }
        val resultToken = when {
            status == GameStatus.CHECKMATE_WHITE_WINS -> "1-0"
            status == GameStatus.CHECKMATE_BLACK_WINS -> "0-1"
            gameOverTitle == "White Wins" -> "1-0"
            gameOverTitle == "Black Wins" -> "0-1"
            gameOverTitle == "Victory" && playerColor == PieceColor.WHITE -> "1-0"
            gameOverTitle == "Victory" && playerColor == PieceColor.BLACK -> "0-1"
            gameOverTitle == "Defeat" && playerColor == PieceColor.WHITE -> "0-1"
            gameOverTitle == "Defeat" && playerColor == PieceColor.BLACK -> "1-0"
            status.isGameOver() || gameOverTitle == "Draw" -> "1/2-1/2"
            else -> "*"
        }
        return ChessBoard.buildPgn(
            whiteName = white,
            blackName = black,
            sans = history.map { it.san },
            resultToken = resultToken,
            event = if (mode == ActiveGameMode.ONLINE) "Monarch Chess Online" else "Monarch Chess vs $opponentName",
            date = PuzzleLibrary.todayPgnDate()
        )
    }
}

data class PuzzleSessionState(
    val puzzle: ChessPuzzle = PuzzleLibrary.dailyPuzzle(),
    val category: PuzzleCategory = PuzzleCategory.DAILY,
    val board: ChessBoard = ChessBoard.fromFen(PuzzleLibrary.dailyPuzzle().fen),
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val lastMove: ChessMove? = null,
    val hintArrow: ChessMove? = null,
    val showHintText: Boolean = false,
    val stepIndex: Int = 0,
    val solved: Boolean = false,
    val failedAttempt: Boolean = false,
    val attempts: Int = 0,
    val startedAtMs: Long = System.currentTimeMillis(),
    val rushActive: Boolean = false,
    val rushScore: Int = 0,
    val rushStrikes: Int = 0,
    val rushSecondsLeft: Int = 180,
    val feedbackMessage: String = "Find the best move."
)

data class AnalysisState(
    val boardHistory: List<ChessBoard> = listOf(ChessBoard.fromFen(ChessBoard.STARTING_FEN)),
    val moves: List<MoveRecord> = emptyList(),
    val cursorIndex: Int = 0,
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val evaluation: EvaluationResult? = null,
    val analyzing: Boolean = false,
    val showBestArrow: Boolean = true,
    val flipped: Boolean = false,
    val gameLabel: String = "Free Analysis Board",
    val linkedGameId: String? = null,
    val reviewSummary: GameReviewSummary? = null,
    val reviewComputing: Boolean = false
) {
    val currentBoard: ChessBoard get() = boardHistory.getOrElse(cursorIndex) { ChessBoard.fromFen(ChessBoard.STARTING_FEN) }
    val lastMove: ChessMove? get() = if (cursorIndex > 0) moves.getOrNull(cursorIndex - 1)?.move else null
}
