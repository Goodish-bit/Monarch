package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.TimeControl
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
    onStartFriendsTournament: (title: String, friendNames: List<String>, fillWithBots: Boolean) -> Unit = { _, _, _ -> },
    onCreateOnlineFriendCup: (TimeControl) -> Unit = {},
    onJoinOnlineByCode: (String) -> Unit = {},
    onPlayMatch: (TournamentMatch) -> Unit,
    onSimulateMyMatch: (TournamentMatch, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tokens = LocalGlassTokens.current
    var modeTab by remember { mutableIntStateOf(0) }
    var cupTitle by remember { mutableStateOf("Weekend Friends Cup") }
    var newFriendName by remember { mutableStateOf("") }
    var fillWithBots by remember { mutableStateOf(true) }
    val friends = remember { mutableStateListOf("You", "Friend 1", "Friend 2") }
    var onlineCode by remember { mutableStateOf("") }
    var onlineTc by remember { mutableStateOf(TimeControl.BLITZ_5_0) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Tournaments", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tournament_back")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(modifier = Modifier.fillMaxSize().widthIn(max = 600.dp)) {
                TabRow(selectedTabIndex = modeTab, containerColor = Color.Transparent) {
                    Tab(selected = modeTab == 0, onClick = { modeTab = 0 }, text = { Text("Solo Cups") })
                    Tab(selected = modeTab == 1, onClick = { modeTab = 1 }, text = { Text("Friends Bracket") })
                    Tab(selected = modeTab == 2, onClick = { modeTab = 2 }, text = { Text("Online Cup") })
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (modeTab == 0) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(26.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("Solo Knockout Cup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            Text("4 or 8 player local bracket vs Monarch bots", style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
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
                    } else if (modeTab == 1) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Pass & Play Friends Bracket", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "Add 2 to 8 friends on one device. Winners automatically advance through the bracket.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.subtleText
                                    )
                                    OutlinedTextField(
                                        value = cupTitle,
                                        onValueChange = { cupTitle = it.take(28) },
                                        label = { Text("Cup Name") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = newFriendName,
                                            onValueChange = { newFriendName = it.take(18) },
                                            placeholder = { Text("Add friend name") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = {
                                                val clean = newFriendName.trim()
                                                if (clean.isNotEmpty() && friends.size < 8) {
                                                    friends.add(clean)
                                                    newFriendName = ""
                                                }
                                            },
                                            modifier = Modifier.height(52.dp)
                                        ) {
                                            Icon(Icons.Outlined.Add, contentDescription = "Add friend")
                                        }
                                    }
                                    friends.forEachIndexed { idx, name ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${idx + 1}. $name", style = MaterialTheme.typography.bodyMedium)
                                            if (friends.size > 2) {
                                                IconButton(onClick = { friends.removeAt(idx) }) {
                                                    Icon(Icons.Outlined.Delete, contentDescription = "Remove $name", tint = tokens.subtleText)
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Fill empty seats with bots", style = MaterialTheme.typography.bodyMedium)
                                        Switch(checked = fillWithBots, onCheckedChange = { fillWithBots = it })
                                    }
                                    Button(
                                        onClick = { onStartFriendsTournament(cupTitle, friends.toList(), fillWithBots) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_friends_cup_button")
                                    ) {
                                        Text("Launch ${if (friends.size > 4) 8 else 4}-Player Bracket")
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Online Friend Cup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "Create a private match code for a friend across devices, or join their code directly.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.subtleText
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(TimeControl.BULLET_1_0, TimeControl.BLITZ_3_2, TimeControl.BLITZ_5_0, TimeControl.RAPID_10_0).forEach { tc ->
                                            FilterChip(selected = onlineTc == tc, onClick = { onlineTc = tc }, label = { Text(tc.label) })
                                        }
                                    }
                                    Button(
                                        onClick = { onCreateOnlineFriendCup(onlineTc) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Create Private Room (${onlineTc.label})")
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = onlineCode,
                                            onValueChange = { onlineCode = it.uppercase().take(8) },
                                            placeholder = { Text("Paste room code") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
                                            onClick = { if (onlineCode.isNotBlank()) onJoinOnlineByCode(onlineCode) },
                                            modifier = Modifier.height(52.dp)
                                        ) { Text("Join") }
                                    }
                                }
                            }
                        }
                    }

                    if (modeTab != 2 && bracket != null) {
                        bracket.championId?.let { champId ->
                            val champ = bracket.matches.mapNotNull { it.winner }.firstOrNull { it.id == champId }
                            if (champ != null) {
                                item {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(34.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("CHAMPION · ${bracket.title.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold)
                                                Text("${champ.name} (${champ.rating})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                            }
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
                                    onQuickAdvance = { p1Won -> onSimulateMyMatch(match, p1Won) }
                                )
                            }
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
                        if (player != null) Text("${player.rating}", style = MaterialTheme.typography.labelSmall, color = tokens.subtleText)
                        if (isWinner) GlassBadge(text = "WIN", color = Color(0xFF34D399))
                    }
                }
            }

            if (isLiveHuman && p1 != null && p2 != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onPlay,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (p1.isHuman && p2.isHuman) "Play Pass & Play" else "Play Match")
                    }
                    OutlinedButton(
                        onClick = { onQuickAdvance(true) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (p1.isHuman && p2.isHuman) "${p1.name.take(8)} Wins" else "Auto-Sim")
                    }
                }
            }
        }
    }
}
