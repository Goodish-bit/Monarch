package com.example.chess

import androidx.compose.ui.graphics.Color

data class RivalryRecord(
    val botId: String,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0
) {
    val total: Int get() = wins + draws + losses

    companion object {
        fun decodeMap(raw: String): Map<String, RivalryRecord> {
            if (raw.isBlank()) return emptyMap()
            val out = mutableMapOf<String, RivalryRecord>()
            raw.split("||").forEach { item ->
                val p = item.split(":")
                if (p.size >= 4) {
                    out[p[0]] = RivalryRecord(
                        botId = p[0],
                        wins = p[1].toIntOrNull() ?: 0,
                        draws = p[2].toIntOrNull() ?: 0,
                        losses = p[3].toIntOrNull() ?: 0
                    )
                }
            }
            return out
        }

        fun encodeMap(map: Map<String, RivalryRecord>): String =
            map.values.joinToString("||") { "${it.botId}:${it.wins}:${it.draws}:${it.losses}" }
    }
}

data class EcoOpeningMatch(val eco: String, val name: String)

object OpeningEcoDetector {
    private val LINES: List<Pair<List<String>, EcoOpeningMatch>> = listOf(
        listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "a6") to EcoOpeningMatch("C70", "Ruy Lopez · Morphy Defense"),
        listOf("e4", "e5", "Nf3", "Nc6", "Bb5") to EcoOpeningMatch("C60", "Ruy Lopez"),
        listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Bc5") to EcoOpeningMatch("C50", "Giuoco Piano"),
        listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Nf6") to EcoOpeningMatch("C55", "Two Knights Defense"),
        listOf("e4", "e5", "Nf3", "Nc6", "Bc4") to EcoOpeningMatch("C50", "Italian Game"),
        listOf("e4", "e5", "Nf3", "Nc6", "d4") to EcoOpeningMatch("C44", "Scotch Game"),
        listOf("e4", "e5", "Nf3", "Nf6") to EcoOpeningMatch("C42", "Petrov Defense"),
        listOf("e4", "e5", "f4") to EcoOpeningMatch("C30", "King's Gambit"),
        listOf("e4", "e5", "Bc4") to EcoOpeningMatch("C23", "Bishop's Opening"),
        listOf("e4", "c5", "Nf3", "d6", "d4", "cxd4", "Nxd4", "Nf6") to EcoOpeningMatch("B90", "Sicilian · Najdorf Setup"),
        listOf("e4", "c5", "Nf3", "Nc6", "d4") to EcoOpeningMatch("B32", "Open Sicilian"),
        listOf("e4", "c5", "c3") to EcoOpeningMatch("B22", "Sicilian · Alapin"),
        listOf("e4", "c5") to EcoOpeningMatch("B20", "Sicilian Defense"),
        listOf("e4", "e6", "d4", "d5") to EcoOpeningMatch("C00", "French Defense"),
        listOf("e4", "c6", "d4", "d5") to EcoOpeningMatch("B12", "Caro-Kann Defense"),
        listOf("e4", "d5", "exd5") to EcoOpeningMatch("B01", "Scandinavian Defense"),
        listOf("e4", "d6", "d4", "Nf6") to EcoOpeningMatch("B07", "Pirc Defense"),
        listOf("d4", "d5", "c4", "e6") to EcoOpeningMatch("D30", "Queen's Gambit Declined"),
        listOf("d4", "d5", "c4", "c6") to EcoOpeningMatch("D10", "Slav Defense"),
        listOf("d4", "d5", "c4", "dxc4") to EcoOpeningMatch("D20", "Queen's Gambit Accepted"),
        listOf("d4", "d5", "Bf4") to EcoOpeningMatch("D02", "London System"),
        listOf("d4", "Nf6", "c4", "g6") to EcoOpeningMatch("E60", "King's Indian Defense"),
        listOf("d4", "Nf6", "c4", "e6", "Nc3", "Bb4") to EcoOpeningMatch("E20", "Nimzo-Indian Defense"),
        listOf("c4", "e5") to EcoOpeningMatch("A20", "English Opening · Reversed Sicilian"),
        listOf("c4") to EcoOpeningMatch("A10", "English Opening"),
        listOf("Nf3", "d5") to EcoOpeningMatch("A06", "Réti Opening"),
        listOf("e4", "e5") to EcoOpeningMatch("C20", "King's Pawn Game"),
        listOf("d4", "d5") to EcoOpeningMatch("D00", "Queen's Pawn Game"),
        listOf("e4") to EcoOpeningMatch("B00", "King's Pawn Opening"),
        listOf("d4") to EcoOpeningMatch("A40", "Queen's Pawn Opening")
    )

    fun detect(sans: List<String>): EcoOpeningMatch? {
        if (sans.isEmpty()) return null
        val normalized = sans.map { it.trimEnd('+', '#') }
        return LINES.firstOrNull { (prefix, _) ->
            normalized.size >= prefix.size && normalized.subList(0, prefix.size) == prefix
        }?.second
    }
}

