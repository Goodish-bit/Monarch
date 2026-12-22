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

enum class PieceStyle(val displayName: String, val subtitle: String) {
    CLASSIC_INK("Classic Ink", "Bold tournament line-art & cutouts"),
    GOLDEN_MODERN("Golden Modern", "Layered plinths & sculpted shading"),
    ROYAL_NEO("Royal Neo", "Balanced modern tournament set"),
    MINIMAL_FLAT("Minimal Flat", "Crisp high-contrast geometric"),
    WITTY_ALIEN("Witty Alien", "Goofy saucer rooks & 3-eyed kings"),
    NEON_CYBER("Neon Cyber", "Wireframe vector edges & glowing cores"),
    CRYSTAL_PRISM("Crystal Prism", "Sharp faceted gem silhouettes"),
    PIXEL_RETRO("Pixel 8-Bit", "Blocky retro arcade sprites"),
    ORIGAMI_FOLD("Origami Fold", "Crisp folded paper facets"),
    BAUHAUS_GEO("Bauhaus Geo", "Pure primary minimalist geometry"),
    GOTHIC_SPIRE("Gothic Spire", "Tall pointed cathedral arches"),
    SAMURAI_SHOGUN("Samurai Shogun", "Kabuto crests & katana profiles"),
    BOTANICAL_FLORA("Botanical", "Organic leaf & petal curves"),
    STEAMPUNK_BRASS("Steampunk", "Rivets, cogs & Victorian iron");

    companion object {
        fun fromNameSafe(name: String): PieceStyle =
            entries.firstOrNull { it.name == name } ?: CLASSIC_INK
    }
}

enum class PieceTint(
    val displayName: String,
    val fill: Color,
    val shade: Color,
    val highlight: Color,
    val stroke: Color,
    val detail: Color
) {
    PURE_WHITE("White", Color(0xFFFFFFFF), Color(0xFFE4E4E7), Color(0xFFFFFFFF), Color(0xFF09090B), Color(0xFF18181B)),
    IVORY("Ivory", Color(0xFFFEF9EC), Color(0xFFE5D4B2), Color(0xFFFFFFFF), Color(0xFF292524), Color(0xFF44403C)),
    AMBER_GOLD("Gold", Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFFFDE047), Color(0xFF92400E), Color(0xFF451A03)),
    SLATE_INK("Obsidian", Color(0xFF111114), Color(0xFF000000), Color(0xFF2D2D36), Color(0xFF09090B), Color(0xFFFAFAFA)),
    CARBON("Charcoal", Color(0xFF27272A), Color(0xFF141417), Color(0xFF3F3F46), Color(0xFFFAFAFA), Color(0xFFF4F4F5)),
    EMERALD("Emerald", Color(0xFF10B981), Color(0xFF047857), Color(0xFF6EE7B7), Color(0xFF022C22), Color(0xFFECFDF5)),
    CRIMSON("Crimson", Color(0xFFDC2626), Color(0xFF991B1B), Color(0xFFFCA5A5), Color(0xFF450A0A), Color(0xFFFEF2F2)),
    SAPPHIRE("Sapphire", Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF93C5FD), Color(0xFF172554), Color(0xFFEFF6FF)),
    ROSE("Rose", Color(0xFFF43F5E), Color(0xFFBE123C), Color(0xFFFDA4AF), Color(0xFF4C0519), Color(0xFFFFF1F2)),
    TEAL("Cyan", Color(0xFF06B6D4), Color(0xFF0E7490), Color(0xFF67E8F9), Color(0xFF083344), Color(0xFFECFEFF));

    companion object {
        fun fromNameSafe(name: String, fallback: PieceTint): PieceTint =
            entries.firstOrNull { it.name == name } ?: fallback
    }
}

data class PieceCustomization(
    val style: PieceStyle = PieceStyle.CLASSIC_INK,
    val lightTint: PieceTint = PieceTint.PURE_WHITE,
    val darkTint: PieceTint = PieceTint.SLATE_INK
) {
    fun tintFor(color: PieceColor): PieceTint =
        if (color == PieceColor.WHITE) lightTint else darkTint
}

