package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.TournamentBracket
import com.example.chess.TournamentMatch
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGlassTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentScreen(
    bracket: TournamentBracket?,
    onCreateCup: (Int) -> Unit,
    onPlayMatch: (TournamentMatch) -> Unit,
    onSimulateMyMatch: (TournamentMatch, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tokens = LocalGlassTokens.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Knockout Cups", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tournament_back")) {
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
                            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Mini Tournaments", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Local knockout cups against Monarch bots", style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onCreateCup(4) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("cup_create_4")
                            ) { Text("New 4-Player") }
                            OutlinedButton(
                                onClick = { onCreateCup(8) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("cup_create_8")
                            ) { Text("New 8-Player") }
                        }
                    }
                }
            }

            if (bracket != null) {
                bracket.championId?.let { champId ->
                    val champ = bracket.matches.mapNotNull { it.winner }.firstOrNull { it.id == champId }
                    if (champ != null) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(36.dp))
                                    Column {
                                        Text("CHAMPION", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${champ.name} (${champ.rating})",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onCreateCup(bracket.size) }) {
                                        Icon(Icons.Outlined.Refresh, contentDescription = "Replay Cup")
                                    }
                                }
                            }
                        }
                    }
                }

                for (round in 0 until bracket.totalRounds) {
                    val roundMatches = bracket.matches.filter { it.round == round }
                    item {
                        Text(
                            text = bracket.roundLabel(round).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.subtleText
                        )
                    }
                    items(roundMatches.size) { idx ->
                        val match = roundMatches[idx]
                        BracketMatchCard(
                            match = match,
                            onPlay = { onPlayMatch(match) },
                            onQuickAdvance = { won -> onSimulateMyMatch(match, won) }
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun BracketMatchCard(
    match: TournamentMatch,
    onPlay: () -> Unit,
    onQuickAdvance: (Boolean) -> Unit
) {
    val tokens = LocalGlassTokens.current
    val p1 = match.p1
    val p2 = match.p2
    val isLiveHuman = match.isReady && match.involvesHuman

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(p1, p2).forEach { player ->
                val isWinner = player != null && match.winnerId == player.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isWinner) Color(0xFF34D399).copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .border(1.dp, if (isWinner) Color(0xFF34D399).copy(alpha = 0.55f) else Color.Transparent, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = player?.name ?: "TBD",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isWinner || player?.isHuman == true) FontWeight.Bold else FontWeight.Normal),
                        color = if (player == null) tokens.subtleText else MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (player != null) {
                            Text("${player.rating}", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        }
                        if (isWinner) GlassBadge(text = "WIN", color = Color(0xFF34D399))
                    }
                }
            }

            if (isLiveHuman) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play Match")
                    }
                    OutlinedButton(
                        onClick = { onQuickAdvance(true) },
                        modifier = Modifier.height(48.dp)
                    ) { Text("Auto-Sim") }
                }
            }
        }
    }
}
