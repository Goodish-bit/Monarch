package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.chess.ChessAiEngine
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.EvaluationResult
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max

private const val TAG = "BoardScannerRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class BoardScanResult(
    val isBoardDetected: Boolean,
    val fen: String,
    val parsedBoard: ChessBoard?,
    val sideToMove: PieceColor,
    val engineEval: EvaluationResult?,
    val recommendedMove: ChessMove?,
    val bestPieceLabel: String,
    val bestMoveSan: String,
    val fromAlgebraic: String,
    val toAlgebraic: String,
    val confidence: String,
    val reason: String,
    val boardNotes: String,
    val verifiedByEngine: Boolean
)

sealed interface BoardScanUiState {
    data object Idle : BoardScanUiState
    data object Analyzing : BoardScanUiState
    data class Success(val result: BoardScanResult) : BoardScanUiState
    data class Error(val message: String) : BoardScanUiState
}

class BoardScannerRepository {

    private val scanSchema = Schema.obj(
        properties = mapOf(
            "isBoardDetected" to Schema.boolean(
                description = "True if the image clearly shows a chess board with pieces, false otherwise."
            ),
            "fen" to Schema.string(
                description = "Exact FEN string describing the board state, e.g. 'rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR w - - 0 1'. Empty string if no board detected."
            ),
            "bestPiece" to Schema.string(
                description = "Short label of the recommended piece to move, e.g. 'White Knight (f3)' or 'Black Bishop (c5)'."
            ),
            "bestMoveSan" to Schema.string(
                description = "Standard Algebraic Notation of the best move, e.g. 'Nxe5' or 'Nf3'."
            ),
            "bestMoveFrom" to Schema.string(
                description = "Origin square coordinate in lowercase algebraic notation, e.g. 'f3'."
            ),
            "bestMoveTo" to Schema.string(
                description = "Destination square coordinate in lowercase algebraic notation, e.g. 'e5'."
            ),
            "confidence" to Schema.enumeration(
                values = listOf("High", "Medium", "Low"),
                description = "Recognition confidence based on lighting, angle, and piece visibility."
            ),
            "reason" to Schema.string(
                description = "Concise 1-2 sentence explanation of why this is the best move."
            ),
            "boardNotes" to Schema.string(
                description = "Brief note about any obscured/uncertain squares or camera tips. Empty string if clean."
            )
        )
    )

    private val scannerSystemInstruction = content {
        text(
            "You are a world-class chess computer-vision assistant. " +
                "Inspect photos of real-life physical or printed chessboards carefully, rank by rank from 8 down to 1, file by file from a to h. " +
                "Always double-check piece color, piece type (P/N/B/R/Q/K vs p/n/b/r/q/k), and ensure every rank sums to exactly 8 squares. " +
                "Recommend the single strongest legal move for the active player. " +
                "If no chessboard is visible, set isBoardDetected to false and explain briefly in boardNotes."
        )
    }