enum class PiecePreset(
    val displayName: String,
    val style: PieceStyle,
    val lightTint: PieceTint,
    val darkTint: PieceTint
) {
    INK_TOURNAMENT("Classic Ink", PieceStyle.CLASSIC_INK, PieceTint.PURE_WHITE, PieceTint.SLATE_INK),
    MARS_INVASION("Witty Aliens", PieceStyle.WITTY_ALIEN, PieceTint.EMERALD, PieceTint.ROSE),
    GOLDEN_ROYAL("Amber Gold", PieceStyle.GOLDEN_MODERN, PieceTint.AMBER_GOLD, PieceTint.SLATE_INK),
    CYBER_NEON("Cyber Neon", PieceStyle.NEON_CYBER, PieceTint.TEAL, PieceTint.ROSE),
    CRYSTAL_ICE("Crystal Ice", PieceStyle.CRYSTAL_PRISM, PieceTint.PURE_WHITE, PieceTint.SAPPHIRE),
    PIXEL_ARCADE("8-Bit Arcade", PieceStyle.PIXEL_RETRO, PieceTint.IVORY, PieceTint.CARBON),
    SAMURAI_GOLD("Shogun Gold", PieceStyle.SAMURAI_SHOGUN, PieceTint.AMBER_GOLD, PieceTint.CRIMSON),
    NEO_CONTRAST("Royal Neo", PieceStyle.ROYAL_NEO, PieceTint.IVORY, PieceTint.CARBON),
    EMERALD_OLED("Emerald", PieceStyle.CLASSIC_INK, PieceTint.PURE_WHITE, PieceTint.EMERALD),
    CRIMSON_DUO("Crimson", PieceStyle.MINIMAL_FLAT, PieceTint.IVORY, PieceTint.CRIMSON)
}

data class UnlockStats(
    val gamesPlayed: Int = 0,
    val wins: Int = 0,
    val puzzlesSolved: Int = 0,
    val openingsCompleted: Int = 0,
    val xp: Int = 0,
    val bossStage: Int = 0,
    val lessonsCompleted: Int = 0,
    val endgamesCompleted: Int = 0,
    val capturesTotal: Int = 0,
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val fastestMateMoves: Int = 0
) {
    val level: Int get() = (xp / 250) + 1
    val xpInLevel: Int get() = xp % 250
}

enum class CheckmateEffect(
    val displayName: String,
    val subtitle: String,
    val durationMs: Int,
    val dialogDelayMs: Long,
    val accentColor: Color,
    val unlockLabel: String? = null
) {
    SLOW_TIME(
        displayName = "Slow Time",
        subtitle = "Bullet-time slow motion & clock freeze",
        durationMs = 2850,
        dialogDelayMs = 2250L,
        accentColor = Color(0xFF38BDF8)
    ),
    SHATTER(
        displayName = "Shatter",
        subtitle = "Cracks, flash & crumbling shards",
        durationMs = 2150,
        dialogDelayMs = 1650L,
        accentColor = Color(0xFFFBBF24)
    ),
    UFO_ABDUCTION(
        displayName = "UFO",
        subtitle = "Tractor beam lifts the king away",
        durationMs = 2650,
        dialogDelayMs = 2150L,
        accentColor = Color(0xFF34D399)
    ),
    SLICE(
        displayName = "Slice",
        subtitle = "Clean diagonal blade split",
        durationMs = 2200,
        dialogDelayMs = 1700L,
        accentColor = Color(0xFFF43F5E)
    ),
    BURN(
        displayName = "Burn",
        subtitle = "Flames & embers turn it to ash",
        durationMs = 2500,
        dialogDelayMs = 1950L,
        accentColor = Color(0xFFFB923C)
    ),
    LIGHTNING(
        displayName = "Lightning",
        subtitle = "Thunderbolt strikes from the sky",
        durationMs = 2150,
        dialogDelayMs = 1650L,
        accentColor = Color(0xFF60A5FA),
        unlockLabel = "Play 1 game"
    ),
    ICE_FREEZE(
        displayName = "Ice Freeze",
        subtitle = "Frost crystals seal the king in ice",
        durationMs = 2400,
        dialogDelayMs = 1850L,
        accentColor = Color(0xFF67E8F9),
        unlockLabel = "Solve 1 puzzle"
    ),
    BLACK_HOLE(
        displayName = "Black Hole",
        subtitle = "Singularity pulls the king into the void",
        durationMs = 2700,
        dialogDelayMs = 2150L,
        accentColor = Color(0xFFA78BFA),
        unlockLabel = "Win 1 game or finish an opening"
    ),
    METEOR_SMASH(
        displayName = "Meteor",
        subtitle = "Blazing asteroid slams the square",
        durationMs = 2450,
        dialogDelayMs = 1950L,
        accentColor = Color(0xFFF97316),
        unlockLabel = "Reach Level 2"
    ),
    GLITCH_DELETE(
        displayName = "Glitch",
        subtitle = "Digital static erases the king",
        durationMs = 2300,
        dialogDelayMs = 1800L,
        accentColor = Color(0xFF22D3EE),
        unlockLabel = "Complete 1 lesson"
    ),
    PORTAL_DROP(
        displayName = "Portal",
        subtitle = "Glowing rift swallows the king",
        durationMs = 2500,
        dialogDelayMs = 2000L,
        accentColor = Color(0xFFC084FC),
        unlockLabel = "Finish 1 endgame drill"
    ),
    CROWN_CRUSH(
        displayName = "Crown Crush",
        subtitle = "Giant golden crown drops from above",
        durationMs = 2450,
        dialogDelayMs = 1950L,
        accentColor = Color(0xFFFDE047),
        unlockLabel = "Win 2 games"
    ),
    TSUNAMI_WAVE(
        displayName = "Tsunami",
        subtitle = "Tidal wall sweeps the king off the board",
        durationMs = 2400,
        dialogDelayMs = 1900L,
        accentColor = Color(0xFF0EA5E9)
    ),
    TORNADO_SPIN(
        displayName = "Tornado",
        subtitle = "Whirling funnel launches the king skyward",
        durationMs = 2450,
        dialogDelayMs = 1950L,
        accentColor = Color(0xFFCBD5E1),
        unlockLabel = "Win 1 game"
    ),
    ORBITAL_BEAM(
        displayName = "Orbital Beam",
        subtitle = "Satellite plasma laser vaporizes the square",
        durationMs = 2400,
        dialogDelayMs = 1900L,
        accentColor = Color(0xFFEC4899),
        unlockLabel = "Solve 3 puzzles"
    ),
    KNIGHT_STAMPEDE(
        displayName = "Stampede",
        subtitle = "Charging cavalry blasts straight across the rank",
        durationMs = 2350,
        dialogDelayMs = 1850L,
        accentColor = Color(0xFFF59E0B),
        unlockLabel = "Reach Level 3"
    );

    fun isUnlocked(stats: UnlockStats): Boolean = when (this) {
        SLOW_TIME, SHATTER, UFO_ABDUCTION, SLICE, BURN, TSUNAMI_WAVE -> true
        LIGHTNING -> stats.gamesPlayed >= 1
        ICE_FREEZE -> stats.puzzlesSolved >= 1
        BLACK_HOLE -> stats.wins >= 1 || stats.openingsCompleted >= 1
        METEOR_SMASH -> stats.level >= 2
        GLITCH_DELETE -> stats.lessonsCompleted >= 1
        PORTAL_DROP -> stats.endgamesCompleted >= 1
        CROWN_CRUSH -> stats.wins >= 2
        TORNADO_SPIN -> stats.wins >= 1
        ORBITAL_BEAM -> stats.puzzlesSolved >= 3
        KNIGHT_STAMPEDE -> stats.level >= 3
    }

    companion object {
        fun fromNameSafe(name: String): CheckmateEffect =
            entries.firstOrNull { it.name == name } ?: SLOW_TIME
    }
}

