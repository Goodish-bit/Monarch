package com.example.chess

import kotlin.math.abs
import kotlin.random.Random

object ChessAiEngine {
    private const val INF = 100_000
    private const val MATE_SCORE = 50_000

    // Piece-Square Tables from White's perspective (row 0 = rank 8, row 7 = rank 1)
    private val PAWN_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
        5, 5, 10, 27, 27, 10, 5, 5,
        0, 0, 0, 24, 24, 0, 0, 0,
        5, -5, -10, 0, 0, -10, -5, 5,
        5, 10, 10, -20, -20, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0
    )

    private val KNIGHT_PST = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -30, 0, 12, 16, 16, 12, 0, -30,
        -30, 6, 16, 22, 22, 16, 6, -30,
        -30, 0, 16, 22, 22, 16, 0, -30,
        -30, 6, 12, 16, 16, 12, 6, -30,
        -40, -20, 0, 6, 6, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50
    )

    private val BISHOP_PST = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 6, 12, 12, 6, 0, -10,
        -10, 6, 8, 12, 12, 8, 6, -10,
        -10, 0, 12, 12, 12, 12, 0, -10,
        -10, 10, 10, 10, 10, 10, 10, -10,
        -10, 6, 0, 0, 0, 0, 6, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    )

    private val ROOK_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        6, 12, 12, 12, 12, 12, 12, 6,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        0, 0, 0, 6, 6, 0, 0, 0
    )

    private val QUEEN_PST = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 6, 6, 6, 6, 0, -10,
        -5, 0, 6, 6, 6, 6, 0, -5,
        0, 0, 6, 6, 6, 6, 0, -5,
        -10, 5, 5, 5, 5, 5, 0, -10,
        -10, 0, 5, 0, 0, 0, 0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20
    )

    private val KING_MID_PST = intArrayOf(
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -10, -20, -20, -20, -20, -20, -20, -10,
        20, 20, 0, 0, 0, 0, 20, 20,
        20, 32, 10, 0, 0, 10, 32, 20
    )

    private val KING_END_PST = intArrayOf(
        -50, -40, -30, -20, -20, -30, -40, -50,
        -30, -20, -10, 0, 0, -10, -20, -30,
        -30, -10, 20, 30, 30, 20, -10, -30,
        -30, -10, 30, 40, 40, 30, -10, -30,
        -30, -10, 30, 40, 40, 30, -10, -30,
        -30, -10, 20, 30, 30, 20, -10, -30,
        -30, -30, 0, 0, 0, 0, -30, -30,
        -50, -30, -30, -30, -30, -30, -30, -50
    )

    fun evaluateStatic(board: ChessBoard, style: BotStyle = BotStyle.BALANCED): Int {
        var score = 0
        var nonPawnMaterial = 0
        var whiteBishops = 0
        var blackBishops = 0

        for (i in 0 until 64) {
            val p = board.squares[i] ?: continue
            if (p.type != PieceType.PAWN && p.type != PieceType.KING) {
                nonPawnMaterial += p.type.value
            }
            if (p.type == PieceType.BISHOP) {
                if (p.color == PieceColor.WHITE) whiteBishops++ else blackBishops++
            }
        }
        val isEndgame = nonPawnMaterial < 2600

        for (i in 0 until 64) {
            val p = board.squares[i] ?: continue
            val row = i / 8
            val col = i % 8
            val pstIndex = if (p.color == PieceColor.WHITE) i else (7 - row) * 8 + col
            val pstBonus = when (p.type) {
                PieceType.PAWN -> PAWN_PST[pstIndex]
                PieceType.KNIGHT -> KNIGHT_PST[pstIndex]
                PieceType.BISHOP -> BISHOP_PST[pstIndex]
                PieceType.ROOK -> ROOK_PST[pstIndex]
                PieceType.QUEEN -> QUEEN_PST[pstIndex]
                PieceType.KING -> if (isEndgame) KING_END_PST[pstIndex] else KING_MID_PST[pstIndex]
            }
            val value = p.type.value + pstBonus
            score += if (p.color == PieceColor.WHITE) value else -value
        }

        // Bishop pair bonus
        if (whiteBishops >= 2) score += 35
        if (blackBishops >= 2) score -= 35

        // Style modifier for personality bots
        if (style == BotStyle.ATTACKER) {
            // Reward active centralized pieces slightly
            val wk = board.findKing(PieceColor.WHITE)
            val bk = board.findKing(PieceColor.BLACK)
            if (wk != null && bk != null) {
                val centerPressure = (board.generateLegalMoves(PieceColor.WHITE).count { it.isCapture } -
                    board.generateLegalMoves(PieceColor.BLACK).count { it.isCapture }) * 8
                score += (centerPressure * style.aggressionWeight).toInt()
            }
        }

        return score
    }

    private fun moveOrderScore(board: ChessBoard, move: ChessMove): Int {
        var score = 0
        if (move.promotion != null) score += 900 + move.promotion.value
        if (move.isCapture) {
            val victim = board.get(move.to)?.type?.value ?: if (move.isEnPassant) 100 else 0
            val attacker = board.get(move.from)?.type?.value ?: 100
            score += 1000 + (victim * 10) - attacker
        }
        if (move.isCastlingKingside || move.isCastlingQueenside) score += 120
        return score
    }

    private fun orderMoves(board: ChessBoard, moves: List<ChessMove>): List<ChessMove> =
        moves.sortedByDescending { moveOrderScore(board, it) }

    fun chooseAiMove(
        board: ChessBoard,
        difficulty: AiDifficulty,
        style: BotStyle = BotStyle.BALANCED
    ): ChessMove? {
        val legal = board.generateLegalMoves(board.sideToMove)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal[0]

        // Forgiving blunder simulation for lower levels
        if (difficulty.blunderChance > 0 && Random.nextDouble() < difficulty.blunderChance) {
            return legal.random()
        }

        val ordered = orderMoves(board, legal)
        val maximizing = board.sideToMove == PieceColor.WHITE
        val scored = mutableListOf<Pair<ChessMove, Int>>()

        var alpha = -INF
        var beta = INF

        for (move in ordered) {
            val next = board.applyUnchecked(move, updateHistory = false)
            val eval = alphaBeta(
                board = next,
                depth = (difficulty.depth - 1).coerceAtLeast(0),
                alpha = alpha,
                beta = beta,
                maximizing = !maximizing,
                style = style,
                ply = 1
            )
            scored.add(move to eval)
            if (maximizing) {
                if (eval > alpha) alpha = eval
            } else {
                if (eval < beta) beta = eval
            }
        }

        val sorted = if (maximizing) scored.sortedByDescending { it.second }
        else scored.sortedBy { it.second }

        val bestScore = sorted.first().second
        if (difficulty.randomnessCentipawns <= 0) {
            return sorted.first().first
        }
        val pool = sorted.filter { abs(it.second - bestScore) <= difficulty.randomnessCentipawns }
        return pool.random().first
    }

    fun analyzePosition(board: ChessBoard, depth: Int = 2): EvaluationResult {
        val legal = board.generateLegalMoves(board.sideToMove)
        if (legal.isEmpty()) {
            val inCheck = board.isInCheck(board.sideToMove)
            val score = if (!inCheck) 0 else if (board.sideToMove == PieceColor.WHITE) -MATE_SCORE else MATE_SCORE
            val mate = if (!inCheck) null else 0
            return EvaluationResult(
                scoreCentipawns = score,
                mateInMoves = mate,
                bestMove = null,
                bestMoveSan = "",
                principalVariation = emptyList(),
                depth = depth
            )
        }

        val ordered = orderMoves(board, legal)
        val maximizing = board.sideToMove == PieceColor.WHITE
        var bestMove = ordered.first()
        var bestScore = if (maximizing) -INF else INF
        var alpha = -INF
        var beta = INF

        for (move in ordered) {
            val next = board.applyUnchecked(move, updateHistory = false)
            val eval = alphaBeta(
                board = next,
                depth = (depth - 1).coerceAtLeast(0),
                alpha = alpha,
                beta = beta,
                maximizing = !maximizing,
                style = BotStyle.BALANCED,
                ply = 1
            )
            if (maximizing) {
                if (eval > bestScore) {
                    bestScore = eval
                    bestMove = move
                }
                if (eval > alpha) alpha = eval
            } else {
                if (eval < bestScore) {
                    bestScore = eval
                    bestMove = move
                }
                if (eval < beta) beta = eval
            }
        }

        val mateIn = if (abs(bestScore) >= MATE_SCORE - 200) {
            val pliesToMate = MATE_SCORE - abs(bestScore)
            val movesToMate = ((pliesToMate + 1) / 2).coerceAtLeast(1)
            if (bestScore > 0) movesToMate else -movesToMate
        } else null

        val pv = buildPrincipalVariation(board, bestMove, depth = 3)
        return EvaluationResult(
            scoreCentipawns = bestScore.coerceIn(-9999, 9999),
            mateInMoves = mateIn,
            bestMove = bestMove,
            bestMoveSan = board.toSan(bestMove),
            principalVariation = pv,
            depth = depth
        )
    }

    private fun buildPrincipalVariation(board: ChessBoard, first: ChessMove, depth: Int): List<String> {
        val line = mutableListOf<String>()
        var current = board
        var nextMove: ChessMove? = first
        var remaining = depth
        while (nextMove != null && remaining > 0) {
            line.add(current.toSan(nextMove))
            current = current.applyUnchecked(nextMove, updateHistory = false)
            remaining--
            if (remaining > 0) {
                val legal = current.generateLegalMoves(current.sideToMove)
                nextMove = if (legal.isEmpty()) null else {
                    val ordered = orderMoves(current, legal)
                    val max = current.sideToMove == PieceColor.WHITE
                    ordered.maxByOrNull { m ->
                        val s = evaluateStatic(current.applyUnchecked(m, false))
                        if (max) s else -s
                    }
                }
            }
        }
        return line
    }

    private fun alphaBeta(
        board: ChessBoard,
        depth: Int,
        alpha: Int,
        beta: Int,
        maximizing: Boolean,
        style: BotStyle,
        ply: Int
    ): Int {
        val legal = board.generateLegalMoves(board.sideToMove)
        if (legal.isEmpty()) {
            return if (board.isInCheck(board.sideToMove)) {
                if (maximizing) -MATE_SCORE + ply else MATE_SCORE - ply
            } else {
                0
            }
        }
        if (depth == 0) {
            return quiescence(board, alpha, beta, maximizing, style, qDepth = 1)
        }

        val ordered = orderMoves(board, legal)
        var a = alpha
        var b = beta

        if (maximizing) {
            var value = -INF
            for (move in ordered) {
                val next = board.applyUnchecked(move, updateHistory = false)
                val eval = alphaBeta(next, depth - 1, a, b, false, style, ply + 1)
                if (eval > value) value = eval
                if (value > a) a = value
                if (b <= a) break
            }
            return value
        } else {
            var value = INF
            for (move in ordered) {
                val next = board.applyUnchecked(move, updateHistory = false)
                val eval = alphaBeta(next, depth - 1, a, b, true, style, ply + 1)
                if (eval < value) value = eval
                if (value < b) b = value
                if (b <= a) break
            }
            return value
        }
    }

    private fun quiescence(
        board: ChessBoard,
        alpha: Int,
        beta: Int,
        maximizing: Boolean,
        style: BotStyle,
        qDepth: Int
    ): Int {
        val standPat = evaluateStatic(board, style)
        if (qDepth <= 0) return standPat

        var a = alpha
        var b = beta
        if (maximizing) {
            if (standPat >= b) return b
            if (standPat > a) a = standPat
        } else {
            if (standPat <= a) return a
            if (standPat < b) b = standPat
        }

        val captures = orderMoves(board, board.generateLegalMoves(board.sideToMove).filter { it.isCapture })
        if (captures.isEmpty()) return standPat

        if (maximizing) {
            var value = standPat
            for (move in captures.take(6)) {
                val next = board.applyUnchecked(move, false)
                val score = quiescence(next, a, b, false, style, qDepth - 1)
                if (score > value) value = score
                if (value > a) a = value
                if (b <= a) break
            }
            return value
        } else {
            var value = standPat
            for (move in captures.take(6)) {
                val next = board.applyUnchecked(move, false)
                val score = quiescence(next, a, b, true, style, qDepth - 1)
                if (score < value) value = score
                if (value < b) b = score
                if (b <= a) break
            }
            return value
        }
    }

    fun classifyMove(beforeEvalCp: Int, afterEvalCp: Int, movedColor: PieceColor, isBestMove: Boolean): MoveQuality {
        val loss = if (movedColor == PieceColor.WHITE) {
            beforeEvalCp - afterEvalCp
        } else {
            afterEvalCp - beforeEvalCp
        }
        return when {
            isBestMove && loss <= 5 -> MoveQuality.BEST
            loss <= 25 -> MoveQuality.GOOD
            loss <= 75 -> MoveQuality.INACCURACY
            loss <= 180 -> MoveQuality.MISTAKE
            else -> MoveQuality.BLUNDER
        }
    }
}
