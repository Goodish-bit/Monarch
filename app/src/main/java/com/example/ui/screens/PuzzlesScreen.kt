package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.BoardTheme
import com.example.chess.ChessPuzzle
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PuzzleCategory
import com.example.chess.PuzzleLibrary
import com.example.chess.Square
import com.example.data.AiCoachState
import com.example.data.UserProfile
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillButton
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.viewmodel.PuzzleSessionState

@Composable
fun PuzzlesScreen(
    puzzleState: PuzzleSessionState,
    coachState: AiCoachState,
    profile: UserProfile?,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    checkmateEffect: com.example.chess.CheckmateEffect = com.example.chess.CheckmateEffect.SLOW_TIME,
    captureEffect: com.example.chess.CaptureEffect = com.example.chess.CaptureEffect.SPARKS,
    onSelectPuzzle: (ChessPuzzle, PuzzleCategory) -> Unit,
    onStartRush: () -> Unit,
    onSquareTap: (Square) -> Unit,
    onHint: () -> Unit,
    onNext: () -> Unit,
    onAskCoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassTokens.current
    val daily = PuzzleLibrary.dailyPuzzle()
    val dailySolvedToday = profile?.lastDailyDate == PuzzleLibrary.todayKey()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tactics Lab", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("Train vision, forks & checkmates", style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                }
                GlassBadge(
                    text = "${profile?.puzzleRating ?: 1100} ELO",
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Daily Challenge Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_puzzle_banner_1797831828332),
                    contentDescription = "Daily puzzle golden knight banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xEE000000), Color(0x88000000), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassBadge(
                            text = if (dailySolvedToday) "COMPLETED TODAY" else "DAILY CHALLENGE",
                            color = if (dailySolvedToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                        GlassBadge(text = "${profile?.streak ?: 0}d streak", color = MaterialTheme.colorScheme.tertiary)
                    }
                    Text(daily.title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSelectPuzzle(daily, PuzzleCategory.DAILY) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("load_daily_puzzle_button")
                        ) {
                            Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Daily")
                        }
                        OutlinedButton(
                            onClick = onStartRush,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("start_rush_button")
                        ) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rush", color = Color.White)
                        }
                    }
                }
            }
        }

        // Category pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PuzzleCategory.entries) { cat ->
                    GlassPillButton(
                        text = cat.label,
                        selected = !puzzleState.rushActive && puzzleState.category == cat,
                        onClick = {
                            val list = PuzzleLibrary.byCategory(cat)
                            if (list.isNotEmpty()) onSelectPuzzle(list.first(), cat)
                        }
                    )
                }
            }
        }

        // Rush HUD if active
        if (puzzleState.rushActive) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SCORE: ${puzzleState.rushScore}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "STRIKES: ${puzzleState.rushStrikes}/3",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "${puzzleState.rushSecondsLeft / 60}:${"%02d".format(puzzleState.rushSecondsLeft % 60)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Active Puzzle Board & Feedback
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = puzzleState.puzzle.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${puzzleState.puzzle.theme} · Rating ${puzzleState.puzzle.rating}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = glass.subtleText
                        )
                    }
                    GlassBadge(
                        text = if (puzzleState.board.sideToMove == PieceColor.WHITE) "WHITE" else "BLACK",
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                ChessBoardView(
                    board = puzzleState.board,
                    theme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    checkmateEffect = checkmateEffect,
                    captureEffect = captureEffect,
                    selectedSquare = puzzleState.selectedSquare,
                    legalMoves = puzzleState.legalMoves,
                    lastMove = puzzleState.lastMove,
                    hintMoveArrow = puzzleState.hintArrow,
                    flipped = puzzleState.puzzle.playerColor() == PieceColor.BLACK,
                    interactive = !puzzleState.solved,
                    onSquareTap = onSquareTap,
                    modifier = Modifier.fillMaxWidth()
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = puzzleState.feedbackMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = when {
                                puzzleState.solved -> MaterialTheme.colorScheme.primary
                                puzzleState.failedAttempt -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        AnimatedVisibility(visible = puzzleState.showHintText && !puzzleState.solved) {
                            Text(
                                text = "Hint: ${puzzleState.puzzle.hint}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onHint,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("puzzle_hint_button")
                    ) {
                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hint")
                    }
                    OutlinedButton(
                        onClick = onAskCoach,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("puzzle_explain_button")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Explain")
                    }
                    Button(
                        onClick = onNext,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("puzzle_next_button")
                    ) {
                        Icon(Icons.Outlined.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Next")
                    }
                }
            }
        }

        // AI Coach Puzzle Explanation
        if (coachState !is AiCoachState.Idle) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI Coach Breakdown", style = MaterialTheme.typography.titleMedium)
                        }
                        when (coachState) {
                            is AiCoachState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            is AiCoachState.Streaming -> Text(coachState.text, style = MaterialTheme.typography.bodyMedium)
                            is AiCoachState.Success -> Text(coachState.text, style = MaterialTheme.typography.bodyMedium)
                            is AiCoachState.Error -> Text(coachState.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}
