package com.example.chess

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

enum class AmbientLoop(val displayName: String, val subtitle: String, val accentColor: Color) {
    OFF("Off", "Silent focus", Color(0xFF94A3B8)),
    RAIN("Rain", "Soft steady rainfall", Color(0xFF60A5FA)),
    CLOCK_TICK("Clock", "Gentle tournament pulse", Color(0xFFFBBF24)),
    SYNTH_PULSE("Synth", "Deep ambient drone", Color(0xFFA78BFA)),
    SOFT_LOFI("Lo-Fi", "Warm hypnotic chords", Color(0xFF34D399));

    companion object {
        fun fromNameSafe(name: String): AmbientLoop =
            entries.firstOrNull { it.name == name } ?: OFF
    }
}

data class BlunderCard(
    val id: String,
    val fen: String,
    val playedSan: String,
    val bestMoveUci: String,
    val bestMoveSan: String,
    val motif: String,
    val intervalDays: Int = 1,
    val nextReviewMs: Long = 0L,
    val streak: Int = 0
) {
    fun encode(): String = listOf(
        id,
        fen,
        playedSan.replace("|", ""),
        bestMoveUci,
        bestMoveSan.replace("|", ""),
        motif.replace("|", ""),
        intervalDays.toString(),
        nextReviewMs.toString(),
        streak.toString()
    ).joinToString(";;")

    companion object {
        fun decode(raw: String): BlunderCard? {
            val p = raw.split(";;")
            if (p.size < 9) return null
            return BlunderCard(
                id = p[0],
                fen = p[1],
                playedSan = p[2],
                bestMoveUci = p[3],
                bestMoveSan = p[4],
                motif = p[5],
                intervalDays = p[6].toIntOrNull() ?: 1,
                nextReviewMs = p[7].toLongOrNull() ?: 0L,
                streak = p[8].toIntOrNull() ?: 0
            )
        }
    }
}

