package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.ChessMove
import com.example.chess.PieceCustomization
import com.example.data.OnlineMatch
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGlassTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpectatorScreen(
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    match: OnlineMatch?,
    errorMessage: String?,
    onJoinSpectate: (String) -> Unit,
    onStopSpectate: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = {
        onStopSpectate()
        onBack()
    })
    val tokens = LocalGlassTokens.current
    var codeInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Live Spectator", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onStopSpectate(); onBack() }, modifier = Modifier.testTag("spectator_back")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Visibility, contentDescription = null, tint = Color(0xFF38BDF8))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Watch a Live Room", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it.uppercase().take(8) },
                                label = { Text("Room Code") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("spectate_code_input")
                            )
                            Button(
                                onClick = { if (codeInput.isNotBlank()) onJoinSpectate(codeInput.trim()) },
                                modifier = Modifier.height(52.dp).testTag("spectate_watch_btn")
                            ) {
                                Text("Watch")
                            }
                        }
                        errorMessage?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFF87171))
                        }
                    }
                }
            }

            if (match != null) {
                val board = ChessBoard.fromFen(match.fen)
                val lastMove = ChessMove.parseUci(match.lastMoveUci)?.let { (pair, promo) -> ChessMove(pair.first, pair.second, promo) }
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("${match.whiteName} (${match.whiteRating})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("vs ${match.blackName} (${match.blackRating})", style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                GlassBadge(text = match.status, color = if (match.status == "ACTIVE") Color(0xFF34D399) else Color(0xFFFBBF24))
                                Text("Move ${match.moveCount}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace), color = tokens.subtleText)
                            }
                        }
                    }
                }
                item {
                    ChessBoardView(
                        board = board,
                        theme = boardTheme,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        lastMove = lastMove,
                        pieceCustomization = pieceCustomization,
                        interactive = false
                    )
                }
                if (match.pgn.isNotBlank()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("LIVE MOVES", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(match.pgn, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
                        }
                    }
                }
            }
        }
        }
    }
}