enum class CaptureEffect(
    val displayName: String,
    val accentColor: Color
) {
    SPARKS("Sparks", Color(0xFFFFFFFF)),
    SHOCKWAVE("Shockwave", Color(0xFF34D399)),
    INK_SPLASH("Ink Splash", Color(0xFFA78BFA)),
    FLAME_POP("Flame Pop", Color(0xFFFB923C)),
    LIGHTNING_ARC("Static", Color(0xFF38BDF8));

    companion object {
        fun fromNameSafe(name: String): CaptureEffect =
            entries.firstOrNull { it.name == name } ?: SPARKS
    }
}

enum class PromotionEffect(
    val displayName: String,
    val accentColor: Color,
    val subtitle: String
) {
    ASCENSION_HALO("Ascension", Color(0xFFFBBF24), "Golden light pillar & halo rings"),
    STARBURST_NOVA("Starburst", Color(0xFF38BDF8), "Radiant 8-point flare & sparks"),
    ROYAL_CROWNING("Royal Crown", Color(0xFFA78BFA), "Descending crown & confetti"),
    PHOENIX_RISE("Phoenix", Color(0xFFFB923C), "Fiery wings & rising embers"),
    CRYSTAL_BLOOM("Prism Bloom", Color(0xFF34D399), "Spinning emerald crystal petals");

    companion object {
        fun fromNameSafe(name: String): PromotionEffect =
            entries.firstOrNull { it.name == name } ?: ASCENSION_HALO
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
    BEGINNER("Beginner", 600, 1, 0.22, 160, "Friendly & instructive"),
    CLUB("Club", 1100, 2, 0.08, 85, "Solid opening & tactics"),
    INTERMEDIATE("Intermediate", 1500, 2, 0.02, 40, "Spots forks & pins"),
    ADVANCED("Advanced", 1900, 3, 0.0, 18, "Sharp positional play"),
    MASTER("Master", 2300, 3, 0.0, 5, "Deep tactical vision"),
    GRANDMASTER("Grandmaster", 2720, 4, 0.0, 0, "Relentless precision")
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