data class RepertoireNode(
    val id: String,
    val name: String,
    val color: PieceColor,
    val lineMovesSan: List<String>,
    val masteryPct: Int = 0
) {
    fun encode(): String = listOf(
        id,
        name.replace(";;", " "),
        color.name,
        lineMovesSan.joinToString(" "),
        masteryPct.toString()
    ).joinToString(";;")

    companion object {
        fun decode(raw: String): RepertoireNode? {
            val p = raw.split(";;")
            if (p.size < 5) return null
            return RepertoireNode(
                id = p[0],
                name = p[1],
                color = if (p[2] == "BLACK") PieceColor.BLACK else PieceColor.WHITE,
                lineMovesSan = p[3].split(" ").filter { it.isNotBlank() },
                masteryPct = (p[4].toIntOrNull() ?: 0).coerceIn(0, 100)
            )
        }

        val DEFAULTS: List<RepertoireNode> = listOf(
            RepertoireNode("rep_italian", "Italian Mainline", PieceColor.WHITE, listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5"), 65),
            RepertoireNode("rep_london", "London System", PieceColor.WHITE, listOf("d4", "d5", "Bf4", "Nf6", "e3", "e6"), 40),
            RepertoireNode("rep_sicilian", "Sicilian Defense", PieceColor.BLACK, listOf("e4", "c5", "Nf3", "d6", "d4", "cxd4"), 55),
            RepertoireNode("rep_caro", "Caro-Kann", PieceColor.BLACK, listOf("e4", "c6", "d4", "d5", "Nc3", "dxe4"), 30)
        )
    }
}

data class OpeningStat(
    val name: String,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0
) {
    val total: Int get() = wins + losses + draws
    val winRatePct: Int get() = if (total == 0) 0 else (wins * 100) / total

    fun encode(): String = "${name.replace(";;", " ")};;$wins;;$losses;;$draws"

    companion object {
        fun decode(raw: String): OpeningStat? {
            val p = raw.split(";;")
            if (p.size < 4) return null
            return OpeningStat(
                name = p[0],
                wins = p[1].toIntOrNull() ?: 0,
                losses = p[2].toIntOrNull() ?: 0,
                draws = p[3].toIntOrNull() ?: 0
            )
        }
    }
}

data class EndgameSparringScenario(
    val id: String,
    val title: String,
    val difficulty: String,
    val fen: String,
    val goal: String,
    val accentColor: Color
)

object EndgameSparringLibrary {
    val SCENARIOS: List<EndgameSparringScenario> = listOf(
        EndgameSparringScenario(
            id = "spar_kq",
            title = "K+Q vs K",
            difficulty = "Easy",
            fen = "4k3/8/8/8/8/4K3/8/3Q4 w - - 0 1",
            goal = "Drive the lone king to the edge and deliver checkmate without stalemate.",
            accentColor = Color(0xFF34D399)
        ),
        EndgameSparringScenario(
            id = "spar_kr",
            title = "K+R vs K",
            difficulty = "Medium",
            fen = "4k3/8/8/8/8/4K3/8/R7 w - - 0 1",
            goal = "Cut the king off by rank or file and box it in with your king and rook.",
            accentColor = Color(0xFF38BDF8)
        ),
        EndgameSparringScenario(
            id = "spar_lucena",
            title = "Lucena Rook",
            difficulty = "Hard",
            fen = "1K1k4/1P6/8/8/8/8/r7/3R4 w - - 0 1",
            goal = "Build the bridge with your rook to shield the king and promote b8=Q.",
            accentColor = Color(0xFFFBBF24)
        ),
        EndgameSparringScenario(
            id = "spar_passed_pawn",
            title = "Passed Pawn Race",
            difficulty = "Medium",
            fen = "8/8/4k3/8/4P3/4K3/8/8 w - - 0 1",
            goal = "Keep your king in front of the pawn and seize key opposition squares.",
            accentColor = Color(0xFFA78BFA)
        )
    )
}

data class TournamentPlayer(
    val id: String,
    val name: String,
    val rating: Int,
    val isHuman: Boolean = false,
    val bot: ChessBot? = null
)

data class TournamentMatch(
    val id: String,
    val round: Int, // 0 = QF or SF, 1 = SF or Final, 2 = Final
    val index: Int,
    val p1: TournamentPlayer? = null,
    val p2: TournamentPlayer? = null,
    val winnerId: String? = null
) {
    val winner: TournamentPlayer?
        get() = when (winnerId) {
            p1?.id -> p1
            p2?.id -> p2
            else -> null
        }
    val involvesHuman: Boolean get() = p1?.isHuman == true || p2?.isHuman == true
    val isReady: Boolean get() = p1 != null && p2 != null && winnerId == null
}

data class TournamentBracket(
    val title: String,
    val size: Int, // 4 or 8
    val matches: List<TournamentMatch>,
    val championId: String? = null
) {
    val totalRounds: Int get() = if (size == 8) 3 else 2

    fun roundLabel(round: Int): String = when {
        size == 4 && round == 0 -> "Semifinals"
        size == 4 && round == 1 -> "Final"
        size == 8 && round == 0 -> "Quarterfinals"
        size == 8 && round == 1 -> "Semifinals"
        else -> "Final"
    }

    fun advanceWinner(matchId: String, winnerId: String): TournamentBracket {
        val updated = matches.map { if (it.id == matchId) it.copy(winnerId = winnerId) else it }.toMutableList()
        val match = updated.firstOrNull { it.id == matchId } ?: return this
        val winner = match.winner ?: return this

        if (match.round == totalRounds - 1) {
            return copy(matches = updated, championId = winner.id)
        }

        val nextRound = match.round + 1
        val nextIndex = match.index / 2
        val targetSlotIdx = updated.indexOfFirst { it.round == nextRound && it.index == nextIndex }
        if (targetSlotIdx >= 0) {
            val target = updated[targetSlotIdx]
            updated[targetSlotIdx] = if (match.index % 2 == 0) {
                target.copy(p1 = winner)
            } else {
                target.copy(p2 = winner)
            }
        }
        return copy(matches = updated)
    }

    /** Auto-simulates any ready AI-vs-AI matches so the player only plays their own bracket path. */
    fun simulateBotMatches(): TournamentBracket {
        var current = this
        var changed = true
        while (changed) {
            changed = false
            val aiMatch = current.matches.firstOrNull { it.isReady && !it.involvesHuman }
            if (aiMatch != null) {
                val p1 = aiMatch.p1!!
                val p2 = aiMatch.p2!!
                val diff = (p1.rating - p2.rating).coerceIn(-600, 600)
                val p1Chance = 0.5 + (diff / 1400.0)
                val winner = if (kotlin.random.Random.nextDouble() < p1Chance) p1 else p2
                current = current.advanceWinner(aiMatch.id, winner.id)
                changed = true
            }
        }
        return current
    }

    companion object {
        fun create(playerName: String, playerRating: Int, size: Int): TournamentBracket {
            val actualSize = if (size == 8) 8 else 4
            val human = TournamentPlayer("human", playerName.ifBlank { "You" }, playerRating, isHuman = true)
            val bots = FamousBots.ALL.shuffled().take(actualSize - 1).mapIndexed { i, bot ->
                TournamentPlayer("bot_$i", bot.name, bot.rating, isHuman = false, bot = bot)
            }
            val field = (listOf(human) + bots)
            val round0 = (0 until actualSize / 2).map { idx ->
                TournamentMatch("r0_$idx", round = 0, index = idx, p1 = field[idx * 2], p2 = field[idx * 2 + 1])
            }
            val round1 = (0 until actualSize / 4).map { idx ->
                TournamentMatch("r1_$idx", round = 1, index = idx)
            }
            val round2 = if (actualSize == 8) listOf(TournamentMatch("r2_0", round = 2, index = 0)) else emptyList()
            val title = if (actualSize == 8) "Monarch Grand Cup" else "Blitz Mini-Cup"
            return TournamentBracket(title, actualSize, round0 + round1 + round2).simulateBotMatches()
        }
    }
}

object FogOfWarHelper {
    fun visibleSquares(board: ChessBoard, viewer: PieceColor): Set<Square> {
        val visible = mutableSetOf<Square>()
        for (r in 0..7) {
            for (c in 0..7) {
                val sq = Square(r, c)
                val p = board.get(sq) ?: continue
                if (p.color != viewer) continue
                visible.add(sq)
                // Add squares attacked/seen by this piece
                when (p.type) {
                    PieceType.PAWN -> {
                        val dir = if (viewer == PieceColor.WHITE) -1 else 1
                        val oneStep = Square(r + dir, c)
                        if (oneStep.isValid()) {
                            visible.add(oneStep)
                            val startRow = if (viewer == PieceColor.WHITE) 6 else 1
                            val twoStep = Square(r + dir * 2, c)
                            if (r == startRow && board.get(oneStep) == null && twoStep.isValid()) {
                                visible.add(twoStep)
                            }
                        }
                        listOf(Square(r + dir, c - 1), Square(r + dir, c + 1)).forEach {
                            if (it.isValid()) visible.add(it)
                        }
                    }
                    PieceType.KNIGHT -> {
                        val offsets = listOf(-2 to -1, -2 to 1, -1 to -2, -1 to 2, 1 to -2, 1 to 2, 2 to -1, 2 to 1)
                        offsets.forEach { (dr, dc) ->
                            val t = Square(r + dr, c + dc)
                            if (t.isValid()) visible.add(t)
                        }
                    }
                    PieceType.KING -> {
                        for (dr in -1..1) for (dc in -1..1) {
                            val t = Square(r + dr, c + dc)
                            if (t.isValid()) visible.add(t)
                        }
                    }
                    PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN -> {
                        val dirs = buildList {
                            if (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN) {
                                add(-1 to -1); add(-1 to 1); add(1 to -1); add(1 to 1)
                            }
                            if (p.type == PieceType.ROOK || p.type == PieceType.QUEEN) {
                                add(-1 to 0); add(1 to 0); add(0 to -1); add(0 to 1)
                            }
                        }
                        for ((dr, dc) in dirs) {
                            var nr = r + dr
                            var nc = c + dc
                            while (nr in 0..7 && nc in 0..7) {
                                val t = Square(nr, nc)
                                visible.add(t)
                                if (board.get(t) != null) break
                                nr += dr
                                nc += dc
                            }
                        }
                    }
                }
            }
        }
        return visible
    }
}

object CrazyhouseHelper {
    fun canDropOn(board: ChessBoard, type: PieceType, square: Square): Boolean {
        if (!square.isValid()) return false
        if (board.get(square) != null) return false
        if (type == PieceType.PAWN && (square.row == 0 || square.row == 7)) return false
        return type != PieceType.KING
    }

    fun dropPiece(board: ChessBoard, piece: Piece, square: Square): ChessBoard {
        val parts = board.toFen().split(" ").toMutableList()
        val ranks = parts[0].split("/").toMutableList()
        val grid = MutableList(8) { r ->
            val row = mutableListOf<Char?>()
            for (ch in ranks[r]) {
                if (ch.isDigit()) repeat(ch.digitToInt()) { row.add(null) } else row.add(ch)
            }
            row
        }
        grid[square.row][square.col] = piece.toFenChar()
        parts[0] = grid.joinToString("/") { row ->
            val sb = StringBuilder()
            var empty = 0
            for (cell in row) {
                if (cell == null) empty++ else {
                    if (empty > 0) { sb.append(empty); empty = 0 }
                    sb.append(cell)
                }
            }
            if (empty > 0) sb.append(empty)
            sb.toString()
        }
        parts[1] = if (piece.color == PieceColor.WHITE) "b" else "w"
        parts[3] = "-"
        return ChessBoard.fromFen(parts.joinToString(" "))
    }
}

object AntichessHelper {
    fun filterForcedCaptures(board: ChessBoard, moves: List<ChessMove>): List<ChessMove> {
        val captures = moves.filter { it.isCapture || it.isEnPassant || board.get(it.to) != null }
        return if (captures.isNotEmpty()) captures else moves
    }

    fun pieceCount(board: ChessBoard, color: PieceColor): Int {
        var count = 0
        for (r in 0..7) for (c in 0..7) {
            if (board.get(r, c)?.color == color) count++
        }
        return count
    }
}

object BoardHexUtils {
    fun parseHexColor(hex: String, fallback: Color): Color {
        val clean = hex.trim().removePrefix("#")
        return try {
            val rgb = clean.toLong(16)
            when (clean.length) {
                6 -> Color(0xFF000000L or rgb)
                8 -> Color(rgb)
                else -> fallback
            }
        } catch (_: Throwable) {
            fallback
        }
    }

    fun toHexRgb(color: Color): String {
        val r = (color.red * 255f).toInt().coerceIn(0, 255)
        val g = (color.green * 255f).toInt().coerceIn(0, 255)
        val b = (color.blue * 255f).toInt().coerceIn(0, 255)
        return "#%02X%02X%02X".format(r, g, b)
    }

    fun buildCustomTheme(
        base: BoardTheme,
        lightHex: String,
        darkHex: String
    ): BoardTheme = base

    fun customPieceTint(
        base: PieceTint,
        hex: String
    ): PieceTint {
        val fill = parseHexColor(hex, base.fill)
        val shade = Color(
            red = (fill.red * 0.72f).coerceIn(0f, 1f),
            green = (fill.green * 0.72f).coerceIn(0f, 1f),
            blue = (fill.blue * 0.72f).coerceIn(0f, 1f),
            alpha = 1f
        )
        val highlight = Color(
            red = (fill.red * 1.18f + 0.08f).coerceIn(0f, 1f),
            green = (fill.green * 1.18f + 0.08f).coerceIn(0f, 1f),
            blue = (fill.blue * 1.18f + 0.08f).coerceIn(0f, 1f),
            alpha = 1f
        )
        val isBright = (fill.red * 0.299f + fill.green * 0.587f + fill.blue * 0.114f) > 0.55f
        val stroke = if (isBright) Color(0xFF09090B) else Color(0xFFFAFAFA)
        return base
    }
}

fun ChessMove.formatSanFallback(board: ChessBoard): String {
    val moving = board.get(from) ?: return toUci()
    val capture = if (isCapture || isEnPassant) "x" else ""
    val prefix = if (moving.type == PieceType.PAWN) {
        if (capture.isNotEmpty()) "${'a' + from.col}" else ""
    } else moving.type.sanSymbol
    val promo = promotion?.let { "=${it.sanSymbol}" } ?: ""
    return "$prefix$capture${to.toAlgebraic()}$promo"
}

/** Ensures a color's knight/bishop/etc. move distance helper is accessible for motif labels. */
fun guessBlunderMotif(board: ChessBoard, bestMoveUci: String): String {
    val parsed = ChessMove.parseUci(bestMoveUci) ?: return "Tactic"
    val (pair, promo) = parsed
    if (promo != null) return "Promotion"
    val target = board.get(pair.second)
    val mover = board.get(pair.first)
    return when {
        target != null && mover != null && target.type.value > mover.type.value -> "Winning Capture"
        target != null -> "Free Piece"
        mover?.type == PieceType.KING -> "King Safety"
        abs(pair.second.row - pair.first.row) == 0 || abs(pair.second.col - pair.first.col) == 0 -> "Open File"
        else -> "Missed Tactic"
    }
}
