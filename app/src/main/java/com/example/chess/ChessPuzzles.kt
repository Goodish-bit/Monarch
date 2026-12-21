package com.example.chess

import java.util.Calendar
import java.util.Locale

enum class PuzzleCategory(val label: String) {
    DAILY("Daily Challenge"),
    MATE("Checkmate"),
    TACTICS("Tactics"),
    ENDGAME("Endgame")
}

data class ChessPuzzle(
    val id: String,
    val title: String,
    val theme: String,
    val category: PuzzleCategory,
    val rating: Int,
    val fen: String,
    val solutionUci: List<String>,
    val hint: String,
    val explanation: String
) {
    fun playerColor(): PieceColor = ChessBoard.fromFen(fen).sideToMove
}

object PuzzleLibrary {
    val ALL: List<ChessPuzzle> = listOf(
        ChessPuzzle(
            id = "v01_scholars_mate",
            title = "F7 Royal Finish",
            theme = "Mate in 1",
            category = PuzzleCategory.MATE,
            rating = 650,
            fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4",
            solutionUci = listOf("h5f7"),
            hint = "Look at the weakly guarded pawn next to Black's king.",
            explanation = "Qxf7# is instant checkmate. The bishop on c4 defends the queen and cuts off every escape square."
        ),
        ChessPuzzle(
            id = "v02_back_rank",
            title = "Corridor Collapse",
            theme = "Back-Rank Mate",
            category = PuzzleCategory.MATE,
            rating = 720,
            fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            solutionUci = listOf("a1a8"),
            hint = "Black's own pawns trap the king on the back rank.",
            explanation = "Ra8# delivers a classic back-rank checkmate. Without luft, the Black king cannot escape."
        ),
        ChessPuzzle(
            id = "v03_ladder_mate",
            title = "Twin Rooks",
            theme = "Ladder Mate",
            category = PuzzleCategory.ENDGAME,
            rating = 600,
            fen = "7k/R7/1R6/8/8/8/8/6K1 w - - 0 1",
            solutionUci = listOf("b6b8"),
            hint = "Your rook on a7 already controls the 7th rank.",
            explanation = "Rb8# closes the final corridor for a textbook two-rook ladder checkmate."
        ),
        ChessPuzzle(
            id = "v04_arabian_mate",
            title = "Arabian Motif",
            theme = "Mate in 1",
            category = PuzzleCategory.MATE,
            rating = 980,
            fen = "7k/7p/5N2/8/8/8/8/6RK w - - 0 1",
            solutionUci = listOf("g1g8"),
            hint = "The knight guards g8 and takes away the king's flight square.",
            explanation = "Rg8# is the timeless Arabian mate: the knight shields the rook and controls h7."
        ),
        ChessPuzzle(
            id = "v05_knight_royal_fork",
            title = "Royal Fork",
            theme = "Knight Fork",
            category = PuzzleCategory.TACTICS,
            rating = 910,
            fen = "r3k3/p1p2ppp/2n5/3N4/4P3/8/PPP2PPP/4K3 w - - 0 1",
            solutionUci = listOf("d5c7"),
            hint = "Strike c7 to check the Black king and attack the rook on a8.",
            explanation = "Nxc7+ forks the Black king on e8 and the rook on a8, winning a full rook cleanly."
        ),
        ChessPuzzle(
            id = "v06_kiss_of_death",
            title = "Queen's Embrace",
            theme = "Mate in 1",
            category = PuzzleCategory.ENDGAME,
            rating = 700,
            fen = "6k1/5Q2/6K1/8/8/8/8/8 w - - 0 1",
            solutionUci = listOf("f7g7"),
            hint = "Move the queen right next to the Black king, supported by your own king.",
            explanation = "Qg7# is checkmate supported by the king on g6 — an essential endgame checkmate pattern."
        ),
        ChessPuzzle(
            id = "v07_queen_diagonal_mate",
            title = "Alabaster Diagonal",
            theme = "Mate in 1",
            category = PuzzleCategory.MATE,
            rating = 890,
            fen = "6k1/5ppp/8/8/3Q4/2B5/5PPP/6K1 w - - 0 1",
            solutionUci = listOf("d4g7"),
            hint = "Your bishop on c3 creates a deadly battery aimed straight at g7.",
            explanation = "Qxg7# crashes directly onto the king's shield, protected from afar by the bishop on c3."
        ),
        ChessPuzzle(
            id = "v08_fools_mate_pattern",
            title = "Wing Weakness",
            theme = "Mate in 1",
            category = PuzzleCategory.TACTICS,
            rating = 680,
            fen = "rnbqkbnr/ppppp2p/5p2/6p1/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 3",
            solutionUci = listOf("d1h5"),
            hint = "Black weakened the e8–h5 diagonal by pushing both f- and g-pawns.",
            explanation = "Qh5# punishes the exposed king diagonally for a dramatic Fool's Mate finish."
        ),
        ChessPuzzle(
            id = "v09_smothered_mate",
            title = "Iron Box",
            theme = "Smothered Mate",
            category = PuzzleCategory.MATE,
            rating = 1180,
            fen = "6rk/6pp/8/4N3/8/8/6PP/6K1 w - - 0 1",
            solutionUci = listOf("e5f7"),
            hint = "Jump your knight into the pocket beside Black's cornered king.",
            explanation = "Nf7# is a true smothered mate — Black's own rook and pawns deny every single escape square."
        ),
        ChessPuzzle(
            id = "v10_skewer_rook",
            title = "Golden Skewer",
            theme = "Skewer",
            category = PuzzleCategory.TACTICS,
            rating = 1040,
            fen = "4q3/8/4k3/8/8/8/8/R5K1 w - - 0 1",
            solutionUci = listOf("a1e1"),
            hint = "Slide your rook onto the e-file to spear the king and queen.",
            explanation = "Re1+ skewers Black's king and queen on the same file, winning the queen decisively."
        ),
        ChessPuzzle(
            id = "v11_rook_endgame_mate",
            title = "Opposition Box",
            theme = "Endgame Mate",
            category = PuzzleCategory.ENDGAME,
            rating = 840,
            fen = "4k3/8/4K3/8/8/8/8/R7 w - - 0 1",
            solutionUci = listOf("a1a8"),
            hint = "Your king directly faces Black's king, blocking all three forward squares.",
            explanation = "Ra8# delivers the classic King + Rook box checkmate using direct opposition."
        ),
        ChessPuzzle(
            id = "v12_queen_promotion_mate",
            title = "Coronation Strike",
            theme = "Promotion Mate",
            category = PuzzleCategory.ENDGAME,
            rating = 1120,
            fen = "6k1/4Pppp/8/8/8/8/6PP/4R1K1 w - - 0 1",
            solutionUci = listOf("e7e8q"),
            hint = "Promote your passed pawn immediately with check.",
            explanation = "e8=Q# crowns a queen and delivers back-rank checkmate supported by the rook on e1."
        ),
        ChessPuzzle(
            id = "v13_bishop_back_rank",
            title = "Corner Sniper",
            theme = "Mate in 1",
            category = PuzzleCategory.TACTICS,
            rating = 1060,
            fen = "6k1/5p1p/6p1/8/8/2B5/5PPP/4R1K1 w - - 0 1",
            solutionUci = listOf("e1e8"),
            hint = "Black's dark squares around g8 are paralyzed by your bishop.",
            explanation = "Re8# is an immediate back-rank checkmate because the c3 bishop covers g7 and h8."
        ),
        ChessPuzzle(
            id = "v14_pinned_rook_mate",
            title = "Monarch's Verdict",
            theme = "Mate in 1",
            category = PuzzleCategory.MATE,
            rating = 1280,
            fen = "4r2k/6pp/6B1/8/8/8/5PPP/4R1K1 w - - 0 1",
            solutionUci = listOf("e1e8"),
            hint = "Exploit the pinned defender on the back rank.",
            explanation = "Rxe8# captures the rook and delivers checkmate because Black's pawns block the corner escape."
        )
    )

    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun todayPgnDate(): String {
        val cal = Calendar.getInstance()
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d.%02d.%02d", y, m, d)
    }

    fun dailyPuzzle(): ChessPuzzle {
        val cal = Calendar.getInstance()
        val daySeed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
        val index = Math.floorMod(daySeed, ALL.size)
        return ALL[index]
    }

    fun byCategory(category: PuzzleCategory): List<ChessPuzzle> =
        if (category == PuzzleCategory.DAILY) listOf(dailyPuzzle())
        else ALL.filter { it.category == category }
}
