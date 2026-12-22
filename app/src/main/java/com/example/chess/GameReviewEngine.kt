package com.example.chess

import kotlin.math.exp
import kotlin.math.roundToInt

data class PhaseAccuracy(
    val opening: Int,
    val middlegame: Int,
    val endgame: Int
)

data class MistakeDrill(
    val plyIndex: Int,
    val moveNumber: Int,
    val side: PieceColor,
    val sanPlayed: String,
    val quality: MoveQuality,
    val boardBefore: ChessBoard,
    val bestMove: ChessMove,
    val bestMoveSan: String
)

data class GameReviewSummary(
    val whiteAccuracy: Int,
    val blackAccuracy: Int,
    val playerAccuracy: Int,
    val moveGrades: List<MoveQuality>,
    val evalCurve: List<Float>, // -1f (Black winning) to +1f (White winning)
    val gradeCounts: Map<MoveQuality, Int>,
    val mistakeDrills: List<MistakeDrill>,
    val phaseAccuracy: PhaseAccuracy = PhaseAccuracy(85, 85, 85)
)

object GameReviewEngine {
    /**
     * Evaluates a game's board snapshots using ChessAiEngine (depth = 1 for crisp speed)
     * and computes real accuracy %, phase breakdown, per-move grades, eval curve, and mistake drills.
     */
    fun analyzeGame(
        boardSnapshots: List<ChessBoard>,
        playedMoves: List<ChessMove>,
        playedSans: List<String>,
        playerColor: PieceColor
    ): GameReviewSummary {
        if (boardSnapshots.size < 2 || playedMoves.isEmpty()) {
            return GameReviewSummary(
                whiteAccuracy = 80,
                blackAccuracy = 80,
                playerAccuracy = 80,
                moveGrades = emptyList(),
                evalCurve = listOf(0f),
                gradeCounts = emptyMap(),
                mistakeDrills = emptyList(),
                phaseAccuracy = PhaseAccuracy(80, 80, 80)
            )
        }

        val maxPlies = minOf(playedMoves.size, boardSnapshots.size - 1, 56)
        val evalsCp = ArrayList<Int>(maxPlies + 1)
        val bestMoves = ArrayList<EvaluationResult>(maxPlies)

        for (i in 0 until maxPlies) {
            val res = ChessAiEngine.analyzePosition(boardSnapshots[i], depth = 1)
            bestMoves.add(res)
            evalsCp.add(clampEval(res))
        }
        val finalRes = ChessAiEngine.analyzePosition(boardSnapshots[maxPlies], depth = 1)
        evalsCp.add(clampEval(finalRes))

        val moveGrades = mutableListOf<MoveQuality>()
        val whiteLosses = mutableListOf<Int>()
        val blackLosses = mutableListOf<Int>()
        val openingLosses = mutableListOf<Int>()
        val middleLosses = mutableListOf<Int>()
        val endgameLosses = mutableListOf<Int>()
        val counts = mutableMapOf<MoveQuality, Int>()
        val drills = mutableListOf<MistakeDrill>()

        for (i in 0 until maxPlies) {
            val boardBefore = boardSnapshots[i]
            val side = boardBefore.sideToMove
            val beforeCp = evalsCp[i]
            val afterCp = evalsCp[i + 1]
            val cpLoss = (if (side == PieceColor.WHITE) beforeCp - afterCp else afterCp - beforeCp).coerceAtLeast(0)
            if (side == PieceColor.WHITE) whiteLosses.add(cpLoss) else blackLosses.add(cpLoss)

            if (side == playerColor) {
                when {
                    i < 16 -> openingLosses.add(cpLoss)
                    i < 38 -> middleLosses.add(cpLoss)
                    else -> endgameLosses.add(cpLoss)
                }
            }

            val best = bestMoves[i]
            val matchedBest = best.bestMove != null && playedMoves[i].from == best.bestMove.from && playedMoves[i].to == best.bestMove.to
            val grade = when {
                matchedBest && cpLoss == 0 && (i >= 6 && playedMoves[i].isCapture) -> MoveQuality.BRILLIANT
                matchedBest || cpLoss <= 18 -> MoveQuality.BEST
                cpLoss <= 55 -> MoveQuality.GOOD
                cpLoss <= 125 -> MoveQuality.INACCURACY
                cpLoss <= 260 -> MoveQuality.MISTAKE
                else -> MoveQuality.BLUNDER
            }
            moveGrades.add(grade)
            counts[grade] = (counts[grade] ?: 0) + 1

            if (side == playerColor && (grade == MoveQuality.MISTAKE || grade == MoveQuality.BLUNDER || grade == MoveQuality.INACCURACY)) {
                val bm = best.bestMove
                if (bm != null && !matchedBest && drills.size < 6) {
                    drills.add(
                        MistakeDrill(
                            plyIndex = i,
                            moveNumber = i / 2 + 1,
                            side = side,
                            sanPlayed = playedSans.getOrElse(i) { playedMoves[i].toUci() },
                            quality = grade,
                            boardBefore = boardBefore,
                            bestMove = bm,
                            bestMoveSan = best.bestMoveSan.ifEmpty { boardBefore.toSan(bm) }
                        )
                    )
                }
            }
        }

        val wAcc = accuracyFromLosses(whiteLosses)
        val bAcc = accuracyFromLosses(blackLosses)
        val curve = evalsCp.map { (it.coerceIn(-900, 900) / 900f) }

        return GameReviewSummary(
            whiteAccuracy = wAcc,
            blackAccuracy = bAcc,
            playerAccuracy = if (playerColor == PieceColor.WHITE) wAcc else bAcc,
            moveGrades = moveGrades,
            evalCurve = curve,
            gradeCounts = counts,
            mistakeDrills = drills,
            phaseAccuracy = PhaseAccuracy(
                opening = accuracyFromLosses(openingLosses),
                middlegame = accuracyFromLosses(middleLosses),
                endgame = accuracyFromLosses(endgameLosses)
            )
        )
    }

    private fun clampEval(res: EvaluationResult): Int {
        val m = res.mateInMoves
        return if (m != null) {
            if (m > 0) 1000 else -1000
        } else {
            res.scoreCentipawns.coerceIn(-1000, 1000)
        }
    }

    private fun accuracyFromLosses(losses: List<Int>): Int {
        if (losses.isEmpty()) return 85
        val avg = losses.average()
        val acc = 103.1668 * exp(-0.0115 * avg) - 3.1669
        return acc.roundToInt().coerceIn(15, 99)
    }
}
