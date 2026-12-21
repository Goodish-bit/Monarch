package com.example.chess

import androidx.compose.ui.graphics.Color

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val sanSymbol: String, val value: Int) {
    PAWN('P', "", 100),
    KNIGHT('N', "N", 320),
    BISHOP('B', "B", 330),
    ROOK('R', "R", 500),
    QUEEN('Q', "Q", 900),
    KING('K', "K", 20000)
}

data class Piece(val type: PieceType, val color: PieceColor) {
    fun toFenChar(): Char = if (color == PieceColor.WHITE) type.fenChar else type.fenChar.lowercaseChar()

    companion object {
        fun fromFenChar(c: Char): Piece? {
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (c.uppercaseChar()) {
                'P' -> PieceType.PAWN
                'N' -> PieceType.KNIGHT
                'B' -> PieceType.BISHOP
                'R' -> PieceType.ROOK
                'Q' -> PieceType.QUEEN
                'K' -> PieceType.KING
                else -> return null
            }
            return Piece(type, color)
        }
    }
}

data class Square(val row: Int, val col: Int) {
    // row 0 = rank 8 (top), row 7 = rank 1 (bottom)
    // col 0 = file a (left), col 7 = file h (right)
    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }

    companion object {
        fun fromAlgebraic(s: String): Square? {
            if (s.length < 2) return null
            val col = s[0] - 'a'
            val rank = s[1].digitToIntOrNull() ?: return null
            val row = 8 - rank
            return Square(row, col).takeIf { it.isValid() }
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCapture: Boolean = false,
    val isEnPassant: Boolean = false,
    val isCastlingKingside: Boolean = false,
    val isCastlingQueenside: Boolean = false
) {
    fun toUci(): String {
        val promo = when (promotion) {
            PieceType.QUEEN -> "q"
            PieceType.ROOK -> "r"
            PieceType.BISHOP -> "b"
            PieceType.KNIGHT -> "n"
            else -> ""
        }
        return "${from.toAlgebraic()}${to.toAlgebraic()}$promo"
    }

    companion object {
        fun parseUci(uci: String): Pair<Pair<Square, Square>, PieceType?>? {
            if (uci.length < 4) return null
            val from = Square.fromAlgebraic(uci.substring(0, 2)) ?: return null
            val to = Square.fromAlgebraic(uci.substring(2, 4)) ?: return null
            val promo = if (uci.length >= 5) {
                when (uci[4].lowercaseChar()) {
                    'q' -> PieceType.QUEEN
                    'r' -> PieceType.ROOK
                    'b' -> PieceType.BISHOP
                    'n' -> PieceType.KNIGHT
                    else -> null
                }
            } else null
            return (from to to) to promo
        }
    }
}

enum class GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE_WHITE_WINS,
    CHECKMATE_BLACK_WINS,
    STALEMATE,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_FIFTY_MOVE,
    DRAW_THREEFOLD_REPETITION
}

fun GameStatus.isGameOver(): Boolean = this != GameStatus.IN_PROGRESS && this != GameStatus.CHECK

enum class MoveQuality(val label: String, val badge: String, val colorHex: Long) {
    BRILLIANT("Brilliant", "!!", 0xFF22D3EE),
    BEST("Best", "★", 0xFF34D399),
    GOOD("Good", "✓", 0xFF60A5FA),
    INACCURACY("Inaccuracy", "?!", 0xFFFBBF24),
    MISTAKE("Mistake", "?", 0xFFFB923C),
    BLUNDER("Blunder", "??", 0xFFF87171)
}

data class EvaluationResult(
    val scoreCentipawns: Int, // positive = White better, negative = Black better
    val mateInMoves: Int? = null, // positive = White mates, negative = Black mates
    val bestMove: ChessMove? = null,
    val bestMoveSan: String = "",
    val principalVariation: List<String> = emptyList(),
    val depth: Int = 0
) {
    fun formatScore(): String {
        val m = mateInMoves
        if (m != null) {
            return if (m > 0) "M$m" else "-M${-m}"
        }
        val pawns = scoreCentipawns / 100.0
        return if (pawns >= 0) "+%.1f".format(pawns) else "%.1f".format(pawns)
    }

    // Returns 0f..1f where 1f is completely winning for White
    fun whiteAdvantageFraction(): Float {
        val m = mateInMoves
        if (m != null) return if (m > 0) 0.97f else 0.03f
        val clamped = scoreCentipawns.coerceIn(-900, 900)
        return (0.5f + (clamped / 1800f)).coerceIn(0.05f, 0.95f)
    }
}

enum class BoardTheme(
    val displayName: String,
    val lightSquare: Color,
    val darkSquare: Color,
    val highlight: Color,
    val accent: Color
) {
    EMERALD_GLASS(
        displayName = "Emerald Glass",
        lightSquare = Color(0xFFD6E6E0),
        darkSquare = Color(0xFF28594A),
        highlight = Color(0x8834D399),
        accent = Color(0xFF34D399)
    ),
    OBSIDIAN_MARBLE(
        displayName = "Obsidian Marble",
        lightSquare = Color(0xFFCFD6E2),
        darkSquare = Color(0xFF364156),
        highlight = Color(0x88FBBF24),
        accent = Color(0xFFFBBF24)
    ),
    WALNUT_ATELIER(
        displayName = "Walnut Atelier",
        lightSquare = Color(0xFFEEE0C8),
        darkSquare = Color(0xFF8C5F3C),
        highlight = Color(0x88F59E0B),
        accent = Color(0xFFD97706)
    ),
    ROYAL_SAPPHIRE(
        displayName = "Royal Sapphire",
        lightSquare = Color(0xFFDCE8F8),
        darkSquare = Color(0xFF304E7E),
        highlight = Color(0x8860A5FA),
        accent = Color(0xFF60A5FA)
    ),
    ROSE_QUARTZ(
        displayName = "Rose Quartz",
        lightSquare = Color(0xFFF4E1E6),
        darkSquare = Color(0xFF7A4458),
        highlight = Color(0x88F472B6),
        accent = Color(0xFFEC4899)
    ),
    SLATE_TOURNAMENT(
        displayName = "Slate Tournament",
        lightSquare = Color(0xFFE2E6EC),
        darkSquare = Color(0xFF546374),
        highlight = Color(0x882DD4BF),
        accent = Color(0xFF14B8A6)
    );

    companion object {
        fun fromNameSafe(name: String): BoardTheme =
            entries.firstOrNull { it.name == name } ?: EMERALD_GLASS
    }
}