data class CheckmatePatternCard(
    val id: String,
    val name: String,
    val fen: String,
    val moveUci: String,
    val tip: String,
    val accent: Color
)

object CheckmatePatternsLibrary {
    val PATTERNS = listOf(
        CheckmatePatternCard(
            id = "mate_smothered",
            name = "Smothered Mate",
            fen = "6rk/5Npp/8/8/8/8/8/6K1 w - - 0 1",
            moveUci = "f7h6",
            tip = "The enemy king is boxed in by its own rook and pawns while a knight strikes.",
            accent = Color(0xFFFBBF24)
        ),
        CheckmatePatternCard(
            id = "mate_anastasia",
            name = "Anastasia's Mate",
            fen = "8/4N1pk/8/7R/8/8/8/6K1 w - - 0 1",
            moveUci = "h5h7",
            tip = "A knight covers g6 & g8 while a rook mates along the edge file.",
            accent = Color(0xFF38BDF8)
        ),
        CheckmatePatternCard(
            id = "mate_arabian",
            name = "Arabian Mate",
            fen = "7k/5N2/8/8/8/8/6R1/6K1 w - - 0 1",
            moveUci = "g2g8",
            tip = "Knight on f7 shields the rook on g8 and takes away g8/h7 escapes.",
            accent = Color(0xFF34D399)
        ),
        CheckmatePatternCard(
            id = "mate_bodens",
            name = "Boden's Mate",
            fen = "2kr4/3p4/8/4B3/8/8/1B6/6K1 w - - 0 1",
            moveUci = "b2a3",
            tip = "Crisscrossing bishops slice through both diagonals around a castled king.",
            accent = Color(0xFFA78BFA)
        ),
        CheckmatePatternCard(
            id = "mate_opera",
            name = "Opera Mate",
            fen = "3rk3/8/4B3/8/8/8/8/3R2K1 w - - 0 1",
            moveUci = "d1d8",
            tip = "Morphy's classic rook + bishop back-rank checkmate.",
            accent = Color(0xFFF472B6)
        ),
        CheckmatePatternCard(
            id = "mate_epaulette",
            name = "Epaulette Mate",
            fen = "3rkr2/8/8/4Q3/8/8/8/6K1 w - - 0 1",
            moveUci = "e5e6",
            tip = "Two rooks flanking the king act like shoulder pads blocking every side escape.",
            accent = Color(0xFFFB923C)
        )
    )
}

data class MotifPuzzle(
    val id: String,
    val fen: String,
    val motif: String, // "Fork", "Pin", "Skewer", "Discovered"
    val hint: String
)

