package com.example.chess

import kotlin.math.abs

class ChessBoard(
    val squares: Array<Piece?> = Array(64) { null },
    val sideToMove: PieceColor = PieceColor.WHITE,
    val whiteCastleKing: Boolean = true,
    val whiteCastleQueen: Boolean = true,
    val blackCastleKing: Boolean = true,
    val blackCastleQueen: Boolean = true,
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val positionCounts: Map<String, Int> = emptyMap()
) {
    fun get(row: Int, col: Int): Piece? {
        if (row !in 0..7 || col !in 0..7) return null
        return squares[row * 8 + col]
    }

    fun get(sq: Square): Piece? = get(sq.row, sq.col)

    fun cloneSquares(): Array<Piece?> = squares.copyOf()

    fun findKing(color: PieceColor): Square? {
        for (i in 0 until 64) {
            val p = squares[i]
            if (p != null && p.type == PieceType.KING && p.color == color) {
                return Square(i / 8, i % 8)
            }
        }
        return null
    }

    fun positionKey(): String {
        val sb = StringBuilder(80)
        for (r in 0..7) {
            var empty = 0
            for (c in 0..7) {
                val p = get(r, c)
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r < 7) sb.append('/')
        }
        sb.append(if (sideToMove == PieceColor.WHITE) " w " else " b ")
        val castle = buildString {
            if (whiteCastleKing) append('K')
            if (whiteCastleQueen) append('Q')
            if (blackCastleKing) append('k')
            if (blackCastleQueen) append('q')
        }
        sb.append(castle.ifEmpty { "-" })
        sb.append(' ')
        sb.append(enPassantTarget?.toAlgebraic() ?: "-")
        return sb.toString()
    }

    fun toFen(): String = "${positionKey()} $halfMoveClock $fullMoveNumber"

    fun isSquareAttacked(target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnRow = if (byColor == PieceColor.WHITE) target.row + 1 else target.row - 1
        if (pawnRow in 0..7) {
            for (dc in intArrayOf(-1, 1)) {
                val pc = target.col + dc
                val p = get(pawnRow, pc)
                if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
            }
        }

        // Knight attacks
        for (d in KNIGHT_OFFSETS) {
            val p = get(target.row + d[0], target.col + d[1])
            if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val p = get(target.row + dr, target.col + dc)
                if (p != null && p.color == byColor && p.type == PieceType.KING) return true
            }
        }

        // Orthogonal rays (rook/queen)
        for (dir in ORTHO_DIRS) {
            var r = target.row + dir[0]
            var c = target.col + dir[1]
            while (r in 0..7 && c in 0..7) {
                val p = get(r, c)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dir[0]
                c += dir[1]
            }
        }

        // Diagonal rays (bishop/queen)
        for (dir in DIAG_DIRS) {
            var r = target.row + dir[0]
            var c = target.col + dir[1]
            while (r in 0..7 && c in 0..7) {
                val p = get(r, c)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dir[0]
                c += dir[1]
            }
        }

        return false
    }

    fun isInCheck(color: PieceColor = sideToMove): Boolean {
        val kingSq = findKing(color) ?: return false
        return isSquareAttacked(kingSq, color.opposite())
    }

    fun applyUnchecked(move: ChessMove, updateHistory: Boolean = true): ChessBoard {
        val next = cloneSquares()
        val moving = next[move.from.row * 8 + move.from.col]
            ?: return this

        next[move.from.row * 8 + move.from.col] = null

        // En passant capture removes the passed pawn
        if (move.isEnPassant) {
            val capturedPawnRow = if (moving.color == PieceColor.WHITE) move.to.row + 1 else move.to.row - 1
            next[capturedPawnRow * 8 + move.to.col] = null
        }

        // Place piece (or promoted piece)
        val placed = if (move.promotion != null) Piece(move.promotion, moving.color) else moving
        next[move.to.row * 8 + move.to.col] = placed

        // Castling rook movement
        if (move.isCastlingKingside) {
            val rankRow = move.from.row
            next[rankRow * 8 + 5] = next[rankRow * 8 + 7]
            next[rankRow * 8 + 7] = null
        } else if (move.isCastlingQueenside) {
            val rankRow = move.from.row
            next[rankRow * 8 + 3] = next[rankRow * 8 + 0]
            next[rankRow * 8 + 0] = null
        }

        // Castling rights updates
        var wck = whiteCastleKing
        var wcq = whiteCastleQueen
        var bck = blackCastleKing
        var bcq = blackCastleQueen

        if (moving.type == PieceType.KING) {
            if (moving.color == PieceColor.WHITE) {
                wck = false
                wcq = false
            } else {
                bck = false
                bcq = false
            }
        }
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) wck = false
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) wcq = false
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) bck = false
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) bcq = false

        // En passant square
        val nextEp = if (moving.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val nextHalfMove = if (moving.type == PieceType.PAWN || move.isCapture) 0 else halfMoveClock + 1
        val nextFullMove = if (sideToMove == PieceColor.BLACK) fullMoveNumber + 1 else fullMoveNumber

        val tempBoard = ChessBoard(
            squares = next,
            sideToMove = sideToMove.opposite(),
            whiteCastleKing = wck,
            whiteCastleQueen = wcq,
            blackCastleKing = bck,
            blackCastleQueen = bcq,
            enPassantTarget = nextEp,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            positionCounts = emptyMap()
        )

        return if (updateHistory) {
            val key = tempBoard.positionKey()
            val updatedCounts = positionCounts.toMutableMap()
            updatedCounts[key] = (updatedCounts[key] ?: 0) + 1
            ChessBoard(
                squares = next,
                sideToMove = tempBoard.sideToMove,
                whiteCastleKing = wck,
                whiteCastleQueen = wcq,
                blackCastleKing = bck,
                blackCastleQueen = bcq,
                enPassantTarget = nextEp,
                halfMoveClock = nextHalfMove,
                fullMoveNumber = nextFullMove,
                positionCounts = updatedCounts
            )
        } else {
            tempBoard
        }
    }

    fun generateLegalMoves(color: PieceColor = sideToMove): List<ChessMove> {
        val pseudo = mutableListOf<ChessMove>()
        val opp = color.opposite()

        for (r in 0..7) {
            for (c in 0..7) {
                val p = get(r, c) ?: continue
                if (p.color != color) continue
                val from = Square(r, c)

                when (p.type) {
                    PieceType.PAWN -> {
                        val dir = if (color == PieceColor.WHITE) -1 else 1
                        val startRow = if (color == PieceColor.WHITE) 6 else 1
                        val promoRow = if (color == PieceColor.WHITE) 0 else 7

                        val oneRow = r + dir
                        if (oneRow in 0..7 && get(oneRow, c) == null) {
                            if (oneRow == promoRow) {
                                addPromotions(pseudo, from, Square(oneRow, c), isCapture = false)
                            } else {
                                pseudo.add(ChessMove(from, Square(oneRow, c)))
                                val twoRow = r + 2 * dir
                                if (r == startRow && twoRow in 0..7 && get(twoRow, c) == null) {
                                    pseudo.add(ChessMove(from, Square(twoRow, c)))
                                }
                            }
                        }

                        for (dc in intArrayOf(-1, 1)) {
                            val tc = c + dc
                            if (oneRow in 0..7 && tc in 0..7) {
                                val targetPiece = get(oneRow, tc)
                                val to = Square(oneRow, tc)
                                if (targetPiece != null && targetPiece.color == opp) {
                                    if (oneRow == promoRow) {
                                        addPromotions(pseudo, from, to, isCapture = true)
                                    } else {
                                        pseudo.add(ChessMove(from, to, isCapture = true))
                                    }
                                } else if (enPassantTarget != null && enPassantTarget == to) {
                                    pseudo.add(ChessMove(from, to, isCapture = true, isEnPassant = true))
                                }
                            }
                        }
                    }

                    PieceType.KNIGHT -> {
                        for (d in KNIGHT_OFFSETS) {
                            val tr = r + d[0]
                            val tc = c + d[1]
                            if (tr in 0..7 && tc in 0..7) {
                                val tp = get(tr, tc)
                                if (tp == null || tp.color == opp) {
                                    pseudo.add(ChessMove(from, Square(tr, tc), isCapture = tp != null))
                                }
                            }
                        }
                    }

                    PieceType.BISHOP -> addSlidingMoves(pseudo, from, DIAG_DIRS, opp)
                    PieceType.ROOK -> addSlidingMoves(pseudo, from, ORTHO_DIRS, opp)
                    PieceType.QUEEN -> {
                        addSlidingMoves(pseudo, from, ORTHO_DIRS, opp)
                        addSlidingMoves(pseudo, from, DIAG_DIRS, opp)
                    }

                    PieceType.KING -> {
                        for (dr in -1..1) {
                            for (dc in -1..1) {
                                if (dr == 0 && dc == 0) continue
                                val tr = r + dr
                                val tc = c + dc
                                if (tr in 0..7 && tc in 0..7) {
                                    val tp = get(tr, tc)
                                    if (tp == null || tp.color == opp) {
                                        pseudo.add(ChessMove(from, Square(tr, tc), isCapture = tp != null))
                                    }
                                }
                            }
                        }

                        // Castling
                        if (color == PieceColor.WHITE && r == 7 && c == 4 && !isSquareAttacked(from, opp)) {
                            if (whiteCastleKing &&
                                get(7, 5) == null && get(7, 6) == null &&
                                get(7, 7)?.let { it.type == PieceType.ROOK && it.color == PieceColor.WHITE } == true &&
                                !isSquareAttacked(Square(7, 5), opp) &&
                                !isSquareAttacked(Square(7, 6), opp)
                            ) {
                                pseudo.add(ChessMove(from, Square(7, 6), isCastlingKingside = true))
                            }
                            if (whiteCastleQueen &&
                                get(7, 3) == null && get(7, 2) == null && get(7, 1) == null &&
                                get(7, 0)?.let { it.type == PieceType.ROOK && it.color == PieceColor.WHITE } == true &&
                                !isSquareAttacked(Square(7, 3), opp) &&
                                !isSquareAttacked(Square(7, 2), opp)
                            ) {
                                pseudo.add(ChessMove(from, Square(7, 2), isCastlingQueenside = true))
                            }
                        } else if (color == PieceColor.BLACK && r == 0 && c == 4 && !isSquareAttacked(from, opp)) {
                            if (blackCastleKing &&
                                get(0, 5) == null && get(0, 6) == null &&
                                get(0, 7)?.let { it.type == PieceType.ROOK && it.color == PieceColor.BLACK } == true &&
                                !isSquareAttacked(Square(0, 5), opp) &&
                                !isSquareAttacked(Square(0, 6), opp)
                            ) {
                                pseudo.add(ChessMove(from, Square(0, 6), isCastlingKingside = true))
                            }
                            if (blackCastleQueen &&
                                get(0, 3) == null && get(0, 2) == null && get(0, 1) == null &&
                                get(0, 0)?.let { it.type == PieceType.ROOK && it.color == PieceColor.BLACK } == true &&
                                !isSquareAttacked(Square(0, 3), opp) &&
                                !isSquareAttacked(Square(0, 2), opp)
                            ) {
                                pseudo.add(ChessMove(from, Square(0, 2), isCastlingQueenside = true))
                            }
                        }
                    }
                }
            }
        }

        return pseudo.filter { move ->
            val after = applyUnchecked(move, updateHistory = false)
            !after.isInCheck(color)
        }
    }

    private fun addPromotions(out: MutableList<ChessMove>, from: Square, to: Square, isCapture: Boolean) {
        for (type in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
            out.add(ChessMove(from, to, promotion = type, isCapture = isCapture))
        }
    }

    private fun addSlidingMoves(
        out: MutableList<ChessMove>,
        from: Square,
        dirs: Array<IntArray>,
        opp: PieceColor
    ) {
        for (d in dirs) {
            var r = from.row + d[0]
            var c = from.col + d[1]
            while (r in 0..7 && c in 0..7) {
                val tp = get(r, c)
                if (tp == null) {
                    out.add(ChessMove(from, Square(r, c)))
                } else {
                    if (tp.color == opp) {
                        out.add(ChessMove(from, Square(r, c), isCapture = true))
                    }
                    break
                }
                r += d[0]
                c += d[1]
            }
        }
    }

    fun legalMovesFrom(square: Square): List<ChessMove> =
        generateLegalMoves(sideToMove).filter { it.from == square }

    fun findLegalMove(from: Square, to: Square, promotion: PieceType? = null): ChessMove? {
        val candidates = generateLegalMoves(sideToMove).filter { it.from == from && it.to == to }
        if (candidates.isEmpty()) return null
        if (promotion != null) {
            return candidates.firstOrNull { it.promotion == promotion }
        }
        return candidates.firstOrNull { it.promotion == null || it.promotion == PieceType.QUEEN }
    }

    fun findLegalMoveByUci(uci: String): ChessMove? {
        val parsed = ChessMove.parseUci(uci) ?: return null
        return findLegalMove(parsed.first.first, parsed.first.second, parsed.second)
    }

    fun toSan(move: ChessMove): String {
        if (move.isCastlingKingside) {
            val after = applyUnchecked(move, updateHistory = false)
            return "O-O" + checkSuffix(after)
        }
        if (move.isCastlingQueenside) {
            val after = applyUnchecked(move, updateHistory = false)
            return "O-O-O" + checkSuffix(after)
        }
        val piece = get(move.from) ?: return move.toUci()
        val sb = StringBuilder()

        if (piece.type == PieceType.PAWN) {
            if (move.isCapture) {
                sb.append('a' + move.from.col)
                sb.append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=').append(move.promotion.sanSymbol)
            }
        } else {
            sb.append(piece.type.sanSymbol)
            val others = generateLegalMoves(sideToMove).filter {
                it.to == move.to && it.from != move.from && get(it.from)?.type == piece.type
            }
            if (others.isNotEmpty()) {
                val sameFile = others.any { it.from.col == move.from.col }
                val sameRank = others.any { it.from.row == move.from.row }
                if (!sameFile) {
                    sb.append('a' + move.from.col)
                } else if (!sameRank) {
                    sb.append(8 - move.from.row)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (move.isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }

        val after = applyUnchecked(move, updateHistory = false)
        sb.append(checkSuffix(after))
        return sb.toString()
    }

    private fun checkSuffix(after: ChessBoard): String {
        if (!after.isInCheck(after.sideToMove)) return ""
        return if (after.generateLegalMoves(after.sideToMove).isEmpty()) "#" else "+"
    }

    fun evaluateStatus(): GameStatus {
        val legal = generateLegalMoves(sideToMove)
        val inCheck = isInCheck(sideToMove)

        if (legal.isEmpty()) {
            return if (inCheck) {
                if (sideToMove == PieceColor.WHITE) GameStatus.CHECKMATE_BLACK_WINS
                else GameStatus.CHECKMATE_WHITE_WINS
            } else {
                GameStatus.STALEMATE
            }
        }

        if (halfMoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
        val key = positionKey()
        if ((positionCounts[key] ?: 0) >= 3) return GameStatus.DRAW_THREEFOLD_REPETITION
        if (isInsufficientMaterial()) return GameStatus.DRAW_INSUFFICIENT_MATERIAL

        return if (inCheck) GameStatus.CHECK else GameStatus.IN_PROGRESS
    }

    fun isInsufficientMaterial(): Boolean {
        val pieces = squares.filterNotNull().filter { it.type != PieceType.KING }
        if (pieces.isEmpty()) return true
        if (pieces.size == 1 && (pieces[0].type == PieceType.BISHOP || pieces[0].type == PieceType.KNIGHT)) {
            return true
        }
        if (pieces.size == 2 && pieces.all { it.type == PieceType.BISHOP }) {
            // Check same color square bishops
            val bishopCoords = mutableListOf<Int>()
            for (r in 0..7) {
                for (c in 0..7) {
                    if (get(r, c)?.type == PieceType.BISHOP) bishopCoords.add((r + c) % 2)
                }
            }
            if (bishopCoords.size == 2 && bishopCoords[0] == bishopCoords[1]) return true
        }
        return false
    }

    fun capturedBy(color: PieceColor): List<PieceType> {
        val starting = mapOf(
            PieceType.PAWN to 8,
            PieceType.KNIGHT to 2,
            PieceType.BISHOP to 2,
            PieceType.ROOK to 2,
            PieceType.QUEEN to 1
        )
        val targetColor = color.opposite()
        val remaining = mutableMapOf<PieceType, Int>()
        for (p in squares) {
            if (p != null && p.color == targetColor && p.type != PieceType.KING) {
                remaining[p.type] = (remaining[p.type] ?: 0) + 1
            }
        }
        val list = mutableListOf<PieceType>()
        for (type in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN)) {
            val missing = ((starting[type] ?: 0) - (remaining[type] ?: 0)).coerceAtLeast(0)
            repeat(missing) { list.add(type) }
        }
        return list
    }

    fun materialBalance(): Int {
        var white = 0
        var black = 0
        for (p in squares) {
            if (p == null || p.type == PieceType.KING) continue
            if (p.color == PieceColor.WHITE) white += p.type.value / 100
            else black += p.type.value / 100
        }
        return white - black
    }

    companion object {
        const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        private val KNIGHT_OFFSETS = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1),
            intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2),
            intArrayOf(2, -1), intArrayOf(2, 1)
        )
        private val ORTHO_DIRS = arrayOf(
            intArrayOf(-1, 0), intArrayOf(1, 0), intArrayOf(0, -1), intArrayOf(0, 1)
        )
        private val DIAG_DIRS = arrayOf(
            intArrayOf(-1, -1), intArrayOf(-1, 1), intArrayOf(1, -1), intArrayOf(1, 1)
        )

        fun fromFen(fen: String): ChessBoard {
            val parts = fen.trim().split(Regex("\\s+"))
            val boardPart = parts.getOrNull(0) ?: return fromFen(STARTING_FEN)
            val rows = boardPart.split('/')
            val arr = arrayOfNulls<Piece>(64)

            if (rows.size == 8) {
                for (r in 0..7) {
                    var c = 0
                    for (ch in rows[r]) {
                        if (ch.isDigit()) {
                            c += ch.digitToInt()
                        } else {
                            if (c in 0..7) {
                                arr[r * 8 + c] = Piece.fromFenChar(ch)
                            }
                            c++
                        }
                    }
                }
            }

            val side = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
            val castling = parts.getOrNull(2) ?: "KQkq"
            val ep = parts.getOrNull(3)?.takeIf { it != "-" }?.let { Square.fromAlgebraic(it) }
            val half = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val full = parts.getOrNull(5)?.toIntOrNull() ?: 1

            val b = ChessBoard(
                squares = arr,
                sideToMove = side,
                whiteCastleKing = 'K' in castling,
                whiteCastleQueen = 'Q' in castling,
                blackCastleKing = 'k' in castling,
                blackCastleQueen = 'q' in castling,
                enPassantTarget = ep,
                halfMoveClock = half,
                fullMoveNumber = full
            )
            return ChessBoard(
                squares = arr,
                sideToMove = side,
                whiteCastleKing = b.whiteCastleKing,
                whiteCastleQueen = b.whiteCastleQueen,
                blackCastleKing = b.blackCastleKing,
                blackCastleQueen = b.blackCastleQueen,
                enPassantTarget = ep,
                halfMoveClock = half,
                fullMoveNumber = full,
                positionCounts = mapOf(b.positionKey() to 1)
            )
        }

        fun buildPgn(
            whiteName: String,
            blackName: String,
            sans: List<String>,
            resultToken: String,
            event: String = "Monarch Chess Game",
            date: String = "2026.12.20"
        ): String {
            val header = buildString {
                appendLine("[Event \"$event\"]")
                appendLine("[Site \"Monarch Android\"]")
                appendLine("[Date \"$date\"]")
                appendLine("[White \"$whiteName\"]")
                appendLine("[Black \"$blackName\"]")
                appendLine("[Result \"$resultToken\"]")
                appendLine()
            }
            val body = buildString {
                var idx = 0
                var moveNum = 1
                while (idx < sans.size) {
                    append("$moveNum. ${sans[idx]}")
                    if (idx + 1 < sans.size) {
                        append(" ${sans[idx + 1]}")
                    }
                    if (idx + 2 < sans.size) append(" ")
                    idx += 2
                    moveNum++
                }
                if (sans.isNotEmpty()) append(" ")
                append(resultToken)
            }
            return header + body
        }

        fun formatMoveList(sans: List<String>): String {
            return buildString {
                var idx = 0
                var moveNum = 1
                while (idx < sans.size) {
                    append("$moveNum. ${sans[idx]}")
                    if (idx + 1 < sans.size) append(" ${sans[idx + 1]}")
                    if (idx + 2 < sans.size) append(" ")
                    idx += 2
                    moveNum++
                }
            }
        }
    }
}