enum class TimeControl(val label: String, val initialMs: Long, val incrementMs: Long) {
    BULLET_1_0("1+0 Bullet", 60_000L, 0L),
    BLITZ_3_2("3+2 Blitz", 180_000L, 2_000L),
    BLITZ_5_0("5+0 Blitz", 300_000L, 0L),
    RAPID_10_0("10+0 Rapid", 600_000L, 0L),
    RAPID_15_10("15+10 Rapid", 900_000L, 10_000L),
    UNLIMITED("Casual", 86_400_000L, 0L)
}

enum class AiDifficulty(
    val title: String,
    val rating: Int,
    val depth: Int,
    val blunderChance: Double,
    val randomnessCentipawns: Int,
    val subtitle: String
) {
    BEGINNER("Beginner", 450, 1, 0.55, 320, "Friendly & forgiving"),
    CLUB("Club", 950, 1, 0.28, 160, "Solid basics"),
    INTERMEDIATE("Intermediate", 1350, 2, 0.14, 90, "Spots simple tactics"),
    ADVANCED("Advanced", 1750, 2, 0.05, 45, "Sharp positional play"),
    MASTER("Master", 2200, 3, 0.01, 15, "Deep tactical vision"),
    GRANDMASTER("Grandmaster", 2650, 3, 0.0, 0, "Relentless precision")
}

enum class BotStyle(val label: String, val aggressionWeight: Float, val mobilityWeight: Float) {
    BALANCED("Balanced", 1.0f, 1.0f),
    ATTACKER("Tactical Attacker", 1.35f, 1.2f),
    ENDGAME("Endgame Artist", 0.85f, 1.15f),
    CLASSICAL("Classical", 1.05f, 1.1f),
    FRIENDLY("Tutor", 0.7f, 0.8f)
}

data class ChessBot(
    val id: String,
    val name: String,
    val title: String,
    val rating: Int,
    val tagline: String,
    val difficulty: AiDifficulty,
    val style: BotStyle,
    val accentColor: Color,
    val usesGrandmasterPortrait: Boolean = false,
    val usesTacticianPortrait: Boolean = false,
    val initials: String
)

object FamousBots {
    val ALL: List<ChessBot> = listOf(
        ChessBot(
            id = "polly",
            name = "Clara",
            title = "Tutor",
            rating = 600,
            tagline = "Encourages clean development & teaches forks.",
            difficulty = AiDifficulty.BEGINNER,
            style = BotStyle.FRIENDLY,
            accentColor = Color(0xFF34D399),
            initials = "CL"
        ),
        ChessBot(
            id = "astra",
            name = "Astra",
            title = "Club",
            rating = 1250,
            tagline = "Disciplined center control and steady trades.",
            difficulty = AiDifficulty.INTERMEDIATE,
            style = BotStyle.BALANCED,
            accentColor = Color(0xFF60A5FA),
            usesTacticianPortrait = true,
            initials = "AS"
        ),
        ChessBot(
            id = "capa",
            name = "Capablanca",
            title = "IM",
            rating = 2150,
            tagline = "Effortless crystal clarity & endgame mastery.",
            difficulty = AiDifficulty.MASTER,
            style = BotStyle.ENDGAME,
            accentColor = Color(0xFF94A3B8),
            initials = "JR"
        ),
        ChessBot(
            id = "mikhail",
            name = "Mikhail",
            title = "GM",
            rating = 2420,
            tagline = "Daring piece sacrifices & relentless kingside storms.",
            difficulty = AiDifficulty.MASTER,
            style = BotStyle.ATTACKER,
            accentColor = Color(0xFFFB923C),
            usesTacticianPortrait = true,
            initials = "MT"
        ),
        ChessBot(
            id = "judit",
            name = "Judit",
            title = "GM",
            rating = 2490,
            tagline = "Fearless tactical fire and sharp initiative.",
            difficulty = AiDifficulty.GRANDMASTER,
            style = BotStyle.ATTACKER,
            accentColor = Color(0xFFF472B6),
            initials = "JP"
        ),
        ChessBot(
            id = "bobby",
            name = "Bobby",
            title = "GM",
            rating = 2610,
            tagline = "Ruthless classical precision in open positions.",
            difficulty = AiDifficulty.GRANDMASTER,
            style = BotStyle.CLASSICAL,
            accentColor = Color(0xFFFBBF24),
            usesGrandmasterPortrait = true,
            initials = "BF"
        ),
        ChessBot(
            id = "magnus",
            name = "Magnus",
            title = "WC",
            rating = 2720,
            tagline = "Squeezes microscopic edges into inevitable wins.",
            difficulty = AiDifficulty.GRANDMASTER,
            style = BotStyle.ENDGAME,
            accentColor = Color(0xFF34D399),
            usesGrandmasterPortrait = true,
            initials = "MC"
        )
    )
}
