package com.example.chess

import kotlin.math.abs
import kotlin.random.Random

object ChessAiEngine {
    private const val INF = 100_000
    private const val MATE_SCORE = 50_000
    private const val SEARCH_TIME_BUDGET_MS = 850L

    private enum class Bound { EXACT, LOWER, UPPER }
    private data class TtEntry(val depth: Int, val score: Int, val bound: Bound, val bestUci: String?)

    // Piece-Square Tables from White's perspective (row 0 = rank 8, row 7 = rank 1)
    private val PAWN_PST = intArrayOf(
        0, 0, 0, 0, 0, 0, 0, 0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 32, 32, 20, 10, 10,
        5, 5, 12, 28, 28, 12, 5, 5,
        0, 0, 4, 24, 24, 4, 0, 0,
        5, -5, -10, 0, 0, -10, -5, 5,
        5, 10, 10, -20, -20, 10, 10, 5,
        0, 0, 0, 0, 0, 0, 0, 0
    )

    private val KNIGHT_PST = intArrayOf(
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -30, 0, 14, 18, 18, 14, 0, -30,
        -30, 6, 18, 24, 24, 18, 6, -30,
        -30, 0, 18, 24, 24, 18, 0, -30,
        -30, 6, 12, 16, 16, 12, 6, -30,
        -40, -20, 0, 6, 6, 0, -20, -40,
        -50, -40, -30, -30, -30, -30, -40, -50
    )

    private val BISHOP_PST = intArrayOf(
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 8, 12, 12, 8, 0, -10,
        -10, 6, 10, 14, 14, 10, 6, -10,
        -10, 0, 12, 14, 14, 12, 0, -10,
        -10, 10, 10, 10, 10, 10, 10, -10,
        -10, 6, 0, 0, 0, 0, 6, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    )

    private val ROOK_PST = intArrayOf(
        0, 0, 0, 4, 4, 0, 0, 0,
        8, 14, 14, 14, 14, 14, 14, 8,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        -5, 0, 0, 0, 0, 0, 0, -5,
        0, 0, 0, 8, 8, 0, 0, 0
    )

