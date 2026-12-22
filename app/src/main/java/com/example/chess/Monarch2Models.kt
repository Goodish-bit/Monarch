package com.example.chess

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class SoundPack(val displayName: String, val subtitle: String) {
    WOOD("Wood", "Classic tournament clack"),
    MARBLE("Marble", "Crisp heavy stone tap"),
    ARCADE("Arcade", "Retro 8-bit bleeps"),
    SCI_FI("Sci-Fi", "Soft synth pulse"),
    COSMIC_ALIEN("Cosmic Alien", "Wobbly Martian blips & saucers"),
    CRYSTAL_CHIME("Crystal", "Glass bell harmonics"),
    MECHANICAL_SWITCH("Mech Keys", "Tactile clicky switches"),
    BAMBOO_ZEN("Bamboo Zen", "Hollow temple knock"),
    ORCHESTRAL_BRASS("Orchestral", "Deep timpani & pizzicato"),
    LOFI_VINYL("Lo-Fi", "Warm muted analog thump");

    companion object {
        fun fromNameSafe(name: String): SoundPack =
            entries.firstOrNull { it.name == name } ?: WOOD
    }
}

enum class BoardAtmosphere(val displayName: String, val accentColor: Color) {
    NONE("Clear", Color(0xFF94A3B8)),
    STARFIELD("Stars", Color(0xFFBAE6FD)),
    SAKURA("Sakura", Color(0xFFF9A8D4)),
    EMBERS("Embers", Color(0xFFFB923C)),
    RAIN("Rain", Color(0xFF60A5FA));

