package com.example

import com.example.chess.ChessAiEngine
import com.example.chess.ChessBoard
import com.example.chess.GameStatus
import com.example.chess.PuzzleLibrary
import com.example.chess.AiDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    @Test
    fun startingPositionHas20LegalMoves() {
        val board = ChessBoard.fromFen(ChessBoard.STARTING_FEN)
        val moves = board.generateLegalMoves()
        assertEquals(20, moves.size)
    }

    @Test
    fun foolsMateDetectedAsBlackWin() {
        var board = ChessBoard.fromFen(ChessBoard.STARTING_FEN)
        for (uci in listOf("f2f3", "e7e5", "g2g4", "d8h4")) {
            val move = board.findLegalMoveByUci(uci)
            assertNotNull("Move $uci should be legal", move)
            board = board.applyUnchecked(move!!)
        }
        assertEquals(GameStatus.CHECKMATE_BLACK_WINS, board.evaluateStatus())
    }

    @Test
    fun allVerifiedPuzzlesHaveLegalSolutionMoves() {
        for (puzzle in PuzzleLibrary.ALL) {
            var board = ChessBoard.fromFen(puzzle.fen)
            for (uci in puzzle.solutionUci) {
                val move = board.findLegalMoveByUci(uci)
                assertNotNull("Puzzle ${puzzle.id}: solution move $uci must be legal in FEN ${puzzle.fen}", move)
                board = board.applyUnchecked(move!!)
            }
        }
    }

    @Test
    fun aiChoosesLegalMoveAndProducesEvaluation() {
        val board = ChessBoard.fromFen(ChessBoard.STARTING_FEN)
        val aiMove = ChessAiEngine.chooseAiMove(board, AiDifficulty.INTERMEDIATE)
        assertNotNull(aiMove)
        val eval = ChessAiEngine.analyzePosition(board, depth = 1)
        assertNotNull(eval.bestMove)
        assertTrue(eval.bestMoveSan.isNotBlank())
    }
}