object MotifSpotterLibrary {
    val ITEMS = listOf(
        MotifPuzzle("m1", "r3k3/8/8/3N4/8/8/8/4K3 w - - 0 1", "Fork", "Nc7+ attacks King and Rook."),
        MotifPuzzle("m2", "4k3/4r3/8/8/8/8/8/4R1K1 w - - 0 1", "Pin", "The rook on e7 is frozen on the e-file."),
        MotifPuzzle("m3", "4k2r/8/8/8/8/8/8/R3K3 w - - 0 1", "Skewer", "Ra8+ forces the King away from h8."),
        MotifPuzzle("m4", "4k3/8/8/4B3/8/8/8/4R1K1 w - - 0 1", "Discovered", "Moving the bishop reveals Re1-e8+."),
        MotifPuzzle("m5", "4k3/8/3q4/8/5N2/8/8/4K3 w - - 0 1", "Fork", "Ne6/Nd5 style knight double attack."),
        MotifPuzzle("m6", "3qk3/8/8/8/6B1/8/8/4K3 w - - 0 1", "Pin", "Ba4/Bg4 diagonal pressure traps the queen."),
        MotifPuzzle("m7", "6k1/8/8/8/8/8/1Q6/4K3 w - - 0 1", "Skewer", "Attack high-value piece in front of another."),
        MotifPuzzle("m8", "3rk3/8/8/3N4/8/8/8/3R2K1 w - - 0 1", "Discovered", "Jump the knight to open the d-file.")
    )
}

data class GmTriviaQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object GmTriviaLibrary {
    val QUESTIONS = listOf(
        GmTriviaQuestion("t1", "Who held the longest World Chess Championship reign (27 years)?", listOf("Garry Kasparov", "Emanuel Lasker", "Bobby Fischer", "José Capablanca"), 1, "Emanuel Lasker was World Champion from 1894 to 1921."),
        GmTriviaQuestion("t2", "Which opening starts 1. e4 c5?", listOf("French Defense", "Caro-Kann", "Sicilian Defense", "Ruy Lopez"), 2, "The Sicilian Defense (1...c5) is Black's sharpest reply to 1. e4."),
        GmTriviaQuestion("t3", "What is the shortest possible checkmate in chess?", listOf("Scholar's Mate (4 moves)", "Fool's Mate (2 moves)", "Legal's Trap (7 moves)", "Boden's Mate (5 moves)"), 1, "Fool's Mate ends in just two moves: 1. f3 e5 2. g4 Qh4#."),
        GmTriviaQuestion("t4", "In Chess960, how many possible starting positions exist?", listOf("960", "512", "720", "1024"), 0, "Bobby Fischer designed Fischer Random Chess with 960 legal back-rank setups."),
        GmTriviaQuestion("t5", "What does 'Zugzwang' mean?", listOf("A double check", "Any legal move worsens your position", "Offering a queen trade", "Castling queenside"), 1, "Zugzwang occurs when the obligation to move forces a fatal concession."),
        GmTriviaQuestion("t6", "In pawn endgames, stepping directly across from the enemy king with 1 square between is called:", listOf("Triangulation", "Opposition", "Outpost", "Zugzwang"), 1, "Direct opposition gives crucial control over the key advancing squares."),
        GmTriviaQuestion("t7", "Who played the famous 'Opera Game' (1858) in a Paris theater box?", listOf("Paul Morphy", "Mikhail Tal", "Adolf Anderssen", "Wilhelm Steinitz"), 0, "Paul Morphy defeated Duke Karl of Brunswick & Count Isouard in 17 crisp moves.")
    )

    fun todayQuestion(dateKey: String): GmTriviaQuestion {
        val idx = kotlin.math.abs(dateKey.hashCode()) % QUESTIONS.size
        return QUESTIONS[idx]
    }
}

data class OpeningTrapLine(
    val id: String,
    val name: String,
    val side: String,
    val moves: List<String>,
    val lesson: String
)

