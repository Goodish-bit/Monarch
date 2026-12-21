package com.example.chess

data class OpeningStep(
    val uci: String,
    val note: String
)

data class ChessOpening(
    val id: String,
    val name: String,
    val eco: String,
    val playerColor: PieceColor,
    val tagline: String,
    val steps: List<OpeningStep>
)

object OpeningLibrary {
    val ALL: List<ChessOpening> = listOf(
        ChessOpening(
            id = "italian",
            name = "Italian Game",
            eco = "C50",
            playerColor = PieceColor.WHITE,
            tagline = "Fast development aiming right at f7.",
            steps = listOf(
                OpeningStep("e2e4", "Claim the center and open lines for your queen and bishop."),
                OpeningStep("e7e5", "Black mirrors the center symmetrically."),
                OpeningStep("g1f3", "Develop the knight with tempo, attacking e5."),
                OpeningStep("b8c6", "Black defends e5 solidly."),
                OpeningStep("f1c4", "Target the vulnerable f7 square next to the king."),
                OpeningStep("f8c5", "Giuoco Piano! Both sides aim for fast castling.")
            )
        ),
        ChessOpening(
            id = "london",
            name = "London System",
            eco = "D02",
            playerColor = PieceColor.WHITE,
            tagline = "Rock-solid triangle setup against almost anything.",
            steps = listOf(
                OpeningStep("d2d4", "Establish a strong central pawn on d4."),
                OpeningStep("d7d5", "Black contests the center immediately."),
                OpeningStep("c1f4", "Develop the dark-squared bishop outside the pawn chain."),
                OpeningStep("g8f6", "Black develops harmoniously toward the center."),
                OpeningStep("e2e3", "Support d4 and open the diagonal for the light bishop."),
                OpeningStep("c7c5", "Black challenges your center from the flank."),
                OpeningStep("c2c3", "Complete the famous London pyramid!")
            )
        ),
        ChessOpening(
            id = "sicilian",
            name = "Sicilian Defense",
            eco = "B50",
            playerColor = PieceColor.BLACK,
            tagline = "Sharp asymmetrical counter-attack against 1.e4.",
            steps = listOf(
                OpeningStep("e2e4", "White opens aggressively in the center."),
                OpeningStep("c7c5", "Fight for d4 from the flank to create dynamic imbalance."),
                OpeningStep("g1f3", "White prepares to open the center with d4."),
                OpeningStep("d7d6", "Control e5 and clear the way for the light bishop."),
                OpeningStep("d2d4", "White strikes open the center."),
                OpeningStep("c5d4", "Trade a flank pawn for a center pawn!"),
                OpeningStep("f3d4", "Open Sicilian reached — sharp fighting chess ahead.")
            )
        ),
        ChessOpening(
            id = "queens_gambit",
            name = "Queen's Gambit",
            eco = "D30",
            playerColor = PieceColor.WHITE,
            tagline = "Classical battle for central space.",
            steps = listOf(
                OpeningStep("d2d4", "Take command of the center."),
                OpeningStep("d7d5", "Black matches your central claim."),
                OpeningStep("c2c4", "Offer a flank pawn to deflect Black's d5 pawn."),
                OpeningStep("e7e6", "Queen's Gambit Declined — solid classical reply."),
                OpeningStep("b1c3", "Increase pressure on d5 and control e4."),
                OpeningStep("g8f6", "Black reinforces d5 and prepares to castle.")
            )
        ),
        ChessOpening(
            id = "caro_kann",
            name = "Caro-Kann",
            eco = "B12",
            playerColor = PieceColor.BLACK,
            tagline = "Durable, endgame-friendly defense against 1.e4.",
            steps = listOf(
                OpeningStep("e2e4", "White grabs central space."),
                OpeningStep("c7c6", "Prepare a sturdy ...d5 push."),
                OpeningStep("d2d4", "White takes full central control."),
                OpeningStep("d7d5", "Challenge White's e4 pawn directly."),
                OpeningStep("b1c3", "White defends e4 with a developing move."),
                OpeningStep("d5e4", "Simplify the center cleanly."),
                OpeningStep("c3e4", "Main line — now Black brings out the light bishop easily.")
            )
        ),
        ChessOpening(
            id = "ruy_lopez",
            name = "Ruy Lopez",
            eco = "C70",
            playerColor = PieceColor.WHITE,
            tagline = "Timeless Spanish pressure on Black's center.",
            steps = listOf(
                OpeningStep("e2e4", "Open the center."),
                OpeningStep("e7e5", "Black replies symmetrically."),
                OpeningStep("g1f3", "Attack e5 with a natural developing move."),
                OpeningStep("b8c6", "Black defends e5."),
                OpeningStep("f1b5", "Put indirect pressure on the e5 defender."),
                OpeningStep("a7a6", "Morphy Defense asks the bishop a question."),
                OpeningStep("b5a4", "Maintain the tension on the diagonal!")
            )
        ),
        ChessOpening(
            id = "kings_indian",
            name = "King's Indian",
            eco = "E61",
            playerColor = PieceColor.BLACK,
            tagline = "Fianchetto bishop & launch a kingside storm.",
            steps = listOf(
                OpeningStep("d2d4", "White opens with the queen pawn."),
                OpeningStep("g8f6", "Keep your options flexible against d4."),
                OpeningStep("c2c4", "White expands on the queenside."),
                OpeningStep("g7g6", "Prepare to fianchetto the monster dark-squared bishop."),
                OpeningStep("b1c3", "White reinforces e4."),
                OpeningStep("f8g7", "Claim the long dark diagonal!"),
                OpeningStep("e2e4", "Big center — ready to counter-strike with ...d6 and ...O-O.")
            )
        )
    )
}
