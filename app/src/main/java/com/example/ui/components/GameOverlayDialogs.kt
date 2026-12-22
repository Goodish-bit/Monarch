package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.chess.BoardTheme
import com.example.chess.CheckmateEffect
import com.example.chess.GameStatus
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.ui.theme.LocalGlassTokens
import com.example.util.AnimatedGifExporter
import com.example.util.PgnExporter
import com.example.util.VictoryCardSharer
import com.example.viewmodel.ActiveGameMode
import com.example.viewmodel.ActiveGameState

@Composable
fun PromotionPickerDialog(
    promotingColor: PieceColor,
    pieceCustomization: PieceCustomization,
    triggerKey: Any?,
    onSelect: (PieceType) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassTokens.current
    val promoScale = remember { Animatable(0.88f) }
    LaunchedEffect(triggerKey) {
        promoScale.snapTo(0.88f)
        promoScale.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMedium))
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .scale(promoScale.value)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Promote Pawn", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    PieceType.QUEEN to "Queen",
                    PieceType.ROOK to "Rook",
                    PieceType.BISHOP to "Bishop",
                    PieceType.KNIGHT to "Knight"
                ).forEach { (type, label) ->
                    val isPrimary = type == PieceType.QUEEN
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isPrimary) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isPrimary) 1.5.dp else 1.dp,
                                color = if (isPrimary) MaterialTheme.colorScheme.primary else glass.borderBottom,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelect(type) }
                            .padding(vertical = 12.dp)
                            .testTag("promote_${label.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.size(46.dp)) {
                            drawChessPiece(Piece(type, promotingColor), size.minDimension, pieceCustomization)
                        }
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cancel", color = glass.subtleText)
            }
        }
    }
}

@Composable
fun ResignConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resign Match?") },
        text = { Text("Are you sure you want to resign this game?") },
        confirmButton = { Button(onClick = onConfirm) { Text("Resign") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SaveGameNoteDialog(
    onSave: (tag: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTag by remember { mutableStateOf("Tactical") }
    var noteText by remember { mutableStateOf("") }
    val tags = listOf("Tactical", "Endgame", "Time Trouble", "Opening Prep", "Brilliancy")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Match Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(tags) { tag ->
                        FilterChip(selected = selectedTag == tag, onClick = { selectedTag = tag }, label = { Text(tag) })
                    }
                }
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(140) },
                    label = { Text("Takeaway note") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedTag, noteText) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun GameOverResultDialog(
    context: Context,
    game: ActiveGameState,
    playerName: String,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    checkmateEffect: CheckmateEffect,
    isCheckmateEnd: Boolean,
    winnerColor: PieceColor,
    onReplayCutscene: () -> Unit,
    onSaveNote: () -> Unit,
    onAnalyze: () -> Unit,
    onRematch: () -> Unit,
    onSwapColorsRematch: () -> Unit,
    onDone: () -> Unit,
    onNotify: (String) -> Unit
) {
    val glass = LocalGlassTokens.current
    val title = game.gameOverTitle ?: return
    val accentColor = when {
        title.contains("Victory", ignoreCase = true) || title.contains("Wins", ignoreCase = true) -> MaterialTheme.colorScheme.primary
        title.contains("Defeat", ignoreCase = true) -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.secondary
    }

    Dialog(onDismissRequest = onDone) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(accentColor))
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isCheckmateEnd) {
                    GlassBadge(text = "CHECKMATE", color = accentColor)
                    Canvas(modifier = Modifier.size(52.dp)) {
                        drawChessPiece(Piece(PieceType.KING, winnerColor), size.minDimension, pieceCustomization)
                    }
                }
                Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(game.gameOverReason ?: "Completed", style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)

                if (game.mode != ActiveGameMode.PASS_AND_PLAY) {
                    val deltaStr = if (game.lastRatingDelta >= 0) "+${game.lastRatingDelta}" else "${game.lastRatingDelta}"
                    GlassBadge(
                        text = "RATING $deltaStr",
                        color = if (game.lastRatingDelta >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }

                if (isCheckmateEnd) {
                    OutlinedButton(
                        onClick = onReplayCutscene,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Replay Cutscene")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            PgnExporter.copyToClipboard(context, "Monarch Chess PGN", game.buildPgn(playerName))
                            onNotify("PGN copied.")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Copy PGN") }
                    OutlinedButton(
                        onClick = onSaveNote,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Add Note") }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            VictoryCardSharer.shareVictoryCard(
                                context = context,
                                board = game.board,
                                boardTheme = boardTheme,
                                finisher = checkmateEffect,
                                title = title,
                                subtitle = game.gameOverReason ?: "Completed",
                                moveCount = (game.history.size + 1) / 2
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share Card", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            AnimatedGifExporter.shareCheckmateGif(
                                context = context,
                                title = title,
                                subtitle = game.gameOverReason ?: "Completed",
                                effect = checkmateEffect,
                                moveCount = game.history.size
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("share_replay_gif_btn")
                    ) { Text("Replay GIF", maxLines = 1) }
                }

                Button(
                    onClick = onAnalyze,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Review & Accuracy") }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    if (game.mode != ActiveGameMode.ONLINE) {
                        TextButton(onClick = onRematch, modifier = Modifier.height(48.dp)) { Text("Rematch") }
                        TextButton(onClick = onSwapColorsRematch, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Swap Sides")
                        }
                    }
                    TextButton(onClick = onDone, modifier = Modifier.height(48.dp)) {
                        Text("Done", color = glass.subtleText)
                    }
                }
            }
        }
    }
}

fun shareFriendChallenge(context: Context, fen: String, roomCode: String?) {
    val body = if (!roomCode.isNullOrBlank()) {
        "Challenge me in Monarch Chess! Room code: $roomCode"
    } else {
        "Analyze or play this Monarch Chess position:\n$fen"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, "Challenge Friend"))
}
