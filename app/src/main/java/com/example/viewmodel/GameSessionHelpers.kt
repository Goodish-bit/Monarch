package com.example.viewmodel

import com.example.chess.AntichessHelper
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.ChessVariant
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.VariantHelper
import com.example.chess.isGameOver

internal object GameSessionHelpers {
    fun evaluateGameOverBanner(
        status: GameStatus,
        mode: ActiveGameMode,
        playerColor: PieceColor,
        p1Name: String = "White",
        p2Name: String = "Black"
    ): Pair<String?, String?> {
        return when (status) {
            GameStatus.CHECKMATE_WHITE_WINS -> {
                val title = when {
                    mode == ActiveGameMode.PASS_AND_PLAY -> "${if (p1Name.isNotBlank() && p1Name != "Player 1") p1Name else "White"} Wins"
                    playerColor == PieceColor.WHITE -> "Victory"
                    else -> "Defeat"
                }
                title to "Checkmate"
            }
            GameStatus.CHECKMATE_BLACK_WINS -> {
                val title = when {
                    mode == ActiveGameMode.PASS_AND_PLAY -> "${if (p2Name.isNotBlank() && p2Name != "Player 2") p2Name else "Black"} Wins"
                    playerColor == PieceColor.BLACK -> "Victory"
                    else -> "Defeat"
                }
                title to "Checkmate"
            }
            GameStatus.STALEMATE -> "Draw" to "Stalemate"
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Draw" to "Insufficient material"
            GameStatus.DRAW_FIFTY_MOVE -> "Draw" to "50-move rule"
            GameStatus.DRAW_THREEFOLD_REPETITION -> "Draw" to "Threefold repetition"
            else -> null to null
        }
    }

    fun recomputeCaptures(
        snapshots: List<ChessBoard>,
        moves: List<MoveRecord>
    ): Pair<List<PieceType>, List<PieceType>> {
        val capW = mutableListOf<PieceType>()
        val capB = mutableListOf<PieceType>()
        for (i in moves.indices) {
            val before = snapshots.getOrNull(i) ?: continue
            val m = moves[i].move
            val captured = when {
                m.isEnPassant -> PieceType.PAWN
                m.isCapture -> before.get(m.to)?.type
                else -> null
            } ?: continue
            if (before.sideToMove == PieceColor.WHITE) capW.add(captured) else capB.add(captured)
        }
        return capW to capB
    }

    fun computeVariantTransition(
        current: ActiveGameState,
        move: ChessMove
    ): TransitionResult {
        val movedColor = current.board.sideToMove
        val capturedPieceType = when {
            move.isEnPassant -> PieceType.PAWN
            move.isCapture -> current.board.get(move.to)?.type
            else -> null
        }
        var nextBoard = current.board.applyUnchecked(move)
        if (current.variant == ChessVariant.ATOMIC && move.isCapture) {
            nextBoard = VariantHelper.applyAtomicBlast(nextBoard, move.to)
        }
        val kothWinner = if (current.variant == ChessVariant.KING_OF_THE_HILL) VariantHelper.kingOfTheHillWinner(nextBoard) else null
        val gaveCheck = nextBoard.isInCheck(nextBoard.sideToMove)
        val newWChecks = if (current.variant == ChessVariant.THREE_CHECK && movedColor == PieceColor.WHITE && gaveCheck) current.whiteChecksGiven + 1 else current.whiteChecksGiven
        val newBChecks = if (current.variant == ChessVariant.THREE_CHECK && movedColor == PieceColor.BLACK && gaveCheck) current.blackChecksGiven + 1 else current.blackChecksGiven
        val threeCheckWinner = when {
            current.variant == ChessVariant.THREE_CHECK && newWChecks >= 3 -> PieceColor.WHITE
            current.variant == ChessVariant.THREE_CHECK && newBChecks >= 3 -> PieceColor.BLACK
            else -> null
        }
        val antichessWinner = if (current.variant == ChessVariant.ANTICHESS) {
            val moverCount = AntichessHelper.pieceCount(nextBoard, movedColor)
            val oppCount = AntichessHelper.pieceCount(nextBoard, movedColor.opposite())
            when {
                moverCount == 0 -> movedColor
                oppCount == 0 -> movedColor.opposite()
                nextBoard.generateLegalMoves(nextBoard.sideToMove).isEmpty() -> nextBoard.sideToMove
                else -> null
            }
        } else null

        val nextStatus = when {
            kothWinner == PieceColor.WHITE -> GameStatus.CHECKMATE_WHITE_WINS
            kothWinner == PieceColor.BLACK -> GameStatus.CHECKMATE_BLACK_WINS
            threeCheckWinner == PieceColor.WHITE -> GameStatus.CHECKMATE_WHITE_WINS
            threeCheckWinner == PieceColor.BLACK -> GameStatus.CHECKMATE_BLACK_WINS
            antichessWinner == PieceColor.WHITE -> GameStatus.CHECKMATE_WHITE_WINS
            antichessWinner == PieceColor.BLACK -> GameStatus.CHECKMATE_BLACK_WINS
            current.variant == ChessVariant.ATOMIC && nextBoard.findKing(PieceColor.WHITE) == null -> GameStatus.CHECKMATE_BLACK_WINS
            current.variant == ChessVariant.ATOMIC && nextBoard.findKing(PieceColor.BLACK) == null -> GameStatus.CHECKMATE_WHITE_WINS
            else -> nextBoard.evaluateStatus()
        }

        val (title, rawReason) = evaluateGameOverBanner(
            status = nextStatus,
            mode = current.mode,
            playerColor = current.playerColor,
            p1Name = if (current.playerColor == PieceColor.WHITE) current.player1Name else current.opponentName,
            p2Name = if (current.playerColor == PieceColor.WHITE) current.opponentName else current.player1Name
        )
        val reason = when {
            kothWinner != null -> "King of the Hill!"
            threeCheckWinner != null -> "3-Check Victory!"
            antichessWinner != null -> "Antichess Victory!"
            current.variant == ChessVariant.ATOMIC && nextStatus.isGameOver() && rawReason == "Checkmate" -> "Atomic blast!"
            else -> rawReason
        }
        return TransitionResult(
            nextBoard = nextBoard,
            nextStatus = nextStatus,
            capturedPieceType = capturedPieceType,
            whiteChecksGiven = newWChecks,
            blackChecksGiven = newBChecks,
            bannerTitle = title,
            bannerReason = reason
        )
    }

    data class TransitionResult(
        val nextBoard: ChessBoard,
        val nextStatus: GameStatus,
        val capturedPieceType: PieceType?,
        val whiteChecksGiven: Int,
        val blackChecksGiven: Int,
        val bannerTitle: String?,
        val bannerReason: String?
    )
}
