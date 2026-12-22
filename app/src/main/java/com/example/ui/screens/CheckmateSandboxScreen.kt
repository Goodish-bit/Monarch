package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessBoard
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.UnlockStats
import com.example.ui.components.CheckmateCutsceneOverlay
import com.example.ui.components.ChessBoardView

private val SANDBOX_MATE_BOARD = ChessBoard.fromFen("rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3")

@Composable
fun CheckmateSandboxScreen(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    equippedEffect: CheckmateEffect,
    captureEffect: CaptureEffect,
    atmosphere: BoardAtmosphere,
    boardTexture: BoardTexture,
    visualSettings: BoardVisualSettings,
    unlockStats: UnlockStats,
    onSelectEffect: (CheckmateEffect) -> Unit,
    onPreviewSound: (CheckmateEffect) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var previewEffect by remember(equippedEffect) { mutableStateOf(equippedEffect) }
    var replayKey by remember { mutableIntStateOf(0) }
    var showCutscene by remember { mutableStateOf(false) }
    var cutsceneKey by remember { mutableIntStateOf(0) }
    val isUnlocked = previewEffect.isUnlocked(unlockStats)
    val isEquipped = previewEffect == equippedEffect

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Checkmate Cutscenes",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Preview all 16 cutscenes & finishers live with sound",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA1A1AA)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                ChessBoardView(
                    board = SANDBOX_MATE_BOARD,
                    theme = boardTheme,
                    selectedSquare = null,
                    legalMoves = emptyList(),
                    lastMove = null,
                    pieceCustomization = pieceCustomization,
                    checkmateEffect = previewEffect,
                    captureEffect = captureEffect,
                    atmosphere = atmosphere,
                    boardTexture = boardTexture,
                    visualSettings = visualSettings.copy(blindfoldMode = false),
                    interactive = false,
                    previewReplayKey = replayKey,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        replayKey++
                        onPreviewSound(previewEffect)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = previewEffect.accentColor,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sandbox_replay_button")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Replay", fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        cutsceneKey++
                        showCutscene = true
                        onPreviewSound(previewEffect)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sandbox_cutscene_button")
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cutscene", fontWeight = FontWeight.SemiBold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        if (isUnlocked && !isEquipped) {
                            onSelectEffect(previewEffect)
                        }
                    },
                    enabled = isUnlocked && !isEquipped,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("sandbox_equip_button")
                ) {
                    Text(
                        when {
                            isEquipped -> "Equipped"
                            isUnlocked -> "Equip"
                            else -> "Locked"
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(CheckmateEffect.entries) { effect ->
                    val unlocked = effect.isUnlocked(unlockStats)
                    val selected = effect == previewEffect
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) effect.accentColor.copy(alpha = 0.20f) else Color(0xFF111114),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .border(
                                width = if (selected) 1.8.dp else 1.dp,
                                color = if (selected) effect.accentColor else Color(0xFF27272A),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                previewEffect = effect
                                replayKey++
                                onPreviewSound(effect)
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(effect.accentColor)
                                )
                                when {
                                    effect == equippedEffect -> Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Equipped",
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    !unlocked -> Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color(0xFF71717A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    else -> Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFF71717A),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                effect.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else if (unlocked) Color(0xFFE4E4E7) else Color(0xFF71717A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        CheckmateCutsceneOverlay(
            visible = showCutscene,
            effect = previewEffect,
            winnerTitle = "Monarch Checkmate",
            finishingSan = "Qh4#",
            matedColor = PieceColor.WHITE,
            pieceCustomization = pieceCustomization,
            playTrigger = cutsceneKey,
            onDismiss = { showCutscene = false }
        )
    }
}