object OpeningTrapsLibrary {
    val TRAPS = listOf(
        OpeningTrapLine("trap_fried_liver", "Fried Liver Attack", "White", listOf("e4", "e5", "Nf3", "Nc6", "Bc4", "Nf6", "Ng5", "d5", "exd5", "Nxd5", "Nxf7"), "Sacrifices a knight on f7 to drag Black's king into the center storm."),
        OpeningTrapLine("trap_legal", "Légal's Mate", "White", listOf("e4", "e5", "Nf3", "d6", "Bc4", "Bg4", "Nc3", "g6", "Nxe5", "Bxd1", "Bxf7+", "Ke7", "Nd5#"), "Ignoring the pin on the queen delivers a dazzling minor-piece checkmate."),
        OpeningTrapLine("trap_scholars", "Scholar's Mate Defense", "Black", listOf("e4", "e5", "Bc4", "Nc6", "Qh5", "g6", "Qf3", "Nf6"), "Calmly kick the early queen with g6 and Nf6 to seize a huge lead in development."),
        OpeningTrapLine("trap_fishing_pole", "Fishing Pole Trap", "Black", listOf("e4", "e5", "Nf3", "Nc6", "Bb5", "Nf6", "O-O", "Ng4", "h3", "h5"), "Baits h3xg4 so Black blasts open the h-file for the rook and queen."),
        OpeningTrapLine("trap_stafford", "Stafford Gambit Trap", "Black", listOf("e4", "e5", "Nf3", "Nf6", "Nxe5", "Nc6", "Nxc6", "dxc6", "d3", "Bc5"), "Rapid diagonal development targets f2 immediately after sacrificing a pawn.")
    )
}

data class SkillRadarMetrics(
    val openings: Float,
    val tactics: Float,
    val endgame: Float,
    val aggression: Float,
    val consistency: Float
) {
    companion object {
        fun compute(stats: UnlockStats, openingCount: Int): SkillRadarMetrics {
            val games = stats.gamesPlayed.coerceAtLeast(1)
            val winRatio = stats.wins.toFloat() / games.toFloat()
            return SkillRadarMetrics(
                openings = ((stats.openingsCompleted + openingCount) / 8f).coerceIn(0.20f, 1f),
                tactics = ((stats.puzzlesSolved + stats.lessonsCompleted * 2) / 25f).coerceIn(0.22f, 1f),
                endgame = ((stats.endgamesCompleted * 2 + stats.wins) / 14f).coerceIn(0.20f, 1f),
                aggression = ((stats.capturesTotal / (games * 6f)) * 0.7f + (if (stats.fastestMateMoves in 1..20) 0.3f else 0.1f)).coerceIn(0.25f, 1f),
                consistency = (winRatio * 0.65f + (stats.bestWinStreak / 8f) * 0.35f).coerceIn(0.20f, 1f)
            )
        }
    }
}

object ChessPgnTools {
    /**
     * Replays standard SAN tokens (or UCI tokens) into board snapshots & moves.
     */
    fun replayPgn(pgnOrMoves: String, startFen: String = ChessBoard.STARTING_FEN): Pair<List<ChessBoard>, List<Pair<ChessMove, String>>> {
        val cleaned = pgnOrMoves
            .replace(Regex("\\[[^\\]]*\\]"), " ")
            .replace(Regex("\\{[^}]*\\}"), " ")
            .replace(Regex("\\d+\\.\\.\\."), " ")
            .replace(Regex("\\d+\\."), " ")
            .trim()
        val tokens = cleaned.split(Regex("\\s+")).filter { tok ->
            tok.isNotBlank() && tok !in setOf("1-0", "0-1", "1/2-1/2", "*")
        }

        var board = ChessBoard.fromFen(startFen)
        val snapshots = mutableListOf(board)
        val moves = mutableListOf<Pair<ChessMove, String>>()

        for (raw in tokens) {
            val move = matchSanOrUci(board, raw) ?: break
            val san = board.toSan(move)
            board = board.applyUnchecked(move)
            snapshots.add(board)
            moves.add(move to san)
        }
        return snapshots to moves
    }