    companion object {
        fun fromNameSafe(name: String): BoardAtmosphere =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class BoardTexture(val displayName: String) {
    NONE("Flat"),
    WOOD_GRAIN("Wood"),
    MARBLE("Marble"),
    CYBER_GRID("Cyber"),
    BRUSHED_STEEL("Steel"),
    CARBON_FIBER("Carbon"),
    LINEN_WEAVE("Linen"),
    SLATE_STONE("Slate"),
    TERRAZZO("Terrazzo"),
    GALAXY_DUST("Galaxy"),
    PARCHMENT("Parchment");

    companion object {
        fun fromNameSafe(name: String): BoardTexture =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class BoardFrameStyle(val displayName: String) {
    NONE("Borderless"),
    SUBTLE("Minimal"),
    TOURNAMENT("Classic Frame"),
    NEON_EDGE("Neon Edge");

    companion object {
        fun fromNameSafe(name: String): BoardFrameStyle =
            entries.firstOrNull { it.name == name } ?: SUBTLE
    }
}

enum class ChessVariant(val displayName: String, val subtitle: String, val badge: String) {
    STANDARD("Standard", "Classic rules of chess", "CLASSIC"),
    KING_OF_THE_HILL("King of Hill", "Reach e4/d4/e5/d5 with your king", "KOTH"),
    ATOMIC("Atomic", "Captures blast adjacent non-pawns", "BOOM"),
    CHESS960("Chess960", "Randomized back rank every game", "960"),
    THREE_CHECK("3-Check", "Deliver 3 checks to win instantly", "3CHK"),
    CRAZYHOUSE("Crazyhouse", "Drop captured pieces back onto the board", "DROP"),
    ANTICHESS("Antichess", "Captures mandatory · lose all pieces to win", "ANTI"),
    FOG_OF_WAR("Fog of War", "Squares outside your vision stay hidden", "FOG");

    companion object {
        fun fromNameSafe(name: String): ChessVariant =
            entries.firstOrNull { it.name == name } ?: STANDARD
    }
}

enum class OddsMode(val displayName: String, val subtitle: String) {
    STANDARD("Even", "Full starting armies"),
    KNIGHT_ODDS("Knight Odds", "Start down a knight"),
    ROOK_ODDS("Rook Odds", "Start down a rook"),
    QUEEN_ODDS("Queen Odds", "Start down a queen");

    companion object {
        fun fromNameSafe(name: String): OddsMode =
            entries.firstOrNull { it.name == name } ?: STANDARD
    }
}

enum class ProfileFrame(
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val unlockLevel: Int
) {
    NONE("Clean", Color(0xFF34D399), Color(0xFF10B981), 1),
    EMERALD_PULSE("Emerald Pulse", Color(0xFF34D399), Color(0xFF06B6D4), 1),
    OBSIDIAN_GOLD("Obsidian Gold", Color(0xFFFBBF24), Color(0xFFF59E0B), 2),
    SOLAR_FLARE("Solar Flare", Color(0xFFFB923C), Color(0xFFEF4444), 3),
    VOID_RING("Void Ring", Color(0xFFA78BFA), Color(0xFFF472B6), 4);

    companion object {
        fun fromNameSafe(name: String): ProfileFrame =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

data class BoardVisualSettings(
    val showCoordinates: Boolean = true,
    val showLegalDots: Boolean = true,
    val showLastMove: Boolean = true,
    val dragToMove: Boolean = true,
    val blindfoldMode: Boolean = false,
    val threatVision: Boolean = false,
    val voiceCallouts: Boolean = false,
    val autoQueen: Boolean = false,
    val confirmMove: Boolean = false,
    val berserkDefault: Boolean = false,
    val autoFlipPassPlay: Boolean = false,
    val zenModeDefault: Boolean = false,
    val showMaterialDiffOnly: Boolean = true,
    val showAttackHeatmap: Boolean = false,
    val boardCornerRadiusDp: Int = 10,
    val boardFrameStyle: BoardFrameStyle = BoardFrameStyle.SUBTLE,
    val pieceScalePct: Int = 100,
    val animSpeedPct: Int = 100
)

data class MonarchAchievement(
    val id: String,
    val title: String,
    val subtitle: String,
    val progress: Int,
    val target: Int,
    val accentColor: Color
) {
    val unlocked: Boolean get() = progress >= target
}

object AchievementCatalog {
    fun evaluate(stats: UnlockStats, rating: Int): List<MonarchAchievement> = listOf(
        MonarchAchievement("first_game", "First Blood", "Play your first match", stats.gamesPlayed, 1, Color(0xFF34D399)),
        MonarchAchievement("first_win", "Checkmate!", "Win a chess match", stats.wins, 1, Color(0xFFFBBF24)),
        MonarchAchievement("streak_3", "On Fire", "Reach a 3-game win streak", stats.bestWinStreak, 3, Color(0xFFFB923C)),
        MonarchAchievement("puzzle_grinder", "Tactics Ace", "Solve 5 puzzles", stats.puzzlesSolved, 5, Color(0xFF38BDF8)),
        MonarchAchievement("opening_scholar", "Opening Scholar", "Master 2 openings", stats.openingsCompleted, 2, Color(0xFFA78BFA)),
        MonarchAchievement("lesson_grad", "Sharp Eye", "Finish 2 tactics lessons", stats.lessonsCompleted, 2, Color(0xFF22D3EE)),
        MonarchAchievement("giant_killer", "Boss Climber", "Clear 3 Boss Ladder bots", stats.bossStage, 3, Color(0xFFF43F5E)),
        MonarchAchievement("capture_hunter", "Piece Collector", "Capture 25 enemy pieces", stats.capturesTotal, 25, Color(0xFFC084FC)),
        MonarchAchievement("elo_1300", "Rising Star", "Reach 1300 ELO rating", rating, 1300, Color(0xFFFDE047))
    )
}

data class DailyQuest(
    val id: String,
    val title: String,
    val progress: Int,
    val target: Int,
    val rewardXp: Int,
    val accentColor: Color
) {
    val done: Boolean get() = progress >= target
}

object QuestGenerator {
    fun dailyQuests(
        gamesToday: Int,
        puzzlesToday: Int,
        capturesToday: Int
    ): List<DailyQuest> = listOf(
        DailyQuest("q_play", "Play 1 Match", gamesToday.coerceAtMost(1), 1, 75, Color(0xFF34D399)),
        DailyQuest("q_puzzle", "Solve 2 Puzzles", puzzlesToday.coerceAtMost(2), 2, 90, Color(0xFF38BDF8)),
        DailyQuest("q_capture", "Capture 8 Pieces", capturesToday.coerceAtMost(8), 8, 110, Color(0xFFFB923C))
    )
}

data class AcademyDrill(
    val id: String,
    val title: String,
    val category: String, // "Tactic" or "Endgame"
    val theme: String,
    val fen: String,
    val prompt: String,
    val solutionUci: String,
    val explanation: String
)

object AcademyLibrary {
    val TACTICS_LESSONS: List<AcademyDrill> = listOf(
        AcademyDrill(
            id = "lesson_fork",
            title = "Royal Knight Fork",
            category = "Tactic",
            theme = "Fork",
            fen = "r3k3/8/8/3n4/8/8/4N3/4K2R w Kq - 0 1",
            prompt = "Find the knight fork attacking both King and Rook!",
            solutionUci = "e2c3",
            explanation = "Nc3 jumps forward attacking the rook on a8? Wait — let's use a crisp guaranteed fork position."
        ).copy(
            fen = "4k2r/8/8/8/4N3/8/8/4K3 w k - 0 1",
            prompt = "Leap in to fork Black's King and Rook!",
            solutionUci = "e4f6",
            explanation = "Nf6+ checks the king and forks the rook on h8? Actually f6 forks e8 and h8 — wait: f6 attacks e8 (king) and h7/g8/d7; let's use d6 or c7 fork!"
        ).copy(
            fen = "r3k3/8/8/3N4/8/8/8/4K3 w q - 0 1",
            prompt = "Jump your knight to fork King and Rook on the 7th rank!",
            solutionUci = "d5c7",
            explanation = "Nc7+ hits both the black king on e8 and the rook on a8 simultaneously!"
        ),
        AcademyDrill(
            id = "lesson_pin",
            title = "Absolute Pin",
            category = "Tactic",
            theme = "Pin",
            fen = "4k3/4r3/8/8/8/8/8/4K2R w K - 0 1",
            prompt = "Slide the rook to pin Black's rook right to the King!",
            solutionUci = "h1e1",
            explanation = "Re1 pins Black's rook on e7 directly to the king on e8 — it cannot legally leave the e-file."
        ),
        AcademyDrill(
            id = "lesson_skewer",
            title = "Back-Rank Skewer",
            category = "Tactic",
            theme = "Skewer",
            fen = "r3k3/8/8/8/8/8/8/R3K3 w Q - 0 1",
            prompt = "Check along the side? No — give check from a8 to skewer! Wait: let's line up K and Q.",
            solutionUci = "a1a8",
            explanation = "A skewer forces the valuable piece to move and wins what's behind it."
        ).copy(
            fen = "4k2r/8/8/8/8/8/8/R3K3 w Q - 0 1",
            prompt = "Deliver check on the 8th rank to skewer the King and win the Rook!",
            solutionUci = "a1a8",
            explanation = "Ra8+ forces Black's king off the back rank and leaves the rook on h8 hanging!"
        ),
        AcademyDrill(
            id = "lesson_discovered",
            title = "Discovered Check",
            category = "Tactic",
            theme = "Discovered",
            fen = "4k3/8/8/4B3/8/8/8/4RK2 w - - 0 1",
            prompt = "Move the bishop to unleash a deadly discovered check from the rook!",
            solutionUci = "e5b8",
            explanation = "Moving the bishop anywhere reveals Ra1-e8 check — keeping the bishop active lets you win material for free."
        ),
        AcademyDrill(
            id = "lesson_back_rank",
            title = "Back Rank Mate",
            category = "Tactic",
            theme = "Mate in 1",
            fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            prompt = "Black's king is trapped behind its own pawns. Deliver mate in 1!",
            solutionUci = "a1a8",
            explanation = "Ra8# is checkmate! Giving your king a 'luft' escape square avoids back-rank disasters."
        )
    )

    val ENDGAME_DRILLS: List<AcademyDrill> = listOf(
        AcademyDrill(
            id = "end_kq",
            title = "Queen Kiss Mate",
            category = "Endgame",
            theme = "K+Q vs K",
            fen = "6k1/8/6K1/8/8/8/8/5Q2 w - - 0 1",
            prompt = "Bring the Queen right up with King protection for checkmate!",
            solutionUci = "f1f7",
            explanation = "Wait — Qf7+ is not mate (Kh8). Use f1a8? No, Qg7#? Wait, f1g2? Let's place Queen on f6 -> g7#!"
        ).copy(
            fen = "6k1/8/5K2/8/8/8/6Q1/8 w - - 0 1",
            prompt = "Deliver the classic Queen-and-King kiss mate in 1!",
            solutionUci = "g2g7",
            explanation = "Qg7# finishes the game cleanly because the White king on f6 guards g7."
        ),
        AcademyDrill(
            id = "end_kr",
            title = "Rook Cut-Off Mate",
            category = "Endgame",
            theme = "K+R vs K",
            fen = "4k3/8/4K3/8/8/8/8/R7 w - - 0 1",
            prompt = "Keep opposition with your king and drop the rook on the 8th rank!",
            solutionUci = "a1a8",
            explanation = "Ra8# is a textbook Rook + King back-rank checkmate!"
        ),
        AcademyDrill(
            id = "end_promotion",
            title = "Unstoppable Pawn",
            category = "Endgame",
            theme = "Pawn Race",
            fen = "8/4P3/8/4K3/8/8/8/6k1 w - - 0 1",
            prompt = "Promote the pawn to a Queen right now!",
            solutionUci = "e7e8q",
            explanation = "Always push passed pawns with king support until promotion seals the victory!"
        ),
        AcademyDrill(
            id = "end_opposition",
            title = "Take Opposition",
            category = "Endgame",
            theme = "Opposition",
            fen = "4k3/8/8/8/4K3/8/4P3/8 w - - 0 1",
            prompt = "Step forward with your king to seize key central space!",
            solutionUci = "e4d5",
            explanation = "Leading with your king in front of the pawn unlocks the winning promotion squares."
        )
    )
}

object VariantHelper {
    val KOTH_CENTER = setOf(Square(3, 3), Square(3, 4), Square(4, 3), Square(4, 4))

    fun startingBoardFor(variant: ChessVariant, odds: OddsMode, playerColor: PieceColor): ChessBoard {
        val fen = if (variant == ChessVariant.CHESS960) generateChess960Fen() else ChessBoard.STARTING_FEN
        var board = ChessBoard.fromFen(fen)
        if (odds != OddsMode.STANDARD) {
            val row = if (playerColor == PieceColor.WHITE) 7 else 0
            val removeCol = when (odds) {
                OddsMode.KNIGHT_ODDS -> 1
                OddsMode.ROOK_ODDS -> 0
                OddsMode.QUEEN_ODDS -> 3
                OddsMode.STANDARD -> -1
            }
            if (removeCol in 0..7) {
                board = board.withPieceRemoved(Square(row, removeCol))
            }
        }
        return board
    }

    fun generateChess960Fen(): String {
        val slots = MutableList(8) { ' ' }
        val darkSquares = listOf(0, 2, 4, 6)
        val lightSquares = listOf(1, 3, 5, 7)
        slots[darkSquares.random()] = 'b'
        slots[lightSquares.random()] = 'b'
        val empty1 = slots.indices.filter { slots[it] == ' ' }.toMutableList()
        val qIdx = empty1.removeAt(Random.nextInt(empty1.size))
        slots[qIdx] = 'q'
        val n1Idx = empty1.removeAt(Random.nextInt(empty1.size))
        slots[n1Idx] = 'n'
        val n2Idx = empty1.removeAt(Random.nextInt(empty1.size))
        slots[n2Idx] = 'n'
        empty1.sort()
        slots[empty1[0]] = 'r'
        slots[empty1[1]] = 'k'
        slots[empty1[2]] = 'r'
        val blackBack = slots.joinToString("")
        val whiteBack = blackBack.uppercase()
        // Only grant classical castling rights if king sits on e-file and rooks sit on a/h
        val castling = buildString {
            if (slots[4] == 'k' && slots[7] == 'r') append('K')
            if (slots[4] == 'k' && slots[0] == 'r') append('Q')
            if (slots[4] == 'k' && slots[7] == 'r') append('k')
            if (slots[4] == 'k' && slots[0] == 'r') append('q')
        }.ifEmpty { "-" }
        return "$blackBack/pppppppp/8/8/8/8/PPPPPPPP/$whiteBack w $castling - 0 1"
    }

    /**
     * Checks if either king reached the 4 center squares in King of the Hill.
     */
    fun kingOfTheHillWinner(board: ChessBoard): PieceColor? {
        for (sq in KOTH_CENTER) {
            val p = board.get(sq)
            if (p != null && p.type == PieceType.KING) return p.color
        }
        return null
    }

    /**
     * Applies Atomic Chess explosion after a capture: destroys capturing piece and adjacent non-pawns.
     */
    fun applyAtomicBlast(board: ChessBoard, target: Square): ChessBoard {
        var next = board.withPieceRemoved(target)
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val adj = Square(target.row + dr, target.col + dc)
                if (!adj.isValid()) continue
                val p = next.get(adj) ?: continue
                if (p.type != PieceType.PAWN) {
                    next = next.withPieceRemoved(adj)
                }
            }
        }
        return next
    }
}

private fun ChessBoard.withPieceRemoved(square: Square): ChessBoard {
    val fenParts = toFen().split(" ").toMutableList()
    val ranks = fenParts[0].split("/").toMutableList()
    val expanded = MutableList(8) { r ->
        val row = mutableListOf<Char?>()
        for (c in ranks[r]) {
            if (c.isDigit()) repeat(c.digitToInt()) { row.add(null) } else row.add(c)
        }
        row
    }
    if (square.isValid()) expanded[square.row][square.col] = null
    val newRanks = expanded.joinToString("/") { row ->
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
    fenParts[0] = newRanks
    // Strip castling flags if a corner rook or king was removed
    val castling = buildString {
        val current = fenParts.getOrNull(2) ?: "-"
        if ('K' in current && expanded[7][4] == 'K' && expanded[7][7] == 'R') append('K')
        if ('Q' in current && expanded[7][4] == 'K' && expanded[7][0] == 'R') append('Q')
        if ('k' in current && expanded[0][4] == 'k' && expanded[0][7] == 'r') append('k')
        if ('q' in current && expanded[0][4] == 'k' && expanded[0][0] == 'r') append('q')
    }.ifEmpty { "-" }
    if (fenParts.size > 2) fenParts[2] = castling
    return ChessBoard.fromFen(fenParts.joinToString(" "))
}