    private val QUEEN_PST = intArrayOf(
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10, 0, 0, 0, 0, 0, 0, -10,
        -10, 0, 6, 6, 6, 6, 0, -10,
        -5, 0, 6, 8, 8, 6, 0, -5,
        0, 0, 6, 8, 8, 6, 0, -5,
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
        20, 34, 12, 0, 0, 12, 34, 20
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

    // Curated principled opening book keyed by board-piece + castling FEN prefix
    private val OPENING_BOOK: Map<String, List<String>> = mapOf(
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq" to listOf("e2e4", "d2d4", "c2c4", "g1f3"),
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq" to listOf("c7c5", "e7e5", "e7e6", "c7c6"),
        "rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR b KQkq" to listOf("d7d5", "g8f6", "e7e6"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq" to listOf("g1f3", "b1c3", "f1c4"),
        "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq" to listOf("g1f3", "b1c3", "c2c3"),
        "rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq" to listOf("b8c6", "g8f6"),
        "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq" to listOf("f1b5", "f1c4", "d2d4"),
        "rnbqkbnr/ppp1pppp/8/3p4/3P4/8/PPP1PPPP/RNBQKBNR w KQkq" to listOf("c2c4", "c1f4", "g1f3"),
        "rnbqkb1r/pppppppp/5n2/8/3P4/8/PPP1PPPP/RNBQKBNR w KQkq" to listOf("c2c4", "c1f4", "g1f3"),
        "rnbqkb1r/pppppppp/5n2/8/2PP4/8/PP2PPPP/RNBQKBNR b KQkq" to listOf("e7e6", "g7g6", "c7c5"),
        "rnbqkbnr/pp1ppppp/2p5/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq" to listOf("d2d4", "b1c3"),
        "rnbqkbnr/pppp1ppp/4p3/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq" to listOf("d2d4", "g1f3")
    )

    private fun openingKey(board: ChessBoard): String {
        val parts = board.toFen().split(" ")
        return if (parts.size >= 3) "${parts[0]} ${parts[1]} ${parts[2]}" else board.toFen()
    }

    fun evaluateStatic(board: ChessBoard, style: BotStyle = BotStyle.BALANCED): Int {
        var score = 0
        var nonPawnMaterial = 0
        var whiteBishops = 0
        var blackBishops = 0
        val whitePawnsOnFile = IntArray(8)
        val blackPawnsOnFile = IntArray(8)
        var whiteKingSq = -1
        var blackKingSq = -1

        for (i in 0 until 64) {
            val p = board.squares[i] ?: continue
            val col = i % 8
            when (p.type) {
                PieceType.PAWN -> if (p.color == PieceColor.WHITE) whitePawnsOnFile[col]++ else blackPawnsOnFile[col]++
                PieceType.BISHOP -> {
                    nonPawnMaterial += p.type.value
                    if (p.color == PieceColor.WHITE) whiteBishops++ else blackBishops++
                }
                PieceType.KING -> if (p.color == PieceColor.WHITE) whiteKingSq = i else blackKingSq = i
                else -> nonPawnMaterial += p.type.value
            }
        }
        val isEndgame = nonPawnMaterial < 2600

        for (i in 0 until 64) {
            val p = board.squares[i] ?: continue
            val row = i / 8
            val col = i % 8
            val pstIndex = if (p.color == PieceColor.WHITE) i else (7 - row) * 8 + col
            var value = p.type.value + when (p.type) {
                PieceType.PAWN -> PAWN_PST[pstIndex]
                PieceType.KNIGHT -> KNIGHT_PST[pstIndex]
                PieceType.BISHOP -> BISHOP_PST[pstIndex]
                PieceType.ROOK -> ROOK_PST[pstIndex]
                PieceType.QUEEN -> QUEEN_PST[pstIndex]
                PieceType.KING -> if (isEndgame) KING_END_PST[pstIndex] else KING_MID_PST[pstIndex]
            }

            // Positional structure bonuses in O(1)
            when (p.type) {
                PieceType.PAWN -> {
                    val ownFiles = if (p.color == PieceColor.WHITE) whitePawnsOnFile else blackPawnsOnFile
                    val enemyFiles = if (p.color == PieceColor.WHITE) blackPawnsOnFile else whitePawnsOnFile
                    if (ownFiles[col] > 1) value -= 14 // Doubled pawn penalty
                    val hasNeighbor = (col > 0 && ownFiles[col - 1] > 0) || (col < 7 && ownFiles[col + 1] > 0)
                    if (!hasNeighbor) value -= 12 // Isolated pawn penalty
                    val enemyBlocking = enemyFiles[col] > 0 ||
                        (col > 0 && enemyFiles[col - 1] > 0) ||
                        (col < 7 && enemyFiles[col + 1] > 0)
                    if (!enemyBlocking) {
                        val advance = if (p.color == PieceColor.WHITE) 7 - row else row
                        value += advance * advance * 4 + (if (isEndgame) 22 else 8) // Passed pawn bonus
                    }
                }
                PieceType.ROOK -> {
                    val ownFiles = if (p.color == PieceColor.WHITE) whitePawnsOnFile else blackPawnsOnFile
                    val enemyFiles = if (p.color == PieceColor.WHITE) blackPawnsOnFile else whitePawnsOnFile
                    if (ownFiles[col] == 0) {
                        value += if (enemyFiles[col] == 0) 24 else 14 // Open or semi-open file
                    }
                    val seventhRank = if (p.color == PieceColor.WHITE) 1 else 6
                    if (row == seventhRank) value += 26 // Rook on 7th rank
                }
                PieceType.KNIGHT -> {
                    if (row in 2..5 && col in 2..5) {
                        // Central knight outpost shielded by pawn
                        val pawnRow = if (p.color == PieceColor.WHITE) row + 1 else row - 1
                        val supported = pawnRow in 0..7 && (
                            (col > 0 && board.get(pawnRow, col - 1) == Piece(PieceType.PAWN, p.color)) ||
                                (col < 7 && board.get(pawnRow, col + 1) == Piece(PieceType.PAWN, p.color))
                            )
                        if (supported) value += 22
                    }
                }
                PieceType.KING -> {
                    if (!isEndgame && (row == 0 || row == 7)) {
                        // Reward pawn shield in front of castled king
                        val shieldRow = if (p.color == PieceColor.WHITE) 6 else 1
                        for (dc in -1..1) {
                            val sc = col + dc
                            if (sc in 0..7 && board.get(shieldRow, sc) == Piece(PieceType.PAWN, p.color)) {
                                value += 12
                            }
                        }
                    }
                }
                else -> {}
            }

            score += if (p.color == PieceColor.WHITE) value else -value
        }

        // Bishop pair bonus
        if (whiteBishops >= 2) score += 38
        if (blackBishops >= 2) score -= 38

        // Style modifier using fast O(1) centralization & king pressure (no legal move generation!)
        if (style == BotStyle.ATTACKER && whiteKingSq >= 0 && blackKingSq >= 0) {
            val bkRow = blackKingSq / 8
            val bkCol = blackKingSq % 8
            var attackerPressure = 0
            for (i in 0 until 64) {
                val p = board.squares[i] ?: continue
                if (p.type == PieceType.PAWN || p.type == PieceType.KING) continue
                val distToEnemyKing = abs(i / 8 - bkRow) + abs(i % 8 - bkCol)
                if (p.color == PieceColor.WHITE && distToEnemyKing <= 4) attackerPressure += (5 - distToEnemyKing) * 4
            }
            score += ((attackerPressure * (style.aggressionWeight - 1f)).toInt())
        } else if (style == BotStyle.ENDGAME && isEndgame && whiteKingSq >= 0 && blackKingSq >= 0) {
            val wkCenter = abs(whiteKingSq / 8 - 3.5) + abs(whiteKingSq % 8 - 3.5)
            val bkCenter = abs(blackKingSq / 8 - 3.5) + abs(blackKingSq % 8 - 3.5)
            score += ((bkCenter - wkCenter) * 9.0).toInt()
        }

        return score
    }

    private fun moveOrderScore(
        board: ChessBoard,
        move: ChessMove,
        ttMoveUci: String?,
        killer1Uci: String?,
        killer2Uci: String?
    ): Int {
        val uci = move.toUci()
        if (uci == ttMoveUci) return 100_000
        var score = 0
        if (move.promotion != null) score += 9_000 + move.promotion.value
        if (move.isCapture) {
            val victim = board.get(move.to)?.type?.value ?: if (move.isEnPassant) 100 else 0
            val attacker = board.get(move.from)?.type?.value ?: 100
            score += 10_000 + (victim * 10) - attacker
        } else {
            if (uci == killer1Uci) score += 5_000
            else if (uci == killer2Uci) score += 4_500
        }
        if (move.isCastlingKingside || move.isCastlingQueenside) score += 260
        // Slight center-control bias for quiet moves
        if (move.to.row in 2..5 && move.to.col in 2..5) score += 35
        return score
    }

    private fun orderMoves(
        board: ChessBoard,
        moves: List<ChessMove>,
        ttMoveUci: String? = null,
        killer1Uci: String? = null,
        killer2Uci: String? = null
    ): List<ChessMove> =
        moves.sortedByDescending { moveOrderScore(board, it, ttMoveUci, killer1Uci, killer2Uci) }

    fun chooseAiMove(
        board: ChessBoard,
        difficulty: AiDifficulty,
        style: BotStyle = BotStyle.BALANCED
    ): ChessMove? {
        val legal = board.generateLegalMoves(board.sideToMove)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal[0]

        // Opening book for Club and higher levels during first 4 moves
        if (difficulty != AiDifficulty.BEGINNER && board.fullMoveNumber <= 4) {
            val bookMoves = OPENING_BOOK[openingKey(board)]
            if (!bookMoves.isNullOrEmpty()) {
                val matched = legal.filter { it.toUci() in bookMoves }
                if (matched.isNotEmpty()) {
                    return matched.random()
                }
            }
        }

        // Forgiving blunder simulation for lower levels
        if (difficulty.blunderChance > 0 && Random.nextDouble() < difficulty.blunderChance) {
            return legal.random()
        }

        val tt = HashMap<String, TtEntry>(4096)
        val killers = Array(12) { arrayOfNulls<String>(2) }
        val deadlineMs = System.currentTimeMillis() + SEARCH_TIME_BUDGET_MS
        val maximizing = board.sideToMove == PieceColor.WHITE

        var bestScored = listOf(legal.first() to 0)
        val targetDepth = difficulty.depth.coerceAtLeast(1)

        for (d in 1..targetDepth) {
            if (d > 1 && System.currentTimeMillis() >= deadlineMs) break
            val scored = mutableListOf<Pair<ChessMove, Int>>()
            val prevBestUci = bestScored.firstOrNull()?.first?.toUci()
            val ordered = orderMoves(board, legal, prevBestUci, killers[0][0], killers[0][1])
            var alpha = -INF
            var beta = INF
            var aborted = false

            for (move in ordered) {
                if (d > 1 && System.currentTimeMillis() >= deadlineMs) {
                    aborted = true
                    break
                }
                val next = board.applyUnchecked(move, updateHistory = false)
                val eval = alphaBeta(
                    board = next,
                    depth = d - 1,
                    alpha = alpha,
                    beta = beta,
                    maximizing = !maximizing,
                    style = style,
                    ply = 1,
                    tt = tt,
                    killers = killers,
                    deadlineMs = if (d > 1) deadlineMs else Long.MAX_VALUE
                )
                scored.add(move to eval)
                if (maximizing) {
                    if (eval > alpha) alpha = eval
                } else {
                    if (eval < beta) beta = eval
                }
            }
            if (!aborted && scored.isNotEmpty()) {
                bestScored = if (maximizing) scored.sortedByDescending { it.second }
                else scored.sortedBy { it.second }
            }
        }

        val bestScore = bestScored.first().second
        if (difficulty.randomnessCentipawns <= 0) {
            return bestScored.first().first
        }
        val pool = bestScored.filter { abs(it.second - bestScore) <= difficulty.randomnessCentipawns }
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

        val tt = HashMap<String, TtEntry>(2048)
        val killers = Array(12) { arrayOfNulls<String>(2) }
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
                ply = 1,
                tt = tt,
                killers = killers,
                deadlineMs = Long.MAX_VALUE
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

        val pv = buildPrincipalVariation(board, bestMove, depth = 4)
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
        ply: Int,
        tt: MutableMap<String, TtEntry>,
        killers: Array<Array<String?>>,
        deadlineMs: Long
    ): Int {
        val origAlpha = alpha
        val origBeta = beta
        val key = board.positionKey()
        val entry = tt[key]
        if (entry != null && entry.depth >= depth) {
            when (entry.bound) {
                Bound.EXACT -> return entry.score
                Bound.LOWER -> if (entry.score >= beta) return entry.score
                Bound.UPPER -> if (entry.score <= alpha) return entry.score
            }
        }

        val legal = board.generateLegalMoves(board.sideToMove)
        if (legal.isEmpty()) {
            return if (board.isInCheck(board.sideToMove)) {
                if (maximizing) -MATE_SCORE + ply else MATE_SCORE - ply
            } else {
                0
            }
        }
        if (depth <= 0 || System.currentTimeMillis() >= deadlineMs) {
            return quiescence(board, alpha, beta, maximizing, style, qDepth = 2)
        }

        val killerSlot = killers.getOrNull(ply.coerceIn(0, killers.lastIndex))
        val ordered = orderMoves(board, legal, entry?.bestUci, killerSlot?.get(0), killerSlot?.get(1))
        var a = alpha
        var b = beta
        var bestMoveUci: String? = null

        val result = if (maximizing) {
            var value = -INF
            for (move in ordered) {
                val next = board.applyUnchecked(move, updateHistory = false)
                val eval = alphaBeta(next, depth - 1, a, b, false, style, ply + 1, tt, killers, deadlineMs)
                if (eval > value) {
                    value = eval
                    bestMoveUci = move.toUci()
                }
                if (value > a) a = value
                if (b <= a) {
                    if (!move.isCapture && killerSlot != null) {
                        killerSlot[1] = killerSlot[0]
                        killerSlot[0] = move.toUci()
                    }
                    break
                }
            }
            value
        } else {
            var value = INF
            for (move in ordered) {
                val next = board.applyUnchecked(move, updateHistory = false)
                val eval = alphaBeta(next, depth - 1, a, b, true, style, ply + 1, tt, killers, deadlineMs)
                if (eval < value) {
                    value = eval
                    bestMoveUci = move.toUci()
                }
                if (value < b) b = value
                if (b <= a) {
                    if (!move.isCapture && killerSlot != null) {
                        killerSlot[1] = killerSlot[0]
                        killerSlot[0] = move.toUci()
                    }
                    break
                }
            }
            value
        }

        if (tt.size < 8192) {
            val bound = when {
                result <= origAlpha -> Bound.UPPER
                result >= origBeta -> Bound.LOWER
                else -> Bound.EXACT
            }
            tt[key] = TtEntry(depth, result, bound, bestMoveUci)
        }
        return result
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
                if (value < b) b = value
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