    fun matchSanOrUci(board: ChessBoard, rawToken: String): ChessMove? {
        val token = rawToken.trim().trimEnd('+', '#', '!', '?')
        if (token.isEmpty()) return null
        val legal = board.generateLegalMoves(board.sideToMove)
        if (legal.isEmpty()) return null

        // Direct UCI fallback
        legal.firstOrNull { it.toUci().equals(token, ignoreCase = true) }?.let { return it }

        // Exact SAN match (ignoring +/#)
        legal.firstOrNull { board.toSan(it).trimEnd('+', '#') == token }?.let { return it }

        // Castling tolerance (0-0 vs O-O)
        if (token == "0-0") return legal.firstOrNull { it.isCastlingKingside }
        if (token == "0-0-0") return legal.firstOrNull { it.isCastlingQueenside }
        return null
    }

    fun toUnicodeDiagram(board: ChessBoard): String {
        val glyphs = mapOf(
            Piece(PieceType.KING, PieceColor.WHITE) to '♔',
            Piece(PieceType.QUEEN, PieceColor.WHITE) to '♕',
            Piece(PieceType.ROOK, PieceColor.WHITE) to '♖',
            Piece(PieceType.BISHOP, PieceColor.WHITE) to '♗',
            Piece(PieceType.KNIGHT, PieceColor.WHITE) to '♘',
            Piece(PieceType.PAWN, PieceColor.WHITE) to '♙',
            Piece(PieceType.KING, PieceColor.BLACK) to '♚',
            Piece(PieceType.QUEEN, PieceColor.BLACK) to '♛',
            Piece(PieceType.ROOK, PieceColor.BLACK) to '♜',
            Piece(PieceType.BISHOP, PieceColor.BLACK) to '♝',
            Piece(PieceType.KNIGHT, PieceColor.BLACK) to '♞',
            Piece(PieceType.PAWN, PieceColor.BLACK) to '♟'
        )
        return buildString {
            for (r in 0..7) {
                append("${8 - r} ")
                for (c in 0..7) {
                    val p = board.get(r, c)
                    append(if (p != null) glyphs[p] ?: '.' else if ((r + c) % 2 == 0) '·' else '•')
                    if (c < 7) append(' ')
                }
                if (r < 7) append('\n')
            }
            append("\n  a b c d e f g h")
        }
    }
}

object FriendsTournamentHelper {
    fun createFriendsBracket(
        title: String,
        participantNames: List<String>,
        fillWithBots: Boolean,
        playerRating: Int
    ): TournamentBracket {
        val size = if (participantNames.size > 4) 8 else 4
        val players = mutableListOf<TournamentPlayer>()
        participantNames.filter { it.isNotBlank() }.take(size).forEachIndexed { idx, rawName ->
            players.add(
                TournamentPlayer(
                    id = "friend_$idx",
                    name = rawName.trim().take(20),
                    rating = playerRating,
                    isHuman = true
                )
            )
        }
        val needed = (size - players.size).coerceAtLeast(0)
        if (fillWithBots && needed > 0) {
            FamousBots.ALL.shuffled().take(needed).forEachIndexed { idx, bot ->
                players.add(
                    TournamentPlayer(
                        id = "bot_$idx",
                        name = bot.name,
                        rating = bot.rating,
                        isHuman = false,
                        bot = bot
                    )
                )
            }
        } else {
            var guestNum = 1
            while (players.size < size) {
                players.add(
                    TournamentPlayer(
                        id = "friend_auto_$guestNum",
                        name = "Friend $guestNum",
                        rating = playerRating,
                        isHuman = true
                    )
                )
                guestNum++
            }
        }
        val field = players.shuffled()
        val round0 = (0 until size / 2).map { idx ->
            TournamentMatch("r0_$idx", round = 0, index = idx, p1 = field[idx * 2], p2 = field[idx * 2 + 1])
        }
        val round1 = (0 until size / 4).map { idx ->
            TournamentMatch("r1_$idx", round = 1, index = idx)
        }
        val round2 = if (size == 8) listOf(TournamentMatch("r2_0", round = 2, index = 0)) else emptyList()
        return TournamentBracket(
            title = title.ifBlank { "Friends Cup" },
            size = size,
            matches = round0 + round1 + round2
        ).simulateBotMatches()
    }
}
