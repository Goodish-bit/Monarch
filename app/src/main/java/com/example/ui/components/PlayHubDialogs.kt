package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.chess.AiDifficulty
import com.example.chess.ChessBoard
import com.example.chess.ChessBot
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.chess.TimeControl
import com.example.data.OnlineMatch
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens

@Composable
fun PassAndPlaySetupDialog(
    initialTime: TimeControl,
    initialColor: PieceColor,
    pieceCustomization: PieceCustomization,
    onDismiss: () -> Unit,
    onStart: (TimeControl, PieceColor, String, String) -> Unit
) {
    val glass = LocalGlassTokens.current
    var selectedColor by remember { mutableStateOf(initialColor) }
    var selectedTime by remember { mutableStateOf(initialTime) }
    var p1Name by remember { mutableStateOf("Player 1") }
    var p2Name by remember { mutableStateOf("Player 2") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Pass & Play",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = p1Name,
                    onValueChange = { p1Name = it.take(18) },
                    label = { Text("White") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = p2Name,
                    onValueChange = { p2Name = it.take(18) },
                    label = { Text("Black") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(PieceColor.WHITE to "White", PieceColor.BLACK to "Black").forEach { (color, label) ->
                    val selected = selectedColor == color
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else glass.borderBottom,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedColor = color }
                            .padding(vertical = 12.dp)
                            .testTag("pass_play_color_${label.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.size(42.dp)) {
                            drawChessPiece(Piece(PieceType.KING, color), size.minDimension, pieceCustomization)
                        }
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TimeControl.entries) { tc ->
                    GlassPillButton(
                        text = tc.label,
                        selected = selectedTime == tc,
                        onClick = { selectedTime = tc }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onStart(selectedTime, selectedColor, p1Name, p2Name) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_pass_and_play_button")
                ) {
                    Text("Start Match")
                }
            }
        }
    }
}

@Composable
fun CustomFenStartDialog(
    initialDifficulty: AiDifficulty,
    initialColor: PieceColor,
    initialTime: TimeControl,
    onDismiss: () -> Unit,
    onStart: (fen: String, vsAi: Boolean, difficulty: AiDifficulty, color: PieceColor, time: TimeControl) -> Unit
) {
    val glass = LocalGlassTokens.current
    var fenInput by remember { mutableStateOf(ChessBoard.STARTING_FEN) }
    var vsAi by remember { mutableStateOf(true) }
    var color by remember { mutableStateOf(initialColor) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Play Custom FEN", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = fenInput,
                onValueChange = { fenInput = it },
                label = { Text("FEN Position") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillButton(text = "vs Computer", selected = vsAi, onClick = { vsAi = true }, modifier = Modifier.weight(1f))
                GlassPillButton(text = "Pass & Play", selected = !vsAi, onClick = { vsAi = false }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillButton(text = "Play White", selected = color == PieceColor.WHITE, onClick = { color = PieceColor.WHITE }, modifier = Modifier.weight(1f))
                GlassPillButton(text = "Play Black", selected = color == PieceColor.BLACK, onClick = { color = PieceColor.BLACK }, modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) { Text("Cancel") }
                Button(
                    onClick = { onStart(fenInput, vsAi, initialDifficulty, color, initialTime) },
                    enabled = fenInput.trim().split("/").size == 8,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Launch Board") }
            }
        }
    }
}

@Composable
fun MinimalBotCard(bot: ChessBot, onClick: () -> Unit) {
    val glass = LocalGlassTokens.current
    GlassCard(
        onClick = onClick,
        contentPadding = 12.dp,
        modifier = Modifier
            .width(146.dp)
            .testTag("bot_card_${bot.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(bot.accentColor.copy(alpha = 0.16f))
                        .border(1.dp, bot.accentColor.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        bot.usesGrandmasterPortrait -> Image(
                            painter = painterResource(id = R.drawable.img_bot_grandmaster_1797831827775),
                            contentDescription = "${bot.name} portrait",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        bot.usesTacticianPortrait -> Image(
                            painter = painterResource(id = R.drawable.img_bot_tactician_1797831828007),
                            contentDescription = "${bot.name} portrait",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        else -> Text(
                            text = bot.initials,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = bot.accentColor
                        )
                    }
                }
                Text(
                    text = "${bot.rating}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = bot.accentColor
                )
            }
            Text(
                text = bot.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = bot.style.label,
                style = MaterialTheme.typography.labelSmall,
                color = glass.subtleText,
                maxLines = 1
            )
        }
    }
}

@Composable
fun MinimalMatchLobbyRow(
    match: OnlineMatch,
    isMine: Boolean,
    currentUserId: String,
    onClick: () -> Unit
) {
    val glass = LocalGlassTokens.current
    val opponent = if (isMine) {
        if (match.whiteUserId == currentUserId) match.blackName else match.whiteName
    } else match.whiteName
    val badgeText = when {
        match.status == "WAITING" || match.status == "PRIVATE_WAITING" -> if (isMine) "WAIT · ${match.roomCode}" else "JOIN"
        else -> {
            val myColor = if (match.whiteUserId == currentUserId) "WHITE" else "BLACK"
            if (match.turn == myColor) "YOUR TURN" else "OPPONENT"
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, glass.borderBottom, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "vs $opponent",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${match.timeControl} · ${match.roomCode}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = glass.subtleText
            )
        }
        OutlinedButton(onClick = onClick, modifier = Modifier.height(36.dp)) {
            Text(badgeText, style = MaterialTheme.typography.labelSmall)
        }
    }
}