    private fun scanConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = scanSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = scanConfig(ThinkingLevel.LOW),
            systemInstruction = scannerSystemInstruction
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = scanConfig(ThinkingLevel.MINIMAL),
            systemInstruction = scannerSystemInstruction
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary scanner model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary scanner model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun scanBoard(
        rawBitmap: Bitmap,
        sideToMove: PieceColor,
        whiteAtBottom: Boolean
    ): Result<BoardScanResult> = withContext(Dispatchers.IO) {
        try {
            val preparedBitmap = downscaleBitmap(rawBitmap, maxDimension = 1024)
            val turnToken = if (sideToMove == PieceColor.WHITE) "w" else "b"
            val turnName = if (sideToMove == PieceColor.WHITE) "White" else "Black"
            val orientationNote = if (whiteAtBottom) {
                "The bottom edge of the board in the photo is White's side (rank 1 at the bottom, rank 8 at the top, a-file on the left)."
            } else {
                "The bottom edge of the board in the photo is Black's side (rank 8 at the bottom, rank 1 at the top, h-file on the left)."
            }

            val prompt = content {
                image(preparedBitmap)
                text(
                    "Read this real-life chessboard photo and identify the exact position as a valid FEN. " +
                        "$orientationNote " +
                        "Active side to move: $turnName ('$turnToken'). " +
                        "Pick the single strongest legal piece and move for $turnName, and explain briefly why."
                )
            }

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return@withContext Result.failure(IllegalStateException("Vision model returned an empty response."))
            }

            val json = JSONObject(jsonString)
            val detected = json.optBoolean("isBoardDetected", false)
            if (!detected) {
                val note = json.optString("boardNotes").ifBlank {
                    "No chessboard detected. Frame all 64 squares clearly with good lighting."
                }
                return@withContext Result.failure(IllegalStateException(note))
            }

            val rawFen = json.optString("fen").trim()
            val normalizedFen = normalizeFenWithTurn(rawFen, turnToken)
            val parsedBoard = safeParseFen(normalizedFen)

            val aiBestPiece = json.optString("bestPiece").trim()
            val aiBestSan = json.optString("bestMoveSan").trim()
            val aiFrom = json.optString("bestMoveFrom").trim().lowercase()
            val aiTo = json.optString("bestMoveTo").trim().lowercase()
            val confidence = json.optString("confidence", "Medium").ifBlank { "Medium" }
            val aiReason = json.optString("reason").trim()
            val notes = json.optString("boardNotes").trim()

            // Hybrid verification: verify mathematically with local ChessAiEngine if FEN is valid
            var evalResult: EvaluationResult? = null
            var verifiedMove: ChessMove? = null
            var verifiedSan = aiBestSan
            var verifiedFrom = aiFrom
            var verifiedTo = aiTo
            var verifiedPieceLabel = aiBestPiece
            var verifiedByEngine = false

            if (parsedBoard != null) {
                evalResult = withContext(Dispatchers.Default) {
                    ChessAiEngine.analyzePosition(parsedBoard, depth = 3)
                }
                val engineMove = evalResult.bestMove
                if (engineMove != null) {
                    verifiedMove = engineMove
                    verifiedSan = evalResult.bestMoveSan.ifBlank { aiBestSan }
                    verifiedFrom = engineMove.from.toAlgebraic()
                    verifiedTo = engineMove.to.toAlgebraic()
                    val movingPiece = parsedBoard.get(engineMove.from)
                    if (movingPiece != null) {
                        val colorLabel = if (movingPiece.color == PieceColor.WHITE) "White" else "Black"
                        val typeLabel = pieceTypeLabel(movingPiece.type)
                        verifiedPieceLabel = "$colorLabel $typeLabel ($verifiedFrom)"
                    }
                    verifiedByEngine = true
                }
            }

            val result = BoardScanResult(
                isBoardDetected = true,
                fen = normalizedFen,
                parsedBoard = parsedBoard,
                sideToMove = sideToMove,
                engineEval = evalResult,
                recommendedMove = verifiedMove ?: buildFallbackMove(aiFrom, aiTo),
                bestPieceLabel = verifiedPieceLabel.ifBlank { "Move $verifiedSan" },
                bestMoveSan = verifiedSan,
                fromAlgebraic = verifiedFrom,
                toAlgebraic = verifiedTo,
                confidence = confidence,
                reason = aiReason.ifBlank { "Strongest active move for $turnName based on piece activity and tactics." },
                boardNotes = notes,
                verifiedByEngine = verifiedByEngine
            )
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Board scan timed out", e)
            Result.failure(IllegalStateException("Board scan timed out. Please try again with a clearer photo."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Board scan failed", e)
            Result.failure(e)
        }
    }

    private fun downscaleBitmap(source: Bitmap, maxDimension: Int): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDimension) return source
        val scale = maxDimension.toFloat() / largest.toFloat()
        val width = (source.width * scale).toInt().coerceAtLeast(1)
        val height = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, width, height, true)
    }

    private fun normalizeFenWithTurn(rawFen: String, turnToken: String): String {
        if (rawFen.isBlank()) return ""
        val parts = rawFen.split(Regex("\\s+")).filter { it.isNotBlank() }
        val placement = parts.firstOrNull() ?: return ""
        val castling = parts.getOrNull(2)?.takeIf { it == "-" || it.all { c -> c in "KQkq" } } ?: "-"
        val enPassant = parts.getOrNull(3)?.takeIf { it == "-" || (it.length == 2 && it[0] in 'a'..'h' && it[1] in "36") } ?: "-"
        val halfMove = parts.getOrNull(4)?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        return "$placement $turnToken $castling $enPassant $halfMove $fullMove"
    }

    private fun safeParseFen(fen: String): ChessBoard? {
        if (fen.isBlank()) return null
        val placement = fen.substringBefore(' ')
        val ranks = placement.split('/')
        if (ranks.size != 8) return null
        for (rank in ranks) {
            var count = 0
            for (c in rank) {
                when {
                    c in '1'..'8' -> count += c - '0'
                    c in "pnbrqkPNBRQK" -> count += 1
                    else -> return null
                }
            }
            if (count != 8) return null
        }
        return runCatching {
            val board = ChessBoard.fromFen(fen)
            // Require both kings to be present for engine verification
            if (board.findKing(PieceColor.WHITE) == null || board.findKing(PieceColor.BLACK) == null) {
                null
            } else {
                board
            }
        }.getOrNull()
    }

    private fun buildFallbackMove(from: String, to: String): ChessMove? {
        val f = Square.fromAlgebraic(from) ?: return null
        val t = Square.fromAlgebraic(to) ?: return null
        return ChessMove(f, t)
    }

    private fun pieceTypeLabel(type: PieceType): String = when (type) {
        PieceType.KING -> "King"
        PieceType.QUEEN -> "Queen"
        PieceType.ROOK -> "Rook"
        PieceType.BISHOP -> "Bishop"
        PieceType.KNIGHT -> "Knight"
        PieceType.PAWN -> "Pawn"
    }
}
